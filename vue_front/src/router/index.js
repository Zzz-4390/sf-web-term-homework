import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/login/LoginView.vue'),
    meta: { title: '登录', public: true }
  },
  {
    path: '/',
    component: () => import('../views/layout/LayoutView.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/dashboard/DashboardView.vue'),
        meta: { title: '首页', public: true }
      },
      {
        path: 'items',
        name: 'Items',
        component: () => import('../views/items/ItemsView.vue'),
        meta: { title: '失物招领', public: true }
      },
      {
        path: 'items/:id',
        name: 'ItemDetail',
        component: () => import('../views/items/ItemDetailView.vue'),
        meta: { title: '物品详情', public: true }
      },
      {
        path: 'publish',
        name: 'Publish',
        component: () => import('../views/publish/PublishView.vue'),
        meta: { title: '发布物品', requiresAuth: true }
      },
      {
        path: 'claims',
        name: 'Claims',
        component: () => import('../views/claims/ClaimsView.vue'),
        meta: { title: '我的认领', requiresAuth: true }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('../views/profile/ProfileView.vue'),
        meta: { title: '个人中心', requiresAuth: true }
      },
      {
        path: 'mine',
        name: 'Mine',
        component: () => import('../views/mine/MineView.vue'),
        meta: { title: '我的物品', requiresAuth: true }
      },
      {
        path: 'admin/users',
        name: 'AdminUsers',
        component: () => import('../views/admin/AdminUsersView.vue'),
        meta: { title: '用户管理', requiresAuth: true, roles: ['ADMIN'] }
      },
      {
        path: 'admin/claims',
        name: 'AdminClaims',
        component: () => import('../views/admin/AdminClaimsView.vue'),
        meta: { title: '认领审核', requiresAuth: true, roles: ['ADMIN'] }
      },
      {
        path: 'admin/items',
        name: 'AdminItems',
        component: () => import('../views/admin/AdminItemsView.vue'),
        meta: { title: '物品管理', requiresAuth: true, roles: ['ADMIN'] }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('../views/error/NotFoundView.vue'),
    meta: { title: '404 - 页面未找到' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 校园失物招领管理系统` : '校园失物招领管理系统'

  const token = localStorage.getItem('token')

  if (to.meta.requiresAuth) {
    // 需要登录的路由
    if (!token) {
      next({ name: 'Login', query: { redirect: to.fullPath } })
      return
    }

    // 角色权限校验
    if (to.meta.roles) {
      const userInfo = JSON.parse(localStorage.getItem('userInfo') || 'null')
      const userRoles = userInfo?.roles || []
      const hasPermission = to.meta.roles.some((role) => userRoles.includes(role))
      if (!hasPermission) {
        next({ name: 'Dashboard' })
        return
      }
    }

    next()
  } else if (to.path === '/login' && token) {
    // 已登录访问登录页，跳转首页
    next({ name: 'Dashboard' })
  } else {
    next()
  }
})

export default router
