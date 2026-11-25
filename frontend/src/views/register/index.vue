<template>
  <div class="register-page">
    <div class="register-left">
      <div class="brand-area">
        <div class="brand-top">
          <h1>外卖点餐系统</h1>
          <p>入驻平台，开启线上运营</p>
        </div>
        <div class="brand-features">
          <div class="feature-item">
            <span class="dot"></span>
            <span>快速开店，轻松上架菜品</span>
          </div>
          <div class="feature-item">
            <span class="dot"></span>
            <span>订单自动化流转，降低人工成本</span>
          </div>
          <div class="feature-item">
            <span class="dot"></span>
            <span>营销工具助力销量增长</span>
          </div>
        </div>
      </div>
    </div>

    <div class="register-right">
      <div class="form-wrapper">
        <h2>商家注册</h2>
        <p class="form-desc">填写以下信息完成入驻</p>

        <el-form ref="registerFormRef" :model="registerForm" :rules="registerRules" size="large" label-width="0">
          <div class="form-section">
            <span class="section-label">账号信息</span>
            <el-form-item prop="username">
              <el-input v-model="registerForm.username" placeholder="用户名（3-20个字符）" :prefix-icon="User" />
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="registerForm.password" type="password" placeholder="密码（6-20个字符）" :prefix-icon="Lock" show-password />
            </el-form-item>
            <el-form-item prop="confirmPassword">
              <el-input v-model="registerForm.confirmPassword" type="password" placeholder="确认密码" :prefix-icon="Lock" show-password />
            </el-form-item>
          </div>

          <div class="form-section">
            <span class="section-label">商家信息</span>
            <el-form-item prop="nickname">
              <el-input v-model="registerForm.nickname" placeholder="联系人姓名" :prefix-icon="UserFilled" />
            </el-form-item>
            <el-form-item prop="phone">
              <el-input v-model="registerForm.phone" placeholder="手机号" :prefix-icon="Phone" />
            </el-form-item>
            <el-form-item prop="storeName">
              <el-input v-model="registerForm.storeName" placeholder="店铺名称" :prefix-icon="Shop" />
            </el-form-item>
            <el-form-item prop="storeAddress">
              <el-input v-model="registerForm.storeAddress" placeholder="店铺地址" :prefix-icon="Location" />
            </el-form-item>
          </div>

          <el-form-item>
            <el-button type="primary" class="submit-btn" :loading="loading" @click="handleRegister">提交注册</el-button>
          </el-form-item>
        </el-form>

        <div class="form-footer">
          已有账号？<router-link to="/login">返回登录</router-link>
        </div>
      </div>
      <div class="copyright">© 2026 外卖点餐系统 All Rights Reserved</div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock, UserFilled, Phone, Shop, Location } from '@element-plus/icons-vue'
import { register } from '@/api/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const registerFormRef = ref(null)
const loading = ref(false)

const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  nickname: '',
  phone: '',
  storeName: '',
  storeAddress: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为3-20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  nickname: [{ required: true, message: '请输入联系人姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  storeName: [{ required: true, message: '请输入店铺名称', trigger: 'blur' }],
  storeAddress: [{ required: true, message: '请输入店铺地址', trigger: 'blur' }]
}

const handleRegister = async () => {
  if (!registerFormRef.value) return
  try {
    await registerFormRef.value.validate()
  } catch {
    return
  }
  loading.value = true
  try {
    await register(registerForm)
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (error) {
    console.error('注册失败：', error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-page {
  width: 100%;
  height: 100vh;
  display: flex;
}

.register-left {
  flex: 1;
  background: url('@/assets/login-bg.jpg') center/cover no-repeat;
  position: relative;
  display: flex;
  align-items: flex-end;
  padding: 60px;
}

.register-left::before {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(
    to top,
    rgba(0, 0, 0, 0.72) 0%,
    rgba(0, 0, 0, 0.35) 40%,
    rgba(0, 0, 0, 0.15) 100%
  );
}

.brand-area {
  position: relative;
  z-index: 1;
  color: #fff;
  max-width: 460px;
}

.brand-top h1 {
  font-size: 34px;
  font-weight: 700;
  margin: 0 0 10px;
  letter-spacing: 2px;
}

.brand-top p {
  font-size: 16px;
  opacity: 0.8;
  margin: 0 0 32px;
  letter-spacing: 1px;
}

.brand-features {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  opacity: 0.85;
}

.dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #fff;
  flex-shrink: 0;
}

.register-right {
  width: 500px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  background: #fff;
  padding: 40px 50px;
  position: relative;
  overflow-y: auto;
}

.form-wrapper {
  width: 100%;
  max-width: 380px;
}

.form-wrapper h2 {
  font-size: 26px;
  font-weight: 600;
  color: #1d2129;
  margin: 0 0 8px;
}

.form-desc {
  font-size: 14px;
  color: #86909c;
  margin: 0 0 28px;
}

.form-section {
  margin-bottom: 8px;
}

.section-label {
  display: inline-block;
  font-size: 13px;
  color: #4e5969;
  font-weight: 600;
  margin-bottom: 12px;
  padding-left: 2px;
}

.submit-btn {
  width: 100%;
  height: 44px;
  font-size: 15px;
  border-radius: 6px;
  letter-spacing: 2px;
}

.form-footer {
  text-align: center;
  font-size: 14px;
  color: #86909c;
  margin-top: 20px;
}

.form-footer a {
  color: #1890ff;
  text-decoration: none;
  font-weight: 500;
}

.form-footer a:hover {
  color: #40a9ff;
}

.copyright {
  position: absolute;
  bottom: 24px;
  font-size: 12px;
  color: #c9cdd4;
}
</style>
