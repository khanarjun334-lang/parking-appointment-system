# Parking Appointment System API
[toc]
## 1	环境变量

### Generated server url
| 参数名 | 字段值 |
| ------ | ------ |
|baseUrl|http://localhost:8080|


## 2	Parking Appointment System API

##### 说明
> 



##### 联系方式
- **联系人：**
- **邮箱：**
- **网址：**//

##### 文档版本
```
v0.0.1
```


## 3	ParkingLotController-停车场接口

## 3.1	新增实体

> POST  /parking-lots
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| updatedAt|string||false||
| operatorId|int32||false||
| name|string||false||
| address|string||false||
| longitude|number||false||
| latitude|number||false||
| totalSpaces|int32||false||
| availableSpaces|int32||false||
| enabled|int32||false||
| bizHours|string||false||
| rating|number||false||
| reviewCount|int32||false||
| tags|string||false||
| priceDesc|string||false||
| imageUrl|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 创建一条记录




## 3.2	更新实体

> PUT  /parking-lots
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| updatedAt|string||false||
| operatorId|int32||false||
| name|string||false||
| address|string||false||
| longitude|number||false||
| latitude|number||false||
| totalSpaces|int32||false||
| availableSpaces|int32||false||
| enabled|int32||false||
| bizHours|string||false||
| rating|number||false||
| reviewCount|int32||false||
| tags|string||false||
| priceDesc|string||false||
| imageUrl|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据主键更新记录




## 3.3	查询实体

> GET  /parking-lots/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
|⇥ operatorId|int32||false||
|⇥ name|string||false||
|⇥ address|string||false||
|⇥ longitude|number||false||
|⇥ latitude|number||false||
|⇥ totalSpaces|int32||false||
|⇥ availableSpaces|int32||false||
|⇥ enabled|int32||false||
|⇥ bizHours|string||false||
|⇥ rating|number||false||
|⇥ reviewCount|int32||false||
|⇥ tags|string||false||
|⇥ priceDesc|string||false||
|⇥ imageUrl|string||false||

##### 接口描述
> 根据ID查询单条记录




## 3.4	删除实体

> DELETE  /parking-lots/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据ID删除记录




## 3.5	分页查询

> GET  /parking-lots/page
### 请求参数(Query Param)
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|current||当前页码|
|size||每页条数|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ size|int32||false||
|⇥ total|int32||false||
|⇥ pages|int32||false||
|⇥ records|array[object]||false||
|⇥⇥ id|int32||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥⇥ operatorId|int32||false||
|⇥⇥ name|string||false||
|⇥⇥ address|string||false||
|⇥⇥ longitude|number||false||
|⇥⇥ latitude|number||false||
|⇥⇥ totalSpaces|int32||false||
|⇥⇥ availableSpaces|int32||false||
|⇥⇥ enabled|int32||false||
|⇥⇥ bizHours|string||false||
|⇥⇥ rating|number||false||
|⇥⇥ reviewCount|int32||false||
|⇥⇥ tags|string||false||
|⇥⇥ priceDesc|string||false||
|⇥⇥ imageUrl|string||false||
|⇥ current|int32||false||

##### 接口描述
> 按页查询记录




## 3.6	附近停车场

> GET  /parking-lots/nearby
### 请求参数(Query Param)
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|latitude||纬度|
|longitude||经度|
|radiusKm||半径(公里)|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ name|string||false||
|⇥ address|string||false||
|⇥ longitude|number||false||
|⇥ latitude|number||false||
|⇥ availableSpaces|int32||false||
|⇥ totalSpaces|int32||false||
|⇥ rating|number||false||
|⇥ reviewCount|int32||false||
|⇥ distanceKm|number||false||

##### 接口描述
> 按半径搜索附近停车场并返回距离




## 3.7	列表查询

> GET  /parking-lots/list
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
|⇥ operatorId|int32||false||
|⇥ name|string||false||
|⇥ address|string||false||
|⇥ longitude|number||false||
|⇥ latitude|number||false||
|⇥ totalSpaces|int32||false||
|⇥ availableSpaces|int32||false||
|⇥ enabled|int32||false||
|⇥ bizHours|string||false||
|⇥ rating|number||false||
|⇥ reviewCount|int32||false||
|⇥ tags|string||false||
|⇥ priceDesc|string||false||
|⇥ imageUrl|string||false||

##### 接口描述
> 查询全部记录列表




## 4	ReservationSlotController-预约时段接口

## 4.1	新增实体

> POST  /reservation-slots
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| reservationId|int32||false||
| spaceId|int32||false||
| slotStart|string||false||
| slotEnd|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 创建一条记录




## 4.2	更新实体

> PUT  /reservation-slots
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| reservationId|int32||false||
| spaceId|int32||false||
| slotStart|string||false||
| slotEnd|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据主键更新记录




## 4.3	查询实体

> GET  /reservation-slots/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ reservationId|int32||false||
|⇥ spaceId|int32||false||
|⇥ slotStart|string||false||
|⇥ slotEnd|string||false||

##### 接口描述
> 根据ID查询单条记录




## 4.4	删除实体

> DELETE  /reservation-slots/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据ID删除记录




## 4.5	分页查询

> GET  /reservation-slots/page
### 请求参数(Query Param)
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|current||当前页码|
|size||每页条数|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ size|int32||false||
|⇥ total|int32||false||
|⇥ pages|int32||false||
|⇥ records|array[object]||false||
|⇥⇥ id|int32||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ reservationId|int32||false||
|⇥⇥ spaceId|int32||false||
|⇥⇥ slotStart|string||false||
|⇥⇥ slotEnd|string||false||
|⇥ current|int32||false||

##### 接口描述
> 按页查询记录




## 4.6	列表查询

> GET  /reservation-slots/list
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ reservationId|int32||false||
|⇥ spaceId|int32||false||
|⇥ slotStart|string||false||
|⇥ slotEnd|string||false||

##### 接口描述
> 查询全部记录列表




## 5	UserController-用户接口

## 5.1	新增实体

> POST  /users
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| updatedAt|string||false||
| openid|string||false||
| username|string||true||
| password|string||true||
| mobile|string||false||
| nickname|string||false||
| avatarUrl|string||false||
| balance|number||false||
| score|int32||false||
| status|int32||false||
| code|string||false||
| registrationCode|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 创建一条记录




## 5.2	更新实体

