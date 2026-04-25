<template>
  <div class="system-setting">
    <div class="page-header">
      <h2>系统设置</h2>
    </div>

    <div class="setting-content">
      <!-- 会员信息配置 -->
      <div class="setting-section">
        <h3><span class="section-icon">💎</span> 会员信息配置</h3>
        <div class="form-item">
          <label><span class="required">*</span> 会员价格：</label>
          <div class="input-wrap">
            <input type="number" v-model="formData.member_price" placeholder="请输入会员价格" />
            <span class="unit">元</span>
          </div>
        </div>
        <div class="form-item">
          <label><span class="required">*</span> 会员充值说明：</label>
          <textarea v-model="formData.member_desc" rows="6" placeholder="请输入会员充值说明"></textarea>
        </div>
      </div>

      <!-- 联系方式 -->
      <div class="setting-section">
        <h3><span class="section-icon">📞</span> 联系方式</h3>
        <div class="form-item">
          <label>客服微信号：</label>
          <input type="text" v-model="formData.contact_info" placeholder="请输入客服微信号" />
        </div>
      </div>

      <!-- 付款信息配置 -->
      <div class="setting-section">
        <h3><span class="section-icon">💳</span> 付款信息配置</h3>
        <div class="form-item">
          <label>付款说明：</label>
          <textarea v-model="formData.payment_info" rows="4" placeholder="请输入付款说明"></textarea>
        </div>
      </div>

      <!-- 微信支付配置 -->
      <div class="setting-section">
        <h3><span class="section-icon">💚</span> 微信支付H5配置</h3>
        <div class="form-item">
          <label>微信支付AppID：</label>
          <input type="text" v-model="formData.wechat_app_id" placeholder="请输入微信支付AppID" />
        </div>
        <div class="form-item">
          <label>微信支付商户号：</label>
          <input type="text" v-model="formData.wechat_mch_id" placeholder="请输入微信支付商户号" />
        </div>
        <div class="form-item">
          <label>微信支付API密钥：</label>
          <input type="text" v-model="formData.wechat_api_key" placeholder="请输入微信支付API密钥" />
        </div>
        <div class="form-item">
          <label>支付回调地址：</label>
          <input type="text" v-model="formData.wechat_notify_url" placeholder="请输入支付回调地址，如：https://xxx.com/api/order/notify" />
        </div>
        <div class="form-item">
          <label>商品描述：</label>
          <input type="text" v-model="formData.wechat_body" placeholder="请输入微信支付商品描述" />
        </div>
      </div>

      <!-- Banner配置 -->
      <div class="setting-section">
        <h3><span class="section-icon">🖼️</span> Banner配置</h3>
        <div class="banner-upload">
          <input type="file" accept="image/*" @change="handleBannerUpload" id="bannerInput" style="display:none" />
          <button class="btn-upload" @click="triggerBannerUpload">
            <span class="upload-icon">+</span>
            <span>上传Banner</span>
          </button>
        </div>
        <div class="banner-list" v-if="bannerList.length > 0">
          <div v-for="(url, index) in bannerList" :key="index" class="banner-item">
            <img :src="url" alt="banner" />
            <div class="banner-actions">
              <button class="btn-small" @click="moveBanner(index, -1)" :disabled="index === 0">↑</button>
              <button class="btn-small" @click="moveBanner(index, 1)" :disabled="index === bannerList.length - 1">↓</button>
              <button class="btn-small btn-danger" @click="removeBanner(index)">删除</button>
            </div>
          </div>
        </div>
        <p class="empty-tip" v-else>暂无Banner，请上传</p>
      </div>

      <div class="form-actions">
        <button class="btn-primary" @click="handleSave">保存设置</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getSystemConfig, updateSystemConfig, uploadImage } from '@/api/admin'
import { showToast } from '@/utils/toast'

const formData = ref({
  member_price: '',
  member_desc: '',
  contact_info: '',
  payment_info: '',
  wechat_app_id: '',
  wechat_mch_id: '',
  wechat_api_key: '',
  wechat_notify_url: '',
  wechat_body: ''
})

