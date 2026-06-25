<template>
  <el-container :class="['layout-container', themeStore.isDark ? 'theme-dark' : 'theme-light']">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '240px'" class="layout-aside">
      <div class="logo-area">
        <img src="/favicon.svg" alt="logo" class="logo-img" />
        <span v-show="!isCollapse" class="logo-text">校园失物招领</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :collapse-transition="false"
        :background-color="menuBgColor"
        :text-color="menuTextColor"
        :active-text-color="menuActiveTextColor"
        router
      >
        <el-menu-item index="/dashboard">
          <el-icon><HomeFilled /></el-icon>
          <template #title>首页</template>
        </el-menu-item>
        <el-menu-item index="/items">
          <el-icon><Search /></el-icon>
          <template #title>失物招领</template>
        </el-menu-item>
        <el-menu-item index="/publish" v-if="!userStore.isAdmin">
          <el-icon><Plus /></el-icon>
          <template #title>发布物品</template>
        </el-menu-item>
        <el-menu-item index="/mine" v-if="!userStore.isAdmin">
          <el-icon><Goods /></el-icon>
          <template #title>我的物品</template>
        </el-menu-item>
        <el-menu-item index="/claims" v-if="!userStore.isAdmin">
          <el-icon><Document /></el-icon>
          <template #title>我的认领</template>
        </el-menu-item>
        <el-sub-menu v-if="userStore.isAdmin" index="/admin">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>系统管理</span>
          </template>
          <el-menu-item index="/admin/claims">
            <el-icon><Finished /></el-icon>
            <template #title>认领审核</template>
          </el-menu-item>
          <el-menu-item index="/admin/users">
            <el-icon><User /></el-icon>
            <template #title>用户管理</template>
          </el-menu-item>
          <el-menu-item index="/admin/items">
            <el-icon><GoodsFilled /></el-icon>
            <template #title>物品管理</template>
          </el-menu-item>
        </el-sub-menu>
      </el-menu>
      <div class="collapse-btn" @click="isCollapse = !isCollapse">
        <el-icon :class="{ 'is-collapse': isCollapse }">
          <Fold />
        </el-icon>
      </div>
    </el-aside>

    <!-- 右侧主体 -->
    <el-container class="layout-main">
      <!-- 顶部导航 -->
      <el-header class="layout-header">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="route.meta.title">{{ route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <!-- 主题切换 -->
          <el-tooltip :content="themeStore.isDark ? '切换白天模式' : '切换黑夜模式'" placement="bottom">
            <span class="theme-toggle" @click="themeStore.toggle()">
              <el-icon :size="20" v-if="themeStore.isDark">
                <Sunny />
              </el-icon>
              <el-icon :size="20" v-else>
                <Moon />
              </el-icon>
            </span>
          </el-tooltip>

          <!-- 通知 -->
          <el-dropdown trigger="click" @command="handleNoticeCommand">
            <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="notice-badge">
              <el-icon :size="20"><Bell /></el-icon>
            </el-badge>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="viewAll">
                  <el-icon><List /></el-icon>查看全部通知
                </el-dropdown-item>
                <el-dropdown-item command="markAll">
                  <el-icon><Check /></el-icon>全部标为已读
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>

          <!-- 用户头像 -->
          <el-dropdown trigger="click" @command="handleUserCommand">
            <span class="user-info">
              <el-avatar :size="32" icon="UserFilled" />
              <span class="username">{{ userStore.userInfo?.realName || userStore.userInfo?.username }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人信息
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 内容区域 -->
      <el-main class="layout-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>

  <!-- 通知列表 Dialog -->
  <el-dialog v-model="noticeDialogVisible" title="我的通知" width="600px">
    <el-table :data="noticeList" stripe style="width: 100%" v-loading="noticeLoading">
      <el-table-column prop="title" label="通知标题" min-width="160" />
      <el-table-column prop="content" label="内容" min-width="200" show-overflow-tooltip />
      <el-table-column prop="createdAt" label="时间" width="160" />
      <el-table-column label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.readStatus === 1 ? 'info' : 'danger'" size="small">
            {{ row.readStatus === 1 ? '已读' : '未读' }}
          </el-tag>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination
      v-model:current-page="noticePageNum"
      :page-size="noticePageSize"
      :total="noticeTotal"
      layout="total, sizes, prev, pager, next"
      small
      @current-change="fetchNotices"
      @size-change="fetchNotices"
      style="margin-top: 16px; justify-content: center;"
    />
  </el-dialog>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Sunny, Moon } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { useThemeStore } from '@/store/theme'
import { getMyNotices, getUnreadCount, markAsRead, markAllAsRead } from '@/api/notice'

const userStore = useUserStore()
const themeStore = useThemeStore()
const route = useRoute()
const router = useRouter()

const isCollapse = ref(false)
const unreadCount = ref(0)
const noticeDialogVisible = ref(false)
const noticeList = ref([])
const noticeLoading = ref(false)
const noticePageNum = ref(1)
const noticePageSize = ref(10)
const noticeTotal = ref(0)

// 菜单颜色 - 根据主题动态切换
const menuBgColor = computed(() => themeStore.isDark ? '#001529' : '#ffffff')
const menuTextColor = computed(() => themeStore.isDark ? '#ffffff99' : '#303133')
const menuActiveTextColor = computed(() => themeStore.isDark ? '#ffffff' : '#d97757')

const activeMenu = computed(() => {
  const path = route.path
  if (path.startsWith('/admin')) {
    return path
  }
  return path
})

// 获取未读通知数
async function fetchUnreadCount() {
  try {
    const res = await getUnreadCount()
    unreadCount.value = res.data?.count || 0
  } catch {
    unreadCount.value = 0
  }
}

// 获取通知列表
async function fetchNotices() {
  noticeLoading.value = true
  try {
    const res = await getMyNotices({ pageNum: noticePageNum.value, pageSize: noticePageSize.value })
    noticeList.value = res.data?.list || []
    noticeTotal.value = res.data?.total || 0
  } catch {
    noticeList.value = []
  } finally {
    noticeLoading.value = false
  }
}

async function handleNoticeCommand(command) {
  if (command === 'viewAll') {
    try {
      await markAllAsRead()
    } catch {
      // 标记已读失败不影响打开通知列表
    }
    unreadCount.value = 0
    noticeDialogVisible.value = true
    fetchNotices()
  } else if (command === 'markAll') {
    try {
      await markAllAsRead()
      ElMessage.success('已全部标为已读')
      unreadCount.value = 0
    } catch {
      ElMessage.error('操作失败，请重试')
    }
  }
}

async function handleUserCommand(command) {
  if (command === 'logout') {
    try {
      await ElMessageBox.confirm('确定要退出登录吗？', '退出确认', {
        confirmButtonText: '确定退出',
        cancelButtonText: '取消',
        type: 'warning'
      })
      userStore.logout()
      ElMessage.success('退出成功')
    } catch {
      // 用户取消退出
    }
  } else if (command === 'profile') {
    router.push('/profile')
  }
}

// 定时刷新未读通知
let timer = null
onMounted(() => {
  fetchUnreadCount()
  timer = setInterval(fetchUnreadCount, 30000)
})

onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
})

