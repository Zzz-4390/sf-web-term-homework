<template>
  <div class="items-container">
    <!-- 筛选区域 -->
    <el-card shadow="hover" class="filter-card">
      <el-form :model="filter" label-width="60px" size="default">
        <el-row :gutter="16">
          <el-col :xs="24" :sm="12" :md="6">
            <el-form-item label="关键字">
              <el-input v-model="filter.keyword" placeholder="搜索物品标题/描述" clearable @clear="handleSearch" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12" :md="6">
            <el-form-item label="类型">
              <el-radio-group v-model="filter.itemType" @change="handleSearch">
                <el-radio-button label="">全部</el-radio-button>
                <el-radio-button label="1">失物</el-radio-button>
                <el-radio-button label="2">拾物</el-radio-button>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12" :md="4">
            <el-form-item label="分类">
              <el-select v-model="filter.categoryId" placeholder="选择分类" clearable filterable allow-create @change="handleSearch" style="width: 100%">
                <el-option v-for="opt in categoryOptions" :key="opt" :label="opt" :value="opt" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12" :md="4">
            <el-form-item label="地点">
              <el-select v-model="filter.locationId" placeholder="选择地点" clearable filterable allow-create @change="handleSearch" style="width: 100%">
                <el-option v-for="opt in locationOptions" :key="opt" :label="opt" :value="opt" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12" :md="4">
            <el-form-item label="状态">
              <el-select v-model="filter.status" placeholder="选择状态" clearable @change="handleSearch" style="width: 100%">
                <el-option label="待认领" :value="1" />
                <el-option label="审核中" :value="2" />
                <el-option label="已认领" :value="3" />
                <el-option label="已过期" :value="4" />
                <el-option label="已下架" :value="5" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="24" style="text-align: right">
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-col>
        </el-row>
      </el-form>
    </el-card>

    <!-- 物品卡片网格 -->
    <el-row :gutter="16" style="margin-top: 16px">
      <el-col v-for="item in itemList" :key="item.id" :xs="24" :sm="12" :md="8" :lg="6" style="margin-bottom: 16px">
        <el-card shadow="hover" class="item-card" @click="goDetail(item.id)">
          <div class="item-card-img">
            <el-image
              v-if="item.images && item.images.length > 0"
              :src="item.images[0]"
              fit="cover"
              style="width: 100%; height: 140px"
            >
              <template #error>
                <el-icon :size="48" color="#c0c4cc"><Picture /></el-icon>
              </template>
            </el-image>
            <el-icon v-else :size="48" color="#c0c4cc" class="default-icon"><Picture /></el-icon>
          </div>
          <div class="item-card-body">
            <h4 class="item-title" :title="item.title">{{ item.title }}</h4>
            <p class="item-name" :title="item.itemName">{{ item.itemName }}</p>
            <div class="item-tags">
              <el-tag size="small" type="primary">{{ item.categoryName || '未分类' }}</el-tag>
              <el-tag size="small" :type="item.itemType === 1 ? 'danger' : 'warning'">
                {{ item.itemType === 1 ? '失物' : '拾物' }}
              </el-tag>
            </div>
            <div class="item-meta">
              <span><el-icon><Location /></el-icon>{{ item.locationName || '未知' }}</span>
              <span><el-icon><Clock /></el-icon>{{ item.publishTime?.slice(0, 10) || item.publishTime }}</span>
            </div>
            <div class="item-status-bar">
              <el-tag :type="statusType(item.status)" size="small">
                {{ statusLabel(item.status) }}
              </el-tag>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 空状态 -->
    <el-empty v-if="!listLoading && itemList.length === 0" description="暂无物品数据" />

    <!-- 分页 -->
    <div class="pagination-wrap" v-if="total > 0">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :page-sizes="[12, 24, 48, 96]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @current-change="fetchItems"
        @size-change="fetchItems"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getItemPage } from '@/api/item'
const router = useRouter()

const itemList = ref([])
const listLoading = ref(false)
const pageNum = ref(1)
const pageSize = ref(12)
const total = ref(0)

const filter = reactive({
  keyword: '',
  itemType: '',
  categoryId: '',
  locationId: '',
  status: null
})

// 预设选项
const categoryOptions = ['证件卡片', '电子产品', '书籍资料', '生活用品', '钱包钥匙']
const locationOptions = ['图书馆', '宿舍楼', '食堂', '体育馆', '教学楼']

function statusType(status) {
  const map = { 1: 'success', 2: 'warning', 3: 'primary', 4: 'info', 5: 'danger' }
  return map[status] || 'info'
}

function statusLabel(status) {
  const map = { 1: '待认领', 2: '审核中', 3: '已认领', 4: '已过期', 5: '已下架' }
  return map[status] || '未知'
}

async function fetchItems() {
  listLoading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      ...filter
    }
    // 移除空值参数
    Object.keys(params).forEach((key) => {
      if (params[key] === '' || params[key] === null || params[key] === undefined) {
        delete params[key]
      }
    })
    const res = await getItemPage(params)
    const data = res.data
    if (data?.list) {
      itemList.value = data.list
      total.value = data.total || 0
    } else if (Array.isArray(data)) {
      itemList.value = data
      total.value = data.length
    } else {
      itemList.value = []
      total.value = 0
    }
  } catch {
    itemList.value = []
    total.value = 0
  } finally {
    listLoading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  fetchItems()
}

function handleReset() {
  filter.keyword = ''
  filter.itemType = ''
  filter.categoryId = ''
  filter.locationId = ''
  filter.status = null
  handleSearch()
}

function goDetail(id) {
  router.push(`/items/${id}`)
}

onMounted(() => {
  fetchItems()
})
</script>

<style scoped>
.items-container {
  padding: 0;
}

.filter-card {
  border-radius: 8px;
}

.item-card {
  border-radius: 8px;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  overflow: hidden;
}

.item-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);
}

.item-card-img {
  height: 140px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f7fa;
  border-radius: 4px 4px 0 0;
  overflow: hidden;
}

.default-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
}

.item-card-body {
  padding: 12px;
}

.item-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-name {
  font-size: 12px;
  color: #909399;
  margin: 0 0 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-tags {
  display: flex;
  gap: 4px;
  margin-bottom: 8px;
  flex-wrap: wrap;
}

.item-meta {
  font-size: 12px;
  color: #909399;
  display: flex;
  flex-direction: column;
  gap: 4px;
  margin-bottom: 8px;
}

.item-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.item-status-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
