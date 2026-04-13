# 用户登录注册系统

## 项目背景

这是一个用户登录注册系统，该系统需要支持用户注册、登录、密码重置等核心功能，并具备基本的安全防护能力。

## 功能需求

### 1. 用户注册功能
- 用户名：长度4-20个字符，仅允许字母、数字、下划线
- 邮箱：必须符合标准邮箱格式，且全局唯一
- 密码：长度8-32个字符，必须包含大小写字母、数字和特殊字符（!@#$%^&*）
- 注册成功后发送确认邮件（模拟即可，打印日志）

### 2. 用户登录功能
- 支持用户名或邮箱登录
- 登录成功返回 JWT Token，有效期2小时
- 支持记住我功能，勾选后 Token 有效期延长至7天
- 密码连续错误5次后锁定账户30分钟

## 约束类型

### 技术栈或依赖约束
- 必须使用 Spring Boot 2.7.x 或以上版本
- 必须使用 Spring Security 进行认证授权
- 必须使用 JWT 进行 Token 生成和验证
- 必须使用 MySQL 作为数据库
- 禁止使用任何模板引擎，仅提供 RESTful API

## 技术栈要求

Java JDK 17 + Spring Boot 2.7.x

## API 接口

| 接口 | 方法 | 描述 |
|------|------|------|
| `/api/auth/register` | POST | 用户注册 |
| `/api/auth/login` | POST | 用户登录 |

## 使用说明

1. 创建数据库：执行 `schema.sql` 或让 JPA 自动创建表
2. 修改 `application.yml` 中的数据库连接信息
3. 启动应用：`mvn spring-boot:run`

## 测试示例

```bash
# 注册
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","email":"test@example.com","password":"Test@123456"}'

# 登录
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"usernameOrEmail":"testuser","password":"Test@123456","rememberMe":false}'
```
