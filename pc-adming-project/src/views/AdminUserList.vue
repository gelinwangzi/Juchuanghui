<template>
  <div class="admin-user-list">
    <div class="page-header">
      <h2>系统用户管理</h2>
    </div>

    <div class="query-form">
      <div class="form-row">
        <div class="form-item">
          <label>搜索</label>
          <input type="text" v-model="query.searchKey" placeholder="请输入账号/姓名" @keyup.enter="fetchList" />
        </div>
      </div>
      <div class="form-actions">
        <button class="btn-primary" @click="fetchList">🔍 查询</button>
        <button class="btn-default" @click="resetQuery">↻ 重置</button>
        <button class="btn-success" @click="showAddModal" v-if="isAdmin">+ 新增用户</button>
      </div>
    </div>

    <div class="data-table">
      <table>
        <thead>
          <tr>
            <th>序号</th>
            <th>账号</th>
            <th>姓名</th>
            <th>状态</th>
            <th>创建时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="(item, index) in list" :key="item.id">
            <td>{{ (query.pageNum - 1) * query.pageSize + index + 1 }}</td>
            <td>{{ item.username }}</td>
            <td>{{ item.name || '-' }}</td>
            <td>
              <span :class="['tag', item.status === 1 ? 'tag-success' : 'tag-error']">
                {{ item.status === 1 ? '启用' : '禁用' }}
              </span>
            </td>
            <td>{{ formatDateTime(item.createTime) }}</td>
            <td>
              <span class="action-link view" @click="showEditModal(item)" v-if="isAdmin || item.id === adminStore.userInfo.id">编辑</span>
              <span class="action-link delete" @click="handleDelete(item)" v-if="item.username !== 'admin' && (isAdmin || item.id === adminStore.userInfo.id)">删除</span>
            </td>
          </tr>
          <tr v-if="list.length === 0">
            <td colspan="6" class="empty-text">暂无数据</td>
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

    <!-- 新增/编辑弹窗 -->
    <div class="modal-mask" v-if="showModal">
      <div class="modal-content" @click.stop>
        <h3>{{ isEdit ? '编辑系统用户' : '新增系统用户' }}</h3>
        <div class="modal-form">
          <div class="form-item">
            <label>账号 <span class="required">*</span></label>
            <input type="text" v-model="formData.username" :disabled="isEdit" placeholder="请输入登录账号" />
          </div>
          <div class="form-item">
            <label>密码 <span class="required" v-if="!isEdit">*</span></label>
            <input type="text" v-model="formData.password" placeholder="请输入密码" />
            <span class="tip" v-if="isEdit">不填写则不修改密码</span>
          </div>
          <div class="form-item">
            <label>姓名</label>
            <input type="text" v-model="formData.name" placeholder="请输入姓名" />
          </div>
          <div class="form-item">
            <label>状态</label>
            <select v-model="formData.status">
              <option :value="1">启用</option>
              <option :value="0">禁用</option>
            </select>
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
import { useAdminStore } from '@/store'
import { getSystemUserPage, addSystemUser, updateSystemUser, deleteSystemUser } from '@/api/admin'
import { formatDateTime } from '@/utils/format'
import { showToast } from '@/utils/toast'

const list = ref([])
const total = ref(0)
const showModal = ref(false)
const isEdit = ref(false)
const adminStore = useAdminStore()

const isAdmin = computed(() => adminStore.userInfo.username === 'admin')

const query = ref({
  pageNum: 1,
  pageSize: 10,
  searchKey: ''
})

const formData = ref({
  id: null,
  username: '',
  password: '',
  name: '',
  status: 1
})

const hasMore = computed(() => query.value.pageNum * query.value.pageSize < total.value)

const fetchList = async () => {
  try {
    const params = { ...query.value }
    if (!params.searchKey) delete params.searchKey
    const res = await getSystemUserPage(params)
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

const showAddModal = () => {
  isEdit.value = false
  formData.value = { id: null, username: '', password: '', name: '', status: 1 }
  showModal.value = true
}

const showEditModal = (item) => {
  isEdit.value = true
  formData.value = { ...item, password: '' }
  showModal.value = true
}

const handleSubmit = async () => {
  try {
    if (!isEdit.value && !formData.value.username) {
      showToast('账号不能为空')
      return
    }
    if (!isEdit.value && !formData.value.password) {
      showToast('密码不能为空')
      return
    }
    if (isEdit.value) {
      await updateSystemUser(formData.value)
    } else {
      await addSystemUser(formData.value)
    }
    showToast('操作成功')
    showModal.value = false
    fetchList()
  } catch (e) {
    showToast(e.message || '操作失败')
  }
}

const handleDelete = async (item) => {
  if (!confirm(`确定要删除用户「${item.username}」吗？`)) return
  try {
    await deleteSystemUser(item.id)
    showToast('操作成功')
    fetchList()
  } catch (e) {
    showToast(e.message || '删除失败')
  }
}

onMounted(() => {
  fetchList()
})
</script>

<style scoped>
.admin-user-list {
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

.btn-success {
  background: #52c41a;
  color: #fff;
  border: none;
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

.tag {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.tag-success {
  background: #f6ffed;
  color: #52c41a;
  border: 1px solid #b7eb8f;
}

.tag-error {
  background: #fff1f0;
  color: #ff4d4f;
  border: 1px solid #ffa39e;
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
  width: 420px;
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

.modal-form .required {
  color: #ff4d4f;
}

.modal-form .tip {
  font-size: 12px;
  color: #999;
}

.modal-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
}
</style>
