<template>
  <div class="category-list">
    <div class="page-header">
      <h2>资源分类管理</h2>
    </div>
    
    <div class="query-form">
      <div class="form-row">
        <div class="form-item">
          <label>资源名称</label>
          <input type="text" v-model="query.categoryName" placeholder="请输入分类名称" @keyup.enter="fetchList" />
        </div>
        <div class="form-item">
          <label>创建时间</label>
          <div class="date-range">
            <input type="date" v-model="query.startDate" />
            <span>~</span>
            <input type="date" v-model="query.endDate" />
          </div>
        </div>
      </div>
      <div class="form-actions">
        <button class="btn-primary" @click="fetchList">🔍 查询</button>
        <button class="btn-default" @click="resetQuery">↻ 重置</button>
      </div>
      <div class="extra-actions">
        <button class="btn-success" @click="showAddModal">+ 新建</button>
      </div>
    </div>

    <div class="data-table">
      <table>
        <thead>
          <tr>
            <th>序号</th>
            <th>分类标签名称</th>
            <th>包含资源数</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="(item, index) in list" :key="item.id">
            <td>{{ (query.pageNum - 1) * query.pageSize + index + 1 }}</td>
            <td>{{ item.categoryName }}</td>
            <td>{{ item.resourceCount || 0 }}</td>
            <td>
              <span class="action-link view" @click="showEdit(item)">修改名称</span>
              <span class="action-link delete" @click="handleDelete(item.id)">删除</span>
            </td>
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

    <!-- 弹窗 -->
    <div class="modal-mask" v-if="showModal">
      <div class="modal-content" @click.stop>
        <h3>{{ isEdit ? '修改分类' : '新建分类' }}</h3>
        <div class="modal-form">
          <div class="form-item">
            <label>分类名称 *</label>
            <input type="text" v-model="formData.categoryName" placeholder="请输入分类名称" />
          </div>
          <div class="form-item">
            <label>排序</label>
            <input type="number" v-model="formData.sort" placeholder="排序号" />
          </div>
        </div>
        <div class="modal-actions">
          <button class="btn-default" @click="showModal = false">取消</button>
          <button class="btn-primary" @click="handleSubmit">确定</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { getCategoryPage, addCategory, updateCategory, deleteCategory, updateCategoryName } from '@/api/admin'
import { showToast } from '@/utils/toast'

const list = ref([])
const total = ref(0)
const showModal = ref(false)
const isEdit = ref(false)

const query = ref({
  pageNum: 1,
  pageSize: 10,
  categoryName: '',
  startDate: '',
  endDate: ''
})

const formData = ref({
  id: null,
  categoryName: '',
  sort: 0
})

const hasMore = computed(() => query.value.pageNum * query.value.pageSize < total.value)

const fetchList = async () => {
  try {
    const params = { ...query.value }
    if (!params.categoryName) delete params.categoryName
    if (!params.startDate) delete params.startDate
    if (!params.endDate) delete params.endDate
    const res = await getCategoryPage(params)
    list.value = res.data.list
    total.value = res.data.total
  } catch (e) {}
}

const resetQuery = () => {
  query.value = { pageNum: 1, pageSize: 10, categoryName: '', startDate: '', endDate: '' }
  fetchList()
}

const prevPage = () => { if (query.value.pageNum > 1) { query.value.pageNum--; fetchList() } }
const nextPage = () => { if (hasMore.value) { query.value.pageNum++; fetchList() } }

const showAddModal = () => {
  isEdit.value = false
  formData.value = { id: null, categoryName: '', sort: 0 }
  showModal.value = true
}

const showEdit = (item) => {
  isEdit.value = true
  formData.value = { ...item }
  showModal.value = true
}

const handleDelete = async (id) => {
  if (!confirm('确定要删除该分类吗？')) return
  try {
    await deleteCategory(id)
    showToast('操作成功')
    fetchList()
  } catch (e) {}
}

const handleSubmit = async () => {
  try {
    if (isEdit.value) {
      await updateCategoryName({ id: formData.value.id, categoryName: formData.value.categoryName })
    } else {
      await addCategory(formData.value)
    }
    showToast('操作成功')
    showModal.value = false
    fetchList()
  } catch (e) {
    showToast(e.message || '操作失败')
  }
}

onMounted(() => {
  fetchList()
})
</script>

<style scoped>
.category-list {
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

.form-item input, .form-item select {
  height: 36px;
  padding: 0 10px;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  font-size: 13px;
  outline: none;
  min-width: 160px;
}

.date-range {
  display: flex;
  align-items: center;
  gap: 5px;
}

.date-range span {
  color: #999;
}

.form-actions {
  display: flex;
  gap: 10px;
  margin-bottom: 0;
}

.extra-actions {
  display: flex;
  gap: 10px;
  width: 100%;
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

.btn-success {
  background: #52c41a;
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

.action-link {
  cursor: pointer;
  margin-right: 10px;
}

.action-link.view {
  color: #1890ff;
}

.action-link.delete {
  color: #ff4d4f;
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

.modal-mask {
  position: fixed;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  width: 400px;
  max-width: 90vw;
  max-height: 80vh;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.modal-form {
  overflow-y: auto;
  flex: 1;
  padding-right: 4px;
}

.modal-actions {
  flex-shrink: 0;
  margin-top: 0;
  padding-top: 15px;
  border-top: 1px solid #f0f0f0;
}

.modal-content h3 {
  margin-bottom: 20px;
  font-size: 18px;
}

.modal-form .form-item {
  margin-bottom: 15px;
}

.modal-form .form-item input,
.modal-form .form-item select {
  width: 100%;
}

.modal-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
}
</style>
