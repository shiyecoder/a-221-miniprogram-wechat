<template>
  <!-- 菜品列表管理页面 -->
  <div class="food-list">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-form">
      <el-form :model="queryParams" inline>
        <el-form-item label="菜品名称">
          <el-input v-model="queryParams.name" placeholder="请输入菜品名称" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="queryParams.categoryId" placeholder="请选择分类" clearable style="width: 200px">
            <el-option v-for="cat in categoryList" :key="cat.id" :label="categoryLabel(cat)" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 200px">
            <el-option label="上架" :value="1" />
            <el-option label="下架" :value="0" />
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

    <!-- 列表区域 -->
    <el-card shadow="never" style="margin-top: 12px">
      <div style="margin-bottom: 12px">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>新增菜品
        </el-button>
      </div>

      <!-- 菜品表格 -->
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="image" label="图片">
          <template #default="{ row }">
            <el-image
              v-if="row.image"
              :src="getImageUrl(row.image)"
              fit="cover"
              style="width: 50px; height: 50px; border-radius: 4px"
              :preview-src-list="[getImageUrl(row.image)]"
              preview-teleported
            />
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="菜品名称" show-overflow-tooltip />
        <el-table-column prop="categoryName" label="分类" show-overflow-tooltip />
        <el-table-column prop="price" label="价格">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column prop="originalPrice" label="原价">
          <template #default="{ row }">
            <span v-if="row.originalPrice" style="text-decoration: line-through; color: #909399">¥{{ row.originalPrice }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" />
        <el-table-column prop="sales" label="销量" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              active-text="上架"
              inactive-text="下架"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="120">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-popconfirm title="确定要删除该菜品吗？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button type="danger" link size="small">删除</el-button>
              </template>
            </el-popconfirm>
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
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="650px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="80px">
        <el-form-item label="菜品名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入菜品名称" />
        </el-form-item>
        <el-form-item label="所属分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="cat in categoryList" :key="cat.id" :label="categoryLabel(cat)" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="价格" prop="price">
              <el-input-number v-model="form.price" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="原价">
              <el-input-number v-model="form.originalPrice" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="库存" prop="stock">
              <el-input-number v-model="form.stock" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-radio-group v-model="form.status">
                <el-radio :value="1">上架</el-radio>
                <el-radio :value="0">下架</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="菜品图片">
          <el-upload
            class="food-uploader"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleImageSuccess"
            accept="image/*"
          >
            <el-image v-if="form.image" :src="getImageUrl(form.image)" fit="cover" style="width: 100px; height: 100px" />
            <el-icon v-else class="upload-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="菜品描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入菜品描述" />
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
import { getFoodList, addFood, updateFood, deleteFood, toggleFoodStatus, getAllCategories } from '@/api/food'
import { formatDateTime } from '@/utils/dateFormat'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const isAdmin = computed(() => userStore.isAdmin)

// 文件上传配置
const uploadUrl = 'http://localhost:8082/api/file/upload'
const uploadHeaders = { Authorization: 'Bearer ' + (localStorage.getItem('token') || '') }

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const categoryList = ref([]) // 分类下拉选项

// 查询参数
const queryParams = reactive({
  name: '',
  categoryId: undefined,
  status: undefined,
  pageNum: 1,
  pageSize: 10
})

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('新增菜品')
const formRef = ref(null)

// 表单数据
const form = reactive({
  id: undefined,
  name: '',
  categoryId: undefined,
  price: 0,
  originalPrice: 0,
  stock: 0,
  status: 1,
  image: '',
  description: ''
})

const formRules = {
  name: [{ required: true, message: '请输入菜品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }]
}

function categoryLabel(cat) {
  return cat.merchantName ? `${cat.name}（${cat.merchantName}）` : cat.name
}

function getImageUrl(path) {
  if (!path) return ''
  if (path.startsWith('http')) return path
  return `http://localhost:8082${path}`
}

/** 加载分类列表（下拉用） */
async function loadCategories() {
  try {
    const params = {}
    if (!isAdmin.value && userStore.merchantId) {
      params.merchantId = userStore.merchantId
    }
    const res = await getAllCategories(params)
    categoryList.value = res.data || []
  } catch {
    categoryList.value = []
  }
}

/** 加载菜品列表 */
async function loadData() {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (!isAdmin.value && userStore.merchantId) {
      params.merchantId = userStore.merchantId
    }
    const res = await getFoodList(params)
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
  queryParams.name = ''
  queryParams.categoryId = undefined
  queryParams.status = undefined
  queryParams.pageNum = 1
  loadData()
}

function handleAdd() {
  dialogTitle.value = '新增菜品'
  resetForm()
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑菜品'
  Object.assign(form, {
    id: row.id,
    name: row.name,
    categoryId: row.categoryId,
    price: row.price,
    originalPrice: row.originalPrice || 0,
    stock: row.stock,
    status: row.status,
    image: row.image || '',
    description: row.description || ''
  })
  dialogVisible.value = true
}

function resetForm() {
  form.id = undefined
  form.name = ''
  form.categoryId = undefined
  form.price = 0
  form.originalPrice = 0
  form.stock = 0
  form.status = 1
  form.image = ''
  form.description = ''
}

/** 图片上传成功回调 */
function handleImageSuccess(response) {
  if (response.code === 200) {
    form.image = response.data.url
    ElMessage.success('上传成功')
  }
}

/** 切换菜品上下架状态 */
async function handleStatusChange(row) {
  try {
    await toggleFoodStatus(row.id, row.status)
    ElMessage.success(row.status === 1 ? '已上架' : '已下架')
  } catch {
    row.status = row.status === 1 ? 0 : 1 // 失败时恢复状态
  }
}

/** 提交表单 */
async function submitForm() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      const submitData = { ...form }
      if (!isAdmin.value && userStore.merchantId) {
        submitData.merchantId = userStore.merchantId
      }
      if (submitData.id) {
        await updateFood(submitData)
        ElMessage.success('编辑成功')
      } else {
        await addFood(submitData)
        ElMessage.success('新增成功')
      }
      dialogVisible.value = false
      loadData()
    } finally {
      submitLoading.value = false
    }
  })
}

/** 删除菜品 */
async function handleDelete(id) {
  try {
    await deleteFood(id)
    ElMessage.success('删除成功')
    loadData()
  } catch {
    // 错误由拦截器处理
  }
}

onMounted(() => {
  loadCategories()
  loadData()
})
</script>

<style scoped>
.food-uploader :deep(.el-upload) {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  width: 100px;
  height: 100px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.food-uploader :deep(.el-upload:hover) {
  border-color: #1890ff;
}

.upload-icon {
  font-size: 24px;
  color: #8c939d;
}
</style>
