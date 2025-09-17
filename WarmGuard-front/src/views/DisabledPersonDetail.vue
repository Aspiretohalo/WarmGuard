<template>
  <div class="disabled-person-detail">
    <div class="page-header">
      <h2>残疾人档案详情</h2>
      <div class="header-actions">
        <el-button type="primary" @click="editPerson">编辑</el-button>
        <el-button type="danger" @click="deletePerson">删除</el-button>
        <el-button @click="$router.back()">返回</el-button>
      </div>
    </div>

    <div class="detail-container" v-if="person" v-loading="loading">
      <el-card class="basic-info">
        <template #header>
          <div class="card-header">
            <span>基本信息</span>
          </div>
        </template>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="姓名">{{ person.name }}</el-descriptions-item>
          <el-descriptions-item label="性别">{{ person.gender }}</el-descriptions-item>
          <el-descriptions-item label="年龄">{{ person.age }}岁</el-descriptions-item>
          <el-descriptions-item label="出生日期">{{ formatDate(person.birthDate) }}</el-descriptions-item>
          <el-descriptions-item label="身份证号">{{ person.idCard }}</el-descriptions-item>
          <el-descriptions-item label="残疾类别">{{ person.disabilityType }}</el-descriptions-item>
          <el-descriptions-item label="残疾等级">{{ person.disabilityLevel }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ person.phone }}</el-descriptions-item>
          <el-descriptions-item label="家庭住址" :span="2">{{ person.address }}</el-descriptions-item>
        </el-descriptions>
      </el-card>

      <el-card class="contact-info">
        <template #header>
          <div class="card-header">
            <span>紧急联系人信息</span>
          </div>
        </template>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="紧急联系人">{{ person.emergencyContact }}</el-descriptions-item>
          <el-descriptions-item label="紧急联系电话">{{ person.emergencyPhone }}</el-descriptions-item>
        </el-descriptions>
      </el-card>

      <el-card class="remarks-info" v-if="person.remarks">
        <template #header>
          <div class="card-header">
            <span>备注信息</span>
          </div>
        </template>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="备注">{{ person.remarks }}</el-descriptions-item>
        </el-descriptions>
      </el-card>

      <el-card class="service-records">
        <template #header>
          <div class="card-header">
            <span>服务记录</span>
            <el-button class="add-btn" link @click="addServiceRecord">
              <el-icon>
                <Plus />
              </el-icon>
              新增服务记录
            </el-button>
          </div>
        </template>
        <el-table :data="serviceRecords" border style="width: 100%" empty-text="暂无服务记录">
          <el-table-column prop="serviceType" label="服务类型" width="120" align="center" />
          <el-table-column prop="serviceContent" label="服务内容" min-width="200" show-overflow-tooltip />
          <el-table-column prop="serviceTime" label="服务时间" width="120" align="center" />
          <el-table-column prop="serviceProvider" label="服务人" width="100" align="center" />
          <el-table-column label="操作" width="120" align="center" fixed="right">
            <template #default="{ row }">
              <el-button link class="view-btn" @click="viewServiceRecord(row.id)">查看</el-button>
              <el-button link class="edit-btn" @click="editServiceRecord(row.id)">编辑</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>

    <div v-else class="not-found">
      <el-empty description="未找到该残疾人档案" />
      <el-button @click="$router.push('/disabled-persons')">返回列表</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getDisabledPerson, deleteDisabledPerson } from '@/api/disabledPerson'
import { listServiceRecordByPerson, deleteServiceRecord } from '@/api/serviceRecord'
import { formatIsoDateTime } from '@/utils/time'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const person = ref<any>(null)        // 残疾人档案
const serviceRecords = ref<any[]>([]) // 服务记录

const personId = route.params.id as string

/* 加载档案 + 服务记录 */
const loadData = async () => {
  loading.value = true
  try {
    console.log('>>> 即将加载 id =', personId) // 看控制台
    const [p, records] = await Promise.all([
      getDisabledPerson(personId),
      listServiceRecordByPerson(personId)
    ])
    person.value = {
      ...p,
      createdAt: formatIsoDateTime(p.createdAt),
      updatedAt: formatIsoDateTime(p.updatedAt)
    }
    serviceRecords.value = records.map((r: any) => ({
      ...r,
      serviceTime: formatIsoDateTime(r.serviceTime)
    }))
  } catch (e: any) {
    ElMessage.error(e?.message || '加载失败')
  } finally {
    loading.value = false
  }
}

