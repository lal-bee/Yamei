<template>
  <div>
    <div class="search">
      <el-input placeholder="活动名称" style="width: 200px" v-model="name"></el-input>
      <el-button type="info" plain style="margin-left: 10px" @click="load(1)">查询</el-button>
      <el-button type="warning" plain @click="reset">重置</el-button>
    </div>

    <div class="operation">
      <el-button type="primary" plain @click="handleAdd">新增活动</el-button>
    </div>

    <div class="table">
      <el-table :data="tableData" stripe>
        <el-table-column prop="id" label="ID" width="70" align="center"></el-table-column>
        <el-table-column label="封面" width="120">
          <template v-slot="scope">
            <el-image v-if="scope.row.coverImage" :src="scope.row.coverImage" 
                      style="width: 80px; height: 50px" fit="cover"></el-image>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="活动名称" min-width="150"></el-table-column>
        <el-table-column prop="description" label="活动描述" min-width="200" show-overflow-tooltip></el-table-column>
        <el-table-column label="折扣" width="120" align="center">
          <template v-slot="scope">
            <span v-if="scope.row.discountType === 'percent'">{{ scope.row.discountValue }}折</span>
            <span v-else>减{{ scope.row.discountValue }}元</span>
          </template>
        </el-table-column>
        <el-table-column label="活动时间" width="180">
          <template v-slot="scope">
            <div>{{ formatDate(scope.row.startTime) }}</div>
            <div>至 {{ formatDate(scope.row.endTime) }}</div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template v-slot="scope">
            <el-tag :type="getStatusType(scope.row)" size="small">{{ getStatusText(scope.row) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="180">
          <template v-slot="scope">
            <el-button size="mini" type="primary" plain @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="mini" type="danger" plain @click="del(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination background @current-change="handleCurrentChange" :current-page="pageNum"
                       :page-size="pageSize" layout="total, prev, pager, next" :total="total">
        </el-pagination>
      </div>
    </div>

    <el-dialog :title="form.id ? '编辑活动' : '新增活动'" :visible.sync="formVisible" width="50%" 
               :close-on-click-modal="false">
      <el-form :model="form" label-width="100px" :rules="rules" ref="formRef">
        <el-form-item label="活动名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入活动名称"></el-input>
        </el-form-item>
        <el-form-item label="活动描述">
          <el-input type="textarea" v-model="form.description" :rows="3" placeholder="活动描述"></el-input>
        </el-form-item>
        <el-form-item label="封面图片">
          <el-upload class="avatar-uploader" :action="$baseUrl + '/files/upload'"
                     :headers="{ token: user.token }" :show-file-list="false" :on-success="handleCoverSuccess">
            <img v-if="form.coverImage" :src="form.coverImage" class="cover-img">
            <i v-else class="el-icon-plus avatar-uploader-icon"></i>
          </el-upload>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="折扣类型">
              <el-select v-model="form.discountType" style="width: 100%">
                <el-option label="折扣" value="percent"></el-option>
                <el-option label="满减" value="amount"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="折扣值">
              <el-input-number v-model="form.discountValue" :min="0" :precision="2" style="width: 100%"></el-input-number>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="活动时间" prop="timeRange">
          <el-date-picker v-model="form.timeRange" type="datetimerange" range-separator="至"
                          start-placeholder="开始时间" end-placeholder="结束时间" style="width: 100%"
                          value-format="yyyy-MM-dd HH:mm:ss"></el-date-picker>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" 
                     active-text="启用" inactive-text="禁用"></el-switch>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="formVisible = false">取 消</el-button>
        <el-button type="primary" @click="save">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: "Promotion",
  data() {
    return {
      tableData: [],
      pageNum: 1,
      pageSize: 10,
      total: 0,
      name: null,
      formVisible: false,
      form: {},
      user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
      rules: {
        name: [{ required: true, message: '请输入活动名称', trigger: 'blur' }],
        timeRange: [{ required: true, message: '请选择活动时间', trigger: 'change' }]
      }
    }
  },
  created() {
    this.load(1)
  },
  methods: {
    formatDate(date) {
      if (!date) return ''
      return date.substring(0, 16)
    },
    getStatusType(row) {
      if (row.status === 0) return 'info'
      const now = new Date()
      const start = new Date(row.startTime)
      const end = new Date(row.endTime)
      if (now < start) return 'warning'
      if (now > end) return 'info'
      return 'success'
    },
    getStatusText(row) {
      if (row.status === 0) return '已禁用'
      const now = new Date()
      const start = new Date(row.startTime)
      const end = new Date(row.endTime)
      if (now < start) return '未开始'
      if (now > end) return '已结束'
      return '进行中'
    },
    handleAdd() {
      this.form = { status: 1, discountType: 'percent', discountValue: 9 }
      this.formVisible = true
    },
    handleEdit(row) {
      this.form = JSON.parse(JSON.stringify(row))
      this.form.timeRange = [row.startTime, row.endTime]
      this.formVisible = true
    },
    save() {
      this.$refs.formRef.validate((valid) => {
        if (valid) {
          if (this.form.timeRange) {
            this.form.startTime = this.form.timeRange[0]
            this.form.endTime = this.form.timeRange[1]
          }
          this.$request({
            url: this.form.id ? '/promotion/update' : '/promotion/add',
            method: this.form.id ? 'PUT' : 'POST',
            data: this.form
          }).then(res => {
            if (res.code === '200') {
              this.$message.success('保存成功')
              this.load(1)
              this.formVisible = false
            } else {
              this.$message.error(res.msg)
            }
          })
        }
      })
    },
    del(id) {
      this.$confirm('您确定删除吗？', '确认删除', { type: "warning" }).then(() => {
        this.$request.delete('/promotion/delete/' + id).then(res => {
          if (res.code === '200') {
            this.$message.success('删除成功')
            this.load(1)
          }
        })
      }).catch(() => {})
    },
    load(pageNum) {
      if (pageNum) this.pageNum = pageNum
      this.$request.get('/promotion/selectPage', {
        params: { pageNum: this.pageNum, pageSize: this.pageSize, name: this.name }
      }).then(res => {
        this.tableData = res.data?.list
        this.total = res.data?.total
      })
    },
    reset() {
      this.name = null
      this.load(1)
    },
    handleCurrentChange(pageNum) {
      this.load(pageNum)
    },
    handleCoverSuccess(response) {
      this.form.coverImage = response.data
      this.$forceUpdate()
    }
  }
}
</script>

<style scoped>
.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 200px;
  height: 120px;
  line-height: 120px;
  text-align: center;
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
}
.cover-img {
  width: 200px;
  height: 120px;
  object-fit: cover;
  border-radius: 6px;
}
</style>
