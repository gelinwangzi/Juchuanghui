<template>
  <div class="home-container">
    <!-- 顶部导航 -->
    <header class="header">
      <div class="menu-btn" @click="showSidebar = true">
        <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="2">
          <line x1="3" y1="6" x2="21" y2="6"/>
          <line x1="3" y1="12" x2="21" y2="12"/>
          <line x1="3" y1="18" x2="21" y2="18"/>
        </svg>
      </div>
      <div class="logo">
        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/>
          <polyline points="7 10 12 15 17 10"/>
          <line x1="12" y1="15" x2="12" y2="3"/>
        </svg>
        <span>聚创汇</span>
      </div>
      <div class="search-btn" @click="$router.push('/search')">
        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="2">
          <circle cx="11" cy="11" r="8"/>
          <line x1="21" y1="21" x2="16.65" y2="16.65"/>
        </svg>
      </div>
    </header>

    <!-- Banner轮播 -->
    <div class="banner-wrapper" v-if="hasBanner" ref="bannerWrapper"
      @touchstart="onTouchStart" @touchmove="onTouchMove" @touchend="onTouchEnd">
      <div class="banner" :style="bannerStyle">
        <div v-for="(item, index) in banners" :key="index" class="banner-item">
          <img v-if="typeof item === 'string'" :src="item" class="banner-img" alt="banner" />
        </div>
      </div>
      <div class="banner-dots" v-if="banners.length > 1">
        <span v-for="(item, index) in banners" :key="index" :class="['dot', { active: currentBanner === index }]"></span>
      </div>
    </div>

    <!-- 资源共享标语 -->
    <div class="slogan-bar">
      <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="#ff9900" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
        <polygon points="13 2 3 14 12 14 11 22 21 10 12 10 13 2"/>
      </svg>
      <span>汇聚精品资源，助力个人成长</span>
    </div>

    <!-- 资源列表 -->
    <div class="resource-grid">
      <div v-for="item in resourceList" :key="item.id" class="resource-card" @click="goDetail(item.id)">
        <div class="card-image">
          <img v-if="item.mainImage" :src="item.mainImage" alt="">
          <div v-else class="img-placeholder"></div>
        </div>
        <div class="card-info">
          <div class="card-category">
            <span class="category-tag"></span>
            {{ getCategoryName(item.categoryId) }}
          </div>
          <div class="card-title">{{ item.title }}</div>
          <div class="card-time" v-if="item.showTime">展示时间：{{ item.showTime }}</div>
        </div>
      </div>
    </div>

    <!-- 加载更多 -->
    <div class="load-more" v-if="loading">加载中...</div>
    <div class="load-more" v-else-if="!hasMore">没有更多了</div>

    <!-- 侧边栏分类 -->
    <div class="sidebar-mask" v-if="showSidebar" @click="showSidebar = false">
      <div class="sidebar" @click.stop>
        <div class="sidebar-title">资源分类</div>
        <div class="sidebar-list">
          <div class="sidebar-item" :class="{ active: selectedCategory === null }" @click="selectCategory(null)">
            全部分类
          </div>
          <div v-for="cat in categoryList" :key="cat.id" class="sidebar-item" :class="{ active: selectedCategory === cat.id }" @click="selectCategory(cat.id)">
            {{ cat.categoryName }}
          </div>
        </div>
      </div>
    </div>

    <!-- 底部导航 -->
    <TabBar />
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, computed } from 'vue'
import { useRouter } from 'vue-router'
import TabBar from '@/components/TabBar.vue'
import { getResourceList, getCategoryList, getSystemConfig } from '@/api/resource'

const router = useRouter()
const currentBanner = ref(0)
const banners = ref([1, 2, 3])
const bannerImages = ref([])
const bannerWrapper = ref(null)
const resourceList = ref([])
const categoryList = ref([])
const showSidebar = ref(false)
const selectedCategory = ref(null)
const loading = ref(false)
const hasMore = ref(true)
const pageNum = ref(1)
const pageSize = 10

