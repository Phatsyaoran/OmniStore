<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { api } from '../services/api'
import { buildThemeStyle } from '../composables/useTheme'
import { useCart } from '../composables/useCart'
import { formatPrice } from '../utils/format'

const { items, subtotal, clearCart } = useCart()

const config = ref(null)
const submitting = ref(false)
const errorMessage = ref('')
const createdOrder = ref(null)

const form = reactive({
  customerName: '',
  customerPhone: '',
  shippingAddress: '',
  note: ''
})

const themeStyle = computed(() => buildThemeStyle(config.value?.themeConfig))
const themePreset = computed(() => config.value?.themeConfig?.themePreset || 'minimal')

async function loadConfig() {
  try {
    config.value = await api.getStoreConfig()
    document.title = `Đặt hàng — ${config.value.shopName}`
  } catch {
    config.value = { shopName: 'Cửa hàng', themeConfig: {} }
  }
}

async function handleSubmit() {
  if (items.value.length === 0) return
  submitting.value = true
  errorMessage.value = ''

  try {
    const payload = {
      customerName: form.customerName.trim(),
      customerPhone: form.customerPhone.trim(),
      shippingAddress: form.shippingAddress.trim(),
      note: form.note.trim(),
      items: items.value.map((i) => ({
        productId: i.productId,
        quantity: i.quantity,
        selectedAttributes: i.selectedAttributes || {}
      }))
    }
    createdOrder.value = await api.createOrder(payload)
    clearCart()
  } catch (err) {
    errorMessage.value = err.message || 'Không thể tạo đơn hàng. Vui lòng thử lại.'
  } finally {
    submitting.value = false
  }
}

onMounted(loadConfig)
</script>

<template>
  <div
    class="storefront-root"
    :data-theme="themePreset"
    :style="themeStyle"
  >
    <header class="co-header">
      <div class="co-container co-header-inner">
        <router-link to="/" class="co-brand">
          <img v-if="config?.logoUrl" :src="config.logoUrl" :alt="config.shopName" class="co-logo" />
          <span class="co-shop-name">{{ config?.shopName || 'Đặt hàng' }}</span>
        </router-link>
        <router-link to="/" class="co-back">← Tiếp tục mua sắm</router-link>
      </div>
    </header>

    <main class="co-container co-main">
      <!-- Order Success Confirmation -->
      <section v-if="createdOrder" class="co-success sf-card">
        <div class="success-icon">🎉</div>
        <h1>Đặt hàng thành công!</h1>
        <p>
          Cảm ơn <strong>{{ createdOrder.customerName }}</strong>. Đơn hàng của bạn đã được ghi nhận và trừ tồn kho tự động.
        </p>

        <div class="order-code-box">
          <span>Mã đơn hàng</span>
          <strong>{{ createdOrder.orderCode }}</strong>
        </div>

        <div class="order-summary-mini">
          <div><span>Số điện thoại:</span> <strong>{{ createdOrder.customerPhone }}</strong></div>
          <div><span>Địa chỉ:</span> <strong>{{ createdOrder.shippingAddress }}</strong></div>
          <div><span>Tổng thanh toán:</span> <strong>{{ formatPrice(createdOrder.totalAmount, createdOrder.currency) }}</strong></div>
        </div>

        <router-link to="/" class="co-primary-btn">Quay về trang chủ</router-link>
      </section>

      <!-- Empty Cart State -->
      <section v-else-if="items.length === 0" class="co-success sf-card">
        <div class="success-icon">🛒</div>
        <h1>Giỏ hàng đang trống</h1>
        <p>Hãy chọn vài sản phẩm ưng ý trước khi tiến hành đặt hàng nhé.</p>
        <router-link to="/" class="co-primary-btn">Khám phá sản phẩm</router-link>
      </section>

      <!-- Checkout Form + Summary -->
      <div v-else class="co-grid">
        <form class="co-form sf-card" @submit.prevent="handleSubmit">
          <h1>Thông tin giao hàng</h1>
          <p class="co-subtitle">Điền thông tin nhận hàng — thanh toán khi nhận hàng (COD).</p>

          <div v-if="errorMessage" class="co-error">{{ errorMessage }}</div>

          <label class="co-field">
            <span>Họ và tên người nhận *</span>
            <input v-model="form.customerName" type="text" required placeholder="VD: Nguyễn Minh Anh" />
          </label>

          <label class="co-field">
            <span>Số điện thoại *</span>
            <input v-model="form.customerPhone" type="tel" required placeholder="VD: 0901 234 567" />
          </label>

          <label class="co-field">
            <span>Địa chỉ nhận hàng *</span>
            <textarea
              v-model="form.shippingAddress"
              rows="3"
              required
              placeholder="Số nhà, tên đường, phường/xã, quận/huyện, tỉnh/thành phố..."
            />
          </label>

          <label class="co-field">
            <span>Ghi chú đơn hàng (tùy chọn)</span>
            <textarea v-model="form.note" rows="2" placeholder="VD: Giao giờ hành chính, gọi trước khi giao..." />
          </label>

          <button type="submit" class="co-primary-btn" :disabled="submitting">
            {{ submitting ? 'Đang gửi đơn hàng...' : `Xác nhận đặt hàng · ${formatPrice(subtotal)}` }}
          </button>
        </form>

        <aside class="co-summary sf-card">
          <h2>Đơn hàng của bạn ({{ items.length }} dòng)</h2>

          <div class="co-items">
            <div v-for="item in items" :key="item.key" class="co-item">
              <img v-if="item.thumbnailUrl" :src="item.thumbnailUrl" :alt="item.name" />
              <div class="co-item-info">
                <div class="co-item-name">{{ item.name }}</div>
                <div
                  v-if="item.selectedAttributes && Object.keys(item.selectedAttributes).length"
                  class="co-item-attrs"
                >
                  <span v-for="(v, k) in item.selectedAttributes" :key="k">{{ k }}: {{ v }}</span>
                </div>
                <div class="co-item-meta">
                  <span>SL: {{ item.quantity }}</span>
                  <strong>{{ formatPrice(item.price * item.quantity, item.currency) }}</strong>
                </div>
              </div>
            </div>
          </div>

          <div class="co-total-row">
            <span>Tổng cộng</span>
            <strong>{{ formatPrice(subtotal) }}</strong>
          </div>
        </aside>
      </div>
    </main>
  </div>
