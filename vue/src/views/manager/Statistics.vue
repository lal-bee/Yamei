<template>
  <div class="statistics-page">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon primary">
            <i class="el-icon-shopping-bag-1"></i>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.todayOrders || 0 }}</div>
            <div class="stat-label">今日订单</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon success">
            <i class="el-icon-money"></i>
          </div>
          <div class="stat-info">
            <div class="stat-value">¥{{ (statistics.todaySales || 0).toFixed(2) }}</div>
            <div class="stat-label">今日销售额</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon info">
            <i class="el-icon-document"></i>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.totalOrders || 0 }}</div>
            <div class="stat-label">总订单数</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon warning">
            <i class="el-icon-coin"></i>
          </div>
          <div class="stat-info">
            <div class="stat-value">¥{{ (statistics.totalSales || 0).toFixed(2) }}</div>
            <div class="stat-label">总销售额</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20">
      <el-col :span="16">
        <div class="chart-card">
          <div class="chart-header">
            <span class="chart-title">销售趋势</span>
            <el-radio-group v-model="days" size="small" @change="loadSalesChart">
              <el-radio-button :label="7">近7天</el-radio-button>
              <el-radio-button :label="15">近15天</el-radio-button>
              <el-radio-button :label="30">近30天</el-radio-button>
            </el-radio-group>
          </div>
          <div ref="salesChart" style="height: 350px"></div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="chart-card">
          <div class="chart-header">
            <span class="chart-title">订单状态分布</span>
          </div>
          <div ref="statusChart" style="height: 350px"></div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-header">
            <span class="chart-title">售后类型统计</span>
          </div>
          <div ref="afterSaleChart" style="height: 300px"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-header">
            <span class="chart-title">热门商品TOP10</span>
          </div>
          <div ref="hotProductChart" style="height: 300px"></div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="24">
        <div class="chart-card">
          <div class="chart-header">
            <span class="chart-title">待处理事项</span>
          </div>
          <div class="pending-list">
            <div class="pending-item">
              <span class="pending-label">待处理售后</span>
              <span class="pending-value">{{ pendingAfterSale }}</span>
            </div>
            <div class="pending-item">
              <span class="pending-label">待处理定制订单</span>
              <span class="pending-value">{{ pendingCustomOrder }}</span>
            </div>
            <div class="pending-item">
              <span class="pending-label">待发货订单</span>
              <span class="pending-value">{{ pendingShipOrder }}</span>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import * as echarts from 'echarts'

