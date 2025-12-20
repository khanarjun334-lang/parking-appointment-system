# 智能停车预约系统（Parking Appointment System）

本项目旨在构建一套“车主-停车场-平台”三方协同的智能停车系统，解决城市停车难、信息不透明、支付排队等痛点，实现车位资源的优化配置与高效管理。

## 项目概览
- **项目目标**：支持车位查询、在线预约、支付与无感通行，提供后台管理与数据分析能力。
- **使用场景**：
  - **C端车主**：微信小程序 / App（查询、预约、支付、导航）。
  - **B端运营商**：Web管理后台（停车场管理、图片上传、地图标注、订单查看）。
  - **平台管理员**：Web管理后台（审核、用户管理、审计日志、数据大屏）。
- **当前状态**：
  - **后端**：核心业务闭环（预约→支付→入场→出场），文件上传，静态资源映射。
  - **前端**：Web管理端（Vue3 + Element Plus）已完成，集成高德地图（AMap）实现可视化管理与选点。

## 架构与技术栈

### 后端 (ParkAppointSys)
- **框架**：`Spring Boot 2.7` + `MyBatis-Plus`
- **数据库**：`MySQL 8`
- **鉴权**：`Sa-Token`（RBAC权限控制，支持静态资源匿名访问）
- **文档**：`SpringDoc` (Swagger UI)
- **工具**：`Hutool`, `Lombok`
- **特色功能**：本地文件上传与存储、静态资源映射、CORS跨域配置。

### 前端 (PARK-VUE)
- **框架**：`Vue 3` + `Vite` + `TypeScript`
- **UI库**：`Element Plus` + `TailwindCSS`
- **地图**：`AMap (高德地图)` JS API 2.0（支持地图选点、聚合标注、信息窗体）。
- **图表**：`ECharts`（营收趋势图）。
- **状态管理**：`Pinia`

## 目录结构
```
parking-appointment-system/
├─ Doc/                         # 文档与DDL
│  ├─ sql/schema.sql            # 数据库初始化脚本
│  └─ ...
├─ ParkAppointSys/              # 后端服务源码
│  ├─ src/main/java/.../controller/FileController.java  # 文件上传接口
│  └─ ...
├─ PARK-VUE/                    # 前端Web管理端源码
│  ├─ src/components/common/MapContainer.vue       # 地图选点组件
│  ├─ src/components/common/MapMarkerContainer.vue # 地图分布组件
│  └─ ...
├─ upload/                      # [自动生成] 图片上传存储目录
└─ README.md                    # 项目总说明
```

## 最新功能特性
1.  **高德地图集成**：
    - **地图选点**：运营商新增/编辑停车场时，支持通过地图搜索或点击精准获取经纬度与地址。
    - **分布全览**：系统看板提供“停车场分布”地图，直观展示所有停车场的地理位置与运营状态（绿色-运营中，灰色-审核中/停用）。
2.  **图片管理**：
    - 支持停车场**封面图**、**环境图片组**（多图）、**运营资质材料**上传。
    - 后端实现本地存储与静态资源映射，支持前端直接预览。
3.  **仪表盘升级**：
    - **系统管理员**：实时统计（用户、订单、营收、停车场数）、7日营收趋势图、停车场地图分布。
    - **运营商**：管理名下停车场（CRUD）、查看审核状态、上传资料。
4.  **审核流程**：
    - 运营商提交停车场信息（含图片/位置） -> 状态为“审核中” -> 管理员后台审核通过 -> 状态变为“营业中”。

## 快速开始

### 1. 数据库初始化
执行 `Doc/sql/schema.sql`，创建数据库与表结构（含 `images`, `qualification_url` 等新字段）。

### 2. 启动后端
```bash
cd ParkAppointSys
./mvnw spring-boot:run
```
服务启动在 `http://localhost:8080`。
Swagger文档：`http://localhost:8080/swagger-ui/index.html`

### 3. 启动前端
需要配置高德地图 Key（`.env` 文件）：
```ini
VITE_API_URL=http://localhost:8080/api
VITE_AMAP_KEY=你的高德Key
VITE_AMAP_SECURITY_KEY=你的高德安全密钥
```
启动：
```bash
cd PARK-VUE
npm install
npm run dev
```
访问 `http://localhost:5173`。

## 账号说明
- **管理员**：`admin` / `123456`
- **运营商**：注册新账号 -> 管理员分配 `operator` 角色（或直接修改数据库）。
