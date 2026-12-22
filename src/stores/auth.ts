import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { ApiClientError, apiRequest } from '@/api/client'

export type AuthUserRole = 'CANDIDATE' | 'EMPLOYER' | 'ADMIN'

export interface AuthUser {
  id: string
  email: string
  role: AuthUserRole
  fullName: string
  companyId: string | null
  companyName: string | null
}

export const useAuthStore = defineStore('auth', () => {
  const user = ref<AuthUser | null>(null)
  const backendAvailable = ref<boolean>(true)
  const initialized = ref<boolean>(false)
  const isBusy = ref<boolean>(false)

  const isAuthenticated = computed(() => Boolean(user.value))
  const isCandidate = computed(() => user.value?.role === 'CANDIDATE')
  const isEmployer = computed(() => user.value?.role === 'EMPLOYER')
  const isAdmin = computed(() => user.value?.role === 'ADMIN')

  async function refreshSession(): Promise<AuthUser | null> {
    try {
      const me = await apiRequest<AuthUser>('/api/v1/auth/me')
      user.value = me
      backendAvailable.value = true
      initialized.value = true
      return me
    } catch (err) {
      if (err instanceof ApiClientError && (err.status === 401 || err.status === 403)) {
        user.value = null
        backendAvailable.value = true
      } else {
        user.value = null
        backendAvailable.value = false
      }
      initialized.value = true
      return null
    }
  }

  async function register(payload: {
    email: string
    password: string
    role: 'CANDIDATE' | 'EMPLOYER'
    fullName?: string
    phone?: string
    location?: string
    companyName?: string
    industry?: string
  }): Promise<AuthUser> {
    isBusy.value = true
    try {
      const created = await apiRequest<AuthUser>('/api/v1/auth/register', {
        method: 'POST',
        body: JSON.stringify(payload),
      })
      user.value = created
      backendAvailable.value = true
      initialized.value = true
      return created
    } finally {
      isBusy.value = false
    }
  }

  async function login(email: string, password: string): Promise<AuthUser> {
    isBusy.value = true
    try {
      const loggedIn = await apiRequest<AuthUser>('/api/v1/auth/login', {
        method: 'POST',
        body: JSON.stringify({ email, password }),
      })
      user.value = loggedIn
      backendAvailable.value = true
      initialized.value = true
      return loggedIn
    } finally {
      isBusy.value = false
    }
  }

  async function logout(): Promise<void> {
    try {
      await apiRequest<void>('/api/v1/auth/logout', { method: 'POST' })
    } catch {
      // Ignore network errors when clearing local session
    }
    user.value = null
  }

  return {
    user,
    backendAvailable,
    initialized,
    isBusy,
    isAuthenticated,
    isCandidate,
    isEmployer,
    isAdmin,
    refreshSession,
    register,
    login,
    logout,
  }
})
