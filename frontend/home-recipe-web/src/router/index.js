import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const routes = [
  // Portal routes - unified login entry
  {
    path: '/portal',
    component: () => import('@/views/portal/PortalLayout.vue'),
    children: [
      {
        path: 'login',
        name: 'PortalLogin',
        component: () => import('@/views/portal/PortalLogin.vue'),
        meta: { title: '登录', guest: true }
      },
      {
        path: 'select',
        name: 'ProjectSelect',
        component: () => import('@/views/portal/ProjectSelect.vue'),
        meta: { title: '选择服务', requiresAuth: true }
      }
    ]
  },

  // Guest routes
  {
    path: '/',
    component: () => import('@/layouts/GuestLayout.vue'),
    children: [
      {
        path: '',
        name: 'Menu',
        component: () => import('@/views/guest/Menu.vue'),
        meta: { title: '今日菜单' }
      },
      {
        path: 'recipe/:id',
        name: 'RecipeDetail',
        component: () => import('@/views/guest/RecipeDetail.vue'),
        meta: { title: '菜品详情' }
      },
      {
        path: 'cart',
        name: 'Cart',
        component: () => import('@/views/guest/Cart.vue'),
        meta: { title: '我的点单' }
      }
    ]
  },

  // Login (redirect to portal)
  {
    path: '/login',
    redirect: '/portal/login'
  },

  // Admin routes
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: '',
        redirect: '/admin/dashboard'
      },
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/admin/Dashboard.vue'),
        meta: { title: '管理首页' }
      },
      {
        path: 'recipes',
        name: 'AdminRecipes',
        component: () => import('@/views/admin/RecipeList.vue'),
        meta: { title: '菜谱管理' }
      },
      {
        path: 'recipes/new',
        name: 'NewRecipe',
        component: () => import('@/views/admin/RecipeEdit.vue'),
        meta: { title: '添加菜谱' }
      },
      {
        path: 'recipes/:id/edit',
        name: 'EditRecipe',
        component: () => import('@/views/admin/RecipeEdit.vue'),
        meta: { title: '编辑菜谱' }
      },
      {
        path: 'orders',
        name: 'Orders',
        component: () => import('@/views/admin/OrderList.vue'),
        meta: { title: '订单管理' }
      }
    ]
  },

  // 404
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFound.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// Navigation guard
router.beforeEach(async (to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 家庭助手` : '家庭助手'

  const authStore = useAuthStore()

  if (to.meta.requiresAuth && !authStore.isAuthenticated) {
    // Redirect to portal login for protected routes
    next({ name: 'PortalLogin', query: { redirect: to.fullPath } })
  } else if (to.meta.guest && authStore.isAuthenticated) {
    // Already logged in, redirect to project select
    next({ name: 'ProjectSelect' })
  } else {
    next()
  }
})

export default router