> PUT  /users
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| updatedAt|string||false||
| openid|string||false||
| username|string||true||
| password|string||true||
| mobile|string||false||
| nickname|string||false||
| avatarUrl|string||false||
| balance|number||false||
| score|int32||false||
| status|int32||false||
| code|string||false||
| registrationCode|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据主键更新记录




## 5.3	分配角色

> POST  /users/{userId}/roles/{roleId}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|userId||用户ID||roleId||角色ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||

##### 接口描述
> 为用户追加一个角色




## 5.4	发送短信验证码

> POST  /users/send-code
### 请求参数(Query Param)
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|mobile||手机号|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||

##### 接口描述
> 向指定手机号发送登录验证码




## 5.5	用户注册

> POST  /users/register
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| updatedAt|string||false||
| openid|string||false||
| username|string||true||
| password|string||true||
| mobile|string||false||
| nickname|string||false||
| avatarUrl|string||false||
| balance|number||false||
| score|int32||false||
| status|int32||false||
| code|string||false||
| registrationCode|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||

##### 接口描述
> 用户名+密码注册，支持注册码分配角色




## 5.6	密码登录

> POST  /users/login
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| updatedAt|string||false||
| openid|string||false||
| username|string||true||
| password|string||true||
| mobile|string||false||
| nickname|string||false||
| avatarUrl|string||false||
| balance|number||false||
| score|int32||false||
| status|int32||false||
| code|string||false||
| registrationCode|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|string||false||

##### 接口描述
> 用户名+密码登录，返回 Sa-Token




## 5.7	多方式登录

> POST  /users/login/{type}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|type||登录类型|
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| updatedAt|string||false||
| openid|string||false||
| username|string||true||
| password|string||true||
| mobile|string||false||
| nickname|string||false||
| avatarUrl|string||false||
| balance|number||false||
| score|int32||false||
| status|int32||false||
| code|string||false||
| registrationCode|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|string||false||

##### 接口描述
> 按类型进行登录：password/mobile/wechat




## 5.8	查询实体

> GET  /users/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
|⇥ openid|string||false||
|⇥ username|string||true||
|⇥ password|string||true||
|⇥ mobile|string||false||
|⇥ nickname|string||false||
|⇥ avatarUrl|string||false||
|⇥ balance|number||false||
|⇥ score|int32||false||
|⇥ status|int32||false||
|⇥ code|string||false||
|⇥ registrationCode|string||false||

##### 接口描述
> 根据ID查询单条记录




## 5.9	删除实体

> DELETE  /users/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据ID删除记录




## 5.10	分页查询

> GET  /users/page
### 请求参数(Query Param)
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|current||当前页码|
|size||每页条数|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ size|int32||false||
|⇥ total|int32||false||
|⇥ pages|int32||false||
|⇥ records|array[object]||false||
|⇥⇥ id|int32||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥⇥ openid|string||false||
|⇥⇥ username|string||false||
|⇥⇥ password|string||false||
|⇥⇥ mobile|string||false||
|⇥⇥ nickname|string||false||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ balance|number||false||
|⇥⇥ score|int32||false||
|⇥⇥ status|int32||false||
|⇥⇥ code|string||false||
|⇥⇥ registrationCode|string||false||
|⇥ current|int32||false||

##### 接口描述
> 按页查询记录




## 5.11	列表查询

> GET  /users/list
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
|⇥ openid|string||false||
|⇥ username|string||false||
|⇥ password|string||false||
|⇥ mobile|string||false||
|⇥ nickname|string||false||
|⇥ avatarUrl|string||false||
|⇥ balance|number||false||
|⇥ score|int32||false||
|⇥ status|int32||false||
|⇥ code|string||false||
|⇥ registrationCode|string||false||

##### 接口描述
> 查询全部记录列表




## 6	AuditLogController-审计日志接口

## 6.1	新增实体

> POST  /audit-logs
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| operatorId|int32||false||
| operatorType|string||false||
| action|string||false||
| target|string||false||
| ipAddress|string||false||
| details|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 创建一条记录




## 6.2	更新实体

> PUT  /audit-logs
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| operatorId|int32||false||
| operatorType|string||false||
| action|string||false||
| target|string||false||
| ipAddress|string||false||
| details|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据主键更新记录




## 6.3	查询实体

> GET  /audit-logs/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ operatorId|int32||false||
|⇥ operatorType|string||false||
|⇥ action|string||false||
|⇥ target|string||false||
|⇥ ipAddress|string||false||
|⇥ details|string||false||

##### 接口描述
> 根据ID查询单条记录




## 6.4	删除实体

> DELETE  /audit-logs/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据ID删除记录




## 6.5	分页查询

> GET  /audit-logs/page
### 请求参数(Query Param)
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|current||当前页码|
|size||每页条数|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ size|int32||false||
|⇥ total|int32||false||
|⇥ pages|int32||false||
|⇥ records|array[object]||false||
|⇥⇥ id|int32||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ operatorId|int32||false||
|⇥⇥ operatorType|string||false||
|⇥⇥ action|string||false||
|⇥⇥ target|string||false||
|⇥⇥ ipAddress|string||false||
|⇥⇥ details|string||false||
|⇥ current|int32||false||

##### 接口描述
> 按页查询记录




## 6.6	列表查询

> GET  /audit-logs/list
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ operatorId|int32||false||
|⇥ operatorType|string||false||
|⇥ action|string||false||
|⇥ target|string||false||
|⇥ ipAddress|string||false||
|⇥ details|string||false||

##### 接口描述
> 查询全部记录列表




## 7	ParkingSpaceController-车位接口

## 7.1	新增实体

> POST  /parking-spaces
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| updatedAt|string||false||
| lotId|int32||false||
| code|string||false||
| zone|string||false||
| floor|string||false||
| status|string||false||
| type|string||false||
| hasCharger|int32||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 创建一条记录




## 7.2	更新实体

> PUT  /parking-spaces
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| updatedAt|string||false||
| lotId|int32||false||
| code|string||false||
| zone|string||false||
| floor|string||false||
| status|string||false||
| type|string||false||
| hasCharger|int32||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据主键更新记录




## 7.3	查询实体

> GET  /parking-spaces/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
|⇥ lotId|int32||false||
|⇥ code|string||false||
|⇥ zone|string||false||
|⇥ floor|string||false||
|⇥ status|string||false||
|⇥ type|string||false||
|⇥ hasCharger|int32||false||