const fetchResources = async () => {
  if (loading.value || !hasMore.value) return
  loading.value = true
  try {
    const res = await getResourceList({
      pageNum: pageNum.value,
      pageSize,
      categoryId: selectedCategory.value
    })
    const list = res.data.list || []
    if (pageNum.value === 1) {
      resourceList.value = list
    } else {
      resourceList.value.push(...list)
    }
    hasMore.value = list.length === pageSize
  } catch (e) {}
  loading.value = false
}

const fetchCategories = async () => {
  try {
    const res = await getCategoryList()
    categoryList.value = res.data
  } catch (e) {}
}

const selectCategory = (id) => {
  selectedCategory.value = id
  pageNum.value = 1
  hasMore.value = true
  resourceList.value = []
  showSidebar.value = false
  fetchResources()
}

const getCategoryName = (id) => {
  const cat = categoryList.value.find(c => c.id === id)
  return cat ? cat.categoryName : '分类名称'
}

const goDetail = (id) => {
  router.push(`/resource/${id}`)
}

const hasBanner = computed(() => banners.value.length > 0 && typeof banners.value[0] === 'string')

// Banner手动滑动
const touchStartX = ref(0)
const touchCurrentX = ref(0)
const isTouching = ref(false)
const wrapperWidth = ref(0)

const bannerStyle = computed(() => {
  const base = -currentBanner.value * 100
  if (!isTouching.value || wrapperWidth.value === 0) {
    return { transform: `translateX(${base}%)`, transition: 'transform 0.5s ease' }
  }
  const offsetPercent = ((touchCurrentX.value - touchStartX.value) / wrapperWidth.value) * 100
  return { transform: `translateX(calc(${base}% + ${offsetPercent}%))`, transition: 'none' }
})

const onTouchStart = (e) => {
  if (banners.value.length <= 1) return
  isTouching.value = true
  touchStartX.value = e.touches[0].clientX
  touchCurrentX.value = e.touches[0].clientX
  wrapperWidth.value = bannerWrapper.value?.offsetWidth || 0
  stopBanner()
}

const onTouchMove = (e) => {
  if (!isTouching.value) return
  touchCurrentX.value = e.touches[0].clientX
}

const onTouchEnd = () => {
  if (!isTouching.value) return
  isTouching.value = false
  const diff = touchCurrentX.value - touchStartX.value
  const threshold = wrapperWidth.value * 0.2
  if (diff < -threshold && currentBanner.value < banners.value.length - 1) {
    currentBanner.value++
  } else if (diff > threshold && currentBanner.value > 0) {
    currentBanner.value--
  }
  startBanner()
}

const stopBanner = () => {
  if (bannerTimer) {
    clearInterval(bannerTimer)
    bannerTimer = null
  }
}

const fetchBannerConfig = async () => {
  try {
    const res = await getSystemConfig()
    if (res.data?.banner) {
      try {
        const list = JSON.parse(res.data.banner)
        if (list.length > 0) {
          bannerImages.value = list
          banners.value = list
          return
        }
      } catch (e) {}
    }
    banners.value = []
    bannerImages.value = []
  } catch (e) {}
}

// 上拉加载更多
const onScroll = () => {
  const scrollTop = window.scrollY || document.documentElement.scrollTop
  const scrollHeight = document.documentElement.scrollHeight
  const clientHeight = window.innerHeight
  if (scrollTop + clientHeight >= scrollHeight - 50) {
    if (!loading.value && hasMore.value) {
      pageNum.value++
      fetchResources()
    }
  }
}

// Banner自动轮播
let bannerTimer = null
const startBanner = () => {
  stopBanner()
  if (banners.value.length <= 1) return
  bannerTimer = setInterval(() => {
    currentBanner.value = (currentBanner.value + 1) % banners.value.length
  }, 3000)
}

onMounted(() => {
  fetchResources()
  fetchCategories()
  fetchBannerConfig()
  startBanner()
  window.addEventListener('scroll', onScroll)
})

