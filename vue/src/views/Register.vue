<template>
  <div class="register-container">
    <!-- 左侧描述区域 -->
    <div class="left-section">
      <div class="system-title">
        <i class="el-icon-s-flag"></i> 创新创业管理系统
      </div>
      <div class="system-subtitle">加入我们 · 成就创业梦想</div>
      <div class="system-desc">
        <p><i class="el-icon-s-custom"></i> 创建个人账号，申报创新创业项目</p>
        <p><i class="el-icon-s-claim"></i> 获得专业导师指导，提升项目成功率</p>
        <p><i class="el-icon-s-promotion"></i> 对接优质资源，加速项目落地</p>
        <p><i class="el-icon-s-data"></i> 记录创业历程，展示创新成果</p>
      </div>
      <div class="system-feature">
        <div class="feature-item">
          <i class="el-icon-medal"></i>
          <span>项目申报</span>
        </div>
        <div class="feature-item">
          <i class="el-icon-bell"></i>
          <span>评审反馈</span>
        </div>
        <div class="feature-item">
          <i class="el-icon-chat-dot-round"></i>
          <span>导师指导</span>
        </div>
        <div class="feature-item">
          <i class="el-icon-notebook-2"></i>
          <span>资源申请</span>
        </div>
      </div>
      <div class="school-logo">
        <span>青海大学</span>
      </div>
    </div>
    
    <!-- 右侧注册区域 -->
    <div class="right-section">
      <div class="register-box">
        <div class="register-title">用户注册</div>
        
        <el-form :model="form" :rules="rules" ref="formRef" class="register-form">
          <el-form-item prop="username">
            <el-input 
              v-model="form.username" 
              prefix-icon="el-icon-user" 
              placeholder="请输入账号" 
              size="medium"
              clearable>
            </el-input>
          </el-form-item>
          
          <el-form-item prop="password">
            <el-input 
              v-model="form.password" 
              prefix-icon="el-icon-lock" 
              placeholder="请输入密码" 
              show-password
              size="medium">
            </el-input>
          </el-form-item>
          
          <el-form-item prop="confirmPass">
            <el-input 
              v-model="form.confirmPass" 
              prefix-icon="el-icon-key" 
              placeholder="请确认密码" 
              show-password
              size="medium">
            </el-input>
          </el-form-item>
          
          <el-form-item>
            <el-select 
              v-model="form.role" 
              placeholder="请选择角色" 
              style="width: 100%"
              size="medium">
              <el-option label="学生" value="USER">
                <span><i class="el-icon-user"></i> 学生</span>
              </el-option>
              <el-option label="老师" value="TEACHER">
                <span><i class="el-icon-s-custom"></i> 老师</span>
              </el-option>
            </el-select>
          </el-form-item>
          
          <el-form-item>
            <el-button 
              type="primary" 
              class="register-button" 
              @click="register"
              size="medium">
              <i class="el-icon-check"></i> 注 册
            </el-button>
          </el-form-item>
          
          <div class="register-options">
            <div class="agreement">
              <el-checkbox v-model="agreeTerms">
                <span class="agreement-text">我已阅读并同意<a href="#" class="terms-link">用户协议</a></span>
              </el-checkbox>
            </div>
            <router-link to="/login" class="login-link">
              <i class="el-icon-back"></i> 返回登录
            </router-link>
          </div>
        </el-form>
        
        <div class="register-footer">
          <i class="el-icon-info"></i> 创新创业管理系统 © 2023
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: "Register",
  data() {
    // 验证码校验
    const validatePassword = (rule, confirmPass, callback) => {
      if (confirmPass === '') {
        callback(new Error('请确认密码'))
      } else if (confirmPass !== this.form.password) {
        callback(new Error('两次输入的密码不一致'))
      } else {
        callback()
      }
    }
    return {
      form: { role: 'USER'},
      agreeTerms: false,
      rules: {
        username: [
          { required: true, message: '请输入账号', trigger: 'blur' },
          { min: 4, message: '账号长度至少为4个字符', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, message: '密码长度至少为6个字符', trigger: 'blur' }
        ],
        confirmPass: [
          { validator: validatePassword, trigger: 'blur' }
        ]
      }
    }
  },
  methods: {
    register() {
      if (!this.agreeTerms) {
        this.$message.warning('请阅读并同意用户协议');
        return;
      }
      
      this.$refs['formRef'].validate((valid) => {
        if (valid) {
          // 验证通过
          this.$request.post('/register', this.form).then(res => {
            if (res.code === '200') {
              this.$router.push('/login')  // 跳转登录页面
              this.$message.success('注册成功')
            } else {
              this.$message.error(res.msg)
            }
          })
        }
      })
    }
  }
}
</script>

