<template>
  <div class="not-found">
    <h1>404</h1>
    <p>页面不存在</p>
    <router-link to="/">
      <el-button type="primary">返回首页</el-button>
    </router-link>
  </div>
</template>

<style scoped>
.not-found {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #606266;
}

.not-found h1 {
  font-size: 72px;
  margin-bottom: 16px;
  color: #409eff;
}

.not-found p {
  font-size: 18px;
  margin-bottom: 24px;
}
</style>