##### 接口描述
> 根据ID查询单条记录




## 7.4	删除实体

> DELETE  /parking-spaces/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据ID删除记录




## 7.5	分页查询

> GET  /parking-spaces/page
### 请求参数(Query Param)
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|current||当前页码|
|size||每页条数|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ size|int32||false||
|⇥ total|int32||false||
|⇥ pages|int32||false||
|⇥ records|array[object]||false||
|⇥⇥ id|int32||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥⇥ lotId|int32||false||
|⇥⇥ code|string||false||
|⇥⇥ zone|string||false||
|⇥⇥ floor|string||false||
|⇥⇥ status|string||false||
|⇥⇥ type|string||false||
|⇥⇥ hasCharger|int32||false||
|⇥ current|int32||false||

##### 接口描述
> 按页查询记录




## 7.6	列表查询

> GET  /parking-spaces/list
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
|⇥ lotId|int32||false||
|⇥ code|string||false||
|⇥ zone|string||false||
|⇥ floor|string||false||
|⇥ status|string||false||
|⇥ type|string||false||
|⇥ hasCharger|int32||false||

##### 接口描述
> 查询全部记录列表




## 8	UserCouponController-用户优惠券接口

## 8.1	新增实体

> POST  /user-coupons
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| userId|int32||false||
| couponId|int32||false||
| status|string||false||
| usedAt|string||false||
| orderNo|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 创建一条记录




## 8.2	更新实体

> PUT  /user-coupons
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| userId|int32||false||
| couponId|int32||false||
| status|string||false||
| usedAt|string||false||
| orderNo|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据主键更新记录




## 8.3	领取优惠券

> POST  /user-coupons/claim
### 请求参数(Query Param)
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|couponId|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ userId|int32||false||
|⇥ couponId|int32||false||
|⇥ status|string||false||
|⇥ usedAt|string||false||
|⇥ orderNo|string||false||

##### 接口描述
> 根据模板ID领取优惠券




## 8.4	查询实体

> GET  /user-coupons/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ userId|int32||false||
|⇥ couponId|int32||false||
|⇥ status|string||false||
|⇥ usedAt|string||false||
|⇥ orderNo|string||false||

##### 接口描述
> 根据ID查询单条记录




## 8.5	删除实体

> DELETE  /user-coupons/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据ID删除记录




## 8.6	分页查询

> GET  /user-coupons/page
### 请求参数(Query Param)
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|current||当前页码|
|size||每页条数|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ size|int32||false||
|⇥ total|int32||false||
|⇥ pages|int32||false||
|⇥ records|array[object]||false||
|⇥⇥ id|int32||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ userId|int32||false||
|⇥⇥ couponId|int32||false||
|⇥⇥ status|string||false||
|⇥⇥ usedAt|string||false||
|⇥⇥ orderNo|string||false||
|⇥ current|int32||false||

##### 接口描述
> 按页查询记录




## 8.7	我的优惠券

> GET  /user-coupons/my
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ userId|int32||false||
|⇥ couponId|int32||false||
|⇥ status|string||false||
|⇥ usedAt|string||false||
|⇥ orderNo|string||false||

##### 接口描述
> 查询当前用户的优惠券




## 8.8	列表查询

> GET  /user-coupons/list
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ userId|int32||false||
|⇥ couponId|int32||false||
|⇥ status|string||false||
|⇥ usedAt|string||false||
|⇥ orderNo|string||false||

##### 接口描述
> 查询全部记录列表




## 9	OperatorController-运营人员接口

## 9.1	新增实体

> POST  /operators
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| name|string||false||
| contactName|string||false||
| mobile|string||false||
| email|string||false||
| status|int32||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 创建一条记录




## 9.2	更新实体

> PUT  /operators
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| name|string||false||
| contactName|string||false||
| mobile|string||false||
| email|string||false||
| status|int32||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据主键更新记录




## 9.3	查询实体

> GET  /operators/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ name|string||false||
|⇥ contactName|string||false||
|⇥ mobile|string||false||
|⇥ email|string||false||
|⇥ status|int32||false||

##### 接口描述
> 根据ID查询单条记录




## 9.4	删除实体

> DELETE  /operators/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据ID删除记录




## 9.5	分页查询

> GET  /operators/page
### 请求参数(Query Param)
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|current||当前页码|
|size||每页条数|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ size|int32||false||
|⇥ total|int32||false||
|⇥ pages|int32||false||
|⇥ records|array[object]||false||
|⇥⇥ id|int32||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ name|string||false||
|⇥⇥ contactName|string||false||
|⇥⇥ mobile|string||false||
|⇥⇥ email|string||false||
|⇥⇥ status|int32||false||
|⇥ current|int32||false||

##### 接口描述
> 按页查询记录




## 9.6	列表查询

> GET  /operators/list
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ name|string||false||
|⇥ contactName|string||false||
|⇥ mobile|string||false||
|⇥ email|string||false||
|⇥ status|int32||false||

##### 接口描述
> 查询全部记录列表




## 10	PricingRuleItemController-定价规则项接口

## 10.1	新增实体

> POST  /pricing-rule-items
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| ruleId|int32||false||
| dayType|string||false||
| startHour|object||false||
|⇥ hour|int32||false||
|⇥ minute|int32||false||
|⇥ second|int32||false||
|⇥ nano|int32||false||
| endHour|object||false||
|⇥ hour|int32||false||
|⇥ minute|int32||false||
|⇥ second|int32||false||
|⇥ nano|int32||false||
| priceMultiplier|number||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 创建一条记录




## 10.2	更新实体

> PUT  /pricing-rule-items
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| ruleId|int32||false||
| dayType|string||false||
| startHour|object||false||
|⇥ hour|int32||false||
|⇥ minute|int32||false||
|⇥ second|int32||false||
|⇥ nano|int32||false||
| endHour|object||false||
|⇥ hour|int32||false||
|⇥ minute|int32||false||
|⇥ second|int32||false||
|⇥ nano|int32||false||
| priceMultiplier|number||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据主键更新记录




## 10.3	查询实体

> GET  /pricing-rule-items/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ ruleId|int32||false||
|⇥ dayType|string||false||
|⇥ startHour|object||false||
|⇥⇥ hour|int32||false||
|⇥⇥ minute|int32||false||
|⇥⇥ second|int32||false||
|⇥⇥ nano|int32||false||
|⇥ endHour|object||false||
|⇥⇥ hour|int32||false||
|⇥⇥ minute|int32||false||
|⇥⇥ second|int32||false||
|⇥⇥ nano|int32||false||
|⇥ priceMultiplier|number||false||