export default {
  name: "Statistics",
  data() {
    return {
      statistics: {},
      days: 7,
      salesData: [],
      statusData: [],
      afterSaleData: [],
      hotProductData: [],
      pendingAfterSale: 0,
      pendingCustomOrder: 0,
      pendingShipOrder: 0,
      salesChart: null,
      statusChart: null,
      afterSaleChart: null,
      hotProductChart: null
    }
  },
  mounted() {
    this.loadStatistics()
    this.loadSalesChart()
    this.loadStatusChart()
    this.loadAfterSaleChart()
    this.loadHotProductChart()
    this.loadPendingCount()
  },
  beforeDestroy() {
    if (this.salesChart) this.salesChart.dispose()
    if (this.statusChart) this.statusChart.dispose()
    if (this.afterSaleChart) this.afterSaleChart.dispose()
    if (this.hotProductChart) this.hotProductChart.dispose()
  },
  methods: {
    loadStatistics() {
      this.$request.get('/orders/statistics').then(res => {
        this.statistics = res.data || {}
      })
    },
    loadSalesChart() {
      this.$request.get('/orders/salesStatistics', { params: { days: this.days } }).then(res => {
        this.salesData = res.data || []
        this.renderSalesChart()
      })
    },
    renderSalesChart() {
      if (!this.salesChart) {
        this.salesChart = echarts.init(this.$refs.salesChart)
      }
      const option = {
        tooltip: { trigger: 'axis' },
        legend: { data: ['订单数', '销售额'] },
        grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
        xAxis: {
          type: 'category',
          data: this.salesData.map(item => item.date)
        },
        yAxis: [
          { type: 'value', name: '订单数' },
          { type: 'value', name: '销售额', position: 'right' }
        ],
        series: [
          {
            name: '订单数',
            type: 'bar',
            data: this.salesData.map(item => item.order_count),
            itemStyle: { color: '#B8860B' }
          },
          {
            name: '销售额',
            type: 'line',
            yAxisIndex: 1,
            data: this.salesData.map(item => item.sales),
            itemStyle: { color: '#5CB85C' }
          }
        ]
      }
      this.salesChart.setOption(option)
    },
    loadStatusChart() {
      this.$request.get('/orders/statusStatistics').then(res => {
        this.statusData = res.data || []
        this.renderStatusChart()
      })
    },
    renderStatusChart() {
      if (!this.statusChart) {
        this.statusChart = echarts.init(this.$refs.statusChart)
      }
      const option = {
        tooltip: { trigger: 'item' },
        legend: { orient: 'vertical', left: 'left' },
        series: [{
          type: 'pie',
          radius: ['40%', '70%'],
          avoidLabelOverlap: false,
          itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
          label: { show: false, position: 'center' },
          emphasis: {
            label: { show: true, fontSize: 20, fontWeight: 'bold' }
          },
          labelLine: { show: false },
          data: this.statusData.map(item => ({
            name: item.status,
            value: item.count
          }))
        }],
        color: ['#E8A23C', '#4A90D9', '#B8860B', '#5CB85C', '#909399']
      }
      this.statusChart.setOption(option)
    },
    loadAfterSaleChart() {
      this.$request.get('/afterSale/typeStatistics').then(res => {
        this.afterSaleData = res.data || []
        this.renderAfterSaleChart()
      })
    },
    renderAfterSaleChart() {
      if (!this.afterSaleChart) {
        this.afterSaleChart = echarts.init(this.$refs.afterSaleChart)
      }
      const option = {
        tooltip: { trigger: 'item' },
        series: [{
          type: 'pie',
          radius: '60%',
          data: this.afterSaleData.map(item => ({
            name: item.type,
            value: item.count
          })),
          emphasis: {
            itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0, 0, 0, 0.5)' }
          }
        }],
        color: ['#D9534F', '#E8A23C', '#4A90D9']
      }
      this.afterSaleChart.setOption(option)
    },
    loadPendingCount() {
      this.$request.get('/afterSale/countPending').then(res => {
        this.pendingAfterSale = res.data || 0
      })
      this.$request.get('/customOrder/countPending').then(res => {
        this.pendingCustomOrder = res.data || 0
      })
      this.$request.get('/orders/countPendingShip').then(res => {
        this.pendingShipOrder = res.data || 0
      })
    },
    loadHotProductChart() {
      this.$request.get('/product/hot', { params: { limit: 10 } }).then(res => {
        this.hotProductData = res.data || []
        this.renderHotProductChart()
      })
    },
    renderHotProductChart() {
      if (!this.hotProductChart) {
        this.hotProductChart = echarts.init(this.$refs.hotProductChart)
      }
      const option = {
        tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
        grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
        xAxis: { type: 'value' },
        yAxis: {
          type: 'category',
          data: this.hotProductData.map(item => item.name).reverse(),
          axisLabel: {
            formatter: function(value) {
              return value.length > 8 ? value.substring(0, 8) + '...' : value
            }
          }
        },
        series: [{
          type: 'bar',
          data: this.hotProductData.map(item => item.sales).reverse(),
          itemStyle: { color: '#B8860B' }
        }]
      }
      this.hotProductChart.setOption(option)
    }
  }
}
</script>

<style scoped>
.statistics-page {
  padding: 10px;
}
.stat-cards {
  margin-bottom: 20px;
}
.stat-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  display: flex;
  align-items: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}
.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  margin-right: 15px;
}
.stat-icon.primary { background: #FDF8F0; color: #B8860B; }
.stat-icon.success { background: #EDF7ED; color: #5CB85C; }
.stat-icon.info { background: #EBF5FF; color: #4A90D9; }
.stat-icon.warning { background: #FFF8E6; color: #E8A23C; }
.stat-value {
  font-size: 24px;
  font-weight: 600;
  color: #2C2C2C;
}
.stat-label {
  font-size: 14px;
  color: #8C8C8C;
  margin-top: 4px;
}
.chart-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}
.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}
.chart-title {
  font-size: 16px;
  font-weight: 500;
  color: #2C2C2C;
}
.pending-list {
  padding: 20px 0;
}
.pending-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  background: #f5f5f5;
  border-radius: 8px;
  margin-bottom: 10px;
}
.pending-label {
  color: #4A4A4A;
}
.pending-value {
  font-size: 24px;
  font-weight: 600;
  color: #B8860B;
}
</style>
