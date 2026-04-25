<template>
  <div class="login-page">
    <!-- 顶部大光晕 -->
    <div class="hero-glow"></div>
    <!-- 底部渐变过渡 -->
    <div class="bottom-fade"></div>

    <div class="login-content">
      <!-- 品牌区 -->
      <div class="brand">
        <div class="brand-icon">
          <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/>
            <polyline points="7 10 12 15 17 10"/>
            <line x1="12" y1="15" x2="12" y2="3"/>
          </svg>
        </div>
        <h1 class="brand-title">聚创汇</h1>
        <p class="brand-slogan">精品资源汇聚平台</p>
      </div>

      <!-- 资源类型快速入口（视觉装饰） -->
      <div class="resource-showcase">
        <div class="showcase-item">
          <div class="showcase-icon" style="background: linear-gradient(135deg, #ff9900, #ff6b6b);">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="2"><path d="M2 3h6a4 4 0 0 1 4 4v14a3 3 0 0 0-3-3H2z"/><path d="M22 3h-6a4 4 0 0 0-4 4v14a3 3 0 0 1 3-3h7z"/></svg>
          </div>
          <span>创业课程</span>
        </div>
        <div class="showcase-item">
          <div class="showcase-icon" style="background: linear-gradient(135deg, #667eea, #764ba2);">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="2"><polygon points="13 2 3 14 12 14 11 22 21 10 12 10 13 2"/></svg>
          </div>
          <span>技能教程</span>
        </div>
        <div class="showcase-item">
          <div class="showcase-icon" style="background: linear-gradient(135deg, #11998e, #38ef7d);">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="2"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>
          </div>
          <span>行业报告</span>
        </div>
        <div class="showcase-item">
          <div class="showcase-icon" style="background: linear-gradient(135deg, #4facfe, #00f2fe);">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="2"><rect x="3" y="3" width="18" height="18" rx="2" ry="2"/><line x1="3" y1="9" x2="21" y2="9"/><line x1="9" y1="21" x2="9" y2="9"/></svg>
          </div>
          <span>工具模板</span>
        </div>
      </div>

      <!-- 信任背书 -->
      <div class="trust-bar">
        <div class="trust-item">
          <strong>海量</strong>
          <span>精品资源</span>
        </div>
        <div class="trust-divider"></div>
        <div class="trust-item">
          <strong>每日</strong>
          <span>持续更新</span>
        </div>
        <div class="trust-divider"></div>
        <div class="trust-item">
          <strong>会员</strong>
          <span>无限下载</span>
        </div>
      </div>

      <!-- 登录表单 -->
      <div class="form-card">
        <div class="form-group">
          <div class="input-icon">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="#999" stroke-width="2">
              <path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72c.127.96.361 1.903.7 2.81a2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45c.907.339 1.85.573 2.81.7A2 2 0 0 1 22 16.92z"/>
            </svg>
          </div>
          <input
            type="tel"
            v-model="phone"
            placeholder="请输入手机号"
            maxlength="11"
          />
        </div>

        <div class="form-group code-group">
          <div class="input-icon">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="#999" stroke-width="2">
              <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
              <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
            </svg>
          </div>
          <input
            type="text"
            v-model="code"
            placeholder="请输入验证码"
            maxlength="6"
          />
          <button
            class="code-btn"
            :disabled="countdown > 0"
            @click="handleSendCode"
          >
            {{ countdown > 0 ? `${countdown}s` : '获取验证码' }}
          </button>
        </div>

        <button class="login-btn" @click="handleLogin">
          <span>立即登录</span>
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <line x1="5" y1="12" x2="19" y2="12"/>
            <polyline points="12 5 19 12 12 19"/>
          </svg>
        </button>
      </div>

      <p class="login-tips">登录即代表您同意《用户协议》和《隐私政策》</p>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store'
import { sendCode, login } from '@/api/user'
import { showToast } from '@/utils/toast'

const phone = ref('')
const code = ref('')
const countdown = ref(0)
const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const handleSendCode = async () => {
  if (!/^1[3-9]\d{9}$/.test(phone.value)) {
    showToast('请输入正确的手机号')
    return
  }
  try {
    await sendCode(phone.value)
    countdown.value = 60
    const timer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) clearInterval(timer)
    }, 1000)
    showToast('验证码已发送，请注意查收')
  } catch (e) {
    showToast(e.message || '发送失败')
  }
}

