<template>
  <div class="guest-layout">
    <header class="guest-header">
      <div class="header-content">
        <router-link to="/" class="logo">
          <el-icon :size="24"><House /></el-icon>
          <span>家庭小厨房</span>
        </router-link>
        <nav class="nav-links">
          <router-link to="/" class="nav-link">菜单</router-link>
          <router-link to="/cart" class="nav-link cart-link">
            <el-badge :value="cartStore.totalItems" :hidden="cartStore.totalItems === 0">
              <el-icon :size="20"><ShoppingCart /></el-icon>
            </el-badge>
          </router-link>
        </nav>
      </div>
    </header>

    <main class="guest-main">
      <router-view />
    </main>

    <footer class="guest-footer">
      <p>家庭菜谱管理系统 &copy; 2024</p>
    </footer>
  </div>
</template>

<script setup>
import { useCartStore } from '@/stores/cart'

const cartStore = useCartStore()
</script>

<style lang="scss" scoped>
.guest-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.guest-header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  position: sticky;
  top: 0;
  z-index: 100;

  .header-content {
    max-width: 1200px;
    margin: 0 auto;
    padding: 0 20px;
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .logo {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 18px;
    font-weight: 600;
    color: #409eff;

    &:hover {
      color: #66b1ff;
    }
  }

  .nav-links {
    display: flex;
    align-items: center;
    gap: 20px;
  }

  .nav-link {
    color: #606266;
    font-size: 15px;
    transition: color 0.2s;

    &:hover {
      color: #409eff;
    }

    &.router-link-active {
      color: #409eff;
      font-weight: 500;
    }
  }

  .cart-link {
    display: flex;
    align-items: center;
  }
}

.guest-main {
  flex: 1;
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
}

.guest-footer {
  background: #fff;
  padding: 20px;
  text-align: center;
  color: #909399;
  font-size: 14px;
}
</style>
