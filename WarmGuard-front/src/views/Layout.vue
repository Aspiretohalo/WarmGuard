<template>
  <el-container class="layout-container">
    <el-aside width="200px" class="layout-aside">
      <div class="logo">
        <h3>暖心守护</h3>
      </div>
      <el-menu :default-active="activeMenu" class="layout-menu" router background-color="#304156" text-color="#bfcbd9"
        active-text-color="#409EFF">
        <el-menu-item index="/">
          <el-icon>
            <House />
          </el-icon>
          <span>首页</span>
        </el-menu-item>

        <el-menu-item index="/disabled-persons">
          <el-icon>
            <User />
          </el-icon>
          <span>残疾人档案</span>
        </el-menu-item>

        <el-menu-item index="/service-records">
          <el-icon>
            <Document />
          </el-icon>
          <span>服务记录</span>
        </el-menu-item>

        <el-menu-item index="/statistics">
          <el-icon>
            <TrendCharts />
          </el-icon>
          <span>统计报表</span>
        </el-menu-item>

        <!-- <el-menu-item v-if="isAdmin" index="/users"> -->
        <el-menu-item index="/users">
          <el-icon>
            <Setting />
          </el-icon>
          <span>用户管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="layout-header">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="$route.meta.title">{{ $route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="el-dropdown-link">
              <el-icon>
                <User />
              </el-icon>
              {{ user?.userName }}
              <el-icon class="el-icon--right">
                <ArrowDown />
              </el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)
const user = computed(() => JSON.parse(localStorage.getItem('user') || '{}'))

const handleCommand = (command: string) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      userStore.logout()
      router.push('/login')
    })
  }
}
</script>

<style scoped>
/* **************** 暖系动效布局 **************** */
.layout-container {
  height: 100vh;
  font-family: 'Quicksand', 'PingFang SC', sans-serif;
}

/* 侧边栏 */
.layout-aside {
  width: 200px;
  background: #fff1e6;
  /* 奶茶底色 */
  border-right: 1px solid #ffd8c9;
  position: relative;
  overflow: hidden;
}

.layout-aside::before {
  /* 顶部渐变装饰 */
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #ffb8a9, #ff8e72);
}

/* Logo 区域 */
.logo {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #ffd8c9;
  color: #5c3d2e;
  font-size: 20px;
  font-weight: 600;
  letter-spacing: 1px;
  animation: fadeInLeft .6s ease-out;
}

@keyframes fadeInLeft {
  from {
    opacity: 0;
    transform: translateX(-20px)
  }

  to {
    opacity: 1;
    transform: translateX(0)
  }
}

/* 菜单 */
.layout-menu {
  border: none;
  background: transparent !important;
}

/* 覆盖 element 自带背景 */
:deep(.el-menu) {
  background: transparent !important;
}

:deep(.el-menu-item) {
  background: transparent;
  color: #8e6e65;
  border-radius: 0 24px 24px 0;
  margin: 4px 8px 4px 0;
  transition: all .3s ease;
}

:deep(.el-menu-item:hover) {
  background: rgba(255, 142, 114, .12);
  color: #ff6f50;
}

:deep(.el-menu-item.is-active) {
  background: linear-gradient(90deg, #ffb8a9, #ff8e72);
  color: #fff !important;
  box-shadow: 0 4px 12px rgba(255, 142, 114, .25);
}

/* 图标动起来 */
:deep(.el-menu-item .el-icon) {
  transition: transform .3s ease;
}

:deep(.el-menu-item:hover .el-icon) {
  transform: scale(1.2);
}

/* 顶部 Header */
.layout-header {
  background: #fffaf3;
  border-bottom: 1px solid #ffd8c9;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  animation: fadeInDown .6s ease-out;
}

@keyframes fadeInDown {
  from {
    opacity: 0;
    transform: translateY(-10px)
  }

  to {
    opacity: 1;
    transform: translateY(0)
  }
}

/* 面包屑 */
:deep(.el-breadcrumb__item:last-child .el-breadcrumb__inner) {
  color: #ff6f50;
  font-weight: 600;
}

/* 用户下拉 */
.el-dropdown-link {
  cursor: pointer;
  color: #ff8e72;
  display: flex;
  align-items: center;
  gap: 4px;
  transition: color .3s;
}

.el-dropdown-link:hover {
  color: #ff6f50
}

/* 主内容区 */
.layout-main {
  background: #fffaf3;
  padding: 24px;
  animation: fadeIn .5s ease-out;
}

@keyframes fadeIn {
  from {
    opacity: 0
  }

  to {
    opacity: 1
  }
}

/* 响应式微调 */
@media (max-width:768px) {
  .layout-aside {
    width: 180px
  }

  .logo {
    font-size: 18px
  }
}
</style>