<template>
  <div class="dashboard">
    <h2>工作台</h2>
    <div class="stats-cards">
      <div class="stat-card">
        <div class="stat-title">总资源数</div>
        <div class="stat-value">{{ stats.resourceCount }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-title">上架资源</div>
        <div class="stat-value">{{ stats.publishedCount }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-title">注册用户</div>
        <div class="stat-value">{{ stats.userCount }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-title">付费会员</div>
        <div class="stat-value">{{ stats.memberCount }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-title">资源分类</div>
        <div class="stat-value">{{ stats.categoryCount }}</div>
      </div>
    </div>

    <div class="charts-section">
      <div class="chart-card">
        <div class="chart-title">每日注册用户</div>
        <div ref="registerChart" class="chart-container"></div>
      </div>
      <div class="chart-card">
        <div class="chart-title">每日开通会员</div>
        <div ref="memberChart" class="chart-container"></div>
      </div>
      <div class="chart-card">
        <div class="chart-title">每日访问量</div>
        <div ref="visitChart" class="chart-container"></div>
      </div>
      <div class="chart-card">
        <div class="chart-title">每日下载量</div>
        <div ref="downloadChart" class="chart-container"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import * as echarts from 'echarts'
import request from '@/api/request'
import { getDailyStats } from '@/api/admin'

const stats = ref({ resourceCount: 0, userCount: 0, memberCount: 0, categoryCount: 0, publishedCount: 0 })
const registerChart = ref(null)
const memberChart = ref(null)
const visitChart = ref(null)
const downloadChart = ref(null)

const initChart = (el, title, color, dates, data) => {
  if (!el) return
  const chart = echarts.init(el)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: dates, boundaryGap: false },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{
      name: title,
      type: 'line',
      smooth: true,
      data: data,
      areaStyle: { color: color + '33' },
      lineStyle: { color: color },
      itemStyle: { color: color }
    }]
  })
  return chart
}

onMounted(async () => {
  try {
    const res = await request.get('/admin/dashboard')
    Object.assign(stats.value, res.data)
  } catch (e) {
    console.error('获取统计数据失败', e)
  }

  try {
    const res = await getDailyStats()
    const data = res.data
    const dates = data.dates || []
    initChart(registerChart.value, '注册用户', '#1890ff', dates, data.registerCounts)
    initChart(memberChart.value, '开通会员', '#52c41a', dates, data.memberCounts)
    initChart(visitChart.value, '访问量', '#faad14', dates, data.visitCounts)
    initChart(downloadChart.value, '下载量', '#722ed1', dates, data.downloadCounts)
  } catch (e) {
    console.error('获取每日统计失败', e)
  }
})
</script>

<style scoped>
.dashboard h2 {
  margin-bottom: 20px;
  color: #333;
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 20px;
  margin-bottom: 20px;
}

.stat-card {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.stat-title {
  font-size: 14px;
  color: #999;
  margin-bottom: 12px;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #333;
}

.charts-section {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.chart-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.chart-title {
  font-size: 16px;
  color: #333;
  margin-bottom: 15px;
  font-weight: 500;
}

.chart-container {
  width: 100%;
  height: 300px;
}

@media (max-width: 1200px) {
  .stats-cards {
    grid-template-columns: repeat(2, 1fr);
  }
  .charts-section {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .stats-cards {
    grid-template-columns: 1fr;
  }
}
</style>
