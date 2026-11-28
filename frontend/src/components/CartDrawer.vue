<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useCart } from '../composables/useCart'
import { buildThemeStyle } from '../composables/useTheme'
import { formatPrice } from '../utils/format'

const props = defineProps({
  themeConfig: {
    type: Object,
    default: () => ({})
  }
})

const router = useRouter()
const { items, isOpen, totalCount, subtotal, closeCart, updateQuantity, removeItem } = useCart()

const themeStyle = computed(() => buildThemeStyle(props.themeConfig))
const themePreset = computed(() => props.themeConfig?.themePreset || 'minimal')

function goToCheckout() {
  closeCart()
  router.push('/checkout')
}
</script>

<template>
  <Teleport to="body">
    <Transition name="drawer-fade">
      <div
        v-if="isOpen"
        class="cart-backdrop"
        :style="themeStyle"
        :data-theme="themePreset"
        @click.self="closeCart"
      >
        <aside class="cart-drawer" role="dialog" aria-modal="true" aria-label="Giỏ hàng">
          <header class="cart-header">
            <div>
              <h2>Giỏ hàng ({{ totalCount }})</h2>
              <p>Kiểm tra phân loại & số lượng trước khi đặt</p>
            </div>
            <button type="button" class="close-btn" aria-label="Đóng giỏ hàng" @click="closeCart">
              ✕
            </button>
          </header>

          <div v-if="items.length === 0" class="cart-empty">
            <div class="empty-icon">🛒</div>
            <p>Giỏ hàng của bạn đang trống</p>
            <button type="button" class="continue-btn" @click="closeCart">
              Tiếp tục mua sắm
            </button>
          </div>

          <div v-else class="cart-body">
            <div v-for="item in items" :key="item.key" class="cart-item">
              <img
                v-if="item.thumbnailUrl"
                :src="item.thumbnailUrl"
                :alt="item.name"
                class="item-thumb"
              />
              <div class="item-info">
                <div class="item-top">
                  <router-link
                    :to="`/products/${item.productId}`"
                    class="item-name"
                    @click="closeCart"
                  >
                    {{ item.name }}
                  </router-link>
                  <button
                    type="button"
                    class="remove-btn"
                    title="Xóa sản phẩm"
                    @click="removeItem(item.key)"
                  >
                    🗑️
                  </button>
                </div>

                <div
                  v-if="item.selectedAttributes && Object.keys(item.selectedAttributes).length"
                  class="item-variants"
                >
                  <span
                    v-for="(val, key) in item.selectedAttributes"
                    :key="key"
                    class="variant-pill"
                  >
                    {{ key }}: {{ val }}
                  </span>
                </div>

                <div class="item-bottom">
                  <span class="item-price">{{ formatPrice(item.price, item.currency) }}</span>

                  <div class="qty-control">
                    <button type="button" @click="updateQuantity(item.key, -1)">−</button>
                    <span>{{ item.quantity }}</span>
                    <button
                      type="button"
                      :disabled="item.quantity >= item.stockQuantity"
                      @click="updateQuantity(item.key, 1)"
                    >
                      +
                    </button>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <footer v-if="items.length > 0" class="cart-footer">
            <div class="subtotal-row">
              <span>Tạm tính</span>
              <strong>{{ formatPrice(subtotal) }}</strong>
            </div>
            <button type="button" class="checkout-btn" @click="goToCheckout">
              Tiến hành đặt hàng →
            </button>
          </footer>
        </aside>
      </div>
    </Transition>
  </Teleport>
</template>

<style scoped>
.cart-backdrop {
  position: fixed;
  inset: 0;
  z-index: 1100;
  background: rgba(2, 6, 23, 0.58);
  backdrop-filter: blur(4px);
  display: flex;
  justify-content: flex-end;
  font-family: var(--brand-font, 'Be Vietnam Pro', sans-serif);
}

