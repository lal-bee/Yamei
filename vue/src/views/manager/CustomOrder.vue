<template>
  <div>
    <div class="search">
      <el-input placeholder="订单编号" style="width: 180px" v-model="orderNo"></el-input>
      <el-select v-model="status" placeholder="订单状态" style="width: 120px; margin-left: 10px" clearable>
        <el-option label="待审核" value="待审核"></el-option>
        <el-option label="审核通过" value="审核通过"></el-option>
        <el-option label="生产中" value="生产中"></el-option>
        <el-option label="质检中" value="质检中"></el-option>
        <el-option label="已发货" value="已发货"></el-option>
        <el-option label="已完成" value="已完成"></el-option>
        <el-option label="已拒绝" value="已拒绝"></el-option>
      </el-select>
      <el-button type="info" plain style="margin-left: 10px" @click="load(1)">查询</el-button>
      <el-button type="warning" plain @click="reset">重置</el-button>
    </div>

    <div class="table">
      <el-table :data="tableData" stripe>
        <el-table-column prop="orderNo" label="订单编号" width="200"></el-table-column>
        <el-table-column prop="userName" label="用户" width="100"></el-table-column>
        <el-table-column prop="material" label="材质" width="100"></el-table-column>
        <el-table-column prop="size" label="尺寸" width="120"></el-table-column>
        <el-table-column prop="style" label="风格" width="100"></el-table-column>
        <el-table-column prop="description" label="需求描述" min-width="150" show-overflow-tooltip></el-table-column>
        <el-table-column label="报价" width="100" align="right">
          <template v-slot="scope">
            <span v-if="scope.row.price" style="color: #f56c6c; font-weight: bold">¥{{ scope.row.price }}</span>
            <span v-else style="color: #999">待报价</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template v-slot="scope">
            <el-tag :type="getStatusType(scope.row.status)" size="small">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="160"></el-table-column>
        <el-table-column label="操作" align="center" width="250">
          <template v-slot="scope">
            <el-button size="mini" type="info" plain @click="handleDetail(scope.row)">详情</el-button>
            <el-button v-if="scope.row.status === '待审核'" size="mini" type="success" plain 
                       @click="handleApprove(scope.row)">审核</el-button>
            <el-button v-if="['审核通过', '生产中', '质检中'].includes(scope.row.status)" 
                       size="mini" type="primary" plain @click="handleProgress(scope.row)">更新进度</el-button>
            <el-button v-if="scope.row.status === '质检中'" size="mini" type="warning" plain 
                       @click="handleShip(scope.row)">发货</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination background @current-change="handleCurrentChange" :current-page="pageNum"
                       :page-size="pageSize" layout="total, prev, pager, next" :total="total">
        </el-pagination>
      </div>
    </div>

    <!-- 详情弹窗 -->
    <el-dialog title="定制订单详情" :visible.sync="detailVisible" width="60%">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单编号">{{ detail.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="用户">{{ detail.userName }}</el-descriptions-item>
        <el-descriptions-item label="材质">{{ detail.material }}</el-descriptions-item>
        <el-descriptions-item label="尺寸">{{ detail.size }}</el-descriptions-item>
        <el-descriptions-item label="风格">{{ detail.style }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(detail.status)">{{ detail.status }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="报价">
          <span v-if="detail.price" style="color: #f56c6c; font-size: 18px">¥{{ detail.price }}</span>
          <span v-else>待报价</span>
        </el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ detail.createTime }}</el-descriptions-item>
        <el-descriptions-item label="需求描述" :span="2">{{ detail.description }}</el-descriptions-item>
        <el-descriptions-item label="收货人">{{ detail.receiver }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ detail.phone }}</el-descriptions-item>
        <el-descriptions-item label="收货地址" :span="2">{{ detail.address }}</el-descriptions-item>
        <el-descriptions-item label="管理员备注" :span="2">{{ detail.adminRemark || '无' }}</el-descriptions-item>
      </el-descriptions>
      <div v-if="detail.images" style="margin-top: 20px">
        <h4>示例图片</h4>
        <div style="display: flex; flex-wrap: wrap; gap: 10px; margin-top: 10px">
          <el-image v-for="(img, index) in detail.images.split(',')" :key="index"
                    :src="img" style="width: 100px; height: 100px" fit="cover"
                    :preview-src-list="detail.images.split(',')"></el-image>
        </div>
      </div>
    </el-dialog>

    <!-- 审核弹窗 -->
    <el-dialog title="审核定制订单" :visible.sync="approveVisible" width="40%">
      <el-form :model="approveForm" label-width="100px">
        <el-form-item label="审核结果">
          <el-radio-group v-model="approveForm.result">
            <el-radio label="approve">通过</el-radio>
            <el-radio label="reject">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="approveForm.result === 'approve'" label="报价">
          <el-input-number v-model="approveForm.price" :min="0" :precision="2" style="width: 200px"></el-input-number>
        </el-form-item>
        <el-form-item label="备注">
          <el-input type="textarea" v-model="approveForm.adminRemark" :rows="3" placeholder="审核备注"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="approveVisible = false">取 消</el-button>
        <el-button type="primary" @click="confirmApprove">确 定</el-button>
      </div>
    </el-dialog>

    <!-- 更新进度弹窗 -->
    <el-dialog title="更新生产进度" :visible.sync="progressVisible" width="40%">
      <el-form :model="progressForm" label-width="100px">
        <el-form-item label="当前状态">
          <el-tag>{{ currentOrder.status }}</el-tag>
        </el-form-item>
        <el-form-item label="更新为">
          <el-select v-model="progressForm.status" style="width: 100%">
            <el-option v-if="currentOrder.status === '审核通过'" label="生产中" value="生产中"></el-option>
            <el-option v-if="currentOrder.status === '生产中'" label="质检中" value="质检中"></el-option>
            <el-option v-if="currentOrder.status === '质检中'" label="已完成" value="已完成"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input type="textarea" v-model="progressForm.adminRemark" :rows="3" placeholder="进度备注"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="progressVisible = false">取 消</el-button>
        <el-button type="primary" @click="confirmProgress">确 定</el-button>
      </div>
    </el-dialog>

    <!-- 发货弹窗 -->
    <el-dialog title="定制订单发货" :visible.sync="shipVisible" width="40%">
      <el-form :model="shipForm" label-width="100px" :rules="shipRules" ref="shipFormRef">
        <el-form-item label="物流公司" prop="company">
          <el-select v-model="shipForm.company" placeholder="请选择物流公司" style="width: 100%">
            <el-option label="顺丰速运" value="顺丰速运"></el-option>
            <el-option label="德邦物流" value="德邦物流"></el-option>
            <el-option label="中通快递" value="中通快递"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="物流单号" prop="trackingNo">
          <el-input v-model="shipForm.trackingNo" placeholder="请输入物流单号"></el-input>
        </el-form-item>
        <el-form-item label="物流备注">
          <el-input type="textarea" v-model="shipForm.content" :rows="3"></el-input>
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
  name: "CustomOrder",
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
      approveVisible: false,
      approveForm: { result: 'approve' },
      progressVisible: false,
      progressForm: {},
      shipVisible: false,
      shipForm: {},
      currentOrder: {},
      shipRules: {
        company: [{ required: true, message: '请选择物流公司', trigger: 'change' }],
        trackingNo: [{ required: true, message: '请输入物流单号', trigger: 'blur' }]
      }
    }
  },
  created() {
    this.load(1)
  },
  methods: {
    getStatusType(status) {
      const map = {
        '待审核': 'warning',
        '审核通过': 'primary',
        '生产中': '',
        '质检中': '',
        '已发货': 'success',
        '已完成': 'success',
        '已拒绝': 'danger'
      }
      return map[status] || ''
    },
    handleDetail(row) {
      this.detail = row
      this.detailVisible = true
    },
    handleApprove(row) {
      this.currentOrder = row
      this.approveForm = { result: 'approve', price: null, adminRemark: '' }
      this.approveVisible = true
    },
    confirmApprove() {
      if (this.approveForm.result === 'approve') {
        this.$request.put('/customOrder/approve/' + this.currentOrder.id, {
          price: this.approveForm.price,
          adminRemark: this.approveForm.adminRemark
        }).then(res => {
          if (res.code === '200') {
            this.$message.success('审核通过')
            this.approveVisible = false
            this.load()
          } else {
            this.$message.error(res.msg)
          }
        })
      } else {
        this.$request.put('/customOrder/reject/' + this.currentOrder.id, {
          adminRemark: this.approveForm.adminRemark
        }).then(res => {
          if (res.code === '200') {
            this.$message.success('已拒绝')
            this.approveVisible = false
            this.load()
          } else {
            this.$message.error(res.msg)
          }
        })
      }
    },
    handleProgress(row) {
      this.currentOrder = row
      this.progressForm = { status: '', adminRemark: '' }
      this.progressVisible = true
    },
    confirmProgress() {
      this.$request.put('/customOrder/progress/' + this.currentOrder.id, this.progressForm).then(res => {
        if (res.code === '200') {
          this.$message.success('进度已更新')
          this.progressVisible = false
          this.load()
        } else {
          this.$message.error(res.msg)
        }
      })
    },
    handleShip(row) {
      this.currentOrder = row
      this.shipForm = {}
      this.shipVisible = true
    },
    confirmShip() {
      this.$refs.shipFormRef.validate((valid) => {
        if (valid) {
          this.$request.put('/customOrder/ship/' + this.currentOrder.id, this.shipForm).then(res => {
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
    load(pageNum) {
      if (pageNum) this.pageNum = pageNum
      this.$request.get('/customOrder/selectPage', {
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
