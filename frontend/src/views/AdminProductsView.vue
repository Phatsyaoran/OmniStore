<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { api } from '../services/api'
import { formatPrice, formatAttrPreview } from '../utils/format'
import AdminNav from '../components/AdminNav.vue'

const categories = ref([])
const products = ref([])
const loading = ref(true)
const saving = ref(false)
const editingId = ref(null)
const toast = ref({ show: false, type: 'success', text: '' })

const form = reactive({
  categoryId: null,
  name: '',
  description: '',
  price: 0,
  originalPrice: null,
  thumbnailUrl: '',
  stockQuantity: 10,
  isFeatured: false,
  isActive: true,
  schemaValues: {}, // map fieldName -> string (comma-separated for 'multi', plain text for 'text')
  extraAttrs: []    // [{ key, value }]
})

const selectedCategory = computed(() =>
  categories.value.find((c) => Number(c.id) === Number(form.categoryId)) || null
)

const categorySchema = computed(() => selectedCategory.value?.attributeSchema || [])

function showToast(text, type = 'success') {
  toast.value = { show: true, type, text }
  setTimeout(() => {
    toast.value.show = false
  }, 3000)
}

async function loadData() {
  loading.value = true
  try {
    const [cats, prods] = await Promise.all([
      api.adminListCategories(),
      api.adminListProducts()
    ])
    categories.value = cats
    products.value = prods
    if (!form.categoryId && cats.length > 0) {
      form.categoryId = cats[0].id
    }
  } catch (err) {
    showToast(err.message, 'error')
  } finally {
    loading.value = false
  }
}

watch(
  () => form.categoryId,
  () => {
    if (editingId.value) return
    const next = {}
    categorySchema.value.forEach((f) => {
      next[f.name] = f.inputType === 'multi' && Array.isArray(f.options) && f.options.length
        ? f.options.join(', ')
        : ''
    })
    form.schemaValues = next
  }
)

function resetForm() {
  editingId.value = null
  form.categoryId = categories.value[0]?.id ?? null
  form.name = ''
  form.description = ''
  form.price = 0
  form.originalPrice = null
  form.thumbnailUrl = ''
  form.stockQuantity = 10
  form.isFeatured = false
  form.isActive = true
  form.extraAttrs = []

  const next = {}
  categorySchema.value.forEach((f) => {
    next[f.name] = f.inputType === 'multi' && Array.isArray(f.options) && f.options.length
      ? f.options.join(', ')
      : ''
  })
  form.schemaValues = next
}

