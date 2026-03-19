# 恒泰电气笔试项目

开发人：张优洁  
开发时间：2026.3.10-2026.3.13

## 项目简介

基于 Spring Boot 的工业物联网规则引擎系统，支持设备管理、Modbus TCP 通信、规则引擎和 WebSocket 实时通信。

## 技术栈

- Java 24
- Spring Boot 3.5.11
- Spring Security + JWT
- MyBatis + SQLite
- WebSocket
- Jamod (Modbus TCP)

## 项目运行方式

### 1. 开发环境运行

```bash
# 使用 Gradle 运行
.\gradlew.bat bootRun

# 或先构建再运行
.\gradlew.bat build
java -jar build/libs/hengtai.jar
```

### 2. 访问应用

- 首页: http://localhost:8080
- 登录页: http://localhost:8080/login.html
- 默认账号: admin 密码: 123456(加密方式：BCrypt)

## 接口列表

### 认证接口

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/auth/login | POST | 用户登录 |


### 设备管理（三层架构）

设备管理采用**设备 → 寄存器组 → 数据点**三层嵌套结构：

#### 第一层：设备管理

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/device | GET | 获取设备列表（分页） |
| /api/device | POST | 创建设备 |
| /api/device/{uuid} | GET | 获取设备详情 |
| /api/device/{uuid}/update | POST | 更新设备 |
| /api/device/{uuid}/delete | POST | 删除设备（级联删除寄存器组和数据点） |


#### 第二层：寄存器组管理

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/device/{deviceUuid}/register | GET | 获取寄存器组列表 |
| /api/device/{deviceUuid}/register | POST | 创建寄存器组 |
| /api/device/{deviceUuid}/register/{registerUuid}/update | POST | 更新寄存器组 |
| /api/device/{deviceUuid}/register/{registerUuid}/delete | POST | 删除寄存器组（级联删除数据点） |

#### 第三层：数据点管理

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/device/{deviceUuid}/register/{registerUuid}/datapoint | GET | 获取数据点列表 |
| /api/device/{deviceUuid}/register/{registerUuid}/datapoint | POST | 创建数据点 |
| /api/device/{deviceUuid}/register/{registerUuid}/datapoint/{datapointUuid}/update | POST | 更新数据点 |
| /api/device/{deviceUuid}/register/{registerUuid}/datapoint/{datapointUuid}/delete | POST | 删除数据点 |


### WebSocket

| 地址 | 说明 |
|------|------|
| ws://localhost:8080/ws | WebSocket 连接地址 |

### 规则引擎

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/rules | GET | 获取规则列表 |
| /api/rules | POST | 创建规则 |
| /api/rules/{uuid} | GET | 获取规则详情 |
| /api/rules/{uuid} | PUT | 更新规则 |
| /api/rules/{uuid} | DELETE | 删除规则 |
| /api/rules/{uuid}/execute | POST | 执行规则 |

### 全局变量

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/global-variables | GET | 获取全局变量列表 |
| /api/global-variables | POST | 创建全局变量 |
| /api/global-variables/{uuid} | PUT | 更新全局变量 |
| /api/global-variables/{uuid} | DELETE | 删除全局变量 |

### Modbus TCP

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/modbus/read | POST | 读取寄存器 |
| /api/modbus/write | POST | 写入寄存器 |
| /api/modbus/test | POST | 测试连接 |

## 数据库设计

### 用户表 (user)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | INTEGER | 主键 |
| uuid | VARCHAR(36) | 唯一标识 |
| username | VARCHAR(50) | 用户名 |
| password | VARCHAR(100) | 密码(加密) |
| nickname | VARCHAR(50) | 昵称 |
| create_time | DATETIME | 创建时间 |

### 设备表 (device)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | INTEGER | 主键 |
| uuid | VARCHAR(36) | 唯一标识 |
| name | VARCHAR(100) | 设备名称 |
| protocol | VARCHAR(20) | 协议类型(modbus_tcp/modbus_rtu/opc/mqtt) |
| host | VARCHAR(50) | 主机地址/IP |
| port | INTEGER | 端口号 |
| slave_id | INTEGER | 从机ID（Modbus从站地址） |
| status | INTEGER | 状态(0离线/1在线) |
| description | VARCHAR(500) | 设备描述 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

