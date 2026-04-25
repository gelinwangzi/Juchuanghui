import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAdminStore = defineStore('admin', () => {
  const token = ref(localStorage.getItem('adminToken') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('adminUser') || '{}'))

  const setToken = (val) => {
    token.value = val
    localStorage.setItem('adminToken', val)
  }

  const setUserInfo = (val) => {
    userInfo.value = val
    localStorage.setItem('adminUser', JSON.stringify(val))
  }

  const logout = () => {
    token.value = ''
    userInfo.value = {}
    localStorage.removeItem('adminToken')
    localStorage.removeItem('adminUser')
  }

  return { token, userInfo, setToken, setUserInfo, logout }
})
