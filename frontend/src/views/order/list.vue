<template>
  <!-- 订单管理页面 -->
  <div class="order-list">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-form">
      <el-form :model="queryParams" inline>
        <el-form-item label="订单号">
          <el-input v-model="queryParams.orderNo" placeholder="请输入订单号" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="订单状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 200px">
            <el-option label="待支付" :value="0" />
            <el-option label="待接单" :value="1" />
            <el-option label="制作中" :value="2" />
            <el-option label="配送中" :value="3" />
            <el-option label="已完成" :value="4" />
            <el-option label="已取消" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="下单时间">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 260px"
          />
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
      <!-- 订单表格 -->
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="orderNo" label="订单号" show-overflow-tooltip />
        <el-table-column prop="contactName" label="联系人" show-overflow-tooltip />
        <el-table-column prop="contactPhone" label="联系电话" show-overflow-tooltip />
        <el-table-column prop="totalAmount" label="订单金额">
          <template #default="{ row }">¥{{ row.totalAmount }}</template>
        </el-table-column>
        <el-table-column prop="payAmount" label="实付金额">
          <template #default="{ row }">¥{{ row.payAmount }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="orderStatusTag(row.status)">{{ orderStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" show-overflow-tooltip>
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" min-width="180">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleDetail(row)">详情</el-button>
            <!-- 待接单 -> 接单（直接进入制作中） -->
            <el-button v-if="row.status === 1" type="success" link size="small" @click="handleAction(row, 'accept')">接单</el-button>
            <!-- 制作中 -> 开始配送 -->
            <el-button v-if="row.status === 2" type="warning" link size="small" @click="handleAction(row, 'delivery')">配送</el-button>
            <!-- 配送中 -> 完成 -->
            <el-button v-if="row.status === 3" type="success" link size="small" @click="handleAction(row, 'complete')">完成</el-button>
            <!-- 可取消（待支付/待接单） -->
            <el-button v-if="row.status <= 1" type="danger" link size="small" @click="handleAction(row, 'cancel')">取消</el-button>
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

    <!-- 订单详情对话框 -->
    <el-dialog title="订单详情" v-model="detailVisible" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单号">{{ detailData.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="orderStatusTag(detailData.status)">{{ orderStatusText(detailData.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="联系人">{{ detailData.contactName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ detailData.contactPhone }}</el-descriptions-item>
        <el-descriptions-item label="配送地址" :span="2">{{ detailData.deliveryAddress }}</el-descriptions-item>
        <el-descriptions-item label="订单金额">¥{{ detailData.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="实付金额">¥{{ detailData.payAmount }}</el-descriptions-item>
        <el-descriptions-item label="下单时间">{{ formatDateTime(detailData.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ detailData.remark || '无' }}</el-descriptions-item>
      </el-descriptions>

      <!-- 订单菜品列表 -->
      <h4 style="margin: 16px 0 8px">订单菜品</h4>
      <el-table :data="detailData.items || []" border size="small">
        <el-table-column prop="foodName" label="菜品名称" />
        <el-table-column prop="price" label="单价">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" />
        <el-table-column prop="subtotal" label="小计">
          <template #default="{ row }">¥{{ row.subtotal || (row.price * row.quantity).toFixed(2) }}</template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { getOrderList, getOrderDetail, acceptOrder, startDelivery, completeOrder, cancelOrder } from '@/api/order'
import { formatDateTime } from '@/utils/dateFormat'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const isAdmin = computed(() => userStore.isAdmin)

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dateRange = ref(null)

// 查询参数
const queryParams = reactive({
  orderNo: '',
  status: undefined,
  startDate: '',
  endDate: '',
  pageNum: 1,
  pageSize: 10
})

// 详情对话框
const detailVisible = ref(false)
const detailData = ref({})

/**
 * 订单状态文字映射
 */
function orderStatusText(status) {
  const map = { 0: '待支付', 1: '待接单', 2: '制作中', 3: '配送中', 4: '已完成', 5: '已取消' }
  return map[status] || '未知'
}

/**
 * 订单状态标签颜色映射
 */
function orderStatusTag(status) {
  const map = { 0: 'info', 1: '', 2: 'warning', 3: 'success', 4: 'success', 5: 'danger' }
  return map[status] || 'info'
}

/** 加载订单列表 */
async function loadData() {
  // 处理日期范围
  if (dateRange.value && dateRange.value.length === 2) {
    queryParams.startDate = dateRange.value[0]
    queryParams.endDate = dateRange.value[1]
  } else {
    queryParams.startDate = ''
    queryParams.endDate = ''
  }
  loading.value = true
  try {
    const params = { ...queryParams }
    if (!isAdmin.value && userStore.merchantId) {
      params.merchantId = userStore.merchantId
    }
    const res = await getOrderList(params)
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
  queryParams.orderNo = ''
  queryParams.status = undefined
  dateRange.value = null
  queryParams.pageNum = 1
  loadData()
}

/** 查看订单详情 */
async function handleDetail(row) {
  try {
    const res = await getOrderDetail(row.id)
    detailData.value = res.data || row
  } catch {
    detailData.value = row
  }
  detailVisible.value = true
}

/**
 * 执行订单操作（接单/制作/配送/完成/取消）
 */
async function handleAction(row, action) {
  const actionMap = {
    accept: { text: '接单', fn: acceptOrder },
    delivery: { text: '开始配送', fn: startDelivery },
    complete: { text: '完成订单', fn: completeOrder },
    cancel: { text: '取消订单', fn: cancelOrder }
  }
  const { text, fn } = actionMap[action]
  await ElMessageBox.confirm(`确定要${text}吗？`, '提示', { type: 'warning' })
  try {
    await fn(row.id)
    ElMessage.success(`${text}成功`)
    loadData()
  } catch {
    // 错误由拦截器处理
  }
}

onMounted(() => {
  loadData()
})
</script>
