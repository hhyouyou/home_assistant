<template>
  <div class="project-select-page">
    <!-- Welcome header -->
    <div class="welcome-header">
      <h1>欢迎回来，{{ userName }}</h1>
      <p>选择您要进入的服务</p>
    </div>

    <!-- Project cards -->
    <div class="project-grid">
      <div
        v-for="project in availableProjects"
        :key="project.id"
        class="project-card"
        @click="goToProject(project)"
      >
        <div
          class="project-icon"
          :style="{ background: project.bgColor }"
        >
          <el-icon :size="32" color="#fff">
            <component :is="project.icon" />
          </el-icon>
        </div>
        <div class="project-name">{{ project.name }}</div>
        <div class="project-desc">{{ project.description }}</div>
      </div>
    </div>

    <!-- Logout -->
    <div class="logout-section">
      <el-button text @click="handleLogout">
        <el-icon><SwitchButton /></el-icon>
        退出登录
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Management,
  Food,
  SwitchButton
} from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const userName = computed(() => {
  return authStore.user?.nickname || authStore.user?.username || '用户'
})

const allProjects = [
  {
    id: 'recipe-admin',
    name: '菜谱管理',
    description: '管理家庭菜谱和订单',
    icon: 'Management',
    bgColor: 'linear-gradient(135deg, #E8A87C 0%, #E27D60 100%)',
    path: '/admin/dashboard',
    requiredRole: 'FAMILY'
  },
  {
    id: 'menu',
    name: '今日菜单',
    description: '浏览菜单并点餐',
    icon: 'Food',
    bgColor: 'linear-gradient(135deg, #41B3A3 0%, #6DC7B8 100%)',
    path: '/',
    requiredRole: null
  }
]

const availableProjects = computed(() => {
  const userRole = authStore.user?.role
  return allProjects.filter(project => {
    if (!project.requiredRole) return true
    return userRole === project.requiredRole
  })
})

const goToProject = (project) => {
  router.push(project.path)
}

const handleLogout = async () => {
  try {
    await authStore.logout()
    ElMessage.success('已退出登录')
    router.push('/portal/login')
  } catch (error) {
    console.error('Logout error:', error)
  }
}
</script>

<style scoped>
@import '@/styles/warm-theme.scss';
</style>
