<style scoped>
.front-header {
  width: 100%;
  padding: 0 50px;
  background-color: #ffffff;
  box-shadow: 0 2px 15px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 1000;
  transition: all 0.3s ease;
}

.front-header.scrolled {
  padding: 5px 50px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

.front-header-container {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 70px;
  transition: height 0.3s ease;
}

.scrolled .front-header-container {
  height: 60px;
}

.logo-container {
  display: flex;
  align-items: center;
}

.logo-img {
  height: 40px;
  margin-right: 10px;
  transition: all 0.3s ease;
}

.scrolled .logo-img {
  height: 35px;
}

.logo-title {
  font-size: 20px;
  font-weight: bold;
  color: #409EFF;
  transition: all 0.3s ease;
  background: linear-gradient(to right, #409EFF, #67C23A);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  position: relative;
}

.logo-title:after {
  content: '';
  position: absolute;
  width: 30px;
  height: 3px;
  background: linear-gradient(to right, #409EFF, #67C23A);
  bottom: -5px;
  left: 0;
  border-radius: 3px;
}

.scrolled .logo-title {
  font-size: 18px;
}

.nav-menu {
  display: flex;
  align-items: center;
}

.nav-item {
  margin: 0 15px;
  position: relative;
}

.nav-link {
  font-size: 15px;
  color: #606266;
  text-decoration: none;
  padding: 10px 5px;
  position: relative;
  transition: all 0.3s ease;
}

.nav-link::before {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 0;
  height: 2px;
  background: linear-gradient(to right, #409EFF, #67C23A);
  transition: width 0.3s ease;
}

.nav-link:hover {
  color: #409EFF;
}

.nav-link:hover::before,
.nav-link.active::before {
  width: 100%;
}

.nav-link.active {
  color: #409EFF;
  font-weight: bold;
}

.nav-btn {
  margin-left: 20px;
  transition: all 0.3s ease;
  border-radius: 20px;
  box-shadow: 0 3px 8px rgba(64, 158, 255, 0.3);
}

.nav-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 12px rgba(64, 158, 255, 0.5);
}

@media screen and (max-width: 768px) {
  .front-header {
    padding: 0 20px;
  }
  
  .logo-title {
    font-size: 18px;
  }
  
  .nav-item {
    margin: 0 8px;
  }
  
  .nav-link {
    font-size: 14px;
  }
}
</style>

<script>
export default {
  name: 'FrontHeader',
  data() {
    return {
      activeIndex: '1',
      isScrolled: false
    }
  },
  created() {
    window.addEventListener('scroll', this.handleScroll)
  },
  destroyed() {
    window.removeEventListener('scroll', this.handleScroll)
  },
  methods: {
    handleSelect(key, keyPath) {
      console.log(key, keyPath)
    },
    handleCommand(command) {
      if (command === 'logout') {
        this.$confirm('确认退出吗?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
          .then(() => {
            sessionStorage.clear()
            localStorage.clear()
            this.$router.push('/login')
          })
          .catch(() => {
            this.$message({
              type: 'info',
              message: '已取消退出'
            })
          })
      }
    },
    navTo(path) {
      this.$router.push(path)
    },
    handleScroll() {
      this.isScrolled = window.scrollY > 30
    }
  }
}
</script>

<template>
  <div class="front-header" :class="{ 'scrolled': isScrolled }">
    <div class="front-header-container">
      <div class="logo-container" @click="navTo('/front/home')">
        <img src="../../assets/imgs/logo.png" alt="Logo" class="logo-img" />
        <div class="logo-title">校园社团管理系统</div>
      </div>
      <div class="nav-menu">
        <div class="nav-item">
          <router-link to="/front/home" class="nav-link" :class="{ 'active': $route.path === '/front/home' }">首页</router-link>
        </div>
        <div class="nav-item">
          <router-link to="/front/activity" class="nav-link" :class="{ 'active': $route.path === '/front/activity' }">社团活动</router-link>
        </div>
        <div class="nav-item">
          <router-link to="/front/information" class="nav-link" :class="{ 'active': $route.path === '/front/information' }">社团资讯</router-link>
        </div>
        <div class="nav-item">
          <router-link to="/front/department" class="nav-link" :class="{ 'active': $route.path === '/front/department' }">优秀社团</router-link>
        </div>
        <el-button type="primary" size="small" class="nav-btn" @click="navTo('/login')">管理入口</el-button>
      </div>
    </div>
  </div>
</template> 