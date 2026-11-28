import { computed, reactive, watch } from 'vue'

const STORAGE_KEY = 'omnistore_cart_v2'

function loadCart() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    const parsed = raw ? JSON.parse(raw) : []
    return Array.isArray(parsed) ? parsed : []
  } catch {
    return []
  }
}

const state = reactive({
  items: loadCart(),
  isOpen: false
})

watch(
  () => state.items,
  (items) => {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(items))
    } catch {
      // ignore storage quota errors
    }
  },
  { deep: true }
)

function buildItemKey(productId, selectedAttributes = {}) {
  const sorted = Object.keys(selectedAttributes || {})
    .sort()
    .reduce((acc, k) => {
      if (selectedAttributes[k] != null && String(selectedAttributes[k]).trim() !== '') {
        acc[k] = String(selectedAttributes[k])
      }
      return acc
    }, {})
  return `${productId}::${JSON.stringify(sorted)}`
}

export function useCart() {
  const totalCount = computed(() =>
    state.items.reduce((sum, item) => sum + Number(item.quantity || 0), 0)
  )

  const subtotal = computed(() =>
    state.items.reduce((sum, item) => sum + Number(item.price || 0) * Number(item.quantity || 0), 0)
  )

  function openCart() {
    state.isOpen = true
  }

  function closeCart() {
    state.isOpen = false
  }

  function addToCart(product, selectedAttributes = {}, quantity = 1) {
    if (!product || product.stockQuantity <= 0) return
    const cleanAttrs = {}
    Object.entries(selectedAttributes || {}).forEach(([k, v]) => {
      if (v != null && String(v).trim() !== '') cleanAttrs[k] = String(v)
    })

    const key = buildItemKey(product.id, cleanAttrs)
    const existing = state.items.find((i) => i.key === key)
    const maxStock = Number(product.stockQuantity || 99)

    if (existing) {
      existing.quantity = Math.min(maxStock, existing.quantity + Number(quantity || 1))
      existing.stockQuantity = maxStock
    } else {
      state.items.push({
        key,
        productId: product.id,
        name: product.name,
        price: Number(product.price),
        currency: product.currency || 'VND',
        thumbnailUrl: product.thumbnailUrl || '',
        stockQuantity: maxStock,
        selectedAttributes: cleanAttrs,
        quantity: Math.min(maxStock, Math.max(1, Number(quantity || 1)))
      })
    }
  }

  function updateQuantity(key, delta) {
    const idx = state.items.findIndex((i) => i.key === key)
    if (idx === -1) return
    const item = state.items[idx]
    const nextQty = item.quantity + delta
    if (nextQty <= 0) {
      state.items.splice(idx, 1)
    } else {
      item.quantity = Math.min(item.stockQuantity || 99, nextQty)
    }
  }

  function removeItem(key) {
    const idx = state.items.findIndex((i) => i.key === key)
    if (idx !== -1) state.items.splice(idx, 1)
  }

  function clearCart() {
    state.items.splice(0, state.items.length)
  }

  return {
    cartState: state,
    items: computed(() => state.items),
    isOpen: computed(() => state.isOpen),
    totalCount,
    subtotal,
    openCart,
    closeCart,
    addToCart,
    updateQuantity,
    removeItem,
    clearCart
  }
}
