<template>
  <!-- 角色管理页面 -->
  <div class="role-manage">
    <!-- 列表区域 -->
    <el-card shadow="never">
      <div style="margin-bottom: 12px">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>新增角色
        </el-button>
      </div>

      <!-- 角色表格 -->
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="roleName" label="角色名称" show-overflow-tooltip />
        <el-table-column prop="roleKey" label="角色标识" show-overflow-tooltip />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" show-overflow-tooltip>
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" min-width="180">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="primary" link size="small" @click="handleAssignMenus(row)">分配菜单</el-button>
            <el-popconfirm title="确定要删除该角色吗？" @confirm="handleDelete(row.id)">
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

    <!-- 新增/编辑角色对话框 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="80px">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="form.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色标识" prop="roleKey">
          <el-input v-model="form.roleKey" placeholder="请输入角色标识（如 admin）" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入角色描述" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">正常</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>

    <!-- 分配菜单对话框 -->
    <el-dialog title="分配菜单权限" v-model="menuDialogVisible" width="500px" destroy-on-close>
      <p style="margin-bottom: 12px; color: #909399">
        当前角色：<strong style="color: #303133">{{ currentRole.roleName }}</strong>
      </p>
      <el-tree
        ref="menuTreeRef"
        :data="filteredMenuTree"
        :props="{ label: 'name', children: 'children' }"
        show-checkbox
        node-key="id"
        :default-checked-keys="checkedMenuIds"
        :default-expand-all="true"
      />
      <template #footer>
        <el-button @click="menuDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitMenuAssign" :loading="menuLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { getRoleList, addRole, updateRole, deleteRole, getRoleMenus, saveRoleMenus } from '@/api/role'
import { getAllMenus } from '@/api/menu'
import { formatDateTime } from '@/utils/dateFormat'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

const loading = ref(false)
const submitLoading = ref(false)
const menuLoading = ref(false)
const tableData = ref([])
const total = ref(0)

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

// 角色对话框
const dialogVisible = ref(false)
const dialogTitle = ref('新增角色')
const formRef = ref(null)

// 菜单分配对话框
const menuDialogVisible = ref(false)
const menuTreeRef = ref(null)
const allMenuTree = ref([])       // 所有菜单树
const checkedMenuIds = ref([])    // 当前角色已勾选的菜单ID
const currentRole = ref({})       // 当前操作的角色

// 表单数据
const form = reactive({
  id: undefined,
  roleName: '',
  roleKey: '',
  description: '',
  status: 1
})

const formRules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleKey: [{ required: true, message: '请输入角色标识', trigger: 'blur' }]
}

/**
 * 过滤掉"菜单管理"(id=19) 的菜单树
 * 分配菜单时不展示菜单管理选项
 */
const filteredMenuTree = computed(() => {
  return filterMenuById(allMenuTree.value, 19)
})

/**
 * 递归过滤指定 id 的菜单节点
 */
function filterMenuById(menus, excludeId) {
  if (!menus) return []
  return menus
    .filter((m) => m.id !== excludeId)
    .map((m) => ({
      ...m,
      children: m.children ? filterMenuById(m.children, excludeId) : []
    }))
}

/** 加载角色列表（兼容数组和分页两种响应格式） */
async function loadData() {
  loading.value = true
  try {
    const res = await getRoleList(queryParams)
    if (Array.isArray(res.data)) {
      tableData.value = res.data
      total.value = res.data.length
    } else {
      tableData.value = res.data?.records || res.data?.list || []
      total.value = res.data?.total || 0
    }
  } catch {
    tableData.value = []
  } finally {
    loading.value = false
  }
}

function handleAdd() {
  dialogTitle.value = '新增角色'
  resetForm()
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑角色'
  Object.assign(form, {
    id: row.id,
    roleName: row.roleName,
    roleKey: row.roleKey,
    description: row.description || '',
    status: row.status
  })
  dialogVisible.value = true
}

function resetForm() {
  form.id = undefined
  form.roleName = ''
  form.roleKey = ''
  form.description = ''
  form.status = 1
}

/** 提交角色表单 */
async function submitForm() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      if (form.id) {
        await updateRole(form)
        ElMessage.success('编辑成功')
      } else {
        await addRole(form)
        ElMessage.success('新增成功')
      }
      dialogVisible.value = false
      loadData()
    } finally {
      submitLoading.value = false
    }
  })
}

/** 删除角色 */
async function handleDelete(id) {
  try {
    await deleteRole(id)
    ElMessage.success('删除成功')
    loadData()
  } catch {
    // 错误由拦截器处理
  }
}

/**
 * 打开分配菜单对话框
 * 加载全部菜单树和当前角色已拥有的菜单
 */
async function handleAssignMenus(row) {
  currentRole.value = row
  try {
    // 并行加载菜单树和角色已分配菜单
    const [menuRes, roleMenuRes] = await Promise.all([
      getAllMenus(),
      getRoleMenus(row.id)
    ])
    allMenuTree.value = menuRes.data || []
    checkedMenuIds.value = roleMenuRes.data || []
  } catch {
    allMenuTree.value = []
    checkedMenuIds.value = []
  }
  menuDialogVisible.value = true
}

/**
 * 提交菜单分配
 * 获取树组件中勾选的节点和半选节点的 ID
 */
async function submitMenuAssign() {
  menuLoading.value = true
  try {
    const tree = menuTreeRef.value
    // 获取勾选和半勾选的节点ID（半勾选表示该父菜单需要保留）
    const checkedKeys = tree.getCheckedKeys()
    const halfCheckedKeys = tree.getHalfCheckedKeys()
    const menuIds = [...checkedKeys, ...halfCheckedKeys]
    await saveRoleMenus(currentRole.value.id, menuIds)
    ElMessage.success('菜单分配成功')
    menuDialogVisible.value = false
  } finally {
    menuLoading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>