##### 接口描述
> 根据ID查询单条记录




## 10.4	删除实体

> DELETE  /pricing-rule-items/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据ID删除记录




## 10.5	分页查询

> GET  /pricing-rule-items/page
### 请求参数(Query Param)
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|current||当前页码|
|size||每页条数|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ size|int32||false||
|⇥ total|int32||false||
|⇥ pages|int32||false||
|⇥ records|array[object]||false||
|⇥⇥ id|int32||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ ruleId|int32||false||
|⇥⇥ dayType|string||false||
|⇥⇥ startHour|object||false||
|⇥⇥⇥ hour|int32||false||
|⇥⇥⇥ minute|int32||false||
|⇥⇥⇥ second|int32||false||
|⇥⇥⇥ nano|int32||false||
|⇥⇥ endHour|object||false||
|⇥⇥⇥ hour|int32||false||
|⇥⇥⇥ minute|int32||false||
|⇥⇥⇥ second|int32||false||
|⇥⇥⇥ nano|int32||false||
|⇥⇥ priceMultiplier|number||false||
|⇥ current|int32||false||

##### 接口描述
> 按页查询记录




## 10.6	列表查询

> GET  /pricing-rule-items/list
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ ruleId|int32||false||
|⇥ dayType|string||false||
|⇥ startHour|object||false||
|⇥⇥ hour|int32||false||
|⇥⇥ minute|int32||false||
|⇥⇥ second|int32||false||
|⇥⇥ nano|int32||false||
|⇥ endHour|object||false||
|⇥⇥ hour|int32||false||
|⇥⇥ minute|int32||false||
|⇥⇥ second|int32||false||
|⇥⇥ nano|int32||false||
|⇥ priceMultiplier|number||false||

##### 接口描述
> 查询全部记录列表




## 11	CouponController-优惠券接口

## 11.1	新增实体

> POST  /coupons
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| name|string||false||
| type|string||false||
| value|number||false||
| minSpend|number||false||
| startTime|string||false||
| endTime|string||false||
| totalCount|int32||false||
| status|int32||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 创建一条记录




## 11.2	更新实体

> PUT  /coupons
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| name|string||false||
| type|string||false||
| value|number||false||
| minSpend|number||false||
| startTime|string||false||
| endTime|string||false||
| totalCount|int32||false||
| status|int32||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据主键更新记录




## 11.3	查询实体

> GET  /coupons/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ name|string||false||
|⇥ type|string||false||
|⇥ value|number||false||
|⇥ minSpend|number||false||
|⇥ startTime|string||false||
|⇥ endTime|string||false||
|⇥ totalCount|int32||false||
|⇥ status|int32||false||

##### 接口描述
> 根据ID查询单条记录




## 11.4	删除实体

> DELETE  /coupons/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据ID删除记录




## 11.5	分页查询

> GET  /coupons/page
### 请求参数(Query Param)
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|current||当前页码|
|size||每页条数|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ size|int32||false||
|⇥ total|int32||false||
|⇥ pages|int32||false||
|⇥ records|array[object]||false||
|⇥⇥ id|int32||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ name|string||false||
|⇥⇥ type|string||false||
|⇥⇥ value|number||false||
|⇥⇥ minSpend|number||false||
|⇥⇥ startTime|string||false||
|⇥⇥ endTime|string||false||
|⇥⇥ totalCount|int32||false||
|⇥⇥ status|int32||false||
|⇥ current|int32||false||

##### 接口描述
> 按页查询记录




## 11.6	列表查询

> GET  /coupons/list
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ name|string||false||
|⇥ type|string||false||
|⇥ value|number||false||
|⇥ minSpend|number||false||
|⇥ startTime|string||false||
|⇥ endTime|string||false||
|⇥ totalCount|int32||false||
|⇥ status|int32||false||

##### 接口描述
> 查询全部记录列表




## 12	UserVehicleController-用户车辆接口

## 12.1	新增实体

> POST  /user-vehicles
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| userId|int32||false||
| plateNo|string||false||
| brand|string||false||
| color|string||false||
| isEv|int32||false||
| isDefault|int32||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 创建一条记录




## 12.2	更新实体

> PUT  /user-vehicles
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| userId|int32||false||
| plateNo|string||false||
| brand|string||false||
| color|string||false||
| isEv|int32||false||
| isDefault|int32||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据主键更新记录




## 12.3	设置默认车辆

> POST  /user-vehicles/{id}/set-default
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 将指定车辆设为默认




## 12.4	查询实体

> GET  /user-vehicles/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ userId|int32||false||
|⇥ plateNo|string||false||
|⇥ brand|string||false||
|⇥ color|string||false||
|⇥ isEv|int32||false||
|⇥ isDefault|int32||false||

##### 接口描述
> 根据ID查询单条记录




## 12.5	删除实体

> DELETE  /user-vehicles/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据ID删除记录




## 12.6	分页查询

> GET  /user-vehicles/page
### 请求参数(Query Param)
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|current||当前页码|
|size||每页条数|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ size|int32||false||
|⇥ total|int32||false||
|⇥ pages|int32||false||
|⇥ records|array[object]||false||
|⇥⇥ id|int32||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ userId|int32||false||
|⇥⇥ plateNo|string||false||
|⇥⇥ brand|string||false||
|⇥⇥ color|string||false||
|⇥⇥ isEv|int32||false||
|⇥⇥ isDefault|int32||false||
|⇥ current|int32||false||

##### 接口描述
> 按页查询记录




## 12.7	我的车辆列表

> GET  /user-vehicles/my
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ userId|int32||false||
|⇥ plateNo|string||false||
|⇥ brand|string||false||
|⇥ color|string||false||
|⇥ isEv|int32||false||
|⇥ isDefault|int32||false||

##### 接口描述
> 查询当前登录用户绑定的车辆




## 12.8	列表查询

> GET  /user-vehicles/list
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ userId|int32||false||
|⇥ plateNo|string||false||
|⇥ brand|string||false||
|⇥ color|string||false||
|⇥ isEv|int32||false||
|⇥ isDefault|int32||false||

##### 接口描述
> 查询全部记录列表