function startEdit(prod) {
  editingId.value = prod.id
  form.categoryId = prod.categoryId
  form.name = prod.name
  form.description = prod.description || ''
  form.price = Number(prod.price)
  form.originalPrice = prod.originalPrice != null ? Number(prod.originalPrice) : null
  form.thumbnailUrl = prod.thumbnailUrl || ''
  form.stockQuantity = prod.stockQuantity ?? 0
  form.isFeatured = Boolean(prod.isFeatured)
  form.isActive = true

  const cat = categories.value.find((c) => Number(c.id) === Number(prod.categoryId))
  const schemaNames = new Set((cat?.attributeSchema || []).map((f) => f.name))

  const nextSchemaValues = {}
  const extra = []

  ;(cat?.attributeSchema || []).forEach((f) => {
    const existingVal = prod.attributes?.[f.name]
    if (Array.isArray(existingVal)) {
      nextSchemaValues[f.name] = existingVal.join(', ')
    } else if (existingVal != null) {
      nextSchemaValues[f.name] = String(existingVal)
    } else {
      nextSchemaValues[f.name] = ''
    }
  })

  if (prod.attributes) {
    Object.entries(prod.attributes).forEach(([k, v]) => {
      if (!schemaNames.has(k)) {
        extra.push({
          key: k,
          value: Array.isArray(v) ? v.join(', ') : String(v ?? '')
        })
      }
    })
  }

  form.schemaValues = nextSchemaValues
  form.extraAttrs = extra
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

function toggleSuggestion(fieldName, option) {
  const current = (form.schemaValues[fieldName] || '')
    .split(',')
    .map((s) => s.trim())
    .filter(Boolean)
  const idx = current.indexOf(option)
  if (idx >= 0) {
    current.splice(idx, 1)
  } else {
    current.push(option)
  }
  form.schemaValues[fieldName] = current.join(', ')
}

function addExtraAttr() {
  form.extraAttrs.push({ key: '', value: '' })
}

function removeExtraAttr(idx) {
  form.extraAttrs.splice(idx, 1)
}

async function handleSubmit() {
  if (!form.categoryId) {
    showToast('Vui lòng tạo ít nhất 1 danh mục trước', 'error')
    return
  }

  saving.value = true
  try {
    const attributes = {}
    categorySchema.value.forEach((f) => {
      const raw = (form.schemaValues[f.name] || '').trim()
      if (!raw) return
      if (f.inputType === 'multi') {
        const list = raw.split(',').map((s) => s.trim()).filter(Boolean)
        if (list.length > 0) attributes[f.name] = list
      } else {
        attributes[f.name] = raw
      }
    })

    form.extraAttrs.forEach((row) => {
      const k = row.key.trim()
      const v = row.value.trim()
      if (!k || !v) return
      if (v.includes(',')) {
        attributes[k] = v.split(',').map((s) => s.trim()).filter(Boolean)
      } else {
        attributes[k] = v
      }
    })

    const payload = {
      categoryId: Number(form.categoryId),
      name: form.name.trim(),
      description: form.description.trim(),
      price: Number(form.price),
      originalPrice: form.originalPrice ? Number(form.originalPrice) : null,
      currency: 'VND',
      thumbnailUrl: form.thumbnailUrl.trim(),
      gallery: form.thumbnailUrl.trim() ? [form.thumbnailUrl.trim()] : [],
      attributes,
      stockQuantity: Number(form.stockQuantity) || 0,
      isFeatured: form.isFeatured,
      isActive: form.isActive
    }

    if (editingId.value) {
      await api.adminUpdateProduct(editingId.value, payload)
      showToast('Đã cập nhật sản phẩm và làm mới cache!')
    } else {
      await api.adminCreateProduct(payload)
      showToast('Đã thêm sản phẩm mới và làm mới cache!')
    }

    await loadData()
    resetForm()
  } catch (err) {
    showToast(err.message || 'Lưu sản phẩm thất bại', 'error')
  } finally {
    saving.value = false
  }
}

async function handleDelete(prod) {
  if (!confirm(`Xóa sản phẩm "${prod.name}"?`)) return
  try {
    await api.adminDeleteProduct(prod.id)
    showToast('Đã xóa sản phẩm và làm mới cache!')
    if (editingId.value === prod.id) resetForm()
    await loadData()
  } catch (err) {
    showToast(err.message || 'Không thể xóa sản phẩm', 'error')
  }
}

onMounted(async () => {
  document.title = 'Quản lý sản phẩm — Admin'
  await loadData()
  resetForm()
})
</script>

<template>
  <div class="adm-page">
    <AdminNav />

    <main class="adm-container">
      <div class="adm-grid">
        <!-- Create / Edit Product Form -->
        <form class="adm-card" @submit.prevent="handleSubmit">
          <div class="card-head">
            <h2>{{ editingId ? '✏️ Sửa sản phẩm' : '➕ Thêm sản phẩm mới' }}</h2>
            <button v-if="editingId" type="button" class="link-btn" @click="resetForm">
              Hủy sửa
            </button>
          </div>

          <label class="field">
            <span>Danh mục * (chọn để hiện thông số tương ứng)</span>
            <select v-model="form.categoryId" required>
              <option v-for="cat in categories" :key="cat.id" :value="cat.id">
                {{ cat.icon }} {{ cat.name }}
              </option>
            </select>
          </label>

          <label class="field">
            <span>Tên sản phẩm *</span>
            <input v-model="form.name" type="text" required placeholder="VD: Áo Khoác Linen / Laptop OLED..." />
          </label>

          <div class="row-3">
            <label class="field">
              <span>Giá bán (₫) *</span>
              <input v-model.number="form.price" type="number" min="0" required />
            </label>
            <label class="field">
              <span>Giá gốc (₫)</span>
              <input v-model.number="form.originalPrice" type="number" min="0" placeholder="Tùy chọn" />
            </label>
            <label class="field">
              <span>Tồn kho *</span>
              <input v-model.number="form.stockQuantity" type="number" min="0" required />
            </label>
          </div>

          <label class="field">
            <span>Link ảnh sản phẩm (URL)</span>
            <input v-model="form.thumbnailUrl" type="url" placeholder="https://images.unsplash.com/..." />
          </label>

          <label class="field">
            <span>Mô tả sản phẩm</span>
            <textarea v-model="form.description" rows="3" placeholder="Mô tả chi tiết ưu điểm, chất liệu, công dụng..." />
          </label>

          <!-- Auto-generated Dynamic Category Attributes -->
          <div class="attr-panel">
            <div class="attr-panel-head">
              <strong>Thông số riêng của "{{ selectedCategory?.name || 'Danh mục' }}"</strong>
              <span v-if="categorySchema.length" class="hint-tag">Tự động theo danh mục</span>
            </div>

            <div v-if="categorySchema.length === 0" class="attr-empty">
              Danh mục này chưa có trường thông số mẫu. Bạn có thể cấu hình tại mục Danh mục hoặc thêm thông số tùy chỉnh bên dưới.
            </div>

            <div v-for="f in categorySchema" :key="f.name" class="field">
              <span>
                {{ f.name }}
                <small v-if="f.inputType === 'multi'" class="type-note">(nhiều lựa chọn, cách nhau dấu phẩy)</small>
              </span>
              <input
                v-model="form.schemaValues[f.name]"
                type="text"
                :placeholder="f.placeholder || (f.inputType === 'multi' ? 'VD: S, M, L' : 'Nhập thông số...')"
              />
              <div v-if="f.inputType === 'multi' && f.options?.length" class="suggest-chips">
                <button
                  v-for="opt in f.options"
                  :key="opt"
                  type="button"
                  class="suggest-chip"
                  @click="toggleSuggestion(f.name, opt)"
                >
                  + {{ opt }}
                </button>
              </div>
            </div>

            <!-- Optional extra custom attributes -->
            <div class="extra-head">
              <span>Thông số bổ sung (tùy chọn)</span>
              <button type="button" class="mini-btn" @click="addExtraAttr">+ Thêm</button>
            </div>
            <div v-for="(row, idx) in form.extraAttrs" :key="idx" class="extra-row">
              <input v-model="row.key" type="text" placeholder="Tên (VD: Xuất xứ)" />
              <input v-model="row.value" type="text" placeholder="Giá trị (VD: Việt Nam)" />
              <button type="button" class="del-mini" @click="removeExtraAttr(idx)">✕</button>
            </div>
          </div>

          <label class="checkbox-field">
            <input v-model="form.isFeatured" type="checkbox" />
            <span>Đánh dấu sản phẩm nổi bật</span>
          </label>

          <button type="submit" class="primary-btn" :disabled="saving">
            {{ saving ? 'Đang lưu...' : (editingId ? 'Lưu cập nhật' : 'Thêm sản phẩm') }}
          </button>
        </form>

        <!-- Product List -->
        <section class="adm-card">
          <h2>Danh sách sản phẩm ({{ products.length }})</h2>

          <div v-if="loading" class="empty-msg">Đang tải sản phẩm...</div>
          <div v-else-if="products.length === 0" class="empty-msg">Chưa có sản phẩm nào.</div>

          <div v-else class="prod-list">
            <article v-for="prod in products" :key="prod.id" class="prod-row">
              <img
                v-if="prod.thumbnailUrl"
                :src="prod.thumbnailUrl"
                :alt="prod.name"
                class="prod-thumb"
              />
              <div class="prod-info">
                <div class="prod-cat">{{ prod.categoryName }}</div>
                <strong>{{ prod.name }}</strong>
                <div class="prod-price-line">
                  <span class="price">{{ formatPrice(prod.price, prod.currency) }}</span>
                  <span class="stock" :class="{ low: prod.stockQuantity <= 3 }">
                    Kho: {{ prod.stockQuantity }}
                  </span>
                </div>
                <div v-if="prod.attributes" class="prod-attrs">
                  <span
                    v-for="[k, v] in Object.entries(prod.attributes).slice(0, 3)"
                    :key="k"
                    class="attr-chip"
                  >
                    {{ k }}: {{ formatAttrPreview(v) }}
                  </span>
                </div>
              </div>

              <div class="prod-actions">
                <button type="button" class="btn-edit" @click="startEdit(prod)">Sửa</button>
                <button type="button" class="btn-del" @click="handleDelete(prod)">Xóa</button>
              </div>
            </article>
          </div>
        </section>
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
  max-width: 1240px;
  margin: 0 auto;
  padding: 20px 16px 48px;
}

