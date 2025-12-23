# 智慧停车预约系统 - 后端服务

## 项目简介

本项目是智慧停车预约系统的后端服务，基于 Spring Boot 构建，提供 RESTful API 接口，支持微信小程序和管理后台的所有业务功能。

## 功能模块

### 用户认证
- 用户注册/登录
- Token 认证（Sa-Token）
- 角色权限管理（RBAC）
- 密码加密（BCrypt）

### 停车场管理
- 停车场 CRUD
- 车位管理
- 闸机设备管理
- 附近停车场查询（基于经纬度）
- 停车场收藏

### 预约管理
- 预约下单
- 费用预估
- 预约取消
- 超时自动取消（定时任务）

### 核销管理
- 入场核销（PAID → active）
- 出场核销（active → completed）
- 费用计算（超时补缴/提前退款）
- 二维码生成与验证

### 支付管理
- 支付宝沙箱支付集成
- 支付状态同步
- 余额充值
- 交易记录

### 营销管理
- 优惠券管理
- 用户优惠券领取/使用
- 计费规则配置
- 时段倍率设置

### 财务管理
- 用户账户管理
- 运营商账户管理
- 平台账户管理
- 结算管理

### 数据统计
- 运营数据统计
- 订单统计
- 收入统计

## 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 2.7.18 | 基础框架 |
| MyBatis Plus | 3.5.3.1 | ORM框架 |
| MySQL | 8.0 | 数据库 |
| Druid | 1.2.20 | 数据库连接池 |
| Redis | - | 缓存 |
| RabbitMQ | - | 消息队列 |
| Sa-Token | 1.37.0 | 权限认证 |
| Hutool | 5.8.20 | 工具库 |
| ZXing | 3.5.3 | 二维码生成 |
| SpringDoc | 1.7.0 | API文档（Swagger） |
| Lombok | - | 代码简化 |

## 项目结构

```
ParkAppointSys/
├── src/
│   ├── main/
│   │   ├── java/com/niit/hcw/
│   │   │   ├── common/              # 公共类
│   │   │   │   ├── BaseController.java   # 基础控制器
│   │   │   │   ├── BaseEntity.java       # 基础实体
│   │   │   │   ├── Result.java           # 统一响应
│   │   │   │   └── ResultCode.java       # 响应码
│   │   │   ├── config/              # 配置类
│   │   │   │   ├── GlobalExceptionHandler.java  # 全局异常处理
│   │   │   │   ├── JacksonConfig.java    # JSON配置
│   │   │   │   ├── MybatisPlusConfig.java # MyBatis配置
│   │   │   │   ├── RabbitMqConfig.java   # RabbitMQ配置
│   │   │   │   ├── RedisConfig.java      # Redis配置
│   │   │   │   ├── SaTokenConfigure.java # Sa-Token配置
│   │   │   │   ├── SchedulingConfig.java # 定时任务配置
│   │   │   │   ├── SwaggerConfig.java    # Swagger配置
│   │   │   │   └── WebMvcConfig.java     # Web配置
│   │   │   ├── controller/          # 控制器层
│   │   │   │   ├── admin/           # 管理端接口
│   │   │   │   │   └── AccountManageController.java
│   │   │   │   ├── AccountController.java
│   │   │   │   ├── CheckinController.java
│   │   │   │   ├── CouponController.java
│   │   │   │   ├── ParkingLotController.java
│   │   │   │   ├── ParkingSpaceController.java
│   │   │   │   ├── PaymentController.java
│   │   │   │   ├── PricingRuleController.java
│   │   │   │   ├── ReservationController.java
│   │   │   │   ├── UserController.java
│   │   │   │   ├── VerificationController.java
│   │   │   │   └── ...
│   │   │   ├── dto/                 # 数据传输对象
│   │   │   │   ├── ExitFeePreviewVO.java
│   │   │   │   ├── FeeEstimateVO.java
│   │   │   │   ├── ReservationCreateRequest.java
│   │   │   │   ├── VerificationResultVO.java
│   │   │   │   └── ...
│   │   │   ├── entity/              # 实体类
│   │   │   │   ├── User.java
│   │   │   │   ├── ParkingLot.java
│   │   │   │   ├── ParkingSpace.java
│   │   │   │   ├── Reservation.java
│   │   │   │   ├── Coupon.java
│   │   │   │   ├── Payment.java
│   │   │   │   └── ...
│   │   │   ├── exception/           # 异常处理
│   │   │   │   └── BusinessException.java
│   │   │   ├── mapper/              # 数据访问层
│   │   │   │   ├── UserMapper.java
│   │   │   │   ├── ParkingLotMapper.java
│   │   │   │   ├── ReservationMapper.java
│   │   │   │   └── ...
│   │   │   ├── service/             # 服务层
│   │   │   │   ├── impl/            # 服务实现
│   │   │   │   ├── consumer/        # 消息消费者
│   │   │   │   ├── strategy/        # 策略模式
│   │   │   │   ├── UserService.java
│   │   │   │   ├── ReservationService.java
│   │   │   │   ├── VerificationService.java
│   │   │   │   └── ...
│   │   │   ├── task/                # 定时任务
│   │   │   │   ├── CouponExpireTask.java
│   │   │   │   ├── ReservationTimeoutTask.java
│   │   │   │   └── SettlementTask.java
│   │   │   └── ParkAppointSysApplication.java  # 启动类
│   │   └── resources/
│   │       ├── mapper/              # MyBatis XML映射
│   │       └── application.yaml     # 应用配置
│   └── test/                        # 测试代码
├── pom.xml                          # Maven配置
└── README.md
```

