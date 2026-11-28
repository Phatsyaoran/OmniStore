<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { api } from '../services/api'
import { useAuth } from '../composables/useAuth'

const route = useRoute()
const router = useRouter()
const { setAuth } = useAuth()

const form = reactive({
  username: 'admin',
  password: ''
})

const loading = ref(false)
const errorMessage = ref('')

async function handleLogin() {
  loading.value = true
  errorMessage.value = ''
  try {
    const res = await api.login(form.username, form.password)
    setAuth(res)
    const redirect = typeof route.query.redirect === 'string' && route.query.redirect.startsWith('/admin')
      ? route.query.redirect
      : '/admin/customize'
    router.replace(redirect)
  } catch (err) {
    errorMessage.value = err.message || 'Đăng nhập thất bại'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <form class="login-card" @submit.prevent="handleLogin">
      <div class="login-badge">QUẢN TRỊ VIÊN</div>
      <h1>Đăng nhập Admin</h1>
      <p class="login-sub">Truy cập khu vực tùy biến giao diện, quản lý sản phẩm và đơn hàng.</p>

      <div v-if="errorMessage" class="login-error">{{ errorMessage }}</div>

      <label class="login-field">
        <span>Tên đăng nhập</span>
        <input v-model="form.username" type="text" required autocomplete="username" />
      </label>

      <label class="login-field">
        <span>Mật khẩu</span>
        <input
          v-model="form.password"
          type="password"
          required
          autocomplete="current-password"
          placeholder="Nhập mật khẩu quản trị"
        />
      </label>

      <button type="submit" class="login-btn" :disabled="loading">
        {{ loading ? 'Đang xác thực...' : 'Đăng nhập' }}
      </button>

      <div class="login-hint">
        Tài khoản mặc định: <code>admin</code> / <code>admin123</code>
      </div>

      <router-link to="/" class="back-home">← Quay lại trang khách hàng</router-link>
    </form>
  </div>
</template>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 20px;
  background: linear-gradient(135deg, #0f172a 0%, #1e293b 100%);
}

.login-card {
  width: 100%;
  max-width: 400px;
  background: #ffffff;
  color: #0f172a;
  border-radius: 18px;
  padding: 28px 24px;
  box-shadow: 0 24px 60px rgba(0, 0, 0, 0.35);
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.login-badge {
  align-self: flex-start;
  font-size: 11px;
  font-weight: 800;
  letter-spacing: 0.08em;
  padding: 4px 10px;
  border-radius: 999px;
  background: #e0f2fe;
  color: #0369a1;
}

.login-card h1 {
  margin: 0;
  font-size: 24px;
}

.login-sub {
  margin: -6px 0 4px;
  font-size: 13px;
  color: #64748b;
  line-height: 1.5;
}

.login-error {
  padding: 10px 12px;
  border-radius: 10px;
  background: #fef2f2;
  color: #dc2626;
  font-size: 13px;
  font-weight: 700;
}

.login-field {
  display: flex;
  flex-direction: column;
  gap: 6px;
  font-size: 13px;
  font-weight: 700;
  color: #334155;
}

.login-field input {
  min-height: 44px;
  padding: 10px 14px;
  border: 1px solid #cbd5e1;
  border-radius: 10px;
  font-size: 14px;
}

.login-btn {
  margin-top: 4px;
  min-height: 46px;
  border: none;
  border-radius: 10px;
  background: #0f172a;
  color: #ffffff;
  font-size: 15px;
  font-weight: 800;
  cursor: pointer;
}

.login-btn:disabled {
  opacity: 0.6;
}

.login-hint {
  text-align: center;
  font-size: 12px;
  color: #64748b;
  background: #f8fafc;
  padding: 10px;
  border-radius: 10px;
}

.login-hint code {
  font-weight: 700;
  color: #0f172a;
}

.back-home {
  text-align: center;
  font-size: 13px;
  font-weight: 600;
  color: #475569;
  text-decoration: none;
}
</style>
