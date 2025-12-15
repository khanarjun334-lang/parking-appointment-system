# 智能停车预约系统（Parking Appointment System）

本项目旨在构建一套“车主-停车场-平台”三方协同的智能停车系统，解决城市停车难、信息不透明、支付排队等痛点，实现车位资源的优化配置与高效管理。

## 项目概览
- 项目目标：支持车位查询、在线预约、支付与无感通行，提供后台管理与数据分析能力。
- 使用场景：微信小程序（C端车主）、Web管理后台（平台/运营商）。
- 当前状态：后端核心闭环（预约下单→支付→入场→出场）已完成基础实现，Swagger 文档已启用。

## 架构与技术栈
- 后端：`Spring Boot 2.7` + `MyBatis-Plus` + `Druid`
- 鉴权：`Sa-Token`（拦截器统一鉴权，登录后发 Token）
- 文档：`springdoc-openapi-ui`（Swagger UI）
- 数据库：`MySQL 8`（`Doc/sql/schema.sql` 提供初始化脚本）
- 缓存：`Redis`（短信验证码、并发控制预留）
- 消息：`RabbitMQ`（订单超时取消、状态同步预留）
- 工具：`Hutool`（HTTP/JSON/工具集）
- 前端：
  - C端：微信小程序或 `Uni-app`
  - 管理端：`Vue.js + Element UI`

## 目录结构
```
parking-appointment-system/
├─ Doc/                         # 文档与DDL
│  ├─ sql/schema.sql            # 数据库建表与演示数据
│  ├─ 项目规划.md
│  ├─ 系统架构与模块关系图.md
│  └─ 开题报告.md
├─ ParkAppointSys/              # 后端服务
│  ├─ src/main/java/com/niit/hcw/
│  │  ├─ common/                # 基础通用类与返回体
│  │  ├─ config/                # 全局异常、Swagger、Sa-Token 等配置
│  │  ├─ controller/            # 控制器(REST接口)
│  │  ├─ dto/                   # 请求/响应 DTO
│  │  ├─ entity/                # 实体模型（映射 MySQL 表）
│  │  ├─ exception/             # 业务异常
│  │  ├─ mapper/                # MyBatis-Plus Mapper
│  │  ├─ service/               # Service 接口与实现
│  │  └─ ParkAppointSysApplication.java
│  └─ src/main/resources/application.yaml
└─ README.md
```

## 核心功能模块（对照 Doc/项目规划.md）
- C端用户模块：快捷登录、车位查询与导航、在线预约与支付、车辆管理、个人中心、评价互动
- 停车场管理模块：车位管理（状态监控/批量导入）、费率配置（规则引擎）、订单核销、数据报表
- 平台总控模块：租户管理（运营商）、用户与权限、营销中心（优惠券）、系统监控（日志与异常）

## 执行计划
- P0 核心闭环
  - 用户登录与鉴权：密码/手机号/微信登录，Sa-Token 保护业务接口
  - 附近停车场搜索：按经纬度与半径返回距离与可用车位
  - 预约下单：选择停车场/时间段，自动分配车位，生成订单
  - 订单支付（模拟）：校验金额，落支付流水，订单置为已支付
  - 入场/出场：入场激活预约并占用车位，出场完成预约并释放车位
- P1 业务完善
  - 车辆绑定与默认车辆、黑白名单策略
  - 复杂计费规则：分时段、节假日倍率、会员价
  - 预约超时自动取消、支付超时回滚（定时任务/消息队列）
  - 停车场评价体系：评分、图片、商家回复
- P2 增值能力
  - 优惠券与活动中心：发券、领券、使用、核销
  - 账务与数据报表：收入统计、车位周转率、峰谷分析
  - 微信支付正式接入：统一下单、退款、回调
  - 地图与导航联动：腾讯地图路线规划、到场提醒

## 已实现的后端接口
- 附近停车场搜索
  - `GET /parking-lots/nearby?latitude=&longitude=&radiusKm=` 返回距离与可用车位
