# 药店药品进销存数据管理系统

一套商业级药店进销存管理系统，基于 Spring Boot 和 Bootstrap 构建，支持单 Dockerfile 一键启动。

## 🚀 快速开始

### 环境要求
- 已安装 Docker

### 一键部署

```bash
# 在外层 Dockerfile 所在目录构建镜像
docker build -t pharmacy-767 .

# 启动服务
docker run --rm -p 3000:80 -p 8000:8080 --name pharmacy-767 pharmacy-767
```

### 访问地址

| 服务 | 地址 | 说明 |
|------|------|------|
| 前端应用 | http://localhost:3000 | Web 管理界面 |
| 后端接口 | http://localhost:8000 | REST API |
| 数据库 | 容器内 127.0.0.1:3306 | MySQL 数据库 |

### 默认账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | 123456 |
| 员工 | user1 | 123456 |
| 员工 | user2 | 123456 |

---

## 📦 项目结构

```
药店药品进销存数据管理系统/
├── backend/                    # Spring Boot 后端
│   ├── src/main/java/com/pharmacy/
│   │   ├── controller/         # 控制器层
│   │   ├── service/            # 业务逻辑层
│   │   ├── mapper/             # MyBatis-Plus 数据映射
│   │   ├── entity/             # 实体类
│   │   ├── dto/                # 数据传输对象
│   │   ├── config/             # 配置类
│   │   ├── security/           # JWT 安全认证
│   │   ├── common/             # 公共类
│   │   └── exception/          # 异常处理
│   └── pom.xml
├── frontend/                   # Bootstrap 前端
│   ├── css/style.css           # 自定义样式
│   ├── js/                     # JavaScript 模块
│   ├── pages/                  # 功能页面
│   ├── index.html              # 登录页
│   ├── dashboard.html          # 控制台
│   └── nginx.conf              # Nginx 配置
├── db/
│   └── init.sql                # 数据库初始化脚本
├── scripts/
│   └── docker-start.sh         # 容器启动脚本
└── README.md
```

---

## 🎯 核心功能

### 业务模块
- **用户管理** - 角色权限控制（管理员/员工）
- **药品管理** - 药品信息与分类管理
- **供应商管理** - 供应商信息维护
- **采购管理** - 采购订单与库存入库
- **销售管理** - 销售订单与库存扣减
- **库存管理** - 库存查询与库存预警
- **数据统计** - 统计报表与趋势图表

### 技术特性
- JWT 身份认证
- RESTful API 设计
- 响应式 Bootstrap 界面
- 实时库存更新
- 单容器复现环境

---

## 🛠️ 技术栈

| 层级 | 技术 |
|------|------|
| 前端 | HTML5 + CSS3 + JavaScript + Bootstrap 5 |
| 后端 | Java 17 + Spring Boot 3.2 + MyBatis-Plus |
| 数据库 | MySQL 8.0 |
| 容器化 | Docker |
| Web服务器 | Nginx |

---

## 📊 数据库设计

```mermaid
erDiagram
    sys_user ||--o{ purchase : 创建
    sys_user ||--o{ sale : 创建
    category ||--o{ medicine : 包含
    supplier ||--o{ purchase : 供应
    medicine ||--|| inventory : 对应
    purchase ||--|{ purchase_detail : 包含
    sale ||--|{ sale_detail : 包含
    medicine ||--o{ purchase_detail : 涉及
    medicine ||--o{ sale_detail : 涉及
```

---

## 🐳 Docker 命令

```bash
# 构建
docker build -t pharmacy-767 .

# 运行
docker run --rm -p 3000:80 -p 8000:8080 --name pharmacy-767 pharmacy-767

# 访问
open http://localhost:3000
```

---

## 📝 API 接口

| 模块 | 接口 | 方法 | 说明 |
|------|------|------|------|
| 认证 | /api/auth/login | POST | 用户登录 |
| 认证 | /api/auth/register | POST | 用户注册 |
| 用户 | /api/user/profile | GET/PUT | 个人信息 |
| 分类 | /api/category | CRUD | 分类管理 |
| 药品 | /api/medicine | CRUD | 药品管理 |
| 供应商 | /api/supplier | CRUD | 供应商管理 |
| 采购 | /api/purchase | CRUD | 采购订单 |
| 销售 | /api/sale | CRUD | 销售订单 |
| 库存 | /api/inventory | GET | 库存管理 |
| 统计 | /api/dashboard/stats | GET | 数据统计 |

---

## ⚙️ 配置说明

### 环境变量

```bash
SPRING_DATASOURCE_URL=jdbc:mysql://127.0.0.1:3306/pharmacy
SPRING_DATASOURCE_USERNAME=root
SPRING_DATASOURCE_PASSWORD=root
```

### 端口映射

| 服务 | 容器端口 | 主机端口 |
|------|----------|----------|
| 前端 | 80 | 3000 |
| 后端 | 8080 | 8000 |
| MySQL | 3306 | 容器内访问 |

---

## 📄 许可证

MIT License - 可免费使用和修改。
