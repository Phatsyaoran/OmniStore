<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { api } from '../services/api'
import { buildThemeStyle } from '../composables/useTheme'
import { useCart } from '../composables/useCart'
import { formatPrice, calcDiscountPercent } from '../utils/format'
import CartDrawer from '../components/CartDrawer.vue'

const route = useRoute()
const router = useRouter()
const { totalCount, openCart, addToCart } = useCart()

const config = ref(null)
const product = ref(null)
const loading = ref(true)
const errorMessage = ref('')
const activeImage = ref('')
const selectedOptions = ref({})
const quantity = ref(1)

const themeStyle = computed(() => buildThemeStyle(config.value?.themeConfig))
const themePreset = computed(() => config.value?.themeConfig?.themePreset || 'minimal')

const galleryImages = computed(() => {
  if (!product.value) return []
  const imgs = []
  if (product.value.thumbnailUrl) imgs.push(product.value.thumbnailUrl)
  if (Array.isArray(product.value.gallery)) {
    product.value.gallery.forEach((url) => {
      if (url && !imgs.includes(url)) imgs.push(url)
    })
  }
  return imgs
})

const arrayAttributes = computed(() => {
  if (!product.value?.attributes) return []
  return Object.entries(product.value.attributes).filter(([, v]) => Array.isArray(v) && v.length > 0)
})

const scalarAttributes = computed(() => {
  if (!product.value?.attributes) return []
  return Object.entries(product.value.attributes).filter(([, v]) => !Array.isArray(v) && v != null && String(v).trim() !== '')
})

const discount = computed(() =>
  product.value ? calcDiscountPercent(product.value.price, product.value.originalPrice) : 0
)

async function loadData() {
  loading.value = true
  errorMessage.value = ''
  try {
    const [cfg, prod] = await Promise.all([
      api.getStoreConfig(),
      api.getProductById(route.params.id)
    ])
    config.value = cfg
    product.value = prod
    activeImage.value = prod.thumbnailUrl || (prod.gallery?.[0] ?? '')
    quantity.value = 1

    const defaults = {}
    if (prod.attributes) {
      Object.entries(prod.attributes).forEach(([k, v]) => {
        if (Array.isArray(v) && v.length > 0) defaults[k] = v[0]
      })
    }
    selectedOptions.value = defaults
    document.title = `${prod.name} — ${cfg.shopName}`
  } catch (err) {
    errorMessage.value = err.message || 'Không tìm thấy sản phẩm'
  } finally {
    loading.value = false
  }
}

function handleAddToCart() {
  if (!product.value || product.value.stockQuantity <= 0) return
  addToCart(product.value, selectedOptions.value, quantity.value)
  openCart()
}

function handleBuyNow() {
  if (!product.value || product.value.stockQuantity <= 0) return
  addToCart(product.value, selectedOptions.value, quantity.value)
  router.push('/checkout')
}

onMounted(loadData)
watch(() => route.params.id, loadData)
</script>

