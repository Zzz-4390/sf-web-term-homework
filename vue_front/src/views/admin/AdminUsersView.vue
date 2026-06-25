<template>
  <div class="admin-users-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span><el-icon><User /></el-icon> 用户管理</span>
          <el-button type="primary" @click="showAddDialog = true" v-if="isSuperAdmin">
            <el-icon><Plus /></el-icon> 新增用户
          </el-button>
        </div>
      </template>

      <!-- 搜索 -->
      <el-form :model="filter" inline size="default" style="margin-bottom: 16px">
        <el-form-item>
          <el-input v-model="filter.keyword" placeholder="搜索用户名/真实姓名" clearable @clear="handleSearch" style="width: 220px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 表格 -->
      <el-table :data="userList" stripe v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="realName" label="真实姓名" width="120" />
        <el-table-column prop="phone" label="手机" width="130" />
        <el-table-column prop="email" label="邮箱" min-width="160" show-overflow-tooltip />
        <el-table-column label="用户类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.userType === 2 || row.userType === 'ADMIN' ? 'danger' : 'primary'" size="small">
              {{ row.userType === 2 || row.userType === 'ADMIN' ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="150">
          <template #default="{ row }">
            {{ row.createTime ? row.createTime.replace('T', ' ') : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <!-- 非终极管理员不可操作管理员用户 -->
            <template v-if="isSuperAdmin || !(row.roles && row.roles.some(r => r.roleCode === 'ADMIN'))">
              <el-button
                :type="row.status === 1 ? 'warning' : 'success'"
                size="small"
                @click="handleToggleStatus(row)"
              >
                {{ row.status === 1 ? '禁用' : '启用' }}
              </el-button>
              <el-button
                v-if="isSuperAdmin"
                type="primary"
                size="small"
                @click="handleAssignRole(row)"
              >
                分配角色
              </el-button>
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
          @current-change="fetchUsers"
          @size-change="fetchUsers"
        />
      </div>
    </el-card>

    <!-- 新增用户 Dialog -->
    <el-dialog v-model="showAddDialog" title="新增用户" width="520px" :close-on-click-modal="false">
      <el-form :model="addForm" :rules="addRules" ref="addFormRef" label-width="90px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="addForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="addForm.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="addForm.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="addForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="addForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="用户类型" prop="userType">
          <el-select v-model="addForm.userType" placeholder="请选择用户类型" style="width: 100%">
            <el-option label="普通用户" value="STUDENT" />
            <el-option label="管理员" value="ADMIN" />
          </el-select>
        </el-form-item>
        <el-form-item label="角色" prop="roleId">
          <el-radio-group v-model="addForm.roleId">
            <el-radio v-for="role in allRoles" :key="role.id" :value="role.id">
              {{ role.roleName }}
            </el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" :loading="addLoading" @click="handleAddUser">确定新增</el-button>
      </template>
    </el-dialog>

    <!-- 分配角色 Dialog -->
    <el-dialog v-model="showRoleDialog" title="分配角色" width="420px" :close-on-click-modal="false">
      <el-radio-group v-model="selectedRoleId">
        <el-radio v-for="role in allRoles" :key="role.id" :value="role.id">
          {{ role.roleName }}
        </el-radio>
      </el-radio-group>
      <template #footer>
        <el-button @click="showRoleDialog = false">取消</el-button>
        <el-button type="primary" :loading="roleLoading" @click="handleSaveRole">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { getUserPage, createUser, updateUserStatus, updateUserRoles, getAllRoles } from '@/api/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

// 是否终极管理员（username 为 admin）
const isSuperAdmin = computed(() => userStore.userInfo?.username === 'admin')

const userList = ref([])
const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

const filter = reactive({
  keyword: ''
})

// 所有角色
const allRoles = ref([])

// 新增用户
const showAddDialog = ref(false)
const addLoading = ref(false)
const addFormRef = ref(null)
const addForm = reactive({
  username: '',
  password: '',
  realName: '',
  phone: '',
  email: '',
  userType: '',
  roleId: null
})
const addRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 50, message: '用户名长度 2-50 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 3, max: 50, message: '密码长度 3-50 个字符', trigger: 'blur' }
  ],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  userType: [{ required: true, message: '请选择用户类型', trigger: 'change' }],
  roleId: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

// 分配角色
const showRoleDialog = ref(false)
const roleLoading = ref(false)
const currentUser = ref(null)
const selectedRoleId = ref(null)

async function fetchRoles() {
  try {
    const res = await getAllRoles()
    allRoles.value = res.data || []
  } catch {
    allRoles.value = []
  }
}

async function fetchUsers() {
  loading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value
    }
    if (filter.keyword) params.keyword = filter.keyword
    const res = await getUserPage(params)
    const data = res.data
    if (data?.list) {
      userList.value = data.list
      total.value = data.total || 0
    } else if (Array.isArray(data)) {
      userList.value = data
      total.value = data.length
    } else {
      userList.value = []
      total.value = 0
    }
  } catch {
    userList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  fetchUsers()
}

function handleReset() {
  filter.keyword = ''
  handleSearch()
}

async function handleToggleStatus(row) {
  const action = row.status === 1 ? '禁用' : '启用'
  try {
    await ElMessageBox.confirm(`确定要${action}用户 "${row.username}" 吗？`, '确认操作', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const newStatus = row.status === 1 ? 0 : 1
    await updateUserStatus(row.id, newStatus)
    ElMessage.success(`用户已${action}`)
    fetchUsers()
  } catch {
    // 取消操作
  }
}

function handleAssignRole(row) {
  currentUser.value = row
  // row.roles 是 SysRole 对象数组，取第一个角色的 id
  selectedRoleId.value = row.roles?.[0]?.id || null
  showRoleDialog.value = true
}

async function handleSaveRole() {
  if (!currentUser.value) return
  roleLoading.value = true
  try {
    await updateUserRoles(currentUser.value.id, selectedRoleId.value ? [selectedRoleId.value] : [])
    ElMessage.success('角色分配成功')
    showRoleDialog.value = false
    fetchUsers()
  } catch {
    ElMessage.error('角色分配失败')
  } finally {
    roleLoading.value = false
  }
}

async function handleAddUser() {
  if (!addFormRef.value) return
  const valid = await addFormRef.value.validate().catch(() => false)
  if (!valid) return

  addLoading.value = true
  try {
    await createUser({
      username: addForm.username,
      password: addForm.password,
      realName: addForm.realName,
      phone: addForm.phone,
      email: addForm.email || undefined,
      userType: addForm.userType,
      roleIds: addForm.roleId ? [addForm.roleId] : []
    })
    ElMessage.success('用户创建成功')
    showAddDialog.value = false
    fetchUsers()
    // 重置表单
    addFormRef.value.resetFields()
    addForm.roleId = null
  } catch (error) {
    ElMessage.error(error?.message || '创建用户失败')
  } finally {
    addLoading.value = false
  }
}

onMounted(() => {
  fetchRoles()
  fetchUsers()
})
</script>

<style scoped>
.admin-users-container {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
  font-size: 15px;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
