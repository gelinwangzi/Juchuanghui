<template>
  <div class="detail-page">
    <!-- 顶部导航 -->
    <header class="detail-header">
      <div class="back-btn" @click="goBack">
        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="2">
          <polyline points="15 18 9 12 15 6"/>
        </svg>
      </div>
      <div class="header-title">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#ff9900" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
          <polyline points="14 2 14 8 20 8"/>
        </svg>
        <span>资源详情</span>
      </div>
      <div class="search-btn" @click="$router.push('/search')">
        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="2">
          <circle cx="11" cy="11" r="8"/>
          <line x1="21" y1="21" x2="16.65" y2="16.65"/>
        </svg>
      </div>
    </header>

    <!-- 资源主图 -->
    <div class="main-image">
      <img v-if="resource.mainImage" :src="resource.mainImage" alt="">
      <div v-else class="img-placeholder">
        <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="#ccc" stroke-width="1.5">
          <rect x="3" y="3" width="18" height="18" rx="2" ry="2"/>
          <circle cx="8.5" cy="8.5" r="1.5"/>
          <polyline points="21 15 16 10 5 21"/>
        </svg>
        <span>资源主图</span>
      </div>
    </div>

    <!-- 资源信息 -->
    <div class="resource-info">
      <div class="category-line">
        <span class="category-tag"></span>
        <span class="category-name">{{ categoryName }}</span>
      </div>
      <h2 class="resource-title">{{ resource.title }}</h2>
      <div class="show-time" v-if="resource.showTime">
        <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="#bbb" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <circle cx="12" cy="12" r="10"/>
          <polyline points="12 6 12 12 16 14"/>
        </svg>
        <span>展示时间：{{ resource.showTime }}</span>
      </div>
    </div>

    <!-- 资源描述 -->
    <div class="description-box">
      <div class="desc-header">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#ff9900" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <line x1="8" y1="6" x2="21" y2="6"/>
          <line x1="8" y1="12" x2="21" y2="12"/>
          <line x1="8" y1="18" x2="21" y2="18"/>
          <line x1="3" y1="6" x2="3.01" y2="6"/>
          <line x1="3" y1="12" x2="3.01" y2="12"/>
          <line x1="3" y1="18" x2="3.01" y2="18"/>
        </svg>
        <span>资源介绍</span>
      </div>
      <div class="desc-content" ref="descRef" v-html="resource.description || '资源描述，纯文本，后台配置'"></div>
    </div>

    <!-- 底部按钮 -->
    <div class="bottom-btn-wrapper">
      <button class="action-btn" @click="handleAction">
        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/>
          <polyline points="7 10 12 15 17 10"/>
          <line x1="12" y1="15" x2="12" y2="3"/>
        </svg>
        <span>{{ btnText }}</span>
      </button>
    </div>

    <!-- 会员弹窗 -->
    <div class="modal-mask" v-if="showModal" @click="showModal = false">
      <div class="modal-content" @click.stop>
        <div class="modal-icon">
          <svg width="40" height="40" viewBox="0 0 24 24" fill="none" stroke="#ff9900" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
            <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/>
          </svg>
        </div>
        <h3>成为会员</h3>
        <p>当前为注册用户，成为会员解锁全站资源！</p>
        <div class="modal-contact">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#07c160" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>
          </svg>
          <span>官方微信号：{{ contactInfo }}</span>
        </div>
        <button class="copy-btn" @click="copyWechat">复制并添加客服</button>
        <button class="go-member-btn" @click="goMember">去会员页查看详情</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store'
import { getResourceDetail, getCategoryList, getSystemConfig } from '@/api/resource'
import { visitResource, downloadResource } from '@/api/user'
import { showToast } from '@/utils/toast'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const resource = ref({})
const categoryName = ref('')
const showModal = ref(false)
const contactInfo = ref('')
const descRef = ref(null)

const previewImage = (src) => {
  const img = new Image()
  img.src = src
  img.style.maxWidth = '100%'
  img.style.maxHeight = '100%'
  const mask = document.createElement('div')
  mask.style.cssText = 'position:fixed;top:0;left:0;right:0;bottom:0;background:rgba(0,0,0,0.8);display:flex;align-items:center;justify-content:center;z-index:1000;'
  mask.appendChild(img)
  mask.addEventListener('click', () => document.body.removeChild(mask))
  document.body.appendChild(mask)
}

const btnText = computed(() => {
  if (!userStore.isLogin) return '立即登录，获取资源'
  if (!userStore.isMember) return '成为会员，立刻解锁全站海量资源'
  return '立即下载'
})

const handleAction = async () => {
  if (!userStore.isLogin) {
    router.push(`/login?redirect=${encodeURIComponent(route.fullPath)}`)
    return
  }
  try {
    const res = await downloadResource(resource.value.id)
    if (res.data) {
      window.open(res.data, '_blank')
    }
  } catch (e) {
    showModal.value = true
  }
}

const goBack = () => {
  if (window.history.length > 1) {
    router.back()
  } else {
    router.push('/home')
  }
}

const goMember = () => {
  showModal.value = false
  router.push(`/member?redirect=${encodeURIComponent(route.fullPath)}`)
}

const copyWechat = () => {
  navigator.clipboard.writeText(contactInfo.value).then(() => {
    // 尝试唤起微信App
    window.location.href = 'weixin://'
    setTimeout(() => {
      showToast('微信号已复制，正在前往微信...')
    }, 300)
  }).catch(() => {
    showToast('微信号：' + contactInfo.value)
  })
}

