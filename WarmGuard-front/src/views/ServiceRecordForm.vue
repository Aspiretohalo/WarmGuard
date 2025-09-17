<template>
  <div class="service-record-form">
    <div class="page-header">
      <h2>{{ isEdit ? '编辑服务记录' : '新增服务记录' }}</h2>
      <el-button @click="$router.back()">返回</el-button>
    </div>

    <div class="form-container">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" v-loading="loading">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="残疾人" prop="personId">
              <el-select v-model="form.personId" placeholder="请选择残疾人" style="width: 100%" :disabled="isEdit" filterable>
                <el-option v-for="person in disabledPersons" :key="person.id" :label="person.name" :value="person.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="服务类型" prop="serviceType">
              <el-select v-model="form.serviceType" placeholder="请选择服务类型" style="width: 100%">
                <el-option v-for="type in serviceTypes" :key="type" :label="type" :value="type" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="服务时间" prop="serviceTime">
              <el-date-picker v-model="form.serviceTime" type="date" placeholder="选择服务时间" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="服务提供者" prop="serviceProvider">
              <el-input v-model="form.serviceProvider" placeholder="请输入服务提供者姓名" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="服务内容" prop="serviceContent">
          <el-input v-model="form.serviceContent" type="textarea" :rows="4" placeholder="请详细描述服务内容" maxlength="500"
            show-word-limit />
        </el-form-item>

        <el-form-item label="备注" prop="remarks">
          <el-input v-model="form.remarks" type="textarea" :rows="3" placeholder="请输入备注信息（可选）" maxlength="200"
            show-word-limit />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="submitForm" :loading="submitting">
            {{ isEdit ? '更新记录' : '保存记录' }}
          </el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { addServiceRecord, updateServiceRecord, getServiceRecord } from '@/api/serviceRecord'
import { listDisabledPerson } from '@/api/disabledPerson'

const route = useRoute()
const router = useRouter()

const formRef = ref()
const loading = ref(false)
const submitting = ref(false)
const isEdit = computed(() => !!route.params.id)

/* 表单数据 */
const form = reactive({
  personId: undefined as string | undefined,
  serviceType: '',
  serviceContent: '',
  serviceTime: '',
  serviceProvider: '',
  remarks: ''
})

const serviceTypes = [
  '生活照料', '康复训练', '心理慰藉', '医疗护理', '教育辅导', '就业指导', '法律援助', '其他服务'
]

/* 下拉：残疾人列表 */
const disabledPersons = ref<any[]>([])

const rules = {
  personId: [{ required: true, message: '请选择残疾人', trigger: 'change', type: 'number' }],
  serviceType: [{ required: true, message: '请选择服务类型', trigger: 'change' }],
  serviceContent: [
    { required: true, message: '请输入服务内容', trigger: 'blur' },
    { min: 10, max: 500, message: '长度 10-500 字符', trigger: 'blur' }
  ],
  serviceTime: [{ required: true, message: '请选择服务时间', trigger: 'change' }],
  serviceProvider: [
    { required: true, message: '请输入服务人姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '长度 2-20 字符', trigger: 'blur' }
  ]
}

/* 回填 or 带参新增 */
const loadData = async () => {
  loading.value = true
  try {
    // 下拉数据
    disabledPersons.value = await listDisabledPerson()

    // 编辑模式
    if (isEdit.value) {
      const id = route.params.id as string
      const record = await getServiceRecord(id)
      Object.assign(form, {
        personId: record.personId,
        serviceType: record.serviceType,
        serviceContent: record.serviceContent,
        serviceTime: record.serviceTime.slice(0, 10), // yyyy-MM-dd
        serviceProvider: record.serviceProvider,
        remarks: record.remarks || ''
      })
    } else {
      // 新增模式：地址栏可能带 ?personId=xx
      const pid = route.query.personId
      if (pid) form.personId = pid as string
    }
  } catch (e: any) {
    ElMessage.error(e?.message || '加载失败')
  } finally {
    loading.value = false
  }
}

/* 提交 */
const submitForm = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid: boolean) => {
    if (!valid) return
    submitting.value = true
    try {
      const payload = {
        ...form,
        personId: form.personId!,
        serviceTime: form.serviceTime + ' 00:00:00' // 后端要完整时间
      }
      if (isEdit.value) {
        await updateServiceRecord({ ...payload, id: route.params.id as string })
        ElMessage.success('更新成功')
      } else {
        await addServiceRecord(payload)
        ElMessage.success('新增成功')
      }
      router.push('/service-records')
    } catch (e: any) {
      ElMessage.error(e?.message || '操作失败')
    } finally {
      submitting.value = false
    }
  })
}

onMounted(() => loadData())
</script>

<style scoped>
/* **************** 暖系动效服务记录表单 **************** */
.service-record-form {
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

/* 表单容器 */
.form-container {
  background: #fffaf3;
  border-radius: 16px;
  padding: 32px;
  box-shadow: 0 4px 12px rgba(255, 142, 114, 0.08);
  max-width: 800px;
  margin: 0 auto;
  transition: all 0.3s ease;
}

.form-container:hover {
  box-shadow: 0 8px 20px rgba(255, 142, 114, 0.15);
}

/* 表单元素暖色 */
.el-form-item__label {
  color: #8e6e65;
  font-weight: 600;
}

.el-input__wrapper,
.el-select__wrapper,
.el-textarea__wrapper {
  border-radius: 12px;
  background: #fffaf3;
  border: 1px solid #ffd8c9;
  transition: all 0.3s ease;
}

.el-input__wrapper:hover,
.el-select__wrapper:hover,
.el-textarea__wrapper:hover {
  border-color: #ff8e72;
  box-shadow: 0 0 0 3px rgba(255, 142, 114, 0.1);
}

.el-input__wrapper:focus-within,
.el-select__wrapper:focus-within,
.el-textarea__wrapper:focus-within {
  border-color: #ff6f50;
  box-shadow: 0 0 0 3px rgba(255, 111, 80, 0.2);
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

/* 主按钮 - 保存/更新 */
.el-button--primary {
  background: linear-gradient(135deg, #ffb8a9 0%, #ff8e72 100%);
  border: none;
  color: #fff;
}

.el-button--primary:hover {
  transform: translateY(-2px) scale(1.03);
  box-shadow: 0 8px 20px rgba(255, 142, 114, 0.35);
}

/* 默认按钮 - 返回/取消 */
.el-button:not(.el-button--primary) {
  background: #fffaf3;
  border: 1px solid #ffd8c9;
  color: #8e6e65;
}

.el-button:not(.el-button--primary):hover {
  border-color: #ff8e72;
  color: #ff6f50;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 142, 114, 0.15);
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