import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import MainLayout from '@/components/layout/MainLayout.vue'
import LoginView from '@/views/auth/LoginView.vue'
import RegisterView from '@/views/auth/RegisterView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: LoginView
    },
    {
      path: '/register',
      name: 'register',
      component: RegisterView
    },
    {
      path: '/',
      component: MainLayout,
      redirect: '/dashboard',
      children: [
        {
          path: 'dashboard',
          name: 'dashboard',
          component: () => import('@/views/dashboard/DashboardView.vue')
        },
        {
          path: 'parking',
          name: 'parking',
          redirect: '/parking/list',
          children: [
            {
              path: 'list',
              name: 'parking-list',
              component: () => import('@/views/parking/ParkingListView.vue')
            },
            {
              path: 'new',
              name: 'parking-new',
              component: () => import('@/views/parking/ParkingFormView.vue')
            },
            {
              path: 'edit/:id',
              name: 'parking-edit',
              component: () => import('@/views/parking/ParkingFormView.vue')
            },
            {
              path: ':id',
              name: 'parking-detail',
              component: () => import('@/views/parking/ParkingDetailView.vue')
            }
          ]
        },
        {
          path: 'orders',
          name: 'orders',
          component: () => import('@/views/order/OrderListView.vue')
        },
        {
          path: 'users',
          name: 'users',
          component: () => import('@/views/user/UserListView.vue')
        },
        {
          path: 'marketing',
          name: 'marketing',
          redirect: '/marketing/rules',
          children: [
            {
              path: 'rules',
              name: 'marketing-rules',
              component: () => import('@/views/marketing/PricingRuleView.vue')
            },
            {
              path: 'coupons',
              name: 'marketing-coupons',
              component: () => import('@/views/marketing/CouponListView.vue')
            }
          ]
        },
        {
          path: 'system',
          name: 'system',
          redirect: '/system/roles',
          children: [
            {
              path: 'roles',
              name: 'system-roles',
              component: () => import('@/views/system/RoleListView.vue')
            },
            {
              path: 'operators',
              name: 'system-operators',
              component: () => import('@/views/system/OperatorListView.vue')
            },
            {
              path: 'audit',
              name: 'system-audit',
              component: () => import('@/views/system/AuditLogView.vue')
            }
          ]
        }
      ]
    }
  ]
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const publicPaths = ['/login', '/register']
  if (!token && !publicPaths.includes(to.path)) {
    ElMessage.warning('请先登录')
    next({ path: '/login', query: { redirect: to.fullPath } })
    return
  }
  if (token && publicPaths.includes(to.path)) {
    next({ path: '/dashboard' })
    return
  }
  next()
})

export default router
