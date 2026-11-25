<template>
  <div class="user-list">
    <!-- 顶部 Tab 切换 -->
    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <el-tab-pane label="系统账号" name="sys" />
      <el-tab-pane label="小程序用户" name="wx" />
    </el-tabs>

    <!-- ========== 系统账号 ========== -->
    <template v-if="activeTab === 'sys'">
      <el-card shadow="never" class="search-form">
        <el-form :model="sysQuery" inline>
          <el-form-item label="用户名">
            <el-input v-model="sysQuery.username" placeholder="请输入用户名" clearable style="width: 180px" />
          </el-form-item>
          <el-form-item label="角色">
            <el-select v-model="sysQuery.roleId" placeholder="全部角色" clearable style="width: 160px">
              <el-option v-for="role in roleOptions" :key="role.id" :label="role.roleName" :value="role.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="sysQuery.status" placeholder="全部状态" clearable style="width: 120px">
              <el-option label="正常" :value="1" />
              <el-option label="禁用" :value="0" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSysSearch">
              <el-icon><Search /></el-icon>搜索
            </el-button>
            <el-button @click="resetSysQuery">
              <el-icon><Refresh /></el-icon>重置
            </el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <el-card shadow="never" style="margin-top: 12px">
        <el-table :data="sysTableData" v-loading="sysLoading" border stripe>
          <el-table-column prop="username" label="用户名" show-overflow-tooltip />
          <el-table-column prop="nickname" label="昵称" show-overflow-tooltip />
          <el-table-column prop="phone" label="手机号" show-overflow-tooltip />
          <el-table-column prop="email" label="邮箱" show-overflow-tooltip />
          <el-table-column prop="roleName" label="角色" width="120">
            <template #default="{ row }">
              <el-tag v-if="row.roleName" :type="row.roleId === 1 ? 'danger' : 'warning'">
                {{ row.roleName }}
              </el-tag>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
                {{ row.status === 1 ? '正常' : '已禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" show-overflow-tooltip>
            <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="120">
            <template #default="{ row }">
              <el-button v-if="row.status === 1" type="danger" link size="small" @click="handleSysToggle(row, 0)">禁用</el-button>
              <el-button v-else type="success" link size="small" @click="handleSysToggle(row, 1)">启用</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div class="pagination-container">
          <el-pagination
            v-model:current-page="sysQuery.pageNum"
            v-model:page-size="sysQuery.pageSize"
            :page-sizes="[10, 20, 50]"
            :total="sysTotal"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="loadSysData"
            @current-change="loadSysData"
          />
        </div>
      </el-card>
    </template>

    <!-- ========== 小程序用户 ========== -->
    <template v-if="activeTab === 'wx'">
      <el-card shadow="never" class="search-form">
        <el-form :model="wxQuery" inline>
          <el-form-item label="昵称">
            <el-input v-model="wxQuery.nickname" placeholder="请输入昵称" clearable style="width: 200px" />
          </el-form-item>
          <el-form-item label="手机号">
            <el-input v-model="wxQuery.phone" placeholder="请输入手机号" clearable style="width: 200px" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleWxSearch">
              <el-icon><Search /></el-icon>搜索
            </el-button>
            <el-button @click="resetWxQuery">
              <el-icon><Refresh /></el-icon>重置
            </el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <el-card shadow="never" style="margin-top: 12px">
        <el-table :data="wxTableData" v-loading="wxLoading" border stripe>
          <el-table-column prop="avatar" label="头像" width="80">
            <template #default="{ row }">
              <el-avatar :size="36" :src="getImageUrl(row.avatar)">
                <el-icon><UserFilled /></el-icon>
              </el-avatar>
            </template>
          </el-table-column>
          <el-table-column prop="nickname" label="昵称" show-overflow-tooltip />
          <el-table-column prop="phone" label="手机号" show-overflow-tooltip />
          <el-table-column prop="gender" label="性别" width="80">
            <template #default="{ row }">
              {{ row.gender === 1 ? '男' : row.gender === 2 ? '女' : '未知' }}
            </template>
          </el-table-column>
          <el-table-column prop="balance" label="余额" width="110">
            <template #default="{ row }">
              <span style="color: #1890ff; font-weight: bold;">¥{{ row.balance ?? '0.00' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
                {{ row.status === 1 ? '正常' : '已禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="注册时间" show-overflow-tooltip>
            <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="180">
            <template #default="{ row }">
              <el-button type="primary" link size="small" @click="handleViewOrders(row)">查看订单</el-button>
              <el-button v-if="row.status === 1" type="danger" link size="small" @click="handleWxToggle(row, 0)">禁用</el-button>
              <el-button v-else type="success" link size="small" @click="handleWxToggle(row, 1)">启用</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div class="pagination-container">
          <el-pagination
            v-model:current-page="wxQuery.pageNum"
            v-model:page-size="wxQuery.pageSize"
            :page-sizes="[10, 20, 50]"
            :total="wxTotal"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="loadWxData"
            @current-change="loadWxData"
          />
        </div>
      </el-card>
    </template>

    <!-- 用户订单对话框 -->
    <el-dialog :title="`${currentUser.nickname || ''}的订单记录`" v-model="orderVisible" width="750px">
      <el-table :data="userOrders" border size="small">
        <el-table-column prop="orderNo" label="订单号" show-overflow-tooltip />
        <el-table-column prop="totalAmount" label="金额">
          <template #default="{ row }">¥{{ row.totalAmount }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag size="small">{{ orderStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" show-overflow-tooltip>
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getSysUserList, toggleSysUserStatus, getRoleList, getUserList, toggleUserStatus, getUserOrders } from '@/api/user'
import { formatDateTime } from '@/utils/dateFormat'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, UserFilled } from '@element-plus/icons-vue'

const activeTab = ref('sys')
const roleOptions = ref([])

// ========== 系统账号 ==========
const sysLoading = ref(false)
const sysTableData = ref([])
const sysTotal = ref(0)
const sysQuery = reactive({
  username: '',
  roleId: undefined,
  status: undefined,
  pageNum: 1,
  pageSize: 10
})

async function loadRoles() {
  try {
    const res = await getRoleList()
    roleOptions.value = res.data || []
  } catch { roleOptions.value = [] }
}

async function loadSysData() {
  sysLoading.value = true
  try {
    const params = { ...sysQuery }
    if (params.roleId === undefined || params.roleId === '') delete params.roleId
    if (params.status === undefined || params.status === '') delete params.status
    const res = await getSysUserList(params)
    sysTableData.value = res.data?.list || res.data?.records || []
    sysTotal.value = res.data?.total || 0
  } catch { sysTableData.value = [] }
  finally { sysLoading.value = false }
}

function handleSysSearch() { sysQuery.pageNum = 1; loadSysData() }

function resetSysQuery() {
  sysQuery.username = ''
  sysQuery.roleId = undefined
  sysQuery.status = undefined
  sysQuery.pageNum = 1
  loadSysData()
}

async function handleSysToggle(row, status) {
  const text = status === 1 ? '启用' : '禁用'
  await ElMessageBox.confirm(`确定要${text}用户「${row.username}」吗？`, '提示', { type: 'warning' })
  try {
    await toggleSysUserStatus(row.id, status)
    ElMessage.success(`已${text}`)
    loadSysData()
  } catch { /* 拦截器处理 */ }
}

// ========== 小程序用户 ==========
const wxLoading = ref(false)
const wxTableData = ref([])
const wxTotal = ref(0)
const wxQuery = reactive({
  nickname: '',
  phone: '',
  pageNum: 1,
  pageSize: 10
})

const orderVisible = ref(false)
const currentUser = ref({})
const userOrders = ref([])

function getImageUrl(path) {
  if (!path) return ''
  if (path.startsWith('http')) return path
  return `http://localhost:8082${path}`
}

function orderStatusText(status) {
  const map = { 0: '待支付', 1: '待接单', 2: '制作中', 3: '配送中', 4: '已完成', 5: '已取消' }
  return map[status] || '未知'
}

async function loadWxData() {
  wxLoading.value = true
  try {
    const res = await getUserList(wxQuery)
    wxTableData.value = res.data?.records || res.data?.list || []
    wxTotal.value = res.data?.total || 0
  } catch { wxTableData.value = [] }
  finally { wxLoading.value = false }
}

function handleWxSearch() { wxQuery.pageNum = 1; loadWxData() }

function resetWxQuery() {
  wxQuery.nickname = ''
  wxQuery.phone = ''
  wxQuery.pageNum = 1
  loadWxData()
}

async function handleViewOrders(row) {
  currentUser.value = row
  try {
    const res = await getUserOrders(row.id, { pageNum: 1, pageSize: 50 })
    userOrders.value = res.data?.records || res.data?.list || []
  } catch { userOrders.value = [] }
  orderVisible.value = true
}

async function handleWxToggle(row, status) {
  const text = status === 1 ? '启用' : '禁用'
  await ElMessageBox.confirm(`确定要${text}该用户吗？`, '提示', { type: 'warning' })
  try {
    await toggleUserStatus(row.id, status)
    ElMessage.success(`已${text}`)
    loadWxData()
  } catch { /* 拦截器处理 */ }
}

// ========== Tab 切换 ==========
function handleTabChange(tab) {
  if (tab === 'sys' && sysTableData.value.length === 0) loadSysData()
  if (tab === 'wx' && wxTableData.value.length === 0) loadWxData()
}

onMounted(() => {
  loadRoles()
  loadSysData()
})
</script>
