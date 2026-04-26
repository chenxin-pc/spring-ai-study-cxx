---
id: best-practices
title: 最佳实践
description: 包含分层架构、依赖注入、异常处理、日志记录、测试覆盖、配置分离等最佳实践
path: .trae/rules/best-practices.md
topics:
  - architecture
  - dependency-injection
  - exception-handling
  - logging
  - testing
  - configuration
priority: 1
---

# 最佳实践

## 1. 分层架构

### 1.1 分层职责

| 层级       | 职责说明                           | 实现要点                               |
|-----------|----------------------------------|--------------------------------------|
| Controller | 参数校验、响应封装、请求转发         | - 使用 `@Validated` 进行参数校验<br>- 统一返回格式<br>- 避免业务逻辑 |
| Service   | 业务逻辑处理、事务管理              | - 接口与实现分离<br>- 使用 `@Transactional` 管理事务<br>- 业务异常处理 |
| Manager   | 复杂业务协调、跨服务调用            | - 协调多个服务的调用<br>- 处理复杂业务流程 |
| Repository | 数据访问、数据库操作               | - 使用 MyBatis-Plus 或 JPA<br>- 避免直接拼接 SQL |
| Entity    | 数据库实体映射                     | - 使用 `@TableName` 指定表名<br>- 使用 `@TableLogic` 实现逻辑删除 |
| DTO       | 数据传输对象（请求/响应）           | - 按需定义字段<br>- 避免使用实体类直接传输 |
| VO        | 视图对象（前端展示）                | - 仅包含前端需要的字段<br>- 格式化展示数据 |

### 1.2 分层调用规范

- **严格遵循**：Controller → Service → Manager → Repository 分层调用
- **禁止跨层**：Controller 不直接调用 Repository
- **依赖注入**：使用构造函数注入或 `@Autowired`
- **接口隔离**：通过接口进行依赖，而非具体实现

## 2. 依赖注入

### 2.1 注入方式

- **构造函数注入**（推荐）：
  ```java
  @Service
  public class UserServiceImpl implements UserService {
      
      private final UserRepository userRepository;
      private final RedisTemplate redisTemplate;
      
      public UserServiceImpl(UserRepository userRepository, RedisTemplate redisTemplate) {
          this.userRepository = userRepository;
          this.redisTemplate = redisTemplate;
      }
      
      // 业务方法
  }
  ```

- **字段注入**：
  ```java
  @Service
  public class UserServiceImpl implements UserService {
      
      @Autowired
      private UserRepository userRepository;
      
      @Autowired
      private RedisTemplate redisTemplate;
      
      // 业务方法
  }
  ```

### 2.2 依赖管理

- **单一职责**：每个类只依赖必要的组件
- **接口依赖**：依赖接口而非具体实现
- **避免循环依赖**：通过重构代码结构解决循环依赖
- **使用 @Qualifier**：当存在多个实现时指定具体实现

## 3. 异常处理

### 3.1 异常类型

- **业务异常**：`BusinessException`，用于业务逻辑错误
- **系统异常**：`SystemException`，用于系统级错误
- **参数异常**：`IllegalArgumentException`，用于参数验证错误
- **运行时异常**：`RuntimeException`，用于运行时错误

### 3.2 异常处理策略

- **统一异常处理**：使用 `@RestControllerAdvice` 统一处理异常
- **异常转换**：将底层异常转换为业务异常
- **异常日志**：记录异常信息，便于排查
- **异常传递**：业务异常向上传递，系统异常统一处理

### 3.3 实现示例

```java
// 自定义业务异常
public class BusinessException extends RuntimeException {
    private int code;
    private String message;
    
    // 构造方法
}

// 统一异常处理器
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(BusinessException.class)
    public Result<?> handleBusinessException(BusinessException e) {
        return Result.error(e.getCode(), e.getMessage());
    }
    
    @ExceptionHandler(Exception.class)
    public Result<?> handleException(Exception e) {
        log.error("系统异常", e);
        return Result.error(500, "系统内部错误");
    }
}
```

## 4. 日志记录

### 4.1 日志框架

- **推荐使用**：SLF4J + Logback
- **避免使用**：`System.out.println`、`e.printStackTrace()`

### 4.2 日志级别

| 级别     | 用途                           | 示例                                     |
|---------|--------------------------------|------------------------------------------|
| `trace` | 详细的调试信息                   | 方法参数、返回值                           |
| `debug` | 调试信息                       | 业务流程、关键步骤                         |
| `info`  | 普通信息                       | 操作成功、系统启动信息                     |
| `warn`  | 警告信息                       | 潜在问题、需要关注的情况                   |
| `error` | 错误信息                       | 异常、失败操作                           |

### 4.3 日志使用规范

- **日志声明**：
  ```java
  private static final Logger log = LoggerFactory.getLogger(UserController.class);
  ```

- **日志记录**：
  ```java
  // 记录方法调用
  log.debug("调用 getUserById 方法，userId: {}", userId);
  
  // 记录操作结果
  log.info("用户登录成功，userId: {}", userId);
  
  // 记录警告
  log.warn("用户密码错误，userId: {}", userId);
  
  // 记录错误
  log.error("用户登录失败", e);
  ```

- **日志内容**：
  - 包含关键信息（如用户ID、操作类型）
  - 避免记录敏感信息（如密码、token）
  - 使用占位符 `{}` 而非字符串拼接

## 5. 测试覆盖

### 5.1 测试类型

- **单元测试**：测试单个类或方法
- **集成测试**：测试多个组件的交互
- **端到端测试**：测试完整的业务流程

