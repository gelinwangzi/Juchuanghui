import axios from 'axios'
import { showToast } from '@/utils/toast'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = token
    }
    return config
  },
  error => Promise.reject(error)
)

request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      if (res.code === 401) {
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        showToast(res.message || '登录已过期，请重新登录')
        setTimeout(() => {
          const redirect = encodeURIComponent(window.location.pathname + window.location.search)
          window.location.href = '/login?redirect=' + redirect
        }, 1500)
      }
      if (res.code === 403) {
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        showToast(res.message || '你已被禁用，请联系客服')
        setTimeout(() => {
          window.location.href = '/login'
        }, 1500)
      }
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  error => Promise.reject(error)
)

export default request
