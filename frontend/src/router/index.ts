import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

// 页面组件
import HomePage from '@/views/home/HomePage.vue'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'Home',
    component: HomePage,
    meta: {
      title: '首页',
      requiresAuth: false
    }
  },
  {
    path: '/about',
    name: 'About',
    component: () => import('@/views/AboutPage.vue'),
    meta: {
      title: '关于我们',
      requiresAuth: false
    }
  },
  {
    path: '/products',
    name: 'Products',
    component: () => import('@/views/product/ProductListPage.vue'),
    meta: {
      title: '产品列表',
      requiresAuth: false
    }
  },
  {
    path: '/contact',
    name: 'Contact',
    component: () => import('@/views/ContactPage.vue'),
    meta: {
      title: '联系我们',
      requiresAuth: false
    }
  },
  {
    path: '/brands',
    name: 'Brands',
    component: () => import('@/views/BrandsPage.vue'),
    meta: {
      title: '品牌专区',
      requiresAuth: false
    }
  },
  {
    path: '/wholesale',
    name: 'Wholesale',
    component: () => import('@/views/WholesalePage.vue'),
    meta: {
      title: '企业采购',
      requiresAuth: false
    }
  },
  // 购物车和订单相关路由
  {
    path: '/cart',
    name: 'Cart',
    component: () => import('@/views/order/CartPage.vue'),
    meta: {
      title: '购物车',
      requiresAuth: false
    }
  },
  {
    path: '/checkout',
    name: 'Checkout',
    component: () => import('@/views/order/CheckoutPage.vue'),
    meta: {
      title: '订单确认',
      requiresAuth: true
    }
  },
  {
    path: '/orders',
    name: 'Orders',
    component: () => import('@/views/order/OrderListPage.vue'),
    meta: {
      title: '我的订单',
      requiresAuth: true
    }
  },
  {
    path: '/orders/:id',
    name: 'OrderDetail',
    component: () => import('@/views/order/OrderDetailPage.vue'),
    meta: {
      title: '订单详情',
      requiresAuth: true
    }
  },
  // 支付相关路由
  {
    path: '/payment/:orderId',
    name: 'Payment',
    component: () => import('@/views/payment/PaymentPage.vue'),
    meta: {
      title: '支付页面',
      requiresAuth: true
    }
  },
  {
    path: '/payment/success',
    name: 'PaymentSuccess',
    component: () => import('@/views/payment/PaymentSuccessPage.vue'),
    meta: {
      title: '支付成功',
      requiresAuth: true
    }
  },
  {
    path: '/payment/failure',
    name: 'PaymentFailure',
    component: () => import('@/views/payment/PaymentFailurePage.vue'),
    meta: {
      title: '支付失败',
      requiresAuth: true
    }
  },
  // 用户相关路由
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/user/LoginPage.vue'),
    meta: {
      title: '登录',
      requiresAuth: false,
      hideForAuth: true // 已登录用户隐藏
    }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/views/user/ProfilePage.vue'),
    meta: {
      title: '个人资料',
      requiresAuth: true
    }
  },
  // 额外页面路由
  {
    path: '/favorites',
    name: 'Favorites',
    component: () => import('@/views/user/FavoritesPage.vue'),
    meta: {
      title: '我的收藏',
      requiresAuth: true
    }
  },
  {
    path: '/help',
    name: 'Help',
    component: () => import('@/views/HelpPage.vue'),
    meta: {
      title: '帮助中心',
      requiresAuth: false
    }
  },
  {
    path: '/shipping',
    name: 'Shipping',
    component: () => import('@/views/ShippingPage.vue'),
    meta: {
      title: '配送信息',
      requiresAuth: false
    }
  },
  {
    path: '/returns',
    name: 'Returns',
    component: () => import('@/views/ReturnsPage.vue'),
    meta: {
      title: '退换货政策',
      requiresAuth: false
    }
  },
  {
    path: '/careers',
    name: 'Careers',
    component: () => import('@/views/CareersPage.vue'),
    meta: {
      title: '招贤纳士',
      requiresAuth: false
    }
  },
  {
    path: '/privacy',
    name: 'Privacy',
    component: () => import('@/views/PrivacyPage.vue'),
    meta: {
      title: '隐私政策',
      requiresAuth: false
    }
  },
  {
    path: '/terms',
    name: 'Terms',
    component: () => import('@/views/TermsPage.vue'),
    meta: {
      title: '服务条款',
      requiresAuth: false
    }
  },
  // 管理后台测试入口
  {
    path: '/admin-test',
    name: 'AdminTest',
    component: () => import('@/views/admin/AdminTestEntry.vue'),
    meta: {
      title: '管理后台测试入口',
      requiresAuth: false
    }
  },
  // 管理后台路由
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('@/views/admin/AdminLayout.vue'),
    meta: {
      title: '管理后台',
      requiresAuth: true,
      requiresAdmin: true
    },
    children: [
      {
        path: '',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/Dashboard.vue'),
        meta: {
          title: '控制台',
          requiresAuth: true,
          requiresAdmin: true
        }
      },
      {
        path: 'products',
        name: 'AdminProducts',
        component: () => import('@/views/admin/ProductManagement.vue'),
        meta: {
          title: '产品管理',
          requiresAuth: true,
          requiresAdmin: true
        }
      },
      {
        path: 'categories',
        name: 'AdminCategories',
        component: () => import('@/views/admin/CategoryManagement.vue'),
        meta: {
          title: '分类管理',
          requiresAuth: true,
          requiresAdmin: true
        }
      },
      {
        path: 'brands',
        name: 'AdminBrands',
        component: () => import('@/views/admin/BrandManagement.vue'),
        meta: {
          title: '品牌管理',
          requiresAuth: true,
          requiresAdmin: true
        }
      },
      {
        path: 'orders',
        name: 'AdminOrders',
        component: () => import('@/views/admin/OrderManagement.vue'),
        meta: {
          title: '订单管理',
          requiresAuth: true,
          requiresAdmin: true
        }
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/UserManagement.vue'),
        meta: {
          title: '用户管理',
          requiresAuth: true,
          requiresAdmin: true
        }
      },
      {
        path: 'collection',
        name: 'AdminCollection',
        component: () => import('@/views/admin/ProductCollection.vue'),
        meta: {
          title: '产品采集',
          requiresAuth: true,
          requiresAdmin: true
        }
      },
      {
        path: 'settings',
        name: 'AdminSettings',
        component: () => import('@/views/admin/SystemSettings.vue'),
        meta: {
          title: '系统设置',
          requiresAuth: true,
          requiresAdmin: true
        }
      }
    ]
  },
  // 404页面
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFoundPage.vue'),
    meta: {
      title: '页面未找到'
    }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) {
      return savedPosition
    } else {
      return { top: 0 }
    }
  }
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  if (to.meta.title) {
    document.title = `${to.meta.title} - Global Fashion Store`
  }
  
  // 暂时跳过身份验证检查，便于开发和测试
  // TODO: 在生产环境中启用身份验证
  /*
  if (to.meta.requiresAuth) {
    // 检查用户是否已登录
    const token = localStorage.getItem('token')
    if (!token) {
      next('/login')
      return
    }
    
    if (to.meta.requiresAdmin) {
      // 检查用户是否为管理员
      const userRole = localStorage.getItem('userRole')
      if (userRole !== 'admin' && userRole !== 'super_admin') {
        next('/')
        return
      }
    }
  }
  */
  
  next()
})

export default router