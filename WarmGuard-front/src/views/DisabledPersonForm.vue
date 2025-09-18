<template>
  <div class="disabled-person-form">
    <div class="page-header">
      <h2>{{ isEdit ? '编辑残疾人档案' : '新增残疾人档案' }}</h2>
      <el-button @click="$router.back()">返回</el-button>
    </div>

    <div class="form-container">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" v-loading="loading">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="姓名" prop="name">
              <el-input v-model="form.name" placeholder="请输入姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别" prop="gender">
              <el-radio-group v-model="form.gender">
                <el-radio value="男">男</el-radio>
                <el-radio value="女">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="出生日期" prop="birthDate">
              <el-date-picker v-model="form.birthDate" type="date" placeholder="选择出生日期" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="年龄" prop="age">
              <el-input-number v-model="form.age" :min="0" :max="150" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="身份证号" prop="idCard">
              <el-input v-model="form.idCard" placeholder="请输入身份证号" maxlength="18" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="残疾类别" prop="disabilityType">
              <el-select v-model="form.disabilityType" placeholder="请选择残疾类别" style="width: 100%">
                <el-option v-for="type in disabilityTypes" :key="type" :label="type" :value="type" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="残疾等级" prop="disabilityLevel">
              <el-select v-model="form.disabilityLevel" placeholder="请选择残疾等级" style="width: 100%">
                <el-option v-for="level in disabilityLevels" :key="level" :label="level" :value="level" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入联系电话" maxlength="11" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="家庭住址" prop="address">
          <el-input v-model="form.address" type="textarea" :rows="2" placeholder="请输入详细家庭住址" />
        </el-form-item>

        <el-form-item label="紧急联系人" prop="emergencyContact">
          <el-input v-model="form.emergencyContact" placeholder="请输入紧急联系人姓名" />
        </el-form-item>

        <el-form-item label="紧急联系电话" prop="emergencyPhone">
          <el-input v-model="form.emergencyPhone" placeholder="请输入紧急联系电话" maxlength="11" />
        </el-form-item>

        <el-form-item label="备注" prop="remarks">
          <el-input v-model="form.remarks" type="textarea" :rows="3" placeholder="请输入备注信息（可选）" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="submitForm" :loading="submitting">
            {{ isEdit ? '更新档案' : '保存档案' }}
          </el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { addDisabledPerson, updateDisabledPerson, getDisabledPerson } from '@/api/disabledPerson'
const route = useRoute()
const router = useRouter()

const formRef = ref()
const loading = ref(false)
const submitting = ref(false)

const isEdit = computed(() => !!route.params.id)

/* 表单数据 */
const form = reactive({
  name: '',
  gender: '男' as '男' | '女',
  birthDate: '',
  age: 0,
  idCard: '',
  disabilityType: '',
  disabilityLevel: '' as '一级' | '二级' | '三级' | '四级',
  phone: '',
  address: '',
  emergencyContact: '',
  emergencyPhone: '',
  remarks: ''
})

const disabilityTypes = [
  '肢体残疾', '视力残疾', '听力残疾', '言语残疾', '智力残疾', '精神残疾', '多重残疾'
]
const disabilityLevels = ['一级', '二级', '三级', '四级']

/* 表单校验规则 */
const rules = {
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '姓名长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  birthDate: [{ required: true, message: '请选择出生日期', trigger: 'change' }],
  age: [
    { required: true, message: '请输入年龄', trigger: 'blur' },
    { type: 'number', min: 0, max: 150, message: '年龄必须在 0-150 之间', trigger: 'blur' }
  ],
  idCard: [
    { required: true, message: '请输入身份证号', trigger: 'blur' },
    { pattern: /^[1-9]\d{5}(18|19|20)\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])\d{3}(\d|X)$/i, message: '请输入有效的身份证号', trigger: 'blur' }
  ],
  disabilityType: [{ required: true, message: '请选择残疾类别', trigger: 'change' }],
  disabilityLevel: [{ required: true, message: '请选择残疾等级', trigger: 'change' }],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入有效的手机号码', trigger: 'blur' }
  ],
  address: [
    { required: true, message: '请输入家庭住址', trigger: 'blur' },
    { min: 5, max: 200, message: '地址长度在 5 到 200 个字符', trigger: 'blur' }
  ],
  emergencyContact: [
    { required: true, message: '请输入紧急联系人', trigger: 'blur' },
    { min: 2, max: 20, message: '联系人姓名长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  emergencyPhone: [
    { required: true, message: '请输入紧急联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入有效的手机号码', trigger: 'blur' }
  ]
}

