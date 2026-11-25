<template>
  <el-empty v-if="!isAdmin" description="无权限访问此页面" />
  <div v-else class="banner-list">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-form">
      <el-form :model="queryParams" inline>
        <el-form-item label="标题">
          <el-input v-model="queryParams.title" placeholder="请输入标题" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 120px">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch"><el-icon><Search /></el-icon>搜索</el-button>
          <el-button @click="resetQuery"><el-icon><Refresh /></el-icon>重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 列表 -->
    <el-card shadow="never" style="margin-top: 12px">
      <div style="margin-bottom: 12px">
        <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon>新增轮播图</el-button>
      </div>

      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="sortOrder" label="排序" width="70" align="center" />
        <el-table-column prop="image" label="图片" width="160">
          <template #default="{ row }">
            <el-image v-if="row.image" :src="getImageUrl(row.image)" fit="cover" style="width: 120px; height: 60px; border-radius: 4px" :preview-src-list="[getImageUrl(row.image)]" />
            <span v-else style="color: #999">暂无图片</span>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" show-overflow-tooltip />
        <el-table-column prop="linkType" label="跳转类型" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.linkType === 1" type="primary">商家</el-tag>
            <el-tag v-else-if="row.linkType === 2" type="success">菜品</el-tag>
            <el-tag v-else type="info">不跳转</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" show-overflow-tooltip>
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="220">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="row.status === 1" type="warning" link size="small" @click="handleToggleStatus(row, 0)">禁用</el-button>
            <el-button v-else type="success" link size="small" @click="handleToggleStatus(row, 1)">启用</el-button>
            <el-popconfirm title="确定要删除吗？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button type="danger" link size="small">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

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
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="100px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入轮播图标题" />
        </el-form-item>
        <el-form-item label="图片" prop="image">
          <el-upload
            class="banner-uploader"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleImageSuccess"
            accept="image/*"
          >
            <el-image v-if="form.image" :src="getImageUrl(form.image)" fit="cover" style="width: 200px; height: 100px" />
            <el-icon v-else class="upload-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="跳转类型">
          <el-select v-model="form.linkType" style="width: 100%">
            <el-option label="不跳转" :value="0" />
            <el-option label="跳转商家" :value="1" />
            <el-option label="跳转菜品" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="跳转目标ID" v-if="form.linkType > 0">
          <el-input v-model.number="form.linkId" placeholder="请输入商家ID或菜品ID" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { getBannerList, addBanner, updateBanner, updateBannerStatus, deleteBanner } from '@/api/banner'
import { formatDateTime } from '@/utils/dateFormat'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const isAdmin = computed(() => userStore.isAdmin)

const uploadUrl = 'http://localhost:8082/api/file/upload'
const uploadHeaders = { Authorization: 'Bearer ' + (localStorage.getItem('token') || '') }

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const total = ref(0)

const queryParams = reactive({
  title: '',
  status: undefined,
  pageNum: 1,
  pageSize: 10
})

const dialogVisible = ref(false)
const dialogTitle = ref('新增轮播图')
const formRef = ref(null)

const form = reactive({
  id: undefined,
  title: '',
  image: '',
  linkType: 0,
  linkId: undefined,
  sortOrder: 0,
  status: 1
})

const formRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  image: [{ required: true, message: '请上传图片', trigger: 'change' }]
}

function getImageUrl(path) {
  if (!path) return ''
  if (path.startsWith('http')) return path
  return `http://localhost:8082${path}`
}

async function loadData() {
  loading.value = true
  try {
    const res = await getBannerList(queryParams)
    tableData.value = res.data?.records || res.data?.list || []
    total.value = res.data?.total || 0
  } catch {
    tableData.value = []
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  queryParams.pageNum = 1
  loadData()
}

function resetQuery() {
  queryParams.title = ''
  queryParams.status = undefined
  queryParams.pageNum = 1
  loadData()
}

function handleAdd() {
  dialogTitle.value = '新增轮播图'
  resetForm()
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑轮播图'
  Object.assign(form, {
    id: row.id,
    title: row.title,
    image: row.image || '',
    linkType: row.linkType ?? 0,
    linkId: row.linkId,
    sortOrder: row.sortOrder ?? 0,
    status: row.status ?? 1
  })
  dialogVisible.value = true
}

function resetForm() {
  form.id = undefined
  form.title = ''
  form.image = ''
  form.linkType = 0
  form.linkId = undefined
  form.sortOrder = 0
  form.status = 1
}

function handleImageSuccess(response) {
  if (response.code === 200 || response.code === 0) {
    form.image = response.data.url
  }
}

async function handleToggleStatus(row, status) {
  try {
    await updateBannerStatus({ id: row.id, status })
    ElMessage.success(status === 1 ? '已启用' : '已禁用')
    loadData()
  } catch {}
}

async function submitForm() {
  if (!formRef.value) return
  try {
    const valid = await formRef.value.validate()
    if (!valid) return
  } catch { return }
  submitLoading.value = true
  try {
    if (form.id) {
      await updateBanner(form)
      ElMessage.success('编辑成功')
    } else {
      await addBanner(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

async function handleDelete(id) {
  try {
    await deleteBanner(id)
    ElMessage.success('删除成功')
    loadData()
  } catch {}
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.banner-uploader :deep(.el-upload) {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  width: 200px;
  height: 100px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.banner-uploader :deep(.el-upload:hover) {
  border-color: #1890ff;
}
.upload-icon {
  font-size: 24px;
  color: #8c939d;
}
</style>
