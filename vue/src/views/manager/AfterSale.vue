<template>
  <div>
    <div class="search">
      <el-input placeholder="订单编号" style="width: 180px" v-model="orderNo"></el-input>
      <el-select v-model="type" placeholder="售后类型" style="width: 120px; margin-left: 10px" clearable>
        <el-option label="退款" value="退款"></el-option>
        <el-option label="退货退款" value="退货退款"></el-option>
        <el-option label="换货" value="换货"></el-option>
        <el-option label="维修" value="维修"></el-option>
      </el-select>
      <el-select v-model="status" placeholder="处理状态" style="width: 120px; margin-left: 10px" clearable>
        <el-option label="待处理" value="待处理"></el-option>
        <el-option label="处理中" value="处理中"></el-option>
        <el-option label="已完成" value="已完成"></el-option>
        <el-option label="已拒绝" value="已拒绝"></el-option>
      </el-select>
      <el-button type="info" plain style="margin-left: 10px" @click="load(1)">查询</el-button>
      <el-button type="warning" plain @click="reset">重置</el-button>
    </div>

    <div class="table">
      <el-table :data="tableData" stripe>
        <el-table-column prop="id" label="ID" width="70" align="center"></el-table-column>
        <el-table-column prop="orderNo" label="订单编号" width="200"></el-table-column>
        <el-table-column prop="userName" label="用户" width="100"></el-table-column>
        <el-table-column label="售后类型" width="100" align="center">
          <template v-slot="scope">
            <el-tag :type="getTypeTag(scope.row.type)" size="small">{{ scope.row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="问题描述" min-width="200" show-overflow-tooltip></el-table-column>
        <el-table-column label="凭证图片" width="120" align="center">
          <template v-slot="scope">
            <el-image v-if="scope.row.images" :src="scope.row.images.split(',')[0]" 
                      style="width: 50px; height: 50px" fit="cover"
                      :preview-src-list="scope.row.images.split(',')"></el-image>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template v-slot="scope">
            <el-tag :type="getStatusType(scope.row.status)" size="small">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="160"></el-table-column>
        <el-table-column label="操作" align="center" width="180">
          <template v-slot="scope">
            <el-button size="mini" type="info" plain @click="handleDetail(scope.row)">详情</el-button>
            <el-button v-if="scope.row.status === '待处理' || scope.row.status === '处理中'" 
                       size="mini" type="primary" plain @click="handleProcess(scope.row)">处理</el-button>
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
    <el-dialog title="售后详情" :visible.sync="detailVisible" width="50%">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单编号">{{ detail.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="用户">{{ detail.userName }}</el-descriptions-item>
        <el-descriptions-item label="售后类型">
          <el-tag :type="getTypeTag(detail.type)">{{ detail.type }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(detail.status)">{{ detail.status }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ detail.createTime }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ detail.updateTime }}</el-descriptions-item>
        <el-descriptions-item label="问题描述" :span="2">{{ detail.reason }}</el-descriptions-item>
        <el-descriptions-item label="处理备注" :span="2">{{ detail.adminRemark || '无' }}</el-descriptions-item>
      </el-descriptions>
      <div v-if="detail.images" style="margin-top: 20px">
        <h4>凭证图片</h4>
        <div style="display: flex; flex-wrap: wrap; gap: 10px; margin-top: 10px">
          <el-image v-for="(img, index) in detail.images.split(',')" :key="index"
                    :src="img" style="width: 100px; height: 100px" fit="cover"
                    :preview-src-list="detail.images.split(',')"></el-image>
        </div>
      </div>
    </el-dialog>

    <!-- 处理弹窗 -->
    <el-dialog title="处理售后" :visible.sync="processVisible" width="40%">
      <el-form :model="processForm" label-width="100px">
        <el-form-item label="当前状态">
          <el-tag :type="getStatusType(currentRow.status)">{{ currentRow.status }}</el-tag>
        </el-form-item>
        <el-form-item label="处理结果">
          <el-select v-model="processForm.status" style="width: 100%">
            <el-option label="处理中" value="处理中"></el-option>
            <el-option label="已完成" value="已完成"></el-option>
            <el-option label="已拒绝" value="已拒绝"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="处理备注">
          <el-input type="textarea" v-model="processForm.adminRemark" :rows="4" 
                    placeholder="请输入处理说明"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="processVisible = false">取 消</el-button>
        <el-button type="primary" @click="confirmProcess">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: "AfterSale",
  data() {
    return {
      tableData: [],
      pageNum: 1,
      pageSize: 10,
      total: 0,
      orderNo: null,
      type: null,
      status: null,
      detailVisible: false,
      detail: {},
      processVisible: false,
      processForm: {},
      currentRow: {}
    }
  },
  created() {
    this.load(1)
  },
  methods: {
    getTypeTag(type) {
      const map = { '退款': 'danger', '退货退款': 'danger', '换货': 'warning', '维修': 'primary' }
      return map[type] || ''
    },
    getStatusType(status) {
      const map = { '待处理': 'warning', '处理中': 'primary', '已完成': 'success', '已拒绝': 'danger' }
      return map[status] || ''
    },
    handleDetail(row) {
      this.detail = row
      this.detailVisible = true
    },
    handleProcess(row) {
      this.currentRow = row
      this.processForm = { status: '处理中', adminRemark: '' }
      this.processVisible = true
    },
    confirmProcess() {
      this.$request.put('/afterSale/process/' + this.currentRow.id, this.processForm).then(res => {
        if (res.code === '200') {
          this.$message.success('处理成功')
          this.processVisible = false
          this.load()
        } else {
          this.$message.error(res.msg)
        }
      })
    },
    load(pageNum) {
      if (pageNum) this.pageNum = pageNum
      this.$request.get('/afterSale/selectPage', {
        params: { pageNum: this.pageNum, pageSize: this.pageSize, orderNo: this.orderNo, 
                  type: this.type, status: this.status }
      }).then(res => {
        this.tableData = res.data?.list
        this.total = res.data?.total
      })
    },
    reset() {
      this.orderNo = null
      this.type = null
      this.status = null
      this.load(1)
    },
    handleCurrentChange(pageNum) {
      this.load(pageNum)
    }
  }
}
</script>
