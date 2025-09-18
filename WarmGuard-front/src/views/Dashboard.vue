<template>
  <div class="dashboard">
    <div class="dashboard-header">
      <h2>欢迎使用暖心守护残疾人关爱系统</h2>
      <p>为您提供专业的残疾人信息管理与服务记录</p>
    </div>
    
    <!-- 轮播图 -->
    <el-carousel height="500px" class="banner-carousel" indicator-position="outside">
      <el-carousel-item v-for="(src, idx) in bannerImgs" :key="idx">
        <img :src="src" class="banner-img" />
      </el-carousel-item>
    </el-carousel>

    <div class="stats-row">
      <el-card class="stat-card">
        <div class="stat-content">
          <div class="stat-icon">
            <el-icon size="48" color="#409EFF">
              <User />
            </el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-number">{{ totalPersons }}</div>
            <div class="stat-label">残疾人总数</div>
          </div>
        </div>
      </el-card>

      <el-card class="stat-card">
        <div class="stat-content">
          <div class="stat-icon">
            <el-icon size="48" color="#67C23A">
              <Document />
            </el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-number">{{ totalRecords }}</div>
            <div class="stat-label">服务记录总数</div>
          </div>
        </div>
      </el-card>

      <el-card class="stat-card">
        <div class="stat-content">
          <div class="stat-icon">
            <el-icon size="48" color="#E6A23C">
              <TrendCharts />
            </el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-number">{{ monthlyRecords }}</div>
            <div class="stat-label">本月服务次数</div>
          </div>
        </div>
      </el-card>
    </div>

    <div class="quick-actions">
      <h3>快捷操作</h3>
      <div class="action-buttons">
        <el-button type="primary" @click="$router.push('/disabled-persons/add')">
          <el-icon>
            <Plus />
          </el-icon>
          新增残疾人档案
        </el-button>
        <el-button type="success" @click="$router.push('/service-records/add')">
          <el-icon>
            <Plus />
          </el-icon>
          新增服务记录
        </el-button>
        <el-button @click="$router.push('/disabled-persons')">
          <el-icon>
            <User />
          </el-icon>
          查看残疾人档案
        </el-button>
        <el-button @click="$router.push('/service-records')">
          <el-icon>
            <Document />
          </el-icon>
          查看服务记录
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  getTotalPersons,
  getTotalRecords,
  getMonthlyRecords
} from '@/api/dashboard'
import banner1 from '@/assets/banner/banner1.jpg'
import banner2 from '@/assets/banner/banner2.jpg'
import banner3 from '@/assets/banner/banner3.jpg'
import banner4 from '@/assets/banner/banner4.jpg'
import banner5 from '@/assets/banner/banner5.jpg'

const bannerImgs = [banner1, banner2, banner3, banner4, banner5]
const router = useRouter()

/* 统计数据 */
const totalPersons = ref(0)
const totalRecords = ref(0)
const monthlyRecords = ref(0)

/* 一次性拉取 */
const loadStats = async () => {
  try {
    const [p, r, m] = await Promise.all([
      getTotalPersons(),
      getTotalRecords(),
      getMonthlyRecords()
    ])
    totalPersons.value = p
    totalRecords.value = r
    monthlyRecords.value = m
  } catch (e: any) {
    console.error(e.message)
  }
}
onMounted(() => loadStats())
</script>

<style scoped>
/* **************** 暖系动效仪表盘 **************** */
.dashboard {
  padding: 32px;
  min-height: 100vh;
  background: linear-gradient(135deg, #fffbf7 0%, #f9f0e6 100%);
  font-family: 'Quicksand', 'PingFang SC', sans-serif;
  animation: fadeIn .8s ease-out;
}

/* 轮播图 */
.banner-carousel {
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(255, 142, 114, .15);
  margin-bottom: 48px;
  animation: upIn .6s ease-out .35s backwards;
}

.banner-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

@keyframes fadeIn {
  from {
    opacity: 0
  }

  to {
    opacity: 1
  }
}

/* 标题区域 */
.dashboard-header {
  text-align: center;
  margin-bottom: 48px;
  animation: slideDown .6s ease-out;
}

@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateY(-20px)
  }

  to {
    opacity: 1;
    transform: translateY(0)
  }
}

.dashboard-header h2 {
  color: #5c3d2e;
  font-size: 32px;
  font-weight: 600;
  letter-spacing: 1px;
}

.dashboard-header p {
  color: #a78b7f;
  font-size: 18px;
  margin-top: 8px;
}

/* 统计卡片 */
.stats-row {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 24px;
  margin-bottom: 48px;
}

.stat-card {
  border-radius: 20px;
  border: none;
  background: #fffaf3;
  box-shadow: 0 4px 12px rgba(255, 142, 114, .08);
  transition: transform .3s ease, box-shadow .3s ease;
  animation: upIn .6s ease-out backwards;
}

.stat-card:nth-child(1) {
  animation-delay: .1s
}

.stat-card:nth-child(2) {
  animation-delay: .2s
}

.stat-card:nth-child(3) {
  animation-delay: .3s
}

@keyframes upIn {
  from {
    opacity: 0;
    transform: translateY(30px)
  }

  to {
    opacity: 1;
    transform: translateY(0)
  }
}

.stat-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 8px 20px rgba(255, 142, 114, .15);
}

.stat-content {
  display: flex;
  align-items: center;
  padding: 28px;
}

.stat-icon {
  margin-right: 20px;
  width: 64px;
  height: 64px;
  display: grid;
  place-content: center;
  border-radius: 50%;
  background: linear-gradient(135deg, #ffd8c9 0%, #ffb8a9 100%);
  animation: bounce 2s ease-in-out infinite;
}

@keyframes bounce {

  0%,
  100% {
    transform: scale(1)
  }

  50% {
    transform: scale(1.1)
  }
}

.stat-number {
  font-size: 36px;
  font-weight: 600;
  background: linear-gradient(135deg, #ff8e72 0%, #ff6f50 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.stat-label {
  font-size: 15px;
  color: #8e6e65;
  margin-top: 4px;
}

/* 快捷操作 */
.quick-actions {
  background: #fffaf3;
  border-radius: 20px;
  padding: 32px;
  box-shadow: 0 4px 12px rgba(255, 142, 114, .08);
  animation: slideUp .6s ease-out .4s backwards;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(20px)
  }

  to {
    opacity: 1;
    transform: translateY(0)
  }
}

.quick-actions h3 {
  margin-bottom: 20px;
  color: #5c3d2e;
  font-size: 22px;
  font-weight: 600;
}

.action-buttons {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}

/* 按钮暖色 + 微动效 */
.el-button {
  border-radius: 12px;
  font-weight: 600;
  letter-spacing: .5px;
  transition: all .3s ease;
}

.el-button:hover {
  transform: scale(1.05)
}

.el-button--primary {
  background: linear-gradient(135deg, #ff8e72 0%, #ff6f50 100%);
  border: none;
}

.el-button--success {
  background: linear-gradient(135deg, #a0d468 0%, #8bc34a 100%);
  border: none;
}
</style>