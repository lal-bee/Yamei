import Vue from 'vue'
import VueRouter from 'vue-router'
// 导入Chat组件进行直接引用而非懒加载
import Chat from '../views/front/Chat.vue'

Vue.use(VueRouter)

// 解决导航栏或者底部导航tabBar中的vue-router在3.0版本以上频繁点击菜单报错的问题。
const originalPush = VueRouter.prototype.push
VueRouter.prototype.push = function push(location) {
  return originalPush.call(this, location).catch(err => err)
}

const routes = [
  {
    path: '/',
    name: 'Manager',
    component: () => import('../views/Manager.vue'),
    redirect: '/home',
    children: [
      { path: '403', name: 'NoAuth', meta: { name: '无权限' }, component: () => import('../views/manager/403') },
      { path: 'home', name: 'Home', meta: { name: '系统首页' }, component: () => import('../views/manager/Home') },
      { path: 'admin', name: 'Admin', meta: { name: '管理员信息' }, component: () => import('../views/manager/Admin') },
      { path: 'adminPerson', name: 'AdminPerson', meta: { name: '个人信息' }, component: () => import('../views/manager/AdminPerson') },
      { path: 'userPerson', name: 'UserPerson', meta: { name: '个人信息' }, component: () => import('../views/manager/UserPerson') },
      { path: 'password', name: 'Password', meta: { name: '修改密码' }, component: () => import('../views/manager/Password') },
      { path: 'notice', name: 'Notice', meta: { name: '公告信息' }, component: () => import('../views/manager/Notice') },
      { path: 'user', name: 'User', meta: { name: '用户管理' }, component: () => import('../views/manager/User') },
      { path: 'teacher', name: 'Teacher', meta: { name: '老师信息' }, component: () => import('../views/manager/Teacher') },
      // 商品管理
      { path: 'category', name: 'Category', meta: { name: '商品分类' }, component: () => import('../views/manager/Category') },
      { path: 'product', name: 'Product', meta: { name: '商品管理' }, component: () => import('../views/manager/Product') },
      // 订单管理
      { path: 'orders', name: 'Orders', meta: { name: '订单管理' }, component: () => import('../views/manager/Orders') },
      { path: 'customOrder', name: 'CustomOrder', meta: { name: '定制订单' }, component: () => import('../views/manager/CustomOrder') },
      // 售后管理
      { path: 'afterSale', name: 'AfterSale', meta: { name: '售后管理' }, component: () => import('../views/manager/AfterSale') },
      // 客服管理
      { path: 'customerService', name: 'CustomerService', meta: { name: '客服中心' }, component: () => import('../views/manager/CustomerService') },
      // 内容管理
      { path: 'banner', name: 'Banner', meta: { name: '轮播图管理' }, component: () => import('../views/manager/Banner') },
      { path: 'articleCategory', name: 'ArticleCategory', meta: { name: '文章分类' }, component: () => import('../views/manager/ArticleCategory') },
      { path: 'article', name: 'Article', meta: { name: '文章管理' }, component: () => import('../views/manager/Article') },
      // 营销管理
      { path: 'promotion', name: 'Promotion', meta: { name: '促销活动' }, component: () => import('../views/manager/Promotion') },
      // 数据统计
      { path: 'statistics', name: 'Statistics', meta: { name: '数据统计' }, component: () => import('../views/manager/Statistics') },
    ]
  },
  {
    path: '/front',
    name: 'Front',
    component: () => import('../views/front/Layout.vue'),
    redirect: '/front/home',
    children: [
      { path: 'home', name: 'FrontHome', meta: { name: '系统首页' }, component: () => import('../views/front/Home') },
      { path: 'person', name: 'FrontPerson', meta: { name: '个人信息' }, component: () => import('../views/front/Person') },
      // 使用直接导入的组件，而不是懒加载
      { path: 'chat', name: 'FrontChat', meta: { name: 'AI助手' }, component: Chat },
    ]
  },
  {
    path: '/teacher',
    name: 'TeacherView',
    component: () => import('../views/Manager.vue'),
    redirect: '/teacher/projectReview',
    children: [
      { path: 'home', name: 'TeacherHome', meta: { name: '系统首页' }, component: () => import('../views/manager/Home') },
      { path: 'person', name: 'TeacherPerson', meta: { name: '个人信息' }, component: () => import('../views/manager/UserPerson') },
      { path: 'password', name: 'TeacherPassword', meta: { name: '修改密码' }, component: () => import('../views/manager/Password') },
    ]
  },
  { path: '/login', name: 'Login', meta: { name: '登录' }, component: () => import('../views/Login.vue') },
  { path: '/register', name: 'Register', meta: { name: '注册' }, component: () => import('../views/Register.vue') },
  { path: '*', name: 'NotFound', meta: { name: '无法访问' }, component: () => import('../views/404.vue') },
]

const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes
})

// 添加全局导航守卫用于调试
router.beforeEach((to, from, next) => {
  console.log('路由跳转:', from.path, '->', to.path);
  next();
});

export default router
