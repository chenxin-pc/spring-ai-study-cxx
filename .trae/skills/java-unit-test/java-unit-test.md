---
name: "java-unit-test"
description: "Generates and runs Java unit tests using JUnit 5. Focuses on Spring Boot integration tests with real bean calls to verify actual execution results."
---

# Java Unit Test Generator

## 1. 技能概述

Java Unit Test Generator 是一个专门用于生成和运行 Java 单元测试的技能，重点关注 Spring Boot 集成测试。使用真实的 bean 调用获取执行结果，无需 mock 配置，直接验证实际输出。

## 2. 何时调用

- 当用户需要为 Java 代码编写单元测试时
- 当用户需要为 Spring Boot 应用编写集成测试时
- 当用户需要验证真实的执行结果，而非 mock 数据时

## 3. 核心功能

- 使用 `@Autowired` 注入真实 bean
- 直接调用服务方法获取真实执行结果
- 专注于入参和返回参数的验证
- 支持异常场景测试

## 4. 使用方法

### 4.1 基本用法

1. 提供需要测试的 Java 代码
2. 说明测试的方法和场景
3. 接收生成的测试代码
4. 运行测试并验证真实结果

### 4.2 示例：Spring Boot 集成测试（真实调用）

#### 输入
```java
// 待测试的服务类
@Service
public class MilvusService {
    public List<SearchResult> searchVector(String text, String collectionName) {
        // 实现细节...
    }
}
```

#### 输出
```java
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class MilvusServiceSearchVectorTest {

    @Autowired
    private MilvusService milvusService;

    @Test
    void testSearchVector() {
        // 准备入参
        String searchText = "测试搜索文本";
        String collectionName = "java_demo_collection";

        // 执行真实调用
        List<MilvusService.SearchResult> results = milvusService.searchVector(searchText, collectionName);

        // 输出真实结果
        System.out.println("========== 查询结果 ==========");
        System.out.println("搜索文本: " + searchText);
        System.out.println("集合名称: " + collectionName);
        System.out.println("查询结果数量: " + (results != null ? results.size() : 0));
        if (results != null && !results.isEmpty()) {
            for (int i = 0; i < results.size(); i++) {
                MilvusService.SearchResult result = results.get(i);
                System.out.println("\n结果 " + (i + 1) + ":");
                System.out.println("  ID: " + result.getId());
                System.out.println("  Score: " + result.getScore());
                System.out.println("  Code: " + result.getCode());
                System.out.println("  Text: " + result.getText());
            }
        }
        System.out.println("==============================");

        // 验证返回结果
        assertNotNull(results);
        assertFalse(results.isEmpty(), "查询结果不应为空");
    }

    @Test
    void testSearchVectorWithException() {
        // 准备无效参数触发异常
        String invalidText = "";

        // 验证异常
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            milvusService.searchVector(invalidText, "non_existent_collection");
        });

        System.out.println("异常信息: " + exception.getMessage());
        assertTrue(exception.getMessage().contains("Failed to search vector"));
    }
}
```

## 5. 测试最佳实践

### 5.1 简化测试重点
- **只关注入参和返回值**：不需要测试内部实现细节
- **使用真实 bean**：通过 `@Autowired` 注入真实服务
- **输出实际结果**：使用 `System.out.println` 输出真实执行结果
- **测试边界条件**：覆盖正常、异常、边界场景

### 5.2 Spring Boot 集成测试
- 使用 `@SpringBootTest` 启动测试上下文
- 使用 `@Autowired` 注入真实 bean
- 直接调用服务方法获取真实执行结果
- 测试服务层的业务逻辑，不测试控制器层

### 5.3 测试命名规范
- 测试类名：`被测试类名 + Test`
- 测试方法名：`test + 被测试方法名 + 场景描述`

### 5.4 测试结构
- **AAA 模式**：Arrange（准备）→ Act（执行）→ Assert（断言）
- 每个测试方法只测试一个功能点
- 保持测试代码简洁明了

## 6. Maven 配置

```xml
<dependencies>
    <!-- Spring Boot 测试依赖 -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>

    <!-- JUnit 5 -->
    <dependency>
        <groupId>org.junit.jupiter</groupId>
        <artifactId>junit-jupiter</artifactId>
        <version>5.10.0</version>
        <scope>test</scope>
    </dependency>
</dependencies>
```

## 7. 常见问题与解决方案

### 7.1 依赖注入问题
- **问题**：测试中无法注入依赖
- **解决方案**：确保使用 `@SpringBootTest` 启动测试上下文

### 7.2 外部依赖问题
- **问题**：测试依赖外部服务（如数据库、API）
- **解决方案**：确保外部服务正常运行，或使用 testcontainers 进行集成测试

### 7.3 测试执行慢
- **问题**：Spring Boot 集成测试启动慢
- **解决方案**：使用 `@DataJpaTest`、`@WebMvcTest` 等切片测试减少启动时间

## 8. 总结

Java Unit Test Generator 技能专注于简化 Spring Boot 集成测试的编写，通过真实的 bean 调用获取执行结果，直接验证输出。

使用这种测试方法，开发者可以获得真实的执行结果，无需关心 mock 配置，能够更准确地验证业务逻辑的正确性。