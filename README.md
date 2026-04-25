# 聚创汇 - 资源下载管理系统

## 项目简介
这是一个资源下载管理系统，包含前端用户端和后端管理端。用户可以通过手机号验证码登录，浏览和下载资源（需开通会员）。管理员可以通过后台管理资源、分类、用户和系统配置。

## 技术栈
- **后端框架**: Spring Boot 2.7.18
- **ORM框架**: MyBatis-Plus 3.5.3.1
- **数据库**: MySQL 8.0
- **缓存**: Redis
- **认证**: JWT
- **工具类**: Hutool 5.8.20
- **构建工具**: Maven

## 项目结构
```
after-project/
├── sql/                          # 数据库脚本
│   └── init.sql                 # 初始化SQL
├── src/
│   └── main/
│       ├── java/com/juchuanghui/
│       │   ├── ResourcePlatformApplication.java  # 启动类
│       │   ├── common/          # 公共类
│       │   │   ├── Result.java  # 统一返回结果
│       │   │   ├── PageResult.java  # 分页结果
│       │   │   ├── BusinessException.java  # 业务异常
│       │   │   └── GlobalExceptionHandler.java  # 全局异常处理
│       │   ├── config/          # 配置类
│       │   │   ├── MyBatisPlusConfig.java  # MyBatis-Plus配置
│       │   │   ├── WebConfig.java  # Web配置（跨域、静态资源）
│       │   │   └── InterceptorConfig.java  # 拦截器配置
│       │   ├── controller/      # 用户端控制器
│       │   │   ├── UserController.java  # 用户控制器
│       │   │   ├── ResourceController.java  # 资源控制器
│       │   │   ├── ResourceCategoryController.java  # 分类控制器
│       │   │   ├── SystemConfigController.java  # 系统配置控制器
│       │   │   ├── AdminController.java  # 管理员控制器
│       │   │   └── FileUploadController.java  # 文件上传控制器
│       │   ├── controller/admin/  # 管理端控制器
│       │   │   ├── AdminResourceController.java  # 资源管理
│       │   │   ├── AdminResourceCategoryController.java  # 分类管理
│       │   │   ├── AdminUserController.java  # 用户管理
│       │   │   └── AdminSystemConfigController.java  # 系统配置管理
│       │   ├── entity/          # 实体类
│       │   │   ├── UserEntity.java  # 用户实体
│       │   │   ├── AdminEntity.java  # 管理员实体
│       │   │   ├── ResourceEntity.java  # 资源实体
│       │   │   ├── ResourceCategoryEntity.java  # 资源分类实体
│       │   │   └── SystemConfigEntity.java  # 系统配置实体
│       │   ├── interceptor/     # 拦截器
│       │   │   ├── UserLoginInterceptor.java  # 用户登录拦截器
│       │   │   └── AdminLoginInterceptor.java  # 管理员登录拦截器
│       │   ├── mapper/          # Mapper接口
│       │   │   ├── UserMapper.java
│       │   │   ├── AdminMapper.java
│       │   │   ├── ResourceMapper.java
│       │   │   ├── ResourceCategoryMapper.java
│       │   │   └── SystemConfigMapper.java
│       │   ├── service/         # Service接口
│       │   │   ├── UserService.java
│       │   │   ├── AdminService.java
│       │   │   ├── ResourceService.java
│       │   │   ├── ResourceCategoryService.java
│       │   │   └── SystemConfigService.java
│       │   ├── service/impl/    # Service实现类
│       │   └── util/            # 工具类
│       │       └── JwtUtil.java  # JWT工具类
│       └── resources/
│           └── application.yml  # 配置文件
└── pom.xml                      # Maven配置
```

## 数据库设计

### 用户表 (user)
- id: 主键ID
- phone: 手机号
- wechat_no: 微信号
- user_type: 用户类型（0-注册用户，1-付费会员）
- status: 用户状态（0-禁用，1-正常）
- register_time: 注册时间
- create_time: 创建时间
- update_time: 更新时间

### 管理员表 (admin)
- id: 主键ID
- username: 账号
- password: 密码（BCrypt加密）
- name: 姓名
- status: 状态（0-禁用，1-启用）
- create_time: 创建时间
- update_time: 更新时间

### 资源分类表 (resource_category)
- id: 主键ID
- category_name: 分类名称
- sort: 排序
- status: 状态（0-禁用，1-启用）
- create_time: 创建时间
- update_time: 更新时间

