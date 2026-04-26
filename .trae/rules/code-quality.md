---
id: code-quality
title: 代码质量规范
description: 包含代码风格、注释规范、代码质量要求和代码检查工具的详细规范
path: .trae/rules/code-quality.md
topics:
  - code-style
  - comments
  - quality
  - tools
priority: 2
---

# 代码质量规范

## 1. 代码风格

### 1.1 基本风格

- **缩进**：使用 4 个空格进行缩进，避免使用制表符
- **行宽**：每行代码长度不超过 120 个字符
- **空行**：
  - 类的成员变量之间空一行
  - 方法之间空一行
  - 逻辑块之间空一行
- **空格**：
  - 操作符两侧添加空格（如 `a = b + c`）
  - 逗号后添加空格（如 `method(a, b, c)`）
  - 花括号前后添加空格（如 `if (condition) {`）

### 1.2 代码结构

- **类结构**：
  1. 静态常量
  2. 成员变量
  3. 构造方法
  4. 静态方法
  5. 实例方法
  6. 内部类

- **方法结构**：
  1. 方法注释
  2. 方法签名
  3. 异常检查
  4. 业务逻辑
  5. 返回结果

### 1.3 控制流

- **if-else**：
  ```java
  if (condition) {
      // 代码块
  } else if (anotherCondition) {
      // 代码块
  } else {
      // 代码块
  }
  ```

- **for 循环**：
  ```java
  for (int i = 0; i < list.size(); i++) {
      // 代码块
  }
  ```

- **foreach 循环**：
  ```java
  for (User user : userList) {
      // 代码块
  }
  ```

- **try-catch**：
  ```java
  try {
      // 可能抛出异常的代码
  } catch (Exception e) {
      // 异常处理
  } finally {
      // 清理资源
  }
  ```

## 2. 注释规范

### 2.1 类注释

- **格式**：使用 Javadoc 注释
- **内容**：
  - 类的用途和功能
  - 作者信息（可选）
  - 创建日期（可选）
  - 版本信息（可选）

- **示例**：
  ```java
  /**
   * 用户控制器
   * 处理用户相关的 HTTP 请求
   * 
   * @author cxx
   * @since 1.0.0
   */
  @RestController
  @RequestMapping("/api/users")
  public class UserController {
      // 代码
  }
  ```

### 2.2 方法注释

- **格式**：使用 Javadoc 注释
- **内容**：
  - 方法的功能描述
  - `@param`：参数说明
  - `@return`：返回值说明
  - `@throws`：异常说明

- **示例**：
  ```java
  /**
   * 根据 ID 获取用户信息
   * 
   * @param id 用户 ID
   * @return 用户信息
   * @throws BusinessException 如果用户不存在
   */
  public User getUserById(Long id) throws BusinessException {
      // 代码
  }
  ```

### 2.3 字段注释

- **格式**：使用单行注释
- **内容**：字段的用途和含义

- **示例**：
  ```java
  /**
   * 用户名
   */
  private String userName;
  
  /**
   * 年龄
   */
  private Integer age;
  ```

### 2.4 关键逻辑注释

- **格式**：使用单行注释或多行注释
- **内容**：复杂业务逻辑的说明、算法思路等

- **示例**：
  ```java
  // 计算用户积分：基础积分 + 等级加成 + 活动加成
  int points = basePoints + (level * 10) + activityBonus;
  
  /*
   * 排序算法说明：
   * 1. 首先按创建时间降序排序
   * 2. 然后按优先级升序排序
   * 3. 最后按 ID 升序排序
   */
  list.sort((a, b) -> {
      int compare = b.getCreateTime().compareTo(a.getCreateTime());
      if (compare == 0) {
          compare = a.getPriority() - b.getPriority();
          if (compare == 0) {
              compare = (int) (a.getId() - b.getId());
          }
      }
      return compare;
  });
  ```

## 3. 代码质量要求

### 3.1 可读性

- **命名清晰**：变量、方法、类名应清晰表达其含义
- **逻辑清晰**：代码结构合理，逻辑流程清晰
- **注释充分**：关键代码有适当的注释说明
- **避免嵌套过深**：控制流嵌套不超过 3 层