<template>
  <div v-if="loading" class="pd-state">Đang tải thông tin sản phẩm...</div>

  <div v-else-if="errorMessage && !product" class="pd-state">
    <h2>{{ errorMessage }}</h2>
    <router-link to="/" class="pd-back-btn">← Quay lại trang chủ</router-link>
  </div>

  <div
    v-else-if="config && product"
    class="storefront-root"
    :data-theme="themePreset"
    :style="themeStyle"
  >
    <!-- Dynamic Store Header -->
    <header class="pd-header">
      <div class="pd-container pd-header-inner">
        <router-link to="/" class="pd-brand">
          <img v-if="config.logoUrl" :src="config.logoUrl" :alt="config.shopName" class="pd-logo" />
          <span v-else class="pd-logo-fallback">{{ (config.shopName || 'S').slice(0, 2).toUpperCase() }}</span>
          <span class="pd-shop-name">{{ config.shopName }}</span>
        </router-link>

        <div class="pd-header-actions">
          <button type="button" class="pd-cart-btn" aria-label="Mở giỏ hàng" @click="openCart">
            🛒
            <span v-if="totalCount > 0" class="pd-cart-badge">{{ totalCount }}</span>
          </button>
          <router-link to="/" class="pd-home-link">← Cửa hàng</router-link>
        </div>
      </div>
    </header>

    <main class="pd-container pd-main">
      <nav class="pd-breadcrumb">
        <router-link to="/">Trang chủ</router-link>
        <span>/</span>
        <span>{{ product.categoryName }}</span>
        <span>/</span>
        <strong>{{ product.name }}</strong>
      </nav>

      <div class="pd-grid">
        <!-- Media Gallery -->
        <section class="pd-media-col">
          <div class="pd-main-image sf-card">
            <img :src="activeImage || product.thumbnailUrl" :alt="product.name" />
            <span v-if="discount > 0" class="pd-discount">-{{ discount }}%</span>
          </div>

          <div v-if="galleryImages.length > 1" class="pd-thumbs">
            <button
              v-for="img in galleryImages"
              :key="img"
              type="button"
              class="pd-thumb"
              :class="{ active: activeImage === img }"
              @click="activeImage = img"
            >
              <img :src="img" :alt="product.name" />
            </button>
          </div>
        </section>

        <!-- Product Info & Variant Selector -->
        <section class="pd-info-col">
          <div class="pd-cat-tag">{{ product.categoryName }}</div>
          <h1 class="pd-title">{{ product.name }}</h1>

          <div class="pd-price-box">
            <span class="pd-price">{{ formatPrice(product.price, product.currency) }}</span>
            <span v-if="product.originalPrice" class="pd-original">
              {{ formatPrice(product.originalPrice, product.currency) }}
            </span>
            <span class="pd-stock" :class="{ out: product.stockQuantity <= 0 }">
              {{ product.stockQuantity > 0 ? `Còn ${product.stockQuantity} sản phẩm` : 'Tạm hết hàng' }}
            </span>
          </div>

          <p class="pd-desc">{{ product.description }}</p>

          <!-- Multi-choice selectable attributes -->
          <div v-for="[key, values] in arrayAttributes" :key="key" class="pd-variant-group">
            <div class="pd-variant-label">
              {{ key }}: <strong>{{ selectedOptions[key] }}</strong>
            </div>
            <div class="pd-variant-options">
              <button
                v-for="opt in values"
                :key="opt"
                type="button"
                class="pd-opt-btn"
                :class="{ active: selectedOptions[key] === opt }"
                @click="selectedOptions[key] = opt"
              >
                {{ opt }}
              </button>
            </div>
          </div>

          <!-- Quantity + Action Buttons -->
          <div class="pd-purchase-bar">
            <div class="pd-qty">
              <button type="button" :disabled="quantity <= 1" @click="quantity--">−</button>
              <span>{{ quantity }}</span>
              <button
                type="button"
                :disabled="quantity >= product.stockQuantity"
                @click="quantity++"
              >
                +
              </button>
            </div>

            <button
              type="button"
              class="pd-add-btn sf-btn-primary"
              :disabled="product.stockQuantity <= 0"
              @click="handleAddToCart"
            >
              🛒 Thêm vào giỏ hàng
            </button>

            <button
              type="button"
              class="pd-buy-btn"
              :disabled="product.stockQuantity <= 0"
              @click="handleBuyNow"
            >
              Mua ngay
            </button>
          </div>

          <!-- Full Specifications Table -->
          <div v-if="scalarAttributes.length" class="pd-specs-card sf-card">
            <h2>Thông số chi tiết</h2>
            <dl class="pd-specs-list">
              <div v-for="[key, val] in scalarAttributes" :key="key" class="pd-spec-row">
                <dt>{{ key }}</dt>
                <dd>{{ val }}</dd>
              </div>
            </dl>
          </div>
        </section>
      </div>
    </main>

    <CartDrawer :theme-config="config.themeConfig" />
  </div>
