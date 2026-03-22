# 家庭小厨房 - 前端

家庭菜谱管理与点餐系统的前端应用，基于 Vue 3 + Element Plus 构建。

## 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | ^3.4.21 | 渐进式 JavaScript 框架 |
| Vue Router | ^4.3.0 | 官方路由管理器 |
| Pinia | ^2.1.7 | Vue 状态管理库 |
| Element Plus | ^2.5.6 | Vue 3 UI 组件库 |
| Axios | ^1.6.7 | HTTP 客户端 |
| Vite | ^5.1.6 | 下一代前端构建工具 |
| Sass | ^1.71.1 | CSS 预处理器 |

## 项目结构

```
src/
├── api/                    # API 接口封装
│   ├── auth.js            # 认证相关接口
│   ├── recipe.js          # 菜谱相关接口
│   ├── order.js           # 订单相关接口
│   └── upload.js          # 文件上传接口
├── assets/                 # 静态资源
│   └── styles/
│       └── global.scss    # 全局样式
├── layouts/                # 布局组件
│   ├── GuestLayout.vue    # 访客端布局
│   └── AdminLayout.vue    # 管理端布局
├── router/                 # 路由配置
│   └── index.js           # 路由定义与守卫
├── stores/                 # Pinia 状态管理
│   ├── auth.js            # 认证状态
│   └── cart.js            # 购物车状态
├── utils/                  # 工具函数
│   └── request.js         # Axios 请求封装
├── views/                  # 页面组件
│   ├── admin/             # 管理端页面
│   │   ├── Login.vue      # 登录页
│   │   ├── Dashboard.vue  # 仪表盘
│   │   ├── RecipeList.vue # 菜谱列表
│   │   ├── RecipeEdit.vue # 菜谱编辑
│   │   └── OrderList.vue  # 订单管理
│   ├── guest/             # 访客端页面
│   │   ├── Menu.vue       # 今日菜单
│   │   ├── RecipeDetail.vue # 菜品详情
│   │   └── Cart.vue       # 点单购物车
│   └── NotFound.vue       # 404 页面
├── App.vue                 # 根组件
└── main.js                 # 入口文件
```

## 路由配置

### 访客端路由
| 路径 | 名称 | 组件 | 说明 |
|------|------|------|------|
| / | Menu | Menu.vue | 今日菜单 |
| /recipe/:id | RecipeDetail | RecipeDetail.vue | 菜品详情 |
| /cart | Cart | Cart.vue | 我的点单 |

### 管理端路由
| 路径 | 名称 | 组件 | 说明 |
|------|------|------|------|
| /login | Login | Login.vue | 登录页 |
| /admin/dashboard | Dashboard | Dashboard.vue | 管理首页 |
| /admin/recipes | AdminRecipes | RecipeList.vue | 菜谱管理 |
| /admin/recipes/new | NewRecipe | RecipeEdit.vue | 新增菜谱 |
| /admin/recipes/:id/edit | EditRecipe | RecipeEdit.vue | 编辑菜谱 |
| /admin/orders | Orders | OrderList.vue | 订单管理 |

### 路由守卫

```javascript
// 需要认证的路由会被重定向到登录页
if (to.meta.requiresAuth && !authStore.isAuthenticated) {
  next({ name: 'Login', query: { redirect: to.fullPath } })
}

// 已登录用户访问登录页会被重定向到管理首页
if (to.meta.guest && authStore.isAuthenticated) {
  next({ name: 'Dashboard' })
}
```

## 状态管理

### auth.js - 认证状态
```javascript
{
  user: null,           // 当前用户信息
  token: null,          // 认证 Token
  isAuthenticated: false // 是否已认证
}
```

### cart.js - 购物车状态
```javascript
{
  items: [],      // 购物车项
  totalCount: 0,  // 总数量
  totalAmount: 0  // 总金额
}
```

## 开发指南

### 安装依赖
```bash
npm install
```

### 启动开发服务器
```bash
npm run dev
```
默认在 http://localhost:3000 启动

### 构建生产版本
```bash
npm run build
```
输出目录：`dist/`

### 预览生产构建
```bash
npm run preview
```

## API 配置

API 请求配置在 `src/utils/request.js`：

```javascript
const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080',
  timeout: 10000
})
```

可通过环境变量配置 API 地址：

```bash
# .env.development
VITE_API_BASE_URL=http://localhost:8080

# .env.production
VITE_API_BASE_URL=https://api.your-domain.com
```

## 组件说明

### 布局组件

#### GuestLayout
访客端布局，包含顶部导航栏和内容区域。

#### AdminLayout
管理端布局，包含侧边栏导航、顶部栏和内容区域。

### 页面组件

#### Menu.vue
今日菜单页面，展示可用菜品列表，支持分类筛选和搜索。

#### RecipeDetail.vue
菜品详情页面，展示菜品信息、配料、步骤，支持加入购物车。

#### Cart.vue
购物车页面，展示已选菜品，支持修改数量和提交订单。

#### Dashboard.vue
管理端首页，展示今日订单统计、营业额等数据。

#### RecipeList.vue
菜谱管理页面，支持菜谱的增删改查和上架状态切换。

#### RecipeEdit.vue
菜谱编辑页面，支持新增和编辑菜谱信息。

#### OrderList.vue
订单管理页面，支持查看订单列表和更新订单状态。

## 样式规范

### 全局样式
全局样式定义在 `src/assets/styles/global.scss`，包含：
- CSS Reset
- 常用样式变量
- 通用样式类

### 组件样式
使用 Scoped CSS 确保样式隔离：

```vue
<style scoped>
.my-component {
  /* 组件样式 */
}
</style>
```

## 浏览器支持

| 浏览器 | 版本 |
|--------|------|
| Chrome | 最新版 |
| Firefox | 最新版 |
| Safari | 最新版 |
| Edge | 最新版 |

## 相关链接

- [Vue 3 文档](https://vuejs.org/)
- [Element Plus 文档](https://element-plus.org/)
- [Vite 文档](https://vitejs.dev/)
- [Pinia 文档](https://pinia.vuejs.org/)