onBeforeUnmount(() => {
  stopBanner()
  window.removeEventListener('scroll', onScroll)
})
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  padding-bottom: 60px;
  background: linear-gradient(180deg, #f8f9fc 0%, #f0f2f8 100%);
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 15px;
  background: linear-gradient(135deg, #1a2332 0%, #2d3a4f 100%);
  position: sticky;
  top: 0;
  z-index: 100;
  box-shadow: 0 2px 12px rgba(0,0,0,0.1);
}

.menu-btn, .search-btn {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  border-radius: 8px;
  transition: background 0.3s;
}

.menu-btn:active, .search-btn:active {
  background: rgba(255,255,255,0.1);
}

.logo {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 20px;
  font-weight: 800;
  color: #fff;
  letter-spacing: 2px;
}

.logo svg {
  opacity: 0.9;
}

/* 资源共享标语 */
.slogan-bar {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 8px;
  background: linear-gradient(90deg, #fff8e1 0%, #fff3e0 100%);
  font-size: 12px;
  color: #8b6914;
  letter-spacing: 1px;
}

.banner-wrapper {
  overflow: hidden;
  position: relative;
  margin: 12px;
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0,0,0,0.08);
}

.banner {
  display: flex;
  transition: transform 0.5s ease;
}

.banner-item {
  min-width: 100%;
}

.banner-img {
  width: 100%;
  height: 160px;
  object-fit: cover;
  display: block;
}

.banner-placeholder {
  height: 160px;
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  color: #333;
}

.banner-dots {
  position: absolute;
  bottom: 10px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 6px;
}

.dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: rgba(255,255,255,0.5);
  transition: all 0.3s;
}

.dot.active {
  background: #ff9900;
  width: 16px;
  border-radius: 3px;
}

.resource-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  padding: 0 12px;
  margin-top:5px;
}

.resource-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  transition: transform 0.2s, box-shadow 0.2s;
}

.resource-card:active {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(0,0,0,0.1);
}

.card-image {
  width: 100%;
  height: 120px;
  background: linear-gradient(135deg, #e8e8e8 0%, #f0f0f0 100%);
  position: relative;
}

.card-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.img-placeholder {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #e8e8e8 0%, #f0f0f0 100%);
}

.card-info {
  padding: 10px;
}

.card-category {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 11px;
  color: #888;
  margin-bottom: 5px;
}

.category-tag {
  width: 3px;
  height: 12px;
  background: linear-gradient(180deg, #ff9900 0%, #ff6b6b 100%);
  border-radius: 2px;
}

.card-title {
  font-size: 13px;
  color: #333;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  font-weight: 500;
}

.card-time {
  font-size: 11px;
  color: #bbb;
  margin-top: 5px;
}

.load-more {
  text-align: center;
  padding: 20px;
  color: #aaa;
  font-size: 13px;
}

.sidebar-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0,0,0,0.5);
  z-index: 200;
}

.sidebar {
  position: absolute;
  top: 0;
  left: 0;
  width: 70%;
  max-width: 280px;
  height: 100%;
  background: linear-gradient(180deg, #1a2332 0%, #2d3a4f 100%);
  padding: 24px 16px;
}

.sidebar-title {
  font-size: 18px;
  font-weight: 800;
  margin-bottom: 24px;
  text-align: center;
  color: #fff;
  letter-spacing: 2px;
}

.sidebar-item {
  padding: 14px 12px;
  font-size: 15px;
  color: rgba(255,255,255,0.75);
  border-bottom: 1px solid rgba(255,255,255,0.08);
  cursor: pointer;
  transition: color 0.3s;
  display: flex;
  align-items: center;
  gap: 8px;
}

.sidebar-item.active {
  color: #ff9900;
  font-weight: 700;
}

/* 响应式布局 */
@media (min-width: 768px) {
  .resource-grid {
    grid-template-columns: repeat(3, 1fr);
    max-width: 900px;
    margin: 0 auto;
  }
  .banner-wrapper {
    max-width: 900px;
    margin: 12px auto;
  }
}

@media (min-width: 1024px) {
  .resource-grid {
    grid-template-columns: repeat(4, 1fr);
    max-width: 1200px;
  }
  .banner-wrapper {
    max-width: 1200px;
  }
  .banner-img,
  .banner-placeholder {
    height: 240px;
  }
}
</style>