### 资源表 (resource)
- id: 主键ID
- title: 资源标题
- category_id: 分类ID
- main_image: 资源主图
- description: 资源描述
- download_url: 下载地址
- show_time: 展示时间
- status: 上架状态（0-下架，1-上架）
- create_time: 创建时间
- update_time: 更新时间

### 系统配置表 (system_config)
- id: 主键ID
- config_key: 配置键
- config_value: 配置值
- config_desc: 配置描述
- create_time: 创建时间
- update_time: 更新时间

## 快速开始

### 1. 环境要求
- JDK 1.8+
- Maven 3.6+
- MySQL 8.0+
- Redis

### 2. 创建数据库
```sql
CREATE DATABASE resource_platform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 3. 导入数据库脚本
执行 `sql/init.sql` 文件，创建表结构和初始数据。

### 4. 修改配置
修改 `src/main/resources/application.yml` 文件中的数据库连接信息和Redis配置：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/resource_platform
    username: your_username
    password: your_password
  
  redis:
    host: localhost
    port: 6379
    password: your_redis_password
```

### 5. 启动项目
```bash
mvn clean install
mvn spring-boot:run
```

或者直接运行 `ResourcePlatformApplication` 类。

### 6. 访问接口
- 项目启动后，访问：http://localhost:8080

## API接口文档

### 用户端接口（/api）

#### 用户相关
- POST `/api/user/sendCode` - 发送验证码
  - 参数：phone（手机号）
- POST `/api/user/login` - 用户登录
  - 参数：phone（手机号），code（验证码）
- GET `/api/user/info` - 获取用户信息（需登录）
  - 请求头：Authorization: {token}

#### 资源相关
- GET `/api/resource/list` - 获取资源列表
  - 参数：pageNum, pageSize, categoryId, keyword
- GET `/api/resource/detail/{id}` - 获取资源详情

#### 分类相关
- GET `/api/category/list` - 获取分类列表

#### 系统配置
- GET `/api/system/config` - 获取系统配置

#### 文件上传
- POST `/api/upload/image` - 上传图片
- POST `/api/upload/resource` - 上传资源文件

### 管理端接口（/api/admin）

#### 管理员相关
- POST `/api/admin/login` - 管理员登录
  - 参数：username（账号），password（密码）

#### 资源管理
- GET `/api/admin/resource/page` - 获取资源分页列表
- POST `/api/admin/resource/add` - 新增资源
- PUT `/api/admin/resource/update` - 更新资源
- DELETE `/api/admin/resource/delete/{id}` - 删除资源
- GET `/api/admin/resource/detail/{id}` - 获取资源详情
- PUT `/api/admin/resource/updateStatus` - 更新资源状态

#### 分类管理
- GET `/api/admin/category/page` - 获取分类分页列表
- POST `/api/admin/category/add` - 新增分类
- PUT `/api/admin/category/update` - 更新分类
- DELETE `/api/admin/category/delete/{id}` - 删除分类
- PUT `/api/admin/category/updateName` - 更新分类名称

#### 用户管理
- GET `/api/admin/user/page` - 获取用户分页列表
- PUT `/api/admin/user/update` - 更新用户信息
- PUT `/api/admin/user/activateMember` - 开通会员

#### 系统配置管理
- GET `/api/admin/system/config` - 获取系统配置
- PUT `/api/admin/system/update` - 更新系统配置

## 默认账号

### 管理员账号
- 账号：admin
- 密码：admin123

## 业务流程

### 用户端流程
1. 用户访问首页，浏览资源列表
2. 用户点击资源查看详情
3. 未登录用户：提示登录
4. 已登录非会员：提示开通会员
5. 已登录会员：可立即下载资源

### 管理端流程
1. 管理员登录后台
2. 管理资源：新增、编辑、删除、上下架
3. 管理分类：新增、编辑、删除分类
4. 管理用户：查看用户列表、开通会员
5. 系统设置：配置会员价格、付款方式、联系方式等

## 注意事项
1. 首次启动需要确保MySQL和Redis服务已启动
2. 文件上传路径可在 `application.yml` 中配置
3. JWT token有效期为7天，可在配置中修改
4. 验证码默认保存在Redis中，实际项目需要接入短信服务

## 后续优化建议
1. 接入真实的短信服务（如阿里云短信、腾讯云短信）
2. 接入支付系统（微信支付、支付宝）
3. 添加操作日志记录
4. 添加权限管理系统
5. 添加数据统计和分析功能
6. 优化文件上传，支持断点续传
7. 添加资源审核机制
8. 添加用户反馈功能