.adm-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 20px;
  align-items: start;
}

.adm-card {
  background: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.adm-card h2 {
  margin: 0;
  font-size: 16px;
  font-weight: 800;
}

.link-btn {
  border: none;
  background: transparent;
  color: #dc2626;
  font-size: 13px;
  font-weight: 700;
  cursor: pointer;
}

.row-3 {
  display: grid;
  grid-template-columns: 1fr 1fr 0.8fr;
  gap: 8px;
}

.field {
  display: flex;
  flex-direction: column;
  gap: 5px;
  font-size: 12px;
  font-weight: 700;
  color: #334155;
}

.field input,
.field select,
.field textarea,
.extra-row input {
  width: 100%;
  min-height: 40px;
  padding: 8px 12px;
  border: 1px solid #cbd5e1;
  border-radius: 10px;
  font-size: 13px;
  background: #ffffff;
}

.type-note {
  font-weight: 500;
  color: #64748b;
}

.attr-panel {
  padding: 14px;
  border-radius: 12px;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.attr-panel-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 8px;
  font-size: 13px;
}

.hint-tag {
  font-size: 10px;
  font-weight: 800;
  padding: 3px 8px;
  border-radius: 999px;
  background: #dcfce7;
  color: #166534;
}

.attr-empty {
  font-size: 12px;
  color: #64748b;
}

.suggest-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
  margin-top: 2px;
}

