<template>
  <!-- 评价管理页面 -->
  <div class="review-list">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-form">
      <el-form :model="queryParams" inline>
        <el-form-item label="评分">
          <el-select v-model="queryParams.rating" placeholder="请选择评分" clearable style="width: 200px">
            <el-option label="5星" :value="5" />
            <el-option label="4星" :value="4" />
            <el-option label="3星" :value="3" />
            <el-option label="2星" :value="2" />
            <el-option label="1星" :value="1" />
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
      <!-- 评价表格 -->
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="userNickname" label="用户昵称" show-overflow-tooltip />
        <el-table-column prop="rating" label="评分">
          <template #default="{ row }">
            <el-rate v-model="row.rating" disabled text-color="#1890ff" />
          </template>
        </el-table-column>
        <el-table-column prop="content" label="评价内容" show-overflow-tooltip />
        <el-table-column prop="reply" label="商家回复" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row.reply">{{ row.reply }}</span>
            <el-tag v-else type="info" size="small">未回复</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="评价时间" show-overflow-tooltip>
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" min-width="120">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleReply(row)">
              {{ row.reply ? '修改回复' : '回复' }}
            </el-button>
            <el-popconfirm v-if="isAdmin" title="确定要删除该评价吗？" @confirm="handleDelete(row.id)">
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

    <!-- 回复对话框 -->
    <el-dialog title="回复评价" v-model="replyVisible" width="500px" destroy-on-close>
      <div style="margin-bottom: 12px">
        <p><strong>用户评价：</strong>{{ currentReview.content }}</p>
        <p style="margin-top: 4px; color: #909399">
          <el-rate :model-value="currentReview.rating" disabled text-color="#1890ff" />
        </p>
      </div>
      <el-input
        v-model="replyContent"
        type="textarea"
        :rows="4"
        placeholder="请输入回复内容"
      />
      <template #footer>
        <el-button @click="replyVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReply" :loading="replyLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { getReviewList, replyReview, deleteReview } from '@/api/review'
import { formatDateTime } from '@/utils/dateFormat'
import { ElMessage } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const isAdmin = computed(() => userStore.isAdmin)

const loading = ref(false)
const replyLoading = ref(false)
const tableData = ref([])
const total = ref(0)

// 查询参数
const queryParams = reactive({
  rating: undefined,
  pageNum: 1,
  pageSize: 10
})

// 回复对话框
const replyVisible = ref(false)
const currentReview = ref({})
const replyContent = ref('')

/** 加载评价列表 */
async function loadData() {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (!isAdmin.value && userStore.merchantId) {
      params.merchantId = userStore.merchantId
    }
    const res = await getReviewList(params)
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
  queryParams.rating = undefined
  queryParams.pageNum = 1
  loadData()
}

/** 打开回复对话框 */
function handleReply(row) {
  currentReview.value = row
  replyContent.value = row.reply || ''
  replyVisible.value = true
}

/** 提交回复 */
async function submitReply() {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  replyLoading.value = true
  try {
    await replyReview({ id: currentReview.value.id, reply: replyContent.value })
    ElMessage.success('回复成功')
    replyVisible.value = false
    loadData()
  } finally {
    replyLoading.value = false
  }
}

/** 删除评价 */
async function handleDelete(id) {
  try {
    await deleteReview(id)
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
