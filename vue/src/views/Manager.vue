<template>
  <div class="manager-container">
    <!--  头部  -->
    <div class="manager-header">
      <div class="manager-header-left">
        <div class="logo-icon">
          <i class="el-icon-s-shop"></i>
        </div>
        <div class="title">雅美石材卫浴</div>
      </div>

      <div class="manager-header-center">
        <el-breadcrumb separator-class="el-icon-arrow-right">
          <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item :to="{ path: $route.path }">{{
            $route.meta.name
          }}</el-breadcrumb-item>
        </el-breadcrumb>
      </div>

      <div class="manager-header-right">
        <div class="header-icon-group">
          <el-tooltip content="全屏" placement="bottom">
            <i
              class="el-icon-full-screen header-icon"
              @click="toggleFullScreen"
            ></i>
          </el-tooltip>
          <el-tooltip content="刷新页面" placement="bottom">
            <i class="el-icon-refresh header-icon" @click="refreshPage"></i>
          </el-tooltip>
        </div>
        <el-dropdown trigger="click" placement="bottom">
          <div class="avatar">
            <img
              :src="
                user.avatar ||
                'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
              "
            />
            <div>{{ user.name || "管理员" }}</div>
            <i class="el-icon-arrow-down avatar-arrow"></i>
          </div>
          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item @click.native="goToPerson">
              <i class="el-icon-user"></i> 个人信息
            </el-dropdown-item>
            <el-dropdown-item @click.native="$router.push('/password')">
              <i class="el-icon-lock"></i> 修改密码
            </el-dropdown-item>
            <el-dropdown-item @click.native="logout">
              <i class="el-icon-switch-button"></i> 退出登录
            </el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>
      </div>
    </div>

    <!--  主体  -->
    <div class="manager-main">
      <!--  侧边栏  -->
      <div class="manager-main-left">
        <el-menu
          :default-openeds="['product', 'order', 'content', 'user']"
          router
          :default-active="$route.path"
          background-color="#2C2C2C"
          text-color="rgba(255, 255, 255, 0.7)"
          active-text-color="#B8860B"
          :collapse="isCollapse"
        >
          <el-menu-item index="/home" class="menu-item">
            <i class="el-icon-s-home menu-icon"></i>
            <span slot="title">系统首页</span>
          </el-menu-item>
          
          <!-- 商品管理 -->
          <el-submenu index="product" v-if="user.role === 'ADMIN'" class="submenu">
            <template slot="title">
              <i class="el-icon-goods menu-icon"></i>
              <span>商品管理</span>
            </template>
            <el-menu-item index="/category" class="menu-item">
              <i class="el-icon-menu menu-icon"></i>
              <span>商品分类</span>
            </el-menu-item>
            <el-menu-item index="/product" class="menu-item">
              <i class="el-icon-shopping-bag-1 menu-icon"></i>
              <span>商品列表</span>
            </el-menu-item>
          </el-submenu>

          <!-- 订单管理 -->
          <el-submenu index="order" v-if="user.role === 'ADMIN'" class="submenu">
            <template slot="title">
              <i class="el-icon-s-order menu-icon"></i>
              <span>订单管理</span>
            </template>
            <el-menu-item index="/orders" class="menu-item">
              <i class="el-icon-document menu-icon"></i>
              <span>普通订单</span>
            </el-menu-item>
            <el-menu-item index="/customOrder" class="menu-item">
              <i class="el-icon-edit-outline menu-icon"></i>
              <span>定制订单</span>
            </el-menu-item>
          </el-submenu>

          <!-- 售后管理 -->
          <el-menu-item v-if="user.role === 'ADMIN'" index="/afterSale" class="menu-item">
            <i class="el-icon-s-claim menu-icon"></i>
            <span slot="title">售后管理</span>
          </el-menu-item>

          <!-- 客服中心 -->
          <el-menu-item v-if="user.role === 'ADMIN'" index="/customerService" class="menu-item">
            <i class="el-icon-chat-dot-round menu-icon"></i>
            <span slot="title">客服中心</span>
          </el-menu-item>

          <!-- 内容管理 -->
          <el-submenu index="content" v-if="user.role === 'ADMIN'" class="submenu">
            <template slot="title">
              <i class="el-icon-document-copy menu-icon"></i>
              <span>内容管理</span>
            </template>
            <el-menu-item index="/banner" class="menu-item">
              <i class="el-icon-picture menu-icon"></i>
              <span>轮播图</span>
            </el-menu-item>
            <el-menu-item index="/notice" class="menu-item">
              <i class="el-icon-bell menu-icon"></i>
              <span>公告管理</span>
            </el-menu-item>
            <el-menu-item index="/articleCategory" class="menu-item">
              <i class="el-icon-folder menu-icon"></i>
              <span>文章分类</span>
            </el-menu-item>
            <el-menu-item index="/article" class="menu-item">
              <i class="el-icon-notebook-2 menu-icon"></i>
              <span>文章管理</span>
            </el-menu-item>
          </el-submenu>

          <!-- 营销管理 -->
          <el-menu-item v-if="user.role === 'ADMIN'" index="/promotion" class="menu-item">
            <i class="el-icon-present menu-icon"></i>
            <span slot="title">促销活动</span>
          </el-menu-item>

          <!-- 数据统计 -->
          <el-menu-item v-if="user.role === 'ADMIN'" index="/statistics" class="menu-item">
            <i class="el-icon-data-analysis menu-icon"></i>
            <span slot="title">数据统计</span>
          </el-menu-item>
          

          <!-- 用户管理 -->
          <el-submenu index="user" v-if="user.role === 'ADMIN'" class="submenu">
            <template slot="title">
              <i class="el-icon-s-custom menu-icon"></i>
              <span>用户管理</span>
            </template>
            <el-menu-item index="/admin" class="menu-item">
              <i class="el-icon-s-tools menu-icon"></i>
              <span>管理员信息</span>
            </el-menu-item>
            <el-menu-item index="/user" class="menu-item">
              <i class="el-icon-user-solid menu-icon"></i>
              <span>用户信息</span>
            </el-menu-item>
          </el-submenu>
        </el-menu>
      </div>

      <!--  数据表格  -->
      <div class="manager-main-right">
        <transition name="fade-transform" mode="out-in">
          <router-view @update:user="updateUser" />
        </transition>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: "Manager",
  data() {
    return {
      user: JSON.parse(localStorage.getItem("xm-user") || "{}"),
      isCollapse: false,
    };
  },
  created() {
    if (!this.user.id) {
      this.$router.push("/login");
    }
    // 设置网页标题
    document.title = "雅美石材卫浴管理系统";
  },
  methods: {
    updateUser() {
      this.user = JSON.parse(localStorage.getItem("xm-user") || "{}"); // 重新获取下用户的最新信息
    },
    goToPerson() {
      if (this.user.role === "ADMIN") {
        this.$router.push("/adminPerson");
      }
      if (this.user.role === "USER") {
        this.$router.push("/userPerson");
      }
      if (this.user.role === "TEACHER") {
        this.$router.push("/teacher/person");
      }
    },
    logout() {
      localStorage.removeItem("xm-user");
      this.$router.push("/login");
    },
    toggleFullScreen() {
      if (!document.fullscreenElement) {
        document.documentElement.requestFullscreen();
      } else {
        if (document.exitFullscreen) {
          document.exitFullscreen();
        }
      }
    },
    refreshPage() {
      location.reload();
    },
    goToFront() {
      this.$router.push("/front/home");
    },
  },
};
</script>

