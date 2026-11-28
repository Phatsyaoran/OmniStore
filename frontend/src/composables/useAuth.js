import { computed, reactive } from 'vue'

const STORAGE_KEY = 'omnistore_admin_auth'

function loadStored() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    if (!raw) return null
    const parsed = JSON.parse(raw)
    if (parsed?.expiresAtEpochSeconds && Date.now() / 1000 > parsed.expiresAtEpochSeconds) {
      localStorage.removeItem(STORAGE_KEY)
      return null
    }
    return parsed
  } catch {
    return null
  }
}

const initial = loadStored()

const state = reactive({
  token: initial?.token || '',
  username: initial?.username || '',
  displayName: initial?.displayName || '',
  role: initial?.role || '',
  expiresAtEpochSeconds: initial?.expiresAtEpochSeconds || 0
})

export function useAuth() {
  const isAuthenticated = computed(() => {
    if (!state.token) return false
    if (state.expiresAtEpochSeconds && Date.now() / 1000 > state.expiresAtEpochSeconds) {
      logout()
      return false
    }
    return true
  })

  function setAuth(payload) {
    state.token = payload.token || ''
    state.username = payload.username || ''
    state.displayName = payload.displayName || ''
    state.role = payload.role || ''
    state.expiresAtEpochSeconds = payload.expiresAtEpochSeconds || 0
    localStorage.setItem(STORAGE_KEY, JSON.stringify({ ...state }))
  }

  function logout() {
    state.token = ''
    state.username = ''
    state.displayName = ''
    state.role = ''
    state.expiresAtEpochSeconds = 0
    localStorage.removeItem(STORAGE_KEY)
  }

  function getToken() {
    return isAuthenticated.value ? state.token : ''
  }

  return {
    authState: state,
    isAuthenticated,
    setAuth,
    logout,
    getToken
  }
}