const bannerList = ref([])

const handleBannerUpload = async (e) => {
  const file = e.target.files[0]
  if (!file) return
  try {
    const res = await uploadImage(file)
    bannerList.value.push(res.data.url)
    e.target.value = ''
  } catch (err) {
    showToast(err.message || '上传失败')
  }
}

const removeBanner = (index) => {
  bannerList.value.splice(index, 1)
}

const triggerBannerUpload = () => {
  const input = document.getElementById('bannerInput')
  if (input) input.click()
}

const moveBanner = (index, direction) => {
  const newIndex = index + direction
  if (newIndex < 0 || newIndex >= bannerList.value.length) return
  const temp = bannerList.value[index]
  bannerList.value[index] = bannerList.value[newIndex]
  bannerList.value[newIndex] = temp
}

const fetchConfig = async () => {
  try {
    const res = await getSystemConfig()
    formData.value = { ...formData.value, ...res.data }
    if (res.data.banner) {
      try {
        bannerList.value = JSON.parse(res.data.banner)
      } catch (e) {
        bannerList.value = []
      }
    }
  } catch (e) {}
}

const handleSave = async () => {
  try {
    const data = { ...formData.value }
    data.banner = JSON.stringify(bannerList.value)
    await updateSystemConfig(data)
    showToast('操作成功')
  } catch (e) {
    showToast(e.message || '保存失败')
  }
}

onMounted(() => {
  fetchConfig()
})
</script>

<style scoped>
.system-setting {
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

.setting-content {
  max-width: 800px;
}

.setting-section {
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.setting-section h3 {
  font-size: 16px;
  color: #1890ff;
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.section-icon {
  font-size: 18px;
}

.form-item {
  margin-bottom: 20px;
  display: flex;
  align-items: flex-start;
  gap: 10px;
}

.form-item label {
  width: 140px;
  text-align: right;
  font-size: 14px;
  color: #333;
  line-height: 36px;
  flex-shrink: 0;
}

.required {
  color: #ff4d4f;
  margin-right: 4px;
}

.input-wrap {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
}

.form-item input, .form-item textarea {
  flex: 1;
  padding: 8px 12px;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  font-size: 14px;
  outline: none;
  max-width: 500px;
}

.form-item input:focus, .form-item textarea:focus {
  border-color: #1890ff;
}

.unit {
  color: #666;
  font-size: 14px;
}

.banner-upload {
  margin-bottom: 15px;
}

.btn-upload {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  background: #fff;
  color: #1890ff;
  border: 1px dashed #1890ff;
  border-radius: 4px;
  padding: 8px 20px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-upload:hover {
  background: #e6f7ff;
}

.upload-icon {
  font-size: 16px;
  font-weight: bold;
}

.banner-list {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
}

.banner-item {
  position: relative;
  width: 200px;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  overflow: hidden;
}

.banner-item img {
  width: 100%;
  height: 120px;
  object-fit: cover;
  display: block;
}

.banner-actions {
  display: flex;
  justify-content: center;
  gap: 8px;
  padding: 8px;
  background: #fafafa;
}

.btn-small {
  padding: 4px 10px;
  font-size: 12px;
  border: 1px solid #d9d9d9;
  background: #fff;
  border-radius: 4px;
  cursor: pointer;
}

.btn-small:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-danger {
  color: #ff4d4f;
  border-color: #ff4d4f;
}

.empty-tip {
  color: #999;
  font-size: 13px;
}

.form-actions {
  margin-top: 30px;
  padding-left: 150px;
}

.btn-primary {
  background: #1890ff;
  color: #fff;
  border: none;
  border-radius: 4px;
  padding: 10px 24px;
  font-size: 14px;
  cursor: pointer;
}

.btn-primary:hover {
  background: #40a9ff;
}

@media (max-width: 768px) {
  .form-item {
    flex-direction: column;
    align-items: flex-start;
  }
  .form-item label {
    text-align: left;
    width: auto;
    line-height: 1.5;
  }
  .form-actions {
    padding-left: 0;
  }
}
</style>
