<template>
  <div class="claims-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <el-icon><Document /></el-icon>
          <span>我的认领申请</span>
        </div>
      </template>

      <!-- Tabs 筛选 -->
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="全部" name="" />
        <el-tab-pane label="待审核" name="1" />
        <el-tab-pane label="已通过" name="2" />
        <el-tab-pane label="已拒绝" name="3" />
        <el-tab-pane label="已取消" name="4" />
      </el-tabs>

      <!-- 认领卡片列表 -->
      <div v-loading="loading">
        <div v-if="!loading && claimList.length === 0" class="empty-wrap">
          <el-empty description="暂无认领记录" />
        </div>

        <div v-for="item in claimList" :key="item.id" class="claim-card">
          <!-- 顶部：申请编号 + 状态 -->
          <div class="card-top">
            <div class="card-top-left">
              <span class="claim-no">申请编号：{{ item.claimNo }}</span>
            </div>
            <div class="card-top-right">
              <el-tag :type="statusType(item.status)" size="small" effect="dark">
                {{ statusLabel(item.status) }}
              </el-tag>
            </div>
          </div>

          <!-- 主体：物品信息 + 申请信息 -->
          <div class="card-body">
            <!-- 物品信息 -->
            <div class="section">
              <div class="section-title">认领物品</div>
              <div class="section-content">
                <div class="item-preview">
                  <el-image
                    v-if="item.itemImageUrl"
                    :src="item.itemImageUrl"
                    class="item-thumb"
                    fit="cover"
                    lazy
                  >
                    <template #error>
                      <div class="image-placeholder">
                        <el-icon><Picture /></el-icon>
                      </div>
                    </template>
                  </el-image>
                  <div v-else class="image-placeholder">
                    <el-icon><Picture /></el-icon>
                  </div>
                  <div class="item-info">
                    <div class="info-row">
                      <span class="label">物品标题：</span>
                      <span class="value">{{ item.itemTitle || '未知' }}</span>
                    </div>
                    <div class="info-row">
                      <span class="label">信息类型：</span>
                      <span class="value">
                        <el-tag :type="item.itemType === 1 ? 'danger' : 'warning'" size="small">
                          {{ item.itemType === 1 ? '失物' : '拾物' }}
                        </el-tag>
                      </span>
                    </div>
                    <div class="info-row">
                      <span class="label">物品状态：</span>
                      <span class="value">{{ itemStatusLabel(item.itemStatus) }}</span>
                    </div>
                    <div class="info-row">
                      <span class="label">发布人：</span>
                      <span class="value">{{ item.ownerName || '未知' }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <!-- 申请详情 -->
            <div class="section">
              <div class="section-title">申请详情</div>
              <div class="section-content">
                <el-descriptions :column="2" border size="small">
                  <el-descriptions-item label="凭证描述" :span="2">
                    {{ item.proofDesc || '无' }}
                  </el-descriptions-item>
                  <el-descriptions-item label="预约认领日期">
                    {{ item.pickupTime ? item.pickupTime.slice(0, 10) : '未预约' }}
                  </el-descriptions-item>
                  <el-descriptions-item label="申请时间">
                    {{ item.createTime ? formatTime(item.createTime) : '-' }}
                  </el-descriptions-item>
                  <el-descriptions-item label="更新时间">
                    {{ item.updateTime ? formatTime(item.updateTime) : '-' }}
                  </el-descriptions-item>
                  <el-descriptions-item label="审核意见">
                    <span :class="item.auditRemark ? '' : 'text-muted'">
                      {{ item.auditRemark || '暂无' }}
                    </span>
                  </el-descriptions-item>
                  <el-descriptions-item label="审核时间">
                    {{ item.auditTime ? formatTime(item.auditTime) : '-' }}
                  </el-descriptions-item>
                </el-descriptions>
              </div>
            </div>
          </div>

          <!-- 底部：操作按钮 -->
          <div class="card-footer" v-if="item.status === 1">
            <el-button type="danger" size="small" plain @click="handleCancel(item)">
              <el-icon><Close /></el-icon> 取消申请
            </el-button>
          </div>
        </div>

        <!-- 分页 -->
        <div class="pagination-wrap" v-if="total > 0">
          <el-pagination
            v-model:current-page="pageNum"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50]"
            :total="total"
            layout="total, sizes, prev, pager, next, jumper"
            @current-change="fetchClaims"
            @size-change="fetchClaims"
          />
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMyClaims, cancelClaim } from '@/api/claim'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const claimList = ref([])
const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const activeTab = ref('')

