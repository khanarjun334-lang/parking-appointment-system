# 智慧停车预约系统 - 微信小程序端

## 项目简介

本项目是智慧停车预约系统的微信小程序客户端，为用户提供停车场查询、车位预约、在线支付、导航等一站式停车服务。

## 功能模块

### 首页
- 附近停车场列表展示
- 基于位置的停车场搜索
- 停车场距离、价格、空位数显示
- 停车场收藏功能

### 预约管理
- 停车场详情查看
- 时段选择与车位预约
- 费用预估与优惠券使用
- 预约订单管理
- 入场/出场二维码生成

### 订单中心
- 历史订单查询
- 订单状态跟踪
- 订单详情查看

### 个人中心
- 用户登录/注册
- 个人信息管理
- 车辆信息管理
- 账户余额查询
- 余额充值
- 交易记录查询
- 优惠券管理

### 导航功能
- 停车场路线规划
- 多种出行方式支持

## 技术栈

| 技术 | 说明 |
|------|------|
| 微信小程序原生框架 | 基础开发框架 |
| WXML | 页面结构 |
| WXSS | 页面样式 |
| JavaScript (ES6+) | 业务逻辑 |
| 高德地图API | 地图与定位服务 |

## 项目结构

```
PARK-WX/
├── assets/                 # 静态资源
│   ├── default-avatar.png  # 默认头像
│   ├── default-parking.png # 默认停车场图片
│   ├── home.png           # TabBar图标
│   ├── home-active.png
│   ├── profile.png
│   ├── profile-active.png
│   ├── reservation.png
│   └── reservation-active.png
├── config/                 # 配置文件
│   └── api.js             # API接口配置
├── pages/                  # 页面目录
│   ├── index/             # 首页（停车场列表）
│   ├── parking/           # 停车场详情
│   ├── reservation/       # 预约相关
│   │   ├── list/         # 预约列表
│   │   └── create/       # 创建预约
│   ├── order/             # 订单相关
│   │   └── list/         # 订单列表
│   ├── profile/           # 个人中心
│   ├── auth/              # 认证相关
│   │   ├── login/        # 登录
│   │   └── register/     # 注册
│   ├── account/           # 账户相关
│   │   ├── recharge/     # 充值
│   │   └── transactions/ # 交易记录
│   ├── coupon/            # 优惠券
│   │   └── list/         # 优惠券列表
│   ├── route/             # 路线导航
│   └── logs/              # 日志
├── utils/                  # 工具函数
│   ├── request.js         # 网络请求封装
│   └── util.js            # 通用工具函数
├── app.js                  # 小程序入口
├── app.json                # 小程序配置
├── app.wxss                # 全局样式
├── project.config.json     # 项目配置
└── sitemap.json            # 站点地图
```

## 开发环境

### 环境要求
- 微信开发者工具 >= 1.06.0
- Node.js >= 14.0（可选，用于npm包管理）

### 开发步骤

1. 下载并安装 [微信开发者工具](https://developers.weixin.qq.com/miniprogram/dev/devtools/download.html)

2. 导入项目
   - 打开微信开发者工具
   - 选择"导入项目"
   - 选择 `PARK-WX` 目录
   - 填入 AppID（可使用测试号）

3. 配置后端接口
   - 修改 `config/api.js` 中的 `BASE_URL` 为后端服务地址

4. 编译运行
   - 点击"编译"按钮即可预览

## 接口配置

修改 `config/api.js` 文件配置后端接口地址：

```javascript
const BASE_URL = 'http://localhost:8080';  // 开发环境
```

## 页面路由

| 路径 | 说明 |
|------|------|
| `/pages/index/index` | 首页 |
| `/pages/parking/detail` | 停车场详情 |
| `/pages/reservation/list` | 预约列表 |
| `/pages/reservation/create` | 创建预约 |
| `/pages/order/list` | 订单列表 |
| `/pages/profile/index` | 个人中心 |
| `/pages/auth/login` | 登录 |
| `/pages/auth/register` | 注册 |
| `/pages/account/recharge` | 充值 |
| `/pages/account/transactions` | 交易记录 |
| `/pages/coupon/list` | 优惠券列表 |
| `/pages/route/index` | 路线导航 |

## 注意事项

1. **位置权限**：首次使用需授权位置权限以获取附近停车场
2. **登录状态**：预约、支付等操作需要先登录
3. **网络环境**：确保后端服务正常运行
4. **真机调试**：部分功能（如地图导航）建议在真机上测试

## 相关项目

- [后端服务 - ParkAppointSys](../ParkAppointSys/README.md)
- [管理后台 - PARK-VUE](../PARK-VUE/README.md)