/* 编辑档案 */
const editPerson = () => {
  router.push(`/disabled-persons/edit/${personId}`)
}

/* 删除档案（含关联服务记录） */
const deletePerson = async () => {
  if (!person.value) return
  await ElMessageBox.confirm(
    `确定要删除 ${person.value.name} 的档案吗？此操作将同时删除相关的所有服务记录，且不可恢复！`,
    '删除确认',
    { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
  )
  try {
    // 1. 先删关联服务记录
    for (const r of serviceRecords.value) {
      await deleteServiceRecord(r.id)
    }
    // 2. 再删档案
    const ok = await deleteDisabledPerson(personId)
    if (ok) {
      ElMessage.success('删除成功')
      router.replace('/disabled-persons')
    } else {
      ElMessage.error('删除失败')
    }
  } catch (e: any) {
    ElMessage.error(e?.message || '删除出错')
  }
}

/* 新增服务记录（带参数跳转） */
const addServiceRecord = () => {
  router.push({ path: '/service-records/add', query: { personId } })
}

/* 查看 / 编辑服务记录 */
const viewServiceRecord = (id: number) => router.push(`/service-records/${id}`)
const editServiceRecord = (id: number) => router.push(`/service-records/edit/${id}`)

/* 日期格式化 */
const formatDate = (d: string) => formatIsoDateTime(d)

onMounted(() => {
  loadData();
  console.log(route.params.id)
}
)
</script>

<style scoped>
/* **************** 暖系动效档案页 **************** */
.disabled-person-detail {
  padding: 24px;
  min-height: 100vh;
  background: linear-gradient(135deg, #fffbf7 0%, #f9f0e6 100%);
  font-family: 'Quicksand', 'PingFang SC', sans-serif;
  animation: fadeIn 0.6s ease-out;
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
  animation: slideDown 0.5s ease-out;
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

.header-actions {
  display: flex;
  gap: 12px;
}

/* 卡片统一暖色 */
.detail-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.basic-info,
.contact-info,
.remarks-info,
.service-records {
  border-radius: 16px;
  border: 1px solid #ffd8c9;
  background: #fffaf3;
  box-shadow: 0 4px 12px rgba(255, 142, 114, 0.08);
  transition: all 0.3s ease;
}

.basic-info:hover,
.contact-info:hover,
.remarks-info:hover,
.service-records:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(255, 142, 114, 0.15);
}

/* 卡片头部 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
  color: #5c3d2e;
}

/* 描述列表暖色边框 */
:deep(.el-descriptions__table) {
  border-radius: 8px;
  overflow: hidden;
}

:deep(.el-descriptions__label) {
  background: #ffd8c9 !important;
  color: #5c3d2e !important;
  font-weight: 600;
}

:deep(.el-descriptions__content) {
  background: #fffaf3 !important;
  color: #8e6e65;
}

/* 表格暖色 */
:deep(.el-table) {
  border-radius: 8px;
  overflow: hidden;
}

:deep(.el-table th.el-table__cell) {
  background: linear-gradient(135deg, #ffd8c9 0%, #ffb8a9 100%);
  color: #fff;
  font-weight: 600;
}

:deep(.el-table tr:hover > td) {
  background: rgba(255, 142, 114, 0.06) !important;
}

/* 按钮暖色 */
.el-button--primary {
  border-radius: 8px;
  background: linear-gradient(135deg, #ff8e72 0%, #ff6f50 100%);
  border: none;
  transition: all 0.3s ease;
}

.el-button--primary:hover {
  transform: scale(1.05);
  box-shadow: 0 6px 16px rgba(255, 142, 114, 0.3);
}

.el-button--danger {
  border-radius: 8px;
  background: linear-gradient(135deg, #f56c6c 0%, #f89898 100%);
  border: none;
  transition: all 0.3s ease;
}

.el-button--danger:hover {
  transform: scale(1.05);
  box-shadow: 0 6px 16px rgba(245, 108, 108, 0.3);
}

/* 空状态 */
.not-found {
  text-align: center;
  padding: 60px 0;
  animation: fadeIn 0.5s ease-out;
}
</style>(record:any)