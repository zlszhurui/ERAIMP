import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getUserInfoApi } from '@/api/auth'
import type { LoginResponse } from '@/types/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(localStorage.getItem('token') || '')
  const userInfo = ref<LoginResponse['userInfo'] | null>(null)

  const setToken = (newToken: string) => {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  const clearToken = () => {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
  }

  const getUserInfo = async () => {
    if (userInfo.value) return userInfo.value
    const data = await getUserInfoApi()
    userInfo.value = data
    return data
  }

  return {
    token,
    userInfo,
    setToken,
    clearToken,
    getUserInfo
  }
})
