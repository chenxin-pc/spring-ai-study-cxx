---
name: "java-code-review"
description: "Reviews Java code for best practices, bugs, performance issues, and security vulnerabilities. Invoke when user asks for code review, before merging changes, or when seeking improvement suggestions for Java code."
---

# Java Code Reviewer

## 1. 技能概述

Java Code Reviewer 是一个专门用于审查 Java 代码的技能，帮助开发者识别代码中的问题并提供改进建议。它可以检查代码质量、最佳实践、性能问题、安全漏洞等多个方面，确保代码符合项目规范和行业标准。

## 2. 何时调用

- 当用户请求对 Java 代码进行审查时
- 在代码合并前进行质量检查
- 当用户寻求 Java 代码改进建议时
- 当需要验证代码是否符合项目规范时

## 3. 审查范围

### 3.1 代码质量
- 命名规范：类名、方法名、变量名是否符合规范
- 代码风格：缩进、空行、括号使用是否一致
- 注释规范：是否有足够的注释，注释是否清晰
- 代码结构：类和方法的大小是否合理，职责是否单一

### 3.2 最佳实践
- 异常处理：是否正确处理异常，避免捕获后吞掉
- 日志记录：是否使用 SLF4J，日志级别是否合理
- 依赖注入：是否使用构造函数注入或 @Autowired
- 设计模式：是否合理使用设计模式

### 3.3 性能优化
- 集合使用：是否选择了合适的集合类型
- 数据库操作：是否优化了 SQL 查询，避免 N+1 问题
- 内存使用：是否存在内存泄露风险
- 并发处理：是否正确处理并发场景

### 3.4 安全问题
- SQL 注入：是否使用参数化查询
- XSS 攻击：是否对输入进行了验证和转义
- 敏感信息：是否避免在代码中硬编码敏感信息
- 权限控制：是否正确实现了权限检查

### 3.5 架构规范
- 分层架构：是否遵循 Controller → Service → Repository 分层
- 依赖管理：是否存在循环依赖
- 接口设计：是否合理设计了接口
- 模块划分：是否合理划分了模块

## 4. 使用方法

### 4.1 基本用法

1. 提供需要审查的 Java 代码
2. 选择审查的重点领域（可选）
3. 接收审查结果和改进建议

### 4.2 示例输入

```java
// 待审查的 Java 代码
public class UserController {
    private UserService userService;
    
    public UserController(UserService userService) {
        this.userService = userService;
    }
    
    public User getUserById(int id) {
        try {
            return userService.getUserById(id);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            return null;
        }
    }
}
```

### 4.3 示例输出

```
# Java Code Review Result

## 问题发现

1. **异常处理问题**：
   - 捕获了通用的 Exception，建议捕获更具体的异常类型
   - 使用了 System.out.println 记录错误，应该使用日志框架
   - 捕获异常后返回 null，可能导致调用方出现空指针异常

2. **代码风格**：
   - 缺少类注释和方法注释
   - 方法参数 id 应该使用包装类型 Integer 而不是 int

## 改进建议

1. **异常处理改进**：
   ```java
   import org.slf4j.Logger;
   import org.slf4j.LoggerFactory;
   
   public class UserController {
       private static final Logger log = LoggerFactory.getLogger(UserController.class);
       private final UserService userService;
       
       public UserController(UserService userService) {
           this.userService = userService;
       }
       
       /**
        * 根据 ID 获取用户信息
        * 
        * @param id 用户 ID
        * @return 用户信息
        * @throws BusinessException 如果用户不存在
        */
       public User getUserById(Integer id) throws BusinessException {
           try {
               return userService.getUserById(id);
           } catch (BusinessException e) {
               log.error("获取用户失败, id: {}", id, e);
               throw e;
           }
       }
   }
   ```

2. **最佳实践**：
   - 使用 final 修饰成员变量
   - 添加详细的 Javadoc 注释
   - 使用日志框架替代 System.out
   - 向上传递业务异常，而不是捕获后返回 null
```

## 5. 审查流程

1. **代码分析**：分析代码结构、命名、风格等基本要素
2. **问题识别**：识别潜在的 bug、性能问题、安全漏洞等
3. **标准对照**：对照项目规范和行业标准进行检查
4. **建议生成**：根据发现的问题生成具体的改进建议
5. **示例提供**：提供改进后的代码示例

## 6. 注意事项

- 审查结果基于静态分析，可能无法发现所有运行时问题
- 建议结合实际业务场景进行代码审查
- 审查结果应作为参考，最终决策权在开发者手中
- 定期进行代码审查可以帮助团队提高代码质量

## 7. 集成建议

- 与 CI/CD 流程集成，在代码提交时自动进行审查
- 与 IDE 插件集成，在开发过程中实时提供审查建议
- 建立代码审查 checklist，确保审查过程的一致性
- 定期组织团队代码审查会议，分享审查经验

## 8. 常见问题

### 8.1 审查速度
- **问题**：大型代码库审查速度较慢
- **解决方案**：分模块进行审查，优先审查核心模块

### 8.2 误报
- **问题**：可能会产生一些误报
- **解决方案**：结合实际业务场景判断，忽略不相关的建议

### 8.3 覆盖范围
- **问题**：无法覆盖所有可能的问题
- **解决方案**：结合单元测试和集成测试，全面评估代码质量

## 9. 总结

Java Code Reviewer 技能可以帮助开发者提高代码质量，识别潜在问题，确保代码符合最佳实践。通过定期的代码审查，可以减少 bug 的产生，提高代码的可维护性和安全性，从而提升整个项目的质量。