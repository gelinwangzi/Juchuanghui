<template>
  <div class="tab-bar" v-if="showTab">
    <div class="tab-item" :class="{ active: activeTab === 'home' }" @click="goTo('/home')">
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none" :stroke="activeTab === 'home' ? '#ff9900' : '#999'" stroke-width="2">
        <path d="M3 9l9-7 9 7v11a2 2 0 01-2 2H5a2 2 0 01-2-2z"/>
        <polyline points="9 22 9 12 15 12 15 22"/>
      </svg>
      <span :style="{ color: activeTab === 'home' ? '#ff9900' : '#999' }">首页</span>
    </div>
    <div class="tab-item" :class="{ active: activeTab === 'profile' }" @click="goTo('/profile')">
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none" :stroke="activeTab === 'profile' ? '#ff9900' : '#999'" stroke-width="2">
        <path d="M20 21v-2a4 4 0 00-4-4H8a4 4 0 00-4 4v2"/>
        <circle cx="12" cy="7" r="4"/>
      </svg>
      <span :style="{ color: activeTab === 'profile' ? '#ff9900' : '#999' }">我的</span>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()

const showTab = computed(() => route.meta.showTab)
const activeTab = computed(() => route.path === '/home' ? 'home' : 'profile')

const goTo = (path) => {
  router.push(path)
}
</script>

<style scoped>
.tab-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 56px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(12px);
  display: flex;
  justify-content: space-around;
  align-items: center;
  border-top: 1px solid rgba(0,0,0,0.05);
  z-index: 100;
  box-shadow: 0 -2px 12px rgba(0,0,0,0.04);
}

.tab-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 3px;
  cursor: pointer;
  padding: 4px 20px;
  border-radius: 12px;
  transition: background 0.3s;
}

.tab-item:active {
  background: rgba(255, 153, 0, 0.08);
}

.tab-item span {
  font-size: 11px;
  font-weight: 500;
}

@media (min-width: 768px) {
  .tab-bar {
    justify-content: center;
    gap: 200px;
  }
}
</style>
