<template>
  <!-- 菜单管理页面 - 树形表格展示，隐藏"菜单管理"(id=19) -->
  <div class="menu-manage">
    <el-card shadow="never">
      <div style="margin-bottom: 12px">
        <el-button type="primary" @click="handleAdd(null)">
          <el-icon><Plus /></el-icon>新增菜单
        </el-button>
        <el-button @click="toggleExpandAll">
          {{ isExpandAll ? '全部折叠' : '全部展开' }}
        </el-button>
      </div>

      <!-- 菜单树形表格 -->
      <el-table
        v-if="refreshTable"
        :data="filteredMenuData"
        v-loading="loading"
        row-key="id"
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
        :default-expand-all="isExpandAll"
        border
        stripe
      >
        <el-table-column prop="name" label="菜单名称" show-overflow-tooltip />
        <el-table-column prop="icon" label="图标">
          <template #default="{ row }">
            <el-icon v-if="row.icon"><component :is="row.icon" /></el-icon>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路由路径" show-overflow-tooltip />
        <el-table-column prop="component" label="组件路径" show-overflow-tooltip />
        <el-table-column prop="sortOrder" label="排序" />
        <el-table-column prop="visible" label="是否显示">
          <template #default="{ row }">
            <el-tag :type="row.visible === 1 ? 'success' : 'info'">
              {{ row.visible === 1 ? '显示' : '隐藏' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="180">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleAdd(row)">新增子菜单</el-button>
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-popconfirm title="确定要删除该菜单吗？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button type="danger" link size="small">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="90px">
        <el-form-item label="上级菜单">
          <el-tree-select
            v-model="form.parentId"
            :data="menuTreeOptions"
            :props="{ label: 'name', value: 'id', children: 'children' }"
            placeholder="选择上级菜单（留空为顶级）"
            check-strictly
            clearable
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="菜单名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入菜单名称" />
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="form.icon" placeholder="请输入图标名称（如 Odometer）" />
        </el-form-item>
        <el-form-item label="路由路径">
          <el-input v-model="form.path" placeholder="请输入路由路径（如 /dashboard）" />
        </el-form-item>
        <el-form-item label="组件路径">
          <el-input v-model="form.component" placeholder="请输入组件路径（如 dashboard/index）" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="是否显示">
              <el-radio-group v-model="form.visible">
                <el-radio :value="1">显示</el-radio>
                <el-radio :value="0">隐藏</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-radio-group v-model="form.status">
                <el-radio :value="1">正常</el-radio>
                <el-radio :value="0">停用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { getMenuList, addMenu, updateMenu, deleteMenu } from '@/api/menu'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

const loading = ref(false)
const submitLoading = ref(false)
const menuData = ref([])         // 完整菜单数据
const isExpandAll = ref(true)    // 是否全部展开
const refreshTable = ref(true)   // 用于强制刷新表格

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('新增菜单')
const formRef = ref(null)

// 表单数据
const form = reactive({
  id: undefined,
  parentId: undefined,
  name: '',
  icon: '',
  path: '',
  component: '',
  sortOrder: 0,
  visible: 1,
  status: 1
})

const formRules = {
  name: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }]
}

/**
 * 过滤掉"菜单管理"(id=19) 及其子节点
 * 在表格中不展示菜单管理选项
 */
const filteredMenuData = computed(() => {
  return filterMenuById(menuData.value, 19)
})

/**
 * 菜单树下拉选项（也需要排除 id=19）
 */
const menuTreeOptions = computed(() => {
  const filtered = filterMenuById(menuData.value, 19)
  return [{ id: 0, name: '顶级菜单', children: filtered }]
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

/** 加载菜单列表 */
async function loadData() {
  loading.value = true
  try {
    const res = await getMenuList()
    menuData.value = res.data || []
  } catch {
    menuData.value = []
  } finally {
    loading.value = false
  }
}

/** 切换全部展开/折叠 */
async function toggleExpandAll() {
  isExpandAll.value = !isExpandAll.value
  refreshTable.value = false
  await nextTick()
  refreshTable.value = true
}

/** 打开新增对话框 */
function handleAdd(row) {
  dialogTitle.value = '新增菜单'
  resetForm()
  if (row) {
    form.parentId = row.id
  }
  dialogVisible.value = true
}

/** 打开编辑对话框 */
function handleEdit(row) {
  dialogTitle.value = '编辑菜单'
  Object.assign(form, {
    id: row.id,
    parentId: row.parentId || undefined,
    name: row.name,
    icon: row.icon || '',
    path: row.path || '',
    component: row.component || '',
    sortOrder: row.sortOrder || 0,
    visible: row.visible,
    status: row.status
  })
  dialogVisible.value = true
}

function resetForm() {
  form.id = undefined
  form.parentId = undefined
  form.name = ''
  form.icon = ''
  form.path = ''
  form.component = ''
  form.sortOrder = 0
  form.visible = 1
  form.status = 1
}

/** 提交表单 */
async function submitForm() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      if (form.id) {
        await updateMenu(form)
        ElMessage.success('编辑成功')
      } else {
        await addMenu(form)
        ElMessage.success('新增成功')
      }
      dialogVisible.value = false
      loadData()
    } finally {
      submitLoading.value = false
    }
  })
}

/** 删除菜单 */
async function handleDelete(id) {
  try {
    await deleteMenu(id)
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
