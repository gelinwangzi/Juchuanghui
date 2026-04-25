<template>
  <div class="search-page">
    <div class="search-header">
      <div class="back-btn" @click="$router.back()">
        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="2">
          <polyline points="15 18 9 12 15 6"/>
        </svg>
      </div>
      <div class="search-input-wrapper">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#aaa" stroke-width="2">
          <circle cx="11" cy="11" r="8"/>
          <line x1="21" y1="21" x2="16.65" y2="16.65"/>
        </svg>
        <input 
          type="text" 
          v-model="keyword" 
          placeholder="搜索海量精品资源..." 
          @keyup.enter="handleSearch"
        />
      </div>
      <button class="search-btn" @click="handleSearch">搜索</button>
    </div>

    <!-- 搜索提示 -->
    <div class="search-tips" v-if="!searched">
      <div class="tip-icon">
        <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="#ddd" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
          <circle cx="11" cy="11" r="8"/>
          <line x1="21" y1="21" x2="16.65" y2="16.65"/>
        </svg>
      </div>
      <p class="tip-text">输入关键词，发现优质资源</p>
      <p class="tip-sub">创业课程 · 技能教程 · 行业报告 · 工具模板</p>
    </div>

    <!-- 搜索结果 -->
    <div class="result-list" v-if="resultList.length > 0">
      <div class="result-count">找到 {{ resultList.length }} 个相关资源</div>
      <div v-for="item in resultList" :key="item.id" class="result-item" @click="goDetail(item.id)">
        <div class="result-img">
          <img v-if="item.mainImage" :src="item.mainImage" alt="">
          <div v-else class="img-placeholder">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="#ccc" stroke-width="1.5">
              <rect x="3" y="3" width="18" height="18" rx="2" ry="2"/>
              <circle cx="8.5" cy="8.5" r="1.5"/>
              <polyline points="21 15 16 10 5 21"/>
            </svg>
          </div>
        </div>
        <div class="result-info">
          <div class="result-title">{{ item.title }}</div>
        </div>
      </div>
    </div>

    <div class="empty" v-else-if="searched">
      <div class="empty-icon">
        <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="#ddd" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
          <circle cx="11" cy="11" r="8"/>
          <line x1="21" y1="21" x2="16.65" y2="16.65"/>
        </svg>
      </div>
      <p>暂无搜索结果</p>
      <p class="empty-sub">换个关键词试试吧</p>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { getResourceList } from '@/api/resource'

const router = useRouter()
const keyword = ref('')
const resultList = ref([])
const searched = ref(false)

const handleSearch = async () => {
  if (!keyword.value.trim()) return
  searched.value = true
  try {
    const res = await getResourceList({ pageNum: 1, pageSize: 50, keyword: keyword.value })
    resultList.value = res.data.list
  } catch (e) {}
}

const goDetail = (id) => {
  router.push(`/resource/${id}`)
}
</script>

<style scoped>
.search-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #f8f9fc 0%, #f0f2f8 100%);
}

.search-header {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 15px;
  background: linear-gradient(135deg, #1a2332 0%, #2d3a4f 100%);
}

.back-btn {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  border-radius: 8px;
  transition: background 0.3s;
}

.back-btn:active {
  background: rgba(255,255,255,0.1);
}

.search-input-wrapper {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 8px;
  background: rgba(255,255,255,0.12);
  border-radius: 10px;
  padding: 0 12px;
  height: 40px;
}

.search-input-wrapper input {
  flex: 1;
  border: none;
  background: transparent;
  font-size: 14px;
  outline: none;
  color: #fff;
}

.search-input-wrapper input::placeholder {
  color: rgba(255,255,255,0.5);
}

.search-btn {
  background: linear-gradient(135deg, #ff9900 0%, #ff6b6b 100%);
  color: #fff;
  border: none;
  border-radius: 8px;
  padding: 8px 16px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: opacity 0.3s;
}

.search-btn:active {
  opacity: 0.85;
}

/* 搜索提示 */
.search-tips {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 20px;
}

.tip-icon {
  margin-bottom: 16px;
}

.tip-text {
  font-size: 16px;
  color: #888;
  margin-bottom: 8px;
}

.tip-sub {
  font-size: 13px;
  color: #bbb;
}

/* 搜索结果 */
.result-list {
  padding: 12px;
}

.result-count {
  font-size: 13px;
  color: #888;
  margin-bottom: 12px;
  padding-left: 4px;
}

.result-item {
  display: flex;
  gap: 12px;
  background: #fff;
  border-radius: 12px;
  padding: 12px;
  margin-bottom: 12px;
  cursor: pointer;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  transition: transform 0.2s, box-shadow 0.2s;
}

.result-item:active {
  transform: translateY(-1px);
  box-shadow: 0 4px 14px rgba(0,0,0,0.1);
}

.result-img {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  background: linear-gradient(135deg, #e8e8e8 0%, #f0f0f0 100%);
  overflow: hidden;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.result-img img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.img-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
}

.result-info {
  flex: 1;
  display: flex;
  align-items: center;
}

.result-title {
  font-size: 14px;
  color: #333;
  font-weight: 500;
  line-height: 1.4;
}

/* 空状态 */
.empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 20px;
}

.empty-icon {
  margin-bottom: 16px;
}

.empty p {
  font-size: 15px;
  color: #888;
  margin-bottom: 4px;
}

.empty-sub {
  font-size: 13px;
  color: #bbb;
}
</style>
