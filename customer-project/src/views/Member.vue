<template>
  <div class="member-page">
    <!-- 背景光效 -->
    <div class="bg-glow"></div>

    <div class="member-card">
      <!-- VIP 标识 -->
      <div class="vip-badge">
        <svg width="56" height="56" viewBox="0 0 24 24" fill="none" stroke="url(#vip-gradient)" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
          <defs>
            <linearGradient id="vip-gradient" x1="0%" y1="0%" x2="100%" y2="100%">
              <stop offset="0%" style="stop-color:#ffd700;stop-opacity:1" />
              <stop offset="100%" style="stop-color:#ff8c00;stop-opacity:1" />
            </linearGradient>
          </defs>
          <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/>
        </svg>
      </div>

      <h1 class="member-title">开通会员</h1>
      <p class="member-subtitle">解锁全部资源，畅享无限下载</p>

      <!-- 权益列表 -->
      <div class="benefits">
        <div class="benefit-item">
          <div class="benefit-icon">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><polyline points="20 6 9 17 4 12"/></svg>
          </div>
          <span>海量精品资源无限下载</span>
        </div>
        <div class="benefit-item">
          <div class="benefit-icon">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><polyline points="20 6 9 17 4 12"/></svg>
          </div>
          <span>每日持续上新，抢先获取</span>
        </div>
        <div class="benefit-item">
          <div class="benefit-icon">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><polyline points="20 6 9 17 4 12"/></svg>
          </div>
          <span>专属客服一对一服务</span>
        </div>
      </div>

      <!-- 分隔线 -->
      <div class="divider"></div>

      <!-- 客服联系卡片 -->
      <div class="contact-section">
        <p class="contact-tip">添加客服微信，联系开通会员</p>
        <div class="contact-card">
          <div class="wechat-icon">
            <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="#07c160" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>
            </svg>
          </div>
          <div class="contact-detail">
            <span class="contact-label">官方微信号</span>
            <span class="contact-value">{{ config.contact_info || '123456' }}</span>
          </div>
        </div>
      </div>

      <button class="copy-btn" @click="copyWechat">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <rect x="9" y="9" width="13" height="13" rx="2" ry="2"/>
          <path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"/>
        </svg>
        <span>复制并添加客服</span>
      </button>
    </div>

    <div class="back-home" @click="goBack">
      <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
        <line x1="19" y1="12" x2="5" y2="12"/>
        <polyline points="12 19 5 12 12 5"/>
      </svg>
      <span>返回</span>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store'
import { getSystemConfig } from '@/api/resource'
import { showToast } from '@/utils/toast'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const config = ref({})
const isLogin = computed(() => userStore.isLogin)

const copyWechat = () => {
  const wechat = config.value.contact_info || '123456'
  navigator.clipboard.writeText(wechat).then(() => {
    // 尝试唤起微信App
    window.location.href = 'weixin://'
    setTimeout(() => {
      showToast('微信号已复制，正在前往微信...')
    }, 300)
  }).catch(() => {
    showToast('微信号：' + wechat)
  })
}

const goBack = () => {
  if (window.history.length > 1) {
    router.back()
  } else {
    router.push('/home')
  }
}

onMounted(async () => {
  try {
    const res = await getSystemConfig()
    config.value = res.data
  } catch (e) {}
})
</script>

<style scoped>
.member-page {
  min-height: 100vh;
  background: linear-gradient(160deg, #1a0a2e 0%, #16213e 50%, #0f3460 100%);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  position: relative;
  overflow: hidden;
}

/* 背景光效 */
.bg-glow {
  position: absolute;
  top: -30%;
  left: -30%;
  width: 160%;
  height: 160%;
  background:
    radial-gradient(circle at 30% 20%, rgba(255, 215, 0, 0.12) 0%, transparent 45%),
    radial-gradient(circle at 70% 80%, rgba(255, 140, 0, 0.08) 0%, transparent 45%);
  pointer-events: none;
}

.member-card {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 20px;
  padding: 36px 28px 32px;
  width: 100%;
  max-width: 360px;
  text-align: center;
  position: relative;
  z-index: 1;
  box-shadow: 0 24px 60px rgba(0, 0, 0, 0.4);
}

/* VIP 徽章 */
.vip-badge {
  width: 72px;
  height: 72px;
  margin: 0 auto 16px;
  background: linear-gradient(135deg, #fff8e1 0%, #ffecb3 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 6px 20px rgba(255, 193, 7, 0.3);
}

.member-title {
  font-size: 24px;
  font-weight: 800;
  color: #1a1a2e;
  margin-bottom: 6px;
  letter-spacing: 2px;
}

.member-subtitle {
  font-size: 13px;
  color: #888;
  margin-bottom: 24px;
}

/* 权益列表 */
.benefits {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 24px;
}

.benefit-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 14px;
  background: linear-gradient(90deg, #fff8e1 0%, #fff3e0 100%);
  border-radius: 10px;
  font-size: 14px;
  color: #5d4037;
  text-align: left;
}

.benefit-icon {
  width: 22px;
  height: 22px;
  background: linear-gradient(135deg, #ffb300 0%, #ff8f00 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

/* 分隔线 */
.divider {
  height: 1px;
  background: linear-gradient(90deg, transparent 0%, #e0e0e0 50%, transparent 100%);
  margin-bottom: 20px;
}

/* 联系区域 */
.contact-section {
  margin-bottom: 20px;
}

.contact-tip {
  font-size: 13px;
  color: #888;
  margin-bottom: 12px;
}

.contact-card {
  display: flex;
  align-items: center;
  gap: 12px;
  background: #f6ffed;
  border: 1.5px solid #b7eb8f;
  border-radius: 12px;
  padding: 16px 18px;
  text-align: left;
}

.wechat-icon {
  width: 40px;
  height: 40px;
  background: #e8f5e9;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.contact-detail {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.contact-label {
  font-size: 12px;
  color: #888;
}

.contact-value {
  font-size: 20px;
  color: #07c160;
  font-weight: 700;
  font-family: 'Courier New', monospace;
  letter-spacing: 1px;
}

/* 复制按钮 */
.copy-btn {
  width: 100%;
  height: 48px;
  background: linear-gradient(135deg, #07c160 0%, #00b050 100%);
  color: #fff;
  border: none;
  border-radius: 12px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  box-shadow: 0 6px 18px rgba(7, 193, 96, 0.35);
  transition: transform 0.2s, box-shadow 0.2s;
}

.copy-btn:active {
  transform: translateY(1px);
  box-shadow: 0 3px 10px rgba(7, 193, 96, 0.25);
}

/* 返回按钮 */
.back-home {
  margin-top: 28px;
  color: rgba(255, 255, 255, 0.7);
  font-size: 14px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  transition: color 0.3s;
  position: relative;
  z-index: 1;
}

.back-home:hover {
  color: #ffd700;
}
</style>
