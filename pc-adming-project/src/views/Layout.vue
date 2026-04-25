<template>
  <div class="layout">
    <!-- 侧边栏 -->
    <aside class="sidebar" :class="{ collapsed: isCollapsed }">
      <div class="logo-area">
        <span class="logo-icon">💠</span>
        <span class="logo-text" v-if="!isCollapsed">聚创汇管理后台</span>
      </div>
      <nav class="menu">
        <div class="menu-group">
          <div class="menu-title" v-if="!isCollapsed">工作台</div>
          <div class="menu-item" :class="{ active: activeMenu === 'dashboard' }" @click="goTo('/dashboard')">
            <span class="menu-icon">📊</span>
            <span v-if="!isCollapsed">工作台</span>
          </div>
        </div>
        <div class="menu-group">
          <div class="menu-title" v-if="!isCollapsed">资源管理</div>
          <div class="menu-item" :class="{ active: activeMenu === 'resource' }" @click="goTo('/resource')">
            <span class="menu-icon">📁</span>
            <span v-if="!isCollapsed">资源管理</span>
          </div>
          <div class="menu-item" :class="{ active: activeMenu === 'category' }" @click="goTo('/category')">
            <span class="menu-icon">🏷️</span>
            <span v-if="!isCollapsed">资源分类管理</span>
          </div>
        </div>
        <div class="menu-group">
          <div class="menu-title" v-if="!isCollapsed">用户管理</div>
          <div class="menu-item" :class="{ active: activeMenu === 'user' }" @click="goTo('/user')">
            <span class="menu-icon">👤</span>
            <span v-if="!isCollapsed">前端注册用户</span>
          </div>
          <div class="menu-item" :class="{ active: activeMenu === 'memberRecord' }" @click="goTo('/memberRecord')">
            <span class="menu-icon">💎</span>
            <span v-if="!isCollapsed">会员开通记录</span>
          </div>
        </div>
        <div class="menu-group">
          <div class="menu-title" v-if="!isCollapsed">系统设置</div>
          <div class="menu-item" :class="{ active: activeMenu === 'systemUser' }" @click="goTo('/systemUser')">
            <span class="menu-icon">🔐</span>
            <span v-if="!isCollapsed">系统用户管理</span>
          </div>
          <div class="menu-item" :class="{ active: activeMenu === 'setting' }" @click="goTo('/setting')">
            <span class="menu-icon">⚙️</span>
            <span v-if="!isCollapsed">系统设置</span>
          </div>
        </div>
      </nav>
    </aside>

    <!-- 主内容区 -->
    <div class="main-content">
      <!-- 顶部header -->
      <header class="top-header">
        <div class="header-left">
          <button class="collapse-btn" @click="isCollapsed = !isCollapsed">☰</button>
        </div>
        <div class="header-right">
          <span>欢迎，{{ adminStore.userInfo.name || adminStore.userInfo.username || '管理员' }}</span>
          <span class="divider">|</span>
          <span class="logout" @click="handleLogout">退出</span>
        </div>
      </header>

      <!-- 页面内容 -->
      <div class="page-content">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAdminStore } from '@/store'
import { getAdminInfo } from '@/api/admin'

const route = useRoute()
const router = useRouter()
const adminStore = useAdminStore()
const isCollapsed = ref(false)

const activeMenu = computed(() => {
  const path = route.path
  if (path.includes('/resource')) return 'resource'
  if (path.includes('/category')) return 'category'
  if (path.includes('/memberRecord')) return 'memberRecord'
  if (path.includes('/systemUser')) return 'systemUser'
  if (path.includes('/user')) return 'user'
  if (path.includes('/setting')) return 'setting'
  return 'dashboard'
})

const goTo = (path) => {
  router.push(path)
}

const handleLogout = () => {
  adminStore.logout()
  router.push('/login')
}

onMounted(async () => {
  if (!adminStore.userInfo.username) {
    try {
      const res = await getAdminInfo()
      adminStore.setUserInfo(res.data)
    } catch (e) {}
  }
})
</script>

<style scoped>
.layout {
  display: flex;
  height: 100vh;
}

.sidebar {
  width: 220px;
  background: #001529;
  color: #fff;
  transition: width 0.3s;
  flex-shrink: 0;
}

.sidebar.collapsed {
  width: 64px;
}

.logo-area {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  border-bottom: 1px solid rgba(255,255,255,0.1);
  padding: 0 15px;
}

.logo-icon {
  font-size: 24px;
}

.logo-text {
  font-size: 16px;
  font-weight: bold;
  white-space: nowrap;
}

.menu {
  padding: 15px 0;
}

.menu-group {
  margin-bottom: 10px;
}

.menu-title {
  padding: 8px 20px;
  font-size: 12px;
  color: rgba(255,255,255,0.45);
  text-transform: uppercase;
}

.menu-item {
  padding: 12px 20px;
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  color: rgba(255,255,255,0.65);
  transition: all 0.3s;
}

.menu-item:hover {
  color: #fff;
  background: rgba(255,255,255,0.05);
}

.menu-item.active {
  color: #fff;
  background: #1890ff;
}

.menu-icon {
  font-size: 16px;
  width: 20px;
  text-align: center;
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.top-header {
  height: 64px;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.1);
}

.collapse-btn {
  background: none;
  border: none;
  font-size: 18px;
  cursor: pointer;
  color: #666;
}

.header-right {
  font-size: 14px;
  color: #666;
  display: flex;
  align-items: center;
  gap: 10px;
}

.header-right .divider {
  color: #ddd;
}

.header-right .logout {
  color: #1890ff;
  cursor: pointer;
}

.page-content {
  flex: 1;
  overflow: auto;
  padding: 20px;
  background: #f0f2f5;
}
</style>