const handleLogin = async () => {
  if (!/^1[3-9]\d{9}$/.test(phone.value)) {
    showToast('请输入正确的手机号')
    return
  }
  if (!code.value) {
    showToast('请输入验证码')
    return
  }
  try {
    const res = await login(phone.value, code.value)
    userStore.setToken(res.data.token)
    const { getUserInfo } = await import('@/api/user')
    const userRes = await getUserInfo()
    userStore.setUserInfo(userRes.data)
    const redirect = route.query.redirect
    router.replace(redirect || '/home')
  } catch (e) {
    showToast(e.message || '登录失败')
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #0c1220 0%, #141b2d 40%, #1a2332 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  padding: 20px;
}

/* 顶部大光晕 */
.hero-glow {
  position: absolute;
  top: -120px;
  left: 50%;
  transform: translateX(-50%);
  width: 500px;
  height: 400px;
  background: radial-gradient(ellipse at center, rgba(255, 153, 0, 0.18) 0%, rgba(255, 107, 107, 0.08) 40%, transparent 70%);
  pointer-events: none;
}

/* 底部柔和过渡 */
.bottom-fade {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 200px;
  background: linear-gradient(to top, rgba(12, 18, 32, 0.8) 0%, transparent 100%);
  pointer-events: none;
}

.login-content {
  width: 100%;
  max-width: 420px;
  position: relative;
  z-index: 1;
}

/* 品牌区 */
.brand {
  text-align: center;
  margin-bottom: 32px;
}

.brand-icon {
  width: 72px;
  height: 72px;
  margin: 0 auto 16px;
  background: linear-gradient(135deg, #ff9900 0%, #ff4757 100%);
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8px 28px rgba(255, 153, 0, 0.3);
}

.brand-title {
  font-size: 32px;
  font-weight: 800;
  color: #fff;
  letter-spacing: 6px;
  margin-bottom: 8px;
}

.brand-slogan {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.5);
  letter-spacing: 2px;
}

/* 资源展示 */
.resource-showcase {
  display: flex;
  justify-content: center;
  gap: 14px;
  margin-bottom: 24px;
}

.showcase-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
}

.showcase-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.25);
}

.showcase-item span {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.55);
}

/* 信任背书 */
.trust-bar {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  margin-bottom: 28px;
  padding: 10px 14px;
  background: rgba(255, 255, 255, 0.04);
  border-radius: 10px;
  border: 1px solid rgba(255, 255, 255, 0.06);
}

.trust-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
}

.trust-item strong {
  font-size: 15px;
  color: #ff9900;
  font-weight: 700;
}

.trust-item span {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.45);
}

.trust-divider {
  width: 1px;
  height: 20px;
  background: rgba(255, 255, 255, 0.08);
}

/* 表单卡片 */
.form-card {
  background: #fff;
  border-radius: 18px;
  padding: 28px 24px;
  box-shadow: 0 20px 50px rgba(0, 0, 0, 0.4);
}

.form-group {
  margin-bottom: 16px;
  position: relative;
}

.form-group input {
  width: 100%;
  height: 48px;
  padding: 0 14px 0 44px;
  border: 1.5px solid #eee;
  border-radius: 10px;
  font-size: 15px;
  outline: none;
  background: #fafafa;
  transition: all 0.3s;
}

.form-group input:focus {
  border-color: #ff9900;
  background: #fff;
  box-shadow: 0 0 0 3px rgba(255, 153, 0, 0.08);
}

.input-icon {
  position: absolute;
  left: 14px;
  top: 50%;
  transform: translateY(-50%);
  display: flex;
  align-items: center;
  justify-content: center;
  pointer-events: none;
}

.code-group {
  display: flex;
  align-items: center;
  gap: 8px;
}

.code-group input {
  flex: 1;
  min-width: 0;
  padding-right: 14px;
}

.code-btn {
  width: 96px;
  height: 44px;
  border: none;
  border-radius: 10px;
  background: linear-gradient(135deg, #ff9900 0%, #ff4757 100%);
  color: #fff;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: opacity 0.3s, transform 0.2s;
  white-space: nowrap;
  flex-shrink: 0;
}

.code-btn:active {
  transform: scale(0.97);
}

.code-btn:disabled {
  opacity: 0.55;
  cursor: not-allowed;
}

.login-btn {
  width: 100%;
  height: 48px;
  margin-top: 10px;
  background: linear-gradient(135deg, #ff9900 0%, #ff4757 100%);
  color: #fff;
  border: none;
  border-radius: 10px;
  font-size: 16px;
  font-weight: 700;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  box-shadow: 0 6px 20px rgba(255, 71, 87, 0.28);
  transition: transform 0.2s, box-shadow 0.2s;
}

.login-btn:active {
  transform: translateY(1px);
  box-shadow: 0 3px 14px rgba(255, 71, 87, 0.22);
}

.login-tips {
  text-align: center;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.35);
  margin-top: 22px;
}
</style>
