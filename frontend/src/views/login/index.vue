<template>
  <div class="login-page">
    <div class="login-left">
      <div class="brand-area">
        <div class="brand-top">
          <h1>外卖点餐系统</h1>
          <p>高效管理，便捷运营</p>
        </div>
        <div class="brand-features">
          <div class="feature-item">
            <span class="dot"></span>
            <span>实时订单管理，掌控全局</span>
          </div>
          <div class="feature-item">
            <span class="dot"></span>
            <span>多维度数据分析与统计</span>
          </div>
          <div class="feature-item">
            <span class="dot"></span>
            <span>商家入驻与菜品管理一站式操作</span>
          </div>
        </div>
      </div>
    </div>

    <div class="login-right">
      <div class="form-wrapper">
        <h2>欢迎登录</h2>
        <p class="form-desc">请输入您的账号信息</p>

        <el-form ref="loginFormRef" :model="loginForm" :rules="loginRules" size="large" @keyup.enter="handleLogin">
          <el-form-item prop="username">
            <el-input v-model="loginForm.username" placeholder="用户名" :prefix-icon="User" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="loginForm.password" type="password" placeholder="密码" :prefix-icon="Lock" show-password />
          </el-form-item>
          <div class="form-extra">
            <el-checkbox v-model="rememberMe">记住我</el-checkbox>
          </div>
          <el-form-item>
            <el-button type="primary" class="submit-btn" :loading="loading" @click="handleLogin">登 录</el-button>
          </el-form-item>
        </el-form>

        <div class="form-footer">
          还没有账号？<router-link to="/register">立即注册</router-link>
        </div>
      </div>
      <div class="copyright">© 2026 外卖点餐系统 All Rights Reserved</div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const loginFormRef = ref(null)
const loading = ref(false)
const rememberMe = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  if (!loginFormRef.value) return
  try {
    await loginFormRef.value.validate()
  } catch {
    return
  }
  loading.value = true
  try {
    await userStore.login(loginForm)
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (error) {
    console.error('登录失败：', error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  width: 100%;
  height: 100vh;
  display: flex;
}

.login-left {
  flex: 1;
  background: url('@/assets/login-bg.jpg') center/cover no-repeat;
  position: relative;
  display: flex;
  align-items: flex-end;
  padding: 60px;
}

.login-left::before {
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

.login-right {
  width: 460px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  background: #fff;
  padding: 60px 50px;
  position: relative;
}

.form-wrapper {
  width: 100%;
  max-width: 340px;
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
  margin: 0 0 36px;
}

.form-extra {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.submit-btn {
  width: 100%;
  height: 44px;
  font-size: 15px;
  border-radius: 6px;
  letter-spacing: 4px;
}

.form-footer {
  text-align: center;
  font-size: 14px;
  color: #86909c;
  margin-top: 24px;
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
