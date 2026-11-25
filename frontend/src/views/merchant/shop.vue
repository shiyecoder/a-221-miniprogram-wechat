<template>
  <!-- 店铺管理页面 - 商家管理自己的店铺信息 -->
  <div class="shop-manage">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>店铺信息管理</span>
        </div>
      </template>

      <el-form ref="shopFormRef" :model="shopForm" :rules="shopRules" label-width="100px" style="max-width: 600px">
        <!-- 店铺名称 -->
        <el-form-item label="店铺名称" prop="name">
          <el-input v-model="shopForm.name" placeholder="请输入店铺名称" />
        </el-form-item>

        <!-- 联系电话 -->
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="shopForm.phone" placeholder="请输入联系电话" />
        </el-form-item>

        <!-- 店铺地址 -->
        <el-form-item label="店铺地址" prop="address">
          <el-input v-model="shopForm.address" placeholder="请输入店铺地址" />
        </el-form-item>

        <!-- 店铺描述 -->
        <el-form-item label="店铺描述">
          <el-input v-model="shopForm.description" type="textarea" :rows="3" placeholder="请输入店铺描述" />
        </el-form-item>

        <!-- 营业时间 -->
        <el-form-item label="营业时间" prop="businessHours">
          <el-input v-model="shopForm.businessHours" placeholder="例如：08:00-22:00" />
        </el-form-item>

        <!-- 配送费 -->
        <el-form-item label="配送费" prop="deliveryFee">
          <el-input-number v-model="shopForm.deliveryFee" :min="0" :precision="2" :step="0.5" />
          <span style="margin-left: 8px; color: #909399">元</span>
        </el-form-item>

        <!-- 起送价 -->
        <el-form-item label="起送价" prop="minPrice">
          <el-input-number v-model="shopForm.minPrice" :min="0" :precision="2" :step="1" />
          <span style="margin-left: 8px; color: #909399">元</span>
        </el-form-item>

        <!-- 店铺 Logo 上传 -->
        <el-form-item label="店铺Logo">
          <el-upload
            class="logo-uploader"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleLogoSuccess"
            accept="image/*"
          >
            <el-image
              v-if="shopForm.logo"
              :src="getImageUrl(shopForm.logo)"
              fit="cover"
              style="width: 120px; height: 120px"
            />
            <div v-else class="upload-placeholder">
              <el-icon :size="32"><Plus /></el-icon>
              <span>上传Logo</span>
            </div>
          </el-upload>
        </el-form-item>

        <!-- 保存按钮 -->
        <el-form-item>
          <el-button type="primary" @click="handleSave" :loading="saveLoading">保存修改</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getShopInfo, updateShopInfo } from '@/api/merchant'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

// 文件上传配置
const uploadUrl = 'http://localhost:8082/api/file/upload'
const uploadHeaders = { Authorization: 'Bearer ' + (localStorage.getItem('token') || '') }

const shopFormRef = ref(null)
const saveLoading = ref(false)

// 店铺表单数据
const shopForm = reactive({
  id: undefined,
  name: '',
  phone: '',
  address: '',
  description: '',
  businessHours: '',
  deliveryFee: 0,
  minPrice: 0,
  logo: ''
})

// 表单验证规则
const shopRules = {
  name: [{ required: true, message: '请输入店铺名称', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
  address: [{ required: true, message: '请输入店铺地址', trigger: 'blur' }],
  businessHours: [{ required: true, message: '请输入营业时间', trigger: 'blur' }]
}

/**
 * 获取图片完整 URL
 */
function getImageUrl(path) {
  if (!path) return ''
  if (path.startsWith('http')) return path
  return `http://localhost:8082${path}`
}

/**
 * 加载店铺信息
 */
async function loadShopInfo() {
  try {
    const res = await getShopInfo()
    if (res.data) {
      Object.assign(shopForm, res.data)
    }
  } catch {
    // 接口暂不可用
  }
}

/** Logo 上传成功回调 */
function handleLogoSuccess(response) {
  if (response.code === 200) {
    shopForm.logo = response.data.url
    ElMessage.success('Logo上传成功')
  }
}

/**
 * 保存店铺信息
 */
async function handleSave() {
  if (!shopFormRef.value) return
  await shopFormRef.value.validate(async (valid) => {
    if (!valid) return
    saveLoading.value = true
    try {
      await updateShopInfo(shopForm)
      ElMessage.success('保存成功')
    } catch {
      // 错误由拦截器处理
    } finally {
      saveLoading.value = false
    }
  })
}

onMounted(() => {
  loadShopInfo()
})
</script>

<style scoped>
.card-header {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

/* Logo 上传区域样式 */
.logo-uploader :deep(.el-upload) {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  overflow: hidden;
  width: 120px;
  height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: border-color 0.2s;
}

.logo-uploader :deep(.el-upload:hover) {
  border-color: #1890ff;
}

.upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  color: #8c939d;
  font-size: 12px;
  gap: 4px;
}
</style>
