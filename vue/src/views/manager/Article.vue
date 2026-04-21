<template>
  <div>
    <div class="search">
      <el-input placeholder="请输入标题" style="width: 200px" v-model="title"></el-input>
      <el-select v-model="categoryId" placeholder="选择分类" style="width: 150px; margin-left: 10px" clearable>
        <el-option v-for="item in categoryList" :key="item.id" :label="item.name" :value="item.id"></el-option>
      </el-select>
      <el-button type="info" plain style="margin-left: 10px" @click="load(1)">查询</el-button>
      <el-button type="warning" plain @click="reset">重置</el-button>
    </div>

    <div class="operation">
      <el-button type="primary" plain @click="handleAdd">新增文章</el-button>
      <el-button type="danger" plain @click="delBatch">批量删除</el-button>
    </div>

    <div class="table">
      <el-table :data="tableData" stripe @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center"></el-table-column>
        <el-table-column prop="id" label="ID" width="70" align="center"></el-table-column>
        <el-table-column label="封面" width="120">
          <template v-slot="scope">
            <el-image v-if="scope.row.coverImage" :src="scope.row.coverImage" 
                      style="width: 80px; height: 50px" fit="cover"></el-image>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip></el-table-column>
        <el-table-column prop="categoryName" label="分类" width="100"></el-table-column>
        <el-table-column prop="views" label="浏览量" width="80" align="center"></el-table-column>
        <el-table-column label="状态" width="80" align="center">
          <template v-slot="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'" size="small">
              {{ scope.row.status === 1 ? '发布' : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160"></el-table-column>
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

    <el-dialog :title="form.id ? '编辑文章' : '新增文章'" :visible.sync="formVisible" width="70%" 
               :close-on-click-modal="false" destroy-on-close>
      <el-form :model="form" label-width="100px" :rules="rules" ref="formRef">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="标题" prop="title">
              <el-input v-model="form.title" placeholder="请输入文章标题"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分类" prop="categoryId">
              <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
                <el-option v-for="item in categoryList" :key="item.id" :label="item.name" :value="item.id"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="封面图片">
          <el-upload class="avatar-uploader" :action="$baseUrl + '/files/upload'"
                     :headers="{ token: user.token }" :show-file-list="false" :on-success="handleCoverSuccess">
            <img v-if="form.coverImage" :src="form.coverImage" class="cover-img">
            <i v-else class="el-icon-plus avatar-uploader-icon"></i>
          </el-upload>
        </el-form-item>
        <el-form-item label="文章内容" prop="content">
          <div ref="editor" style="width: 100%"></div>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">发布</el-radio>
            <el-radio :label="0">草稿</el-radio>
          </el-radio-group>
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
import E from 'wangeditor'

export default {
  name: "Article",
  data() {
    return {
      tableData: [],
      pageNum: 1,
      pageSize: 10,
      total: 0,
      title: null,
      categoryId: null,
      formVisible: false,
      form: {},
      categoryList: [],
      editor: null,
      user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
      rules: {
        title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
        categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }]
      },
      ids: []
    }
  },
  created() {
    this.loadCategories()
    this.load(1)
  },
  methods: {
    loadCategories() {
      this.$request.get('/articleCategory/selectAllEnabled').then(res => {
        this.categoryList = res.data || []
      })
    },
    initEditor() {
      this.$nextTick(() => {
        if (this.editor) {
          this.editor.destroy()
        }
        this.editor = new E(this.$refs.editor)
        this.editor.config.uploadImgServer = this.$baseUrl + '/files/upload'
        this.editor.config.uploadImgHeaders = { token: this.user.token }
        this.editor.config.uploadFileName = 'file'
        this.editor.config.uploadImgHooks = {
          customInsert: (insertImgFn, result) => {
            insertImgFn(result.data)
          }
        }
        this.editor.config.height = 300
        this.editor.create()
        if (this.form.content) {
          this.editor.txt.html(this.form.content)
        }
      })
    },
    handleAdd() {
      this.form = { status: 1 }
      this.formVisible = true
      this.initEditor()
    },
    handleEdit(row) {
      this.$request.get('/article/selectByIdNoView/' + row.id).then(res => {
        this.form = res.data
        this.formVisible = true
        this.initEditor()
      })
    },
    save() {
      this.form.content = this.editor.txt.html()
      this.$refs.formRef.validate((valid) => {
        if (valid) {
          this.$request({
            url: this.form.id ? '/article/update' : '/article/add',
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
        this.$request.delete('/article/delete/' + id).then(res => {
          if (res.code === '200') {
            this.$message.success('删除成功')
            this.load(1)
          }
        })
      }).catch(() => {})
    },
    handleSelectionChange(rows) {
      this.ids = rows.map(v => v.id)
    },
    delBatch() {
      if (!this.ids.length) {
        this.$message.warning('请选择数据')
        return
      }
      this.$confirm('您确定批量删除吗？', '确认删除', { type: "warning" }).then(() => {
        this.$request.delete('/article/delete/batch', { data: this.ids }).then(res => {
          if (res.code === '200') {
            this.$message.success('删除成功')
            this.load(1)
          }
        })
      }).catch(() => {})
    },
    load(pageNum) {
      if (pageNum) this.pageNum = pageNum
      this.$request.get('/article/selectPage', {
        params: { pageNum: this.pageNum, pageSize: this.pageSize, title: this.title, categoryId: this.categoryId }
      }).then(res => {
        this.tableData = res.data?.list
        this.total = res.data?.total
      })
    },
    reset() {
      this.title = null
      this.categoryId = null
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
