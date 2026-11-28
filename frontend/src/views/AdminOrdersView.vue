<script setup>
import { onMounted, ref } from 'vue'
import { api } from '../services/api'
import { formatPrice } from '../utils/format'
import AdminNav from '../components/AdminNav.vue'

const STATUS_OPTIONS = [
  { value: 'PENDING', label: 'Chờ xác nhận', color: '#d97706' },
  { value: 'CONFIRMED', label: 'Đã xác nhận', color: '#2563eb' },
  { value: 'SHIPPING', label: 'Đang giao', color: '#7c3aed' },
  { value: 'COMPLETED', label: 'Hoàn thành', color: '#16a34a' },
  { value: 'CANCELLED', label: 'Đã hủy', color: '#dc2626' }
]

const orders = ref([])
const loading = ref(true)
const statusFilter = ref('ALL')
const updatingId = ref(null)
const toast = ref({ show: false, type: 'success', text: '' })

function showToast(text, type = 'success') {
  toast.value = { show: true, type, text }
  setTimeout(() => {
    toast.value.show = false
  }, 3000)
}

function statusMeta(status) {
  return STATUS_OPTIONS.find((s) => s.value === status) || { label: status, color: '#64748b' }
}

function formatDate(iso) {
  if (!iso) return ''
  return new Date(iso).toLocaleString('vi-VN', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  })
}

async function loadOrders() {
  loading.value = true
  try {
    orders.value = await api.adminListOrders(statusFilter.value)
  } catch (err) {
    showToast(err.message, 'error')
  } finally {
    loading.value = false
  }
}

async function handleStatusChange(order, newStatus) {
  updatingId.value = order.id
  try {
    const updated = await api.adminUpdateOrderStatus(order.id, newStatus)
    const idx = orders.value.findIndex((o) => o.id === order.id)
    if (idx !== -1) orders.value[idx] = updated
    showToast(`Đã cập nhật đơn ${order.orderCode} → ${statusMeta(newStatus).label}`)
  } catch (err) {
    showToast(err.message || 'Cập nhật trạng thái thất bại', 'error')
  } finally {
    updatingId.value = null
  }
}

onMounted(() => {
  document.title = 'Quản lý đơn hàng — Admin'
  loadOrders()
})
</script>

<template>
  <div class="adm-page">
    <AdminNav />

    <main class="adm-container">
      <div class="orders-toolbar">
        <div>
          <h1>Danh sách đơn hàng ({{ orders.length }})</h1>
          <p>Theo dõi đơn đặt mới và cập nhật trạng thái xử lý.</p>
        </div>

        <div class="filter-pills no-scrollbar">
          <button
            type="button"
            class="pill"
            :class="{ active: statusFilter === 'ALL' }"
            @click="statusFilter = 'ALL'; loadOrders()"
          >
            Tất cả
          </button>
          <button
            v-for="st in STATUS_OPTIONS"
            :key="st.value"
            type="button"
            class="pill"
            :class="{ active: statusFilter === st.value }"
            @click="statusFilter = st.value; loadOrders()"
          >
            {{ st.label }}
          </button>
        </div>
      </div>

      <div v-if="loading" class="empty-card">Đang tải danh sách đơn hàng...</div>
      <div v-else-if="orders.length === 0" class="empty-card">
        Chưa có đơn hàng nào trong mục này.
      </div>

      <div v-else class="orders-list">
        <article v-for="order in orders" :key="order.id" class="order-card">
          <div class="order-top">
            <div>
              <div class="order-code-row">
                <strong>{{ order.orderCode }}</strong>
                <span
                  class="status-badge"
                  :style="{ background: statusMeta(order.status).color + '20', color: statusMeta(order.status).color }"
                >
                  {{ statusMeta(order.status).label }}
                </span>
              </div>
              <div class="order-date">{{ formatDate(order.createdAt) }}</div>
            </div>

            <div class="order-status-control">
              <select
                :value="order.status"
                :disabled="updatingId === order.id"
                @change="handleStatusChange(order, $event.target.value)"
              >
                <option v-for="st in STATUS_OPTIONS" :key="st.value" :value="st.value">
                  {{ st.label }}
                </option>
              </select>
            </div>
          </div>

          <div class="order-customer">
            <div><strong>Khách hàng:</strong> {{ order.customerName }} · {{ order.customerPhone }}</div>
            <div><strong>Địa chỉ:</strong> {{ order.shippingAddress }}</div>
            <div v-if="order.note"><strong>Ghi chú:</strong> {{ order.note }}</div>
          </div>

          <div class="order-items">
            <div v-for="item in order.items" :key="item.id" class="order-item">
              <img v-if="item.thumbnailUrl" :src="item.thumbnailUrl" :alt="item.productName" />
              <div class="item-body">
                <div class="item-name">{{ item.productName }}</div>
                <div
                  v-if="item.selectedAttributes && Object.keys(item.selectedAttributes).length"
                  class="item-attrs"
                >
                  <span v-for="(v, k) in item.selectedAttributes" :key="k">{{ k }}: {{ v }}</span>
                </div>
              </div>
              <div class="item-qty-price">
                <span>x{{ item.quantity }}</span>
                <strong>{{ formatPrice(item.unitPrice * item.quantity, order.currency) }}</strong>
              </div>
            </div>
          </div>

          <div class="order-footer">
            <span>Tổng thanh toán</span>
            <strong>{{ formatPrice(order.totalAmount, order.currency) }}</strong>
          </div>
        </article>
      </div>
    </main>

    <div v-if="toast.show" class="toast" :class="toast.type">{{ toast.text }}</div>
  </div>