</template>

<style scoped>
.pd-state {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding: 24px;
}

.pd-back-btn {
  padding: 10px 18px;
  border-radius: 10px;
  background: #0f172a;
  color: #fff;
  text-decoration: none;
  font-weight: 700;
}

.pd-container {
  width: 100%;
  max-width: 1160px;
  margin: 0 auto;
  padding: 0 16px;
}

.pd-header {
  position: sticky;
  top: 0;
  z-index: 40;
  background: var(--brand-surface);
  border-bottom: 1px solid var(--brand-border);
}

.pd-header-inner {
  min-height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.pd-brand {
  display: flex;
  align-items: center;
  gap: 10px;
  text-decoration: none;
  color: inherit;
}

.pd-logo,
.pd-logo-fallback {
  width: 38px;
  height: 38px;
  border-radius: var(--brand-radius-sm);
  object-fit: cover;
}

.pd-logo-fallback {
  display: grid;
  place-items: center;
  background: var(--brand-primary);
  color: var(--brand-primary-contrast);
  font-weight: 800;
}

.pd-shop-name {
  font-size: 16px;
  font-weight: 800;
}

.pd-header-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.pd-cart-btn {
  position: relative;
  min-width: 42px;
  height: 42px;
  border-radius: var(--brand-radius-pill);
  border: 1px solid var(--brand-border);
  background: var(--brand-bg);
  color: var(--brand-text);
  cursor: pointer;
  font-size: 16px;
}

.pd-cart-badge {
  position: absolute;
  top: -4px;
  right: -4px;
  min-width: 20px;
  height: 20px;
  padding: 0 5px;
  border-radius: 999px;
  background: var(--brand-accent);
  color: var(--brand-accent-contrast);
  font-size: 11px;
  font-weight: 800;
  display: grid;
  place-items: center;
}

.pd-home-link {
  min-height: 40px;
  padding: 8px 14px;
  border-radius: var(--brand-radius-pill);
  border: 1px solid var(--brand-border);
  color: var(--brand-text);
  text-decoration: none;
  font-size: 13px;
  font-weight: 700;
  display: inline-flex;
  align-items: center;
}

.pd-main {
  padding-top: 18px;
  padding-bottom: 56px;
}

.pd-breadcrumb {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: var(--brand-muted);
  margin-bottom: 18px;
}

.pd-breadcrumb a {
  color: var(--brand-text);
  text-decoration: none;
  font-weight: 600;
}

.pd-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 24px;
}

.pd-main-image {
  position: relative;
  border-radius: var(--brand-radius);
  overflow: hidden;
  aspect-ratio: 4 / 4;
  background: var(--brand-surface);
}

.pd-main-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.pd-discount {
  position: absolute;
  top: 14px;
  left: 14px;
  padding: 5px 12px;
  border-radius: var(--brand-radius-pill);
  background: var(--brand-accent);
  color: var(--brand-accent-contrast);
  font-size: 13px;
  font-weight: 800;
}

.pd-thumbs {
  display: flex;
  gap: 10px;
  margin-top: 12px;
  overflow-x: auto;
}

.pd-thumb {
  width: 72px;
  height: 72px;
  padding: 0;
  border-radius: var(--brand-radius-sm);
  border: 2px solid transparent;
  overflow: hidden;
  cursor: pointer;
  flex-shrink: 0;
}

.pd-thumb.active {
  border-color: var(--brand-primary);
}

.pd-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.pd-cat-tag {
  font-size: 12px;
  font-weight: 800;
  text-transform: uppercase;
  letter-spacing: 0.08em;
  color: var(--brand-accent);
  margin-bottom: 6px;
}

