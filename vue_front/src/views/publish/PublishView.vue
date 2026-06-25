<template>
  <div class="publish-container">
    <el-card shadow="hover">
      <template #header>
        <span><el-icon><Edit /></el-icon> 发布物品信息</span>
      </template>
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        size="default"
        v-loading="submitting"
      >
        <el-form-item label="信息类型" prop="itemType">
          <el-radio-group v-model="form.itemType">
            <el-radio :value="1">失物</el-radio>
            <el-radio :value="2">拾物</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="物品名称" prop="itemName">
              <el-input v-model="form.itemName" placeholder="请输入物品名称" maxlength="80" show-word-limit />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="物品标题" prop="title">
              <el-input v-model="form.title" placeholder="请输入标题，如：在图书馆捡到一个钱包" maxlength="100" show-word-limit />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="分类" prop="categoryId">
              <el-select v-model="form.categoryId" placeholder="请选择分类" clearable @change="onCategoryChange" style="width: 100%">
                <el-option v-for="opt in categoryOptions" :key="opt" :label="opt" :value="opt" />
              </el-select>
              <el-input
                v-if="showCustomCategory"
                v-model="form.categoryId"
                placeholder="请输入自定义分类名称"
                maxlength="50"
                class="custom-input"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="地点" prop="locationId">
              <el-select v-model="form.locationId" placeholder="请选择地点" clearable @change="onLocationChange" style="width: 100%">
                <el-option v-for="opt in locationOptions" :key="opt" :label="opt" :value="opt" />
              </el-select>
              <el-input
                v-if="showCustomLocation"
                v-model="form.locationId"
                placeholder="请输入自定义地点名称"
                maxlength="100"
                class="custom-input"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="颜色" prop="color">
              <el-input v-model="form.color" placeholder="如：黑色、白色" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="品牌" prop="brand">
              <el-input v-model="form.brand" placeholder="如：Apple、Nike" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="遗失/拾取时间" prop="lostTime">
              <el-date-picker
                v-model="form.lostTime"
                type="date"
                placeholder="选择日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="特征描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="请详细描述物品的特征，便于匹配"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="联系人" prop="contactPerson">
              <el-input v-model="form.contactPerson" placeholder="请输入联系人姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="form.contactPhone" placeholder="请输入手机号" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="物品图片">
          <el-upload
            :auto-upload="false"
            list-type="picture-card"
            :limit="6"
            :on-change="handleImageChange"
            :on-remove="handleImageRemove"
            accept="image/*"
            :file-list="form.images"
          >
            <el-icon><Plus /></el-icon>
            <template #tip>
              <div style="font-size: 12px; color: #909399; margin-top: 4px;">
                最多上传6张图片，支持JPG/PNG格式
              </div>
            </template>
          </el-upload>
        </el-form-item>

        <el-form-item label="过期时间" prop="expireTime">
          <el-date-picker
            v-model="form.expireTime"
            type="date"
            placeholder="选择过期日期"
            style="width: 100%"
            :disabled-date="disablePastDate"
          />
          <div style="font-size: 12px; color: #909399; margin-left: 8px;">默认30天后过期</div>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handleSubmit" size="large">
            {{ submitting ? '发布中...' : '发布物品' }}
          </el-button>
          <el-button @click="handleReset" size="large">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { publishItem } from '@/api/item'
import { uploadFile } from '@/api/upload'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)
const fileList = ref([])

// 分类预设选项
const categoryOptions = ['证件卡片', '电子产品', '书籍资料', '生活用品', '钱包钥匙', '其他']
// 地点预设选项
const locationOptions = ['图书馆', '宿舍楼', '食堂', '体育馆', '教学楼', '其他']

const showCustomCategory = ref(false)
const showCustomLocation = ref(false)

function onCategoryChange(val) {
  if (val === '其他') {
    showCustomCategory.value = true
    form.categoryId = ''
  } else {
    showCustomCategory.value = false
    form.categoryId = val
  }
}

function onLocationChange(val) {
  if (val === '其他') {
    showCustomLocation.value = true
    form.locationId = ''
  } else {
    showCustomLocation.value = false
    form.locationId = val
  }
}

// 默认过期时间为30天后
function getDefaultExpire() {
  const d = new Date()
  d.setDate(d.getDate() + 30)
  return d
}

const form = reactive({
  itemType: 1,
  itemName: '',
  title: '',
  categoryId: '',
  locationId: '',
  color: '',
  brand: '',
  lostTime: null,
  description: '',
  contactPerson: '',
  contactPhone: '',
  expireTime: getDefaultExpire(),
  images: []
})

const rules = reactive({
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
  lostTime: [{ required: true, message: '请选择遗失/拾取时间', trigger: 'change' }],
  description: [
    { required: true, message: '请输入特征描述', trigger: 'blur' },
    { min: 10, max: 500, message: '特征描述长度在 10 到 500 个字符', trigger: 'blur' }
  ],
  contactPerson: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号格式', trigger: 'blur' }
  ],
  expireTime: [{ required: true, message: '请选择过期时间', trigger: 'change' }]
})

function disablePastDate(time) {
  return time.getTime() < Date.now() - 86400000
}

function handleImageChange(uploadFile) {
  form.images.push(uploadFile)
}

function handleImageRemove(uploadFile) {
  const index = form.images.findIndex((f) => f.uid === uploadFile.uid)
  if (index > -1) {
    form.images.splice(index, 1)
  }
}

async function handleSubmit() {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    // 先上传所有图片
    const imageUrls = []
    for (const file of form.images) {
      if (file.raw) {
        const uploadRes = await uploadFile(file.raw)
        if (uploadRes.data?.url) {
          imageUrls.push(uploadRes.data.url)
        }
      }
    }

    const data = {
      itemType: form.itemType,
      itemName: form.itemName,
      title: form.title,
      categoryId: form.categoryId,
      locationId: form.locationId,
      color: form.color || undefined,
      brand: form.brand || undefined,
      featureDesc: form.description,
      contactName: form.contactPerson,
      contactPhone: form.contactPhone,
      occurTime: form.lostTime ? dayjs(form.lostTime).format('YYYY-MM-DD') : null,
      expireTime: form.expireTime ? dayjs(form.expireTime).format('YYYY-MM-DD') : null,
      imageUrls: imageUrls.length > 0 ? imageUrls : undefined
    }

    await publishItem(data)
    ElMessage.success('发布成功！')
    router.push('/mine')
  } catch (error) {
    ElMessage.error(error?.message || '发布失败，请重试')
  } finally {
    submitting.value = false
  }
}

function handleReset() {
  if (formRef.value) {
    formRef.value.resetFields()
  }
  form.itemType = 1
  form.expireTime = getDefaultExpire()
  form.images = []
  showCustomCategory.value = false
  showCustomLocation.value = false
}

onMounted(() => {
})
</script>

<style scoped>
.publish-container {
  max-width: 900px;
  margin: 0 auto;
}

/* 防止长 label（如"遗失/拾取时间"）被自动换行 */
.publish-container :deep(.el-form-item__label) {
  white-space: nowrap;
}

/* 自定义输入框 */
.custom-input {
  margin-top: 8px;
}
</style>
