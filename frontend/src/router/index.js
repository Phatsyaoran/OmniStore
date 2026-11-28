import { createRouter, createWebHistory } from 'vue-router'
import { useAuth } from '../composables/useAuth'
import StorefrontView from '../views/StorefrontView.vue'
import ProductDetailView from '../views/ProductDetailView.vue'
import CheckoutView from '../views/CheckoutView.vue'
import AdminLoginView from '../views/AdminLoginView.vue'
import CustomizeView from '../views/CustomizeView.vue'
import AdminProductsView from '../views/AdminProductsView.vue'
import AdminCategoriesView from '../views/AdminCategoriesView.vue'
import AdminOrdersView from '../views/AdminOrdersView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      name: 'storefront',
      component: StorefrontView
    },
    {
      path: '/products/:id',
      name: 'product-detail',
      component: ProductDetailView
    },
    {
      path: '/checkout',
      name: 'checkout',
      component: CheckoutView
    },
    {
      path: '/admin/login',
      name: 'admin-login',
      component: AdminLoginView
    },
    {
      path: '/admin',
      redirect: '/admin/customize'
    },
    {
      path: '/admin/customize',
      name: 'admin-customize',
      component: CustomizeView,
      meta: { requiresAuth: true }
    },
    {
      path: '/admin/products',
      name: 'admin-products',
      component: AdminProductsView,
      meta: { requiresAuth: true }
    },
    {
      path: '/admin/categories',
      name: 'admin-categories',
      component: AdminCategoriesView,
      meta: { requiresAuth: true }
    },
    {
      path: '/admin/orders',
      name: 'admin-orders',
      component: AdminOrdersView,
      meta: { requiresAuth: true }
    }
  ],
  scrollBehavior() {
    return { top: 0 }
  }
})

router.beforeEach((to) => {
  const { isAuthenticated } = useAuth()
  if (to.meta.requiresAuth && !isAuthenticated.value) {
    return {
      path: '/admin/login',
      query: { redirect: to.fullPath }
    }
  }
  if (to.path === '/admin/login' && isAuthenticated.value) {
    return '/admin/customize'
  }
  return true
})

export default router
