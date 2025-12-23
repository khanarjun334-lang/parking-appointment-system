# 智慧停车预约系统 - 管理后台

## 项目简介

本项目是智慧停车预约系统的Web管理后台，为平台管理员和停车场运营商提供全面的业务管理功能，包括停车场管理、订单管理、用户管理、财务管理、营销管理等。

## 功能模块

### 数据看板
- 实时数据统计（订单数、收入、用户数等）
- 数据可视化图表
- 关键指标监控

### 停车场管理
- 停车场信息管理（新增、编辑、删除）
- 车位管理
- 闸机设备管理
- 计费规则配置
- 停车场评价管理

### 订单管理
- 预约订单列表
- 订单详情查看
- 订单状态管理
- 订单导出

### 核销管理
- 入场核销（扫码确认入场）
- 出场核销（费用结算、扫码确认出场）
- 费用预览与计算

### 用户管理
- 用户列表管理
- 用户信息查看与编辑
- 用户车辆管理
- 用户角色分配

### 财务管理
- 账户总览
- 用户交易记录
- 平台账户管理
- 运营商账户管理
- 结算管理

### 营销管理
- 优惠券管理（创建、发放、统计）
- 计费规则管理
- 时段倍率配置

### 运营商管理
- 运营商信息管理
- 运营商停车场绑定
- 运营商账户管理

### 系统管理
- 角色管理
- 权限管理
- 操作日志

## 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue.js | 3.5.x | 渐进式JavaScript框架 |
| TypeScript | 5.9.x | 类型安全的JavaScript超集 |
| Vite | 7.x | 下一代前端构建工具 |
| Vue Router | 4.x | Vue.js官方路由 |
| Pinia | 3.x | Vue.js状态管理 |
| Element Plus | 2.12.x | Vue 3 UI组件库 |
| Tailwind CSS | 4.x | 原子化CSS框架 |
| Axios | 1.x | HTTP请求库 |
| ECharts | 6.x | 数据可视化图表库 |
| 高德地图 | - | 地图服务 |

## 项目结构

```
PARK-VUE/
├── public/                 # 静态资源
├── src/
│   ├── api/               # API接口
│   │   ├── account.ts     # 账户相关接口
│   │   ├── marketing.ts   # 营销相关接口
│   │   ├── operation.ts   # 运营相关接口
│   │   ├── operator.ts    # 运营商接口
│   │   ├── order.ts       # 订单接口
│   │   ├── parking.ts     # 停车场接口
│   │   ├── system.ts      # 系统管理接口
│   │   ├── user.ts        # 用户接口
│   │   └── verification.ts # 核销接口
│   ├── assets/            # 资源文件
│   │   ├── main.css       # 主样式
│   │   └── tailwind.css   # Tailwind配置
│   ├── components/        # 公共组件
│   │   ├── charts/        # 图表组件
│   │   ├── common/        # 通用组件
│   │   └── layout/        # 布局组件
│   ├── composables/       # 组合式函数
│   │   ├── usePermission.ts  # 权限控制
│   │   └── useRealTime.ts    # 实时数据
│   ├── router/            # 路由配置
│   │   └── index.ts
│   ├── stores/            # 状态管理
│   │   ├── counter.ts
│   │   └── user.ts        # 用户状态
│   ├── types/             # TypeScript类型定义
│   │   └── index.ts
│   ├── utils/             # 工具函数
│   │   └── request.ts     # 请求封装
│   ├── views/             # 页面视图
│   │   ├── auth/          # 认证页面
│   │   ├── dashboard/     # 数据看板
│   │   ├── finance/       # 财务管理
│   │   ├── marketing/     # 营销管理
│   │   ├── operator/      # 运营商管理
│   │   ├── order/         # 订单管理
│   │   ├── parking/       # 停车场管理
│   │   ├── system/        # 系统管理
│   │   ├── user/          # 用户管理
│   │   └── verification/  # 核销管理
│   ├── App.vue            # 根组件
│   └── main.ts            # 入口文件
├── .env                    # 环境变量
├── index.html              # HTML模板
├── package.json            # 项目依赖
├── tailwind.config.js      # Tailwind配置
├── tsconfig.json           # TypeScript配置
└── vite.config.ts          # Vite配置
```

## 开发环境

### 环境要求
- Node.js >= 20.19.0 或 >= 22.12.0
- npm >= 9.0 或 pnpm >= 8.0

### 安装依赖

```bash
cd PARK-VUE
npm install
```

### 开发运行

```bash
npm run dev
```

访问 http://localhost:5173

### 生产构建

```bash
npm run build
```

构建产物在 `dist/` 目录

### 类型检查

```bash
npm run type-check
```

## 环境配置

修改 `.env` 文件配置后端接口地址：

```env
VITE_API_BASE_URL=http://localhost:8080
```

## 角色权限

| 角色 | 说明 | 权限范围 |
|------|------|----------|
| admin | 超级管理员 | 全部功能 |
| operator | 运营商 | 管理所属停车场、订单、核销 |
| user | 普通用户 | 仅小程序端使用 |

## 页面路由

| 路径 | 说明 | 权限 |
|------|------|------|
| `/login` | 登录页 | 公开 |
| `/dashboard` | 数据看板 | admin/operator |
| `/parking/lots` | 停车场列表 | admin/operator |
| `/parking/spaces` | 车位管理 | admin/operator |
| `/parking/gates` | 闸机管理 | admin/operator |
| `/parking/reviews` | 评价管理 | admin/operator |
| `/orders` | 订单管理 | admin/operator |
| `/verification` | 核销管理 | admin/operator |
| `/users` | 用户管理 | admin |
| `/finance/accounts` | 账户管理 | admin |
| `/finance/settlements` | 结算管理 | admin/operator |
| `/marketing/coupons` | 优惠券管理 | admin/operator |
| `/marketing/pricing` | 计费规则 | admin/operator |
| `/operators` | 运营商管理 | admin |
| `/system/roles` | 角色管理 | admin |
| `/system/permissions` | 权限管理 | admin |
| `/system/logs` | 操作日志 | admin |

## 注意事项

1. **登录认证**：使用 Sa-Token 进行身份认证，Token 存储在 localStorage
2. **权限控制**：基于角色的权限控制，不同角色看到不同菜单
3. **数据导出**：支持 Excel 导出功能
4. **地图服务**：使用高德地图，需配置 API Key

## 相关项目

- [后端服务 - ParkAppointSys](../ParkAppointSys/README.md)
- [微信小程序 - PARK-WX](../PARK-WX/README.md)