/* 年龄自动计算 */
const calcAge = (birth: string) => {
  if (!birth) return 0
  const b = new Date(birth)
  const n = new Date()
  let age = n.getFullYear() - b.getFullYear()
  const m = n.getMonth() - b.getMonth()
  if (m < 0 || (m === 0 && n.getDate() < b.getDate())) age--
  return age
}

/* 加载回填数据 */
const loadPersonData = async () => {
  if (!isEdit.value) return
  loading.value = true
  try {
    const person = await getDisabledPerson(route.params.id as string)
    Object.assign(form, {
      ...person,
      birthDate: person.birthDate.slice(0, 10),
      gender: person.gender as '男' | '女'
    })
  } catch (e: any) {
    ElMessage.error(e?.message || '加载失败')
    router.back()
  } finally {
    loading.value = false
  }
}
/* 把 Date 格式化成 YYYY-MM-DD */
const formatDate = (d: Date): string => {
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const dd = String(d.getDate()).padStart(2, '0')
  return `${y}-${m}-${dd}`
}

const submitForm = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid: boolean) => {
    if (!valid) return
    submitting.value = true
    try {
      /* 只要日期部分，去掉时间 */
      const pureDate = formatDate(new Date(form.birthDate))

      const payload = {
        ...form,
        birthDate: pureDate,
        age: calcAge(pureDate)
      }

      if (isEdit.value) {
        await updateDisabledPerson({ ...payload, id: route.params.id as string })
        ElMessage.success('更新成功')
      } else {
        await addDisabledPerson(payload)
        ElMessage.success('新增成功')
      }
      router.push('/disabled-persons')
    } catch (e: any) {
      ElMessage.error(e?.message || '操作失败')
    } finally {
      submitting.value = false
    }
  })
}
/* 监听 birthDate 自动刷新年龄 */
watch(() => form.birthDate, (d) => { form.age = calcAge(d) })

onMounted(() => loadPersonData())
</script>

<style scoped>
/* **************** 暖系动效残疾人档案表单 **************** */
.disabled-person-form {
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

/* 单选按钮组 */
.el-radio-group {
  display: flex;
  gap: 16px;
}

.el-radio {
  margin-right: 0;
  transition: transform 0.3s ease;
}

.el-radio:hover {
  transform: scale(1.05);
}

.el-radio__input.is-checked .el-radio__inner {
  background: linear-gradient(135deg, #ffb8a9 0%, #ff8e72 100%);
  border-color: #ff8e72;
}

.el-radio__label {
  color: #8e6e65;
}

/* 输入框、选择器、文本域 */
.el-input__wrapper,
.el-select__wrapper,
.el-textarea__wrapper,
.el-input-number__wrapper {
  border-radius: 12px;
  background: #fffaf3;
  border: 1px solid #ffd8c9;
  transition: all 0.3s ease;
}

.el-input__wrapper:hover,
.el-select__wrapper:hover,
.el-textarea__wrapper:hover,
.el-input-number__wrapper:hover {
  border-color: #ff8e72;
  box-shadow: 0 0 0 3px rgba(255, 142, 114, 0.1);
}

.el-input__wrapper:focus-within,
.el-select__wrapper:focus-within,
.el-textarea__wrapper:focus-within,
.el-input-number__wrapper:focus-within {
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