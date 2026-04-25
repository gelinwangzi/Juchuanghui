<template>
  <div class="resource-list">
    <div class="page-header">
      <h2>资源管理</h2>
    </div>
    
    <!-- 查询表单 -->
    <div class="query-form">
      <div class="form-row">
        <div class="form-item">
          <label>资源名称</label>
          <input type="text" v-model="query.title" placeholder="请输入资源名称" @keyup.enter="fetchList" />
        </div>
        <div class="form-item">
          <label>创建时间</label>
          <div class="date-range">
            <input type="date" v-model="query.startDate" />
            <span>~</span>
            <input type="date" v-model="query.endDate" />
          </div>
        </div>
        <div class="form-item">
          <label>分类标签</label>
          <select v-model="query.categoryId">
            <option :value="null">全部</option>
            <option v-for="cat in categoryList" :key="cat.id" :value="cat.id">{{ cat.categoryName }}</option>
          </select>
        </div>
        <div class="form-item">
          <label>上架状态</label>
          <select v-model="query.status">
            <option :value="null">全部</option>
            <option :value="1">上架</option>
            <option :value="0">下架</option>
          </select>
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

    <!-- 数据表格 -->
    <div class="data-table">
      <table>
        <thead>
          <tr>
            <th>序号</th>
            <th>主图</th>
            <th>资源名称</th>
            <th>分类标签</th>
            <th>展示时间</th>
            <th>创建时间</th>
            <th>上架状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="(item, index) in list" :key="item.id">
            <td>{{ (query.pageNum - 1) * query.pageSize + index + 1 }}</td>
            <td>
              <img v-if="item.mainImage" :src="item.mainImage" class="table-thumb" alt="主图" />
              <span v-else>-</span>
            </td>
            <td>{{ item.title }}</td>
            <td>{{ getCategoryName(item.categoryId) }}</td>
            <td>{{ item.showTime }}</td>
            <td>{{ formatDateTime(item.createTime) }}</td>
            <td>
              <label class="switch">
                <input type="checkbox" :checked="item.status === 1" @change="toggleStatus(item)">
                <span class="slider"></span>
              </label>
            </td>
            <td>
              <span class="action-link view" @click="showDetail(item)">编辑</span>
              <span class="action-link delete" @click="handleDelete(item.id)">删除</span>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- 分页 -->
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
        <h3>{{ isEdit ? '编辑资源' : '新建资源' }}</h3>
        <div class="modal-form">
          <div class="form-item">
            <label>资源标题 *</label>
            <input type="text" v-model="formData.title" placeholder="请输入资源标题，最多24个字" maxlength="24" />
          </div>
          <div class="form-item">
            <label>分类 *</label>
            <select v-model="formData.categoryId">
              <option v-for="cat in categoryList" :key="cat.id" :value="cat.id">{{ cat.categoryName }}</option>
            </select>
          </div>
          <div class="form-item">
            <label>资源主图</label>
            <div class="upload-wrap">
              <input type="file" accept="image/*" @change="handleMainImageUpload" id="mainImageInput" style="display:none" />
              <button class="btn-upload" @click="triggerMainImageUpload">
                <span v-if="!formData.mainImage">+ 上传图片</span>
                <span v-else>重新上传</span>
              </button>
              <div v-if="formData.mainImage" class="image-preview">
                <img :src="formData.mainImage" alt="主图预览" />
                <span class="remove-img" @click="formData.mainImage = ''">×</span>
              </div>
            </div>
          </div>
          <div class="form-item editor-item">
            <label>资源描述</label>
            <div class="editor-wrapper">
              <Toolbar style="border-bottom: 1px solid #d9d9d9" :editor="editorRef" :defaultConfig="toolbarConfig" mode="default" />
              <Editor style="min-height: 200px; overflow-y: hidden;" v-model="formData.description" :defaultConfig="editorConfig" mode="default" @onCreated="handleCreated" />
            </div>
          </div>
          <div class="form-item">
            <label>下载地址</label>
            <input type="text" v-model="formData.downloadUrl" placeholder="请输入下载地址" />
          </div>
          <div class="form-item">
            <label>展示时间</label>
            <input type="date" v-model="formData.showTime" />
          </div>
          <div class="form-item">
            <label>上架状态</label>
            <select v-model="formData.status">
              <option :value="0">下架</option>
              <option :value="1">上架</option>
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
import { ref, onMounted, computed, shallowRef, onBeforeUnmount } from 'vue'
import { getResourcePage, addResource, updateResource, deleteResource, updateResourceStatus, getCategoryPage, uploadImage, uploadVideo } from '@/api/admin'
import { formatDateTime } from '@/utils/format'
import { showToast } from '@/utils/toast'
import '@wangeditor/editor/dist/css/style.css'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'

const list = ref([])
const total = ref(0)
const categoryList = ref([])
const showModal = ref(false)
const isEdit = ref(false)

// wangEditor
const editorRef = shallowRef()
const toolbarConfig = {}
const editorConfig = {
  placeholder: '请输入资源描述...',
  MENU_CONF: {
    uploadImage: {
      customUpload(file, insertFn) {
        uploadImage(file).then(res => {
          insertFn(res.data.url, res.data.fileName || '图片', res.data.url)
        }).catch(() => {
          showToast('图片上传失败')
        })
      }
    },
    uploadVideo: {
      customUpload(file, insertFn) {
        uploadVideo(file).then(res => {
          insertFn(res.data.url, res.data.fileName || '视频', res.data.url)
        }).catch(() => {
          showToast('视频上传失败')
        })
      }
    }
  }
}

