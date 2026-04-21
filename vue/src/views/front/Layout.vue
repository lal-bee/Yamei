<template>
  <div class="front-layout">
    <!-- 导航栏 -->
    <div class="front-header">
      <div class="header-left">
        <img src="@/assets/imgs/logo.png" class="logo-image" />
        <div class="title">新能源汽车管理系统</div>
      </div>

      <div class="header-center">
        <el-menu
          :default-active="$route.path"
          mode="horizontal"
          router
          background-color="#304156"
          text-color="#fff"
          active-text-color="#409EFF"
        >
          <el-menu-item index="/front/home">
            <i class="el-icon-s-home"></i>
            <span slot="title">首页</span>
          </el-menu-item>

          <el-menu-item index="/front/chat" @click="goToChat">
            <i class="el-icon-chat-dot-round"></i>
            <span slot="title">AI助手</span>
          </el-menu-item>

          <el-menu-item index="/front/person">
            <i class="el-icon-user"></i>
            <span slot="title">个人中心</span>
          </el-menu-item>

        </el-menu>
      </div>

      <div class="header-right">
        <template v-if="user.id">
          <el-dropdown trigger="click">
            <div class="avatar">
              <img
                :src="
                  user.avatar ||
                  'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
                "
              />
              <span>{{ user.name || "用户" }}</span>
              <i class="el-icon-arrow-down"></i>
            </div>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item @click.native="$router.push('/front/person')">
                <i class="el-icon-user"></i> 个人中心
              </el-dropdown-item>
              <el-dropdown-item @click.native="logout">
                <i class="el-icon-switch-button"></i> 退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </template>
        <template v-else>
          <el-button type="text" @click="$router.push('/login')"
            >登录</el-button
          >
          <el-button type="text" @click="$router.push('/register')"
            >注册</el-button
          >
        </template>
      </div>
    </div>

    <!-- 内容区域 -->
    <div class="front-content">
      <router-view />
    </div>
  </div>
</template>

<script>
export default {
  name: "FrontLayout",
  data() {
    return {
      user: JSON.parse(localStorage.getItem("xm-user") || "{}"),
    };
  },
  methods: {
    logout() {
      localStorage.removeItem("xm-user");
      this.$router.push("/login");
    },
    goToChat() {
      console.log('点击了AI助手菜单，准备跳转...');
      this.$router.push('/front/chat');
    }
  },
};
</script>

<style scoped>
.front-layout {
  min-height: 100vh;
  background-color: #f0f2f5;
}

.front-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: 60px;
  background-color: #304156;
  display: flex;
  align-items: center;
  padding: 0 20px;
  z-index: 1000;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.header-left {
  display: flex;
  align-items: center;
}

.logo-image {
  height: 40px;
  margin-right: 10px;
}

.title {
  color: #fff;
  font-size: 18px;
  font-weight: bold;
}

.header-center {
  flex: 1;
  margin: 0 50px;
}

.header-right {
  display: flex;
  align-items: center;
}

.avatar {
  display: flex;
  align-items: center;
  color: #fff;
  cursor: pointer;
}

.avatar img {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  margin-right: 8px;
}

.avatar i {
  margin-left: 5px;
}

.front-content {
  padding-top: 60px;
  min-height: calc(100vh - 60px);
}

.el-button--text {
  color: #fff;
  margin: 0 10px;
}

.el-button--text:hover {
  color: #409eff;
}

/* 覆盖element-ui样式 */
.el-menu.el-menu--horizontal {
  border-bottom: none;
  background-color: transparent !important;
}

.el-menu--horizontal > .el-menu-item {
  height: 60px;
  line-height: 60px;
}

.el-menu--horizontal > .el-menu-item:hover {
  background-color: #263445 !important;
}

.el-menu--horizontal > .el-menu-item.is-active {
  background-color: #263445 !important;
  border-bottom: 2px solid #409eff;
}
</style> 