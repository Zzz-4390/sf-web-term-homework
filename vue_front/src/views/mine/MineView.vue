<template>
  <div class="mine-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <el-icon><Goods /></el-icon>
          <span>{{ isAdminUser ? '物品管理' : '我的发布' }}</span>
        </div>
      </template>

      <el-table :data="publishList" stripe v-loading="publishLoading" style="width: 100%">
        <el-table-column prop="id" label="编号" width="70" />
        <el-table-column prop="title" label="标题" min-width="160" show-overflow-tooltip />
        <el-table-column prop="itemName" label="物品名" width="110" />
        <el-table-column prop="categoryName" label="分类" width="80" />
        <el-table-column label="类型" width="70">
          <template #default="{ row }">
            <el-tag :type="row.itemType === 1 ? 'danger' : 'warning'" size="small">
              {{ row.itemType === 1 ? '失物' : '拾物' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <!-- 管理员可见：发布人 -->
        <el-table-column v-if="isAdminUser" prop="ownerRealName" label="发布人" width="100" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 1"
              type="primary"
              size="small"
              @click="handleEdit(row)"
            >
              修改
            </el-button>
            <el-button
              v-if="row.status === 1 || row.status === 2"
              type="warning"
              size="small"
              @click="handleOffline(row)"
            >
              下架
            </el-button>
            <span v-else-if="row.status !== 1">-</span>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!publishLoading && publishList.length === 0" description="暂无记录" style="margin-top: 20px" />
      <div class="pagination-wrap" v-if="publishTotal > 0">
        <el-pagination
          v-model:current-page="publishPageNum"
          v-model:page-size="publishPageSize"
          :page-sizes="[10, 20, 50]"
          :total="publishTotal"
          layout="total, sizes, prev, pager, next, jumper"
          @current-change="fetchPublishItems"
          @size-change="fetchPublishItems"
        />
      </div>
    </el-card>

    <!-- 修改物品弹窗 -->
    <el-dialog v-model="editVisible" title="修改物品信息" width="860px" :close-on-click-modal="false" @closed="resetEditForm">
      <el-form
        ref="editFormRef"
        :model="editForm"
        :rules="editRules"
        label-width="100px"
        v-loading="editLoading"
      >
        <el-form-item label="信息类型" prop="itemType">
          <el-radio-group v-model="editForm.itemType">
            <el-radio :value="1">失物</el-radio>
            <el-radio :value="2">拾物</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="物品名称" prop="itemName">
              <el-input v-model="editForm.itemName" placeholder="请输入物品名称" maxlength="80" show-word-limit />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="物品标题" prop="title">
              <el-input v-model="editForm.title" placeholder="请输入标题" maxlength="100" show-word-limit />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="分类" prop="categoryId">
              <el-select v-model="editForm.categoryId" placeholder="请选择分类" clearable @change="onEditCategoryChange" style="width: 100%">
                <el-option v-for="opt in categoryOptions" :key="opt" :label="opt" :value="opt" />
              </el-select>
              <el-input
                v-if="showEditCustomCategory"
                v-model="editForm.categoryId"
                placeholder="请输入自定义分类名称"
                maxlength="50"
                class="custom-input"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="地点" prop="locationId">
              <el-select v-model="editForm.locationId" placeholder="请选择地点" clearable @change="onEditLocationChange" style="width: 100%">
                <el-option v-for="opt in locationOptions" :key="opt" :label="opt" :value="opt" />
              </el-select>
              <el-input
                v-if="showEditCustomLocation"
                v-model="editForm.locationId"
                placeholder="请输入自定义地点名称"
                maxlength="100"
                class="custom-input"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="7">
            <el-form-item label="颜色" prop="color">
              <el-input v-model="editForm.color" placeholder="如：黑色、白色" />
            </el-form-item>
          </el-col>
          <el-col :span="7">
            <el-form-item label="品牌" prop="brand">
              <el-input v-model="editForm.brand" placeholder="如：Apple、Nike" />
            </el-form-item>
          </el-col>
          <el-col :span="10">
            <el-form-item label="遗失/拾取时间" prop="occurTime">
              <el-date-picker
                v-model="editForm.occurTime"
                type="date"
                placeholder="选择日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="特征描述" prop="featureDesc">
          <el-input
            v-model="editForm.featureDesc"
            type="textarea"
            :rows="3"
            placeholder="请详细描述物品的特征"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="联系人" prop="contactName">
              <el-input v-model="editForm.contactName" placeholder="请输入联系人姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="editForm.contactPhone" placeholder="请输入手机号" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="过期时间" prop="expireTime">
          <el-date-picker
            v-model="editForm.expireTime"
            type="date"
            placeholder="选择过期日期"
            style="width: 100%"
            :disabled-date="disablePastDate"
          />
        </el-form-item>

        <el-form-item label="物品图片">
          <el-upload
            :auto-upload="false"
            list-type="picture-card"
            :limit="6"
            :on-change="handleEditImageChange"
            :on-remove="handleEditImageRemove"
            :on-exceed="handleEditImageExceed"
            accept="image/*"
            :file-list="editImageFileList"
          >
            <el-icon><Plus /></el-icon>
            <template #tip>
              <div style="font-size: 12px; color: #909399; margin-top: 4px;">
                不选择则不修改图片，最多6张
              </div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="editVisible = false" :disabled="editLoading">取消</el-button>
        <el-button type="primary" :loading="editSubmitting" @click="handleEditSubmit">保存修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, reactive } from 'vue'
import { getItemPage, getItemDetail, updateItem, offlineItem } from '@/api/item'
import { uploadFile } from '@/api/upload'
import { useUserStore } from '@/store/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const userStore = useUserStore()
const isAdminUser = computed(() => userStore.isAdmin)

const publishList = ref([])
const publishLoading = ref(false)
const publishPageNum = ref(1)
const publishPageSize = ref(10)
const publishTotal = ref(0)

// 预设选项（与发布页面保持一致）
const categoryOptions = ['证件卡片', '电子产品', '书籍资料', '生活用品', '钱包钥匙', '其他']
const locationOptions = ['图书馆', '宿舍楼', '食堂', '体育馆', '教学楼', '其他']

// 编辑弹窗
const editVisible = ref(false)
const editLoading = ref(false)
const editSubmitting = ref(false)
const editFormRef = ref(null)
const editingItemId = ref(null)
const showEditCustomCategory = ref(false)
const showEditCustomLocation = ref(false)
const editImageFileList = ref([])
const editImagesChanged = ref(false)

const editForm = reactive({
  itemType: 1,
  itemName: '',
  title: '',
  categoryId: '',
  locationId: '',
  color: '',
  brand: '',
  occurTime: null,
  featureDesc: '',
  contactName: '',
  contactPhone: '',
  expireTime: null
})

const editRules = reactive({
  itemType: [{ required: true, message: '请选择信息类型', trigger: 'change' }],
  itemName: [
    { required: true, message: '请输入物品名称', trigger: 'blur' },
    { min: 2, max: 80, message: '物品名称长度在 2 到 80 个字符', trigger: 'blur' }
  ],
  title: [
    { required: true, message: '请输入物品标题', trigger: 'blur' },
    { min: 2, max: 100, message: '标题长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  categoryId: [{ required: true, message: '请选择或输入分类', trigger: ['blur', 'change'] }],
  locationId: [{ required: true, message: '请选择或输入地点', trigger: ['blur', 'change'] }],
  occurTime: [{ required: true, message: '请选择遗失/拾取时间', trigger: 'change' }],
  featureDesc: [
    { required: true, message: '请输入特征描述', trigger: 'blur' },
    { min: 10, max: 500, message: '特征描述长度在 10 到 500 个字符', trigger: 'blur' }
  ],
  contactName: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号格式', trigger: 'blur' }
  ],
  expireTime: [{ required: true, message: '请选择过期时间', trigger: 'change' }]
})

function disablePastDate(time) {
  return time.getTime() < Date.now() - 86400000
}

function statusType(status) {
  const map = { 1: 'success', 2: 'warning', 3: 'primary', 4: 'info', 5: 'danger' }
  return map[status] || 'info'
}

function statusLabel(status) {
  const map = { 1: '待认领', 2: '审核中', 3: '已认领', 4: '已过期', 5: '已下架' }
  return map[status] || '未知'
}

async function fetchPublishItems() {
  publishLoading.value = true
  try {
    const params = {
      pageNum: publishPageNum.value,
      pageSize: publishPageSize.value
    }
    if (!isAdminUser.value && userStore.userInfo?.id) {
      params.ownerId = userStore.userInfo.id
    }

    const res = await getItemPage(params)
    const data = res.data
    if (data?.list) {
      publishList.value = data.list
      publishTotal.value = data.total || 0
    } else if (Array.isArray(data)) {
      publishList.value = data
      publishTotal.value = data.length
    } else {
      publishList.value = []
      publishTotal.value = 0
    }
  } catch {
    publishList.value = []
    publishTotal.value = 0
  } finally {
    publishLoading.value = false
  }
}

async function handleOffline(row) {
  try {
    await ElMessageBox.confirm(`确定要下架物品 "${row.title}" 吗？`, '确认下架', {
      confirmButtonText: '确定下架',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await offlineItem(row.id, '用户主动下架')
    ElMessage.success('物品已下架')
    fetchPublishItems()
  } catch {
    // 用户取消或后端拒绝
  }
}

// ---- 编辑功能 ----

function onEditCategoryChange(val) {
  if (val === '其他') {
    showEditCustomCategory.value = true
    editForm.categoryId = ''
  } else {
    showEditCustomCategory.value = false
    editForm.categoryId = val
  }
}

function onEditLocationChange(val) {
  if (val === '其他') {
    showEditCustomLocation.value = true
    editForm.locationId = ''
  } else {
    showEditCustomLocation.value = false
    editForm.locationId = val
  }
}

async function handleEdit(row) {
  editingItemId.value = row.id
  editVisible.value = true
  editLoading.value = true
  editImageFileList.value = []
  editImagesChanged.value = false

  try {
    const res = await getItemDetail(row.id)
    const data = res.data
    if (!data) {
      ElMessage.error('获取物品详情失败')
      editVisible.value = false
      return
    }

    editForm.itemType = data.itemType ?? 1
    editForm.itemName = data.itemName || ''
    editForm.title = data.title || ''
    editForm.categoryId = data.categoryId || ''
    editForm.locationId = data.locationId || ''
    editForm.color = data.color || ''
    editForm.brand = data.brand || ''
    editForm.occurTime = data.occurTime ? dayjs(data.occurTime).toDate() : null
    editForm.featureDesc = data.featureDesc || ''
    editForm.contactName = data.contactName || ''
    editForm.contactPhone = data.contactPhone || ''
    editForm.expireTime = data.expireTime ? dayjs(data.expireTime).toDate() : null

    // 判断自定义分类/地点
    showEditCustomCategory.value = data.categoryId && !categoryOptions.includes(data.categoryId)
    showEditCustomLocation.value = data.locationId && !locationOptions.includes(data.locationId)

    // 展示已有图片
    if (data.images && Array.isArray(data.images)) {
      editImageFileList.value = data.images
        .map((img, index) => {
          const url = typeof img === 'string' ? img : img?.imageUrl || img?.url
          if (!url) return null
          return {
            uid: -index - 1,
            name: `image-${index + 1}`,
            url,
            status: 'success',
            isExisting: true
          }
        })
        .filter(Boolean)
        .slice(0, 6)
    }
  } catch {
    ElMessage.error('获取物品详情失败')
    editVisible.value = false
  } finally {
    editLoading.value = false
  }
}

function normalizeEditImageFiles(uploadFiles = []) {
  return uploadFiles.slice(0, 6).map((file, index) => ({
    ...file,
    uid: file.uid ?? Date.now() + index,
    name: file.name || `image-${index + 1}`,
    status: file.status || 'ready',
    isExisting: Boolean(file.isExisting || (!file.raw && file.url))
  }))
}

function syncEditImageFiles(uploadFiles = []) {
  editImagesChanged.value = true
  if (uploadFiles.length > 6) {
    ElMessage.warning('最多上传 6 张图片')
  }
  editImageFileList.value = normalizeEditImageFiles(uploadFiles)
}

function handleEditImageChange(uploadFile, uploadFiles) {
  syncEditImageFiles(uploadFiles)
}

function handleEditImageRemove(uploadFile, uploadFiles) {
  syncEditImageFiles(uploadFiles)
}

function handleEditImageExceed() {
  ElMessage.warning('最多上传 6 张图片')
}

async function handleEditSubmit() {
  if (!editFormRef.value) return
  const valid = await editFormRef.value.validate().catch(() => false)
  if (!valid) return

  editSubmitting.value = true
  try {
    let imageUrls = null // null 表示不修改图片
    if (editImagesChanged.value) {
      if (editImageFileList.value.length > 6) {
        ElMessage.warning('最多上传 6 张图片')
        return
      }
      imageUrls = []
      for (const file of editImageFileList.value) {
        if (file.isExisting && file.url) {
          imageUrls.push(file.url)
          continue
        }
        if (!file.raw && file.url) {
          imageUrls.push(file.url)
          continue
        }
        if (!file.raw) {
          continue
        }
        const uploadRes = await uploadFile(file.raw)
        if (uploadRes.data?.url) {
          imageUrls.push(uploadRes.data.url)
        }
      }
    }

    const data = {
      itemType: editForm.itemType,
      itemName: editForm.itemName,
      title: editForm.title,
      categoryId: editForm.categoryId,
      locationId: editForm.locationId,
      color: editForm.color || undefined,
      brand: editForm.brand || undefined,
      featureDesc: editForm.featureDesc,
      contactName: editForm.contactName,
      contactPhone: editForm.contactPhone,
      occurTime: editForm.occurTime ? dayjs(editForm.occurTime).format('YYYY-MM-DD') : null,
      expireTime: editForm.expireTime ? dayjs(editForm.expireTime).format('YYYY-MM-DD') : null
    }
    if (imageUrls !== null) {
      data.imageUrls = imageUrls
    }

    await updateItem(editingItemId.value, data)
    ElMessage.success('修改成功！')
    editVisible.value = false
    editImagesChanged.value = false
    fetchPublishItems()
  } catch (error) {
    ElMessage.error(error?.message || '修改失败，请重试')
  } finally {
    editSubmitting.value = false
  }
}

function resetEditForm() {
  if (editFormRef.value) {
    editFormRef.value.resetFields()
  }
  editImageFileList.value = []
  editImagesChanged.value = false
  showEditCustomCategory.value = false
  showEditCustomLocation.value = false
  editingItemId.value = null
}

onMounted(() => {
  fetchPublishItems()
})
</script>

<style scoped>
.mine-container {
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

.custom-input {
  margin-top: 8px;
}

/* 防止 el-form-item label 过长换行 */
.mine-container :deep(.el-form-item__label) {
  white-space: nowrap;
}
</style>
