<template>
  <div class="profile-page">
    <div class="page-title">个人中心</div>

    <el-row :gutter="24">
      <!-- 左侧：个人信息卡片 -->
      <el-col :xs="24" :lg="10">
        <el-card shadow="never" class="info-card" v-loading="loading">
          <template #header>
            <span class="card-title">个人信息</span>
          </template>
          <div class="user-profile">
            <el-avatar :size="80" icon="UserFilled" class="profile-avatar" />
            <div class="profile-name">{{ profileInfo.realName || profileInfo.username }}</div>
            <div class="profile-username">@{{ profileInfo.username }}</div>
          </div>
          <el-divider />
          <el-descriptions :column="1" border>
            <el-descriptions-item label="真实姓名">
              {{ profileInfo.realName || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="手机号">
              {{ profileInfo.phone || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="邮箱">
              {{ profileInfo.email || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="角色">
              <el-tag
                v-for="role in profileInfo.roles"
                :key="role"
                :type="role === 'ADMIN' ? 'danger' : 'primary'"
                size="small"
                style="margin-right: 4px;"
              >
                {{ role === 'ADMIN' ? '管理员' : '普通用户' }}
              </el-tag>
              <span v-if="!profileInfo.roles || !profileInfo.roles.length">-</span>
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>

      <!-- 右侧：修改密码 -->
      <el-col :xs="24" :lg="14">
        <el-card shadow="never" class="password-card">
          <template #header>
            <span class="card-title">修改密码</span>
          </template>
          <el-form
            ref="passwordFormRef"
            :model="passwordForm"
            :rules="passwordRules"
            label-width="100px"
            label-position="right"
            class="password-form"
          >
            <el-form-item label="旧密码" prop="oldPassword">
              <el-input
                v-model="passwordForm.oldPassword"
                type="password"
                show-password
                placeholder="请输入旧密码"
                maxlength="50"
              />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input
                v-model="passwordForm.newPassword"
                type="password"
                show-password
                placeholder="请输入新密码（6-50个字符）"
                maxlength="50"
              />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input
                v-model="passwordForm.confirmPassword"
                type="password"
                show-password
                placeholder="请再次输入新密码"
                maxlength="50"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="submitting" @click="handleChangePassword">
                确认修改
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import { getCurrentUser, updatePassword as updatePasswordApi } from '@/api/auth'

const userStore = useUserStore()
const passwordFormRef = ref()
const submitting = ref(false)
const loading = ref(false)

const profileInfo = reactive({
  username: '',
  realName: '',
  phone: '',
  email: '',
  roles: []
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 进入页面时从后端数据库拉取最新的用户信息
onMounted(async () => {
  loading.value = true
  try {
    const res = await getCurrentUser()
    const data = res.data
    profileInfo.username = data.username || ''
    profileInfo.realName = data.realName || ''
    profileInfo.phone = data.phone || ''
    profileInfo.email = data.email || ''
    profileInfo.roles = data.roles || []
  } catch {
    ElMessage.error('获取用户信息失败')
  } finally {
    loading.value = false
  }
})

// 确认密码的自定义校验
const validateConfirm = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入旧密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 50, message: '密码长度需在6-50个字符之间', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

async function handleChangePassword() {
  if (!passwordFormRef.value) return

  try {
    await passwordFormRef.value.validate()
  } catch {
    return
  }

  submitting.value = true
  try {
    await updatePasswordApi({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    ElMessage.success('密码修改成功，请重新登录')
    // 清空表单
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
    // 退出登录，让用户用新密码重新登录
    userStore.logout()
  } catch (error) {
    // 错误已在请求拦截器中处理
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.profile-page {
  max-width: 1100px;
  margin: 0 auto;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 20px;
}

.info-card,
.password-card {
  border-radius: 8px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.user-profile {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16px 0;
}

.profile-avatar {
  margin-bottom: 12px;
  background-color: #409eff;
}

.profile-name {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.profile-username {
  font-size: 14px;
  color: #909399;
}

.password-form {
  max-width: 460px;
  margin-top: 8px;
}
</style>
