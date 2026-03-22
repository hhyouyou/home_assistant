<template>
  <div class="portal-login-page">
    <!-- Background decoration -->
    <div class="bg-decoration">
      <div class="decoration-circle circle-1"></div>
      <div class="decoration-circle circle-2"></div>
      <div class="decoration-circle circle-3"></div>
    </div>

    <!-- Login container -->
    <div class="login-container">
      <!-- Header -->
      <div class="login-header">
        <div class="logo-wrapper">
          <el-icon :size="40" color="#fff"><HomeFilled /></el-icon>
        </div>
        <h1>家庭助手</h1>
        <p class="subtitle">温馨的家，智慧的生活</p>
      </div>

      <!-- Tabs -->
      <div class="login-tabs">
        <div
          :class="['tab-item', { active: activeTab === 'user' }]"
          @click="activeTab = 'user'"
        >
          <el-icon><User /></el-icon>
          <span>用户登录</span>
        </div>
        <div
          :class="['tab-item', { active: activeTab === 'guest' }]"
          @click="activeTab = 'guest'"
        >
          <el-icon><Key /></el-icon>
          <span>访客码登录</span>
        </div>
      </div>

      <!-- User login form -->
      <transition name="fade" mode="out-in">
        <el-form
          v-if="activeTab === 'user'"
          ref="userFormRef"
          :model="userForm"
          :rules="userRules"
          @submit.prevent="handleUserLogin"
          key="user-form"
        >
          <el-form-item prop="username">
            <el-input
              v-model="userForm.username"
              placeholder="请输入用户名"
              prefix-icon="User"
              size="large"
            />
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="userForm.password"
              type="password"
              placeholder="请输入密码"
              prefix-icon="Lock"
              size="large"
              show-password
            />
          </el-form-item>

          <div class="remember-me">
            <el-checkbox v-model="userForm.rememberMe">记住登录</el-checkbox>
          </div>

          <el-form-item>
            <el-button
              type="primary"
              native-type="submit"
              :loading="loading"
              size="large"
              style="width: 100%"
            >
              登 录
            </el-button>
          </el-form-item>
        </el-form>

        <!-- Guest code form -->
        <el-form
          v-else
          ref="guestFormRef"
          :model="guestForm"
          :rules="guestRules"
          @submit.prevent="handleGuestLogin"
          key="guest-form"
        >
          <el-form-item prop="guestCode">
            <el-input
              v-model="guestForm.guestCode"
              placeholder="请输入访客码"
              prefix-icon="Key"
              size="large"
              maxlength="8"
              class="code-input"
              @input="guestForm.guestCode = guestForm.guestCode.toUpperCase()"
            />
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              native-type="submit"
              :loading="loading"
              size="large"
              style="width: 100%"
            >
              访客登录
            </el-button>
          </el-form-item>

          <div class="guest-hint">
            <el-icon><InfoFilled /></el-icon>
            <span>访客码由家庭管理员提供，可浏览菜单并点餐</span>
          </div>
        </el-form>
      </transition>
    </div>

    <!-- Footer -->
    <footer class="login-footer">
      <p>家庭助手 &copy; 2024 · 让生活更简单</p>
    </footer>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { HomeFilled, User, Key, InfoFilled } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

const activeTab = ref('user')
const loading = ref(false)
const userFormRef = ref()
const guestFormRef = ref()

const userForm = reactive({
  username: '',
  password: '',
  rememberMe: false
})

const guestForm = reactive({
  guestCode: ''
})

const userRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

const guestRules = {
  guestCode: [
    { required: true, message: '请输入访客码', trigger: 'blur' },
    { min: 4, max: 8, message: '访客码长度为4-8位', trigger: 'blur' }
  ]
}

const handleUserLogin = async () => {
  if (!userFormRef.value) return

  await userFormRef.value.validate(async (valid) => {
    if (!valid) return

    loading.value = true
    try {
      await authStore.login(userForm.username, userForm.password, userForm.rememberMe)
      ElMessage.success('登录成功')

      const redirect = route.query.redirect || '/portal/select'
      router.push(redirect)
    } catch (error) {
      ElMessage.error(error.message || '登录失败，请检查用户名和密码')
    } finally {
      loading.value = false
    }
  })
}

const handleGuestLogin = async () => {
  if (!guestFormRef.value) return

  await guestFormRef.value.validate(async (valid) => {
    if (!valid) return

    loading.value = true
    try {
      await authStore.guestLogin(guestForm.guestCode)
      ElMessage.success('访客登录成功')
      router.push('/')
    } catch (error) {
      ElMessage.error(error.message || '访客码无效或已过期')
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
@import '@/styles/warm-theme.scss';

.guest-hint {
  display: flex;
  align-items: center;
  gap: 6px;
  color: var(--warm-text-light);
  font-size: 12px;
  margin-top: -12px;

  .el-icon {
    color: var(--warm-primary);
  }
}

.code-input :deep(.el-input__inner) {
  text-transform: uppercase;
  letter-spacing: 4px;
  text-align: center;
  font-size: 18px;
}
</style>
