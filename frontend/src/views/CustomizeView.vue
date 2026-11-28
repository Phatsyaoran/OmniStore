<script setup>
import { computed, onMounted, ref } from 'vue'
import { api } from '../services/api'
import { THEME_PRESETS, FONT_OPTIONS, COLOR_SWATCHES } from '../composables/useTheme'
import StorefrontShell from '../components/StorefrontShell.vue'
import AdminNav from '../components/AdminNav.vue'

const INDUSTRY_PRESETS = [
  {
    key: 'FASHION',
    icon: '👗',
    label: 'Thời trang',
    desc: 'Size, màu sắc, chất liệu, phong cách tối giản'
  },
  {
    key: 'TECH',
    icon: '💻',
    label: 'Đồ công nghệ',
    desc: 'RAM, kết nối, bảo hành, giao diện tối màu'
  },
  {
    key: 'DECOR',
    icon: '🪴',
    label: 'Đồ trang trí',
    desc: 'Chất liệu, không gian, phong cách pastel dịu nhẹ'
  }
]

const draft = ref(null)
const categories = ref([])
const products = ref([])
const facets = ref([])

const loading = ref(true)
const saving = ref(false)
const switchingPreset = ref('')
const mobileTab = ref('edit') // 'edit' | 'preview'
const previewDevice = ref('desktop') // 'desktop' | 'mobile'
const toast = ref({ show: false, type: 'success', text: '' })

const presetList = Object.values(THEME_PRESETS)

const mainBanner = computed(() => {
  if (!draft.value) return null
  if (!Array.isArray(draft.value.heroBanners) || draft.value.heroBanners.length === 0) {
    draft.value.heroBanners = [
      {
        badge: 'BỘ SƯU TẬP MỚI',
        title: 'Chào mừng đến với cửa hàng',
        subtitle: 'Tùy chỉnh mọi nội dung ngay trên trình duyệt.',
        imageUrl: '',
        ctaText: 'Khám phá ngay',
        ctaLink: '#catalog'
      }
    ]
  }
  return draft.value.heroBanners[0]
})

function showToast(text, type = 'success') {
  toast.value = { show: true, type, text }
  setTimeout(() => {
    toast.value.show = false
  }, 3000)
}

async function fetchAll() {
  loading.value = true
  try {
    const [cfg, cats, prods, fcts] = await Promise.all([
      api.getStoreConfig(),
      api.getCategories(),
      api.getProducts(),
      api.getAttributeFacets()
    ])
    draft.value = JSON.parse(JSON.stringify(cfg))
    categories.value = cats
    products.value = prods
    facets.value = fcts
    document.title = `Tùy biến — ${cfg.shopName}`
  } catch (err) {
    showToast(err.message || 'Không tải được dữ liệu cửa hàng', 'error')
  } finally {
    loading.value = false
  }
}

function selectThemePreset(presetId) {
  const preset = THEME_PRESETS[presetId]
  if (!preset || !draft.value) return
  draft.value.themeConfig = {
    ...draft.value.themeConfig,
    ...preset.defaults
  }
}

async function handleSave() {
  if (!draft.value) return
  saving.value = true
  try {
    const payload = {
      shopName: draft.value.shopName,
      slogan: draft.value.slogan,
      logoUrl: draft.value.logoUrl,
      themeConfig: draft.value.themeConfig,
      heroBanners: draft.value.heroBanners,
      contactInfo: draft.value.contactInfo
    }
    const saved = await api.updateStoreConfig(payload)
    draft.value = JSON.parse(JSON.stringify(saved))
    document.title = `Tùy biến — ${saved.shopName}`
    showToast('Đã lưu cấu hình vào database và làm mới cache!')
  } catch (err) {
    showToast(err.message || 'Lưu cấu hình thất bại', 'error')
  } finally {
    saving.value = false
  }
}

async function handleSwitchIndustry(presetKey) {
  switchingPreset.value = presetKey
  try {
    await api.applyPreset(presetKey)
    await fetchAll()
    const found = INDUSTRY_PRESETS.find((p) => p.key === presetKey)
    showToast(`Đã biến hóa toàn bộ cửa hàng sang ngành ${found?.label || presetKey}!`)
  } catch (err) {
    showToast(err.message || 'Không thể chuyển ngành hàng mẫu', 'error')
  } finally {
    switchingPreset.value = ''
  }
}

onMounted(fetchAll)
</script>

