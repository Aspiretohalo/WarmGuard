<template>
  <div class="disabled-persons">
    <div class="page-header">
      <h2>残疾人档案管理</h2>
      <el-button type="primary" @click="$router.push('/disabled-persons/add')">
        <el-icon>
          <Plus />
        </el-icon>
        新增档案
      </el-button>
    </div>

    <div class="search-section">
      <el-row :gutter="20">
        <el-col :span="8">
          <el-input v-model="searchForm.name" placeholder="请输入姓名搜索" clearable @clear="handleSearch"
            @keyup.enter="handleSearch">
            <template #prefix>
              <el-icon>
                <Search />
              </el-icon>
            </template>
          </el-input>
        </el-col>
        <el-col :span="8">
          <el-select v-model="searchForm.disabilityType" placeholder="请选择残疾类别" clearable @change="handleSearch">
            <el-option v-for="type in disabilityTypes" :key="type" :label="type" :value="type" />
          </el-select>
        </el-col>
        <el-col :span="8">
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-col>
      </el-row>
    </div>

    <div class="table-section">
      <el-table :data="tableData" border style="width: 100%" v-loading="loading">
        <el-table-column prop="name" label="姓名" width="100" align="center" />
        <el-table-column prop="gender" label="性别" width="60" align="center" />
        <el-table-column prop="age" label="年龄" width="60" align="center" />
        <el-table-column prop="disabilityType" label="残疾类别" width="100" align="center" />
        <el-table-column prop="disabilityLevel" label="残疾等级" width="80" align="center" />
        <el-table-column prop="idCard" label="身份证号" width="180" align="center" />
        <el-table-column prop="phone" label="联系电话" width="120" align="center" />
        <el-table-column prop="address" label="家庭住址" min-width="200" show-overflow-tooltip />
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDetail(row.id)">
              查看
            </el-button>
            <el-button type="primary" link @click="editPerson(row.id)">
              编辑
            </el-button>
            <el-button type="danger" link @click="deletePerson(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination v-model:current-page="pagination.current" v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]" :total="Number(pagination.total)" layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange" @current-change="handlePageChange" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageDisabledPerson, deleteDisabledPerson } from '@/api/disabledPerson'
import { formatIsoDateTime } from '@/utils/time'

const router = useRouter()

const loading = ref(false)
const searchForm = reactive({
  name: '',
  disabilityType: ''
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const tableData = ref<any[]>([]) // 后端真实数据

const disabilityTypes = [
  '肢体残疾', '视力残疾', '听力残疾', '言语残疾', '智力残疾', '精神残疾', '多重残疾'
]

/* 统一拉数据 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await pageDisabledPerson({
      current: pagination.current,
      size: pagination.size,
      name: searchForm.name.trim() || undefined,
      disabilityType: searchForm.disabilityType || undefined
    })
    tableData.value = res.records.map((p: any) => ({
      ...p,
      createdAt: formatIsoDateTime(p.createdAt),
      updatedAt: formatIsoDateTime(p.updatedAt)
    }))
    pagination.total = res.total
  } catch (e: any) {
    ElMessage.error(e?.message || '加载失败')
  } finally {
    loading.value = false
  }
}

// 翻页 → 保持当前页码，只拉数据
const handlePageChange = (page: number) => {
  pagination.current = page
  console.log('翻页 → 保持当前页码，只拉数据', pagination.current);
  
  loadData()
}

// 改每页条数 → 回到第一页再拉数据
const handleSizeChange = (size: number) => {
  pagination.size = size
  pagination.current = 1   // 条数变了，回到第一页
  loadData()
}

// 搜索 → 回到第一页再拉数据
const handleSearch = () => {
  pagination.current = 1
  loadData()
}

const resetSearch = () => {
  searchForm.name = ''
  searchForm.disabilityType = ''
  loadData()
}

const viewDetail = (id: number) => {
  console.log('>>> 即将跳转 id =', id) // 看控制台
  router.push(`/disabled-persons/${id}`)
}

const editPerson = (id: number) => {
  console.log('>>> 即将跳转 id =', id) // 看控制台
  router.push(`/disabled-persons/edit/${id}`)
}

const deletePerson = async (person: any) => {
  await ElMessageBox.confirm(
    `确定要删除 ${person.name} 的档案吗？此操作不可恢复！`,
    '删除确认',
    { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
  )
  try {
    const ok = await deleteDisabledPerson(person.id)
    if (ok) {
      ElMessage.success('删除成功')
      await loadData() // 重新拉当前页
    } else {
      ElMessage.error('删除失败')
    }
  } catch (e: any) {
    ElMessage.error(e?.message || '删除出错')
  }
}

onMounted(() => loadData())
</script>

<style scoped>
/* **************** 暖系动效档案列表 **************** */
.disabled-persons {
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

/* 顶部操作区 */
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

/* 搜索区域 */
.search-section {
  background: #fffaf3;
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 24px;
  box-shadow: 0 4px 12px rgba(255, 142, 114, 0.08);
}

.el-input__wrapper,
.el-select__wrapper {
  border-radius: 12px;
  background: #fffaf3;
  border: 1px solid #ffd8c9;
  transition: all 0.3s ease;
}

.el-input__wrapper:hover,
.el-select__wrapper:hover {
  border-color: #ff8e72;
  box-shadow: 0 0 0 3px rgba(255, 142, 114, 0.1);
}

.el-input__wrapper:focus-within,
.el-select__wrapper:focus-within {
  border-color: #ff6f50;
  box-shadow: 0 0 0 3px rgba(255, 111, 80, 0.2);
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

/* 按钮通用 */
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

/* 主按钮 - 新增/搜索 */
.el-button--primary {
  background: linear-gradient(135deg, #ffb8a9 0%, #ff8e72 100%);
  border: none;
  color: #fff;
}

.el-button--primary:hover {
  transform: translateY(-2px) scale(1.03);
  box-shadow: 0 8px 20px rgba(255, 142, 114, 0.35);
}

/* 默认按钮 - 重置 */
.el-button:not(.el-button--primary):not(.el-button--danger):not(.is-link) {
  background: #fffaf3;
  border: 1px solid #ffd8c9;
  color: #8e6e65;
}

.el-button:not(.el-button--primary):not(.el-button--danger):not(.is-link):hover {
  border-color: #ff8e72;
  color: #ff6f50;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 142, 114, 0.15);
}

/* 危险按钮 - 删除 */
.el-button--danger {
  background: linear-gradient(135deg, #f56c6c 0%, #f89898 100%);
  border: none;
  color: #fff;
}

.el-button--danger:hover {
  transform: translateY(-2px) scale(1.03);
  box-shadow: 0 8px 20px rgba(245, 108, 108, 0.35);
}

/* 表格文字链接按钮 - 高反差 */
.el-button.is-link {
  font-weight: 600;
  transition: all 0.3s ease;
  margin: 0 4px;
}

.el-button.is-link.view {
  color: #ff6f50 !important;
}

.el-button.is-link.view:hover {
  color: #ff8e72 !important;
  transform: scale(1.1);
}

.el-button.is-link.edit {
  color: #67c23a !important;
}

.el-button.is-link.edit:hover {
  color: #5cb300 !important;
  transform: scale(1.1);
}

.el-button.is-link.del {
  color: #f56c6c !important;
}

.el-button.is-link.del:hover {
  color: #f89898 !important;
  transform: scale(1.1);
}

/* 点击波纹 */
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