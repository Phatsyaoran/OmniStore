import { useAuth } from '../composables/useAuth'

const API_BASE = (import.meta.env.VITE_API_BASE_URL || '').replace(/\/$/, '')

async function request(path, options = {}) {
  const { getToken, logout } = useAuth()
  const token = getToken()

  const headers = {
    'Content-Type': 'application/json',
    ...(options.headers || {})
  }
  if (token) {
    headers.Authorization = `Bearer ${token}`
  }

  const res = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers
  })

  if (res.status === 401) {
    logout()
    if (typeof window !== 'undefined' && window.location.pathname.startsWith('/admin') && window.location.pathname !== '/admin/login') {
      window.location.href = `/admin/login?redirect=${encodeURIComponent(window.location.pathname)}`
    }
  }

  if (!res.ok) {
    let message = `Lỗi kết nối (${res.status})`
    try {
      const errBody = await res.json()
      if (errBody?.message) message = errBody.message
    } catch {
      // ignore non-json error body
    }
    throw new Error(message)
  }

  if (res.status === 204) return null
  return res.json()
}

export const api = {
  // Public Storefront
  getStoreConfig() {
    return request('/api/store/config')
  },
  getCategories() {
    return request('/api/categories')
  },
  getAttributeFacets() {
    return request('/api/products/facets')
  },
  getProducts({ q, categorySlug, sort, attributes } = {}) {
    const params = new URLSearchParams()
    if (q && q.trim()) params.set('q', q.trim())
    if (categorySlug) params.set('categorySlug', categorySlug)
    if (sort) params.set('sort', sort)
    if (attributes) {
      Object.entries(attributes).forEach(([k, v]) => {
        if (v) params.set(`attr.${k}`, v)
      })
    }
    const qs = params.toString()
    return request(`/api/products${qs ? `?${qs}` : ''}`)
  },
  getProductById(id) {
    return request(`/api/products/${id}`)
  },
  createOrder(payload) {
    return request('/api/orders', {
      method: 'POST',
      body: JSON.stringify(payload)
    })
  },

  // Auth
  login(username, password) {
    return request('/api/auth/login', {
      method: 'POST',
      body: JSON.stringify({ username, password })
    })
  },
  getMe() {
    return request('/api/auth/me')
  },

  // Protected Admin — Storefront Customizer
  updateStoreConfig(payload) {
    return request('/api/store/config', {
      method: 'PUT',
      body: JSON.stringify(payload)
    })
  },
  applyPreset(presetKey) {
    return request(`/api/store/presets/${encodeURIComponent(presetKey)}`, {
      method: 'POST'
    })
  },

  // Protected Admin — Categories
  adminListCategories() {
    return request('/api/admin/categories')
  },
  adminCreateCategory(payload) {
    return request('/api/admin/categories', {
      method: 'POST',
      body: JSON.stringify(payload)
    })
  },
  adminUpdateCategory(id, payload) {
    return request(`/api/admin/categories/${id}`, {
      method: 'PUT',
      body: JSON.stringify(payload)
    })
  },
  adminDeleteCategory(id) {
    return request(`/api/admin/categories/${id}`, {
      method: 'DELETE'
    })
  },

  // Protected Admin — Products
  adminListProducts() {
    return request('/api/admin/products')
  },
  adminCreateProduct(payload) {
    return request('/api/admin/products', {
      method: 'POST',
      body: JSON.stringify(payload)
    })
  },
  adminUpdateProduct(id, payload) {
    return request(`/api/admin/products/${id}`, {
      method: 'PUT',
      body: JSON.stringify(payload)
    })
  },
  adminDeleteProduct(id) {
    return request(`/api/admin/products/${id}`, {
      method: 'DELETE'
    })
  },

  // Protected Admin — Orders
  adminListOrders(status = '') {
    const qs = status && status !== 'ALL' ? `?status=${encodeURIComponent(status)}` : ''
    return request(`/api/admin/orders${qs}`)
  },
  adminUpdateOrderStatus(id, status) {
    return request(`/api/admin/orders/${id}/status`, {
      method: 'PATCH',
      body: JSON.stringify({ status })
    })
  }
}