<style scoped>
.register-container {
  height: 100vh;
  display: flex;
  background-color: #f5f7fa;
}

.left-section {
  width: 40%;
  background-color: #1E88E5;
  color: white;
  padding: 60px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  background-image: linear-gradient(135deg, #1E88E5, #5C6BC0);
  position: relative;
  overflow: hidden;
}

.left-section::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100" preserveAspectRatio="none" fill="white" opacity="0.05"><circle cx="50" cy="50" r="50"/></svg>');
  background-size: 80px 80px;
  z-index: 1;
  opacity: 0.1;
}

.system-title {
  font-size: 28px;
  font-weight: bold;
  margin-bottom: 15px;
  position: relative;
  z-index: 2;
}

.system-subtitle {
  font-size: 22px;
  margin-bottom: 40px;
  opacity: 0.9;
  position: relative;
  z-index: 2;
}

.system-desc {
  font-size: 16px;
  line-height: 2;
  opacity: 0.85;
  margin-bottom: 40px;
  position: relative;
  z-index: 2;
}

.system-desc p {
  transition: all 0.3s;
}

.system-desc p:hover {
  transform: translateX(5px);
}

.system-feature {
  display: flex;
  flex-wrap: wrap;
  margin-top: auto;
  position: relative;
  z-index: 2;
}

.feature-item {
  width: 50%;
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  font-size: 16px;
  opacity: 0.9;
  transition: all 0.3s;
}

.feature-item:hover {
  transform: translateX(5px);
}

.feature-item i {
  font-size: 22px;
  margin-right: 10px;
}

.school-logo {
  position: absolute;
  bottom: 20px;
  right: 30px;
  font-size: 18px;
  font-weight: bold;
  opacity: 0.7;
  letter-spacing: 2px;
  z-index: 2;
}

.school-logo span {
  position: relative;
}

.school-logo span:after {
  content: '';
  position: absolute;
  bottom: -3px;
  left: 0;
  width: 100%;
  height: 2px;
  background-color: white;
  transform: scaleX(0);
  transition: transform 0.3s;
}

.school-logo:hover span:after {
  transform: scaleX(1);
}

.right-section {
  width: 60%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.register-box {
  width: 400px;
  padding: 40px;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 4px 20px 0 rgba(30, 136, 229, 0.2);
  border-top: 3px solid #1E88E5;
}

.register-title {
  font-size: 24px;
  text-align: center;
  color: #1E88E5;
  margin-bottom: 30px;
  font-weight: bold;
}

.register-form {
  margin-top: 25px;
}

.register-form .el-input__inner:focus {
  border-color: #1E88E5;
}

.register-button {
  width: 100%;
  border-radius: 4px;
  font-size: 16px;
  background-color: #1E88E5 !important;
  border-color: #1E88E5 !important;
}

.register-button:hover {
  background-color: #1976D2 !important;
  border-color: #1976D2 !important;
}

.register-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 15px;
  color: #606266;
  font-size: 13px;
}

.agreement-text {
  font-size: 13px;
  color: #606266;
}

.terms-link {
  color: #1E88E5;
  text-decoration: none;
  transition: all 0.3s;
}

.terms-link:hover {
  color: #1976D2;
}

.login-link {
  color: #1E88E5;
  text-decoration: none;
  transition: all 0.3s;
}

.login-link:hover {
  color: #1976D2;
  transform: translateX(-2px);
}

.register-footer {
  margin-top: 40px;
  text-align: center;
  color: #909399;
  font-size: 12px;
}

.el-checkbox__input.is-checked .el-checkbox__inner,
.el-checkbox__input.is-indeterminate .el-checkbox__inner {
  background-color: #1E88E5 !important;
  border-color: #1E88E5 !important;
}

.el-checkbox__inner:hover {
  border-color: #1E88E5 !important;
}

.el-checkbox__label {
  color: #606266 !important;
}

/* 响应式调整 */
@media screen and (max-width: 992px) {
  .register-container {
    flex-direction: column;
  }
  
  .left-section, .right-section {
    width: 100%;
  }
  
  .left-section {
    padding: 30px;
    min-height: 40vh;
  }
  
  .right-section {
    min-height: 60vh;
  }
  
  .register-box {
    width: 90%;
    max-width: 400px;
    margin: 30px 0;
  }

  .system-title {
    font-size: 24px;
  }

  .system-subtitle {
    font-size: 18px;
    margin-bottom: 20px;
  }
}
</style>