## 数据库设计

### 核心表结构

| 表名 | 说明 |
|------|------|
| user | 用户表 |
| user_role | 用户角色关联表 |
| role | 角色表 |
| permission | 权限表 |
| parking_lot | 停车场表 |
| parking_space | 车位表 |
| reservation | 预约订单表 |
| payment | 支付记录表 |
| coupon | 优惠券表 |
| user_coupon | 用户优惠券表 |
| pricing_rule | 计费规则表 |
| pricing_rule_item | 时段倍率表 |
| operator | 运营商表 |
| settlement | 结算表 |
| user_transaction | 用户交易记录表 |

## 开发环境

### 环境要求
- JDK 1.8+
- Maven 3.6+
- MySQL 8.0+
- Redis 6.0+
- RabbitMQ 3.8+（可选）

### 数据库初始化

SQL 文件位于 `../PARK-VUE/doc/sql/` 目录：

```bash
# 1. 创建数据库并建表
mysql -u root -p < ../PARK-VUE/doc/sql/schema.sql

# 2. 初始化角色、权限、测试数据
mysql -u root -p < ../PARK-VUE/doc/sql/init-data.sql
```

**SQL 文件说明：**
| 文件 | 说明 |
|------|------|
| schema.sql | 数据库建表脚本（仅表结构） |
| init-data.sql | 数据初始化脚本（角色、权限、测试用户、示例数据） |

**默认测试账号：**
| 用户名 | 密码 | 角色 | 说明 |
|--------|------|------|------|
| admin | admin123 | admin | 超级管理员 |
| wanda_admin | admin123 | operator | 万达运营管理员 |
| heju_admin | admin123 | operator | 和居运营管理员 |
| driver1 | admin123 | user | 测试用户 |

### 配置文件

修改 `src/main/resources/application.yaml`：

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/park_appoint?useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
    
  redis:
    host: localhost
    port: 6379
    
  rabbitmq:
    host: localhost
    port: 5672
    username: guest
    password: guest
```

### 启动项目

```bash
cd ParkAppointSys

# 使用 Maven
mvn spring-boot:run

# 或者打包后运行
mvn clean package
java -jar target/ParkAppointSys-0.0.1-SNAPSHOT.jar
```

### 访问地址

- 服务地址：http://localhost:8080
- API文档：http://localhost:8080/swagger-ui.html

## 定时任务

| 任务 | 说明 | 执行周期 |
|------|------|----------|
| ReservationTimeoutTask | 超时未支付订单自动取消 | 每分钟 |
| CouponExpireTask | 过期优惠券处理 | 每天凌晨 |
| SettlementTask | 运营商结算 | 每天凌晨 |

## 注意事项

1. **数据库初始化**：首次部署需手动执行 SQL 脚本（schema.sql + init-data.sql）
2. **Redis 依赖**：Sa-Token 使用 Redis 存储 Session
3. **支付配置**：支付宝沙箱环境需配置商户信息
4. **跨域配置**：已在 SwaggerConfig 中配置 CORS
5. **API 文档**：访问 `http://localhost:8080/api/swagger-ui/index.html`

## 相关项目

- [管理后台 - PARK-VUE](../PARK-VUE/README.md)
- [微信小程序 - PARK-WX](../PARK-WX/README.md)