## 13	FavoriteLotController-收藏停车场接口

## 13.1	新增实体

> POST  /favorite-lots
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| userId|int32||false||
| lotId|int32||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 创建一条记录




## 13.2	更新实体

> PUT  /favorite-lots
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| userId|int32||false||
| lotId|int32||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据主键更新记录




## 13.3	收藏停车场

> POST  /favorite-lots/add
### 请求参数(Query Param)
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|lotId|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 添加收藏




## 13.4	查询实体

> GET  /favorite-lots/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ userId|int32||false||
|⇥ lotId|int32||false||

##### 接口描述
> 根据ID查询单条记录




## 13.5	删除实体

> DELETE  /favorite-lots/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据ID删除记录




## 13.6	分页查询

> GET  /favorite-lots/page
### 请求参数(Query Param)
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|current||当前页码|
|size||每页条数|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ size|int32||false||
|⇥ total|int32||false||
|⇥ pages|int32||false||
|⇥ records|array[object]||false||
|⇥⇥ id|int32||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ userId|int32||false||
|⇥⇥ lotId|int32||false||
|⇥ current|int32||false||

##### 接口描述
> 按页查询记录




## 13.7	我的收藏停车场

> GET  /favorite-lots/my
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ userId|int32||false||
|⇥ lotId|int32||false||

##### 接口描述
> 查询当前登录用户的收藏




## 13.8	列表查询

> GET  /favorite-lots/list
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ userId|int32||false||
|⇥ lotId|int32||false||

##### 接口描述
> 查询全部记录列表




## 13.9	取消收藏

> DELETE  /favorite-lots/{lotId}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|lotId|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 删除收藏




## 14	ReservationController-预约接口

## 14.1	新增实体

> POST  /reservations
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| updatedAt|string||false||
| orderNo|string||false||
| userId|int32||false||
| lotId|int32||false||
| spaceId|int32||false||
| vehiclePlate|string||false||
| startTime|string||false||
| endTime|string||false||
| status|string||false||
| totalAmount|number||false||
| discountAmount|number||false||
| payAmount|number||false||
| payChannel|string||false||
| payTime|string||false||
| cancelReason|string||false||
| version|int32||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 创建一条记录




## 14.2	更新实体

> PUT  /reservations
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| updatedAt|string||false||
| orderNo|string||false||
| userId|int32||false||
| lotId|int32||false||
| spaceId|int32||false||
| vehiclePlate|string||false||
| startTime|string||false||
| endTime|string||false||
| status|string||false||
| totalAmount|number||false||
| discountAmount|number||false||
| payAmount|number||false||
| payChannel|string||false||
| payTime|string||false||
| cancelReason|string||false||
| version|int32||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据主键更新记录




## 14.3	取消预约

> POST  /reservations/{orderNo}/cancel
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|orderNo|||
### 请求参数(Query Param)
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|reason|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 开始时间前可取消预约，释放占用车位




## 14.4	预约下单

> POST  /reservations/place-order
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| lotId|int32||true||
| spaceId|int32||false||
| vehiclePlate|string||true||
| startTime|string||true||
| endTime|string||true||
| couponId|int32||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
|⇥ orderNo|string||false||
|⇥ userId|int32||false||
|⇥ lotId|int32||false||
|⇥ spaceId|int32||false||
|⇥ vehiclePlate|string||false||
|⇥ startTime|string||false||
|⇥ endTime|string||false||
|⇥ status|string||false||
|⇥ totalAmount|number||false||
|⇥ discountAmount|number||false||
|⇥ payAmount|number||false||
|⇥ payChannel|string||false||
|⇥ payTime|string||false||
|⇥ cancelReason|string||false||
|⇥ version|int32||false||

##### 接口描述
> 选择停车场/时段，自动分配车位并生成订单




## 14.5	查询实体

> GET  /reservations/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
|⇥ orderNo|string||false||
|⇥ userId|int32||false||
|⇥ lotId|int32||false||
|⇥ spaceId|int32||false||
|⇥ vehiclePlate|string||false||
|⇥ startTime|string||false||
|⇥ endTime|string||false||
|⇥ status|string||false||
|⇥ totalAmount|number||false||
|⇥ discountAmount|number||false||
|⇥ payAmount|number||false||
|⇥ payChannel|string||false||
|⇥ payTime|string||false||
|⇥ cancelReason|string||false||
|⇥ version|int32||false||

##### 接口描述
> 根据ID查询单条记录




## 14.6	删除实体

> DELETE  /reservations/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据ID删除记录




## 14.7	分页查询

> GET  /reservations/page
### 请求参数(Query Param)
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|current||当前页码|
|size||每页条数|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ size|int32||false||
|⇥ total|int32||false||
|⇥ pages|int32||false||
|⇥ records|array[object]||false||
|⇥⇥ id|int32||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥⇥ orderNo|string||false||
|⇥⇥ userId|int32||false||
|⇥⇥ lotId|int32||false||
|⇥⇥ spaceId|int32||false||
|⇥⇥ vehiclePlate|string||false||
|⇥⇥ startTime|string||false||
|⇥⇥ endTime|string||false||
|⇥⇥ status|string||false||
|⇥⇥ totalAmount|number||false||
|⇥⇥ discountAmount|number||false||
|⇥⇥ payAmount|number||false||
|⇥⇥ payChannel|string||false||
|⇥⇥ payTime|string||false||
|⇥⇥ cancelReason|string||false||
|⇥⇥ version|int32||false||
|⇥ current|int32||false||

##### 接口描述
> 按页查询记录




## 14.8	我的预约列表

> GET  /reservations/my
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
|⇥ orderNo|string||false||
|⇥ userId|int32||false||
|⇥ lotId|int32||false||
|⇥ spaceId|int32||false||
|⇥ vehiclePlate|string||false||
|⇥ startTime|string||false||
|⇥ endTime|string||false||
|⇥ status|string||false||
|⇥ totalAmount|number||false||
|⇥ discountAmount|number||false||
|⇥ payAmount|number||false||
|⇥ payChannel|string||false||
|⇥ payTime|string||false||
|⇥ cancelReason|string||false||
|⇥ version|int32||false||

##### 接口描述
> 查询当前登录用户的预约订单




## 14.9	列表查询

