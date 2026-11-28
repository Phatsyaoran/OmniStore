<script setup>
import { useRouter } from 'vue-router'
import { useAuth } from '../composables/useAuth'

const router = useRouter()
const { authState, logout } = useAuth()

const navItems = [
  { to: '/admin/customize', label: 'Tùy biến giao diện', icon: '🎨' },
  { to: '/admin/products', label: 'Sản phẩm', icon: '📦' },
  { to: '/admin/categories', label: 'Danh mục', icon: '🗂️' },
  { to: '/admin/orders', label: 'Đơn hàng', icon: '🧾' }
]

function handleLogout() {
  logout()
  router.push('/admin/login')
}
</script>

<template>
  <header class="admin-nav">
    <div class="admin-nav-top">
      <div class="nav-brand">
        <span class="nav-badge">ADMIN</span>
        <strong>Quản trị cửa hàng</strong>
      </div>

      <div class="nav-actions">
        <router-link to="/" class="nav-store-btn">↗ Xem cửa hàng</router-link>
        <span v-if="authState.displayName" class="nav-user">👤 {{ authState.displayName }}</span>
        <button type="button" class="nav-logout-btn" @click="handleLogout">Đăng xuất</button>
      </div>
    </div>

    <nav class="admin-nav-links no-scrollbar" aria-label="Điều hướng quản trị">
      <router-link
        v-for="item in navItems"
        :key="item.to"
        :to="item.to"
        class="nav-link"
        active-class="active"
      >
        <span>{{ item.icon }}</span>
        <span>{{ item.label }}</span>
      </router-link>
    </nav>
  </header>
</template>

<style scoped>
.admin-nav {
  position: sticky;
  top: 0;
  z-index: 65;
  background: #0f172a;
  color: #f8fafc;
  border-bottom: 1px solid #1e293b;
}

.admin-nav-top {
  padding: 10px 16px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
}

.nav-brand {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
}

.nav-badge {
  font-size: 10px;
  font-weight: 800;
  letter-spacing: 0.08em;
  padding: 3px 7px;
  border-radius: 6px;
  background: #38bdf8;
  color: #082f49;
}

.nav-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.nav-user {
  display: none;
  font-size: 12px;
  color: #94a3b8;
}

.nav-store-btn,
.nav-logout-btn {
  min-height: 36px;
  padding: 6px 12px;
  border-radius: 8px;
  font-size: 12px;
  font-weight: 700;
  text-decoration: none;
  cursor: pointer;
}

.nav-store-btn {
  background: #1e293b;
  color: #e2e8f0;
  border: 1px solid #334155;
  display: inline-flex;
  align-items: center;
}

.nav-logout-btn {
  background: rgba(239, 68, 68, 0.16);
  color: #fca5a5;
  border: 1px solid rgba(239, 68, 68, 0.35);
}

.admin-nav-links {
  display: flex;
  gap: 4px;
  padding: 0 12px 10px;
  overflow-x: auto;
}

.nav-link {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  min-height: 38px;
  padding: 7px 14px;
  border-radius: 9px;
  color: #cbd5e1;
  text-decoration: none;
  font-size: 13px;
  font-weight: 600;
  white-space: nowrap;
  transition: background 0.15s ease, color 0.15s ease;
}

.nav-link:hover {
  background: #1e293b;
  color: #ffffff;
}

.nav-link.active {
  background: #ffffff;
  color: #0f172a;
  font-weight: 800;
}

@media (min-width: 768px) {
  .nav-user {
    display: inline;
  }
}
</style>
