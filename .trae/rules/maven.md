---
id: maven
title: Maven使用规范
description: 包含Maven项目结构、POM配置、依赖管理、构建流程、插件使用等详细规范
path: .trae/rules/maven.md
topics:
  - maven
  - build
  - dependencies
  - project-management
  - ci-cd
priority: 9
---

# Maven使用规范

## 1. Maven项目结构

### 1.1 标准目录结构

```
project-root/
├── pom.xml                # Maven项目配置文件
├── src/
│   ├── main/             # 主源码目录
│   │   ├── java/         # Java源代码
│   │   ├── resources/    # 资源文件
│   │   └── webapp/       # Web应用资源（仅Web项目）
│   └── test/             # 测试源码目录
│       ├── java/         # 测试Java代码
│       └── resources/    # 测试资源文件
├── target/               # 构建输出目录（自动生成）
└── .gitignore            # Git忽略文件
```

### 1.2 多模块项目结构

```
parent-project/
├── pom.xml                # 父POM文件
├── module1/
│   ├── pom.xml            # 模块1 POM文件
│   └── src/               # 模块1源码
├── module2/
│   ├── pom.xml            # 模块2 POM文件
│   └── src/               # 模块2源码
└── module3/
    ├── pom.xml            # 模块3 POM文件
    └── src/               # 模块3源码
```

## 2. POM文件配置规范

### 2.1 基本结构

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    
    <!-- 项目基本信息 -->
    <groupId>com.example</groupId>
    <artifactId>project-name</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <packaging>jar</packaging>
    
    <name>Project Name</name>
    <description>Project Description</description>
    <url>https://example.com/project</url>
    
    <!-- 项目属性 -->
    <properties>
        <java.version>17</java.version>
        <maven.compiler.source>${java.version}</maven.compiler.source>
        <maven.compiler.target>${java.version}</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <project.reporting.outputEncoding>UTF-8</project.reporting.outputEncoding>
    </properties>
    
    <!-- 依赖管理 -->
    <dependencies>
        <!-- 依赖项 -->
    </dependencies>
    
    <!-- 构建配置 -->
    <build>
        <!-- 构建配置 -->
    </build>