</template>

<style scoped>
.adm-page {
  min-height: 100vh;
  background: #f1f5f9;
  color: #0f172a;
}

.adm-container {
  max-width: 1040px;
  margin: 0 auto;
  padding: 20px 16px 48px;
}

.orders-toolbar {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 18px;
}

.orders-toolbar h1 {
  margin: 0;
  font-size: 20px;
}

.orders-toolbar p {
  margin: 2px 0 0;
  font-size: 13px;
  color: #64748b;
}

.filter-pills {
  display: flex;
  gap: 6px;
  overflow-x: auto;
  padding-bottom: 2px;
}

.pill {
  min-height: 36px;
  padding: 6px 14px;
  border-radius: 999px;
  border: 1px solid #cbd5e1;
  background: #ffffff;
  font-size: 12px;
  font-weight: 700;
  white-space: nowrap;
  cursor: pointer;
}

.pill.active {
  background: #0f172a;
  color: #ffffff;
  border-color: #0f172a;
}

.empty-card {
  background: #ffffff;
  border: 1px dashed #cbd5e1;
  border-radius: 16px;
  padding: 40px 16px;
  text-align: center;
  color: #64748b;
}

.orders-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.order-card {
  background: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  padding: 18px;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.order-top {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 12px;
  flex-wrap: wrap;
}

.order-code-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.status-badge {
  font-size: 11px;
  font-weight: 800;
  padding: 3px 10px;
  border-radius: 999px;
}

.order-date {
  font-size: 12px;
  color: #64748b;
  margin-top: 2px;
}

.order-status-control select {
  min-height: 38px;
  padding: 6px 12px;
  border-radius: 10px;
  border: 1px solid #cbd5e1;
  background: #f8fafc;
  font-size: 13px;
  font-weight: 700;
}

.order-customer {
  padding: 12px;
  border-radius: 10px;
  background: #f8fafc;
  font-size: 13px;
  display: grid;
  gap: 4px;
}

.order-items {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.order-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.order-item img {
  width: 48px;
  height: 48px;
  border-radius: 8px;
  object-fit: cover;
}

.item-body {
  flex: 1;
  min-width: 0;
}

.item-name {
  font-size: 14px;
  font-weight: 700;
}

.item-attrs {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  font-size: 12px;
  color: #64748b;
}

.item-qty-price {
  text-align: right;
  font-size: 13px;
  display: flex;
  flex-direction: column;
}

.order-footer {
  padding-top: 12px;
  border-top: 1px solid #e2e8f0;
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 14px;
}

.order-footer strong {
  font-size: 18px;
  color: #0f172a;
}

.toast {
  position: fixed;
  bottom: 20px;
  right: 20px;
  z-index: 90;
  padding: 12px 18px;
  border-radius: 12px;
  font-size: 13px;
  font-weight: 700;
  color: #fff;
  background: #0f172a;
}

.toast.error {
  background: #dc2626;
}
</style>
