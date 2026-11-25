<template>
  <!-- 商家列表管理页面 -->
  <div class="merchant-list">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-form">
      <el-form :model="queryParams" inline>
        <el-form-item label="商家名称">
          <el-input v-model="queryParams.name" placeholder="请输入商家名称" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 200px">
            <el-option label="待审核" :value="0" />
            <el-option label="正常" :value="1" />
            <el-option label="已禁用" :value="2" />
            <el-option label="已拒绝" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>搜索
          </el-button>
          <el-button @click="resetQuery">
            <el-icon><Refresh /></el-icon>重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 操作栏 -->
    <el-card shadow="never" style="margin-top: 12px">
      <div style="margin-bottom: 12px">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>新增商家
        </el-button>
      </div>

      <!-- 商家列表表格 -->
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="name" label="商家名称" show-overflow-tooltip />
        <el-table-column prop="username" label="登录账号" width="130">
          <template #default="{ row }">
            <span v-if="row.username">{{ row.username }}</span>
            <el-tag v-else type="info" size="small">未绑定</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="联系电话" show-overflow-tooltip />
        <el-table-column prop="address" label="地址" show-overflow-tooltip />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="rating" label="评分">
          <template #default="{ row }">
            <el-rate v-model="row.rating" disabled text-color="#1890ff" :max="5" />
          </template>
        </el-table-column>
        <el-table-column prop="monthlySales" label="月销量" />
        <el-table-column prop="createTime" label="创建时间" show-overflow-tooltip>
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" min-width="200">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleDetail(row)">详情</el-button>
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <!-- 待审核状态显示审核按钮 -->
            <template v-if="row.status === 0">
              <el-button type="success" link size="small" @click="handleAudit(row, 1)">通过</el-button>
              <el-button type="danger" link size="small" @click="handleAudit(row, 3)">拒绝</el-button>
            </template>
            <!-- 正常/禁用状态切换 -->
            <template v-if="row.status === 1">
              <el-button type="warning" link size="small" @click="handleToggleStatus(row, 2)">禁用</el-button>
            </template>
            <template v-if="row.status === 2">
              <el-button type="success" link size="small" @click="handleToggleStatus(row, 1)">启用</el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="90px">
        <el-form-item label="商家名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入商家名称" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input v-model="form.address" placeholder="请输入地址" />
        </el-form-item>
        <el-form-item label="商家Logo">
          <el-upload
            class="logo-uploader"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleLogoSuccess"
            accept="image/*"
          >
            <el-image v-if="form.logo" :src="getImageUrl(form.logo)" fit="cover" style="width: 100px; height: 100px" />
            <el-icon v-else class="logo-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入商家描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog title="商家详情" v-model="detailVisible" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="商家名称">{{ detailData.name }}</el-descriptions-item>
        <el-descriptions-item label="登录账号">{{ detailData.username || '未绑定' }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ detailData.phone }}</el-descriptions-item>
        <el-descriptions-item label="地址">{{ detailData.address }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusTagType(detailData.status)">{{ statusText(detailData.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="评分">{{ detailData.rating }}</el-descriptions-item>
        <el-descriptions-item label="月销量">{{ detailData.monthlySales }}</el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">{{ formatDateTime(detailData.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="描述" :span="2">{{ detailData.description }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getMerchantList, addMerchant, updateMerchant, auditMerchant, toggleMerchantStatus } from '@/api/merchant'
import { formatDateTime } from '@/utils/dateFormat'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'

// 文件上传地址和认证头
const uploadUrl = 'http://localhost:8082/api/file/upload'
const uploadHeaders = { Authorization: 'Bearer ' + (localStorage.getItem('token') || '') }

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const total = ref(0)

// 查询参数
const queryParams = reactive({
  name: '',
  status: undefined,
  pageNum: 1,
  pageSize: 10
})

// 对话框状态
const dialogVisible = ref(false)
const dialogTitle = ref('新增商家')
const formRef = ref(null)
const detailVisible = ref(false)
const detailData = ref({})

// 表单数据
const form = reactive({
  id: undefined,
  name: '',
  phone: '',
  address: '',
  logo: '',
  description: ''
})

// 表单验证规则
const formRules = {
  name: [{ required: true, message: '请输入商家名称', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
  address: [{ required: true, message: '请输入地址', trigger: 'blur' }]
}

/**
 * 商家状态文字映射
 */
function statusText(status) {
  const map = { 0: '待审核', 1: '正常', 2: '已禁用', 3: '已拒绝' }
  return map[status] || '未知'
}

/**
 * 商家状态标签颜色映射
 */
function statusTagType(status) {
  const map = { 0: 'info', 1: 'success', 2: 'danger', 3: 'warning' }
  return map[status] || 'info'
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
 * 加载商家列表数据
 */
async function loadData() {
  loading.value = true
  try {
    const res = await getMerchantList(queryParams)
    tableData.value = res.data?.records || res.data?.list || []
    total.value = res.data?.total || 0
  } catch {
    tableData.value = []
  } finally {
    loading.value = false
  }
}

/** 搜索 */
function handleSearch() {
  queryParams.pageNum = 1
  loadData()
}

/** 重置搜索条件 */
function resetQuery() {
  queryParams.name = ''
  queryParams.status = undefined
  queryParams.pageNum = 1
  loadData()
}

/** 打开新增对话框 */
function handleAdd() {
  dialogTitle.value = '新增商家'
  resetForm()
  dialogVisible.value = true
}

/** 打开编辑对话框 */
function handleEdit(row) {
  dialogTitle.value = '编辑商家'
  Object.assign(form, {
    id: row.id,
    name: row.name,
    phone: row.phone,
    address: row.address,
    logo: row.logo || '',
    description: row.description || ''
  })
  dialogVisible.value = true
}

/** 查看商家详情 */
function handleDetail(row) {
  detailData.value = row
  detailVisible.value = true
}

/** 重置表单 */
function resetForm() {
  form.id = undefined
  form.name = ''
  form.phone = ''
  form.address = ''
  form.logo = ''
  form.description = ''
}

/** Logo 上传成功回调 */
function handleLogoSuccess(response) {
  if (response.code === 200) {
    form.logo = response.data.url
    ElMessage.success('上传成功')
  }
}

/** 提交表单（新增或编辑） */
async function submitForm() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      if (form.id) {
        await updateMerchant(form)
        ElMessage.success('编辑成功')
      } else {
        await addMerchant(form)
        ElMessage.success('新增成功')
      }
      dialogVisible.value = false
      loadData()
    } catch {
      // 错误由拦截器处理
    } finally {
      submitLoading.value = false
    }
  })
}

/** 审核商家 */
async function handleAudit(row, status) {
  const actionText = status === 1 ? '通过' : '拒绝'
  await ElMessageBox.confirm(`确定要${actionText}该商家吗？`, '提示', { type: 'warning' })
  try {
    await auditMerchant({ id: row.id, status })
    ElMessage.success(`已${actionText}`)
    loadData()
  } catch {
    // 错误由拦截器处理
  }
}

/** 切换商家状态（启用/禁用） */
async function handleToggleStatus(row, status) {
  const actionText = status === 1 ? '启用' : '禁用'
  await ElMessageBox.confirm(`确定要${actionText}该商家吗？`, '提示', { type: 'warning' })
  try {
    await toggleMerchantStatus(row.id, status)
    ElMessage.success(`已${actionText}`)
    loadData()
  } catch {
    // 错误由拦截器处理
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
/* Logo 上传样式 */
.logo-uploader :deep(.el-upload) {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  width: 100px;
  height: 100px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.logo-uploader :deep(.el-upload:hover) {
  border-color: #1890ff;
}

.logo-uploader-icon {
  font-size: 28px;
  color: #8c939d;
}
</style>
