<template>
  <div class="detail-container" v-loading="loading">
    <el-card shadow="hover" v-if="item" class="detail-card">
      <el-row :gutter="24">
        <!-- 左侧图片区 -->
        <el-col :xs="24" :md="10">
          <div class="image-area">
            <el-carousel
              v-if="detailImages.length > 0"
              height="320px"
              indicator-position="outside"
              class="detail-carousel"
            >
              <el-carousel-item v-for="(img, idx) in detailImages" :key="idx">
                <el-image :src="img" fit="cover" class="detail-image" />
              </el-carousel-item>
            </el-carousel>
            <el-image
              v-else-if="item.imageUrl"
              :src="item.imageUrl"
              fit="cover"
              class="detail-image single-image"
            >
              <template #error>
                <div class="no-image"><el-icon :size="64" color="#c0c4cc"><Picture /></el-icon></div>
              </template>
            </el-image>
            <div v-else class="no-image">
              <el-icon :size="64" color="#c0c4cc"><Picture /></el-icon>
              <p>暂无图片</p>
            </div>
          </div>
        </el-col>

        <!-- 右侧详情 -->
        <el-col :xs="24" :md="14">
          <h2 class="detail-title">{{ item.title }}</h2>
          <el-descriptions :column="2" border style="margin-top: 16px">
            <el-descriptions-item label="物品名称">{{ item.itemName }}</el-descriptions-item>
            <el-descriptions-item label="分类">{{ item.categoryName || '未分类' }}</el-descriptions-item>
            <el-descriptions-item label="类型">
              <el-tag :type="item.itemType === 1 ? 'danger' : 'warning'" size="small">
                {{ item.itemType === 1 ? '失物' : '拾物' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="颜色">{{ item.color || '未填写' }}</el-descriptions-item>
            <el-descriptions-item label="品牌">{{ item.brand || '未填写' }}</el-descriptions-item>
            <el-descriptions-item label="地点">{{ item.locationName || '未知' }}</el-descriptions-item>
            <el-descriptions-item label="联系人">{{ item.contactName || '未填写' }}</el-descriptions-item>
            <el-descriptions-item label="电话">{{ item.contactPhone || '未填写' }}</el-descriptions-item>
            <el-descriptions-item label="遗失/拾取时间">{{ item.occurTime ? item.occurTime.slice(0, 10) : '未填写' }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="statusType(item.status)" size="small">
                {{ statusLabel(item.status) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="特征描述" :span="2">
              {{ item.featureDesc || '无' }}
            </el-descriptions-item>
          </el-descriptions>

          <!-- 操作按钮 -->
          <div class="detail-actions" v-if="!isMyItem && !userStore.isAdmin">
            <el-button
              v-if="item.status === 1"
              type="primary"
              size="large"
              :icon="Check"
              @click="showClaimDialog = true"
            >
              申请认领
            </el-button>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 认领 Dialog -->
    <el-dialog v-model="showClaimDialog" title="申请认领" width="520px" :close-on-click-modal="false">
      <el-form :model="claimForm" :rules="claimRules" ref="claimFormRef" label-width="80px">
        <el-form-item label="凭证描述" prop="proofDesc">
          <el-input
            v-model="claimForm.proofDesc"
            type="textarea"
            :rows="4"
            placeholder="请描述您能证明该物品属于您的凭证信息"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="预约日期" prop="pickupTime">
          <el-date-picker
            v-model="claimForm.pickupTime"
            type="date"
            placeholder="选择预约领取日期"
            style="width: 100%"
            :disabled-date="disablePastDate"
          />
        </el-form-item>
        <el-form-item label="凭证图片">
          <el-upload
            ref="uploadRef"
            :auto-upload="false"
            list-type="picture-card"
            :limit="3"
            :on-change="handleUploadChange"
            accept="image/*"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showClaimDialog = false">取消</el-button>
        <el-button type="primary" :loading="claimLoading" @click="submitClaimAction">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getItemDetail } from '@/api/item'
import { submitClaim } from '@/api/claim'
import { uploadFile } from '@/api/upload'
import { ElMessage } from 'element-plus'
import { Check } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const item = ref(null)
const loading = ref(false)
const showClaimDialog = ref(false)
const claimLoading = ref(false)
const claimFormRef = ref(null)
const uploadedImages = ref([])

const claimForm = ref({
  proofDesc: '',
  pickupTime: null
})

const claimRules = {
  proofDesc: [
    { required: true, message: '请输入凭证描述', trigger: 'blur' },
    { min: 10, max: 500, message: '凭证描述长度在 10 到 500 个字符', trigger: 'blur' }
  ],
  pickupTime: [
    { required: true, message: '请选择预约领取时间', trigger: 'change' }
  ]
}

const isMyItem = computed(() => {
  if (!item.value || !userStore.userInfo) return false
  return item.value.ownerId === userStore.userInfo.id
})

const detailImages = computed(() => {
  if (!item.value) return []
  if (!Array.isArray(item.value.images)) return []

  return item.value.images
    .map((img) => {
      if (typeof img === 'string') return img
      return img?.imageUrl || img?.url || ''
    })
    .filter(Boolean)
})

function statusType(status) {
  // 后端: 1待认领 2审核中 3已认领 4已过期 5已下架
  const map = { 1: 'danger', 2: 'warning', 3: 'success', 4: 'info', 5: 'info' }
  return map[status] || 'info'
}

function statusLabel(status) {
  const map = { 1: '待认领', 2: '审核中', 3: '已认领', 4: '已过期', 5: '已下架' }
  return map[status] || '未知'
}

function disablePastDate(time) {
  return time.getTime() < Date.now() - 86400000
}

function handleUploadChange(uploadFile) {
  uploadedImages.value.push(uploadFile.raw)
}

async function fetchDetail() {
  const id = Number(route.params.id)
  if (!id) {
    ElMessage.error('物品ID无效')
    router.push('/items')
    return
  }
  loading.value = true
  try {
    const res = await getItemDetail(id)
    item.value = res.data
  } catch {
    ElMessage.error('获取物品详情失败')
    router.push('/items')
  } finally {
    loading.value = false
  }
}

async function submitClaimAction() {
  if (!claimFormRef.value) return
  const valid = await claimFormRef.value.validate().catch(() => false)
  if (!valid) return

  claimLoading.value = true
  try {
    // 上传图片（如果有）
    let proofImageUrl = ''
    if (uploadedImages.value.length > 0) {
      const uploadRes = await uploadFile(uploadedImages.value[0])
      proofImageUrl = uploadRes.data?.url || ''
    }

    const data = {
      proofDesc: claimForm.value.proofDesc,
      pickupTime: claimForm.value.pickupTime ? dayjs(claimForm.value.pickupTime).format('YYYY-MM-DD') : null,
      proofImageUrl
    }
    await submitClaim(item.value.id, data)
    ElMessage.success('认领申请已提交，请等待审核')
    showClaimDialog.value = false
    // 刷新详情
    await fetchDetail()
  } catch (error) {
    ElMessage.error(error?.message || '提交失败，请重试')
  } finally {
    claimLoading.value = false
  }
}

onMounted(() => {
  fetchDetail()
})
</script>

<style scoped>
.detail-container {
  padding: 0;
}

.detail-card {
  border-radius: 8px;
}

.image-area {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  min-height: 320px;
  background-color: #fafafa;
  border-radius: 8px;
  overflow: hidden;
}

.detail-carousel {
  width: 100%;
}

.detail-image {
  display: block;
  width: 100%;
  height: 320px;
}

.single-image {
  flex: 1;
}

.detail-image :deep(.el-image__inner) {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.no-image {
  text-align: center;
  color: #c0c4cc;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.detail-title {
  font-size: 22px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.detail-actions {
  display: flex;
  gap: 12px;
  margin-top: 24px;
}
</style>
