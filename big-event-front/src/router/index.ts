import { createRouter, createWebHistory } from 'vue-router';
import Login from '../views/Login.vue';
import Register from '../views/Register.vue';
import Home from '../views/Home.vue';
import ArticleDetail from '../views/ArticleDetail.vue';
import ArticleEdit from '../views/ArticleEdit.vue';
import Category from '../views/Category.vue';
import UserProfile from '../views/UserProfile.vue';
import AiChat from '../views/AiChat.vue';

const routes = [
  { path: '/login', component: Login, meta: { requiresAuth: false } },
  { path: '/register', component: Register, meta: { requiresAuth: false } },
  { path: '/home', component: Home, meta: { requiresAuth: true } },
  { path: '/article/detail/:id', component: ArticleDetail, meta: { requiresAuth: true } },
  { path: '/article/edit/:id?', component: ArticleEdit, meta: { requiresAuth: true } },
  { path: '/category', component: Category, meta: { requiresAuth: true } },
  { path: '/category/add', component: Category, meta: { requiresAuth: true } },
  { path: '/user/profile', component: UserProfile, meta: { requiresAuth: true } },
  { path: '/ai/chat', component: AiChat, meta: { requiresAuth: true } },
  { path: '/', redirect: '/login' },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

// 路由守卫：检查登录状态
router.beforeEach((to, from) => {
  const token = localStorage.getItem('token');
  console.log('路由守卫执行:', {
    to: to.path,
    requiresAuth: to.meta.requiresAuth,
    hasToken: !!token,
    token: token ? '存在' : '不存在'
  });
  
  if (to.meta.requiresAuth && !token) {
    console.log('需要认证但没有token，重定向到登录页面');
    return '/login';
  } else if ((to.path === '/login' || to.path === '/register') && token) {
    console.log('已有token，访问登录/注册页面，重定向到首页');
    return '/home';
  }
  console.log('路由通过');
  return true;
});

export default router;