<template>
  <div class="admin-shell">
    <AdminNav />

    <!-- Customizer Action Bar -->
    <div class="admin-topbar">
      <div class="topbar-left">
        <span class="topbar-title">Studio Tùy Biến Giao Diện Trực Tiếp</span>
      </div>

      <div class="topbar-right">
        <div class="device-toggle">
          <button
            type="button"
            :class="{ active: previewDevice === 'desktop' }"
            @click="previewDevice = 'desktop'"
          >
            🖥️ Máy tính
          </button>
          <button
            type="button"
            :class="{ active: previewDevice === 'mobile' }"
            @click="previewDevice = 'mobile'"
          >
            📱 Điện thoại
          </button>
        </div>

        <button
          type="button"
          class="save-btn"
          :disabled="saving || !draft"
          @click="handleSave"
        >
          {{ saving ? 'Đang lưu...' : '💾 Lưu vào Database' }}
        </button>
      </div>
    </div>

    <!-- Mobile Mode Switcher (Edit vs Live Preview) -->
    <div class="mobile-tabs">
      <button
        type="button"
        :class="{ active: mobileTab === 'edit' }"
        @click="mobileTab = 'edit'"
      >
        ⚙️ Chỉnh sửa
      </button>
      <button
        type="button"
        :class="{ active: mobileTab === 'preview' }"
        @click="mobileTab = 'preview'"
      >
        👁️ Xem trước trực tiếp
      </button>
    </div>

    <div v-if="loading && !draft" class="admin-loading">
      Đang tải trình tùy biến...
    </div>

    <div v-else-if="draft" class="admin-workspace">
      <!-- Left Controls Panel -->
      <aside class="controls-pane" :class="{ 'mobile-hidden': mobileTab !== 'edit' }">
        <!-- Quick Industry Switcher -->
        <section class="control-card highlight-card">
          <h2 class="section-heading">⚡ Biến hóa nhanh theo ngành hàng</h2>
          <p class="section-desc">
            Một chạm để đổi toàn bộ giao diện, danh mục, banner và sản phẩm mẫu trong PostgreSQL:
          </p>
          <div class="industry-grid">
            <button
              v-for="item in INDUSTRY_PRESETS"
              :key="item.key"
              type="button"
              class="industry-btn"
              :class="{ active: draft.activePreset === item.key }"
              :disabled="Boolean(switchingPreset)"
              @click="handleSwitchIndustry(item.key)"
            >
              <span class="industry-icon">{{ item.icon }}</span>
              <span class="industry-info">
                <strong>{{ switchingPreset === item.key ? 'Đang chuyển...' : item.label }}</strong>
                <small>{{ item.desc }}</small>
              </span>
            </button>
          </div>
        </section>

        <!-- Brand Identity -->
        <section class="control-card">
          <h2 class="section-heading">🏷️ Thông tin thương hiệu</h2>

          <label class="field">
            <span>Tên cửa hàng</span>
            <input v-model="draft.shopName" type="text" placeholder="VD: ATELIER NOIR" />
          </label>

          <label class="field">
            <span>Câu khẩu hiệu (Slogan)</span>
            <input v-model="draft.slogan" type="text" placeholder="Mô tả ngắn gọn phong cách shop..." />
          </label>

          <label class="field">
            <span>Link ảnh Logo (URL)</span>
            <input v-model="draft.logoUrl" type="url" placeholder="https://..." />
          </label>
        </section>

        <!-- Theme Presets -->
        <section class="control-card">
          <h2 class="section-heading">🎨 Phong cách giao diện</h2>
          <div class="theme-grid">
            <button
              v-for="preset in presetList"
              :key="preset.id"
              type="button"
              class="theme-card"
              :class="{ active: draft.themeConfig.themePreset === preset.id }"
              @click="selectThemePreset(preset.id)"
            >
              <div class="theme-dots">
                <span
                  v-for="(c, idx) in preset.previewColors"
                  :key="idx"
                  class="swatch-dot"
                  :style="{ background: c }"
                />
              </div>
              <strong>{{ preset.label }}</strong>
              <small>{{ preset.description }}</small>
            </button>
          </div>
        </section>

        <!-- Colors, Radius, Font & Layout -->
        <section class="control-card">
          <h2 class="section-heading">🎛️ Màu sắc, bo góc & bố cục</h2>

          <div class="color-row">
            <label class="field">
              <span>Màu chủ đạo</span>
              <div class="color-input-wrap">
                <input v-model="draft.themeConfig.primaryColor" type="color" />
                <input v-model="draft.themeConfig.primaryColor" type="text" class="hex-input" />
              </div>
            </label>

            <label class="field">
              <span>Màu nhấn</span>
              <div class="color-input-wrap">
                <input v-model="draft.themeConfig.accentColor" type="color" />
                <input v-model="draft.themeConfig.accentColor" type="text" class="hex-input" />
              </div>
            </label>
          </div>

          <div class="swatches-bar">
            <button
              v-for="hex in COLOR_SWATCHES"
              :key="hex"
              type="button"
              class="quick-swatch"
              :style="{ background: hex }"
              :title="`Chọn màu chủ đạo ${hex}`"
              @click="draft.themeConfig.primaryColor = hex"
            />
          </div>

          <label class="field">
            <div class="range-header">
              <span>Bo góc (Border Radius)</span>
              <strong>{{ draft.themeConfig.borderRadius }}px</strong>
            </div>
            <input
              v-model.number="draft.themeConfig.borderRadius"
              type="range"
              min="0"
              max="28"
              step="2"
            />
          </label>

          <div class="color-row">
            <label class="field">
              <span>Font chữ</span>
              <select v-model="draft.themeConfig.fontFamily">
                <option v-for="font in FONT_OPTIONS" :key="font" :value="font">
                  {{ font }}
                </option>
              </select>
            </label>

            <label class="field">
              <span>Bố cục sản phẩm</span>
              <select v-model="draft.themeConfig.layoutStyle">
                <option value="grid">Lưới chuẩn (Grid)</option>
                <option value="editorial">Tạp chí (Editorial)</option>
                <option value="compact">Gọn gàng (Compact)</option>
              </select>
            </label>
          </div>
        </section>

        <!-- Hero Banner Quick Editor -->
        <section v-if="mainBanner" class="control-card">
          <h2 class="section-heading">🖼️ Banner chính trang chủ</h2>

          <label class="field">
            <span>Nhãn nổi bật</span>
            <input v-model="mainBanner.badge" type="text" />
          </label>

          <label class="field">
            <span>Tiêu đề Banner</span>
            <input v-model="mainBanner.title" type="text" />
          </label>

          <label class="field">
            <span>Mô tả ngắn</span>
            <textarea v-model="mainBanner.subtitle" rows="2" />
          </label>

          <label class="field">
            <span>Link ảnh Banner</span>
            <input v-model="mainBanner.imageUrl" type="url" />
          </label>
        </section>
      </aside>

      <!-- Right Live Preview Pane -->
      <section class="preview-pane" :class="{ 'mobile-hidden': mobileTab !== 'preview' }">
        <div
          class="preview-frame"
          :class="{ 'is-mobile-frame': previewDevice === 'mobile' }"
        >
          <StorefrontShell
            :config="draft"
            :categories="categories"
            :products="products"
            :facets="facets"
            :preview-mode="true"
          />
        </div>
      </section>
    </div>

    <!-- Toast Notification -->
    <div v-if="toast.show" class="toast" :class="toast.type">
      {{ toast.text }}
    </div>
  </div>
