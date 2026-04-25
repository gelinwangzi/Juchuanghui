import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(null)

  const isLogin = computed(() => !!token.value)
  const isMember = computed(() => userInfo.value?.userType === 1)

  const setToken = (val) => {
    token.value = val
    localStorage.setItem('token', val)
  }

  const setUserInfo = (val) => {
    userInfo.value = val
    localStorage.setItem('userInfo', JSON.stringify(val))
  }

  const logout = () => {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  const initUserInfo = () => {
    const info = localStorage.getItem('userInfo')
    if (info) {
      userInfo.value = JSON.parse(info)
    }
  }

  return { token, userInfo, isLogin, isMember, setToken, setUserInfo, logout, initUserInfo }
})
