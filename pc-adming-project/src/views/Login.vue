<template>
  <div class="login-page">
    <div class="login-left">
      <div class="building-image"></div>
    </div>
    <div class="login-right">
      <div class="login-form">
        <h1 class="title">聚创汇管理后台</h1>
        <div class="form-item">
          <label>账号</label>
          <input type="text" v-model="username" placeholder="请输入账号" />
        </div>
        <div class="form-item">
          <label>密码</label>
          <input type="password" v-model="password" placeholder="请输入密码" @keyup.enter="handleLogin" />
        </div>
        <button class="login-btn" @click="handleLogin">立即登录</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAdminStore } from '@/store'
import { adminLogin, getAdminInfo } from '@/api/admin'

const username = ref('')
const password = ref('')
const router = useRouter()
const route = useRoute()
const adminStore = useAdminStore()

const handleLogin = async () => {
  if (!username.value || !password.value) {
    alert('请输入账号和密码')
    return
  }
  try {
    const res = await adminLogin(username.value, password.value)
    adminStore.setToken(res.data.token)
    const infoRes = await getAdminInfo()
    adminStore.setUserInfo(infoRes.data)
    const redirect = route.query.redirect
    router.replace(redirect || '/')
  } catch (e) {
    alert(e.message || '登录失败')
  }
}
</script>

<style scoped>
.login-page {
  display: flex;
  height: 100vh;
  width: 100vw;
}

.login-left {
  flex: 1;
  background: linear-gradient(135deg, #a8c0ff 0%, #3f2b96 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.building-image {
  width: 80%;
  height: 60%;
  background: url('https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?w=800') center/cover;
  border-radius: 8px;
  opacity: 0.8;
}

.login-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
}

.login-form {
  width: 360px;
}

.title {
  font-size: 28px;
  color: #333;
  margin-bottom: 50px;
  text-align: center;
}

.form-item {
  margin-bottom: 25px;
}

.form-item label {
  display: block;
  font-size: 14px;
  color: #333;
  margin-bottom: 8px;
  font-weight: 500;
}

.form-item input {
  width: 100%;
  height: 42px;
  padding: 0 15px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  font-size: 14px;
  outline: none;
  background: #f5f7fa;
  transition: border-color 0.3s;
}

.form-item input:focus {
  border-color: #409eff;
}

.login-btn {
  width: 100%;
  height: 42px;
  margin-top: 20px;
  background: #409eff;
  color: #fff;
  border: none;
  border-radius: 8px;
  font-size: 15px;
  font-weight: bold;
  cursor: pointer;
  transition: background 0.3s;
}

.login-btn:hover {
  background: #66b1ff;
}

@media (max-width: 768px) {
  .login-left {
    display: none;
  }
  .login-right {
    flex: none;
    width: 100%;
  }
}
</style>