### 寄存器组表 (register_group)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | INTEGER | 主键 |
| uuid | VARCHAR(36) | 唯一标识 |
| device_uuid | VARCHAR(36) | 所属设备UUID |
| mb_reg_idx | INTEGER | Modbus寄存器起始地址 |
| mb_reg_num | INTEGER | 寄存器数量 |
| mb_reg_type | VARCHAR(20) | 寄存器类型(HOLDING_REGISTER/INPUT_REGISTER/COIL_STATUS/DISCRETE_INPUT) |
| create_time | DATETIME | 创建时间 |

### 数据点表 (data_point)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | INTEGER | 主键 |
| uuid | VARCHAR(36) | 唯一标识 |
| register_group_uuid | VARCHAR(36) | 所属寄存器组UUID |
| name | VARCHAR(100) | 数据点名称 |
| type | VARCHAR(20) | 数据类型(boolean/int16/uint16/int32/uint32/float32/float64) |
| reg_idx | INTEGER | 寄存器地址 |
| bit_start | INTEGER | 位起始位置(默认0) |
| bit_length | INTEGER | 位长度(默认0，0表示整个寄存器) |
| create_time | DATETIME | 创建时间 |

### 规则表 (rule)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | INTEGER | 主键 |
| uuid | VARCHAR(36) | 唯一标识 |
| name | VARCHAR(100) | 规则名称 |
| description | TEXT | 规则描述 |
| status | INTEGER | 状态(0禁用/1启用) |
| create_time | DATETIME | 创建时间 |

### 规则节点表 (rule_node)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | INTEGER | 主键 |
| uuid | VARCHAR(36) | 唯一标识 |
| rule_uuid | VARCHAR(36) | 所属规则 |
| node_type | VARCHAR(20) | 节点类型 |
| node_name | VARCHAR(100) | 节点名称 |
| pos_x | INTEGER | X坐标 |
| pos_y | INTEGER | Y坐标 |
| config | TEXT | 配置信息(JSON) |

### 规则边表 (rule_edge)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | INTEGER | 主键 |
| uuid | VARCHAR(36) | 唯一标识 |
| rule_uuid | VARCHAR(36) | 所属规则 |
| source_node_uuid | VARCHAR(36) | 源节点 |
| target_node_uuid | VARCHAR(36) | 目标节点 |
| source_port | VARCHAR(20) | 源端口(true/false) |
| target_port | VARCHAR(20) | 目标端口 |

### 全局变量表 (global_variable)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | INTEGER | 主键 |
| uuid | VARCHAR(36) | 唯一标识 |
| variable_name | VARCHAR(50) | 变量名 |
| variable_value | VARCHAR(500) | 变量值 |
| update_time | DATETIME | 更新时间 |

## JAR 包构建流程

### 1. 清理并构建

```bash
.\gradlew.bat clean bootJar
```

### 2. 输出位置

构建完成后，JAR 文件位于：
```
build/libs/hengtai.jar
```

### 3. 运行 JAR 包

```bash
java -jar build/libs/hengtai.jar
```

### 4. 生产环境配置

打包前修改 `application.properties`：

```properties
# 关闭热部署
spring.devtools.restart.enabled=false

# 恢复 Token 有效期为 30 天
jwt.expiration=2592000000
# 注释掉测试配置
# jwt.expiration=60000
```

### 5. 数据库表结构变更处理

当数据库表结构发生变更（如字段增删）时，需要删除旧的数据库文件，让系统重新创建：

```bash
# 停止应用后，删除数据库文件
del hengtai.db

# 重新启动应用
.\gradlew.bat bootRun
```

## 项目结构

```
src/main/
├── java/com/example/hengtai/
│   ├── controller/    # 控制器层
│   ├── service/       # 业务逻辑层
│   ├── mapper/        # 数据访问层
│   ├── entity/        # 实体类
│   ├── dto/           # 数据传输对象
│   ├── security/      # 安全配置
│   └── config/        # 配置类
├── resources/
│   ├── static/        # 静态资源(前端页面)
│   ├── mapper/        # MyBatis XML
│   └── db/schema.sql  # 数据库脚本
└── test/              # 测试代码
```
