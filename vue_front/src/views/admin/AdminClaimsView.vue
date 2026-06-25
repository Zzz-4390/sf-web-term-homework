<template>
  <div class="admin-claims-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span><el-icon><Finished /></el-icon> 认领审核</span>
        </div>
      </template>

      <!-- 筛选 -->
      <el-form :model="filter" inline size="default" style="margin-bottom: 16px">
        <el-form-item label="状态">
          <el-select v-model="filter.status" placeholder="全部状态" clearable @change="handleSearch" style="width: 130px">
            <el-option label="待审核" :value="1" />
            <el-option label="已通过" :value="2" />
            <el-option label="已拒绝" :value="3" />
            <el-option label="已取消" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-input v-model="filter.keyword" placeholder="搜索物品标题/申请人" clearable @clear="handleSearch" style="width: 220px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 表格 -->
      <el-table :data="claimList" stripe v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="申请编号" width="100" />
        <el-table-column prop="itemTitle" label="物品标题" min-width="140" show-overflow-tooltip />
        <el-table-column prop="applicantName" label="申请人" width="100" />
        <el-table-column prop="proofDesc" label="凭证描述" min-width="180" show-overflow-tooltip />
        <el-table-column prop="pickupTime" label="预约日期" width="150">
          <template #default="{ row }">
            {{ row.pickupTime ? row.pickupTime.slice(0, 10) : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 1">
              <el-button type="success" size="small" @click="handleApprove(row)">通过</el-button>
              <el-button type="danger" size="small" @click="handleReject(row)">拒绝</el-button>
            </template>
            <span v-else>-</span>
          </template>
        </el-table-column>
      </el-table>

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
    </el-card>

    <!-- 拒绝 Dialog -->
    <el-dialog v-model="showRejectDialog" title="拒绝认领申请" width="420px" :close-on-click-modal="false">
      <el-form :model="rejectForm" :rules="rejectRules" ref="rejectFormRef" label-width="80px">
        <el-form-item label="拒绝原因" prop="auditRemark">
          <el-input
            v-model="rejectForm.auditRemark"
            type="textarea"
            :rows="4"
            placeholder="请输入拒绝原因（必填）"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRejectDialog = false">取消</el-button>
        <el-button type="danger" :loading="rejectLoading" @click="confirmReject">确定拒绝</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getAuditList, approveClaim, rejectClaim } from '@/api/claim'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const claimList = ref([])
const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

const filter = reactive({
  status: null,
  keyword: ''
})

// 拒绝
const showRejectDialog = ref(false)
const rejectLoading = ref(false)
const rejectFormRef = ref(null)
const currentClaimId = ref(null)
const rejectForm = reactive({
  auditRemark: ''
})
const rejectRules = {
  auditRemark: [
    { required: true, message: '请输入拒绝原因', trigger: 'blur' },
    { min: 2, max: 500, message: '拒绝原因长度在 2-500 个字符', trigger: 'blur' }
  ]
}

function statusType(status) {
  // 后端：1待审核 2已通过 3已拒绝 4已取消
  const map = { 1: 'warning', 2: 'success', 3: 'danger', 4: 'info' }
  return map[status] || 'info'
}

function statusLabel(status) {
  const map = { 1: '待审核', 2: '已通过', 3: '已拒绝', 4: '已取消' }
  return map[status] || '未知'
}

function formatTime(time) {
  if (!time) return '-'
  return dayjs(time).format('YYYY-MM-DD HH:mm:ss')
}

async function fetchClaims() {
  loading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value
    }
    if (filter.status !== null && filter.status !== '') {
      params.status = filter.status
    }
    if (filter.keyword) params.keyword = filter.keyword

    const res = await getAuditList(params)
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

function handleSearch() {
  pageNum.value = 1
  fetchClaims()
}

function handleReset() {
  filter.status = null
  filter.keyword = ''
  handleSearch()
}

// 通过
async function handleApprove(row) {
  try {
    await ElMessageBox.confirm(`确定要通过申请编号 ${row.id} 的认领申请吗？`, '确认通过', {
      confirmButtonText: '确定通过',
      cancelButtonText: '取消',
      type: 'success'
    })
    await approveClaim(row.id, { auditRemark: '审核通过' })
    ElMessage.success('认领申请已通过')
    fetchClaims()
  } catch {
    // 取消
  }
}

// 拒绝
function handleReject(row) {
  currentClaimId.value = row.id
  rejectForm.auditRemark = ''
  showRejectDialog.value = true
}

async function confirmReject() {
  if (!rejectFormRef.value) return
  const valid = await rejectFormRef.value.validate().catch(() => false)
  if (!valid) return

  rejectLoading.value = true
  try {
    await rejectClaim(currentClaimId.value, { auditRemark: rejectForm.auditRemark })
    ElMessage.success('已拒绝该认领申请')
    showRejectDialog.value = false
    fetchClaims()
  } catch (error) {
    ElMessage.error(error?.message || '操作失败')
  } finally {
    rejectLoading.value = false
  }
}

onMounted(() => {
  fetchClaims()
})
</script>

<style scoped>
.admin-claims-container {
  padding: 0;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 600;
  font-size: 15px;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