.pd-title {
  margin: 0 0 12px;
  font-size: 26px;
  line-height: 1.25;
}

.pd-price-box {
  display: flex;
  flex-wrap: wrap;
  align-items: baseline;
  gap: 12px;
  margin-bottom: 16px;
}

.pd-price {
  font-size: 28px;
  font-weight: 800;
  color: var(--brand-primary);
}

.pd-original {
  font-size: 16px;
  color: var(--brand-muted);
  text-decoration: line-through;
}

.pd-stock {
  font-size: 12px;
  font-weight: 700;
  padding: 4px 10px;
  border-radius: var(--brand-radius-pill);
  background: var(--brand-primary-soft);
  color: var(--brand-text);
}

.pd-stock.out {
  background: rgba(220, 38, 38, 0.14);
  color: #dc2626;
}

.pd-desc {
  margin: 0 0 20px;
  font-size: 15px;
  line-height: 1.7;
  color: var(--brand-muted);
}

.pd-variant-group {
  margin-bottom: 18px;
}

.pd-variant-label {
  font-size: 13px;
  color: var(--brand-muted);
  margin-bottom: 8px;
}

.pd-variant-label strong {
  color: var(--brand-text);
}

.pd-variant-options {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.pd-opt-btn {
  min-height: 44px;
  padding: 8px 16px;
  border-radius: var(--brand-radius-sm);
  border: 1.5px solid var(--brand-border);
  background: var(--brand-surface);
  color: var(--brand-text);
  font-size: 14px;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.15s ease;
}

.pd-opt-btn.active {
  background: var(--brand-primary);
  color: var(--brand-primary-contrast);
  border-color: var(--brand-primary);
}

.pd-purchase-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin: 22px 0;
}

.pd-qty {
  display: inline-flex;
  align-items: center;
  border: 1px solid var(--brand-border);
  border-radius: var(--brand-radius-sm);
  background: var(--brand-surface);
  overflow: hidden;
}

.pd-qty button {
  width: 44px;
  height: 48px;
  border: none;
  background: transparent;
  color: var(--brand-text);
  font-size: 18px;
  font-weight: 700;
  cursor: pointer;
}

.pd-qty button:disabled {
  opacity: 0.35;
}

.pd-qty span {
  min-width: 38px;
  text-align: center;
  font-weight: 800;
}

.pd-add-btn,
.pd-buy-btn {
  flex: 1;
  min-width: 150px;
  min-height: 48px;
  padding: 10px 18px;
  border-radius: var(--brand-radius-sm);
  font-size: 14px;
  font-weight: 800;
  cursor: pointer;
}

.pd-add-btn {
  border: none;
  background: var(--brand-primary);
  color: var(--brand-primary-contrast);
}

.pd-buy-btn {
  border: 1.5px solid var(--brand-accent);
  background: var(--brand-accent-soft);
  color: var(--brand-accent);
}

.pd-add-btn:disabled,
.pd-buy-btn:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}

.pd-specs-card {
  padding: 18px;
  border-radius: var(--brand-radius);
  background: var(--brand-surface);
}

.pd-specs-card h2 {
  margin: 0 0 12px;
  font-size: 15px;
  font-weight: 800;
}

.pd-specs-list {
  margin: 0;
  display: grid;
  gap: 10px;
}

.pd-spec-row {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  font-size: 14px;
  padding-bottom: 8px;
  border-bottom: 1px dashed var(--brand-border);
}

.pd-spec-row:last-child {
  border-bottom: none;
  padding-bottom: 0;
}

.pd-spec-row dt {
  color: var(--brand-muted);
}

.pd-spec-row dd {
  margin: 0;
  font-weight: 700;
  text-align: right;
}

@media (min-width: 860px) {
  .pd-grid {
    grid-template-columns: 1fr 1.05fr;
    gap: 36px;
    align-items: start;
  }

  .pd-title {
    font-size: 32px;
  }
}
</style>
