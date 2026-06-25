<template>
  <div class="login-page">
    <div class="bg-image"></div>

    <div class="login-layout">
      <!-- 左侧品牌区（大屏显示） -->
      <div class="login-brand">
        <div class="brand-icon">
          <svg width="48" height="48" viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg">
            <rect width="48" height="48" rx="12" fill="#d97757"/>
            <path d="M16 28C16 23.5817 19.5817 20 24 20C28.4183 20 32 23.5817 32 28" stroke="#faf9f5" stroke-width="2.5" stroke-linecap="round"/>
            <circle cx="24" cy="18" r="3" fill="#faf9f5"/>
            <path d="M20 32C20 29.7909 21.7909 28 24 28C26.2091 28 28 29.7909 28 32" stroke="#faf9f5" stroke-width="2" stroke-linecap="round"/>
            <circle cx="24" cy="34" r="2" fill="#faf9f5"/>
          </svg>
        </div>
        <h1 class="brand-title">校园失物招领<br />管理系统</h1>
      </div>

      <!-- 右侧登录卡片 -->
      <div class="login-card">
        <div class="card-header">
          <span class="card-accent"></span>
          <h2 class="card-title">欢迎回来</h2>
          <p class="card-subtitle">请登录您的账号继续</p>
        </div>

        <el-tabs v-model="activeMode" stretch class="login-tabs">
          <el-tab-pane label="登录" name="login">
            <el-form
              ref="loginFormRef"
              :model="loginForm"
              :rules="loginRules"
              label-width="0"
              size="large"
              class="login-form"
              @keyup.enter="handleLogin"
            >
              <el-form-item prop="username">
                <el-input v-model="loginForm.username" placeholder="请输入用户名" :prefix-icon="User" />
              </el-form-item>
              <el-form-item prop="password">
                <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" :prefix-icon="Lock" show-password />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="loading" class="login-btn" @click="handleLogin">
                  {{ loading ? '登录中...' : '登录' }}
                </el-button>
              </el-form-item>
            </el-form>
          </el-tab-pane>

          <el-tab-pane label="注册" name="register">
            <el-form
              ref="registerFormRef"
              :model="registerForm"
              :rules="registerRules"
              label-width="0"
              size="large"
              class="login-form"
              @keyup.enter="handleRegister"
            >
              <el-form-item prop="username">
                <el-input v-model="registerForm.username" placeholder="设置用户名" :prefix-icon="User" />
              </el-form-item>
              <el-form-item prop="password">
                <el-input v-model="registerForm.password" type="password" placeholder="设置密码" :prefix-icon="Lock" show-password />
              </el-form-item>
              <el-form-item prop="realName">
                <el-input v-model="registerForm.realName" placeholder="真实姓名" :prefix-icon="User" />
              </el-form-item>
              <el-form-item prop="phone">
                <el-input v-model="registerForm.phone" placeholder="手机号" />
              </el-form-item>
              <el-form-item prop="email">
                <el-input v-model="registerForm.email" placeholder="邮箱（可选）" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="registering" class="login-btn" @click="handleRegister">
                  {{ registering ? '注册中...' : '注册普通用户' }}
                </el-button>
              </el-form-item>
            </el-form>
          </el-tab-pane>
        </el-tabs>

        <div class="login-footer">
          <span>注册账号默认为普通用户，管理员账号由管理员分配。</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { register as registerApi } from '@/api/auth'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const activeMode = ref('login')
const loginFormRef = ref(null)
const registerFormRef = ref(null)
const loading = ref(false)
const registering = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const registerForm = reactive({
  username: '',
  password: '',
  realName: '',
  phone: '',
  email: ''
})

const loginRules = reactive({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 50, message: '用户名长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 50, message: '密码长度在 6 到 50 个字符', trigger: 'blur' }
  ]
})

const registerRules = reactive({
  username: loginRules.username,
  password: loginRules.password,
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [{ type: 'email', message: '请输入正确的邮箱', trigger: 'blur' }]
})

async function handleLogin() {
  if (!loginFormRef.value) return
  const valid = await loginFormRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await userStore.login(loginForm.username, loginForm.password)
    ElMessage.success('登录成功')
    const redirect = route.query.redirect || '/dashboard'
    router.push(redirect)
  } catch (error) {
    ElMessage.error(error?.message || '登录失败，请检查用户名和密码')
  } finally {
    loading.value = false
  }
}

async function handleRegister() {
  if (!registerFormRef.value) return
  const valid = await registerFormRef.value.validate().catch(() => false)
  if (!valid) return

  registering.value = true
  try {
    await registerApi({
      username: registerForm.username,
      password: registerForm.password,
      realName: registerForm.realName,
      phone: registerForm.phone,
      email: registerForm.email || undefined
    })
    ElMessage.success('注册成功，请登录')
    loginForm.username = registerForm.username
    loginForm.password = ''
    activeMode.value = 'login'
    registerFormRef.value.resetFields()
  } catch (error) {
    ElMessage.error(error?.message || '注册失败，请稍后重试')
  } finally {
    registering.value = false
  }
}
</script>

<style>
/* 全局 Element Plus 浅色主题覆写 */
.login-page .el-tabs__header {
  margin: 0 0 24px 0;
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
}

.login-page .el-tabs__nav-wrap::after {
  background-color: transparent;
}

.login-page .el-tabs__item {
  color: rgba(20, 20, 19, 0.45);
  font-family: 'Poppins', Arial, sans-serif;
  font-weight: 500;
  font-size: 15px;
  letter-spacing: 0.02em;
  height: 44px;
  line-height: 44px;
  transition: color 0.3s ease;
}