</project>
```

### 2.2 项目坐标规范

- **groupId**：使用反向域名格式，如 `com.example`
- **artifactId**：使用小写字母，单词间用连字符 `-` 分隔，如 `user-service`
- **version**：遵循语义化版本规范，如 `1.0.0`、`1.1.0-SNAPSHOT`
- **packaging**：根据项目类型选择，如 `jar`、`war`、`pom`

### 2.3 属性配置

- **java.version**：指定Java版本，推荐使用 Java 17+
- **maven.compiler.source** 和 **maven.compiler.target**：与 java.version 保持一致
- **project.build.sourceEncoding**：固定为 `UTF-8`
- **project.reporting.outputEncoding**：固定为 `UTF-8`
- **其他自定义属性**：使用有意义的名称，如 `spring.boot.version`

## 3. 依赖管理规范

### 3.1 依赖版本管理

- **使用属性管理版本**：在 `<properties>` 中定义依赖版本，便于统一管理
- **依赖版本一致性**：确保相同依赖在不同模块中使用相同版本
- **避免版本冲突**：使用 `dependencyManagement` 统一管理版本

```xml
<!-- 父POM中的依赖管理 -->
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-dependencies</artifactId>
            <version>${spring.boot.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
        <!-- 其他依赖版本管理 -->
    </dependencies>
</dependencyManagement>
```

### 3.2 依赖范围

| 范围 | 描述 | 编译 | 测试 | 运行 | 示例 |
|------|------|------|------|------|------|
| `compile` | 默认范围，编译、测试、运行都需要 | ✅ | ✅ | ✅ | spring-core |
| `provided` | 编译和测试需要，运行时由容器提供 | ✅ | ✅ | ❌ | servlet-api |
| `test` | 仅测试需要 | ❌ | ✅ | ❌ | junit |
| `runtime` | 测试和运行需要，编译不需要 | ❌ | ✅ | ✅ | mysql-connector |
| `system` | 类似provided，需要显式指定路径 | ✅ | ✅ | ❌ | 本地jar包 |

### 3.3 依赖排除

- 当依赖传递引入了不需要的依赖时，使用 `<exclusions>` 排除
- 排除依赖时，指定 `groupId` 和 `artifactId`

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
    <exclusions>
        <exclusion>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-tomcat</artifactId>
        </exclusion>
    </exclusions>
</dependency>
```

### 3.4 依赖最佳实践

- **最小依赖原则**：只添加必要的依赖
- **版本锁定**：使用 `dependencyManagement` 锁定版本
- **依赖分析**：定期使用 `mvn dependency:analyze` 分析依赖
- **避免快照版本**：生产环境避免使用 SNAPSHOT 版本
- **依赖冲突解决**：使用 `mvn dependency:tree` 查看依赖树，解决冲突

## 4. 构建配置规范

### 4.1 基本构建配置

```xml
<build>
    <finalName>${project.artifactId}-${project.version}</finalName>
    <plugins>
        <!-- 编译插件 -->
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-compiler-plugin</artifactId>
            <version>3.11.0</version>
            <configuration>
                <source>${java.version}</source>
                <target>${java.version}</target>
                <encoding>${project.build.sourceEncoding}</encoding>
            </configuration>
        </plugin>
        
        <!-- 测试插件 -->
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-surefire-plugin</artifactId>
            <version>3.1.2</version>
        </plugin>
        
        <!-- 打包插件 -->
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-jar-plugin</artifactId>
            <version>3.3.0</version>
        </plugin>
    </plugins>
</build>
```

### 4.2 插件配置

- **插件版本**：明确指定插件版本，避免使用默认版本
- **插件配置**：根据项目需要配置插件参数
- **插件顺序**：合理安排插件执行顺序

### 4.3 资源过滤

```xml
<build>
    <resources>
        <resource>
            <directory>src/main/resources</directory>
            <filtering>true</filtering>
            <includes>
                <include>**/*.properties</include>
                <include>**/*.yml</include>
            </includes>
        </resource>
    </resources>
    <testResources>
        <testResource>
            <directory>src/test/resources</directory>
            <filtering>true</filtering>
        </testResource>
    </testResources>
</build>
```

## 5. 生命周期与命令

### 5.1 生命周期

- **clean**：清理构建产物
- **default**：主要构建过程（编译、测试、打包等）
- **site**：生成项目站点文档

### 5.2 常用命令

| 命令 | 描述 | 适用场景 |
|------|------|----------|
| `mvn clean` | 清理构建目录 | 构建前清理 |
| `mvn compile` | 编译主源码 | 检查编译错误 |
| `mvn test` | 运行单元测试 | 测试代码质量 |
| `mvn package` | 打包项目 | 生成部署包 |
| `mvn install` | 安装到本地仓库 | 本地开发依赖 |
| `mvn deploy` | 部署到远程仓库 | 发布版本 |
| `mvn clean package` | 清理并打包 | 完整构建 |
| `mvn dependency:tree` | 查看依赖树 | 分析依赖 |
| `mvn dependency:analyze` | 分析依赖 | 优化依赖 |
| `mvn help:describe` | 查看插件信息 | 了解插件 |

### 5.3 命令最佳实践

- **构建前清理**：使用 `mvn clean` 确保构建环境干净
- **跳过测试**：仅在必要时使用 `-DskipTests` 或 `-Dmaven.test.skip=true`
- **并行构建**：使用 `-T` 参数启用并行构建，如 `mvn -T 1C clean package`
- **离线构建**：使用 `-o` 参数进行离线构建，如 `mvn -o clean package`

## 6. 仓库配置

### 6.1 本地仓库

- 本地仓库默认位置：`~/.m2/repository`
- 可在 `settings.xml` 中配置自定义位置

### 6.2 远程仓库

```xml
<repositories>
    <repository>
        <id>central</id>
        <url>https://repo.maven.apache.org/maven2</url>
        <releases>
            <enabled>true</enabled>
        </releases>
        <snapshots>
            <enabled>false</enabled>
        </snapshots>
    </repository>
    <!-- 私有仓库 -->
    <repository>
        <id>private-repo</id>
        <url>https://nexus.example.com/repository/maven-public/</url>
        <releases>
            <enabled>true</enabled>
        </releases>
        <snapshots>
            <enabled>true</enabled>
        </snapshots>
    </repository>
</repositories>

<pluginRepositories>
    <pluginRepository>
        <id>central</id>
        <url>https://repo.maven.apache.org/maven2</url>
    </pluginRepository>
</pluginRepositories>
```

### 6.3 镜像配置

在 `settings.xml` 中配置镜像，加速依赖下载：

```xml
<mirrors>
    <mirror>
        <id>aliyunmaven</id>
        <mirrorOf>central</mirrorOf>
        <name>阿里云公共仓库</name>
        <url>https://maven.aliyun.com/repository/central</url>
    </mirror>
</mirrors>
```

## 7. 版本管理规范

### 7.1 版本号格式

遵循语义化版本规范：`MAJOR.MINOR.PATCH`

- **MAJOR**：不兼容的API变更
- **MINOR**：向后兼容的功能添加
- **PATCH**：向后兼容的bug修复

### 7.2 版本类型

- **SNAPSHOT**：开发版本，如 `1.0.0-SNAPSHOT`
- **RELEASE**：发布版本，如 `1.0.0`
- **RC**：候选版本，如 `1.0.0-RC1`
- **Beta**：测试版本，如 `1.0.0-Beta1`

### 7.3 版本管理最佳实践

- **开发阶段**：使用 SNAPSHOT 版本
- **发布前**：将版本升级为 RELEASE 版本
- **发布后**：将版本升级为下一个 SNAPSHOT 版本
- **分支管理**：不同分支使用不同版本号

## 8. 多模块项目管理

### 8.1 父POM配置

```xml
<project>
    <modelVersion>4.0.0</modelVersion>
    
    <groupId>com.example</groupId>
    <artifactId>parent-project</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <packaging>pom</packaging>
    
    <modules>
        <module>module1</module>
        <module>module2</module>
        <module>module3</module>
    </modules>
    
    <!-- 依赖管理 -->
    <dependencyManagement>
        <!-- 依赖版本管理 -->
    </dependencyManagement>
    
    <!-- 插件管理 -->
    <build>
        <pluginManagement>
            <!-- 插件版本管理 -->
        </pluginManagement>
    </build>
</project>
```

### 8.2 子模块POM配置

```xml
<project>
    <parent>
        <groupId>com.example</groupId>
        <artifactId>parent-project</artifactId>
        <version>1.0.0-SNAPSHOT</version>
    </parent>
    
    <modelVersion>4.0.0</modelVersion>
    <artifactId>module1</artifactId>
    <version>${parent.version}</version>
    <packaging>jar</packaging>
    
    <!-- 子模块依赖 -->
    <dependencies>
        <!-- 依赖项 -->
    </dependencies>
</project>
```

### 8.3 多模块构建

- **构建整个项目**：在父目录执行 `mvn clean package`
- **构建单个模块**：在模块目录执行 `mvn clean package`
- **跳过模块**：使用 `-pl` 参数指定模块，如 `mvn clean package -pl module1`
- **依赖构建**：使用 `-am` 参数构建依赖模块，如 `mvn clean package -pl module1 -am`

## 9. 插件推荐

### 9.1 核心插件

| 插件 | 描述 | 版本 |
|------|------|------|
| maven-compiler-plugin | 编译Java代码 | 3.11.0+ |
| maven-surefire-plugin | 运行单元测试 | 3.1.2+ |
| maven-jar-plugin | 打包Jar文件 | 3.3.0+ |
| maven-war-plugin | 打包War文件 | 3.4.0+ |
| maven-dependency-plugin | 分析依赖 | 3.6.0+ |
| maven-resources-plugin | 处理资源文件 | 3.3.1+ |
| maven-clean-plugin | 清理构建产物 | 3.2.0+ |

### 9.2 常用插件

| 插件 | 描述 | 版本 |
|------|------|------|
| jacoco-maven-plugin | 代码覆盖率分析 | 0.8.10+ |
| spotbugs-maven-plugin | 代码质量检查 | 4.8.3.0+ |
| checkstyle-maven-plugin | 代码风格检查 | 3.2.1+ |
| pmd-maven-plugin | 代码质量分析 | 3.21.0+ |
| spring-boot-maven-plugin | Spring Boot打包 | 3.2.0+ |
| dockerfile-maven-plugin | Docker构建 | 1.4.13+ |
| maven-assembly-plugin | 打包分发包 | 3.6.0+ |

## 10. 最佳实践

### 10.1 项目配置

- **统一版本管理**：使用属性和 dependencyManagement 统一管理版本
- **明确插件版本**：所有插件都指定具体版本
- **合理使用profile**：根据环境配置不同的profile
- **配置文件分离**：使用不同环境的配置文件

### 10.2 依赖管理

- **定期更新依赖**：使用 `mvn versions:display-dependency-updates` 检查依赖更新
- **排除不必要的依赖**：使用 exclusions 排除不需要的依赖
- **分析依赖冲突**：使用 `mvn dependency:tree` 分析依赖冲突
- **使用BOM**：对于Spring等框架，使用BOM管理依赖版本

### 10.3 构建优化

- **并行构建**：使用 `-T` 参数启用并行构建
- **增量构建**：利用Maven的增量构建特性
- **缓存依赖**：在CI/CD环境中缓存依赖
- **合理配置内存**：根据项目大小配置Maven内存

### 10.4 发布管理

- **版本控制**：严格遵循语义化版本规范
- **发布流程**：建立规范的发布流程
- **标签管理**：使用Git标签标记发布版本
- **发布记录**：维护发布记录和变更日志

### 10.5 持续集成

- **CI/CD集成**：与Jenkins、GitHub Actions等集成
- **自动化测试**：在CI流程中运行测试
- **代码质量检查**：集成代码质量检查工具
- **自动部署**：配置自动化部署流程

## 11. 常见问题与解决方案

### 11.1 依赖冲突

- **症状**：构建失败，出现依赖冲突错误
- **解决方案**：
  - 使用 `mvn dependency:tree` 查看依赖树
  - 使用 `<exclusions>` 排除冲突的依赖
  - 在 `dependencyManagement` 中锁定版本

### 11.2 构建速度慢

- **症状**：Maven构建时间过长
- **解决方案**：
  - 启用并行构建：`mvn -T 1C clean package`
  - 配置本地仓库镜像
  - 缓存依赖
  - 减少不必要的插件和依赖

### 11.3 测试失败

- **症状**：测试执行失败
- **解决方案**：
  - 运行单个测试：`mvn test -Dtest=TestClass#testMethod`
  - 查看测试报告：`target/surefire-reports/`
  - 修复测试代码或被测试代码

### 11.4 部署问题

- **症状**：部署到远程仓库失败
- **解决方案**：
  - 检查仓库配置
  - 检查认证信息
  - 检查网络连接
  - 确保版本号正确（非SNAPSHOT版本）

## 12. 总结

Maven是Java项目中最常用的构建工具，遵循上述规范可以提高项目的可维护性、构建效率和代码质量。通过合理的依赖管理、构建配置和版本控制，可以确保项目的稳定性和可扩展性。

定期更新Maven版本和依赖，结合CI/CD流程，可以进一步提高开发效率和项目质量。同时，团队成员应该熟悉Maven的基本命令和最佳实践，确保项目构建的一致性和可靠性。