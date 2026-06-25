<template>
  <div class="dashboard-container">
    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-cards">
      <el-col :xs="24" :sm="12" :md="6" v-for="card in visibleStatCards" :key="card.key">
        <el-card shadow="hover" class="stat-card" :style="{ borderTop: `3px solid ${card.color}` }">
          <div class="stat-card-body">
            <div class="stat-info">
              <div class="stat-value" :style="{ color: card.color }">{{ card.value }}</div>
              <div class="stat-label">{{ card.label }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 最新失物 + 待审核 -->
    <el-row :gutter="16" style="margin-top: 16px">
      <!-- 最新失物列表 -->
      <el-col :xs="24" :lg="userStore.isAdmin ? 12 : 24">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span><el-icon><List /></el-icon> 最新失物</span>
              <el-button text type="primary" @click="$router.push('/items')">查看更多</el-button>
            </div>
          </template>
          <el-table :data="latestItems" stripe v-loading="latestLoading" style="width: 100%">
            <el-table-column prop="title" label="标题" min-width="140" show-overflow-tooltip />
            <el-table-column prop="categoryName" label="分类" width="90" />
            <el-table-column prop="locationName" label="地点" width="120" show-overflow-tooltip />
            <el-table-column prop="publisherName" label="发布人" width="100" />
            <el-table-column label="发布时间" width="150">
              <template #default="{ row }">
                {{ row.publishTime ? row.publishTime.replace('T', ' ') : '-' }}
              </template>
            </el-table-column>
            <el-table-column label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="statusType(row.status)" size="small">
                  {{ statusLabel(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <!-- 待审核申请（仅管理员可见） -->
      <template v-if="userStore.isAdmin">
        <el-col :xs="24" :lg="12">
          <el-card shadow="hover">
            <template #header>
              <div class="card-header">
                <span><el-icon><WarningFilled /></el-icon> 待审核认领</span>
                <el-button text type="primary" @click="$router.push('/admin/claims')">前往审核</el-button>
              </div>
            </template>
            <el-table :data="pendingClaims" stripe v-loading="claimsLoading" style="width: 100%">
              <el-table-column prop="title" label="物品标题" min-width="140" show-overflow-tooltip />
              <el-table-column prop="applicantName" label="申请人" width="100" />
              <el-table-column label="申请时间" width="150">
                <template #default="{ row }">
                  {{ row.createTime ? row.createTime.replace('T', ' ') : '-' }}
                </template>
              </el-table-column>
              <el-table-column label="操作" width="100" fixed="right">
                <template #default="{ row }">
                  <el-button size="small" type="primary" @click="$router.push(`/admin/claims`)">
                    审核
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-if="!claimsLoading && pendingClaims.length === 0" description="暂无待审核申请" />
          </el-card>
        </el-col>
      </template>
    </el-row>

  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import { getSummary, getLatestItems, getPendingClaims } from '@/api/dashboard'

const userStore = useUserStore()

// 统计卡片（所有数据卡片）
const statCards = ref([
  { key: 'pending', label: '待审核申请', value: 0, color: '#409eff' },
  { key: 'today', label: '今日新增', value: 0, color: '#67c23a' },
  { key: 'expired', label: '过期物品', value: 0, color: '#e6a23c' },
  { key: 'total', label: '总物品', value: 0, color: '#909399' }
])

// 可见统计卡片（非管理员隐藏"待审核申请"）
const visibleStatCards = computed(() => {
  return statCards.value.filter(card => userStore.isAdmin || card.key !== 'pending')
})

const latestItems = ref([])
const latestLoading = ref(false)
const pendingClaims = ref([])
const claimsLoading = ref(false)

function statusType(status) {
  const map = { 1: 'success', 2: 'warning', 3: 'primary', 4: 'info', 5: 'danger' }
  return map[status] || 'info'
}

function statusLabel(status) {
  const map = { 1: '待认领', 2: '审核中', 3: '已认领', 4: '已过期', 5: '已下架' }
  return map[status] || '未知'
}

async function fetchSummary() {
  try {
    const res = await getSummary()
    if (res.data) {
      const keys = ['pending', 'today', 'expired', 'total']
      keys.forEach((key) => {
        const card = statCards.value.find((c) => c.key === key)
        if (card && res.data[key] !== undefined) {
          card.value = res.data[key]
        }
      })
    }
  } catch {
    // 使用默认值0
  }
}

async function fetchLatestItems() {
  latestLoading.value = true
  try {
    const res = await getLatestItems(8)
    latestItems.value = res.data?.records || res.data || []
  } catch {
    latestItems.value = []
  } finally {
    latestLoading.value = false
  }
}

async function fetchPendingClaims() {
  if (!userStore.isAdmin) return
  claimsLoading.value = true
  try {
    const res = await getPendingClaims(5)
    pendingClaims.value = res.data?.records || res.data || []
  } catch {
    pendingClaims.value = []
  } finally {
    claimsLoading.value = false
  }
}

onMounted(() => {
  fetchSummary()
  fetchLatestItems()
  fetchPendingClaims()
})
</script>

<style scoped>
.dashboard-container {
  padding: 0;
}

.stat-cards {
  margin-bottom: 0;
}

.stat-card {
  border-radius: 8px;
}

.stat-card-body {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  line-height: 1.2;
}

.stat-label {
  font-size: 13px;
  color: #909399;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
  font-size: 15px;
}
</style>
