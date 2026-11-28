<script setup>
import { computed, ref, watch } from 'vue'
import { formatPrice, calcDiscountPercent } from '../utils/format'

const props = defineProps({
  product: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['close'])

const selectedOptions = ref({})
const addedFeedback = ref(false)

watch(
  () => props.product,
  (prod) => {
    addedFeedback.value = false
    const next = {}
    if (prod?.attributes) {
      Object.entries(prod.attributes).forEach(([key, val]) => {
        if (Array.isArray(val) && val.length > 0) {
          next[key] = val[0]
        }
      })
    }
    selectedOptions.value = next
  },
  { immediate: true }
)

const discount = computed(() =>
  props.product ? calcDiscountPercent(props.product.price, props.product.originalPrice) : 0
)

const arrayAttributes = computed(() => {
  if (!props.product?.attributes) return []
  return Object.entries(props.product.attributes).filter(([, v]) => Array.isArray(v) && v.length > 0)
})

const scalarAttributes = computed(() => {
  if (!props.product?.attributes) return []
  return Object.entries(props.product.attributes).filter(([, v]) => !Array.isArray(v) && v != null && String(v).trim() !== '')
})

function handleOrderAction() {
  addedFeedback.value = true
  setTimeout(() => {
    addedFeedback.value = false
  }, 2200)
}
</script>

<template>
  <Teleport to="body">
    <div v-if="product" class="modal-backdrop" @click.self="emit('close')">
      <div class="modal-sheet" role="dialog" aria-modal="true" :aria-label="product.name">
        <button class="modal-close" type="button" aria-label="Đóng" @click="emit('close')">✕</button>

        <div class="modal-grid">
          <div class="modal-media">
            <img :src="product.thumbnailUrl" :alt="product.name" />
            <span v-if="discount > 0" class="modal-discount">-{{ discount }}%</span>
          </div>

          <div class="modal-body">
            <div class="modal-category">{{ product.categoryName }}</div>
            <h2 class="modal-title">{{ product.name }}</h2>

            <div class="modal-price-row">
              <span class="modal-price">{{ formatPrice(product.price, product.currency) }}</span>
              <span v-if="product.originalPrice" class="modal-original">
                {{ formatPrice(product.originalPrice, product.currency) }}
              </span>
            </div>

            <p class="modal-desc">{{ product.description }}</p>

            <!-- Selectable array attributes (e.g. Size, Color, Switch, Space) -->
            <div v-for="[key, values] in arrayAttributes" :key="key" class="attr-group">
              <div class="attr-label">
                {{ key }}: <strong>{{ selectedOptions[key] }}</strong>
              </div>
              <div class="attr-options">
                <button
                  v-for="opt in values"
                  :key="opt"
                  type="button"
                  class="attr-option-btn"
                  :class="{ active: selectedOptions[key] === opt }"
                  @click="selectedOptions[key] = opt"
                >
                  {{ opt }}
                </button>
              </div>
            </div>

            <!-- Specification table for scalar attributes (e.g. RAM, Warranty, Material, Dimensions) -->
            <div v-if="scalarAttributes.length" class="specs-box">
              <div class="specs-heading">Thông số chi tiết</div>
              <dl class="specs-list">
                <div v-for="[key, val] in scalarAttributes" :key="key" class="specs-row">
                  <dt>{{ key }}</dt>
                  <dd>{{ val }}</dd>
                </div>
              </dl>
            </div>

            <div class="modal-footer">
              <span class="stock-badge">
                {{ product.stockQuantity > 0 ? `Còn ${product.stockQuantity} sản phẩm` : 'Tạm hết hàng' }}
              </span>
              <button
                type="button"
                class="order-btn"
                :disabled="product.stockQuantity <= 0"
                @click="handleOrderAction"
              >
                {{ addedFeedback ? '✓ Đã thêm vào giỏ hàng' : 'Thêm vào giỏ hàng' }}
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </Teleport>
</template>

<style scoped>
.modal-backdrop {
  position: fixed;
  inset: 0;
  z-index: 1000;
  background: rgba(2, 6, 23, 0.65);
  backdrop-filter: blur(6px);
  display: flex;
  align-items: flex-end;
  justify-content: center;
  padding: 0;
}

.modal-sheet {
  position: relative;
  width: 100%;
  max-height: 92vh;
  overflow-y: auto;
  background: var(--brand-surface, #ffffff);
  color: var(--brand-text, #18181b);
  border-radius: 20px 20px 0 0;
  padding: 20px;
  box-shadow: 0 -10px 40px rgba(0, 0, 0, 0.28);
  font-family: var(--brand-font, 'Be Vietnam Pro', sans-serif);
}

.modal-close {
  position: sticky;
  top: 0;
  float: right;
  z-index: 10;
  width: 38px;
  height: 38px;
  border-radius: 999px;
  border: 1px solid var(--brand-border, rgba(15, 23, 42, 0.12));
  background: var(--brand-surface, #fff);
  color: var(--brand-text, #18181b);
  cursor: pointer;
  font-size: 16px;
  display: grid;
  place-items: center;
}

.modal-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 20px;
  clear: both;
}

.modal-media {
  position: relative;
  border-radius: var(--brand-radius, 12px);
  overflow: hidden;
  aspect-ratio: 4 / 3;
  background: var(--brand-surface-alt, #f4f4f5);
}

.modal-media img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.modal-discount {
  position: absolute;
  top: 12px;
  left: 12px;
  background: var(--brand-accent, #e11d48);
  color: var(--brand-accent-contrast, #fff);
  padding: 4px 10px;
  border-radius: var(--brand-radius-pill, 999px);
  font-size: 12px;
  font-weight: 700;
}

.modal-category {
  font-size: 12px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.08em;
  color: var(--brand-accent, #b45309);
  margin-bottom: 6px;
}

.modal-title {
  margin: 0 0 10px;
  font-size: 22px;
  line-height: 1.25;
}

.modal-price-row {
  display: flex;
  align-items: baseline;
  gap: 10px;
  margin-bottom: 14px;
}

.modal-price {
  font-size: 24px;
  font-weight: 800;
  color: var(--brand-primary, #18181b);
}

.modal-original {
  font-size: 15px;
  color: var(--brand-muted, #64748b);
  text-decoration: line-through;
}

.modal-desc {
  margin: 0 0 18px;
  font-size: 14px;
  line-height: 1.65;
  color: var(--brand-muted, #64748b);
}

.attr-group {
  margin-bottom: 16px;
}

.attr-label {
  font-size: 13px;
  margin-bottom: 8px;
  color: var(--brand-muted, #64748b);
}

.attr-label strong {
  color: var(--brand-text, #18181b);
}

.attr-options {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.attr-option-btn {
  min-height: 40px;
  padding: 6px 14px;
  border-radius: var(--brand-radius-sm, 8px);
  border: 1.5px solid var(--brand-border, rgba(15, 23, 42, 0.14));
  background: transparent;
  color: var(--brand-text, #18181b);
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.15s ease;
}

.attr-option-btn.active {
  background: var(--brand-primary, #18181b);
  color: var(--brand-primary-contrast, #fff);
  border-color: var(--brand-primary, #18181b);
}

.specs-box {
  margin: 18px 0;
  padding: 14px;
  border-radius: var(--brand-radius-sm, 8px);
  background: var(--brand-primary-soft, rgba(15, 23, 42, 0.05));
  border: 1px solid var(--brand-border, rgba(15, 23, 42, 0.08));
}

.specs-heading {
  font-size: 12px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.06em;
  margin-bottom: 10px;
  opacity: 0.8;
}

.specs-list {
  margin: 0;
  display: grid;
  gap: 8px;
}

.specs-row {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  font-size: 13px;
  padding-bottom: 6px;
  border-bottom: 1px dashed var(--brand-border, rgba(15, 23, 42, 0.1));
}

.specs-row:last-child {
  border-bottom: none;
  padding-bottom: 0;
}

.specs-row dt {
  color: var(--brand-muted, #64748b);
}

.specs-row dd {
  margin: 0;
  font-weight: 600;
  text-align: right;
}

.modal-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid var(--brand-border, rgba(15, 23, 42, 0.1));
}

.stock-badge {
  font-size: 13px;
  font-weight: 600;
  color: var(--brand-muted, #64748b);
}

.order-btn {
  min-height: 46px;
  padding: 10px 22px;
  border: none;
  border-radius: var(--brand-radius-sm, 10px);
  background: var(--brand-primary, #18181b);
  color: var(--brand-primary-contrast, #fff);
  font-weight: 700;
  font-size: 14px;
  cursor: pointer;
  transition: transform 0.15s ease, opacity 0.15s ease;
}

.order-btn:hover:not(:disabled) {
  opacity: 0.92;
  transform: translateY(-1px);
}

.order-btn:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}

@media (min-width: 768px) {
  .modal-backdrop {
    align-items: center;
    padding: 24px;
  }

  .modal-sheet {
    max-width: 860px;
    border-radius: var(--brand-radius, 16px);
    padding: 28px;
  }

  .modal-grid {
    grid-template-columns: 1fr 1.1fr;
    gap: 28px;
    align-items: start;
  }

  .modal-media {
    aspect-ratio: 4 / 5;
  }
}
</style>
