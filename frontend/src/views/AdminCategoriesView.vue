<script setup>
import { onMounted, reactive, ref } from 'vue'
import { api } from '../services/api'
import AdminNav from '../components/AdminNav.vue'

const categories = ref([])
const loading = ref(true)
const saving = ref(false)
const editingId = ref(null)
const toast = ref({ show: false, type: 'success', text: '' })

const form = reactive({
  name: '',
  icon: '📦',
  description: '',
  displayOrder: 0,
  isActive: true,
  attributeSchema: []
})

function showToast(text, type = 'success') {
  toast.value = { show: true, type, text }
  setTimeout(() => {
    toast.value.show = false
  }, 3000)
}

async function loadCategories() {
  loading.value = true
  try {
    categories.value = await api.adminListCategories()
  } catch (err) {
    showToast(err.message, 'error')
  } finally {
    loading.value = false
  }
}

function resetForm() {
  editingId.value = null
  form.name = ''
  form.icon = '📦'
  form.description = ''
  form.displayOrder = categories.value.length + 1
  form.isActive = true
  form.attributeSchema = []
}

function startEdit(cat) {
  editingId.value = cat.id
  form.name = cat.name
  form.icon = cat.icon || '📦'
  form.description = cat.description || ''
  form.displayOrder = cat.displayOrder ?? 0
  form.isActive = cat.isActive ?? true
  form.attributeSchema = (cat.attributeSchema || []).map((f) => ({
    name: f.name || '',
    inputType: f.inputType || 'text',
    placeholder: f.placeholder || '',
    optionsText: Array.isArray(f.options) ? f.options.join(', ') : ''
  }))
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

function addSchemaField() {
  form.attributeSchema.push({
    name: '',
    inputType: 'multi',
    placeholder: '',
    optionsText: ''
  })
}

function removeSchemaField(idx) {
  form.attributeSchema.splice(idx, 1)
}

async function handleSubmit() {
  saving.value = true
  try {
    const cleanSchema = form.attributeSchema
      .filter((f) => f.name.trim())
      .map((f) => ({
        name: f.name.trim(),
        inputType: f.inputType,
        placeholder: f.placeholder.trim(),
        options: f.optionsText
          .split(',')
          .map((s) => s.trim())
          .filter(Boolean)
      }))

    const payload = {
      name: form.name.trim(),
      icon: form.icon.trim() || '📦',
      description: form.description.trim(),
      displayOrder: Number(form.displayOrder) || 0,
      isActive: form.isActive,
      attributeSchema: cleanSchema
    }

    if (editingId.value) {
      await api.adminUpdateCategory(editingId.value, payload)
      showToast('Đã cập nhật danh mục và làm mới cache!')
    } else {
      await api.adminCreateCategory(payload)
      showToast('Đã thêm danh mục mới và làm mới cache!')
    }

    await loadCategories()
    resetForm()
  } catch (err) {
    showToast(err.message || 'Lưu danh mục thất bại', 'error')
  } finally {
    saving.value = false
  }
}

async function handleDelete(cat) {
  if (!confirm(`Xóa danh mục "${cat.name}"?`)) return
  try {
    await api.adminDeleteCategory(cat.id)
    showToast('Đã xóa danh mục và làm mới cache!')
    if (editingId.value === cat.id) resetForm()
    await loadCategories()
  } catch (err) {
    showToast(err.message || 'Không thể xóa danh mục', 'error')
  }
}

onMounted(async () => {
  document.title = 'Quản lý danh mục — Admin'
  await loadCategories()
  resetForm()
})
</script>

<template>
  <div class="adm-page">
    <AdminNav />

    <main class="adm-container">
      <div class="adm-grid">
        <!-- Create / Edit Form -->
        <form class="adm-card" @submit.prevent="handleSubmit">
          <div class="card-head">
            <h2>{{ editingId ? '✏️ Sửa danh mục' : '➕ Thêm danh mục mới' }}</h2>
            <button v-if="editingId" type="button" class="link-btn" @click="resetForm">
              Hủy sửa
            </button>
          </div>

          <div class="row-2">
            <label class="field">
              <span>Tên danh mục *</span>
              <input v-model="form.name" type="text" required placeholder="VD: Áo Khoác, Laptop..." />
            </label>
            <label class="field">
              <span>Icon (Emoji)</span>
              <input v-model="form.icon" type="text" placeholder="🧥" />
            </label>
          </div>

          <label class="field">
            <span>Mô tả ngắn</span>
            <input v-model="form.description" type="text" placeholder="Mô tả nhóm sản phẩm..." />
          </label>

          <div class="row-2">
            <label class="field">
              <span>Thứ tự hiển thị</span>
              <input v-model.number="form.displayOrder" type="number" min="0" />
            </label>
            <label class="checkbox-field">
              <input v-model="form.isActive" type="checkbox" />
              <span>Hiển thị ngoài cửa hàng</span>
            </label>
          </div>

          <!-- Dynamic Attribute Schema Builder -->
          <div class="schema-section">
            <div class="schema-head">
              <div>
                <strong>Trường thông số riêng của danh mục</strong>
                <p>Khi tạo sản phẩm thuộc danh mục này, form sẽ tự động hiện các ô nhập bên dưới.</p>
              </div>
              <button type="button" class="add-field-btn" @click="addSchemaField">
                + Thêm trường
              </button>
            </div>

            <div v-if="form.attributeSchema.length === 0" class="schema-empty">
              Chưa định nghĩa trường thông số nào (VD: Kích cỡ, Màu sắc, RAM, Bảo hành...).
            </div>

            <div
              v-for="(field, idx) in form.attributeSchema"
              :key="idx"
              class="schema-item"
            >
              <div class="row-2">
                <input
                  v-model="field.name"
                  type="text"
                  placeholder="Tên trường (VD: Kích cỡ, RAM)"
                />
                <select v-model="field.inputType">
                  <option value="multi">Nhiều lựa chọn (khách chọn được)</option>
                  <option value="text">Chữ đơn (thông số kỹ thuật)</option>
                </select>
              </div>
              <div class="schema-item-sub">
                <input
                  v-if="field.inputType === 'multi'"
                  v-model="field.optionsText"
                  type="text"
                  placeholder="Gợi ý lựa chọn, cách nhau dấu phẩy (VD: S, M, L, XL)"
                />
                <input
                  v-else
                  v-model="field.placeholder"
                  type="text"
                  placeholder="Gợi ý nhập (VD: 100% Cotton / 24 tháng chính hãng)"
                />
                <button type="button" class="del-mini" @click="removeSchemaField(idx)">✕</button>
              </div>
            </div>
          </div>

          <button type="submit" class="primary-btn" :disabled="saving">
            {{ saving ? 'Đang lưu...' : (editingId ? 'Lưu cập nhật' : 'Tạo danh mục') }}
          </button>
        </form>

        <!-- Categories List -->
        <section class="adm-card">
          <h2>Danh sách danh mục ({{ categories.length }})</h2>

          <div v-if="loading" class="empty-msg">Đang tải danh mục...</div>
          <div v-else-if="categories.length === 0" class="empty-msg">Chưa có danh mục nào.</div>

          <div v-else class="cat-list">
            <article v-for="cat in categories" :key="cat.id" class="cat-row">
              <div class="cat-main">
                <span class="cat-icon">{{ cat.icon || '📦' }}</span>
                <div>
                  <div class="cat-title">
                    <strong>{{ cat.name }}</strong>
                    <span class="badge">{{ cat.productCount }} SP</span>
                    <span v-if="!cat.isActive" class="badge muted">Ẩn</span>
                  </div>
                  <div class="cat-desc">{{ cat.description || cat.slug }}</div>
                  <div v-if="cat.attributeSchema?.length" class="cat-schemas">
                    <span
                      v-for="s in cat.attributeSchema"
                      :key="s.name"
                      class="schema-pill"
                    >
                      {{ s.name }} ({{ s.inputType === 'multi' ? 'Chọn' : 'Text' }})
                    </span>
                  </div>
                </div>
              </div>

              <div class="cat-actions">
                <button type="button" class="btn-edit" @click="startEdit(cat)">Sửa</button>
                <button type="button" class="btn-del" @click="handleDelete(cat)">Xóa</button>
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
  max-width: 1200px;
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

.row-2 {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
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
.schema-item input,
.schema-item select {
  min-height: 40px;
  padding: 8px 12px;
  border: 1px solid #cbd5e1;
  border-radius: 10px;
  font-size: 13px;
  background: #ffffff;
}

.checkbox-field {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  font-weight: 600;
  padding-top: 20px;
}

.schema-section {
  padding: 14px;
  border-radius: 12px;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.schema-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 10px;
}

.schema-head strong {
  font-size: 13px;
}

.schema-head p {
  margin: 2px 0 0;
  font-size: 11px;
  color: #64748b;
}

.add-field-btn {
  min-height: 34px;
  padding: 6px 12px;
  border-radius: 8px;
  border: 1px solid #0f172a;
  background: #ffffff;
  font-size: 12px;
  font-weight: 700;
  cursor: pointer;
  white-space: nowrap;
}

.schema-empty {
  font-size: 12px;
  color: #64748b;
}

.schema-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 10px;
  border-radius: 10px;
  background: #ffffff;
  border: 1px solid #e2e8f0;
}

.schema-item-sub {
  display: flex;
  gap: 8px;
}

.schema-item-sub input {
  flex: 1;
}

.del-mini {
  width: 38px;
  border: 1px solid #fecaca;
  background: #fef2f2;
  color: #dc2626;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 800;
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

.cat-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.cat-row {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 12px;
  padding: 14px;
  border-radius: 12px;
  border: 1px solid #e2e8f0;
  background: #f8fafc;
}

.cat-main {
  display: flex;
  gap: 12px;
  min-width: 0;
}

.cat-icon {
  font-size: 24px;
}

.cat-title {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-wrap: wrap;
}

.badge {
  font-size: 11px;
  font-weight: 700;
  padding: 2px 8px;
  border-radius: 999px;
  background: #e0f2fe;
  color: #0369a1;
}

.badge.muted {
  background: #e2e8f0;
  color: #475569;
}

.cat-desc {
  font-size: 12px;
  color: #64748b;
  margin-top: 2px;
}

.cat-schemas {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
  margin-top: 8px;
}

.schema-pill {
  font-size: 11px;
  padding: 3px 8px;
  border-radius: 6px;
  background: #ffffff;
  border: 1px solid #cbd5e1;
  font-weight: 600;
}

.cat-actions {
  display: flex;
  gap: 6px;
  flex-shrink: 0;
}

.btn-edit,
.btn-del {
  min-height: 34px;
  padding: 5px 10px;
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

@media (min-width: 960px) {
  .adm-grid {
    grid-template-columns: 440px 1fr;
  }
}
</style>
