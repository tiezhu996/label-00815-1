import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', guest: true },
  },
  {
    path: '/',
    component: () => import('@/layouts/AdminLayout.vue'),
    redirect: '/dashboard',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/Index.vue'),
        meta: { title: '仪表盘', icon: 'Odometer' },
      },
      {
        path: 'vocabulary',
        name: 'Vocabulary',
        component: () => import('@/views/vocabulary/Index.vue'),
        meta: { title: '词汇管理', icon: 'Collection' },
      },
      {
        path: 'reading',
        name: 'Reading',
        component: () => import('@/views/reading/Index.vue'),
        meta: { title: '阅读管理', icon: 'Reading' },
      },
      {
        path: 'listening',
        name: 'Listening',
        component: () => import('@/views/listening/Index.vue'),
        meta: { title: '听力管理', icon: 'Headset' },
      },
      {
        path: 'student',
        name: 'Student',
        component: () => import('@/views/student/Index.vue'),
        meta: { title: '学员管理', icon: 'User' },
      },
      {
        path: 'admin',
        name: 'Admin',
        component: () => import('@/views/admin/Index.vue'),
        meta: { title: '管理员管理', icon: 'UserFilled' },
      },
      {
        path: 'category',
        name: 'Category',
        component: () => import('@/views/category/Index.vue'),
        meta: { title: '分类管理', icon: 'Menu' },
      },
      {
        path: 'question',
        name: 'Question',
        component: () => import('@/views/question/Index.vue'),
        meta: { title: '测试题管理', icon: 'EditPen' },
      },
    ],
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/dashboard',
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

// 导航守卫
router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()
  document.title = `${to.meta.title || '管理后台'} - 英语训练系统`

  if (to.meta.requiresAuth && !authStore.token) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
  } else if (to.meta.guest && authStore.token) {
    next({ name: 'Dashboard' })
  } else {
    next()
  }
})

export default router