.cart-drawer {
  width: 100%;
  max-width: 420px;
  height: 100%;
  background: var(--brand-surface, #ffffff);
  color: var(--brand-text, #18181b);
  display: flex;
  flex-direction: column;
  box-shadow: -12px 0 40px rgba(0, 0, 0, 0.25);
  border-left: 1px solid var(--brand-border, rgba(15, 23, 42, 0.1));
}

.cart-header {
  padding: 18px 20px;
  border-bottom: 1px solid var(--brand-border, rgba(15, 23, 42, 0.1));
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.cart-header h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 800;
}

.cart-header p {
  margin: 2px 0 0;
  font-size: 12px;
  color: var(--brand-muted, #64748b);
}

.close-btn {
  width: 40px;
  height: 40px;
  border-radius: var(--brand-radius-pill, 999px);
  border: 1px solid var(--brand-border, rgba(15, 23, 42, 0.12));
  background: transparent;
  color: inherit;
  cursor: pointer;
  font-size: 16px;
}

.cart-empty {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 32px;
  text-align: center;
  gap: 12px;
  color: var(--brand-muted, #64748b);
}

.empty-icon {
  font-size: 44px;
}

.continue-btn {
  min-height: 44px;
  padding: 10px 20px;
  border: none;
  border-radius: var(--brand-radius-sm, 10px);
  background: var(--brand-primary, #18181b);
  color: var(--brand-primary-contrast, #fff);
  font-weight: 700;
  cursor: pointer;
}

.cart-body {
  flex: 1;
  overflow-y: auto;
  padding: 16px 20px;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.cart-item {
  display: flex;
  gap: 12px;
  padding: 12px;
  border-radius: var(--brand-radius, 12px);
  background: var(--brand-bg, #fafaf9);
  border: 1px solid var(--brand-border, rgba(15, 23, 42, 0.1));
}

.item-thumb {
  width: 72px;
  height: 72px;
  border-radius: var(--brand-radius-sm, 8px);
  object-fit: cover;
  flex-shrink: 0;
}

.item-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.item-top {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 8px;
}

.item-name {
  font-size: 14px;
  font-weight: 700;
  color: inherit;
  text-decoration: none;
  line-height: 1.3;
}

.remove-btn {
  border: none;
  background: transparent;
  cursor: pointer;
  padding: 2px 4px;
  font-size: 14px;
  opacity: 0.7;
}

.remove-btn:hover {
  opacity: 1;
}

.item-variants {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.variant-pill {
  font-size: 11px;
  padding: 2px 7px;
  border-radius: var(--brand-radius-pill, 999px);
  background: var(--brand-primary-soft, rgba(15, 23, 42, 0.08));
  color: var(--brand-text, #18181b);
  font-weight: 600;
}

.item-bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: auto;
}

.item-price {
  font-size: 14px;
  font-weight: 800;
  color: var(--brand-primary, #18181b);
}

.qty-control {
  display: inline-flex;
  align-items: center;
  border: 1px solid var(--brand-border, rgba(15, 23, 42, 0.15));
  border-radius: var(--brand-radius-sm, 8px);
  overflow: hidden;
  background: var(--brand-surface, #fff);
}

.qty-control button {
  width: 34px;
  height: 34px;
  border: none;
  background: transparent;
  color: inherit;
  font-size: 16px;
  font-weight: 700;
  cursor: pointer;
}

.qty-control button:disabled {
  opacity: 0.35;
  cursor: not-allowed;
}

.qty-control span {
  min-width: 28px;
  text-align: center;
  font-size: 13px;
  font-weight: 700;
}

.cart-footer {
  padding: 16px 20px 22px;
  border-top: 1px solid var(--brand-border, rgba(15, 23, 42, 0.1));
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.subtotal-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 15px;
}

.subtotal-row strong {
  font-size: 20px;
  color: var(--brand-primary, #18181b);
}

.checkout-btn {
  width: 100%;
  min-height: 48px;
  border: none;
  border-radius: var(--brand-radius-sm, 10px);
  background: var(--brand-primary, #18181b);
  color: var(--brand-primary-contrast, #fff);
  font-size: 15px;
  font-weight: 800;
  cursor: pointer;
  transition: opacity 0.15s ease;
}

.checkout-btn:hover {
  opacity: 0.92;
}

.drawer-fade-enter-active,
.drawer-fade-leave-active {
  transition: opacity 0.2s ease;
}
.drawer-fade-enter-from,
.drawer-fade-leave-to {
  opacity: 0;
}
</style>
