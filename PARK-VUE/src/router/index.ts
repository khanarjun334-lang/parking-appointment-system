import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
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
      path: '/operator-dashboard',
      redirect: '/operator/dashboard'
    },
    {
      path: '/',
      component: MainLayout,
      redirect: '/dashboard',
      children: [
        {
          path: 'dashboard',
          name: 'dashboard',
          component: () => import('@/views/dashboard/DashboardView.vue'),
          meta: { roles: ['admin'] }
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
              path: 'approval',
              name: 'parking-approval',
              component: () => import('@/views/parking/ParkingApprovalView.vue'),
              meta: { roles: ['admin'] }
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
          path: 'qrcode/verify',
          name: 'qrcode-verify',
          component: () => import('@/views/order/QrVerifyView.vue'),
          meta: { roles: ['admin', 'operator'] }
        },
        {
          path: 'verification',
          name: 'verification',
          component: () => import('@/views/verification/VerificationView.vue'),
          meta: { roles: ['admin', 'operator'] }
        },
        {
          path: 'users',
          name: 'users',
          component: () => import('@/views/user/UserListView.vue'),
          meta: { roles: ['admin'] }
        },
        {
          path: 'marketing',
          name: 'marketing',
          redirect: '/marketing/rules',
          children: [
            {
              path: 'rules',
              name: 'marketing-rules',
              component: () => import('@/views/marketing/PricingRuleView.vue'),
              meta: { roles: ['admin', 'operator'] }
            },
            {
              path: 'coupons',
              name: 'marketing-coupons',
              component: () => import('@/views/marketing/CouponListView.vue'),
              meta: { roles: ['admin', 'operator'] }
            }
          ]
        },
        {
          path: 'finance',
          name: 'finance',
          redirect: '/finance/accounts',
          children: [
            {
              path: 'accounts',
              name: 'finance-accounts',
              component: () => import('@/views/finance/AccountManageView.vue'),
              meta: { roles: ['admin'] }
            },
            {
              path: 'settlements',
              name: 'finance-settlements',
              component: () => import('@/views/finance/SettlementListView.vue'),
              meta: { roles: ['admin', 'operator'] }
            }
          ]
        },
        {
          path: 'operator',
          redirect: '/operator/dashboard',
          meta: { roles: ['operator'] },
          children: [
            {
              path: 'dashboard',
              name: 'operator-dashboard',
              component: () => import('@/views/operator/OperatorDashboardView.vue')
            },
            {
              path: 'parking/:id',
              component: () => import('@/views/operator/parking/ParkingLotLayout.vue'),
              children: [
                {
                  path: '',
                  redirect: to => `/operator/parking/${to.params.id}/dashboard`
                },
                {
                  path: 'dashboard',
                  name: 'operator-parking-dashboard',
                  component: () => import('@/views/operator/parking/ParkingLotDashboard.vue')
                },
                {
                  path: 'rules',
                  name: 'operator-parking-rules',
                  component: () => import('@/views/operator/parking/PricingRulesManager.vue')
                },
                {
                  path: 'marketing',
                  name: 'operator-parking-marketing',
                  component: () => import('@/views/marketing/CouponListView.vue')
                }
              ]
            }
          ]
        },
        {
          path: 'system',
          name: 'system',
          redirect: '/system/roles',
          children: [
            {
              path: 'permissions',
              name: 'system-permissions',
              component: () => import('@/views/system/PermissionListView.vue'),
              meta: { roles: ['admin'] }
            },
            {
              path: 'roles',
              name: 'system-roles',
              component: () => import('@/views/system/RoleListView.vue'),
              meta: { roles: ['admin'] }
            },
            {
              path: 'operators',
              name: 'system-operators',
              component: () => import('@/views/system/OperatorListView.vue'),
              meta: { roles: ['admin'] }
            },
            {
              path: 'audit',
              name: 'system-audit',
              component: () => import('@/views/system/AuditLogView.vue'),
              meta: { roles: ['admin'] }
            }
          ]
        }
      ]
    }
  ]
})

router.beforeEach(async (to, from, next) => {
  const token = localStorage.getItem('token')
  const publicPaths = ['/login', '/register']
  if (!token && !publicPaths.includes(to.path)) {
    ElMessage.warning('请先登录')
    next({ path: '/login', query: { redirect: to.fullPath } })
    return
  }
  const userStore = useUserStore()
  if (token && !userStore.userInfo) {
    try {
      await userStore.loadUserInfo()
    } catch (_) {}
  }
  const routeRoles = (to.meta as any)?.roles as string[] | undefined
  if (routeRoles && routeRoles.length > 0) {
    const has = routeRoles.some(r => userStore.roles.includes(r))
    if (!has) {
      ElMessage.error('禁止访问，您没有权限')
      const fallback = userStore.roles.includes('operator')
        ? '/operator/dashboard'
        : (userStore.roles.includes('admin') ? '/dashboard' : '/parking/list')
      if (to.path === fallback) {
        next(false)
        return
      }
      next({ path: fallback })
      return
    }
  }
  if (token && publicPaths.includes(to.path)) {
    const target = userStore.roles.includes('operator')
      ? '/operator/dashboard'
      : (userStore.roles.includes('admin') ? '/dashboard' : '/parking/list')
    next({ path: target })
    return
  }
  next()
})

export default router
