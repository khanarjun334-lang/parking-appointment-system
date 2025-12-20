# ParkAppointSys - Backend Service

智能停车预约系统后端服务，基于 Spring Boot 2.7 + MyBatis-Plus 构建，提供 RESTful API 接口。

## 技术栈
- **Framework**: Spring Boot 2.7.x
- **ORM**: MyBatis-Plus
- **Database**: MySQL 8.0
- **Security**: Sa-Token (RBAC, Token-based Auth)
- **API Docs**: SpringDoc (Swagger UI)
- **Utilities**: Hutool, Lombok, FastJSON2

## 核心模块
1.  **用户中心**: 注册、登录（密码/多方式）、个人信息管理。
2.  **停车场管理**: 
    - 停车场 CRUD
    - **文件上传**: 本地存储实现 (`/upload/` 目录)，支持图片、资质文件上传。
    - **静态资源映射**: 配置 WebMvc 映射，支持通过 `/static/upload/**` 访问上传的文件。
3.  **订单系统**: 预约下单、取消、支付（模拟）、入场/出场流程。
4.  **权限控制**: 基于 Sa-Token 的拦截器鉴权，支持细粒度权限校验。

## 目录结构
```
src/main/java/com/niit/hcw/
├─ common/          # 通用结果封装 Result, BaseEntity
├─ config/          # 配置类 (WebMvc, SaToken, Swagger, MybatisPlus)
├─ controller/      # API 控制器 (FileController, ParkingLotController...)
├─ entity/          # 数据库实体 (ParkingLot - 含 images, qualificationUrl)
├─ mapper/          # DAO 层
├─ service/         # 业务逻辑层
└─ ParkAppointSysApplication.java
```

## 关键配置
### 文件上传与静态资源
- **FileController**: 处理 `/files/upload` 请求，文件保存在项目根目录的 `upload/` 文件夹。
- **WebMvcConfig**: 
  - 映射 `/static/upload/**` -> `file:./upload/`。
  - 配置 CORS 允许跨域。
- **SaTokenConfigure**: 放行 `/static/**`，允许未登录用户访问图片资源。

### 数据库连接
修改 `src/main/resources/application.yaml`:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/parking_db?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
```

## 运行指南
1.  确保 MySQL 运行中，并已执行 `schema.sql` 初始化数据库。
2.  进入项目目录：
    ```bash
    cd ParkAppointSys
    ```
3.  运行服务：
    ```bash
    ./mvnw spring-boot:run
    ```
4.  访问接口文档：
    http://localhost:8080/swagger-ui/index.html
