<template>
  <div class="home-container">
    <el-row :gutter="20">
      <el-col :span="24">
        <div class="welcome-card">
          <h2>您好，{{ user?.name || '管理员' }}！欢迎使用雅美石材卫浴管理系统</h2>
          <p class="welcome-desc">今天是 {{ currentDate }}</p>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="mt-20">
      <el-col :span="6">
        <div class="stat-card" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
          <div class="stat-icon"><i class="el-icon-shopping-bag-1"></i></div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.todayOrders || 0 }}</div>
            <div class="stat-label">今日订单</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
          <div class="stat-icon"><i class="el-icon-money"></i></div>
          <div class="stat-info">
            <div class="stat-value">¥{{ (statistics.todaySales || 0).toFixed(2) }}</div>
            <div class="stat-label">今日销售额</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">
          <div class="stat-icon"><i class="el-icon-box"></i></div>
          <div class="stat-info">
            <div class="stat-value">{{ pendingShip }}</div>
            <div class="stat-label">待发货订单</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card" style="background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)">
          <div class="stat-icon"><i class="el-icon-edit-outline"></i></div>
          <div class="stat-info">
            <div class="stat-value">{{ pendingCustom }}</div>
            <div class="stat-label">待审核定制</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="mt-20">
      <el-col :span="12">
        <div class="chart-card">
          <div class="card-header">
            <span>订单状态分布</span>
            <el-button type="text" size="small" @click="$router.push('/orders')">查看更多</el-button>
          </div>
          <div ref="statusChart" style="width: 100%; height: 320px;"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <div class="card-header">
            <span>近7日销售趋势</span>
            <el-button type="text" size="small" @click="$router.push('/statistics')">查看更多</el-button>
          </div>
          <div ref="salesChart" style="width: 100%; height: 320px;"></div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="mt-20">
      <el-col :span="12">
        <div class="chart-card">
          <div class="card-header">
            <span>快捷入口</span>
          </div>
          <div class="quick-links">
            <div class="link-item" @click="$router.push('/orders')">
              <i class="el-icon-s-order"></i><span>订单管理</span>
            </div>
            <div class="link-item" @click="$router.push('/product')">
              <i class="el-icon-goods"></i><span>商品管理</span>
            </div>
            <div class="link-item" @click="$router.push('/customOrder')">
              <i class="el-icon-edit"></i><span>定制订单</span>
            </div>
            <div class="link-item" @click="$router.push('/customerService')">
              <i class="el-icon-chat-dot-round"></i><span>客服中心</span>
            </div>
            <div class="link-item" @click="$router.push('/afterSale')">
              <i class="el-icon-s-tools"></i><span>售后管理</span>
            </div>
            <div class="link-item" @click="$router.push('/article')">
              <i class="el-icon-document"></i><span>文章管理</span>
            </div>
          </div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <div class="card-header">
            <span>最新公告</span>
            <el-button type="text" size="small" @click="$router.push('/notice')">查看更多</el-button>
          </div>
          <div class="notice-list">
            <div class="notice-item" v-for="item in notices" :key="item.id">
              <div class="notice-title">{{ item.title }}</div>
              <div class="notice-time">{{ item.time }}</div>
            </div>
            <div class="empty-text" v-if="!notices.length">暂无公告</div>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import * as echarts from 'echarts'