### 5.2 测试框架

- **Junit 5**：测试框架
- **Mockito**：模拟对象
- **Spring Test**：Spring 集成测试

### 5.3 测试覆盖要求

- **核心业务**：核心业务逻辑测试覆盖率 ≥ 80%
- **关键路径**：关键业务流程测试覆盖率 ≥ 90%
- **异常场景**：异常处理测试覆盖率 ≥ 100%

### 5.4 测试示例

```java
@SpringBootTest
class UserServiceTest {
    
    @MockBean
    private UserRepository userRepository;
    
    @Autowired
    private UserService userService;
    
    @Test
    void testGetUserById() {
        // 模拟数据
        User user = new User();
        user.setId(1L);
        user.setUserName("test");
        
        // 模拟行为
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        
        // 测试方法
        User result = userService.getUserById(1L);
        
        // 验证结果
        assertNotNull(result);
        assertEquals("test", result.getUserName());
    }
    
    @Test
    void testGetUserByIdNotFound() {
        // 模拟行为
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        
        // 测试异常
        assertThrows(BusinessException.class, () -> {
            userService.getUserById(1L);
        });
    }
}
```

## 6. 配置分离

### 6.1 环境分离

- **开发环境**：`application-dev.yml`
- **测试环境**：`application-test.yml`
- **生产环境**：`application-prod.yml`

### 6.2 敏感信息管理

- **环境变量**：使用 `${VARIABLE_NAME}` 引用环境变量
- **配置中心**：使用 Spring Cloud Config 或 Nacos 管理配置
- **密钥管理**：使用 AWS Secrets Manager 或 HashiCorp Vault 管理密钥

### 6.3 配置加载顺序

1. 命令行参数
2. 环境变量
3. `application-{profile}.yml`
4. `application.yml`
5. 嵌入式配置

## 7. 性能优化

### 7.1 数据库优化

- **索引优化**：为常用查询字段创建索引
- **SQL 优化**：避免 `SELECT *`，只查询必要字段
- **批量操作**：使用批量插入、更新
- **缓存**：使用 Redis 缓存热点数据

### 7.2 代码优化

- **对象池**：使用对象池减少对象创建
- **集合选择**：根据使用场景选择合适的集合
- **算法优化**：选择时间复杂度低的算法
- **并发控制**：合理使用锁和并发工具

### 7.3 JVM 优化

- **内存配置**：根据应用需求配置 JVM 内存
- **垃圾收集**：选择合适的垃圾收集器
- **监控**：使用 JVM 监控工具监控性能

## 8. 安全性

### 8.1 输入验证

- **参数校验**：使用 `@Validated` 和 `@Valid` 进行参数校验
- **XSS 防护**：对用户输入进行转义
- **SQL 注入防护**：使用参数化查询
- **CSRF 防护**：使用 CSRF token

### 8.2 认证授权

- **认证**：使用 JWT 或 OAuth2 进行认证
- **授权**：使用 Spring Security 进行授权
- **权限控制**：基于角色的权限控制

### 8.3 敏感信息保护

- **密码加密**：使用 BCrypt 加密密码
- **数据脱敏**：对敏感数据进行脱敏处理
- **日志脱敏**：避免在日志中记录敏感信息

## 9. 代码重构

### 9.1 重构时机

- **代码异味**：发现代码异味时
- **业务变更**：业务逻辑变更时
- **性能问题**：发现性能问题时
- **技术债务**：积累较多技术债务时

### 9.2 重构原则

- **小步重构**：每次只修改一个功能
- **测试覆盖**：确保重构后测试通过
- **代码审查**：重构后进行代码审查
- **版本控制**：使用版本控制管理重构

### 9.3 常见重构技巧

- **提取方法**：将复杂代码提取为方法
- **提取类**：将相关功能提取为类
- **提取接口**：为实现类提取接口
- **重命名**：使用更清晰的命名
- **简化条件**：简化复杂的条件表达式

## 10. 开发工具使用

### 10.1 IDE 配置

- **代码风格**：配置 IDE 代码风格与团队规范一致
- **插件**：安装 Checkstyle、SonarLint 等插件
- **快捷键**：熟悉并使用 IDE 快捷键

### 10.2 构建工具

- **Maven**：使用 Maven 管理依赖和构建
- **Gradle**：使用 Gradle 管理依赖和构建
- **CI/CD**：集成 CI/CD 流程

### 10.3 版本控制

- **Git**：使用 Git 进行版本控制
- **分支管理**：遵循分支管理规范
- **提交规范**：使用标准化的提交信息

## 11. 文档管理

### 11.1 代码文档

- **Javadoc**：为公共方法添加 Javadoc 注释
- **README**：每个模块添加 README.md 文件
- **API 文档**：使用 Swagger 生成 API 文档

### 11.2 项目文档

- **架构文档**：记录系统架构设计
- **部署文档**：记录部署步骤和配置
- **开发文档**：记录开发流程和规范

## 12. 团队协作

### 12.1 沟通机制

- **每日站会**：同步开发进度和问题
- **代码审查**：定期进行代码审查
- **技术分享**：定期进行技术分享
- **问题跟踪**：使用 Jira 或 Trello 跟踪问题

### 12.2 代码规范

- **统一规范**：团队使用统一的代码规范
- **代码审查**：通过代码审查确保规范执行
- **自动化检查**：使用工具自动检查代码规范

### 12.3 知识共享

- **文档共享**：使用 Confluence 或 GitBook 共享文档
- **代码共享**：使用 GitHub 或 GitLab 共享代码
- **经验分享**：定期分享开发经验和最佳实践