.login-page .el-tabs__item:hover {
  color: rgba(20, 20, 19, 0.7);
}

.login-page .el-tabs__item.is-active {
  color: #141413;
}

.login-page .el-tabs__active-bar {
  background-color: #d97757;
  height: 2px;
  border-radius: 2px;
}

.login-page .el-form-item {
  margin-bottom: 18px;
}

.login-page .el-input__wrapper {
  background: rgba(255, 255, 255, 0.7);
  box-shadow: 0 0 0 1px rgba(0, 0, 0, 0.06) inset;
  border-radius: 10px;
  padding: 1px 16px;
  transition: box-shadow 0.3s ease, background 0.3s ease;
}

.login-page .el-input__wrapper:hover {
  box-shadow: 0 0 0 1px rgba(0, 0, 0, 0.12) inset;
}

.login-page .el-input__wrapper.is-focus {
  box-shadow: 0 0 0 1px #d97757 inset;
  background: rgba(255, 255, 255, 0.9);
}

.login-page .el-input__inner {
  color: #141413;
  font-family: 'Lora', Georgia, serif;
  font-size: 14px;
  height: 42px;
}

.login-page .el-input__inner::placeholder {
  color: rgba(20, 20, 19, 0.25);
}

.login-page .el-input__prefix {
  color: rgba(20, 20, 19, 0.25);
}

.login-page .el-input__prefix-inner {
  margin-right: 8px;
}

.login-page .el-button--primary {
  --el-button-bg-color: #d97757;
  --el-button-border-color: #d97757;
  --el-button-hover-bg-color: #e88960;
  --el-button-hover-border-color: #e88960;
  --el-button-active-bg-color: #c86a4a;
  --el-button-active-border-color: #c86a4a;
  border-radius: 10px;
  height: 44px;
  font-family: 'Poppins', Arial, sans-serif;
  font-weight: 500;
  font-size: 15px;
  letter-spacing: 0.03em;
}

.login-page .el-button--primary:hover {
  transform: translateY(-1px);
  box-shadow: 0 8px 24px rgba(217, 119, 87, 0.3);
}

.login-page .el-button--primary:active {
  transform: translateY(0);
}
</style>

<style scoped>
.login-page {
  position: relative;
  width: 100vw;
  height: 100vh;
  overflow: hidden;
}

/* ===== 浅色虚化背景图片 ===== */
.bg-image {
  position: fixed;
  inset: 0;
  z-index: 0;
  background-image: url('@/assets/images/login-bg.jpg');
  background-size: cover;
  background-position: center;
  filter: blur(3px) brightness(1.05);
  transform: scale(1.05);
}

.bg-image::after {
  content: '';
  position: absolute;
  inset: 0;
  background: radial-gradient(ellipse at 50% 50%, rgba(255,255,255,0.15) 0%, rgba(255,255,255,0.4) 100%);
  pointer-events: none;
}

.login-layout {
  position: relative;
  z-index: 2;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 80px;
  width: 100%;
  height: 100%;
  padding: 40px;
}

/* ===== 左侧品牌区 ===== */
.login-brand {
  text-align: center;
  animation: fadeSlideUp 0.8s cubic-bezier(0.16, 1, 0.3, 1) 0.2s both;
}

.brand-icon {
  margin-bottom: 24px;
  display: flex;
  justify-content: center;
}

.brand-title {
  font-family: 'Poppins', Arial, sans-serif;
  font-weight: 600;
  font-size: 36px;
  line-height: 1.3;
  color: #141413;
  letter-spacing: -0.02em;
  margin: 0;
}

/* ===== 右侧登录卡片 ===== */
.login-card {
  width: 420px;
  padding: 36px 36px 28px;
  background: rgba(255, 255, 255, 0.55);
  backdrop-filter: blur(20px) saturate(1.3);
  -webkit-backdrop-filter: blur(20px) saturate(1.3);
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.08), 0 8px 24px rgba(0, 0, 0, 0.04);
  border-radius: 24px;
  animation: fadeSlideUp 0.8s cubic-bezier(0.16, 1, 0.3, 1) 0.3s both;
}

.card-header {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 28px;
}

.card-accent {
  width: 32px;
  height: 3px;
  background: #d97757;
  border-radius: 2px;
  margin-bottom: 16px;
}

.card-title {
  font-family: 'Poppins', Arial, sans-serif;
  font-weight: 600;
  font-size: 22px;
  color: #141413;
  margin: 0 0 8px 0;
  letter-spacing: -0.01em;
}

.card-subtitle {
  font-family: 'Lora', Georgia, serif;
  font-size: 14px;
  color: rgba(20, 20, 19, 0.4);
  margin: 0;
  font-style: italic;
}

.login-tabs {
  width: 100%;
}

.login-form {
  animation: fadeSlideUp 0.5s ease-out 0.5s both;
}

.login-btn {
  width: 100%;
  margin-top: 4px;
}

.login-footer {
  text-align: center;
  font-family: 'Lora', Georgia, serif;
  font-size: 12px;
  color: rgba(20, 20, 19, 0.3);
  margin-top: 20px;
  line-height: 1.5;
}

/* ===== 入场动画 ===== */
@keyframes fadeSlideUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* ===== 响应式 ===== */
@media (max-width: 900px) {
  .login-brand {
    display: none;
  }

  .login-card {
    width: 100%;
    max-width: 420px;
  }

  .login-layout {
    padding: 20px;
  }
}
</style>
