<template>
  <div class="profile-page">
    <!-- 顶部装饰背景 -->
    <div class="profile-header">
      <div class="header-bg"></div>
      <div class="user-card">
        <div class="avatar">
          <svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
            <circle cx="12" cy="7" r="4"/>
          </svg>
        </div>
        <div class="user-meta">
          <div class="user-name">
            <span class="name">{{ userInfo?.phone || '用户' }}</span>
            <span class="vip-badge" v-if="isMember">VIP</span>
            <span class="normal-badge" v-else>普通用户</span>
          </div>
          <div class="user-status">{{ isMember ? '付费会员，可无限下载资源' : '注册用户，仅支持资源查看' }}</div>
        </div>
      </div>
    </div>

    <!-- 数据统计 -->
    <div class="stats-bar">
      <div class="stat-item">
        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="#ff9900" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
          <polyline points="14 2 14 8 20 8"/>
        </svg>
        <span class="stat-label">资源下载</span>
        <span class="stat-value">无限</span>
      </div>
      <div class="stat-divider"></div>
      <div class="stat-item">
        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="#ff9900" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <polygon points="13 2 3 14 12 14 11 22 21 10 12 10 13 2"/>
        </svg>
        <span class="stat-label">会员权益</span>
        <span class="stat-value">{{ isMember ? '已开通' : '未开通' }}</span>
      </div>
    </div>

    <!-- 功能区域 -->
    <div class="feature-section">
      <div class="feature-title">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#ff9900" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <circle cx="12" cy="12" r="10"/>
          <line x1="12" y1="16" x2="12" y2="12"/>
          <line x1="12" y1="8" x2="12.01" y2="8"/>
        </svg>
        <span>关于平台</span>
      </div>
      <div class="user-desc">
        <p v-if="!isMember">添加创哥立即成为会员，享无限下载权益！</p>
        <p>资源每日更新，获取最新创业课程及个人提升教程</p>
        <p>2026，日进斗金！</p>
      </div>
    </div>

    <!-- 操作按钮 -->
    <div class="action-section">
      <button v-if="!isMember" class="vip-btn" @click="$router.push('/member')">
        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <polygon points="13 2 3 14 12 14 11 22 21 10 12 10 13 2"/>
        </svg>
        <span>立即发起私聊，成为VIP</span>
      </button>
      <button class="logout-btn" @click="handleLogout">
        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/>
          <polyline points="16 17 21 12 16 7"/>
          <line x1="21" y1="12" x2="9" y2="12"/>
        </svg>
        <span>退出登录</span>
      </button>
    </div>
    <TabBar />
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store'
import { getUserInfo } from '@/api/user'
import TabBar from '@/components/TabBar.vue'

const userStore = useUserStore()
const router = useRouter()
const userInfo = computed(() => userStore.userInfo)
const isMember = computed(() => userStore.isMember)

const handleLogout = () => {
  if (confirm('确定要退出登录吗？')) {
    userStore.logout()
    router.replace('/login')
  }
}

onMounted(async () => {
  if (userStore.token && !userStore.userInfo) {
    try {
      const res = await getUserInfo()
      userStore.setUserInfo(res.data)
    } catch (e) {}
  }
})
</script>

<style scoped>
.profile-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #f8f9fc 0%, #f0f2f8 100%);
  padding-bottom: 60px;
}

/* 顶部头部 */
.profile-header {
  position: relative;
  padding: 24px 15px 40px;
  overflow: hidden;
}

.header-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, #1a2332 0%, #2d3a4f 100%);
  border-radius: 0 0 24px 24px;
}

.user-card {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 14px;
}

.avatar {
  width: 56px;
  height: 56px;
  background: linear-gradient(135deg, #ff9900 0%, #ff6b6b 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 14px rgba(255, 153, 0, 0.3);
}

.user-meta {
  flex: 1;
}

.user-name {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.name {
  font-size: 18px;
  font-weight: 700;
  color: #fff;
}

.vip-badge {
  background: linear-gradient(135deg, #ff9900 0%, #ff6b6b 100%);
  color: #fff;
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 11px;
  font-weight: 700;
}

.normal-badge {
  background: rgba(255,255,255,0.15);
  color: rgba(255,255,255,0.8);
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 11px;
}

.user-status {
  font-size: 13px;
  color: rgba(255,255,255,0.6);
}

/* 统计栏 */
.stats-bar {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0;
  margin: -20px 15px 16px;
  padding: 16px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0,0,0,0.08);
  position: relative;
  z-index: 2;
}

.stat-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
}

.stat-label {
  font-size: 12px;
  color: #888;
}

.stat-value {
  font-size: 14px;
  font-weight: 700;
  color: #333;
}

.stat-divider {
  width: 1px;
  height: 32px;
  background: #eee;
}

/* 功能区域 */
.feature-section {
  margin: 0 15px 16px;
  padding: 16px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.feature-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 12px;
  padding-bottom: 10px;
  border-bottom: 1px solid #f5f5f5;
}

.user-desc {
  font-size: 13px;
  color: #666;
  line-height: 1.8;
}

.user-desc p {
  margin-bottom: 4px;
}

/* 操作按钮 */
.action-section {
  margin: 0 15px;
}

.vip-btn {
  width: 100%;
  height: 46px;
  margin-bottom: 12px;
  background: linear-gradient(135deg, #ff9900 0%, #ff6b6b 100%);
  color: #fff;
  border: none;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  box-shadow: 0 4px 16px rgba(255, 107, 107, 0.25);
  transition: transform 0.2s;
}

.vip-btn:active {
  transform: translateY(1px);
}

.logout-btn {
  width: 100%;
  height: 46px;
  background: #fff;
  color: #666;
  border: 1px solid #e0e0e0;
  border-radius: 10px;
  font-size: 15px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  transition: all 0.3s;
}

.logout-btn:active {
  background: #f5f5f5;
}
</style>