/** 认领申请状态映射 */
function statusType(status) {
  const map = { 1: 'warning', 2: 'success', 3: 'danger', 4: 'info' }
  return map[status] || 'info'
}

function statusLabel(status) {
  const map = { 1: '待审核', 2: '已通过', 3: '已拒绝', 4: '已取消' }
  return map[status] || '未知'
}

/** 物品状态映射（与 lost_found_item.status 一致） */
function itemStatusLabel(status) {
  const map = {
    1: '待认领',
    2: '审核中',
    3: '已认领',
    4: '已过期',
    5: '已下架'
  }
  return map[status] || '未知'
}

/** 格式化时间 */
function formatTime(time) {
  if (!time) return '-'
  return dayjs(time).format('YYYY-MM-DD HH:mm:ss')
}

/** 获取认领列表 */
async function fetchClaims() {
  loading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value
    }
    if (activeTab.value !== '') {
      params.status = activeTab.value
    }
    const res = await getMyClaims(params)
    const data = res.data
    if (data?.list) {
      claimList.value = data.list
      total.value = data.total || 0
    } else if (Array.isArray(data)) {
      claimList.value = data
      total.value = data.length
    } else {
      claimList.value = []
      total.value = 0
    }
  } catch {
    claimList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function handleTabChange() {
  pageNum.value = 1
  fetchClaims()
}

/** 取消认领申请 */
async function handleCancel(row) {
  try {
    await ElMessageBox.confirm(
      '确定要取消该认领申请吗？取消后物品将恢复待认领状态。',
      '确认取消',
      {
        confirmButtonText: '确定',
        cancelButtonText: '再想想',
        type: 'warning'
      }
    )
    await cancelClaim(row.id)
    ElMessage.success('认领申请已取消')
    fetchClaims()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('取消失败：' + (e.message || '未知错误'))
    }
  }
}

onMounted(() => {
  fetchClaims()
})
</script>

<style scoped>
.claims-container {
  padding: 0;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  font-size: 16px;
}

/* ===== 认领卡片 ===== */
.claim-card {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  margin-bottom: 16px;
  overflow: hidden;
  transition: box-shadow 0.2s;
}

.claim-card:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

/* 卡片顶部 */
.card-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: #f5f7fa;
  border-bottom: 1px solid #e4e7ed;
}

.card-top-left {
  font-size: 13px;
  color: #606266;
}

.claim-no {
  font-family: monospace;
  font-weight: 600;
  color: #303133;
}

/* 卡片主体 */
.card-body {
  padding: 16px;
}

.section {
  margin-bottom: 16px;
}

.section:last-child {
  margin-bottom: 0;
}

.section-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 10px;
  padding-left: 8px;
  border-left: 3px solid #409eff;
  line-height: 1;
}

.section-content {
  padding-left: 4px;
}

/* 物品预览 */
.item-preview {
  display: flex;
  gap: 16px;
  align-items: flex-start;
}

.item-thumb {
  width: 100px;
  height: 100px;
  border-radius: 6px;
  flex-shrink: 0;
  object-fit: cover;
}

.image-placeholder {
  width: 100px;
  height: 100px;
  border-radius: 6px;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #c0c4cc;
  font-size: 28px;
  flex-shrink: 0;
}

.item-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.info-row {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  line-height: 1.6;
}

.info-row .label {
  color: #909399;
  white-space: nowrap;
}

.info-row .value {
  color: #303133;
}

/* 卡片底部 */
.card-footer {
  padding: 10px 16px;
  background: #fafafa;
  border-top: 1px solid #e4e7ed;
  display: flex;
  justify-content: flex-end;
}

/* 状态文字样式 */
.text-muted {
  color: #c0c4cc;
}

/* 分页 */
.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.empty-wrap {
  margin-top: 20px;
}
</style>
