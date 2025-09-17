<template>
  <div class="user-form">
    <div class="page-header">
      <h2>{{ isEdit ? '编辑用户' : '新增用户' }}</h2>
      <el-button @click="$router.back()">返回</el-button>
    </div>

    <div class="form-container">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" v-loading="loading">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" :disabled="isEdit" maxlength="20" show-word-limit />
        </el-form-item>

        <el-form-item label="密码" prop="password" v-if="!isEdit">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password maxlength="20"
            show-word-limit />
        </el-form-item>

        <el-form-item label="确认密码" prop="confirmPassword" v-if="!isEdit">
          <el-input v-model="form.confirmPassword" type="password" placeholder="请再次输入密码" show-password maxlength="20"
            show-word-limit />
        </el-form-item>

        <el-form-item label="角色" prop="role">
          <el-radio-group v-model="form.role">
            <el-radio value="admin">管理员</el-radio>
            <el-radio value="user">普通用户</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="submitForm" :loading="submitting">
            {{ isEdit ? '更新用户' : '创建用户' }}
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
import { useUserStore, type User } from '@/stores/user'
import { addUser, updateUser } from '@/api/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const formRef = ref()
const loading = ref(false)
const submitting = ref(false)

const isEdit = computed(() => !!route.params.id)

const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  role: 'user' as 'admin' | 'user',
})

/* ---- 表单校验规则（保持你原来的）---- */
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]+$/, message: '用户名只能包含字母、数字和下划线', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (_: any, value: string, cb: any) =>
        value === form.password ? cb() : cb(new Error('两次输入的密码不一致')),
      trigger: 'blur'
    }
  ],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

/* ---- 回填数据（编辑模式）---- */
const loadUserData = async () => {
  if (!isEdit.value) return
  loading.value = true
  try {
    const u = userStore.getUserById(Number(route.params.id))
    if (!u) {
      ElMessage.error('未找到该用户')
      router.back()
      return
    }
    form.username = u.userName
    form.role = u.role
  } finally {
    loading.value = false
  }
}

/* ---- 提交 ---- */
const submitForm = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid: boolean) => {
    if (!valid) return
    submitting.value = true
    try {
      if (isEdit.value) {
        await updateUser(Number(route.params.id), { role: form.role })
        ElMessage.success('更新成功')
      } else {
        await addUser({
          userAccount: form.username,
          userPassword: form.password,
          role: form.role
        })
        ElMessage.success('创建成功')
      }
      router.push('/users')   // 回到列表页
    } catch (e: any) {
      ElMessage.error(e?.message || '操作失败')
    } finally {
      submitting.value = false
    }
  })
}

onMounted(() => loadUserData())
</script>

<style scoped>
/* **************** 暖系动效用户表单 **************** */
.user-form {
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
  max-width: 500px;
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