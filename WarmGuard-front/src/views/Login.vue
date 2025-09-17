<template>
  <div class="login-container">
    <div class="login-background">
      <div class="shape shape-1"></div>
      <div class="shape shape-2"></div>
      <div class="shape shape-3"></div>
    </div>

    <div class="login-box">
      <div class="login-header">
        <div class="logo-container">
          <div class="logo">
            <el-icon size="48" color="#409EFF">
              <UserFilled />
            </el-icon>
          </div>
        </div>
        <h2>暖心守护</h2>
        <p>残疾人关爱系统</p>
        <span class="subtitle">请登录您的账户</span>
      </div>

      <el-form ref="loginFormRef" :model="loginForm" :rules="rules" label-width="0" class="login-form"
        @submit.prevent="handleLogin">
        <el-form-item prop="userAccount">
          <el-input v-model="loginForm.userAccount" placeholder="用户名" prefix-icon="User" size="large"
            class="custom-input" />
        </el-form-item>

        <el-form-item prop="userPassword">
          <el-input v-model="loginForm.userPassword" type="password" placeholder="密码" prefix-icon="Lock" size="large"
            class="custom-input" show-password @keyup.enter="handleLogin" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" size="large" class="login-button" :loading="loading" @click="handleLogin"
            native-type="submit">
            <span v-if="!loading">登 录</span>
            <span v-else>登录中...</span>
          </el-button>
        </el-form-item>
      </el-form>

      <div class="login-tips">
        <el-divider>测试账号</el-divider>
        <div class="test-accounts">
          <div class="account-item">
            <el-tag type="success" size="small">管理员</el-tag>
            <span>admin / admin123</span>
          </div>
          <div class="account-item">
            <el-tag type="info" size="small">普通用户</el-tag>
            <span>user / user123</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { UserFilled } from '@element-plus/icons-vue'
import { login } from '@/api/auth'

const router = useRouter()
const userStore = useUserStore()

const loginFormRef = ref()
const loading = ref(false)

const loginForm = reactive({
  userAccount: '',
  userPassword: ''
})

const rules = {
  userAccount: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  userPassword: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 3, message: '密码长度至少3位', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  if (!loginFormRef.value) return

  await loginFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      loading.value = true
      try {
        const res = await login(loginForm)
        console.log('登录结果:', res)
        if (res.code == 0) {
          ElMessage.success('登录成功！')
          localStorage.setItem('token', res.data.jwt)
          localStorage.setItem('user', JSON.stringify(res.data))
          router.push('/')
        } else {
          ElMessage.error(res.message || '登录失败')
        }
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
/* ************ 温馨暖系登录页 ************ */
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #fff1e6 0%, #ffd8c9 100%);
  position: relative;
  overflow: hidden;
}

/* 背景浮动气泡换成暖色 */
.login-background .shape {
  background: rgba(255, 142, 114, 0.08);
  animation: float 6s ease-in-out infinite;
}

.shape-1 {
  width: 80px;
  height: 80px;
  top: 20%;
  left: 10%;
  animation-delay: 0s
}

.shape-2 {
  width: 120px;
  height: 120px;
  top: 60%;
  right: 10%;
  animation-delay: 2s
}

.shape-3 {
  width: 60px;
  height: 60px;
  bottom: 20%;
  left: 70%;
  animation-delay: 4s
}

@keyframes float {

  0%,
  100% {
    transform: translateY(0) rotate(0deg)
  }

  50% {
    transform: translateY(-20px) rotate(180deg)
  }
}

/* 登录框 - 毛玻璃 + 暖白 */
.login-box {
  width: 420px;
  max-width: 90vw;
  padding: 50px 40px;
  border-radius: 24px;
  background: rgba(255, 250, 243, 0.90);
  backdrop-filter: blur(12px);
  box-shadow: 0 12px 32px rgba(255, 142, 114, 0.15);
  border: 1px solid rgba(255, 255, 255, 0.4);
  animation: slideIn .5s ease-out;
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateY(-30px)
  }

  to {
    opacity: 1;
    transform: translateY(0)
  }
}

/* 头部 */
.login-header {
  text-align: center;
  margin-bottom: 40px
}

.logo-container {
  display: flex;
  justify-content: center;
  margin-bottom: 20px
}

.logo {
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, #ffb8a9 0%, #ff8e72 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 15px rgba(255, 142, 114, 0.3);
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {

  0%,
  100% {
    transform: scale(1)
  }

  50% {
    transform: scale(1.05)
  }
}

.login-header h2 {
  color: #5c3d2e;
  font-size: 28px;
  font-weight: 600;
  margin: 0 0 5px
}

.login-header p {
  color: #a78b7f;
  font-size: 16px;
  margin: 0 0 10px
}

.subtitle {
  color: #8e6e65;
  font-size: 14px
}

/* 输入框 */
.login-form {
  margin-bottom: 30px
}

.custom-input {
  margin-bottom: 10px
}

.custom-input :deep(.el-input__wrapper) {
  background: #fffaf3;
  border-radius: 12px;
  border: 1px solid #ffd8c9;
  transition: all .3s ease;
}

.custom-input :deep(.el-input__wrapper:hover) {
  border-color: #ff8e72;
  box-shadow: 0 0 0 3px rgba(255, 142, 114, .1)
}

.custom-input :deep(.el-input__wrapper:focus-within) {
  border-color: #ff6f50;
  box-shadow: 0 0 0 3px rgba(255, 111, 80, .2)
}

/* 登录按钮 */
.login-button {
  width: 100%;
  height: 48px;
  border-radius: 12px;
  background: linear-gradient(135deg, #ff8e72 0%, #ff6f50 100%);
  border: none;
  font-size: 16px;
  font-weight: 600;
  color: #fff;
  transition: all .3s ease;
  box-shadow: 0 4px 15px rgba(255, 142, 114, 0.3);
}

.login-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(255, 142, 114, 0.4)
}

.login-button:active {
  transform: translateY(0)
}

/* 提示区域 */
.login-tips {
  text-align: center
}

.test-accounts {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-top: 15px
}

.account-item {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  font-size: 13px;
  color: #8e6e65
}

:deep(.el-divider__text) {
  background: transparent;
  color: #a78b7f
}

/* 响应式 */
@media (max-width:480px) {
  .login-box {
    padding: 40px 30px
  }

  .login-header h2 {
    font-size: 24px
  }

  .account-item {
    flex-direction: column;
    gap: 5px
  }
}

@media (max-width:375px) {
  .login-box {
    padding: 30px 20px
  }

  .logo {
    width: 60px;
    height: 60px
  }

  .login-header h2 {
    font-size: 22px
  }
}
</style>