<style scoped>
@import "@/assets/css/manager.css";

/* Logo图标样式 */
.logo-icon {
  width: 36px;
  height: 36px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: #fff;
  transition: all 0.3s;
}

.logo-icon:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: scale(1.05);
}

/* 头部图标组 */
.header-icon-group {
  display: flex;
  align-items: center;
  margin-right: 16px;
}

.header-icon {
  color: #fff;
  font-size: 20px;
  margin: 0 10px;
  cursor: pointer;
  transition: all 0.3s;
  opacity: 0.85;
}

.header-icon:hover {
  opacity: 1;
  transform: scale(1.15);
}

/* 头像下拉箭头 */
.avatar-arrow {
  color: rgba(255, 255, 255, 0.7);
  margin-left: 6px;
  font-size: 12px;
  transition: transform 0.3s;
}

/* 菜单图标 */
.menu-icon {
  margin-right: 10px;
  font-size: 18px;
  width: 24px;
  text-align: center;
  transition: color 0.3s;
}

/* 子菜单样式 */
.submenu {
  transition: all 0.3s;
}

/* 菜单项样式 */
.menu-item {
  transition: all 0.3s;
}

/* 页面切换动画 */
.fade-transform-enter-active,
.fade-transform-leave-active {
  transition: all 0.3s ease;
}

.fade-transform-enter {
  opacity: 0;
  transform: translateX(20px);
}

.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(-20px);
}

/* 响应式调整 */
@media screen and (max-width: 768px) {
  .manager-header-center {
    display: none;
  }

  .manager-header-right .avatar div {
    display: none;
  }
}
</style>
