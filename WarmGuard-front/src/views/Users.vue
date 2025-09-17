<template>
  <div class="users-management">
    <div class="page-header">
      <h2>用户管理</h2>
      <el-button type="primary" @click="$router.push('/users/add')">
        <el-icon>
          <Plus />
        </el-icon>
        新增用户
      </el-button>
    </div>

    <div class="table-section">
      <el-table :data="userList" border style="width: 100%" v-loading="loading">
        <el-table-column prop="userName" label="用户名" align="center" />
        <el-table-column prop="userAccount" label="用户账号" align="center" />
        <el-table-column prop="role" label="角色" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="row.role === 'admin' ? 'danger' : 'success'">
              {{ row.role === 'admin' ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" align="center">
          <template #default="{ row }">
            {{ formatIsoDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="editUser(row.id)">
              编辑
            </el-button>
            <el-button type="danger" link @click="handleDeleteUser(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination v-model:current-page="pagination.current" v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]" :total="pagination.total" layout="total, sizes, prev, pager, next, jumper"
          @size-change="handlePageChange" @current-change="handlePageChange" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import type { User } from '@/stores/user'
import { deleteUser, getUserList } from '@/api/user'
import { formatIsoDateTime } from '@/utils/time'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const userList = ref<any[]>([])
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const allUsers = computed(() => {
  return userStore.getAllUsers()
})

const handlePageChange = () => {
  pagination.total = allUsers.value.length
}

const editUser = (id: number) => {
  router.push(`/users/edit/${id}`)
}

const handleDeleteUser = async (user: User) => {
  if (user.userName === 'admin') {
    ElMessage.warning('不能删除管理员账户')
    return
  }

  await ElMessageBox.confirm(
    `确定要删除用户 ${user.userName} 吗？此操作不可恢复！`,
    '删除确认',
    { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
  )

  try {
    const ok = await deleteUser(user.id)   // 调接口
    if (ok) {
      ElMessage.success('删除成功')
      // 重新拉取当前页数据
      const res = await getUserList()
      userList.value = res.records
      pagination.total = Number(res.total)
    } else {
      ElMessage.error('删除失败')
    }
  } catch (e: any) {
    ElMessage.error(e?.message || '删除出错')
  }
}

onMounted(async () => {
  handlePageChange()
  const res = await getUserList()
  userList.value = res.records
  pagination.total = Number(res.total)
})
</script>

<style scoped>
/* **************** 暖系动效用户管理 **************** */
.users-management {
  padding: 24px;
  min-height: 100vh;
  background: linear-gradient(135deg, #fffbf7 0%, #f9f0e6 100%);
  font-family: 'Quicksand', 'PingFang SC', sans-serif;
  animation: fadeIn 0.8s ease-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }

  to {
    opacity: 1;
  }
}

/* 顶部操作栏 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  animation: slideDown 0.6s ease-out;
}

@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.page-header h2 {
  margin: 0;
  color: #5c3d2e;
  font-size: 26px;
  font-weight: 600;
}

/* 表格区域 */
.table-section {
  background: #fffaf3;
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 4px 12px rgba(255, 142, 114, 0.08);
}

.el-table {
  border-radius: 12px;
  overflow: hidden;
}

.el-table th.el-table__cell {
  background: linear-gradient(135deg, #ffd8c9 0%, #ffb8a9 100%);
  color: #fff;
  font-weight: 600;
}

.el-table tr:hover>td {
  background: rgba(255, 142, 114, 0.06) !important;
}

/* 分页 */
.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.el-pagination {
  padding: 4px;
  background: #fffaf3;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(255, 142, 114, 0.08);
}

/* 按钮暖色动效 */
.el-button {
  border-radius: 12px;
  font-weight: 600;
  letter-spacing: 0.5px;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.el-button:not(.is-disabled):active {
  transform: scale(0.98);
}

.el-button::after {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  width: 0;
  height: 0;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.4);
  transform: translate(-50%, -50%);
  transition: width 0.4s, height 0.4s;
}

.el-button:active::after {
  width: 300px;
  height: 300px;
}

/* 主按钮 - 新增 */
.el-button--primary {
  background: linear-gradient(135deg, #ffb8a9 0%, #ff8e72 100%);
  border: none;
  color: #fff;
}

.el-button--primary:hover {
  transform: translateY(-2px) scale(1.03);
  box-shadow: 0 8px 20px rgba(255, 142, 114, 0.35);
}

/* 表格文字链接按钮 - 高反差 */
.el-button.is-link {
  font-weight: 600;
  transition: all 0.3s ease;
  margin: 0 4px;
}

.el-button.is-link.edit {
  color: #67c23a !important;
}

.el-button.is-link.edit:hover {
  color: #5cb300 !important;
  transform: scale(1.1);
}

.el-button.is-link.toggle {
  color: #ff6f50 !important;
}

.el-button.is-link.toggle:hover {
  color: #ff8e72 !important;
  transform: scale(1.1);
}

.el-button.is-link.del {
  color: #f56c6c !important;
}

.el-button.is-link.del:hover {
  color: #f89898 !important;
  transform: scale(1.1);
}

/* 禁用状态 */
.el-button.is-disabled {
  background: #f5f5f5 !important;
  border-color: #e0e0e0 !important;
  color: #c0c0c0 !important;
  cursor: not-allowed !important;
  transform: none !important;
  box-shadow: none !important;
}
</style>