</template>

<style scoped>
.co-container {
  width: 100%;
  max-width: 1060px;
  margin: 0 auto;
  padding: 0 16px;
}

.co-header {
  background: var(--brand-surface);
  border-bottom: 1px solid var(--brand-border);
}

.co-header-inner {
  min-height: 62px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.co-brand {
  display: flex;
  align-items: center;
  gap: 10px;
  text-decoration: none;
  color: inherit;
}

.co-logo {
  width: 36px;
  height: 36px;
  border-radius: var(--brand-radius-sm);
  object-fit: cover;
}

.co-shop-name {
  font-size: 16px;
  font-weight: 800;
}

.co-back {
  font-size: 13px;
  font-weight: 700;
  color: var(--brand-text);
  text-decoration: none;
}

.co-main {
  padding-top: 24px;
  padding-bottom: 56px;
}

.co-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 20px;
}

.co-form,
.co-summary,
.co-success {
  background: var(--brand-surface);
  border-radius: var(--brand-radius);
  padding: 22px;
}

.co-form h1,
.co-success h1 {
  margin: 0 0 6px;
  font-size: 22px;
}

.co-subtitle {
  margin: 0 0 18px;
  font-size: 13px;
  color: var(--brand-muted);
}

.co-error {
  padding: 12px 14px;
  border-radius: var(--brand-radius-sm);
  background: rgba(220, 38, 38, 0.12);
  color: #dc2626;
  font-size: 13px;
  font-weight: 700;
  margin-bottom: 14px;
}

.co-field {
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin-bottom: 14px;
  font-size: 13px;
  font-weight: 700;
}

.co-field input,
.co-field textarea {
  width: 100%;
  min-height: 44px;
  padding: 10px 14px;
  border-radius: var(--brand-radius-sm);
  border: 1px solid var(--brand-border);
  background: var(--brand-bg);
  color: var(--brand-text);
  font-size: 14px;
  font-weight: 500;
}

.co-primary-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  min-height: 48px;
  padding: 12px 20px;
  border: none;
  border-radius: var(--brand-radius-sm);
  background: var(--brand-primary);
  color: var(--brand-primary-contrast);
  font-size: 15px;
  font-weight: 800;
  text-decoration: none;
  cursor: pointer;
}

.co-primary-btn:disabled {
  opacity: 0.6;
  cursor: wait;
}

.co-summary h2 {
  margin: 0 0 16px;
  font-size: 16px;
  font-weight: 800;
}

.co-items {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 16px;
}

.co-item {
  display: flex;
  gap: 12px;
  padding-bottom: 12px;
  border-bottom: 1px dashed var(--brand-border);
}

.co-item img {
  width: 60px;
  height: 60px;
  border-radius: var(--brand-radius-sm);
  object-fit: cover;
  flex-shrink: 0;
}

.co-item-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.co-item-name {
  font-size: 14px;
  font-weight: 700;
}

.co-item-attrs {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  font-size: 12px;
  color: var(--brand-muted);
}

.co-item-meta {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
}

.co-total-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 16px;
  padding-top: 8px;
}

.co-total-row strong {
  font-size: 22px;
  color: var(--brand-primary);
}

.co-success {
  max-width: 540px;
  margin: 20px auto;
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
}

.success-icon {
  font-size: 48px;
}

.order-code-box {
  padding: 12px 20px;
  border-radius: var(--brand-radius-sm);
  background: var(--brand-primary-soft);
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.order-code-box span {
  font-size: 12px;
  color: var(--brand-muted);
}

.order-code-box strong {
  font-size: 20px;
  letter-spacing: 0.04em;
  color: var(--brand-primary);
}

.order-summary-mini {
  width: 100%;
  text-align: left;
  padding: 14px;
  border-radius: var(--brand-radius-sm);
  background: var(--brand-bg);
  display: grid;
  gap: 6px;
  font-size: 13px;
}

.order-summary-mini div {
  display: flex;
  justify-content: space-between;
  gap: 10px;
}

@media (min-width: 820px) {
  .co-grid {
    grid-template-columns: 1.25fr 0.95fr;
    align-items: start;
  }
}
</style>
