# PARK-VUE - Web Management Portal

智能停车预约系统 Web 管理端，基于 Vue 3 + Element Plus 构建，服务于**平台管理员**和**停车场运营商**。

## 技术栈
- **Core**: Vue 3 (Composition API), Vite, TypeScript
- **UI Framework**: Element Plus
- **Styling**: TailwindCSS
- **State Management**: Pinia
- **Routing**: Vue Router
- **Maps**: AMap (高德地图 JS API 2.0)
- **Charts**: ECharts
- **HTTP**: Axios

## 主要功能

### 1. 系统管理员 (Admin)
- **仪表盘**: 
  - 实时数据统计（用户、订单、营收、停车场）。
  - **营收趋势图**: 近7日收入可视化。
  - **停车场分布图**: 基于高德地图的聚合分布展示。
- **停车场审核**: 审核运营商提交的停车场信息（含图片、资质）。
- **用户管理**: 查看与管理注册用户。
- **审计日志**: 系统操作记录。

### 2. 运营商 (Operator)
- **我的停车场**: 
  - 列表管理、状态查看（审核中/运营中）。
  - **新增/编辑**: 
    - 基础信息录入（名称、车位、营业时间等）。
    - **地图选点**: 集成高德地图，点击自动获取经纬度和地址。
    - **图片上传**: 封面图、环境图组（多图）、资质文件上传。
- **订单查看**: 查看名下停车场的预约订单。

## 目录结构
```
src/
├─ api/             # 后端接口定义
├─ assets/          # 静态资源
├─ components/      
│  ├─ charts/       # 图表组件 (RevenueChart)
│  ├─ common/       # 通用组件 (MapContainer, MapMarkerContainer)
│  └─ layout/       # 布局组件
├─ router/          # 路由配置
├─ stores/          # Pinia 状态管理
├─ types/           # TS 类型定义
├─ views/           # 页面视图
│  ├─ dashboard/    # 管理员看板
│  ├─ operator/     # 运营商看板
│  ├─ parking/      # 停车场管理/审核/详情
│  └─ ...
└─ App.vue
```

## 环境配置 (.env)
在项目根目录创建或修改 `.env` 文件：

```ini
# 后端接口地址 (Vite Proxy 会代理 /api)
VITE_API_URL=http://localhost:8080/api

# 高德地图配置 (必须配置才能使用地图功能)
VITE_AMAP_KEY=你的高德Web端Key
VITE_AMAP_SECURITY_KEY=你的高德Web端安全密钥
```

## 运行指南

### 安装依赖
```bash
npm install
```

### 开发模式启动
```bash
npm run dev
```
访问: `http://localhost:5173`

### 构建生产版本
```bash
npm run build
```
