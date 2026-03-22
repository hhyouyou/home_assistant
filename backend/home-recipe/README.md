# 家庭小厨房

家庭菜谱管理与点餐系统，帮助家庭成员管理家庭菜谱，并支持家人和访客便捷地点餐。

## 功能特性

### 访客端功能
- 浏览今日菜单
- 查看菜品详情（配料、步骤、价格等）
- 在线下单点餐
- 查看点单状态

### 管理端功能
- 管理员登录认证
- 菜谱管理（增删改查）
- 订单管理与状态更新
- 仪表盘数据统计

## 技术栈

### 后端
| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 3.2.3 | 核心框架 |
| Spring Data JPA | 3.2.3 | 数据持久化 |
| Spring Security | 6.x | 安全框架 |
| PostgreSQL | - | 数据库 |
| Lombok | - | 代码简化 |

### 前端
| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.4.x | 前端框架 |
| Vue Router | 4.3.x | 路由管理 |
| Pinia | 2.1.x | 状态管理 |
| Element Plus | 2.5.x | UI 组件库 |
| Axios | 1.6.x | HTTP 客户端 |
| Vite | 5.1.x | 构建工具 |
| Sass | 1.71.x | CSS 预处理器 |

## 项目结构

### 后端结构
```
src/main/java/com/home/recipe/
├── common/                 # 公共模块
│   ├── Result.java        # 统一响应封装
│   ├── ResultCode.java    # 响应状态码
│   └── PageResult.java    # 分页结果封装
├── config/                 # 配置类
│   ├── SecurityConfig.java    # 安全配置
│   └── WebMvcConfig.java      # Web MVC 配置
├── controller/             # 控制器层
│   ├── AuthController.java    # 认证控制器
│   ├── RecipeController.java  # 菜谱控制器
│   ├── OrderController.java   # 订单控制器
│   └── FileController.java    # 文件上传控制器
├── dto/                    # 数据传输对象
│   ├── request/           # 请求 DTO
│   └── response/          # 响应 DTO
├── entity/                 # 实体类
│   ├── User.java          # 用户实体
│   ├── Recipe.java        # 菜谱实体
│   ├── Order.java         # 订单实体
│   └── OrderItem.java     # 订单项实体
├── exception/              # 异常处理
│   ├── BusinessException.java     # 业务异常
│   └── GlobalExceptionHandler.java # 全局异常处理
├── interceptor/            # 拦截器
│   └── AuthInterceptor.java      # 认证拦截器
├── repository/             # 数据访问层
│   ├── UserRepository.java
│   ├── RecipeRepository.java
│   ├── OrderRepository.java
│   └── OrderItemRepository.java
└── service/                # 服务层
    ├── AuthService.java       # 认证服务
    ├── RecipeService.java     # 菜谱服务
    ├── OrderService.java      # 订单服务
    └── FileStorageService.java # 文件存储服务
```

### 前端结构
```
src/
├── api/                    # API 接口
│   ├── auth.js            # 认证接口
│   ├── recipe.js          # 菜谱接口
│   ├── order.js           # 订单接口
│   └── upload.js          # 上传接口
├── assets/                 # 静态资源
│   └── styles/            # 样式文件
├── layouts/                # 布局组件
│   ├── GuestLayout.vue    # 访客布局
│   └── AdminLayout.vue    # 管理端布局
├── router/                 # 路由配置
│   └── index.js
├── stores/                 # Pinia 状态管理
│   ├── auth.js            # 认证状态
│   └── cart.js            # 购物车状态
├── utils/                  # 工具函数
│   └── request.js         # Axios 封装
└── views/                  # 页面组件
    ├── admin/             # 管理端页面
    │   ├── Login.vue      # 登录页
    │   ├── Dashboard.vue  # 仪表盘
    │   ├── RecipeList.vue # 菜谱列表
    │   ├── RecipeEdit.vue # 菜谱编辑
    │   └── OrderList.vue  # 订单列表
    ├── guest/             # 访客端页面
    │   ├── Menu.vue       # 菜单页
    │   ├── RecipeDetail.vue # 菜品详情
    │   └── Cart.vue       # 购物车
    └── NotFound.vue       # 404 页面
```

## 数据模型

### 用户 (User)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键 |
| username | String | 用户名 |
| password | String | 密码（加密） |
| nickname | String | 昵称 |
| role | Enum | 角色（FAMILY/GUEST） |
| avatarUrl | String | 头像地址 |
| isActive | Boolean | 是否激活 |
| createdAt | DateTime | 创建时间 |

### 菜谱 (Recipe)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键 |
| name | String | 菜品名称 |
| description | String | 描述 |
| ingredients | JSON | 配料列表 |
| steps | JSON | 制作步骤 |
| price | BigDecimal | 价格 |
| imageUrl | String | 图片地址 |
| category | String | 分类 |
| tags | String | 标签 |
| difficulty | Integer | 难度（1-5） |
| prepTime | Integer | 准备时间（分钟） |
| cookTime | Integer | 烹饪时间（分钟） |
| servings | Integer | 份量 |
| isAvailable | Boolean | 是否上架 |
| viewCount | Integer | 浏览次数 |
| createdBy | User | 创建者 |
| createdAt | DateTime | 创建时间 |

