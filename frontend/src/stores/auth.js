import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '@/api/auth'
import router from '@/router/index.js'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(null), email = ref(null), role = ref(null)
  const loading = ref(false), error = ref(null)

  const isLoggedIn   = computed(() => !!token.value)
  const isSupervisor = computed(() => ['ADMIN', 'SUPERVISOR'].includes(role.value))
  const isAdmin      = computed(() => role.value === 'ADMIN')

  function initFromStorage() {
    token.value = localStorage.getItem('token')
    email.value = localStorage.getItem('email')
    role.value  = localStorage.getItem('role')
  }

  async function login(emailVal, password) {
    loading.value = true; error.value = null
    try {
      const { data } = await authApi.login(emailVal, password)
      token.value = data.accessToken; email.value = data.email; role.value = data.role
      localStorage.setItem('token', data.accessToken)
      localStorage.setItem('email', data.email)
      localStorage.setItem('role', data.role)
      router.push('/')
    } catch (e) {
      error.value = e.response?.data?.detail || 'Login failed'
    } finally { loading.value = false }
  }

  function logout() {
    token.value = email.value = role.value = null
    localStorage.clear()
    router.push('/login')
  }

  return { token, email, role, loading, error, isLoggedIn, isSupervisor, isAdmin, initFromStorage, login, logout }
})