onMounted(async () => {
  try {
    const id = route.params.id
    const [resDetail, resCategory, resConfig] = await Promise.all([
      getResourceDetail(id),
      getCategoryList(),
      getSystemConfig()
    ])
    resource.value = resDetail.data
    const cats = resCategory.data
    const cat = cats.find(c => c.id === resource.value.categoryId)
    categoryName.value = cat ? cat.categoryName : '分类名称'
    contactInfo.value = resConfig.data?.contact_info || '123456'
    // 记录访问
    visitResource(id).catch(() => {})
    // 富文本图片点击预览
    setTimeout(() => {
      if (descRef.value) {
        descRef.value.addEventListener('click', (e) => {
          if (e.target.tagName === 'IMG') {
            previewImage(e.target.src)
          }
        })
      }
    }, 0)
  } catch (e) {}
})
</script>

<style scoped>
.detail-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #f8f9fc 0%, #f0f2f8 100%);
  padding-bottom: 80px;
}

.detail-header {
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

.back-btn, .search-btn {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  border-radius: 8px;
  transition: background 0.3s;
}

.back-btn:active, .search-btn:active {
  background: rgba(255,255,255,0.1);
}

.header-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 16px;
  color: #fff;
  font-weight: 500;
}

.main-image {
  margin: 12px;
  border-radius: 12px;
  overflow: hidden;
  height: 200px;
  background: linear-gradient(135deg, #e8e8e8 0%, #f0f0f0 100%);
  box-shadow: 0 4px 16px rgba(0,0,0,0.08);
}

.main-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.img-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  font-size: 14px;
  color: #aaa;
}

.resource-info {
  padding: 12px 15px;
}

.category-line {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-bottom: 8px;
}

.category-tag {
  width: 3px;
  height: 14px;
  background: linear-gradient(180deg, #ff9900 0%, #ff6b6b 100%);
  border-radius: 2px;
}

.category-name {
  font-size: 12px;
  color: #888;
}

.resource-title {
  font-size: 16px;
  color: #333;
  font-weight: 600;
  line-height: 1.4;
}

.show-time {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #aaa;
  margin-top: 8px;
}

/* 富文本内容样式，与管理端 wangEditor 保持一致 */
.desc-content p {
  margin: 10px 0;
  line-height: 1.5;
}

.desc-content img {
  max-width: 100%;
  height: auto;
  display: block;
  margin: 10px auto;
  border-radius: 4px;
}

.desc-content video {
  max-width: 100%;
  height: auto;
  display: block;
  margin: 10px auto;
  border-radius: 4px;
}

.desc-content table {
  border-collapse: collapse;
  width: 100%;
  margin: 10px 0;
}

.desc-content td,
.desc-content th {
  border: 1px solid #ddd;
  padding: 8px;
  text-align: left;
}

.desc-content blockquote {
  border-left: 4px solid #ccc;
  padding: 10px 15px;
  margin: 10px 0;
  color: #666;
  background: #f9f9f9;
  border-radius: 0 4px 4px 0;
}

.desc-content pre {
  background: #f5f5f5;
  padding: 10px;
  border-radius: 4px;
  overflow-x: auto;
  margin: 10px 0;
}

.desc-content ul,
.desc-content ol {
  padding-left: 20px;
  margin: 10px 0;
}

.desc-content h1,
.desc-content h2,
.desc-content h3,
.desc-content h4,
.desc-content h5 {
  margin: 15px 0 10px;
  font-weight: bold;
  color: #333;
}

.desc-content a {
  color: #1890ff;
  text-decoration: underline;
}

.description-box {
  margin: 0 12px;
  background: #fff;
  border-radius: 12px;
  min-height: 200px;
  padding: 16px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
}

.desc-header {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 12px;
  padding-bottom: 10px;
  border-bottom: 1px solid #f0f0f0;
  font-size: 14px;
  color: #666;
  font-weight: 500;
}

.desc-content {
  font-size: 14px;
  color: #333;
  line-height: 1.6;
  text-align: left;
}

.bottom-btn-wrapper {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 10px 15px;
  background: rgba(255,255,255,0.95);
  backdrop-filter: blur(8px);
  border-top: 1px solid rgba(0,0,0,0.05);
}

.action-btn {
  width: 100%;
  height: 46px;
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

.action-btn:active {
  transform: translateY(1px);
}

/* 弹窗 */
.modal-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0,0,0,0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 300;
}

.modal-content {
  background: #fff;
  border-radius: 16px;
  padding: 28px 24px;
  width: 80%;
  max-width: 320px;
  text-align: center;
  box-shadow: 0 20px 60px rgba(0,0,0,0.3);
}

.modal-icon {
  width: 56px;
  height: 56px;
  margin: 0 auto 12px;
  background: linear-gradient(135deg, #fff8e1 0%, #ffecb3 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.modal-content h3 {
  font-size: 20px;
  margin-bottom: 10px;
  color: #333;
  font-weight: 700;
}

.modal-content p {
  font-size: 13px;
  color: #999;
  margin-bottom: 6px;
  line-height: 1.5;
}

.modal-contact {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
  margin: 12px 0;
  padding: 10px;
  background: #f6ffed;
  border-radius: 8px;
  font-size: 13px;
  color: #07c160;
}

.go-member-btn {
  margin-top: 16px;
  width: 100%;
  height: 44px;
  background: linear-gradient(135deg, #07c160 0%, #00b050 100%);
  color: #fff;
  border: none;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  box-shadow: 0 4px 14px rgba(7, 193, 96, 0.3);
}

.copy-btn {
  margin-top: 10px;
  background: none;
  border: none;
  color: #00c853;
  font-size: 14px;
  cursor: pointer;
  font-weight: 500;
}
</style>
