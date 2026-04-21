<template>
  <div>
    <div class="search">
      <el-input placeholder="请输入商品名称" style="width: 200px" v-model="name"></el-input>
      <el-select v-model="categoryId" placeholder="选择分类" style="width: 150px; margin-left: 10px" clearable>
        <el-option v-for="item in categoryList" :key="item.id" :label="item.name" :value="item.id"></el-option>
      </el-select>
      <el-select v-model="status" placeholder="状态" style="width: 100px; margin-left: 10px" clearable>
        <el-option label="上架" :value="1"></el-option>
        <el-option label="下架" :value="0"></el-option>
      </el-select>
      <el-button type="info" plain style="margin-left: 10px" @click="load(1)">查询</el-button>
      <el-button type="warning" plain @click="reset">重置</el-button>
    </div>

    <div class="operation">
      <el-button type="primary" plain @click="handleAdd">新增</el-button>
      <el-button type="danger" plain @click="delBatch">批量删除</el-button>
    </div>

    <div class="table">
      <el-table :data="tableData" stripe @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center"></el-table-column>
        <el-table-column prop="id" label="ID" width="70" align="center"></el-table-column>
        <el-table-column label="封面" width="100" align="center">
          <template v-slot="scope">
            <el-image style="width: 60px; height: 60px" v-if="scope.row.coverImage"
                      :src="scope.row.coverImage" :preview-src-list="[scope.row.coverImage]" fit="cover"></el-image>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="商品名称" min-width="150" show-overflow-tooltip></el-table-column>
        <el-table-column prop="categoryName" label="分类" width="100"></el-table-column>
        <el-table-column prop="material" label="材质" width="100"></el-table-column>
        <el-table-column label="价格" width="120" align="right">
          <template v-slot="scope">
            <span style="color: #f56c6c; font-weight: bold">¥{{ scope.row.price }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="80" align="center"></el-table-column>
        <el-table-column prop="sales" label="销量" width="80" align="center"></el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template v-slot="scope">
            <el-switch v-model="scope.row.status" :active-value="1" :inactive-value="0"
                       @change="handleStatusChange(scope.row)"></el-switch>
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

    <el-dialog :title="form.id ? '编辑商品' : '新增商品'" :visible.sync="formVisible" width="60%" 
               :close-on-click-modal="false" destroy-on-close>
      <el-form :model="form" label-width="100px" :rules="rules" ref="formRef">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="商品名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入商品名称"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="商品分类" prop="categoryId">
              <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
                <el-option v-for="item in categoryList" :key="item.id" :label="item.name" :value="item.id"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="材质">
              <el-input v-model="form.material" placeholder="如：大理石、花岗岩"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="规格">
              <el-input v-model="form.specification" placeholder="如：800x800mm"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="价格" prop="price">
              <el-input-number v-model="form.price" :min="0" :precision="2" style="width: 100%"></el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="原价">
              <el-input-number v-model="form.originalPrice" :min="0" :precision="2" style="width: 100%"></el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="库存" prop="stock">
              <el-input-number v-model="form.stock" :min="0" style="width: 100%"></el-input-number>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="商品描述">
          <el-input type="textarea" v-model="form.description" :rows="3" placeholder="请输入商品描述"></el-input>
        </el-form-item>
        <el-form-item label="封面图片">
          <el-upload class="avatar-uploader" :action="$baseUrl + '/files/upload'"
                     :headers="{ token: user.token }" :show-file-list="false" :on-success="handleCoverSuccess">
            <img v-if="form.coverImage" :src="form.coverImage" class="avatar">
            <i v-else class="el-icon-plus avatar-uploader-icon"></i>
          </el-upload>
        </el-form-item>
        <el-form-item label="商品图片">
          <el-upload :action="$baseUrl + '/files/upload'" :headers="{ token: user.token }"
                     list-type="picture-card" :file-list="imageList" :on-success="handleImageSuccess"
                     :on-remove="handleImageRemove">
            <i class="el-icon-plus"></i>
          </el-upload>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" 
                     active-text="上架" inactive-text="下架"></el-switch>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="formVisible = false">取 消</el-button>
        <el-button type="primary" @click="save">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: "Product",
  data() {
    return {
      tableData: [],
      pageNum: 1,
      pageSize: 10,
      total: 0,
      name: null,
      categoryId: null,
      status: null,
      formVisible: false,
      form: {},
      imageList: [],
      categoryList: [],
      user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
      rules: {
        name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
        categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
        price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
        stock: [{ required: true, message: '请输入库存', trigger: 'blur' }]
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
      this.$request.get('/category/selectAllEnabled').then(res => {
        this.categoryList = res.data || []
      })
    },
    handleAdd() {
      this.form = { status: 1, stock: 0, price: 0 }
      this.imageList = []
      this.formVisible = true
    },
    handleEdit(row) {
      this.$request.get('/product/selectById/' + row.id).then(res => {
        this.form = res.data
        this.imageList = (res.data.images || []).map(img => ({
          url: img.imageUrl,
          name: img.imageUrl
        }))
        this.formVisible = true
      })
    },
    save() {
      this.$refs.formRef.validate((valid) => {
        if (valid) {
          this.form.images = this.imageList.map((img, index) => ({
            imageUrl: img.url || img.response?.data,
            sortOrder: index
          }))
          this.$request({
            url: this.form.id ? '/product/update' : '/product/add',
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
    handleStatusChange(row) {
      this.$request.put('/product/updateStatus/' + row.id, null, {
        params: { status: row.status }
      }).then(res => {
        if (res.code === '200') {
          this.$message.success(row.status === 1 ? '已上架' : '已下架')
        } else {
          row.status = row.status === 1 ? 0 : 1
          this.$message.error(res.msg)
        }
      })
    },
    del(id) {
      this.$confirm('您确定删除吗？', '确认删除', { type: "warning" }).then(() => {
        this.$request.delete('/product/delete/' + id).then(res => {
          if (res.code === '200') {
            this.$message.success('操作成功')
            this.load(1)
          } else {
            this.$message.error(res.msg)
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
      this.$confirm('您确定批量删除这些数据吗？', '确认删除', { type: "warning" }).then(() => {
        this.$request.delete('/product/delete/batch', { data: this.ids }).then(res => {
          if (res.code === '200') {
            this.$message.success('操作成功')
            this.load(1)
          } else {
            this.$message.error(res.msg)
          }
        })
      }).catch(() => {})
    },
    load(pageNum) {
      if (pageNum) this.pageNum = pageNum
      this.$request.get('/product/selectPage', {
        params: { pageNum: this.pageNum, pageSize: this.pageSize, name: this.name, 
                  categoryId: this.categoryId, status: this.status }
      }).then(res => {
        this.tableData = res.data?.list
        this.total = res.data?.total
      })
    },
    reset() {
      this.name = null
      this.categoryId = null
      this.status = null
      this.load(1)
    },
    handleCurrentChange(pageNum) {
      this.load(pageNum)
    },
    handleCoverSuccess(response) {
      this.form.coverImage = response.data
      this.$forceUpdate()
    },
    handleImageSuccess(response, file, fileList) {
      this.imageList = fileList
    },
    handleImageRemove(file, fileList) {
      this.imageList = fileList
    }
  }
}
</script>

<style scoped>
.avatar-uploader .el-upload {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
}
.avatar-uploader .el-upload:hover {
  border-color: #B8860B;
}
.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 120px;
  height: 120px;
  line-height: 120px;
  text-align: center;
}
.avatar {
  width: 120px;
  height: 120px;
  display: block;
  object-fit: cover;
}
</style>