> GET  /reservations/list
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
|⇥ orderNo|string||false||
|⇥ userId|int32||false||
|⇥ lotId|int32||false||
|⇥ spaceId|int32||false||
|⇥ vehiclePlate|string||false||
|⇥ startTime|string||false||
|⇥ endTime|string||false||
|⇥ status|string||false||
|⇥ totalAmount|number||false||
|⇥ discountAmount|number||false||
|⇥ payAmount|number||false||
|⇥ payChannel|string||false||
|⇥ payTime|string||false||
|⇥ cancelReason|string||false||
|⇥ version|int32||false||

##### 接口描述
> 查询全部记录列表




## 15	RoleController-角色接口

## 15.1	新增实体

> POST  /roles
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| code|string||false||
| name|string||false||
| description|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 创建一条记录




## 15.2	更新实体

> PUT  /roles
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| code|string||false||
| name|string||false||
| description|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据主键更新记录




## 15.3	查询实体

> GET  /roles/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ code|string||false||
|⇥ name|string||false||
|⇥ description|string||false||

##### 接口描述
> 根据ID查询单条记录




## 15.4	删除实体

> DELETE  /roles/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据ID删除记录




## 15.5	分页查询

> GET  /roles/page
### 请求参数(Query Param)
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|current||当前页码|
|size||每页条数|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ size|int32||false||
|⇥ total|int32||false||
|⇥ pages|int32||false||
|⇥ records|array[object]||false||
|⇥⇥ id|int32||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ code|string||false||
|⇥⇥ name|string||false||
|⇥⇥ description|string||false||
|⇥ current|int32||false||

##### 接口描述
> 按页查询记录




## 15.6	列表查询

> GET  /roles/list
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ code|string||false||
|⇥ name|string||false||
|⇥ description|string||false||

##### 接口描述
> 查询全部记录列表




## 16	UserRoleController-用户角色接口

## 16.1	新增实体

> POST  /user-roles
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| userId|int32||false||
| roleId|int32||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 创建一条记录




## 16.2	更新实体

> PUT  /user-roles
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| userId|int32||false||
| roleId|int32||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据主键更新记录




## 16.3	查询实体

> GET  /user-roles/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ userId|int32||false||
|⇥ roleId|int32||false||

##### 接口描述
> 根据ID查询单条记录




## 16.4	删除实体

> DELETE  /user-roles/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据ID删除记录




## 16.5	分页查询

> GET  /user-roles/page
### 请求参数(Query Param)
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|current||当前页码|
|size||每页条数|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ size|int32||false||
|⇥ total|int32||false||
|⇥ pages|int32||false||
|⇥ records|array[object]||false||
|⇥⇥ id|int32||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ userId|int32||false||
|⇥⇥ roleId|int32||false||
|⇥ current|int32||false||

##### 接口描述
> 按页查询记录




## 16.6	列表查询

> GET  /user-roles/list
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ userId|int32||false||
|⇥ roleId|int32||false||

##### 接口描述
> 查询全部记录列表




## 17	PermissionController-权限接口

## 17.1	新增实体

> POST  /permissions
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| code|string||false||
| name|string||false||
| description|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 创建一条记录




## 17.2	更新实体

> PUT  /permissions
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| code|string||false||
| name|string||false||
| description|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据主键更新记录




## 17.3	查询实体

> GET  /permissions/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ code|string||false||
|⇥ name|string||false||
|⇥ description|string||false||

##### 接口描述
> 根据ID查询单条记录




## 17.4	删除实体

> DELETE  /permissions/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据ID删除记录




## 17.5	分页查询

> GET  /permissions/page
### 请求参数(Query Param)
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|current||当前页码|
|size||每页条数|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ size|int32||false||
|⇥ total|int32||false||
|⇥ pages|int32||false||
|⇥ records|array[object]||false||
|⇥⇥ id|int32||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ code|string||false||
|⇥⇥ name|string||false||
|⇥⇥ description|string||false||
|⇥ current|int32||false||

##### 接口描述
> 按页查询记录




## 17.6	列表查询

> GET  /permissions/list
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ code|string||false||
|⇥ name|string||false||
|⇥ description|string||false||

##### 接口描述
> 查询全部记录列表




## 18	LotReviewController-评价接口

## 18.1	新增实体

> POST  /lot-reviews
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| lotId|int32||false||
| userId|int32||false||
| orderNo|string||false||
| score|int32||false||
| content|string||false||
| images|string||false||
| reply|string||false||
| isAnonymous|int32||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 创建一条记录




## 18.2	更新实体

> PUT  /lot-reviews
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| lotId|int32||false||
| userId|int32||false||
| orderNo|string||false||
| score|int32||false||
| content|string||false||
| images|string||false||
| reply|string||false||
| isAnonymous|int32||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据主键更新记录




## 18.3	提交评价

> POST  /lot-reviews/submit
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| lotId|int32||true||
| orderNo|string||true||
| score|int32||true||
| content|string||false||
| images|string||false||
| isAnonymous|int32||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ lotId|int32||false||
|⇥ userId|int32||false||
|⇥ orderNo|string||false||
|⇥ score|int32||false||
|⇥ content|string||false||
|⇥ images|string||false||
|⇥ reply|string||false||
|⇥ isAnonymous|int32||false||

##### 接口描述
> 校验订单完成后提交评分与内容




## 18.4	查询实体

> GET  /lot-reviews/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ lotId|int32||false||
|⇥ userId|int32||false||
|⇥ orderNo|string||false||
|⇥ score|int32||false||
|⇥ content|string||false||
|⇥ images|string||false||
|⇥ reply|string||false||
|⇥ isAnonymous|int32||false||

##### 接口描述
> 根据ID查询单条记录




## 18.5	删除实体

> DELETE  /lot-reviews/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据ID删除记录




## 18.6	分页查询

> GET  /lot-reviews/page
### 请求参数(Query Param)
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|current||当前页码|
|size||每页条数|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ size|int32||false||
|⇥ total|int32||false||
|⇥ pages|int32||false||
|⇥ records|array[object]||false||
|⇥⇥ id|int32||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ lotId|int32||false||
|⇥⇥ userId|int32||false||
|⇥⇥ orderNo|string||false||
|⇥⇥ score|int32||false||
|⇥⇥ content|string||false||
|⇥⇥ images|string||false||
|⇥⇥ reply|string||false||
|⇥⇥ isAnonymous|int32||false||
|⇥ current|int32||false||

##### 接口描述
> 按页查询记录




