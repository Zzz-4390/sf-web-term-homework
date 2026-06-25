<template>
  <div class="admin-items-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span><el-icon><GoodsFilled /></el-icon> 物品管理</span>
        </div>
      </template>

      <!-- 筛选 -->
      <el-form :model="filter" inline size="default" style="margin-bottom: 16px">
        <el-form-item label="关键字">
          <el-input v-model="filter.keyword" placeholder="搜索标题/物品名" clearable @clear="handleSearch" style="width: 180px" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="filter.itemType" placeholder="全部" clearable @change="handleSearch" style="width: 100px">
            <el-option label="失物" :value="1" />
            <el-option label="拾物" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filter.status" placeholder="全部" clearable @change="handleSearch" style="width: 110px">
            <el-option label="待认领" :value="1" />
            <el-option label="审核中" :value="2" />
            <el-option label="已认领" :value="3" />
            <el-option label="已过期" :value="4" />
            <el-option label="已下架" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="filter.categoryId" placeholder="全部分类" clearable filterable allow-create @change="handleSearch" style="width: 130px">
            <el-option v-for="opt in categoryOptions" :key="opt" :label="opt" :value="opt" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 表格 -->
      <el-table :data="itemList" stripe v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="编号" width="70" />
        <el-table-column prop="title" label="标题" min-width="140" show-overflow-tooltip />
        <el-table-column label="类型" width="70">
          <template #default="{ row }">
            <el-tag :type="row.itemType === 1 ? 'danger' : 'warning'" size="small">
              {{ row.itemType === 1 ? '失物' : '拾物' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publisherName" label="发布人" width="100" />
        <el-table-column prop="categoryName" label="分类" width="90" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="发布时间" width="150">
          <template #default="{ row }">
            {{ row.publishTime ? row.publishTime.replace('T', ' ') : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="过期时间" width="150">
          <template #default="{ row }">
            {{ row.expireTime ? row.expireTime.replace('T', ' ') : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="130" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 1 || row.status === 3"
              type="warning"
              size="small"
              @click="handleOffline(row)"
            >
              下架
            </el-button>
            <el-button
              v-else-if="row.status === 4"
              type="danger"
              size="small"
              @click="handleDelete(row)"
            >
              删除
            </el-button>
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
          @current-change="fetchItems"
          @size-change="fetchItems"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getItemPage, offlineItem, deleteItem } from '@/api/item'
import { ElMessage, ElMessageBox } from 'element-plus'

const itemList = ref([])
const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

const filter = reactive({
  keyword: '',
  itemType: null,
  status: null,
  categoryId: ''
})

// 预设选项
const categoryOptions = ['证件卡片', '电子产品', '书籍资料', '生活用品', '钱包钥匙']
const locationOptions = ['图书馆', '宿舍楼', '食堂', '体育馆', '教学楼']

function statusType(status) {
  const map = { 1: 'danger', 2: 'warning', 3: 'success', 4: 'info', 5: 'info' }
  return map[status] || 'info'
}

function statusLabel(status) {
  const map = { 1: '待认领', 2: '审核中', 3: '已认领', 4: '已过期', 5: '已下架' }
  return map[status] || '未知'
}

async function fetchItems() {
  loading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value
    }
    if (filter.keyword) params.keyword = filter.keyword
    if (filter.itemType !== null) params.itemType = filter.itemType
    if (filter.status !== null) params.status = filter.status
    if (filter.categoryId) params.categoryId = filter.categoryId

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
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  fetchItems()
}

function handleReset() {
  filter.keyword = ''
  filter.itemType = null
  filter.status = null
  filter.categoryId = ''
  handleSearch()
}

async function handleOffline(row) {
  try {
    await ElMessageBox.confirm(`确定要下架物品 "${row.title}" 吗？`, '确认下架', {
      confirmButtonText: '确定下架',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await offlineItem(row.id, '管理员下架')
    ElMessage.success('物品已下架')
    fetchItems()
  } catch {
    // 取消
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定要永久删除物品 "${row.title}" 吗？此操作不可恢复。`, '确认删除', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'error'
    })
    await deleteItem(row.id)
    ElMessage.success('物品已删除')
    fetchItems()
  } catch {
    // 取消
  }
}

onMounted(() => {
  fetchItems()
})
</script>

<style scoped>
.admin-items-container {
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
