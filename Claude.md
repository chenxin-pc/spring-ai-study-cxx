# Java Backend Architecture Rules

## 🏗️ 技术栈与架构
- **核心框架**: Spring Boot 3.x, Java 17+
- **持久层**: MyBatis-Plus (使用 LambdaQueryWrapper，禁止 XML 拼接 SQL)
- **工具库**: Lombok, Hutool, Guava
- **架构模式**: 严格分层 (Controller -> Service -> Manager -> Repository)

## 🛠️ 编码规范 (Coding Standards)

### 1. 命名与风格
- **类名**: `UpperCamelCase` (DO: `UserEntity`, DTO: `UserQueryReq`)
- **方法/变量**: `lowerCamelCase`
- **常量**: `UPPER_CASE_UNDERSCORE`
- **包命名**: `com.example.module.submodule`
- **注释**: 必须使用中文。公共方法必须有 Javadoc (`@param`, `@return`).

### 2. 控制器 (Controller)
- 仅负责参数校验 (`@Validated`) 和 响应封装。
- 禁止在 Controller 中编写复杂业务逻辑。
- 统一返回格式: `Result<T>` (包含 code, message, data).

### 3. 服务层 (Service)
- 接口与实现分离 (`UserService` / `UserServiceImpl`).
- 事务控制: `@Transactional` 仅加在 Service 实现类的方法上。
- 异常处理: 业务异常抛出 `BusinessException`, 禁止捕获后吞掉。

### 4. 数据层 (Repository/Entity)
- 实体类使用 `@TableName` 明确指定表名。
- 禁止使用 `select *`，必须明确指定查询字段。
- 逻辑删除使用 `@TableLogic`。

## 🚀 开发工作流
- **依赖管理**: 修改 `pom.xml` 后，必须运行 `mvn clean install` 验证。
- **测试**: 核心业务逻辑必须编写 JUnit 5 + Mockito 测试用例。
- **日志**: 禁止使用 `System.out.println`，必须使用 `log.info()` 或 `log.error()`.