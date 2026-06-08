import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/auth/Login.vue'),
    meta: { guest: true, title: '登录' },
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/auth/Register.vue'),
    meta: { guest: true, title: '注册' },
  },
  {
    path: '/',
    component: () => import('@/layouts/StudentLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: '',
        name: 'Home',
        component: () => import('@/views/home/Index.vue'),
        meta: { title: '首页' },
      },
      {
        path: 'reading',
        name: 'ReadingList',
        component: () => import('@/views/reading/List.vue'),
        meta: { title: '阅读训练' },
      },
      {
        path: 'reading/:id',
        name: 'ReadingDetail',
        component: () => import('@/views/reading/Detail.vue'),
        meta: { title: '阅读详情' },
      },
      {
        path: 'listening',
        name: 'ListeningList',
        component: () => import('@/views/listening/List.vue'),
        meta: { title: '听力训练' },
      },
      {
        path: 'listening/:id',
        name: 'ListeningDetail',
        component: () => import('@/views/listening/Detail.vue'),
        meta: { title: '听力详情' },
      },
      {
        path: 'test',
        name: 'Test',
        component: () => import('@/views/test/Index.vue'),
        meta: { title: '测试' },
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/Index.vue'),
        meta: { title: '个人中心' },
      },
      {
        path: 'favorites',
        name: 'Favorites',
        component: () => import('@/views/profile/Favorites.vue'),
        meta: { title: '收藏词汇' },
      },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  },
})

router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()
  document.title = to.meta.title
    ? `${to.meta.title} - 英语训练系统`
    : '英语阅读听力训练系统'

  if (to.meta.requiresAuth && !authStore.isLoggedIn) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
  } else if (to.meta.guest && authStore.isLoggedIn) {
    next({ name: 'Home' })
  } else {
    next()
  }
})

export default router
