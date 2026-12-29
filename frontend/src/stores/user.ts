import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getMe, login as loginApi, register as registerApi } from '@/api/auth'
import type { LoginResponse, UserInfo } from '@/types'

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(localStorage.getItem('token') || '')
  const user = ref<UserInfo | null>(null)

  function setAuth(data: LoginResponse) {
    token.value = data.token
    user.value = {
      id: data.userId,
      username: data.username,
      nickname: data.nickname,
      avatar: data.avatar,
    }
    localStorage.setItem('token', data.token)
  }

  async function login(payload: { username: string; password: string }) {
    const data = await loginApi(payload)
    setAuth(data)
  }

  async function register(payload: { username: string; password: string; nickname?: string }) {
    const data = await registerApi(payload)
    setAuth(data)
  }

  async function fetchMe() {
    user.value = await getMe()
  }

  function logout() {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
  }

  return { token, user, login, register, fetchMe, logout }
})