## 18.7	列表查询

> GET  /lot-reviews/list
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ lotId|int32||false||
|⇥ userId|int32||false||
|⇥ orderNo|string||false||
|⇥ score|int32||false||
|⇥ content|string||false||
|⇥ images|string||false||
|⇥ reply|string||false||
|⇥ isAnonymous|int32||false||

##### 接口描述
> 查询全部记录列表




## 19	PaymentController-支付接口

## 19.1	新增实体

> POST  /payments
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| orderNo|string||false||
| transId|string||false||
| channel|string||false||
| amount|number||false||
| status|string||false||
| paidAt|string||false||
| callbackJson|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 创建一条记录




## 19.2	更新实体

> PUT  /payments
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| orderNo|string||false||
| transId|string||false||
| channel|string||false||
| amount|number||false||
| status|string||false||
| paidAt|string||false||
| callbackJson|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据主键更新记录




## 19.3	订单支付(模拟)

> POST  /payments/pay
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| orderNo|string||true||
| channel|string||true||
| amount|number||true||
| callbackJson|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ orderNo|string||false||
|⇥ transId|string||false||
|⇥ channel|string||false||
|⇥ amount|number||false||
|⇥ status|string||false||
|⇥ paidAt|string||false||
|⇥ callbackJson|string||false||

##### 接口描述
> 校验金额并将预约订单置为已支付




## 19.4	查询实体

> GET  /payments/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ orderNo|string||false||
|⇥ transId|string||false||
|⇥ channel|string||false||
|⇥ amount|number||false||
|⇥ status|string||false||
|⇥ paidAt|string||false||
|⇥ callbackJson|string||false||

##### 接口描述
> 根据ID查询单条记录




## 19.5	删除实体

> DELETE  /payments/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据ID删除记录




## 19.6	分页查询

> GET  /payments/page
### 请求参数(Query Param)
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|current||当前页码|
|size||每页条数|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ size|int32||false||
|⇥ total|int32||false||
|⇥ pages|int32||false||
|⇥ records|array[object]||false||
|⇥⇥ id|int32||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ orderNo|string||false||
|⇥⇥ transId|string||false||
|⇥⇥ channel|string||false||
|⇥⇥ amount|number||false||
|⇥⇥ status|string||false||
|⇥⇥ paidAt|string||false||
|⇥⇥ callbackJson|string||false||
|⇥ current|int32||false||

##### 接口描述
> 按页查询记录




## 19.7	列表查询

> GET  /payments/list
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ orderNo|string||false||
|⇥ transId|string||false||
|⇥ channel|string||false||
|⇥ amount|number||false||
|⇥ status|string||false||
|⇥ paidAt|string||false||
|⇥ callbackJson|string||false||

##### 接口描述
> 查询全部记录列表




## 20	LotGateController-闸口接口

## 20.1	新增实体

> POST  /lot-gates
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| lotId|int32||false||
| code|string||false||
| name|string||false||
| type|string||false||
| deviceId|string||false||
| status|int32||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 创建一条记录




## 20.2	更新实体

> PUT  /lot-gates
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| lotId|int32||false||
| code|string||false||
| name|string||false||
| type|string||false||
| deviceId|string||false||
| status|int32||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据主键更新记录




## 20.3	查询实体

> GET  /lot-gates/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ lotId|int32||false||
|⇥ code|string||false||
|⇥ name|string||false||
|⇥ type|string||false||
|⇥ deviceId|string||false||
|⇥ status|int32||false||

##### 接口描述
> 根据ID查询单条记录




## 20.4	删除实体

> DELETE  /lot-gates/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据ID删除记录




## 20.5	分页查询

> GET  /lot-gates/page
### 请求参数(Query Param)
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|current||当前页码|
|size||每页条数|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ size|int32||false||
|⇥ total|int32||false||
|⇥ pages|int32||false||
|⇥ records|array[object]||false||
|⇥⇥ id|int32||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ lotId|int32||false||
|⇥⇥ code|string||false||
|⇥⇥ name|string||false||
|⇥⇥ type|string||false||
|⇥⇥ deviceId|string||false||
|⇥⇥ status|int32||false||
|⇥ current|int32||false||

##### 接口描述
> 按页查询记录




## 20.6	列表查询

> GET  /lot-gates/list
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ lotId|int32||false||
|⇥ code|string||false||
|⇥ name|string||false||
|⇥ type|string||false||
|⇥ deviceId|string||false||
|⇥ status|int32||false||

##### 接口描述
> 查询全部记录列表




## 21	RolePermissionController-角色权限接口

## 21.1	新增实体

> POST  /role-permissions
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| roleId|int32||false||
| permissionId|int32||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 创建一条记录




## 21.2	更新实体

> PUT  /role-permissions
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| roleId|int32||false||
| permissionId|int32||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据主键更新记录




## 21.3	查询实体

> GET  /role-permissions/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ roleId|int32||false||
|⇥ permissionId|int32||false||

##### 接口描述
> 根据ID查询单条记录




## 21.4	删除实体

> DELETE  /role-permissions/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据ID删除记录




## 21.5	分页查询

> GET  /role-permissions/page
### 请求参数(Query Param)
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|current||当前页码|
|size||每页条数|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ size|int32||false||
|⇥ total|int32||false||
|⇥ pages|int32||false||
|⇥ records|array[object]||false||
|⇥⇥ id|int32||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ roleId|int32||false||
|⇥⇥ permissionId|int32||false||
|⇥ current|int32||false||

##### 接口描述
> 按页查询记录




## 21.6	列表查询

> GET  /role-permissions/list
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ roleId|int32||false||
|⇥ permissionId|int32||false||

##### 接口描述
> 查询全部记录列表




## 22	CheckinController-入场记录接口

## 22.1	新增实体

> POST  /checkins
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| reservationId|int32||false||
| lotId|int32||false||
| vehiclePlate|string||false||
| entryGateId|int32||false||
| entryTime|string||false||
| entryImage|string||false||
| exitGateId|int32||false||
| exitTime|string||false||
| exitImage|string||false||
| parkingFee|number||false||
| status|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 创建一条记录




## 22.2	更新实体

> PUT  /checkins
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| reservationId|int32||false||
| lotId|int32||false||
| vehiclePlate|string||false||
| entryGateId|int32||false||
| entryTime|string||false||
| entryImage|string||false||
| exitGateId|int32||false||
| exitTime|string||false||
| exitImage|string||false||
| parkingFee|number||false||
| status|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据主键更新记录




