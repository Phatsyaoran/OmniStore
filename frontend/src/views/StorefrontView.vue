<script setup>
import { onMounted, ref } from 'vue'
import { api } from '../services/api'
import StorefrontShell from '../components/StorefrontShell.vue'

const config = ref(null)
const categories = ref([])
const products = ref([])
const facets = ref([])
const loading = ref(true)
const filtering = ref(false)
const errorMessage = ref('')

async function loadInitial() {
  loading.value = true
  errorMessage.value = ''
  try {
    const [cfg, cats, prods, fcts] = await Promise.all([
      api.getStoreConfig(),
      api.getCategories(),
      api.getProducts(),
      api.getAttributeFacets()
    ])
    config.value = cfg
    categories.value = cats
    products.value = prods
    facets.value = fcts
    if (cfg?.shopName) {
      document.title = cfg.shopName
    }
  } catch (err) {
    errorMessage.value = err.message || 'Không thể kết nối tới máy chủ cửa hàng.'
  } finally {
    loading.value = false
  }
}

async function handleFilterChange(filters) {
  filtering.value = true
  try {
    products.value = await api.getProducts(filters)
  } catch (err) {
    errorMessage.value = err.message
  } finally {
    filtering.value = false
  }
}

onMounted(loadInitial)
</script>

<template>
  <div v-if="loading" class="state-screen">
    <div class="spinner" />
    <p>Đang tải cấu hình cửa hàng từ cơ sở dữ liệu...</p>
  </div>

  <div v-else-if="errorMessage && !config" class="state-screen">
    <h2>Không thể tải cửa hàng</h2>
    <p>{{ errorMessage }}</p>
    <p class="hint">Hãy chắc chắn Backend Spring Boot đang chạy ở cổng 8080 và đã cấu hình PostgreSQL.</p>
    <button type="button" class="retry-btn" @click="loadInitial">Thử lại</button>
  </div>

  <StorefrontShell
    v-else-if="config"
    :config="config"
    :categories="categories"
    :products="products"
    :facets="facets"
    :loading="filtering"
    @filter-change="handleFilterChange"
  />
</template>

<style scoped>
.state-screen {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 24px;
  text-align: center;
  gap: 10px;
}

.spinner {
  width: 36px;
  height: 36px;
  border-radius: 999px;
  border: 3px solid #e2e8f0;
  border-top-color: #0f172a;
  animation: spin 0.7s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.hint {
  font-size: 13px;
  color: #64748b;
  max-width: 420px;
}

.retry-btn {
  margin-top: 8px;
  min-height: 44px;
  padding: 10px 22px;
  border-radius: 10px;
  border: none;
  background: #0f172a;
  color: #fff;
  font-weight: 700;
  cursor: pointer;
}
</style>
