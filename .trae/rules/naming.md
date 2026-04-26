---
id: naming
title: 命名规范
description: 包含包命名、类命名、方法命名和变量命名的详细规范
path: .trae/rules/naming.md
topics:
  - naming-conventions
  - coding-standards
priority: 5
---

# 命名规范

## 1. 包命名

- **格式**：`ai.cxx.模块名.分层名`
- **规则**：
  - 全部使用小写字母
  - 单词间用点 `.` 分隔
  - 避免使用下划线、连字符等特殊字符
  - 包名应反映模块的功能和职责

- **示例**：
  - `ai.cxx.controller`
  - `ai.cxx.service.impl`
  - `ai.cxx.utils`

## 2. 类命名

- **格式**：`UpperCamelCase`（大驼峰命名法）
- **规则**：
  - 首字母大写
  - 每个单词首字母大写
  - 避免使用下划线
  - 类名应清晰表达其职责

- **具体类型命名规范**：

  | 类型             | 命名格式                 | 示例                     |
  |----------------|----------------------|------------------------|
  | Controller     | `XxxController`      | `OpenAiChatController`  |
  | Service        | `XxxService`         | `MilvusService`         |
  | ServiceImpl    | `XxxServiceImpl`     | `MilvusServiceImpl`     |
  | Repository     | `XxxRepository`      | `UserRepository`        |
  | Entity         | `XxxEntity` 或直接使用实体名 | `User` 或 `UserEntity`  |
  | DTO (请求)      | `XxxReq`             | `UserQueryReq`          |
  | DTO (响应)      | `XxxResp`            | `UserQueryResp`         |
  | VO             | `XxxVO`              | `UserVO`                |
  | Configuration  | `XxxConfiguration`   | `AiConfiguration`       |
  | Utils          | `XxxUtils`           | `DateUtils`             |
  | Exception      | `XxxException`       | `BusinessException`     |
  | Constant       | `XxxConstant`        | `SystemConstant`        |

## 3. 方法命名

- **格式**：`lowerCamelCase`（小驼峰命名法）
- **规则**：
  - 首字母小写
  - 后续单词首字母大写
  - 方法名应清晰表达其功能
  - 动词开头，后跟名词

### 3.1 Controller 方法命名

| 操作类型   | 命名格式       | 示例               |
|---------|------------|------------------|
| 获取单个资源  | `getXxx`   | `getUserById`    |
| 获取列表    | `listXxx`  | `listUsers`      |
| 创建资源    | `createXxx` | `createUser`     |
| 更新资源    | `updateXxx` | `updateUser`     |
| 删除资源    | `deleteXxx` | `deleteUser`     |
| 批量操作    | `batchXxx` | `batchDeleteUser` |

### 3.2 Service 方法命名

- **业务动词开头**：
  - `processXxx`：处理某个业务流程
  - `calculateXxx`：计算某个值
  - `validateXxx`：验证某个数据
  - `generateXxx`：生成某个结果

- **语义化命名**：
  - `getXxxById`：根据ID获取对象
  - `saveXxx`：保存对象
  - `deleteXxx`：删除对象
  - `updateXxx`：更新对象
  - `findXxxByCondition`：根据条件查询

## 4. 变量命名

### 4.1 一般变量

- **格式**：`lowerCamelCase`（小驼峰命名法）
- **规则**：
  - 首字母小写
  - 后续单词首字母大写
  - 变量名应清晰表达其含义
  - 避免使用单个字母（除了循环变量）

- **示例**：
  - `userName`
  - `orderId`
  - `totalAmount`

### 4.2 常量

- **格式**：`UPPER_CASE_UNDERSCORE`（大写字母下划线分隔）
- **规则**：
  - 全部大写
  - 单词间用下划线 `_` 分隔
  - 使用 `final` 修饰

- **示例**：
  - `MAX_PAGE_SIZE`
  - `DEFAULT_TIMEOUT`
  - `STATUS_ACTIVE`

### 4.3 枚举

- **格式**：
  - 枚举类名：`UpperCamelCase`
  - 枚举值：`UPPER_CASE_UNDERSCORE`

- **示例**：
  ```java
  public enum OrderStatus {
      PENDING,    // 待处理
      PROCESSING, // 处理中
      COMPLETED,  // 已完成
      CANCELLED   // 已取消
  }
  ```

### 4.4 局部变量

- **格式**：`lowerCamelCase`
- **规则**：
  - 简短但有意义
  - 循环变量可以使用单个字母（如 `i`, `j`, `k`）

- **示例**：
  - `for (int i = 0; i < list.size(); i++)`
  - `String tempValue = calculateTempValue()`

## 5. 其他命名规范

### 5.1 文件名

- **格式**：与类名保持一致（`UpperCamelCase`）
- **示例**：
  - 类 `UserController` 对应文件 `UserController.java`

### 5.2 配置项命名

- **格式**：`lowercase-hyphenated`（小写连字符分隔）
- **示例**：
  ```yaml
  spring:
    application:
      name: ai-model-chat
  ai:
    openai:
      api-key: ${OPENAI_API_KEY}
  ```

### 5.3 数据库相关命名

- **表名**：`snake_case`（小写下划线分隔）
  - 示例：`user_info`, `order_detail`

- **字段名**：`snake_case`（小写下划线分隔）
  - 示例：`user_id`, `create_time`

### 5.4 日志变量命名

- **格式**：`log`
- **示例**：
  ```java
  private static final Logger log = LoggerFactory.getLogger(UserController.class);
  ```

## 6. 命名最佳实践

1. **一致性**：在整个项目中保持命名风格一致
2. **可读性**：优先考虑代码的可读性，避免过于简写的变量名
3. **语义化**：变量和方法名应准确反映其用途
4. **避免歧义**：避免使用容易引起歧义的名称
5. **遵循约定**：遵循 Java 语言和框架的命名约定