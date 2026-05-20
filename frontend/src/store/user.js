import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { loginAPI, registerAPI, getUserInfo } from '@/api/user'
import router from '@/router'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(null)

  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => userInfo.value?.role === 'ADMIN')

  async function login(credentials) {
    const res = await loginAPI(credentials)
    token.value = res.data.token
    localStorage.setItem('token', res.data.token)
    if (res.data.userInfo?.role) {
      localStorage.setItem('userRole', res.data.userInfo.role)
    }
    await fetchUserInfo()
  }

  async function register(data) {
    await registerAPI(data)
  }

  async function fetchUserInfo() {
    try {
      const res = await getUserInfo()
      userInfo.value = res.data
      localStorage.setItem('userRole', res.data.role)
    } catch {
      logout()
    }
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userRole')
    router.push('/login')
  }

  return { token, userInfo, isLoggedIn, isAdmin, login, register, fetchUserInfo, logout }
})
