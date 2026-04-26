---
id: configuration
title: 配置规范
description: 包含配置文件结构、环境变量管理和依赖管理的详细规范
path: .trae/rules/configuration.md
topics:
  - configuration
  - environment-variables
  - dependencies
priority: 3
---

# 配置规范

## 1. 配置文件结构

### 1.1 主配置文件 (application.yml)

```yaml
# 应用基本信息
spring:
  application:
    name: ai-model-chat
  # 其他Spring配置
  profiles:
    active: dev  # 默认激活的环境

# 服务器配置
server:
  port: 8080
  servlet:
    context-path: /api

# 自定义配置
ai:
  # OpenAI 配置
  openai:
    api-key: ${OPENAI_API_KEY}
    model: gpt-3.5-turbo
  # Claude 配置
  claude:
    api-key: ${CLAUDE_API_KEY}
    model: claude-3-opus-20240229
  # 其他AI模型配置
  milvus:
    host: localhost
    port: 19530
    collection-name: vector_db

# 数据库配置
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ai_study
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
    driver-class-name: com.mysql.cj.jdbc.Driver

# 日志配置
logging:
  level:
    root: info
    ai.cxx: debug
```

### 1.2 环境配置文件

#### 1.2.1 开发环境 (application-dev.yml)

```yaml
# 开发环境特定配置
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ai_study_dev

ai:
  openai:
    api-key: ${OPENAI_API_KEY_DEV}
  claude:
    api-key: ${CLAUDE_API_KEY_DEV}
```

#### 1.2.2 测试环境 (application-test.yml)

```yaml
# 测试环境特定配置
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ai_study_test

ai:
  openai:
    api-key: ${OPENAI_API_KEY_TEST}
  claude:
    api-key: ${CLAUDE_API_KEY_TEST}
```

#### 1.2.3 生产环境 (application-prod.yml)

```yaml
# 生产环境特定配置
spring:
  datasource:
    url: jdbc:mysql://${DB_HOST}:3306/ai_study_prod

ai:
  openai:
    api-key: ${OPENAI_API_KEY_PROD}
  claude:
    api-key: ${CLAUDE_API_KEY_PROD}
```

## 2. 环境变量管理

### 2.1 环境变量定义

- **本地开发**：在 `.env` 文件中定义环境变量
  ```
  # .env 文件
  OPENAI_API_KEY=sk-xxxxxxxxxxxxxxxxxxxxxxxx
  CLAUDE_API_KEY=sk-ant-api03-xxxxxxxxxxxxxxxxxxxxxxxx
  DB_USERNAME=root
  DB_PASSWORD=password
  ```

- **生产环境**：通过 CI/CD 平台或容器编排工具注入环境变量
  - Docker Compose：在 `docker-compose.yml` 中定义
  - Kubernetes：通过 Secret 或 ConfigMap 管理
  - 云平台：使用平台提供的环境变量管理服务

### 2.2 环境变量引用

- 在配置文件中使用 `${VARIABLE_NAME}` 引用环境变量
- 在代码中使用 `System.getenv("VARIABLE_NAME")` 获取环境变量
- 推荐使用 Spring 的 `@Value` 注解注入环境变量

  ```java
  @Configuration
  public class AiConfiguration {
      
      @Value("${ai.openai.api-key}")
      private String openaiApiKey;
      
      @Value("${ai.claude.api-key}")
      private String claudeApiKey;
      
      // 配置方法
  }
  ```

### 2.3 环境变量安全

- **敏感信息**：避免在代码和配置文件中硬编码敏感信息
- **版本控制**：将 `.env` 文件添加到 `.gitignore` 中
- **密钥管理**：使用密钥管理服务（如 AWS Secrets Manager、HashiCorp Vault）存储敏感信息
- **权限控制**：限制环境变量的访问权限

## 3. 依赖管理

### 3.1 父 pom.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    
    <groupId>ai.cxx</groupId>
    <artifactId>spring-ai-study</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <packaging>pom</packaging>
    
    <modules>
        <module>ai-model-chat</module>
    </modules>
    
    <properties>
        <java.version>17</java.version>
        <spring-boot.version>3.2.0</spring-boot.version>
        <spring-ai.version>0.8.0</spring-ai.version>
        <maven.compiler.source>${java.version}</maven.compiler.source>
        <maven.compiler.target>${java.version}</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>
    
    <dependencyManagement>
        <dependencies>
            <!-- Spring Boot -->
            <dependency>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-starter-parent</artifactId>
                <version>${spring-boot.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
            
            <!-- Spring AI -->
            <dependency>
                <groupId>org.springframework.ai</groupId>
                <artifactId>spring-ai-bom</artifactId>
                <version>${spring-ai.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>
    
    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <version>${spring-boot.version}</version>
            </plugin>
        </plugins>
    </build>
</project>
```

### 3.2 模块 pom.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <parent>
        <groupId>ai.cxx</groupId>
        <artifactId>spring-ai-study</artifactId>
        <version>1.0.0-SNAPSHOT</version>
    </parent>
    
    <modelVersion>4.0.0</modelVersion>
    <artifactId>ai-model-chat</artifactId>
    
    <dependencies>
        <!-- Spring Boot 核心依赖 -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        
        <!-- Spring AI -->
        <dependency>
            <groupId>org.springframework.ai</groupId>
            <artifactId>spring-ai-openai</artifactId>
        </dependency>
        
        <!-- 数据库 -->
        <dependency>
            <groupId>org.mybatis.spring.boot</groupId>
            <artifactId>mybatis-spring-boot-starter</artifactId>
            <version>3.0.3</version>
        </dependency>
        
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <scope>runtime</scope>
        </dependency>
        
        <!-- 工具库 -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
        
        <!-- 测试 -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>
</project>
```

## 4. 配置管理最佳实践

1. **配置分离**：不同环境使用不同配置文件
2. **敏感信息保护**：使用环境变量或密钥管理服务
3. **配置验证**：启动时验证必要的配置项
4. **配置文档**：为配置项添加说明文档
5. **版本控制**：对配置文件进行版本控制
6. **配置监控**：监控配置变更和使用情况

## 5. 配置加载顺序

Spring Boot 配置加载顺序（优先级从高到低）：

1. 命令行参数
2. 环境变量
3. `application-{profile}.yml`（当前激活的环境）
4. `application.yml`（主配置文件）
5. `application-{profile}.properties`
6. `application.properties`
7. 嵌入式配置（代码中的默认值）