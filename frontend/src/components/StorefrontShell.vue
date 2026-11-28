<script setup>
import { computed, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { buildThemeStyle } from '../composables/useTheme'
import { useCart } from '../composables/useCart'
import { formatPrice, calcDiscountPercent, formatAttrPreview } from '../utils/format'
import ProductDetailModal from './ProductDetailModal.vue'
import CartDrawer from './CartDrawer.vue'

const router = useRouter()
const { totalCount, openCart } = useCart()

const props = defineProps({
  config: { type: Object, required: true },
  categories: { type: Array, default: () => [] },
  products: { type: Array, default: () => [] },
  facets: { type: Array, default: () => [] },
  previewMode: { type: Boolean, default: false },
  loading: { type: Boolean, default: false }
})

const emit = defineEmits(['filter-change'])

const searchQuery = ref('')
const activeCategory = ref('')
const sortBy = ref('featured')
const selectedAttributes = ref({})
const activeBannerIndex = ref(0)
const selectedProduct = ref(null)

const themeStyle = computed(() => buildThemeStyle(props.config?.themeConfig))
const themePreset = computed(() => props.config?.themeConfig?.themePreset || 'minimal')
const layoutStyle = computed(() => props.config?.themeConfig?.layoutStyle || 'grid')
const banners = computed(() =>
  Array.isArray(props.config?.heroBanners) && props.config.heroBanners.length > 0
    ? props.config.heroBanners
    : []
)
const activeBanner = computed(() => banners.value[activeBannerIndex.value] || banners.value[0] || null)

watch(
  () => props.config?.activePreset,
  () => {
    activeCategory.value = ''
    selectedAttributes.value = {}
    searchQuery.value = ''
    activeBannerIndex.value = 0
  }
)

function emitFilter() {
  emit('filter-change', {
    q: searchQuery.value,
    categorySlug: activeCategory.value,
    sort: sortBy.value,
    attributes: { ...selectedAttributes.value }
  })
}

let searchDebounce = null
function onSearchInput() {
  if (props.previewMode) return
  clearTimeout(searchDebounce)
  searchDebounce = setTimeout(emitFilter, 220)
}

function selectCategory(slug) {
  activeCategory.value = slug
  if (!props.previewMode) emitFilter()
}

function toggleFacet(key, value) {
  const next = { ...selectedAttributes.value }
  if (next[key] === value) {
    delete next[key]
  } else {
    next[key] = value
  }
  selectedAttributes.value = next
  if (!props.previewMode) emitFilter()
}

function clearAllFilters() {
  searchQuery.value = ''
  activeCategory.value = ''
  selectedAttributes.value = {}
  sortBy.value = 'featured'
  if (!props.previewMode) emitFilter()
}

const hasActiveFilters = computed(
  () =>
    Boolean(searchQuery.value.trim()) ||
    Boolean(activeCategory.value) ||
    Object.keys(selectedAttributes.value).length > 0
)

// Client-side filtering fallback when in live preview mode
const visibleProducts = computed(() => {
  if (!props.previewMode) return props.products

  let list = [...props.products]
  if (activeCategory.value) {
    list = list.filter((p) => p.categorySlug === activeCategory.value)
  }
  if (searchQuery.value.trim()) {
    const q = searchQuery.value.trim().toLowerCase()
    list = list.filter(
      (p) =>
        p.name.toLowerCase().includes(q) ||
        (p.description || '').toLowerCase().includes(q)
    )
  }
  Object.entries(selectedAttributes.value).forEach(([k, expected]) => {
    list = list.filter((p) => {
      const val = p.attributes?.[k]
      if (Array.isArray(val)) return val.includes(expected)
      return String(val ?? '') === expected
    })
  })
  return list
})

function topAttributeEntries(attrs) {
  if (!attrs) return []
  return Object.entries(attrs).slice(0, 2)
}

function handleProductClick(product) {
  if (props.previewMode) {
    selectedProduct.value = product
  } else {
    router.push(`/products/${product.id}`)
  }
}
</script>

<template>
  <div
    class="storefront-root"
    :class="{ 'is-preview': previewMode }"
    :data-theme="themePreset"
    :data-layout="layoutStyle"
    :style="themeStyle"
  >
    <!-- Sticky Mobile-First Header -->
    <header class="sf-header">
      <div class="sf-container sf-header-inner">
        <a href="#top" class="sf-brand" @click.prevent="clearAllFilters">
          <img
            v-if="config.logoUrl"
            :src="config.logoUrl"
            :alt="config.shopName"
            class="sf-logo"
          />
          <span v-else class="sf-logo-fallback">
            {{ (config.shopName || 'S').slice(0, 2).toUpperCase() }}
          </span>
          <div class="sf-brand-text">
            <span class="sf-shop-name">{{ config.shopName }}</span>
            <span v-if="config.slogan" class="sf-slogan-mini">{{ config.slogan }}</span>
          </div>
        </a>

        <div class="sf-header-actions">
          <button
            v-if="!previewMode"
            type="button"
            class="sf-cart-btn"
            aria-label="Mở giỏ hàng"
            @click="openCart"
          >
            🛒
            <span v-if="totalCount > 0" class="sf-cart-badge">{{ totalCount }}</span>
          </button>
          <router-link
            v-if="!previewMode"
            to="/admin/customize"
            class="sf-customize-link"
          >
            ✦ Quản trị
          </router-link>
          <span v-else class="sf-preview-badge">Xem trước trực tiếp</span>
        </div>
      </div>
    </header>

    <main id="top" class="sf-container sf-main">
      <!-- Hero Banner -->
      <section v-if="activeBanner" class="sf-hero">
        <div class="sf-hero-content">
          <span v-if="activeBanner.badge" class="sf-hero-badge">{{ activeBanner.badge }}</span>
          <h1 class="sf-hero-title">{{ activeBanner.title }}</h1>
          <p class="sf-hero-subtitle">{{ activeBanner.subtitle }}</p>
          <div class="sf-hero-actions">
            <a href="#catalog" class="sf-btn-primary">
              {{ activeBanner.ctaText || 'Khám phá ngay' }}
            </a>
            <div v-if="banners.length > 1" class="sf-banner-dots">
              <button
                v-for="(b, idx) in banners"
                :key="idx"
                type="button"
                class="sf-dot"
                :class="{ active: idx === activeBannerIndex }"
                :aria-label="`Banner ${idx + 1}`"
                @click="activeBannerIndex = idx"
              />
            </div>
          </div>
        </div>
        <div v-if="activeBanner.imageUrl" class="sf-hero-media">
          <img :src="activeBanner.imageUrl" :alt="activeBanner.title" />
        </div>
      </section>

      <!-- Search + Sort Toolbar -->
      <section id="catalog" class="sf-toolbar">
        <div class="sf-search-wrap">
          <span class="sf-search-icon" aria-hidden="true">🔍</span>
          <input
            v-model="searchQuery"
            type="search"
            class="sf-search-input"
            placeholder="Tìm sản phẩm, chất liệu, thông số..."
            @input="onSearchInput"
          />
        </div>

        <select v-model="sortBy" class="sf-sort-select" @change="!previewMode && emitFilter()">
          <option value="featured">Nổi bật nhất</option>
          <option value="price_asc">Giá: Thấp → Cao</option>
          <option value="price_desc">Giá: Cao → Thấp</option>
          <option value="name_asc">Tên A → Z</option>
        </select>
      </section>

      <!-- Category Pills (Mobile Horizontal Scroll) -->
      <section v-if="categories.length" class="sf-categories no-scrollbar" aria-label="Danh mục">
        <button
          type="button"
          class="sf-pill"
          :class="{ active: activeCategory === '' }"
          @click="selectCategory('')"
        >
          Tất cả
        </button>
        <button
          v-for="cat in categories"
          :key="cat.id"
          type="button"
          class="sf-pill"
          :class="{ active: activeCategory === cat.slug }"
          @click="selectCategory(cat.slug)"
        >
          <span v-if="cat.icon">{{ cat.icon }}</span>
          <span>{{ cat.name }}</span>
          <span class="sf-pill-count">{{ cat.productCount }}</span>
        </button>
      </section>

      <!-- Dynamic JSONB Attribute Facets -->
      <section v-if="facets.length" class="sf-facets">
        <div class="sf-facets-header">
          <span class="sf-facets-title">Lọc nhanh theo thông số</span>
          <button
            v-if="hasActiveFilters"
            type="button"
            class="sf-clear-btn"
            @click="clearAllFilters"
          >
            Xóa bộ lọc
          </button>
        </div>

        <div class="sf-facets-rows">
          <div v-for="facet in facets.slice(0, 3)" :key="facet.key" class="sf-facet-row">
            <span class="sf-facet-key">{{ facet.key }}:</span>
            <div class="sf-facet-values no-scrollbar">
              <button
                v-for="val in facet.values"
                :key="val"
                type="button"
                class="sf-chip"
                :class="{ active: selectedAttributes[facet.key] === val }"
                @click="toggleFacet(facet.key, val)"
              >
                {{ val }}
              </button>
            </div>
          </div>
        </div>
      </section>

      <!-- Product Grid -->
      <section class="sf-catalog-section">
        <div v-if="loading" class="sf-empty">Đang tải danh sách sản phẩm...</div>

        <div v-else-if="visibleProducts.length === 0" class="sf-empty">
          <p>Không tìm thấy sản phẩm phù hợp với bộ lọc hiện tại.</p>
          <button type="button" class="sf-btn-primary" @click="clearAllFilters">
            Xem tất cả sản phẩm
          </button>
        </div>

        <div v-else class="sf-product-grid" :class="`layout-${layoutStyle}`">
          <article
            v-for="product in visibleProducts"
            :key="product.id"
            class="sf-card"
            @click="handleProductClick(product)"
          >
            <div class="sf-card-media">
              <img :src="product.thumbnailUrl" :alt="product.name" loading="lazy" />
              <span
                v-if="calcDiscountPercent(product.price, product.originalPrice) > 0"
                class="sf-badge-discount"
              >
                -{{ calcDiscountPercent(product.price, product.originalPrice) }}%
              </span>
              <span v-else-if="product.isFeatured" class="sf-badge-featured">Nổi bật</span>
            </div>

            <div class="sf-card-body">
              <div class="sf-card-cat">{{ product.categoryName }}</div>
              <h3 class="sf-card-title">{{ product.name }}</h3>

              <div class="sf-card-attrs">
                <span
                  v-for="[k, v] in topAttributeEntries(product.attributes)"
                  :key="k"
                  class="sf-attr-tag"
                >
                  {{ k }}: {{ formatAttrPreview(v) }}
                </span>
              </div>

              <div class="sf-card-footer">
                <div class="sf-price-wrap">
                  <span class="sf-price">{{ formatPrice(product.price, product.currency) }}</span>
                  <span v-if="product.originalPrice" class="sf-price-old">
                    {{ formatPrice(product.originalPrice, product.currency) }}
                  </span>
                </div>
                <span class="sf-detail-cta">Chi tiết →</span>
              </div>
            </div>
          </article>
        </div>
      </section>
    </main>

    <!-- Dynamic Footer (100% driven by DB store_configs) -->
    <footer class="sf-footer">
      <div class="sf-container sf-footer-inner">
        <div>
          <div class="sf-footer-brand">{{ config.shopName }}</div>
          <p class="sf-footer-slogan">{{ config.slogan }}</p>
        </div>
        <div v-if="config.contactInfo" class="sf-footer-contact">
          <div v-if="config.contactInfo.address">📍 {{ config.contactInfo.address }}</div>
          <div v-if="config.contactInfo.phone">📞 {{ config.contactInfo.phone }}</div>
          <div v-if="config.contactInfo.email">✉️ {{ config.contactInfo.email }}</div>
        </div>
      </div>
    </footer>

    <ProductDetailModal
      :product="selectedProduct"
      @close="selectedProduct = null"
    />

    <CartDrawer v-if="!previewMode" :theme-config="config.themeConfig" />
  </div>
</template>

<style scoped>
.sf-container {
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 16px;
}

/* Header */
.sf-header {
  position: sticky;
  top: 0;
  z-index: 40;
  background: var(--brand-surface);
  border-bottom: 1px solid var(--brand-border);
  backdrop-filter: blur(12px);
}

.sf-header-inner {
  min-height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.sf-brand {
  display: flex;
  align-items: center;
  gap: 10px;
  text-decoration: none;
  color: inherit;
  min-width: 0;
}

.sf-logo,
.sf-logo-fallback {
  width: 40px;
  height: 40px;
  border-radius: var(--brand-radius-sm);
  object-fit: cover;
  flex-shrink: 0;
}

.sf-logo-fallback {
  display: grid;
  place-items: center;
  background: var(--brand-primary);
  color: var(--brand-primary-contrast);
  font-weight: 800;
  font-size: 14px;
}

.sf-brand-text {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.sf-shop-name {
  font-size: 16px;
  font-weight: 800;
  letter-spacing: -0.02em;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.sf-slogan-mini {
  display: none;
  font-size: 12px;
  color: var(--brand-muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 340px;
}

.sf-header-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.sf-cart-btn {
  position: relative;
  min-width: 42px;
  height: 42px;
  padding: 0 10px;
  border-radius: var(--brand-radius-pill);
  border: 1px solid var(--brand-border);
  background: var(--brand-bg);
  color: var(--brand-text);
  font-size: 16px;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.sf-cart-badge {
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

.sf-customize-link {
  display: inline-flex;
  align-items: center;
  min-height: 40px;
  padding: 8px 14px;
  border-radius: var(--brand-radius-pill);
  background: var(--brand-primary);
  color: var(--brand-primary-contrast);
  text-decoration: none;
  font-size: 13px;
  font-weight: 700;
  white-space: nowrap;
  transition: opacity 0.15s ease;
}

.sf-customize-link:hover {
  opacity: 0.9;
}

.sf-preview-badge {
  font-size: 11px;
  font-weight: 700;
  padding: 6px 10px;
  border-radius: var(--brand-radius-pill);
  background: var(--brand-accent-soft);
  color: var(--brand-accent);
  white-space: nowrap;
}

/* Main */
.sf-main {
  padding-top: 18px;
  padding-bottom: 48px;
}

/* Hero */
.sf-hero {
  display: grid;
  grid-template-columns: 1fr;
  gap: 18px;
  background: var(--brand-surface);
  border: 1px solid var(--brand-border);
  border-radius: var(--brand-radius);
  overflow: hidden;
  margin-bottom: 20px;
}

.sf-hero-content {
  padding: 22px 20px 10px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 12px;
}

.sf-hero-badge {
  align-self: flex-start;
  font-size: 11px;
  font-weight: 800;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  padding: 5px 12px;
  border-radius: var(--brand-radius-pill);
  background: var(--brand-accent-soft);
  color: var(--brand-accent);
}

.sf-hero-title {
  margin: 0;
  font-size: 26px;
  line-height: 1.2;
  letter-spacing: -0.025em;
}

.sf-hero-subtitle {
  margin: 0;
  font-size: 14px;
  line-height: 1.6;
  color: var(--brand-muted);
}

.sf-hero-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: 4px;
}

.sf-btn-primary {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-height: 44px;
  padding: 10px 20px;
  border: none;
  border-radius: var(--brand-radius-sm);
  background: var(--brand-primary);
  color: var(--brand-primary-contrast);
  text-decoration: none;
  font-size: 14px;
  font-weight: 700;
  cursor: pointer;
}

.sf-banner-dots {
  display: flex;
  gap: 6px;
}

.sf-dot {
  width: 10px;
  height: 10px;
  border-radius: 999px;
  border: none;
  background: var(--brand-border);
  cursor: pointer;
  padding: 0;
}

.sf-dot.active {
  width: 24px;
  background: var(--brand-primary);
}

.sf-hero-media {
  aspect-ratio: 16 / 10;
  overflow: hidden;
  background: var(--brand-surface-alt);
}

.sf-hero-media img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* Search & Sort */
.sf-toolbar {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 14px;
}

.sf-search-wrap {
  position: relative;
  flex: 1;
}

.sf-search-icon {
  position: absolute;
  left: 14px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 15px;
  opacity: 0.65;
}

.sf-search-input,
.sf-sort-select {
  width: 100%;
  min-height: 44px;
  padding: 10px 14px;
  border-radius: var(--brand-radius-sm);
  border: 1px solid var(--brand-border);
  background: var(--brand-surface);
  color: var(--brand-text);
  font-size: 14px;
  outline: none;
}

.sf-search-input {
  padding-left: 40px;
}

.sf-search-input:focus,
.sf-sort-select:focus {
  border-color: var(--brand-primary);
}

/* Categories */
.sf-categories {
  display: flex;
  gap: 8px;
  overflow-x: auto;
  padding: 4px 2px 12px;
}

.sf-pill {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  min-height: 42px;
  padding: 8px 14px;
  border-radius: var(--brand-radius-pill);
  border: 1px solid var(--brand-border);
  background: var(--brand-surface);
  color: var(--brand-text);
  font-size: 13px;
  font-weight: 600;
  white-space: nowrap;
  cursor: pointer;
  transition: all 0.15s ease;
}

.sf-pill.active {
  background: var(--brand-primary);
  color: var(--brand-primary-contrast);
  border-color: var(--brand-primary);
}

.sf-pill-count {
  font-size: 11px;
  opacity: 0.72;
}

/* Dynamic Attribute Facets */
.sf-facets {
  background: var(--brand-surface);
  border: 1px solid var(--brand-border);
  border-radius: var(--brand-radius);
  padding: 14px;
  margin-bottom: 20px;
}

.sf-facets-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
}

.sf-facets-title {
  font-size: 12px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.06em;
  color: var(--brand-muted);
}

.sf-clear-btn {
  border: none;
  background: transparent;
  color: var(--brand-accent);
  font-size: 12px;
  font-weight: 700;
  cursor: pointer;
  padding: 4px 8px;
}

.sf-facets-rows {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.sf-facet-row {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.sf-facet-key {
  font-size: 12px;
  font-weight: 700;
  color: var(--brand-text);
}

.sf-facet-values {
  display: flex;
  gap: 6px;
  overflow-x: auto;
  padding-bottom: 2px;
}

.sf-chip {
  min-height: 34px;
  padding: 5px 12px;
  border-radius: var(--brand-radius-pill);
  border: 1px solid var(--brand-border);
  background: transparent;
  color: var(--brand-text);
  font-size: 12px;
  font-weight: 600;
  white-space: nowrap;
  cursor: pointer;
  transition: all 0.15s ease;
}

.sf-chip.active {
  background: var(--brand-accent);
  color: var(--brand-accent-contrast);
  border-color: var(--brand-accent);
}

/* Product Grid */
.sf-product-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.sf-product-grid.layout-editorial {
  grid-template-columns: 1fr;
  gap: 18px;
}

.sf-card {
  display: flex;
  flex-direction: column;
  background: var(--brand-surface);
  border-radius: var(--brand-radius);
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease, border-color 0.2s ease;
}

.sf-card-media {
  position: relative;
  aspect-ratio: 4 / 4;
  overflow: hidden;
  background: var(--brand-surface-alt);
}

.layout-editorial .sf-card-media {
  aspect-ratio: 16 / 10;
}

.sf-card-media img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.35s ease;
}

.sf-card:hover .sf-card-media img {
  transform: scale(1.04);
}

.sf-badge-discount,
.sf-badge-featured {
  position: absolute;
  top: 10px;
  left: 10px;
  padding: 4px 8px;
  border-radius: var(--brand-radius-pill);
  font-size: 11px;
  font-weight: 700;
}

.sf-badge-discount {
  background: var(--brand-accent);
  color: var(--brand-accent-contrast);
}

.sf-badge-featured {
  background: var(--brand-primary);
  color: var(--brand-primary-contrast);
}

.sf-card-body {
  padding: 12px;
  display: flex;
  flex-direction: column;
  flex: 1;
  gap: 6px;
}

.sf-card-cat {
  font-size: 11px;
  font-weight: 700;
  color: var(--brand-accent);
  text-transform: uppercase;
  letter-spacing: 0.04em;
}

.sf-card-title {
  margin: 0;
  font-size: 14px;
  line-height: 1.35;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.sf-card-attrs {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
  margin-top: 2px;
}

.sf-attr-tag {
  font-size: 11px;
  padding: 3px 7px;
  border-radius: 6px;
  background: var(--brand-primary-soft);
  color: var(--brand-text);
  max-width: 100%;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.sf-card-footer {
  margin-top: auto;
  padding-top: 8px;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 6px;
}

.sf-price-wrap {
  display: flex;
  flex-direction: column;
}

.sf-price {
  font-size: 15px;
  font-weight: 800;
  color: var(--brand-primary);
}

.sf-price-old {
  font-size: 11px;
  color: var(--brand-muted);
  text-decoration: line-through;
}

.sf-detail-cta {
  display: none;
  font-size: 12px;
  font-weight: 700;
  color: var(--brand-accent);
}

.sf-empty {
  text-align: center;
  padding: 48px 16px;
  background: var(--brand-surface);
  border: 1px dashed var(--brand-border);
  border-radius: var(--brand-radius);
  color: var(--brand-muted);
}

/* Footer */
.sf-footer {
  border-top: 1px solid var(--brand-border);
  background: var(--brand-surface);
  padding: 28px 0;
}

.sf-footer-inner {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.sf-footer-brand {
  font-size: 17px;
  font-weight: 800;
  margin-bottom: 4px;
}

.sf-footer-slogan {
  margin: 0;
  font-size: 13px;
  color: var(--brand-muted);
}

.sf-footer-contact {
  display: flex;
  flex-direction: column;
  gap: 4px;
  font-size: 13px;
  color: var(--brand-muted);
}

/* Tablet & Desktop breakpoints (Mobile-first progressive enhancement) */
@media (min-width: 640px) {
  .sf-slogan-mini {
    display: block;
  }

  .sf-toolbar {
    flex-direction: row;
  }

  .sf-sort-select {
    width: 210px;
  }

  .sf-facet-row {
    flex-direction: row;
    align-items: center;
    gap: 10px;
  }

  .sf-facet-key {
    min-width: 90px;
  }

  .sf-card-body {
    padding: 16px;
  }

  .sf-card-title {
    font-size: 16px;
  }

  .sf-price {
    font-size: 17px;
  }

  .sf-detail-cta {
    display: inline;
  }

  .sf-product-grid.layout-editorial {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (min-width: 960px) {
  .sf-hero {
    grid-template-columns: 1.05fr 1fr;
    min-height: 340px;
  }

  .sf-hero-content {
    padding: 36px 38px;
  }

  .sf-hero-title {
    font-size: 36px;
  }

  .sf-hero-media {
    aspect-ratio: auto;
    height: 100%;
  }

  .sf-product-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 20px;
  }

  .sf-product-grid.layout-compact {
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 14px;
  }

  .sf-footer-inner {
    flex-direction: row;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
