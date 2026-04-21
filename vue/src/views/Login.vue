<template>
  <div class="login-container">
    <!-- 登录卡片 -->
    <div class="login-card">
      <!-- 左侧品牌区域 -->
      <div class="brand-section">
        <div class="brand-content">
          <div class="brand-icon">
            <i class="el-icon-s-shop"></i>
          </div>
          <div class="brand-title">雅美石材卫浴</div>
          <div class="brand-subtitle">后台管理系统</div>
          <div class="brand-features">
            <div class="feature-item">
              <i class="el-icon-s-goods"></i>
              <span>商品管理</span>
            </div>
            <div class="feature-item">
              <i class="el-icon-s-order"></i>
              <span>订单处理</span>
            </div>
            <div class="feature-item">
              <i class="el-icon-data-analysis"></i>
              <span>数据统计</span>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 右侧登录表单 -->
      <div class="form-section">
        <div class="form-header">
          <div class="form-title">管理员登录</div>
          <div class="form-desc">请输入您的账号和密码</div>
        </div>
        
        <el-form :model="form" :rules="rules" ref="formRef" class="login-form">
          <el-form-item prop="username">
            <el-input 
              v-model="form.username" 
              prefix-icon="el-icon-user" 
              placeholder="请输入管理员账号" 
              size="large"
              clearable>
            </el-input>
          </el-form-item>
          
          <el-form-item prop="password">
            <el-input 
              v-model="form.password" 
              prefix-icon="el-icon-lock" 
              placeholder="请输入密码" 
              show-password
              size="large"
              @keyup.enter.native="login">
            </el-input>
          </el-form-item>
          
          <div class="form-options">
            <el-checkbox v-model="rememberMe">记住账号</el-checkbox>
          </div>
          
          <el-form-item>
            <el-button 
              type="primary" 
              class="login-button" 
              @click="login"
              :loading="loading"
              size="large">
              <span v-if="!loading">登 录</span>
              <span v-else>登录中...</span>
            </el-button>
          </el-form-item>
        </el-form>
        
        <div class="form-footer">
          © 2024 雅美石材卫浴管理系统
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: "Login",
  data() {
    return {
      form: {
        role: 'ADMIN'
      },
      rememberMe: false,
      loading: false,
      rules: {
        username: [
          { required: true, message: '请输入管理员账号', trigger: 'blur' },
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
        ]
      }
    }
  },
  created() {
    document.title = "雅美石材卫浴管理系统 - 管理员登录";
    const savedUsername = localStorage.getItem('saved-username');
    if (savedUsername) {
      this.form.username = savedUsername;
      this.rememberMe = true;
    }
  },
  methods: {
    login() {
      this.$refs['formRef'].validate((valid) => {
        if (valid) {
          this.loading = true;
          if (this.rememberMe) {
            localStorage.setItem('saved-username', this.form.username);
          } else {
            localStorage.removeItem('saved-username');
          }
          
          this.$request.post('/login', this.form).then(res => {
            if (res.code === '200') {
              localStorage.setItem("xm-user", JSON.stringify(res.data))
              this.$router.push('/')
              this.$message.success('登录成功')
            } else {
              this.$message.error(res.msg)
            }
          }).finally(() => {
            this.loading = false;
          })
        }
      })
    }
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #FDF8F0 0%, #F5EDE0 100%);
  padding: 20px;
}

.login-card {
  display: flex;
  width: 900px;
  max-width: 100%;
  background: #fff;
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(184, 134, 11, 0.15);
  overflow: hidden;
}

/* 左侧品牌区域 */
.brand-section {
  width: 380px;
  background: linear-gradient(135deg, #B8860B 0%, #D4A84B 100%);
  padding: 50px 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.brand-section::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -50%;
  width: 100%;
  height: 100%;
  background: radial-gradient(circle, rgba(255,255,255,0.1) 0%, transparent 70%);
}

.brand-section::after {
  content: '';
  position: absolute;
  bottom: -30%;
  left: -30%;
  width: 80%;
  height: 80%;
  background: radial-gradient(circle, rgba(255,255,255,0.08) 0%, transparent 70%);
}

.brand-content {
  position: relative;
  z-index: 2;
  text-align: center;
  color: #fff;
}

.brand-icon {
  width: 80px;
  height: 80px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 24px;
  font-size: 40px;
  backdrop-filter: blur(10px);
}

.brand-title {
  font-size: 28px;
  font-weight: 600;
  margin-bottom: 8px;
  letter-spacing: 2px;
}

.brand-subtitle {
  font-size: 16px;
  opacity: 0.9;
  margin-bottom: 40px;
}

.brand-features {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.feature-item {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  font-size: 14px;
  opacity: 0.9;
  padding: 10px 20px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  transition: all 0.3s;
}

.feature-item:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateX(5px);
}

.feature-item i {
  font-size: 18px;
}

/* 右侧表单区域 */
.form-section {
  flex: 1;
  padding: 50px 50px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.form-header {
  margin-bottom: 36px;
}

.form-title {
  font-size: 26px;
  font-weight: 600;
  color: #2C2C2C;
  margin-bottom: 8px;
}

.form-desc {
  font-size: 14px;
  color: #8C8C8C;
}

.login-form {
  margin-bottom: 20px;
}

.login-form .el-form-item {
  margin-bottom: 24px;
}

.form-options {
  margin-bottom: 24px;
}

.login-button {
  width: 100%;
  height: 48px;
  border-radius: 10px;
  font-size: 16px;
  font-weight: 500;
  background-color: #B8860B !important;
  border-color: #B8860B !important;
  transition: all 0.3s;
}

.login-button:hover {
  background-color: #D4A84B !important;
  border-color: #D4A84B !important;
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(184, 134, 11, 0.35);
}

.login-button:active {
  background-color: #8B6914 !important;
  border-color: #8B6914 !important;
  transform: translateY(0);
}

.form-footer {
  text-align: center;
  color: #BFBFBF;
  font-size: 12px;
  margin-top: auto;
  padding-top: 30px;
}

/* Element UI 覆盖 */
.login-form >>> .el-input__inner {
  height: 48px;
  border-radius: 10px;
  border-color: #E5E5E5;
  font-size: 15px;
  padding-left: 44px;
}

.login-form >>> .el-input__prefix {
  left: 14px;
  font-size: 18px;
  color: #B8860B;
}

.login-form >>> .el-input__inner:focus {
  border-color: #B8860B;
  box-shadow: 0 0 0 3px rgba(184, 134, 11, 0.1);
}

.login-form >>> .el-input__inner:hover {
  border-color: #D4A84B;
}

.login-form >>> .el-checkbox__input.is-checked .el-checkbox__inner {
  background-color: #B8860B;
  border-color: #B8860B;
}

.login-form >>> .el-checkbox__inner:hover {
  border-color: #B8860B;
}

.login-form >>> .el-checkbox__input.is-checked + .el-checkbox__label {
  color: #B8860B;
}

/* 响应式调整 */
@media screen and (max-width: 768px) {
  .login-card {
    flex-direction: column;
    width: 100%;
    max-width: 420px;
  }
  
  .brand-section {
    width: 100%;
    padding: 40px 30px;
  }
  
  .brand-features {
    flex-direction: row;
    flex-wrap: wrap;
    justify-content: center;
  }
  
  .feature-item {
    padding: 8px 16px;
    font-size: 12px;
  }
  
  .form-section {
    padding: 40px 30px;
  }
  
  .form-title {
    font-size: 22px;
  }
}
</style>
