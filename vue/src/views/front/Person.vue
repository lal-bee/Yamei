<template>
  <div class="person-container">
    <el-row :gutter="20">
      <el-col :xs="24" :sm="24" :md="8" :lg="6" :xl="6">
        <el-card class="user-card" shadow="hover">
          <div class="avatar-container">
            <el-upload
              class="avatar-uploader"
              :action="$baseUrl + '/files/upload'"
              :show-file-list="false"
              :on-success="handleAvatarSuccess"
            >
              <div class="avatar-wrapper">
                <img v-if="user.avatar" :src="user.avatar" class="avatar" />
                <el-avatar v-else :size="120" icon="el-icon-user-solid"></el-avatar>
                <div class="avatar-mask">
                  <i class="el-icon-camera"></i>
                  <span>点击更换头像</span>
                </div>
              </div>
            </el-upload>
          </div>
          <div class="user-info">
            <h2 class="user-name">{{ user.name || '未设置姓名' }}</h2>
            <p class="user-role">
              <el-tag size="small" effect="plain" type="info">{{ user.level || '学生' }}</el-tag>
            </p>
            <div class="user-meta">
              <div class="meta-item">
                <i class="el-icon-user"></i>
                <span>{{ user.username }}</span>
              </div>
              <div class="meta-item" v-if="user.phone">
                <i class="el-icon-phone"></i>
                <span>{{ user.phone }}</span>
              </div>
              <div class="meta-item" v-if="user.email">
                <i class="el-icon-message"></i>
                <span>{{ user.email }}</span>
              </div>
            </div>
          </div>
          <div class="card-actions">
            <el-button type="primary" plain icon="el-icon-lock" @click="updatePassword">修改密码</el-button>
          </div>
        </el-card>
      </el-col>
      
      <el-col :xs="24" :sm="24" :md="16" :lg="18" :xl="18">
        <el-card class="profile-card" shadow="hover">
          <div slot="header" class="profile-header">
            <span>个人资料</span>
            <el-button type="primary" size="small" icon="el-icon-edit" @click="update" :loading="saving">保存修改</el-button>
          </div>
          
          <el-form :model="user" label-width="100px" class="profile-form" :rules="formRules" ref="userForm">
            <el-row :gutter="20">
              <el-col :xs="24" :sm="12">
                <el-form-item label="用户名" prop="username">
                  <el-input v-model="user.username" placeholder="用户名" disabled>
                    <template slot="prepend">
                      <i class="el-icon-user"></i>
                    </template>
                  </el-input>
                </el-form-item>
              </el-col>
              
              <el-col :xs="24" :sm="12">
                <el-form-item label="姓名" prop="name">
                  <el-input v-model="user.name" placeholder="请输入姓名">
                    <template slot="prepend">
                      <i class="el-icon-s-custom"></i>
                    </template>
                  </el-input>
                </el-form-item>
              </el-col>
              
              <el-col :xs="24" :sm="12">
                <el-form-item label="电话" prop="phone">
                  <el-input v-model="user.phone" placeholder="请输入电话号码">
                    <template slot="prepend">
                      <i class="el-icon-phone"></i>
                    </template>
                  </el-input>
                </el-form-item>
              </el-col>
              
              <el-col :xs="24" :sm="12">
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="user.email" placeholder="请输入电子邮箱">
                    <template slot="prepend">
                      <i class="el-icon-message"></i>
                    </template>
                  </el-input>
                </el-form-item>
              </el-col>
            </el-row>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 添加标签页 -->
    <el-card class="tabs-card" shadow="hover" style="margin-top: 20px">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="我的项目" name="projects">
          <div class="tab-header">
            <div style="display: flex; align-items: center;">
              <span class="tab-title">我的项目</span>
            </div>
            <div>
              <el-button type="primary" @click="$router.push('/front/project/add')">申报新项目</el-button>
            </div>
          </div>
          
          <div v-if="projects.length === 0" class="empty-data">
            <el-empty description="您还没有申报任何项目"></el-empty>
          </div>
          
          <div v-else>
            <!-- 现有的项目列表 -->
            // ... existing project table code ...
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="我的成果" name="achievements">
          <div class="tab-header">
            <div style="display: flex; align-items: center;">
              <span class="tab-title">我的成果</span>
            </div>
            <div>
              <el-button type="primary" @click="$router.push('/front/achievement/add')">上传成果</el-button>
            </div>
          </div>
          
          <div v-if="achievements.length === 0" class="empty-data">
            <el-empty description="您还没有上传任何成果"></el-empty>
          </div>
          
          <div v-else>
            <el-table :data="achievements" stripe style="width: 100%">
              <el-table-column prop="title" label="成果标题"></el-table-column>
              <el-table-column prop="projectName" label="所属项目"></el-table-column>
              <el-table-column label="成果类型">
                <template #default="scope">
                  <el-tag :type="getAchievementTagType(scope.row.type)">{{ getAchievementTypeName(scope.row.type) }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="是否公开">
                <template #default="scope">
                  <el-tag :type="scope.row.isPublic ? 'success' : 'info'">
                    {{ scope.row.isPublic ? '已公开' : '未公开' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="likes" label="点赞数"></el-table-column>
              <el-table-column prop="createTime" label="创建时间"></el-table-column>
              <el-table-column label="操作" width="200">
                <template #default="scope">
                  <el-button size="small" @click="viewAchievement(scope.row.id)">查看</el-button>
                  <el-button size="small" type="danger" @click="deleteAchievement(scope.row.id)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
    
    <!-- 修改密码对话框 -->
    <el-dialog 
      title="修改密码" 
      :visible.sync="dialogVisible" 
      width="400px" 
      :close-on-click-modal="false" 
      destroy-on-close
      center>
      <el-form :model="user" label-width="100px" :rules="rules" ref="formRef">
        <el-form-item label="原始密码" prop="password">
          <el-input show-password v-model="user.password" placeholder="请输入原始密码">
            <template slot="prepend">
              <i class="el-icon-key"></i>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input show-password v-model="user.newPassword" placeholder="请输入新密码">
            <template slot="prepend">
              <i class="el-icon-lock"></i>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input show-password v-model="user.confirmPassword" placeholder="请再次输入新密码">
            <template slot="prepend">
              <i class="el-icon-check"></i>
            </template>
          </el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="save" :loading="savingPwd">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import request from '@/utils/request'
import { formatTime } from '@/utils/index'

export default {
  data() {
    const validatePassword = (rule, value, callback) => {
      if (value === '') {
        callback(new Error('请确认密码'))
      } else if (value !== this.user.newPassword) {
        callback(new Error('确认密码错误'))
      } else {
        callback()
      }
    }
    
    return {
      activeTab: "projects",
      user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
      projects: [],
      achievements: [],
      dialogVisible: false,
      saving: false,
      savingPwd: false,
      
      formRules: {
        name: [
          { required: true, message: '请输入姓名', trigger: 'blur' }
        ],
        phone: [
          { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
        ],
        email: [
          { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
        ]
      },

      rules: {
        password: [
          { required: true, message: '请输入原始密码', trigger: 'blur' },
        ],
        newPassword: [
          { required: true, message: '请输入新密码', trigger: 'blur' },
          { min: 6, message: '密码长度不能少于6个字符', trigger: 'blur' }
        ],
        confirmPassword: [
          { validator: validatePassword, required: true, trigger: 'blur' },
        ],
      }
    }
  },
  created() {
    this.loadData();
  },
  methods: {
    loadData() {
      // 加载项目
      this.loadProjects();
      // 加载成果
      this.loadAchievements();
    },
    loadProjects() {
      request.get('/project/search', {
        params: {
          creatorId: this.user.id
        }
      }).then(res => {
        if (res.code === '200') {
          this.projects = (res.data || []).map(item => {
            // 格式化日期
            if (item.createTime) {
              item.createTime = formatTime(item.createTime);
            }
            return item;
          });
        }
      });
    },
    loadAchievements() {
      request.get('/api/achievement/search', {
        params: {
          creatorId: this.user.id
        }
      }).then(res => {
        if (res.code === '200') {
          this.achievements = (res.data || []).map(item => {
            // 格式化日期
            if (item.createTime) {
              item.createTime = formatTime(item.createTime);
            }
            return item;
          });
        }
      });
    },
    getAchievementTypeName(type) {
      switch (type) {
        case 'THESIS': return '论文';
        case 'PATENT': return '专利';
        case 'PRODUCT': return '产品';
        default: return '其他';
      }
    },
    getAchievementTagType(type) {
      switch (type) {
        case 'THESIS': return 'success';
        case 'PATENT': return 'danger';
        case 'PRODUCT': return 'warning';
        default: return 'info';
      }
    },
    viewAchievement(id) {
      this.$router.push(`/front/achievement/detail/${id}`);
    },
    deleteAchievement(id) {
      this.$confirm('确定要删除这个成果吗？删除后不可恢复！', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        request.delete(`/api/achievement/${id}`).then(res => {
          if (res.code === '0') {
            this.$message.success('删除成功');
            this.loadAchievements();
          } else {
            this.$message.error('删除失败');
          }
        });
      }).catch(() => {});
    },
    update() {
      this.$refs.userForm.validate(valid => {
        if (valid) {
          this.saving = true;
          // 保存当前的用户信息到数据库
          request.put('/user/update', this.user).then(res => {
            this.saving = false;
            if (res.code === '200') {
              // 成功更新
              this.$message({
                type: 'success',
                message: '个人资料更新成功'
              });
              // 更新浏览器缓存里的用户信息
              localStorage.setItem('xm-user', JSON.stringify(this.user))

              // 触发父级的数据更新
              this.$emit('update:user')
            } else {
              this.$message.error(res.msg)
            }
          }).catch(() => {
            this.saving = false;
          })
        }
      });
    },
    handleAvatarSuccess(response, file, fileList) {
      // 把user的头像属性换成上传的图片的链接
      this.$set(this.user, 'avatar', response.data)
    },
    // 修改密码
    updatePassword() {
      this.dialogVisible = true
    },
    save() {
      this.$refs.formRef.validate((valid) => {
        if (valid) {
          this.savingPwd = true;
          request.put('/updatePassword', this.user).then(res => {
            this.savingPwd = false;
            if (res.code === '200') {
              // 成功更新
              this.$message({
                type: 'success',
                message: '密码修改成功，请重新登录'
              });
              this.dialogVisible = false;
              this.$router.push('/login')
            } else {
              this.$message.error(res.msg)
            }
          }).catch(() => {
            this.savingPwd = false;
          })
        }
      })
    },
    viewProject(id) {
      this.$router.push(`/front/project/detail/${id}`);
    },
    editProject(id) {
      this.$router.push(`/front/project/edit/${id}`);
    }
  }
}
</script>

<style scoped>
.person-container {
  padding: 20px;
  min-height: 80vh;
  background-color: #f5f7fa;
}

/* 用户卡片样式 */
.user-card {
  margin-bottom: 20px;
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.3s;
}

.user-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.avatar-container {
  text-align: center;
  padding: 20px 0;
}

.avatar-wrapper {
  position: relative;
  display: inline-block;
  border-radius: 50%;
  overflow: hidden;
  width: 120px;
  height: 120px;
  cursor: pointer;
}

.avatar {
  width: 120px;
  height: 120px;
  display: block;
  object-fit: cover;
}

.avatar-mask {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  color: #fff;
  opacity: 0;
  transition: opacity 0.3s;
}

.avatar-wrapper:hover .avatar-mask {
  opacity: 1;
}

.avatar-mask i {
  font-size: 24px;
  margin-bottom: 5px;
}

.avatar-mask span {
  font-size: 12px;
}

.user-info {
  text-align: center;
  padding: 0 20px 20px;
}

.user-name {
  margin: 10px 0;
  font-size: 20px;
  color: #303133;
  font-weight: 500;
}

.user-role {
  margin-bottom: 15px;
}

.user-meta {
  text-align: left;
  margin-top: 20px;
}

.meta-item {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
  color: #606266;
}

.meta-item i {
  margin-right: 10px;
  color: #1E88E5;
  font-size: 16px;
}

.card-actions {
  padding: 20px;
  text-align: center;
  border-top: 1px solid #EBEEF5;
}

/* 个人资料卡片样式 */
.profile-card {
  margin-bottom: 20px;
  border-radius: 8px;
  min-height: 450px;
}

.profile-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.profile-header span {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}

.profile-form {
  padding: 20px 0;
}

/* 修复深度选择器语法 */
:deep(.el-form-item__label) {
  font-weight: bold;
}

:deep(.avatar-uploader .el-upload) {
  border-radius: 50%;
  cursor: pointer;
  position: relative;
  overflow: hidden;
}

:deep(.el-input-group__prepend) {
  background-color: #f5f7fa;
}

@media screen and (max-width: 768px) {
  .person-container {
    padding: 10px;
  }
}

.tabs-card {
  margin-top: 20px;
}

.tab-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.tab-title {
  font-size: 16px;
  font-weight: bold;
}

.empty-data {
  padding: 30px 0;
}
</style>