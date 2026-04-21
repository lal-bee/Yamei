<template>
  <div>
    <div class="search">
      <el-input placeholder="订单编号" style="width: 180px" v-model="orderNo"></el-input>
      <el-select v-model="status" placeholder="订单状态" style="width: 120px; margin-left: 10px" clearable>
        <el-option label="待付款" value="待付款"></el-option>
        <el-option label="待发货" value="待发货"></el-option>
        <el-option label="已发货" value="已发货"></el-option>
        <el-option label="已完成" value="已完成"></el-option>
        <el-option label="已取消" value="已取消"></el-option>
      </el-select>
      <el-button type="info" plain style="margin-left: 10px" @click="load(1)">查询</el-button>
      <el-button type="warning" plain @click="reset">重置</el-button>
    </div>

    <div class="table">
      <el-table :data="tableData" stripe>
        <el-table-column prop="orderNo" label="订单编号" width="200"></el-table-column>
        <el-table-column prop="userName" label="用户" width="100"></el-table-column>
        <el-table-column label="商品信息" min-width="250">
          <template v-slot="scope">
            <div v-for="item in scope.row.orderItems" :key="item.id" class="order-item">
              <el-image :src="item.productImage" style="width: 40px; height: 40px" fit="cover"></el-image>
              <span class="item-name">{{ item.productName }}</span>
              <span class="item-count">x{{ item.quantity }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="总金额" width="100" align="right">
          <template v-slot="scope">
            <span style="color: #f56c6c; font-weight: bold">¥{{ scope.row.totalAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column label="支付状态" width="100" align="center">
          <template v-slot="scope">
            <el-tag :type="scope.row.payStatus === 1 ? 'success' : 'warning'" size="small">
              {{ scope.row.payStatus === 1 ? '已支付' : '未支付' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="订单状态" width="100" align="center">
          <template v-slot="scope">
            <el-tag :type="getStatusType(scope.row.status)" size="small">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" width="160"></el-table-column>
        <el-table-column label="操作" align="center" width="260">
          <template v-slot="scope">
            <el-button size="mini" type="info" plain @click="handleDetail(scope.row)">详情</el-button>
            <el-button v-if="scope.row.status === '待发货'" size="mini" type="primary" plain 
                       @click="handleShip(scope.row)">发货</el-button>
            <el-button v-if="['已发货', '已完成'].includes(scope.row.status)" 
                       size="mini" type="warning" plain @click="handleAfterSale(scope.row)">售后</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination background @current-change="handleCurrentChange" :current-page="pageNum"
                       :page-size="pageSize" layout="total, prev, pager, next" :total="total">
        </el-pagination>
      </div>
    </div>

    <!-- 订单详情弹窗 -->
    <el-dialog title="订单详情" :visible.sync="detailVisible" width="60%">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单编号">{{ detail.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="用户">{{ detail.userName }}</el-descriptions-item>
        <el-descriptions-item label="收货人">{{ detail.receiver }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ detail.phone }}</el-descriptions-item>
        <el-descriptions-item label="收货地址" :span="2">{{ detail.address }}</el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <el-tag :type="getStatusType(detail.status)">{{ detail.status }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="支付状态">
          <el-tag :type="detail.payStatus === 1 ? 'success' : 'warning'">
            {{ detail.payStatus === 1 ? '已支付' : '未支付' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="订单金额">
          <span style="color: #f56c6c; font-size: 18px; font-weight: bold">¥{{ detail.totalAmount }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="下单时间">{{ detail.createTime }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detail.remark || '无' }}</el-descriptions-item>
      </el-descriptions>
      <h4 style="margin: 20px 0 10px">商品信息</h4>
      <el-table :data="detail.orderItems" border size="small">
        <el-table-column label="商品" min-width="200">
          <template v-slot="scope">
            <div style="display: flex; align-items: center">
              <el-image :src="scope.row.productImage" style="width: 50px; height: 50px; margin-right: 10px" fit="cover"></el-image>
              <span>{{ scope.row.productName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="specification" label="规格" width="120"></el-table-column>
        <el-table-column prop="price" label="单价" width="100" align="right">
          <template v-slot="scope">¥{{ scope.row.price }}</template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="80" align="center"></el-table-column>
      </el-table>
      <div v-if="detail.logistics" style="margin-top: 20px">
        <h4>物流信息</h4>
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="物流公司">{{ detail.logistics.company }}</el-descriptions-item>
          <el-descriptions-item label="物流单号">{{ detail.logistics.trackingNo }}</el-descriptions-item>
          <el-descriptions-item label="物流详情" :span="2">{{ detail.logistics.content }}</el-descriptions-item>
        </el-descriptions>
      </div>
      <div v-if="detailAfterSaleList.length" style="margin-top: 20px">
        <h4>售后记录</h4>
        <el-table :data="detailAfterSaleList" border size="small" style="margin-top: 10px">
          <el-table-column prop="type" label="类型" width="100" align="center">
            <template v-slot="scope">
              <el-tag :type="getAfterSaleTypeTag(scope.row.type)" size="mini">{{ scope.row.type }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="reason" label="原因" min-width="150" show-overflow-tooltip></el-table-column>
          <el-table-column prop="status" label="状态" width="90" align="center">
            <template v-slot="scope">
              <el-tag :type="getAfterSaleStatusType(scope.row.status)" size="mini">{{ scope.row.status }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="adminRemark" label="处理备注" min-width="120" show-overflow-tooltip></el-table-column>
          <el-table-column prop="createTime" label="申请时间" width="150"></el-table-column>
          <el-table-column label="操作" width="80" align="center">
            <template v-slot="scope">
              <el-button v-if="scope.row.status === '待处理' || scope.row.status === '处理中'"
                         size="mini" type="primary" plain @click="handleProcessAfterSale(scope.row)">处理</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>

    <!-- 售后列表弹窗 -->
    <el-dialog title="订单售后" :visible.sync="afterSaleVisible" width="60%">
      <el-table :data="afterSaleList" border>
        <el-table-column prop="id" label="ID" width="60" align="center"></el-table-column>
        <el-table-column prop="type" label="售后类型" width="100" align="center">
          <template v-slot="scope">
            <el-tag :type="getAfterSaleTypeTag(scope.row.type)" size="small">{{ scope.row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="问题描述" min-width="200" show-overflow-tooltip></el-table-column>
        <el-table-column label="凭证" width="80" align="center">
          <template v-slot="scope">
            <el-image v-if="scope.row.images" :src="scope.row.images.split(',')[0]"
                      style="width: 40px; height: 40px" fit="cover"
                      :preview-src-list="scope.row.images.split(',')"></el-image>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template v-slot="scope">
            <el-tag :type="getAfterSaleStatusType(scope.row.status)" size="small">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="adminRemark" label="处理备注" min-width="120" show-overflow-tooltip></el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="150"></el-table-column>
        <el-table-column label="操作" width="80" align="center">
          <template v-slot="scope">
            <el-button v-if="scope.row.status === '待处理' || scope.row.status === '处理中'"
                       size="mini" type="primary" plain @click="handleProcessAfterSale(scope.row)">处理</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div v-if="!afterSaleList.length" style="text-align: center; padding: 40px; color: #999">
        该订单暂无售后申请
      </div>
    </el-dialog>

    <!-- 售后处理弹窗 -->
    <el-dialog title="处理售后" :visible.sync="afterSaleProcessVisible" width="40%" append-to-body>
      <el-form :model="afterSaleProcessForm" label-width="100px">
        <el-form-item label="售后类型">
          <el-tag :type="getAfterSaleTypeTag(currentAfterSale.type)">{{ currentAfterSale.type }}</el-tag>
        </el-form-item>
        <el-form-item label="问题描述">
          <span>{{ currentAfterSale.reason }}</span>
        </el-form-item>
        <el-form-item label="当前状态">
          <el-tag :type="getAfterSaleStatusType(currentAfterSale.status)">{{ currentAfterSale.status }}</el-tag>
        </el-form-item>
        <el-form-item label="处理结果">
          <el-select v-model="afterSaleProcessForm.status" style="width: 100%">
            <el-option label="处理中" value="处理中"></el-option>
            <el-option label="已完成" value="已完成"></el-option>
            <el-option label="已拒绝" value="已拒绝"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="处理备注">
          <el-input type="textarea" v-model="afterSaleProcessForm.adminRemark" :rows="4"
                    placeholder="请输入处理说明"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="afterSaleProcessVisible = false">取 消</el-button>
        <el-button type="primary" @click="confirmAfterSaleProcess">确 定</el-button>
      </div>
    </el-dialog>

    <!-- 发货弹窗 -->
    <el-dialog title="订单发货" :visible.sync="shipVisible" width="40%">
      <el-form :model="shipForm" label-width="100px" :rules="shipRules" ref="shipFormRef">
        <el-form-item label="物流公司" prop="company">
          <el-select v-model="shipForm.company" placeholder="请选择物流公司" style="width: 100%">
            <el-option label="顺丰速运" value="顺丰速运"></el-option>
            <el-option label="中通快递" value="中通快递"></el-option>
            <el-option label="圆通速递" value="圆通速递"></el-option>
            <el-option label="韵达快递" value="韵达快递"></el-option>
            <el-option label="申通快递" value="申通快递"></el-option>
            <el-option label="德邦物流" value="德邦物流"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="物流单号" prop="trackingNo">
          <el-input v-model="shipForm.trackingNo" placeholder="请输入物流单号"></el-input>
        </el-form-item>
        <el-form-item label="物流备注">
          <el-input type="textarea" v-model="shipForm.content" :rows="3" placeholder="物流备注信息"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="shipVisible = false">取 消</el-button>
        <el-button type="primary" @click="confirmShip">确认发货</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: "Orders",
  data() {
    return {
      tableData: [],
      pageNum: 1,
      pageSize: 10,
      total: 0,
      orderNo: null,
      status: null,
      detailVisible: false,
      detail: {},
      detailAfterSaleList: [],
      shipVisible: false,
      shipForm: {},
      currentOrderId: null,
      shipRules: {
        company: [{ required: true, message: '请选择物流公司', trigger: 'change' }],
        trackingNo: [{ required: true, message: '请输入物流单号', trigger: 'blur' }]
      },
      afterSaleVisible: false,
      afterSaleList: [],
      afterSaleProcessVisible: false,
      afterSaleProcessForm: {},
      currentAfterSale: {},
      currentOrderForAfterSale: null
    }
  },
  created() {
    this.load(1)
  },
  methods: {
    getStatusType(status) {
      const map = {
        '待付款': 'warning',
        '待发货': 'primary',
        '已发货': '',
        '已完成': 'success',
        '已取消': 'info'
      }
      return map[status] || ''
    },
    getAfterSaleTypeTag(type) {
      const map = { '退款': 'danger', '退货退款': 'danger', '换货': 'warning', '维修': 'primary' }
      return map[type] || ''
    },
    getAfterSaleStatusType(status) {
      const map = { '待处理': 'warning', '处理中': 'primary', '已完成': 'success', '已拒绝': 'danger' }
      return map[status] || ''
    },
    handleDetail(row) {
      this.$request.get('/orders/selectById/' + row.id).then(res => {
        this.detail = res.data
        this.detailAfterSaleList = []
        this.detailVisible = true
        this.loadDetailAfterSale(row.id)
      })
    },
    loadDetailAfterSale(orderId) {
      if (!orderId) return
      this.$request.get('/afterSale/selectAll', { params: { orderId } }).then(res => {
        this.detailAfterSaleList = res.data || []
      }).catch(() => {})
    },
    handleShip(row) {
      this.currentOrderId = row.id
      this.shipForm = {}
      this.shipVisible = true
    },
    confirmShip() {
      this.$refs.shipFormRef.validate((valid) => {
        if (valid) {
          this.$request.put('/orders/ship/' + this.currentOrderId, this.shipForm).then(res => {
            if (res.code === '200') {
              this.$message.success('发货成功')
              this.shipVisible = false
              this.load()
            } else {
              this.$message.error(res.msg)
            }
          })
        }
      })
    },
    handleAfterSale(row) {
      this.currentOrderForAfterSale = row
      this.$request.get('/afterSale/selectAll', { params: { orderId: row.id } }).then(res => {
        this.afterSaleList = res.data || []
        this.afterSaleVisible = true
      })
    },
    handleProcessAfterSale(row) {
      this.currentAfterSale = row
      this.afterSaleProcessForm = { status: '处理中', adminRemark: '' }
      this.afterSaleProcessVisible = true
    },
    confirmAfterSaleProcess() {
      this.$request.put('/afterSale/process/' + this.currentAfterSale.id, this.afterSaleProcessForm).then(res => {
        if (res.code === '200') {
          this.$message.success('处理成功')
          this.afterSaleProcessVisible = false
          if (this.afterSaleVisible && this.currentOrderForAfterSale) {
            this.handleAfterSale(this.currentOrderForAfterSale)
          }
          if (this.detailVisible && this.detail.id) {
            this.loadDetailAfterSale(this.detail.id)
          }
        } else {
          this.$message.error(res.msg)
        }
      })
    },
    load(pageNum) {
      if (pageNum) this.pageNum = pageNum
      this.$request.get('/orders/selectPage', {
        params: { pageNum: this.pageNum, pageSize: this.pageSize, orderNo: this.orderNo, status: this.status }
      }).then(res => {
        this.tableData = res.data?.list
        this.total = res.data?.total
      })
    },
    reset() {
      this.orderNo = null
      this.status = null
      this.load(1)
    },
    handleCurrentChange(pageNum) {
      this.load(pageNum)
    }
  }
}
</script>

<style scoped>
.order-item {
  display: flex;
  align-items: center;
  margin-bottom: 5px;
}
.order-item:last-child {
  margin-bottom: 0;
}
.item-name {
  flex: 1;
  margin-left: 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.item-count {
  color: #999;
  margin-left: 10px;
}
</style>