- 预约下单与取消
  - `POST /reservations/place-order` 选择停车场/时段，自动分配车位并生成订单
  - `POST /reservations/{orderNo}/cancel` 开始时间前可取消预约，释放占用车位
- 订单支付（模拟）
  - `POST /payments/pay` 校验金额并将预约订单置为已支付
- 入场与出场
  - `POST /checkins/entry` 生成入场记录，激活预约并占用车位
  - `POST /checkins/{checkinId}/exit` 完成出场记录，预约状态置为完成并释放车位
- 用户接口（示例）
  - `POST /users/send-code` 发送短信验证码
  - `POST /users/register` 用户注册（支持注册码分配角色）
  - `POST /users/login` 密码登录（返回 Token）
  - `POST /users/login/{type}` 多方式登录（password/mobile/wechat）

## P0 业务进度与验收清单
- 登录与鉴权（完成）
  - 密码登录在 `ParkAppointSys/src/main/java/com/niit/hcw/controller/UserController.java:43`
  - 多方式登录在 `ParkAppointSys/src/main/java/com/niit/hcw/controller/UserController.java:50`
- 附近停车场搜索（完成）
  - `GET /parking-lots/nearby` 在 `ParkAppointSys/src/main/java/com/niit/hcw/controller/ParkingLotController.java:25`
- 预约下单/取消（完成）
  - 下单在 `ParkAppointSys/src/main/java/com/niit/hcw/controller/ReservationController.java:23`
  - 取消在 `ParkAppointSys/src/main/java/com/niit/hcw/controller/ReservationController.java:31`
  - 我的预约在 `ParkAppointSys/src/main/java/com/niit/hcw/controller/ReservationController.java:38`
- 订单支付（模拟，完成）
  - `POST /payments/pay` 在 `ParkAppointSys/src/main/java/com/niit/hcw/controller/PaymentController.java:20`
- 入场/出场（完成）
  - 入场在 `ParkAppointSys/src/main/java/com/niit/hcw/controller/CheckinController.java:21`
  - 出场在 `ParkAppointSys/src/main/java/com/niit/hcw/controller/CheckinController.java:33`
- 我的车辆（完成）
  - 我的车辆在 `ParkAppointSys/src/main/java/com/niit/hcw/controller/UserVehicleController.java:14`
  - 设置默认车辆在 `ParkAppointSys/src/main/java/com/niit/hcw/controller/UserVehicleController.java:20`
- 我的收藏（完成）
  - 我的收藏在 `ParkAppointSys/src/main/java/com/niit/hcw/controller/FavoriteLotController.java:16`
  - 收藏新增在 `ParkAppointSys/src/main/java/com/niit/hcw/controller/FavoriteLotController.java:22`
  - 取消收藏在 `ParkAppointSys/src/main/java/com/niit/hcw/controller/FavoriteLotController.java:33`
- 优惠券（完成：领取与下单使用）
  - 领取在 `ParkAppointSys/src/main/java/com/niit/hcw/controller/UserCouponController.java:18`
  - 我的优惠券在 `ParkAppointSys/src/main/java/com/niit/hcw/controller/UserCouponController.java:25`
  - 下单使用优惠券（传 `couponId`）逻辑在 `ParkAppointSys/src/main/java/com/niit/hcw/service/impl/ReservationServiceImpl.java:111`
- 评价提交（完成）
  - `POST /lot-reviews/submit` 在 `ParkAppointSys/src/main/java/com/niit/hcw/controller/LotReviewController.java:14`
- 计费规则（基础+分时段倍率，完成）
  - 分时段倍率应用在 `ParkAppointSys/src/main/java/com/niit/hcw/service/impl/ReservationServiceImpl.java:128`
- 入场前置校验（完成）
  - 入场需订单 `PAID` 在 `ParkAppointSys/src/main/java/com/niit/hcw/service/impl/CheckinServiceImpl.java:18`
- 超时自动取消（完成）
  - 定时任务在 `ParkAppointSys/src/main/java/com/niit/hcw/task/ReservationTimeoutTask.java:35`
  - 配置项 `reservation.payment-timeout-minutes` 在 `ParkAppointSys/src/main/resources/application.yaml:47`
