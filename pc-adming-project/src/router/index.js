import { createRouter, createWebHistory } from 'vue-router'
import { useAdminStore } from '@/store'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue')
  },
  {
    path: '/',
    component: () => import('@/views/Layout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue')
      },
      {
        path: 'resource',
        name: 'ResourceList',
        component: () => import('@/views/ResourceList.vue')
      },
      {
        path: 'category',
        name: 'CategoryList',
        component: () => import('@/views/CategoryList.vue')
      },
      {
        path: 'user',
        name: 'UserList',
        component: () => import('@/views/UserList.vue')
      },
      {
        path: 'memberRecord',
        name: 'MemberRecordList',
        component: () => import('@/views/MemberRecordList.vue')
      },
      {
        path: 'systemUser',
        name: 'AdminUserList',
        component: () => import('@/views/AdminUserList.vue')
      },
      {
        path: 'setting',
        name: 'SystemSetting',
        component: () => import('@/views/SystemSetting.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const adminStore = useAdminStore()
  if (to.path !== '/login' && !adminStore.token) {
    next('/login')
  } else {
    next()
  }
})

export default router