watch(noticeDialogVisible, (val) => {
  if (!val && timer) {
    fetchUnreadCount()
  }
})
</script>

<style scoped>
.layout-container {
  height: 100vh;
  overflow: hidden;
  transition: background-color 0.3s ease, color 0.3s ease;
}

/* ==================== 侧边栏 ==================== */
.layout-aside {
  display: flex;
  flex-direction: column;
  transition: width 0.3s, background-color 0.3s;
  overflow: hidden;
}

/* 浅色主题侧边栏 */
.theme-light .layout-aside {
  background-color: #ffffff;
  border-right: 1px solid #ebeef5;
}

.theme-light .logo-area {
  border-bottom: 1px solid #ebeef5;
}

.theme-light .logo-text {
  color: #141413;
}

.theme-light .collapse-btn {
  color: #909399;
  border-top: 1px solid #ebeef5;
}

.theme-light .collapse-btn:hover {
  color: #d97757;
}

.theme-light .el-menu {
  border-right: none;
}

/* 深色主题侧边栏 */
.theme-dark .layout-aside {
  background-color: #001529;
}

.theme-dark .logo-area {
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.theme-dark .logo-text {
  color: #ffffff;
}

.theme-dark .collapse-btn {
  color: #ffffff99;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.theme-dark .collapse-btn:hover {
  color: #ffffff;
}

.theme-dark .el-menu {
  border-right: none;
}

/* ===== 通用侧边栏 ===== */
.logo-area {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
}

.logo-img {
  width: 32px;
  height: 32px;
  border-radius: 4px;
}

.logo-text {
  font-size: 18px;
  font-weight: bold;
  white-space: nowrap;
  transition: color 0.3s;
}

.layout-aside .el-menu {
  flex: 1;
  overflow-y: auto;
  transition: background-color 0.3s;
}

.collapse-btn {
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: color 0.2s, border-color 0.3s;
}

.collapse-btn .is-collapse {
  transform: rotate(180deg);
}

/* ==================== 右侧主体 ==================== */
.layout-main {
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

/* 浅色主题头部 */
.theme-light .layout-header {
  background-color: #ffffff;
  border-bottom: 1px solid #ebeef5;
}

.theme-light .username {
  color: #303133;
}

/* 深色主题头部 */
.theme-dark .layout-header {
  background-color: #1a1a2e;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.theme-dark .username {
  color: #e0e0e0;
}

/* ===== 通用头部 ===== */
.layout-header {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
  transition: background-color 0.3s, border-color 0.3s;
}

.header-left {
  display: flex;
  align-items: center;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

/* 主题切换按钮 */
.theme-toggle {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 34px;
  height: 34px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.theme-light .theme-toggle {
  color: #606266;
}

.theme-light .theme-toggle:hover {
  background-color: #f0f2f5;
  color: #d97757;
}

.theme-dark .theme-toggle {
  color: #e0e0e0;
}

.theme-dark .theme-toggle:hover {
  background-color: rgba(255, 255, 255, 0.1);
  color: #ffd666;
}

.notice-badge {
  cursor: pointer;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.username {
  font-size: 14px;
  transition: color 0.3s;
}

/* 浅色主题内容区 */
.theme-light .layout-content {
  background-color: #f0f2f5;
}

/* 深色主题内容区 */
.theme-dark .layout-content {
  background-color: #0d1117;
}

.layout-content {
  padding: 20px;
  overflow-y: auto;
  flex: 1;
  transition: background-color 0.3s;
}
</style>

<style>
/* ===== 深色主题 - 中间内容区全局覆写 ===== */
/* 这些样式作用于子路由中的 Element Plus 组件 */
.theme-dark .layout-main {
  color: #e0e0e0;
}

/* el-card 深色 */
.theme-dark .layout-main .el-card {
  background-color: #161b22;
  border-color: #30363d;
  color: #e0e0e0;
}

.theme-dark .layout-main .el-card__header {
  border-bottom: 1px solid #30363d;
  color: #e0e0e0;
}

/* 统计卡片数值颜色在深色下自动适配 */
.theme-dark .layout-main .stat-label {
  color: #8b949e !important;
}

/* el-table 深色 */
.theme-dark .layout-main .el-table {
  background-color: #161b22;
  color: #e0e0e0;
  --el-table-border-color: #30363d;
  --el-table-header-bg-color: #1c2333;
  --el-table-bg-color: #161b22;
  --el-table-tr-bg-color: #161b22;
  --el-table-header-text-color: #e0e0e0;
  --el-table-text-color: #e0e0e0;
  --el-table-row-hover-bg-color: #1c2333;
}

.theme-dark .layout-main .el-table th.el-table__cell {
  background-color: #1c2333;
  color: #e0e0e0;
}

.theme-dark .layout-main .el-table td.el-table__cell {
  background-color: #161b22;
}

.theme-dark .layout-main .el-table--striped .el-table__body tr.el-table__row--striped td.el-table__cell {
  background-color: #1a2030;
}

/* el-empty 深色 */
.theme-dark .layout-main .el-empty__description p {
  color: #8b949e;
}

/* el-pagination 深色 */
.theme-dark .layout-main .el-pagination {
  color: #e0e0e0;
}

.theme-dark .layout-main .el-pagination button:disabled {
  color: #484f58;
}

.theme-dark .layout-main .el-pager li {
  color: #e0e0e0;
}

.theme-dark .layout-main .el-pager li.is-active {
  color: #d97757;
}

/* el-input / el-select 深色 */
.theme-dark .layout-main .el-input__wrapper {
  background-color: #21262d;
  box-shadow: 0 0 0 1px #30363d inset;
}

.theme-dark .layout-main .el-input__inner {
  color: #e0e0e0;
}

.theme-dark .layout-main .el-input__inner::placeholder {
  color: #484f58;
}

.theme-dark .layout-main .el-select .el-input__wrapper {
  background-color: #21262d;
}

/* el-radio-button 深色 */
.theme-dark .layout-main .el-radio-button__inner {
  background-color: #21262d;
  color: #8b949e;
  border-color: #30363d;
}

.theme-dark .layout-main .el-radio-button__orig-radio:checked + .el-radio-button__inner {
  background-color: #d97757;
  border-color: #d97757;
  color: #ffffff;
}

/* el-tag 深色微调 */
.theme-dark .layout-main .el-tag.el-tag--primary {
  background-color: rgba(64, 158, 255, 0.15);
  border-color: rgba(64, 158, 255, 0.4);
}

.theme-dark .layout-main .el-tag.el-tag--success {
  background-color: rgba(103, 194, 58, 0.15);
  border-color: rgba(103, 194, 58, 0.4);
}

.theme-dark .layout-main .el-tag.el-tag--warning {
  background-color: rgba(230, 162, 60, 0.15);
  border-color: rgba(230, 162, 60, 0.4);
}

.theme-dark .layout-main .el-tag.el-tag--danger {
  background-color: rgba(245, 108, 108, 0.15);
  border-color: rgba(245, 108, 108, 0.4);
}

.theme-dark .layout-main .el-tag.el-tag--info {
  background-color: rgba(144, 147, 153, 0.15);
  border-color: rgba(144, 147, 153, 0.4);
}

/* el-breadcrumb 深色 */
.theme-dark .layout-main .el-breadcrumb__inner {
  color: #8b949e !important;
}

.theme-dark .layout-main .el-breadcrumb__inner.is-link {
  color: #d97757 !important;
}

/* diy 卡片图片背景 */
.theme-dark .layout-main .item-card-img {
  background-color: #21262d !important;
}

/* diy 卡片文字 */
.theme-dark .layout-main .item-title {
  color: #e0e0e0 !important;
}

.theme-dark .layout-main .item-name {
  color: #8b949e !important;
}

.theme-dark .layout-main .item-meta {
  color: #8b949e !important;
}

/* filter card 内部 */
.theme-dark .layout-main .filter-card .el-form-item__label {
  color: #8b949e;
}

/* el-form label */
.theme-dark .layout-main .el-form-item__label {
  color: #e0e0e0;
}
</style>