export default {
  name: 'Home',
  data() {
    return {
      user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
      statistics: {},
      pendingShip: 0,
      pendingCustom: 0,
      notices: [],
      statusChart: null,
      salesChart: null
    }
  },
  computed: {
    currentDate() {
      const d = new Date()
      return `${d.getFullYear()}年${d.getMonth() + 1}月${d.getDate()}日`
    }
  },
  created() {
    this.loadStatistics()
    this.loadPendingCounts()
    this.loadNotices()
  },
  mounted() {
    this.$nextTick(() => {
      this.initCharts()
    })
  },
  methods: {
    async loadStatistics() {
      try {
        const res = await this.$request.get('/orders/statistics')
        this.statistics = res.data || {}
      } catch (e) { console.error(e) }
    },
    async loadPendingCounts() {
      try {
        const [shipRes, customRes] = await Promise.all([
          this.$request.get('/orders/countPendingShip'),
          this.$request.get('/customOrder/countPending')
        ])
        this.pendingShip = shipRes.data || 0
        this.pendingCustom = customRes.data || 0
      } catch (e) { console.error(e) }
    },
    async loadNotices() {
      try {
        const res = await this.$request.get('/notice/selectAll')
        this.notices = (res.data || []).slice(0, 5)
      } catch (e) { console.error(e) }
    },
    async initCharts() {
      this.statusChart = echarts.init(this.$refs.statusChart)
      this.salesChart = echarts.init(this.$refs.salesChart)
      window.addEventListener('resize', this.resizeCharts)
      await Promise.all([this.loadStatusChart(), this.loadSalesChart()])
    },
    async loadStatusChart() {
      try {
        const res = await this.$request.get('/orders/statusStatistics')
        const data = res.data || []
        const colorMap = {
          '待付款': '#f39c12', '待发货': '#3498db', '已发货': '#9b59b6',
          '已完成': '#2ecc71', '已取消': '#95a5a6'
        }
        const pieData = data.map(item => ({
          name: item.status, value: item.count,
          itemStyle: { color: colorMap[item.status] || '#95a5a6' }
        }))
        this.statusChart.setOption({
          tooltip: { trigger: 'item', formatter: '{b}: {c}单 ({d}%)' },
          legend: { orient: 'vertical', left: 'left' },
          series: [{
            type: 'pie', radius: ['40%', '65%'], center: ['58%', '50%'],
            data: pieData.length ? pieData : [{ value: 1, name: '暂无数据', itemStyle: { color: '#ccc' } }],
            label: { formatter: '{b}\n{c}单' }
          }]
        })
      } catch (e) {
        console.error(e)
      }
    },
    async loadSalesChart() {
      try {
        const res = await this.$request.get('/orders/salesStatistics', { params: { days: 7 } })
        const data = res.data || []
        const dates = data.map(d => d.date)
        const sales = data.map(d => d.sales || 0)
        const counts = data.map(d => d.order_count || d.orderCount || 0)
        this.salesChart.setOption({
          tooltip: { trigger: 'axis' },
          legend: { data: ['销售额', '订单数'] },
          grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
          xAxis: { type: 'category', data: dates, axisLabel: { formatter: v => v.substring(5) } },
          yAxis: [
            { type: 'value', name: '销售额(元)' },
            { type: 'value', name: '订单数', splitLine: { show: false } }
          ],
          series: [
            { name: '销售额', type: 'bar', data: sales, itemStyle: { color: '#B8860B', borderRadius: [4, 4, 0, 0] } },
            { name: '订单数', type: 'line', yAxisIndex: 1, data: counts, itemStyle: { color: '#e74c3c' }, smooth: true }
          ]
        })
      } catch (e) {
        console.error(e)
      }
    },
    resizeCharts() {
      this.statusChart?.resize()
      this.salesChart?.resize()
    }
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.resizeCharts)
    this.statusChart?.dispose()
    this.salesChart?.dispose()
  }
}
</script>

<style scoped>
.home-container { padding: 20px; }
.mt-20 { margin-top: 20px; }

.welcome-card {
  background: linear-gradient(135deg, #B8860B 0%, #D4A84B 100%);
  border-radius: 12px; padding: 28px 32px; color: white;
  box-shadow: 0 4px 16px rgba(184, 134, 11, 0.3);
}
.welcome-card h2 { margin: 0 0 8px; font-weight: 500; font-size: 22px; }
.welcome-desc { margin: 0; opacity: 0.85; font-size: 14px; }

.stat-card {
  border-radius: 12px; padding: 24px; color: white;
  display: flex; align-items: center; height: 100px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1); cursor: pointer;
  transition: transform 0.2s;
}
.stat-card:hover { transform: translateY(-2px); }
.stat-icon { font-size: 48px; opacity: 0.4; margin-right: 16px; }
.stat-value { font-size: 28px; font-weight: bold; }
.stat-label { font-size: 13px; opacity: 0.9; margin-top: 4px; }

.chart-card {
  background: white; border-radius: 12px; padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}
.card-header {
  display: flex; justify-content: space-between; align-items: center;
  margin-bottom: 16px; font-size: 16px; font-weight: 500; color: #333;
}

.quick-links { display: flex; flex-wrap: wrap; gap: 16px; }
.link-item {
  width: calc(33.33% - 12px); padding: 20px; background: #f8f9fa;
  border-radius: 10px; display: flex; align-items: center; gap: 12px;
  cursor: pointer; transition: all 0.2s; font-size: 14px; color: #555;
}
.link-item:hover { background: #FDF8F0; color: #B8860B; }
.link-item i { font-size: 24px; }

.notice-list { max-height: 320px; overflow-y: auto; }
.notice-item {
  padding: 14px 0; border-bottom: 1px solid #f5f5f5;
  display: flex; justify-content: space-between; align-items: center;
}
.notice-item:last-child { border-bottom: none; }
.notice-title { font-size: 14px; color: #333; flex: 1; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; margin-right: 16px; }
.notice-time { font-size: 12px; color: #999; flex-shrink: 0; }
.empty-text { text-align: center; padding: 40px; color: #999; font-size: 14px; }
</style>
