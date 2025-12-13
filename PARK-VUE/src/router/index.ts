import { createRouter, createWebHistory } from 'vue-router'
import MainLayout from '@/components/layout/MainLayout.vue'
import LoginView from '@/views/auth/LoginView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: LoginView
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
          component: () => import('@/views/marketing/MarketingView.vue')
        },
        {
          path: 'system',
          name: 'system',
          component: () => import('@/views/system/SystemView.vue')
        }
      ]
    }
  ]
})

// Navigation guard
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.name !== 'login' && !token) {
    // next({ name: 'login' }) // Commented out for development convenience
    next()
  } else {
    next()
  }
})

export default router