</template>

<style scoped>
.admin-shell {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f1f5f9;
  color: #0f172a;
}

.admin-topbar {
  min-height: 52px;
  padding: 8px 16px;
  background: #1e293b;
  color: #f8fafc;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
}

.topbar-left,
.topbar-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.back-link {
  color: #cbd5e1;
  text-decoration: none;
  font-size: 13px;
  font-weight: 600;
}

.back-link:hover {
  color: #ffffff;
}

.topbar-title {
  font-size: 15px;
  font-weight: 700;
}

.device-toggle {
  display: none;
  background: #1e293b;
  padding: 3px;
  border-radius: 10px;
}

.device-toggle button {
  border: none;
  background: transparent;
  color: #cbd5e1;
  padding: 6px 12px;
  border-radius: 8px;
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
}

.device-toggle button.active {
  background: #334155;
  color: #ffffff;
}

.save-btn {
  min-height: 40px;
  padding: 8px 16px;
  border: none;
  border-radius: 10px;
  background: #22c55e;
  color: #052e16;
  font-size: 13px;
  font-weight: 800;
  cursor: pointer;
}

.save-btn:disabled {
  opacity: 0.6;
  cursor: wait;
}

.mobile-tabs {
  display: grid;
  grid-template-columns: 1fr 1fr;
  background: #ffffff;
  border-bottom: 1px solid #e2e8f0;
}

.mobile-tabs button {
  min-height: 44px;
  border: none;
  background: transparent;
  font-size: 13px;
  font-weight: 700;
  color: #64748b;
  cursor: pointer;
  border-bottom: 2px solid transparent;
}

.mobile-tabs button.active {
  color: #0f172a;
  border-bottom-color: #0f172a;
}

.admin-loading {
  padding: 60px 16px;
  text-align: center;
  color: #64748b;
}

.admin-workspace {
  flex: 1;
  display: grid;
  grid-template-columns: 1fr;
}