## 22.3	车辆出场

> POST  /checkins/{checkinId}/exit
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|checkinId|||
### 请求参数(Query Param)
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|gateId|||
|exitTime|||
|exitImage|||
|parkingFee|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ reservationId|int32||false||
|⇥ lotId|int32||false||
|⇥ vehiclePlate|string||false||
|⇥ entryGateId|int32||false||
|⇥ entryTime|string||false||
|⇥ entryImage|string||false||
|⇥ exitGateId|int32||false||
|⇥ exitTime|string||false||
|⇥ exitImage|string||false||
|⇥ parkingFee|number||false||
|⇥ status|string||false||

##### 接口描述
> 完善出场记录，完成预约并释放车位




## 22.4	车辆入场

> POST  /checkins/entry
### 请求参数(Query Param)
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|lotId|||
|vehiclePlate|||
|reservationId|||
|gateId|||
|entryTime|||
|entryImage|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ reservationId|int32||false||
|⇥ lotId|int32||false||
|⇥ vehiclePlate|string||false||
|⇥ entryGateId|int32||false||
|⇥ entryTime|string||false||
|⇥ entryImage|string||false||
|⇥ exitGateId|int32||false||
|⇥ exitTime|string||false||
|⇥ exitImage|string||false||
|⇥ parkingFee|number||false||
|⇥ status|string||false||

##### 接口描述
> 生成入场记录，并激活预约与占用车位




## 22.5	查询实体

> GET  /checkins/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ reservationId|int32||false||
|⇥ lotId|int32||false||
|⇥ vehiclePlate|string||false||
|⇥ entryGateId|int32||false||
|⇥ entryTime|string||false||
|⇥ entryImage|string||false||
|⇥ exitGateId|int32||false||
|⇥ exitTime|string||false||
|⇥ exitImage|string||false||
|⇥ parkingFee|number||false||
|⇥ status|string||false||

##### 接口描述
> 根据ID查询单条记录




## 22.6	删除实体

> DELETE  /checkins/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据ID删除记录




## 22.7	分页查询

> GET  /checkins/page
### 请求参数(Query Param)
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|current||当前页码|
|size||每页条数|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ size|int32||false||
|⇥ total|int32||false||
|⇥ pages|int32||false||
|⇥ records|array[object]||false||
|⇥⇥ id|int32||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ reservationId|int32||false||
|⇥⇥ lotId|int32||false||
|⇥⇥ vehiclePlate|string||false||
|⇥⇥ entryGateId|int32||false||
|⇥⇥ entryTime|string||false||
|⇥⇥ entryImage|string||false||
|⇥⇥ exitGateId|int32||false||
|⇥⇥ exitTime|string||false||
|⇥⇥ exitImage|string||false||
|⇥⇥ parkingFee|number||false||
|⇥⇥ status|string||false||
|⇥ current|int32||false||

##### 接口描述
> 按页查询记录




## 22.8	列表查询

> GET  /checkins/list
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ reservationId|int32||false||
|⇥ lotId|int32||false||
|⇥ vehiclePlate|string||false||
|⇥ entryGateId|int32||false||
|⇥ entryTime|string||false||
|⇥ entryImage|string||false||
|⇥ exitGateId|int32||false||
|⇥ exitTime|string||false||
|⇥ exitImage|string||false||
|⇥ parkingFee|number||false||
|⇥ status|string||false||

##### 接口描述
> 查询全部记录列表




## 23	PricingRuleController-定价规则接口

## 23.1	新增实体

> POST  /pricing-rules
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| updatedAt|string||false||
| lotId|int32||false||
| name|string||false||
| priority|int32||false||
| ruleType|string||false||
| basePrice|number||false||
| baseMinutes|int32||false||
| unitPrice|number||false||
| unitMinutes|int32||false||
| dailyCap|number||false||
| isDefault|int32||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 创建一条记录




## 23.2	更新实体

> PUT  /pricing-rules
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| createdAt|string||false||
| updatedAt|string||false||
| lotId|int32||false||
| name|string||false||
| priority|int32||false||
| ruleType|string||false||
| basePrice|number||false||
| baseMinutes|int32||false||
| unitPrice|number||false||
| unitMinutes|int32||false||
| dailyCap|number||false||
| isDefault|int32||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据主键更新记录




## 23.3	查询实体

> GET  /pricing-rules/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
|⇥ lotId|int32||false||
|⇥ name|string||false||
|⇥ priority|int32||false||
|⇥ ruleType|string||false||
|⇥ basePrice|number||false||
|⇥ baseMinutes|int32||false||
|⇥ unitPrice|number||false||
|⇥ unitMinutes|int32||false||
|⇥ dailyCap|number||false||
|⇥ isDefault|int32||false||

##### 接口描述
> 根据ID查询单条记录




## 23.4	删除实体

> DELETE  /pricing-rules/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id||主键ID|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|boolean||false||

##### 接口描述
> 根据ID删除记录




## 23.5	分页查询

> GET  /pricing-rules/page
### 请求参数(Query Param)
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|current||当前页码|
|size||每页条数|
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ size|int32||false||
|⇥ total|int32||false||
|⇥ pages|int32||false||
|⇥ records|array[object]||false||
|⇥⇥ id|int32||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥⇥ lotId|int32||false||
|⇥⇥ name|string||false||
|⇥⇥ priority|int32||false||
|⇥⇥ ruleType|string||false||
|⇥⇥ basePrice|number||false||
|⇥⇥ baseMinutes|int32||false||
|⇥⇥ unitPrice|number||false||
|⇥⇥ unitMinutes|int32||false||
|⇥⇥ dailyCap|number||false||
|⇥⇥ isDefault|int32||false||
|⇥ current|int32||false||

##### 接口描述
> 按页查询记录




## 23.6	列表查询

> GET  /pricing-rules/list
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
|⇥ lotId|int32||false||
|⇥ name|string||false||
|⇥ priority|int32||false||
|⇥ ruleType|string||false||
|⇥ basePrice|number||false||
|⇥ baseMinutes|int32||false||
|⇥ unitPrice|number||false||
|⇥ unitMinutes|int32||false||
|⇥ dailyCap|number||false||
|⇥ isDefault|int32||false||

##### 接口描述
> 查询全部记录列表