- 车位可用数联动（完成）
  - 下单/取消/入场/出场/超时均更新 `available_spaces`
  - 典型位置：
    - 下单更新在 `ParkAppointSys/src/main/java/com/niit/hcw/service/impl/ReservationServiceImpl.java:105`
    - 入场/出场更新在 `ParkAppointSys/src/main/java/com/niit/hcw/service/impl/CheckinServiceImpl.java:33`
    - 超时更新在 `ParkAppointSys/src/main/java/com/niit/hcw/task/ReservationTimeoutTask.java:46`

### P0 可运行性结论
- 后端已具备核心闭环并配套我的中心功能，能支撑最小可用系统：预约→支付→入场→出场→评价。
- 支付为模拟实现（无第三方收单/回调），满足验收演示；正式接入规划见 P2。
- 计费支持默认规则与分时段倍率；节假日与会员倍率将在 P1 扩展。

### P0 验收步骤（建议）
- 登录获取 Token → Swagger Authorize 设置
- 领取优惠券（可选）→ 附近停车场搜索 → 预约下单（可带 `couponId`）
- 模拟支付 → 入场（校验需已支付）→ 出场（订单完成并释放车位）
- 提交评价 → 查看我的预约、我的车辆、我的收藏、我的优惠券
- 等待超时任务（或调整配置为更短）验证 `PENDING` 超时自动取消与车位恢复

## 数据模型与状态机
- 订单状态：`PENDING → PAID → active → completed`，`cancelled/timeout` 为终止态
- 车位状态：`available ↔ reserved ↔ occupied ↔ available`
- 时段占用：`reservation_slots` 用于冲突检查与并发保护
- 计费规则：`pricing_rules + pricing_rule_items`（当前按默认规则基础计费，后续支持分时段倍率）

## 接口文档与鉴权
- Swagger UI：`http://localhost:8080/swagger-ui/index.html`
- OpenAPI：`http://localhost:8080/v3/api-docs`
- 鉴权放行路径（登录/文档）：`/users/login`, `/users/login/**`, `/users/register`, `/users/send-code`, `/doc.html`, `/swagger-ui/**`, `/v3/api-docs/**`
- 其余路径默认需要登录 Token

## 快速开始
- 前置要求
  - JDK 8（`java.version=1.8`）
  - MySQL 8、Redis、RabbitMQ（本地默认端口即可）
- 初始化数据库
  - 在 MySQL 中执行 `Doc/sql/schema.sql`
  - 根据需要调整初始化数据
- 配置应用
  - 修改 `ParkAppointSys/src/main/resources/application.yaml` 中的数据库、Redis、RabbitMQ 连接信息
  - 将 `wx.miniapp.appid/secret` 替换为你自己的测试配置
- 启动后端（Windows）
  - `cd ParkAppointSys`
  - `./mvnw.cmd -q -DskipTests compile`
  - `./mvnw.cmd spring-boot:run`
- 校验接口
  - 打开 Swagger UI，验证预约、支付、入场/出场等接口

## 后续开发规划
- 计费引擎：实现 `pricing_rule_items` 分时段倍率、节假日/会员价等规则叠加
- 并发保护：基于 Redis 分布式锁/去重键，优化预约冲突判定与锁粒度
- 状态机校验：在服务层统一校验订单与支付的可达状态，杜绝非法流转
- 超时任务：使用定时任务或 MQ 延迟队列对 `PENDING` 超时订单进行取消与车位恢复
- 微信支付：接入官方统一下单与回调，完善签名与对账
- 数据报表：收入统计、车位周转率、峰谷期分析，大屏展示

## 参考文档
- `Doc/项目规划.md`: 项目目标与阶段规划
- `Doc/系统架构与模块关系图.md`: Mermaid 架构与主要交互图
- `Doc/sql/schema.sql`: 数据库建表与示例数据

评论功能、停车场评分、计费、地图以及导航