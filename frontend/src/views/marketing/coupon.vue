<template>
  <!-- 优惠券管理页面 -->
  <div class="coupon-manage">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-form">
      <el-form :model="queryParams" inline>
        <el-form-item label="优惠券名称">
          <el-input v-model="queryParams.name" placeholder="请输入优惠券名称" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="queryParams.type" placeholder="请选择类型" clearable style="width: 200px">
            <el-option label="满减券" :value="1" />
            <el-option label="折扣券" :value="2" />
            <el-option label="无门槛券" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 200px">
            <el-option label="启用" :value="1" />
            <el-option label="已停用" :value="0" />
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
          <el-icon><Plus /></el-icon>新增优惠券
        </el-button>
      </div>

      <!-- 优惠券表格 -->
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="name" label="优惠券名称" show-overflow-tooltip />
        <el-table-column prop="type" label="类型">
          <template #default="{ row }">
            <el-tag>{{ couponTypeText(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="threshold" label="使用门槛">
          <template #default="{ row }">
            {{ row.threshold > 0 ? `满¥${row.threshold}` : '无门槛' }}
          </template>
        </el-table-column>
        <el-table-column prop="discount" label="优惠金额/折扣">
          <template #default="{ row }">
            {{ row.type === 2 ? `${row.discount}折` : `¥${row.discount}` }}
          </template>
        </el-table-column>
        <el-table-column prop="totalCount" label="发放总量" />
        <el-table-column prop="remainCount" label="剩余数量" />
        <el-table-column label="有效期" show-overflow-tooltip>
          <template #default="{ row }">
            {{ formatDateTime(row.startTime, 'YYYY-MM-DD') }} ~ {{ formatDateTime(row.endTime, 'YYYY-MM-DD') }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="couponStatusTag(row.status)">{{ couponStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="180">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="row.status === 1" type="warning" link size="small" @click="handleToggleStatus(row.id, 0)">停用</el-button>
            <el-button v-else type="success" link size="small" @click="handleToggleStatus(row.id, 1)">启用</el-button>
            <el-popconfirm title="确定要删除该优惠券吗？" @confirm="handleDelete(row.id)">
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
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="100px">
        <el-form-item label="优惠券名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入优惠券名称" />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择类型" style="width: 100%">
            <el-option label="满减券" :value="1" />
            <el-option label="折扣券" :value="2" />
            <el-option label="无门槛券" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="使用门槛" prop="threshold">
          <el-input-number v-model="form.threshold" :min="0" :precision="2" style="width: 200px" />
          <span style="margin-left: 8px; color: #909399">元（0表示无门槛）</span>
        </el-form-item>
        <el-form-item label="优惠金额" prop="discount">
          <el-input-number v-model="form.discount" :min="0" :precision="2" style="width: 200px" />
          <span style="margin-left: 8px; color: #909399">{{ form.type === 2 ? '折（如8.5表示8.5折）' : '元' }}</span>
        </el-form-item>
        <el-form-item label="发放总量" prop="totalCount">
          <el-input-number v-model="form.totalCount" :min="1" style="width: 200px" />
        </el-form-item>
        <el-form-item label="有效期" prop="timeRange">
          <el-date-picker
            v-model="form.timeRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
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
import { getCouponList, addCoupon, updateCoupon, deleteCoupon, updateCouponStatus } from '@/api/coupon'
import { formatDateTime } from '@/utils/dateFormat'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const isAdmin = computed(() => userStore.isAdmin)

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const total = ref(0)

// 查询参数
const queryParams = reactive({
  name: '',
  type: undefined,
  status: undefined,
  pageNum: 1,
  pageSize: 10
})

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('新增优惠券')
const formRef = ref(null)

// 表单数据
const form = reactive({
  id: undefined,
  name: '',
  type: 1,
  threshold: 0,
  discount: 0,
  totalCount: 100,
  timeRange: null
})

const formRules = {
  name: [{ required: true, message: '请输入优惠券名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  discount: [{ required: true, message: '请输入优惠金额', trigger: 'blur' }],
  totalCount: [{ required: true, message: '请输入发放总量', trigger: 'blur' }],
  timeRange: [{ required: true, message: '请选择有效期', trigger: 'change' }]
}

/** 优惠券类型文字 */
function couponTypeText(type) {
  const map = { 1: '满减券', 2: '折扣券', 3: '无门槛券' }
  return map[type] || '未知'
}

/** 优惠券状态文字 */
function couponStatusText(status) {
  return status === 1 ? '启用' : '已停用'
}

/** 优惠券状态标签颜色 */
function couponStatusTag(status) {
  return status === 1 ? 'success' : 'info'
}

/** 加载优惠券列表 */
async function loadData() {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (!isAdmin.value && userStore.merchantId) {
      params.merchantId = userStore.merchantId
    }
    const res = await getCouponList(params)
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
  queryParams.type = undefined
  queryParams.status = undefined
  queryParams.pageNum = 1
  loadData()
}

function handleAdd() {
  dialogTitle.value = '新增优惠券'
  resetForm()
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑优惠券'
  Object.assign(form, {
    id: row.id,
    name: row.name,
    type: row.type,
    threshold: row.threshold,
    discount: row.discount,
    totalCount: row.totalCount,
    timeRange: row.startTime && row.endTime ? [row.startTime, row.endTime] : null
  })
  dialogVisible.value = true
}

function resetForm() {
  form.id = undefined
  form.name = ''
  form.type = 1
  form.threshold = 0
  form.discount = 0
  form.totalCount = 100
  form.timeRange = null
}

/** 提交表单 */
async function submitForm() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  submitLoading.value = true
  const submitData = {
    ...form,
    startTime: form.timeRange?.[0],
    endTime: form.timeRange?.[1]
  }
  delete submitData.timeRange
  if (!isAdmin.value && userStore.merchantId) {
    submitData.merchantId = userStore.merchantId
  }
  try {
    if (form.id) {
      await updateCoupon(submitData)
      ElMessage.success('编辑成功')
    } else {
      await addCoupon(submitData)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

/** 启用/停用优惠券 */
async function handleToggleStatus(id, status) {
  try {
    await updateCouponStatus({ id, status })
    ElMessage.success(status === 1 ? '已启用' : '已停用')
    loadData()
  } catch {
    // 错误由拦截器处理
  }
}

/** 删除优惠券 */
async function handleDelete(id) {
  try {
    await deleteCoupon(id)
    ElMessage.success('删除成功')
    loadData()
  } catch {
    // 错误由拦截器处理
  }
}

onMounted(() => {
  loadData()
})
</script>
