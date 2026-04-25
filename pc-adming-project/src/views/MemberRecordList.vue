<template>
  <div class="member-record-list">
    <div class="page-header">
      <h2>会员开通记录</h2>
    </div>

    <div class="query-form">
      <div class="form-row">
        <div class="form-item">
          <label>搜索</label>
          <input type="text" v-model="query.searchKey" placeholder="请输入手机号/订单号" @keyup.enter="fetchList" />
        </div>
      </div>
      <div class="form-actions">
        <button class="btn-primary" @click="fetchList">🔍 查询</button>
        <button class="btn-default" @click="resetQuery">↻ 重置</button>
      </div>
    </div>

    <div class="data-table">
      <table>
        <thead>
          <tr>
            <th>序号</th>
            <th>用户ID</th>
            <th>用户手机号</th>
            <th>订单号</th>
            <th>开通金额</th>
            <th>备注</th>
            <th>开通时间</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="(item, index) in list" :key="item.id">
            <td>{{ (query.pageNum - 1) * query.pageSize + index + 1 }}</td>
            <td>{{ item.userId }}</td>
            <td>{{ item.userPhone || '-' }}</td>
            <td>{{ item.orderNo }}</td>
            <td>{{ item.amount }} 元</td>
            <td>{{ item.remark || '-' }}</td>
            <td>{{ formatDateTime(item.createTime) }}</td>
          </tr>
          <tr v-if="list.length === 0">
            <td colspan="7" class="empty-text">暂无数据</td>
          </tr>
        </tbody>
      </table>
    </div>

    <div class="pagination">
      <span>共 {{ total }} 条</span>
      <div class="page-btns">
        <button @click="prevPage" :disabled="query.pageNum <= 1">&lt;</button>
        <span class="current-page">{{ query.pageNum }}</span>
        <button @click="nextPage" :disabled="!hasMore">&gt;</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { getMemberRecordPage } from '@/api/admin'
import { formatDateTime } from '@/utils/format'

const list = ref([])
const total = ref(0)

const query = ref({
  pageNum: 1,
  pageSize: 10,
  searchKey: ''
})

const hasMore = computed(() => query.value.pageNum * query.value.pageSize < total.value)

const fetchList = async () => {
  try {
    const params = { ...query.value }
    if (!params.searchKey) delete params.searchKey
    const res = await getMemberRecordPage(params)
    list.value = res.data.list
    total.value = res.data.total
  } catch (e) {}
}

const resetQuery = () => {
  query.value = { pageNum: 1, pageSize: 10, searchKey: '' }
  fetchList()
}

const prevPage = () => { if (query.value.pageNum > 1) { query.value.pageNum--; fetchList() } }
const nextPage = () => { if (hasMore.value) { query.value.pageNum++; fetchList() } }

onMounted(() => {
  fetchList()
})
</script>

<style scoped>
.member-record-list {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  font-size: 18px;
  color: #333;
}

.query-form {
  margin-bottom: 20px;
  padding: 20px;
  background: #fafafa;
  border-radius: 8px;
  display: flex;
  flex-wrap: wrap;
  align-items: flex-end;
  justify-content: space-between;
  gap: 15px;
}

.form-row {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
  margin-bottom: 0;
  flex: 1;
}

.form-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.form-item label {
  font-size: 13px;
  color: #666;
}

.form-item input {
  height: 36px;
  padding: 0 10px;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  font-size: 13px;
  outline: none;
  min-width: 200px;
}

.form-actions {
  display: flex;
  gap: 10px;
}

.btn-primary {
  background: #1890ff;
  color: #fff;
  border: none;
  border-radius: 4px;
  padding: 8px 16px;
  font-size: 13px;
  cursor: pointer;
}

.btn-default {
  background: #fff;
  color: #666;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  padding: 8px 16px;
  font-size: 13px;
  cursor: pointer;
}

.data-table {
  overflow-x: auto;
}

table {
  width: 100%;
  border-collapse: collapse;
}

th, td {
  padding: 12px 16px;
  text-align: left;
  font-size: 13px;
  border-bottom: 1px solid #f0f0f0;
}

th {
  background: #fafafa;
  color: #666;
  font-weight: 500;
}

.empty-text {
  text-align: center;
  color: #999;
  padding: 40px;
}

.pagination {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 20px;
  font-size: 13px;
  color: #666;
}

.page-btns {
  display: flex;
  align-items: center;
  gap: 8px;
}

.page-btns button {
  width: 32px;
  height: 32px;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  background: #fff;
  cursor: pointer;
}

.page-btns button:disabled {
  cursor: not-allowed;
  opacity: 0.5;
}

.current-page {
  padding: 0 10px;
  background: #1890ff;
  color: #fff;
  border-radius: 4px;
  line-height: 32px;
}
</style>
