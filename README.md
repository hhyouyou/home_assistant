# 家庭助手

一套面向家庭场景的智能化管理系统，旨在帮助家庭成员更好地协作、管理日常事务。

## 项目概览

家庭助手是一个模块化的家庭管理系统，采用前后端分离架构，支持多个子应用的独立部署与统一管理。

## 项目结构

```
home_assistant/
├── backend/                 # 后端服务
│   └── home-recipe/        # 家庭小厨房后端服务
├── frontend/               # 前端应用
│   └── home-recipe-web/    # 家庭小厨房前端应用
└── README.md               # 项目总文档
```

## 子项目列表

| 子项目 | 描述 | 技术栈 | 状态 |
|--------|------|--------|------|
| [家庭小厨房](./backend/home-recipe/README.md) | 家庭菜谱管理与点餐系统 | Spring Boot + Vue 3 | 开发中 |

## 技术架构

### 后端技术
- **框架**: Spring Boot 3.2.x
- **数据库**: PostgreSQL
- **安全**: Spring Security + BCrypt
- **ORM**: Spring Data JPA (Hibernate)

### 前端技术
- **框架**: Vue 3 (Composition API)
- **构建工具**: Vite 5.x
- **UI 组件库**: Element Plus
- **状态管理**: Pinia
- **路由**: Vue Router 4

### 基础设施
- **开发环境**: JDK 17+, Node.js 18+
- **包管理**: Maven (后端), npm (前端)

## 快速开始

### 环境要求

| 工具 | 版本要求 | 用途 |
|------|----------|------|
| JDK | 17+ | 后端运行环境 |
| Node.js | 18+ | 前端构建 |
| PostgreSQL | 14+ | 数据库 |
| Maven | 3.8+ | 后端构建 |

### 数据库配置

1. 创建 PostgreSQL 数据库：
```sql
CREATE DATABASE home_recipe;
```

2. 配置环境变量（可选）：
```bash
export DB_PASSWORD=your_password
export JWT_SECRET=your_jwt_secret_key
```

### 启动方式

#### 后端服务
```bash
cd backend/home-recipe
mvn spring-boot:run
```
后端服务将在 http://localhost:8080 启动

#### 前端应用
```bash
cd frontend/home-recipe-web
npm install
npm run dev
```
前端应用将在 http://localhost:3000 启动

## API 文档

各子项目的 API 文档请参阅对应的子项目 README：
- [家庭小厨房 API](./backend/home-recipe/README.md#api-文档)

## 开发指南

### 代码规范
- 后端遵循阿里巴巴 Java 开发手册
- 前端遵循 Vue 官方风格指南

### 分支管理
- `main` - 主分支，稳定版本
- `develop` - 开发分支
- `feature/*` - 功能分支

### 提交规范
使用 Conventional Commits 规范：
- `feat`: 新功能
- `fix`: 修复 Bug
- `docs`: 文档更新
- `refactor`: 代码重构
- `test`: 测试相关

## 部署说明

### Docker 部署（推荐）

```bash
# 构建镜像
docker-compose build

# 启动服务
docker-compose up -d
```

### 手动部署

1. 构建后端 JAR 包：
```bash
cd backend/home-recipe
mvn clean package -DskipTests
```

2. 构建前端静态文件：
```bash
cd frontend/home-recipe-web
npm run build
```

3. 部署到服务器

## 路线图

### 已完成
- [x] 家庭小厨房 - 菜谱管理
- [x] 家庭小厨房 - 订单管理
- [x] 家庭小厨房 - 用户认证

### 进行中
- [ ] 家庭小厨房 - 数据统计优化

### 计划中
- [ ] 家庭记账本 - 日常收支管理
- [ ] 家庭待办 - 任务协作
- [ ] 家庭相册 - 照片管理
- [ ] 移动端适配

## 贡献指南

欢迎贡献代码！请遵循以下步骤：

1. Fork 本仓库
2. 创建功能分支 (`git checkout -b feature/amazing-feature`)
3. 提交更改 (`git commit -m 'feat: add amazing feature'`)
4. 推送到分支 (`git push origin feature/amazing-feature`)
5. 创建 Pull Request

## 许可证

本项目采用 MIT 许可证 - 详见 [LICENSE](LICENSE) 文件

## 联系方式

如有问题或建议，请提交 Issue 或联系项目维护者。