### 订单 (Order)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键 |
| orderNo | String | 订单编号 |
| guestName | String | 访客姓名 |
| guestPhone | String | 访客电话 |
| tableNumber | String | 桌号 |
| status | Enum | 状态 |
| totalAmount | BigDecimal | 总金额 |
| remark | String | 备注 |
| items | List | 订单项列表 |
| createdAt | DateTime | 创建时间 |

### 订单状态流转
```
PENDING → PREPARING → READY → COMPLETED
    ↓
CANCELLED
```

| 状态 | 说明 |
|------|------|
| PENDING | 待处理 |
| PREPARING | 制作中 |
| READY | 已完成待取餐 |
| COMPLETED | 已完成 |
| CANCELLED | 已取消 |

## API 文档

### 认证接口 `/api/auth`

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| POST | /login | 用户登录 | 否 |
| POST | /logout | 用户登出 | 是 |
| GET | /me | 获取当前用户 | 是 |

### 菜谱接口 `/api/recipes`

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| GET | / | 获取菜谱列表（分页） | 否 |
| GET | /{id} | 获取菜谱详情 | 否 |
| POST | / | 创建菜谱 | 是 |
| PUT | /{id} | 更新菜谱 | 是 |
| DELETE | /{id} | 删除菜谱 | 是 |
| PATCH | /{id}/availability | 切换上架状态 | 是 |
| GET | /categories | 获取分类列表 | 否 |

### 订单接口 `/api/orders`

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| GET | / | 获取订单列表（分页） | 否 |
| GET | /today | 获取今日订单 | 否 |
| GET | /{id} | 获取订单详情 | 否 |
| POST | / | 创建订单 | 否 |
| PATCH | /{id}/status | 更新订单状态 | 是 |
| GET | /stats | 获取仪表盘统计 | 是 |

### 文件接口 `/api/files`

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| POST | /upload | 上传文件 | 是 |

## 快速开始

### 环境准备

1. 安装 JDK 17+
2. 安装 Node.js 18+
3. 安装 PostgreSQL
4. 安装 Maven

### 数据库初始化

```sql
-- 创建数据库
CREATE DATABASE home_recipe;

-- 创建用户（可选）
CREATE USER home_recipe WITH PASSWORD 'your_password';
GRANT ALL PRIVILEGES ON DATABASE home_recipe TO home_recipe;
```

### 配置文件

编辑 `src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/home_recipe
    username: postgres
    password: ${DB_PASSWORD:postgres}
```

### 启动步骤

#### 1. 启动后端
```bash
cd backend/home-recipe
mvn spring-boot:run
```

#### 2. 启动前端
```bash
cd frontend/home-recipe-web
npm install
npm run dev
```

#### 3. 访问应用
- 访客端：http://localhost:3000
- 管理端：http://localhost:3000/login
- API 文档：http://localhost:8080/swagger-ui.html（待集成）

### 默认账户

首次运行需要手动创建管理员账户。可通过数据库直接插入：

```sql
INSERT INTO users (username, password, nickname, role, is_active, created_at)
VALUES ('admin', '$2a$10$...', '管理员', 'FAMILY', true, NOW());
```

密码需要使用 BCrypt 加密。

## 开发指南

### 构建生产版本

#### 后端
```bash
mvn clean package -DskipTests
java -jar target/home-recipe-1.0.0.jar
```

#### 前端
```bash
npm run build
# 生成的静态文件在 dist/ 目录
```

### 代码规范

- 后端代码遵循阿里巴巴 Java 开发手册
- 前端代码遵循 Vue 官方风格指南
- 使用 Lombok 简化 Java 代码
- 使用 Composition API 编写 Vue 组件

### Git 提交规范

```
feat: 新功能
fix: 修复 Bug
docs: 文档更新
refactor: 代码重构
style: 代码格式
test: 测试相关
chore: 构建/工具相关
```

## 部署说明

### Docker 部署

```dockerfile
# 后端 Dockerfile
FROM openjdk:17-jdk-slim
COPY target/home-recipe-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

```dockerfile
# 前端 Dockerfile
FROM node:18-alpine as builder
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
RUN npm run build

FROM nginx:alpine
COPY --from=builder /app/dist /usr/share/nginx/html
EXPOSE 80
```

### Docker Compose

```yaml
version: '3.8'
services:
  postgres:
    image: postgres:14
    environment:
      POSTGRES_DB: home_recipe
      POSTGRES_PASSWORD: postgres
    volumes:
      - postgres_data:/var/lib/postgresql/data
    ports:
      - "5432:5432"

  backend:
    build: ./backend/home-recipe
    ports:
      - "8080:8080"
    depends_on:
      - postgres
    environment:
      DB_PASSWORD: postgres
      JWT_SECRET: your-secret-key

  frontend:
    build: ./frontend/home-recipe-web
    ports:
      - "80:80"
    depends_on:
      - backend

volumes:
  postgres_data:
```

## 常见问题

### Q: 后端启动失败，提示数据库连接错误？
A: 确保 PostgreSQL 已启动，且数据库 `home_recipe` 已创建。

### Q: 前端页面空白？
A: 检查后端 API 是否正常启动，查看浏览器控制台是否有跨域错误。

### Q: 登录后提示 Token 无效？
A: 当前使用内存存储 Token，服务重启后 Token 会失效，需要重新登录。

## 更新日志

### v1.0.0 (开发中)
- 初始版本
- 实现菜谱管理功能
- 实现订单管理功能
- 实现用户认证功能

## 许可证

MIT License
