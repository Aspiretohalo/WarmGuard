<template>
  <div class="service-record-detail">
    <div class="page-header">
      <el-button type="primary" @click="$router.push('/service-records')">
        <el-icon>
          <ArrowLeft />
        </el-icon>
        返回列表
      </el-button>
      <div class="header-actions">
        <el-button type="primary" @click="editRecord">
          <el-icon>
            <Edit />
          </el-icon>
          编辑
        </el-button>
        <el-button type="danger" @click="deleteRecord">
          <el-icon>
            <Delete />
          </el-icon>
          删除
        </el-button>
      </div>
    </div>

    <div class="detail-content">
      <el-card class="record-info">
        <template #header>
          <div class="card-header">
            <span>服务记录详情</span>
          </div>
        </template>

        <div class="info-grid" v-if="record">
          <el-row :gutter="20">
            <el-col :span="12">
              <div class="info-item">
                <label>服务对象：</label>
                <span>{{ record.personName }}</span>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="info-item">
                <label>服务时间：</label>
                <span>{{ record.serviceTime }}</span>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="info-item">
                <label>服务类型：</label>
                <el-tag type="primary">{{ record.serviceType }}</el-tag>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="info-item">
                <label>服务提供者：</label>
                <span>{{ record.serviceProvider }}</span>
              </div>
            </el-col>
            <el-col :span="24">
              <div class="info-item">
                <label>服务内容：</label>
                <div class="content-box">{{ record.serviceContent }}</div>
              </div>
            </el-col>
            <el-col :span="24" v-if="record.remarks">
              <div class="info-item">
                <label>备注信息：</label>
                <div class="content-box">{{ record.remarks }}</div>
              </div>
            </el-col>
          </el-row>

          <div class="record-meta">
            <div class="meta-item">
              <label>创建时间：</label>
              <span>{{ record.createdAt }}</span>
            </div>
            <div class="meta-item">
              <label>更新时间：</label>
              <span>{{ record.updatedAt }}</span>
            </div>
          </div>
        </div>

        <div v-else class="empty-state">
          <el-empty description="未找到服务记录" />
        </div>
      </el-card>

      <!-- 关联的残疾人档案信息 -->
      <el-card class="person-info" v-if="relatedPerson">
        <template #header>
          <div class="card-header">
            <span>关联档案信息</span>
            <el-button type="primary" link @click="viewPersonDetail">
              查看详情
            </el-button>
          </div>
        </template>

        <el-descriptions :column="2" border>
          <el-descriptions-item label="姓名">{{ relatedPerson.name }}</el-descriptions-item>
          <el-descriptions-item label="性别">{{ relatedPerson.gender }}</el-descriptions-item>
          <el-descriptions-item label="年龄">{{ relatedPerson.age }}岁</el-descriptions-item>
          <el-descriptions-item label="残疾类别">{{ relatedPerson.disabilityType }}</el-descriptions-item>
          <el-descriptions-item label="残疾等级">{{ relatedPerson.disabilityLevel }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ relatedPerson.phone }}</el-descriptions-item>
          <el-descriptions-item label="家庭住址" :span="2">{{ relatedPerson.address }}</el-descriptions-item>
        </el-descriptions>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getServiceRecord, deleteServiceRecord } from '@/api/serviceRecord'
import { listDisabledPerson } from '@/api/disabledPerson'
import { formatIsoDateTime } from '@/utils/time'

const route = useRoute()
const router = useRouter()

const record = ref<any>(null)          // 服务记录
const relatedPerson = ref<any>(null)   // 关联残疾人

const recordId = route.params.id as string

/* 加载详情 */
const loadRecordDetail = async () => {
  try {
    const [recordData, personList] = await Promise.all([
      getServiceRecord(recordId),
      listDisabledPerson()
    ])
    record.value = {
      ...recordData,
      serviceTime: formatIsoDateTime(recordData.serviceTime),
      createdAt: formatIsoDateTime(recordData.createdAt),
      updatedAt: formatIsoDateTime(recordData.updatedAt)
    }
    // 匹配关联残疾人
    relatedPerson.value = personList.find((p: any) => p.id === recordData.personId) || null
  } catch (e: any) {
    ElMessage.error(e?.message || '加载失败')
  }
}

/* 编辑 */
const editRecord = () => {
  router.push(`/service-records/edit/${recordId}`)
}

/* 删除 */
const deleteRecord = async () => {
  await ElMessageBox.confirm(
    `确定要删除这条服务记录吗？此操作不可恢复！`,
    '删除确认',
    { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
  )
  try {
    const ok = await deleteServiceRecord(recordId)
    if (ok) {
      ElMessage.success('删除成功')
      router.replace('/service-records') // 返回列表
    } else {
      ElMessage.error('删除失败')
    }
  } catch (e: any) {
    ElMessage.error(e?.message || '删除出错')
  }
}

/* 查看残疾人详情 */
const viewPersonDetail = () => {
  if (relatedPerson.value) {
    router.push(`/disabled-persons/${relatedPerson.value.id}`)
  }
}

onMounted(() => loadRecordDetail())
</script>

<style scoped>
/* **************** 暖系动效服务记录详情 **************** */
.service-record-detail {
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

.header-actions {
  display: flex;
  gap: 12px;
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

/* 返回按钮 */
.el-button:not(.el-button--primary):not(.el-button--danger) {
  background: #fffaf3;
  border: 1px solid #ffd8c9;
  color: #8e6e65;
}

.el-button:not(.el-button--primary):not(.el-button--danger):hover {
  border-color: #ff8e72;
  color: #ff6f50;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 142, 114, 0.15);
}

/* 主按钮 - 编辑 */
.el-button--primary {
  background: linear-gradient(135deg, #ffb8a9 0%, #ff8e72 100%);
  border: none;
  color: #fff;
}

.el-button--primary:hover {
  transform: translateY(-2px) scale(1.03);
  box-shadow: 0 8px 20px rgba(255, 142, 114, 0.35);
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

/* 卡片统一暖白 */
.detail-content {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.record-info,
.person-info {
  background: #fffaf3;
  border-radius: 16px;
  border: 1px solid #ffd8c9;
  box-shadow: 0 4px 12px rgba(255, 142, 114, 0.08);
  transition: all 0.3s ease;
}

.record-info:hover,
.person-info:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(255, 142, 114, 0.15);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
  color: #5c3d2e;
}

/* 详情网格 */
.info-grid {
  padding: 24px;
}

.info-item {
  margin-bottom: 20px;
}

.info-item label {
  font-weight: 600;
  color: #8e6e65;
  margin-right: 8px;
}

.content-box {
  margin-top: 8px;
  padding: 12px 16px;
  background: #fff1e6;
  border-radius: 8px;
  line-height: 1.6;
  white-space: pre-wrap;
  color: #5c3d2e;
}

/* 元信息 */
.record-meta {
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #ffd8c9;
  display: flex;
  gap: 40px;
}

.meta-item label {
  font-weight: 600;
  color: #909399;
  margin-right: 8px;
}

/* 空状态 */
.empty-state {
  padding: 40px;
  text-align: center;
}

/* 表格描述暖色边框 */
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
</style>