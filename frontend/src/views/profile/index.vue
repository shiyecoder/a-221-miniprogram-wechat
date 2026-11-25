<template>
  <!-- 个人中心页面 - 头像上传、个人信息编辑、修改密码 -->
  <div class="profile-page">
    <el-row :gutter="16">
      <!-- 左侧：头像和基本信息 -->
      <el-col :span="8">
        <el-card shadow="never">
          <template #header>
            <span style="font-weight: 600">个人头像</span>
          </template>
          <div class="avatar-section">
            <!-- 头像展示 -->
            <el-avatar :size="100" :src="avatarUrl" class="profile-avatar">
              <el-icon :size="40"><UserFilled /></el-icon>
            </el-avatar>

            <!-- 头像上传按钮 -->
            <el-upload
              class="avatar-uploader"
              :action="uploadUrl"
              :headers="uploadHeaders"
              :show-file-list="false"
              :on-success="handleAvatarSuccess"
              :before-upload="beforeAvatarUpload"
              accept="image/*"
            >
              <el-button type="primary" size="small" style="margin-top: 16px">
                <el-icon><Upload /></el-icon>更换头像
              </el-button>
            </el-upload>

            <p class="avatar-tip">支持 jpg、png 格式，文件大小不超过 2MB</p>
          </div>

          <!-- 账号信息 -->
          <el-descriptions :column="1" border style="margin-top: 20px">
            <el-descriptions-item label="用户名">{{ userStore.username }}</el-descriptions-item>
            <el-descriptions-item label="角色">{{ userStore.userInfo.roleName || '普通用户' }}</el-descriptions-item>
            <el-descriptions-item label="注册时间">{{ formatDateTime(userStore.userInfo.createTime) }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>

      <!-- 右侧：编辑信息和修改密码 -->
      <el-col :span="16">
        <!-- 个人信息表单 -->
        <el-card shadow="never" style="margin-bottom: 16px">
          <template #header>
            <span style="font-weight: 600">基本资料</span>
          </template>
          <el-form ref="infoFormRef" :model="infoForm" :rules="infoRules" label-width="80px" style="max-width: 500px">
            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="infoForm.nickname" placeholder="请输入昵称" />
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="infoForm.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="infoForm.email" placeholder="请输入邮箱" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveInfo" :loading="infoLoading">保存修改</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <!-- 修改密码 -->
        <el-card shadow="never">
          <template #header>
            <span style="font-weight: 600">修改密码</span>
          </template>
          <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="80px" style="max-width: 500px">
            <el-form-item label="旧密码" prop="oldPassword">
              <el-input v-model="pwdForm.oldPassword" type="password" placeholder="请输入旧密码" show-password />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="pwdForm.newPassword" type="password" placeholder="请输入新密码" show-password />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="pwdForm.confirmPassword" type="password" placeholder="请确认新密码" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="savePassword" :loading="pwdLoading">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import { updateProfile, changePassword } from '@/api/auth'
import { formatDateTime } from '@/utils/dateFormat'
import { ElMessage } from 'element-plus'
import { UserFilled, Upload } from '@element-plus/icons-vue'

const userStore = useUserStore()

// 文件上传配置
const uploadUrl = 'http://localhost:8082/api/sys-user/avatar'
const uploadHeaders = { Authorization: 'Bearer ' + (localStorage.getItem('token') || '') }

// 头像地址（从 Store 读取，保持全局同步）
const avatarUrl = computed(() => {
  if (userStore.avatar) {
    if (userStore.avatar.startsWith('http')) return userStore.avatar
    return `http://localhost:8082${userStore.avatar}`
  }
  return ''
})

// 个人信息表单
const infoFormRef = ref(null)
const infoLoading = ref(false)
const infoForm = reactive({
  nickname: '',
  phone: '',
  email: ''
})

const infoRules = {
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

// 修改密码表单
const pwdFormRef = ref(null)
const pwdLoading = ref(false)
const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

/** 确认密码校验 */
const validateConfirm = (rule, value, callback) => {
  if (value !== pwdForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

/**
 * 初始化个人信息表单
 * 从 Pinia Store 中读取当前用户信息填充
 */
function initInfoForm() {
  infoForm.nickname = userStore.userInfo.nickname || ''
  infoForm.phone = userStore.userInfo.phone || ''
  infoForm.email = userStore.userInfo.email || ''
}

/**
 * 头像上传前校验
 * 限制图片格式和大小
 */
function beforeAvatarUpload(file) {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isImage) {
    ElMessage.error('只能上传图片文件！')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB！')
    return false
  }
  return true
}

/**
 * 头像上传成功回调
 * 更新 Store 中的头像，同步到顶部导航栏
 */
function handleAvatarSuccess(response) {
  if (response.code === 200) {
    const avatarPath = response.data
    userStore.setAvatar(avatarPath)
    ElMessage.success('头像更新成功')
  } else {
    ElMessage.error('头像上传失败')
  }
}

/**
 * 保存个人信息
 */
async function saveInfo() {
  if (!infoFormRef.value) return
  await infoFormRef.value.validate(async (valid) => {
    if (!valid) return
    infoLoading.value = true
    try {
      await updateProfile(infoForm)
      // 更新 Store 中的用户信息
      userStore.setUserInfo(infoForm)
      ElMessage.success('个人信息保存成功')
    } catch {
      // 错误由拦截器处理
    } finally {
      infoLoading.value = false
    }
  })
}

/**
 * 修改密码
 */
async function savePassword() {
  if (!pwdFormRef.value) return
  await pwdFormRef.value.validate(async (valid) => {
    if (!valid) return
    pwdLoading.value = true
    try {
      await changePassword(pwdForm)
      ElMessage.success('密码修改成功')
      // 清空密码表单
      pwdForm.oldPassword = ''
      pwdForm.newPassword = ''
      pwdForm.confirmPassword = ''
    } catch {
      // 错误由拦截器处理
    } finally {
      pwdLoading.value = false
    }
  })
}

onMounted(() => {
  initInfoForm()
})
</script>

<style scoped>
/* 头像区域居中展示 */
.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16px 0;
}

.profile-avatar {
  background: #1890ff;
}

.avatar-tip {
  margin-top: 10px;
  font-size: 12px;
  color: #909399;
}
</style>
