<template>
  <div class="not-found-container">
    <div class="not-found-content">
      <h1 class="error-code">404</h1>
      <p class="error-message">抱歉，您访问的页面不存在</p>
      <p class="error-desc">请检查输入的地址是否正确，或返回首页</p>
      <el-button type="primary" size="large" @click="goHome">
        返回首页
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

function goHome() {
  router.push('/dashboard')
}
</script>

<style scoped>
.not-found-container {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f0f2f5;
}

.not-found-content {
  text-align: center;
}

.error-code {
  font-size: 120px;
  font-weight: bold;
  color: #409eff;
  margin: 0;
  line-height: 1.2;
  text-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

.error-message {
  font-size: 24px;
  color: #303133;
  margin: 16px 0 8px;
}

.error-desc {
  font-size: 14px;
  color: #909399;
  margin-bottom: 32px;
}
</style>