const handleCreated = (editor) => {
  editorRef.value = editor
}

onBeforeUnmount(() => {
  const editor = editorRef.value
  if (editor) editor.destroy()
})

const query = ref({
  pageNum: 1,
  pageSize: 10,
  title: '',
  categoryId: null,
  status: null,
  startDate: '',
  endDate: ''
})

const formData = ref({
  id: null,
  title: '',
  categoryId: null,
  mainImage: '',
  description: '',
  downloadUrl: '',
  showTime: '',
  status: 1
})

const hasMore = computed(() => query.value.pageNum * query.value.pageSize < total.value)

const getCategoryName = (id) => {
  const cat = categoryList.value.find(c => c.id === id)
  return cat ? cat.categoryName : '-'
}

const fetchList = async () => {
  try {
    const params = { ...query.value }
    if (!params.title) delete params.title
    if (!params.categoryId) delete params.categoryId
    if (params.status === null) delete params.status
    if (!params.startDate) delete params.startDate
    if (!params.endDate) delete params.endDate
    const res = await getResourcePage(params)
    list.value = res.data.list
    total.value = res.data.total
  } catch (e) {}
}

const fetchCategories = async () => {
  try {
    const res = await getCategoryPage({ pageNum: 1, pageSize: 100 })
    categoryList.value = res.data.list
  } catch (e) {}
}

const resetQuery = () => {
  query.value = { pageNum: 1, pageSize: 10, title: '', categoryId: null, status: null, startDate: '', endDate: '' }
  fetchList()
}

const prevPage = () => { if (query.value.pageNum > 1) { query.value.pageNum--; fetchList() } }
const nextPage = () => { if (hasMore.value) { query.value.pageNum++; fetchList() } }

const toggleStatus = async (item) => {
  try {
    await updateResourceStatus({ id: item.id, status: item.status === 1 ? 0 : 1 })
    showToast('操作成功')
    fetchList()
  } catch (e) {}
}

const showAddModal = () => {
  isEdit.value = false
  formData.value = { id: null, title: '', categoryId: null, mainImage: '', description: '', downloadUrl: '', showTime: '', status: 1 }
  showModal.value = true
}

const showDetail = (item) => {
  isEdit.value = true
  formData.value = { ...item }
  showModal.value = true
}

const handleDelete = async (id) => {
  if (!confirm('确定要删除该资源吗？')) return
  try {
    await deleteResource(id)
    showToast('操作成功')
    fetchList()
  } catch (e) {}
}

const triggerMainImageUpload = () => {
  const input = document.getElementById('mainImageInput')
  if (input) input.click()
}

const handleMainImageUpload = async (e) => {
  const file = e.target.files[0]
  if (!file) return
  try {
    const res = await uploadImage(file)
    formData.value.mainImage = res.data.url
    e.target.value = ''
  } catch (err) {
    showToast(err.message || '上传失败')
  }
}

const handleSubmit = async () => {
  try {
    if (isEdit.value) {
      await updateResource(formData.value)
    } else {
      await addResource(formData.value)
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
  fetchCategories()
})
</script>

<style scoped>
.resource-list {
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

.form-item input, .form-item select, .form-item textarea {
  height: 36px;
  padding: 0 10px;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  font-size: 13px;
  outline: none;
  min-width: 160px;
}

.form-item textarea {
  height: auto;
  padding: 8px 10px;
  min-width: 300px;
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

td {
  color: #333;
}

.table-thumb {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border-radius: 4px;
  border: 1px solid #f0f0f0;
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

/* 开关样式 */
.switch {
  position: relative;
  display: inline-block;
  width: 40px;
  height: 22px;
}

.switch input {
  opacity: 0;
  width: 0;
  height: 0;
}

.slider {
  position: absolute;
  cursor: pointer;
  top: 0; left: 0; right: 0; bottom: 0;
  background: #ccc;
  border-radius: 22px;
  transition: 0.3s;
}

.slider:before {
  position: absolute;
  content: "";
  height: 18px;
  width: 18px;
  left: 2px;
  bottom: 2px;
  background: #fff;
  border-radius: 50%;
  transition: 0.3s;
}

.switch input:checked + .slider {
  background: #52c41a;
}

.switch input:checked + .slider:before {
  transform: translateX(18px);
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

/* 弹窗 */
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
  width: 600px;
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
.modal-form .form-item select,
.modal-form .form-item textarea {
  width: 100%;
}

.editor-item .editor-wrapper {
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  overflow: hidden;
}

.editor-item .w-e-text-container {
  min-height: 200px !important;
}

.modal-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
}

.upload-wrap {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.btn-upload {
  background: #fff;
  color: #1890ff;
  border: 1px dashed #1890ff;
  border-radius: 4px;
  padding: 8px 20px;
  font-size: 13px;
  cursor: pointer;
  width: fit-content;
}

.btn-upload:hover {
  background: #e6f7ff;
}

.image-preview {
  position: relative;
  width: 120px;
  height: 120px;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  overflow: hidden;
}

.image-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.remove-img {
  position: absolute;
  top: 4px;
  right: 4px;
  width: 20px;
  height: 20px;
  background: rgba(0,0,0,0.5);
  color: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  cursor: pointer;
}
</style>