.controls-pane {
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.control-card {
  background: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 14px;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.highlight-card {
  border-color: #cbd5e1;
  background: linear-gradient(180deg, #ffffff 0%, #f8fafc 100%);
}

.section-heading {
  margin: 0;
  font-size: 14px;
  font-weight: 800;
}

.section-desc {
  margin: -4px 0 0;
  font-size: 12px;
  color: #64748b;
  line-height: 1.5;
}

.industry-grid {
  display: grid;
  gap: 8px;
}

.industry-btn {
  display: flex;
  align-items: center;
  gap: 12px;
  text-align: left;
  padding: 11px 12px;
  border-radius: 12px;
  border: 1.5px solid #e2e8f0;
  background: #ffffff;
  cursor: pointer;
  transition: all 0.15s ease;
}

.industry-btn:hover:not(:disabled) {
  border-color: #0f172a;
}

.industry-btn.active {
  border-color: #0f172a;
  background: #f8fafc;
  box-shadow: 0 0 0 1px #0f172a;
}

.industry-icon {
  font-size: 24px;
  flex-shrink: 0;
}

.industry-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.industry-info strong {
  font-size: 13px;
}

.industry-info small {
  font-size: 11px;
  color: #64748b;
}

.field {
  display: flex;
  flex-direction: column;
  gap: 6px;
  font-size: 12px;
  font-weight: 600;
  color: #334155;
}

.field input[type='text'],
.field input[type='url'],
.field select,
.field textarea {
  width: 100%;
  min-height: 40px;
  padding: 8px 12px;
  border: 1px solid #cbd5e1;
  border-radius: 10px;
  background: #ffffff;
  color: #0f172a;
  font-size: 13px;
  font-weight: 500;
}

.field input[type='range'] {
  width: 100%;
  accent-color: #0f172a;
}

.range-header {
  display: flex;
  justify-content: space-between;
}

.theme-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 8px;
}

.theme-card {
  display: flex;
  flex-direction: column;
  gap: 4px;
  text-align: left;
  padding: 12px;
  border-radius: 12px;
  border: 1.5px solid #e2e8f0;
  background: #ffffff;
  cursor: pointer;
}

.theme-card.active {
  border-color: #0f172a;
  box-shadow: 0 0 0 1px #0f172a;
}

.theme-card strong {
  font-size: 13px;
}

.theme-card small {
  font-size: 11px;
  color: #64748b;
  line-height: 1.35;
}

.theme-dots {
  display: flex;
  gap: 5px;
  margin-bottom: 4px;
}

.swatch-dot {
  width: 16px;
  height: 16px;
  border-radius: 999px;
  border: 1px solid rgba(15, 23, 42, 0.15);
}

.color-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}

.color-input-wrap {
  display: flex;
  align-items: center;
  gap: 6px;
}

.color-input-wrap input[type='color'] {
  width: 40px;
  height: 40px;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  padding: 2px;
  background: #fff;
  cursor: pointer;
}

.hex-input {
  font-family: ui-monospace, SFMono-Regular, monospace;
}

.swatches-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.quick-swatch {
  width: 26px;
  height: 26px;
  border-radius: 999px;
  border: 2px solid #ffffff;
  box-shadow: 0 0 0 1px rgba(15, 23, 42, 0.2);
  cursor: pointer;
}

/* Preview Pane */
.preview-pane {
  padding: 16px;
  background: #e2e8f0;
  display: flex;
  justify-content: center;
  align-items: flex-start;
}

.preview-frame {
  width: 100%;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 20px 50px rgba(15, 23, 42, 0.16);
  border: 1px solid rgba(15, 23, 42, 0.1);
  transition: max-width 0.25s ease;
}

.preview-frame.is-mobile-frame {
  max-width: 400px;
  border: 8px solid #0f172a;
  border-radius: 32px;
}

.mobile-hidden {
  display: none;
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
  box-shadow: 0 14px 30px rgba(15, 23, 42, 0.25);
}

.toast.success {
  background: #0f172a;
  color: #ffffff;
}

.toast.error {
  background: #dc2626;
  color: #ffffff;
}

@media (min-width: 1024px) {
  .mobile-tabs {
    display: none;
  }

  .device-toggle {
    display: flex;
  }

  .mobile-hidden {
    display: flex;
  }

  .admin-workspace {
    grid-template-columns: 400px 1fr;
    height: calc(100vh - 156px);
    overflow: hidden;
  }

  .controls-pane {
    overflow-y: auto;
    border-right: 1px solid #cbd5e1;
  }

  .preview-pane {
    overflow-y: auto;
    padding: 24px;
  }
}
</style>
