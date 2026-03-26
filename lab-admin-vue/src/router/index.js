import { createRouter, createWebHistory } from 'vue-router'
import Layout from '../layout/index.vue'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/Home.vue'),
        meta: { title: '数据概览', requiresAuth: true }
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('../views/UserManagement.vue'),
        meta: { title: '用户管理', requiresAuth: true, role: '负责人' }
      },
      {
        path: 'device-types',
        name: 'DeviceTypes',
        component: () => import('../views/DeviceTypeManagement.vue'),
        meta: { title: '设备类型管理', requiresAuth: true, role: '负责人' }
      },
      {
        path: 'labs',
        name: 'Labs',
        component: () => import('../views/LabManagement.vue'),
        meta: { title: '实验室管理', requiresAuth: true, role: '负责人' }
      },
      {
        path: 'devices',
        name: 'Devices',
        component: () => import('../views/Devices.vue'),
        meta: { title: '设备管理', requiresAuth: true, role: '管理员' }
      },
      {
        path: 'apply-review',
        name: 'ApplyReview',
        component: () => import('../views/ApplyReview.vue'),
        meta: { title: '借还申请审核', requiresAuth: true, role: '管理员' }
      },
      {
        path: 'repair',
        name: 'Repair',
        component: () => import('../views/RepairManagement.vue'),
        meta: { title: '设备报修管理', requiresAuth: true, role: '管理员' }
      },
      {
        path: 'statistics',
        name: 'Statistics',
        component: () => import('../views/Statistics.vue'),
        meta: { title: '数据统计', requiresAuth: true, role: '负责人' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('../views/Profile.vue'),
        meta: { title: '个人中心', requiresAuth: true }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')

  if (to.path === '/login') {
    if (token) {
      next('/')
    } else {
      next()
    }
    return
  }

  if (to.meta.requiresAuth) {
    if (!token) {
      next('/login')
    } else {
      // 角色权限校验
      if (to.meta.role) {
        const userRole = userInfo.role
        if (to.meta.role === '负责人') {
          if (userRole === '负责人' || userRole === 'ROLE_负责人') {
            next()
          } else {
            next('/')
          }
        } else if (to.meta.role === '管理员') {
          if (userRole === '管理员' || userRole === '负责人' || userRole === 'ROLE_管理员' || userRole === 'ROLE_负责人') {
            next()
          } else {
            next('/')
          }
        } else {
          next()
        }
      } else {
        next()
      }
    }
  } else {
    next()
  }
})

export default router