.suggest-chip {
  border: 1px solid #cbd5e1;
  background: #ffffff;
  border-radius: 999px;
  padding: 3px 9px;
  font-size: 11px;
  font-weight: 600;
  cursor: pointer;
}

.extra-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  font-weight: 700;
  color: #475569;
  padding-top: 6px;
  border-top: 1px dashed #cbd5e1;
}

.mini-btn {
  padding: 4px 10px;
  border-radius: 8px;
  border: 1px solid #cbd5e1;
  background: #ffffff;
  font-size: 11px;
  font-weight: 700;
  cursor: pointer;
}

.extra-row {
  display: grid;
  grid-template-columns: 1fr 1.2fr 36px;
  gap: 6px;
}

.del-mini {
  border: 1px solid #fecaca;
  background: #fef2f2;
  color: #dc2626;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 800;
}

.checkbox-field {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  font-weight: 600;
}

.primary-btn {
  min-height: 44px;
  border: none;
  border-radius: 10px;
  background: #0f172a;
  color: #ffffff;
  font-size: 14px;
  font-weight: 800;
  cursor: pointer;
}

.prod-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.prod-row {
  display: flex;
  gap: 12px;
  align-items: flex-start;
  padding: 12px;
  border-radius: 12px;
  border: 1px solid #e2e8f0;
  background: #f8fafc;
}

.prod-thumb {
  width: 64px;
  height: 64px;
  border-radius: 10px;
  object-fit: cover;
  flex-shrink: 0;
}

.prod-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.prod-cat {
  font-size: 11px;
  font-weight: 700;
  color: #0369a1;
  text-transform: uppercase;
}

.prod-price-line {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 13px;
}

.price {
  font-weight: 800;
}

.stock {
  font-size: 11px;
  font-weight: 700;
  padding: 2px 8px;
  border-radius: 999px;
  background: #e2e8f0;
}

.stock.low {
  background: #fee2e2;
  color: #dc2626;
}

.prod-attrs {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
  margin-top: 3px;
}

.attr-chip {
  font-size: 11px;
  padding: 2px 7px;
  border-radius: 6px;
  background: #ffffff;
  border: 1px solid #cbd5e1;
}

.prod-actions {
  display: flex;
  flex-direction: column;
  gap: 6px;
  flex-shrink: 0;
}

.btn-edit,
.btn-del {
  min-height: 32px;
  padding: 4px 10px;
  border-radius: 8px;
  font-size: 12px;
  font-weight: 700;
  cursor: pointer;
}

.btn-edit {
  border: 1px solid #cbd5e1;
  background: #ffffff;
}

.btn-del {
  border: 1px solid #fecaca;
  background: #fef2f2;
  color: #dc2626;
}

.empty-msg {
  color: #64748b;
  font-size: 13px;
  padding: 20px 0;
  text-align: center;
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

@media (min-width: 980px) {
  .adm-grid {
    grid-template-columns: 460px 1fr;
  }

  .prod-actions {
    flex-direction: row;
  }
}
</style>