### 3.2 可维护性

- **单一职责**：每个类和方法只负责一个功能
- **模块化**：代码按功能模块划分，便于维护
- **代码复用**：避免重复代码，提取公共方法
- **易于测试**：代码结构便于编写单元测试

### 3.3 性能优化

- **避免不必要的对象创建**：使用对象池、缓存等
- **优化数据库操作**：减少数据库查询，使用批量操作
- **优化集合操作**：选择合适的集合类型，避免频繁修改
- **避免死循环**：确保循环有明确的终止条件

### 3.4 安全性

- **输入验证**：对所有用户输入进行验证
- **SQL 注入防护**：使用参数化查询，避免拼接 SQL
- **XSS 防护**：对输出进行适当的转义
- **敏感信息保护**：避免在日志中记录敏感信息

## 4. 代码检查工具

### 4.1 Checkstyle

- **配置文件**：使用 Google 或 Alibaba 风格配置
- **检查内容**：
  - 代码风格
  - 命名规范
  - 注释规范
  - 代码结构

### 4.2 PMD

- **检查内容**：
  - 潜在的 bug
  - 未使用的代码
  - 复杂的表达式
  - 不良的编程习惯

### 4.3 SonarLint

- **检查内容**：
  - 代码质量
  - 安全漏洞
  - 代码异味
  - 重复代码

### 4.4 集成到 IDE

- **IntelliJ IDEA**：安装 Checkstyle、PMD、SonarLint 插件
- **Eclipse**：安装相应的插件

### 4.5 集成到构建流程

- **Maven**：
  ```xml
  <plugin>
      <groupId>org.apache.maven.plugins</groupId>
      <artifactId>maven-checkstyle-plugin</artifactId>
      <version>3.2.1</version>
      <executions>
          <execution>
              <id>checkstyle</id>
              <phase>validate</phase>
              <goals>
                  <goal>check</goal>
              </goals>
          </execution>
      </executions>
      <configuration>
          <configLocation>checkstyle.xml</configLocation>
      </configuration>
  </plugin>
  ```

- **Gradle**：
  ```groovy
  checkstyle {
      configFile = file('checkstyle.xml')
  }
  
  tasks.withType(Checkstyle) {
      reports {
          xml.enabled = true
          html.enabled = true
      }
  }
  ```

## 5. 代码审查

### 5.1 审查流程

1. **提交前自检**：开发者在提交代码前进行自检
2. **代码审查**：由其他开发者进行代码审查
3. **持续集成**：通过 CI 系统进行自动化检查
4. **问题修复**：根据审查结果修复问题

### 5.2 审查要点

- **代码风格**：是否符合团队规范
- **业务逻辑**：是否正确实现业务需求
- **代码质量**：是否存在潜在问题
- **安全性**：是否存在安全漏洞
- **性能**：是否存在性能问题
- **测试覆盖**：是否有相应的测试用例

## 6. 代码质量最佳实践

1. **遵循编码规范**：严格遵循团队制定的编码规范
2. **定期代码审查**：定期进行代码审查，及时发现问题
3. **持续集成**：集成代码质量检查到 CI 流程
4. **自动化测试**：编写单元测试和集成测试
5. **代码重构**：定期进行代码重构，保持代码质量
6. **学习新技术**：不断学习新技术和最佳实践

## 7. 常见代码质量问题

### 7.1 命名问题
- 变量名过于简单（如 `a`, `b`, `c`）
- 方法名不清晰，无法表达其功能
- 类名与实际功能不符

### 7.2 代码结构问题
- 方法过长，超过 50 行
- 类过大，超过 500 行
- 嵌套过深，超过 3 层

### 7.3 逻辑问题
- 复杂的条件表达式
- 重复代码
- 死代码（未使用的代码）

### 7.4 异常处理问题
- 捕获异常后未做任何处理
- 抛出过于宽泛的异常
- 异常信息不明确

### 7.5 性能问题
- 频繁创建对象
- 重复的数据库查询
- 低效的算法