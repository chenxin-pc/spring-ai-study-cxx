---
id: tools
title: 工具推荐
description: 包含IDE、构建工具、版本控制、代码质量工具、测试工具、CI/CD工具、容器化工具等推荐
path: .trae/rules/tools.md
topics:
  - tools
  - ide
  - build-tools
  - ci-cd
  - containerization
priority: 7
---

# 工具推荐

## 1. IDE（集成开发环境）

### 1.1 IntelliJ IDEA

- **特点**：
  - 强大的代码智能提示
  - 内置 Maven/Gradle 支持
  - 优秀的代码重构工具
  - 内置版本控制集成
  - 支持 Spring Boot 开发

- **版本**：
  - Ultimate（付费，功能完整）
  - Community（免费，基本功能）

- **推荐插件**：
  - Checkstyle-IDEA：代码风格检查
  - SonarLint：代码质量检查
  - Lombok：简化代码
  - Spring Boot Assistant：Spring Boot 开发助手
  - Git Toolbox：Git 增强工具

### 1.2 Eclipse

- **特点**：
  - 开源免费
  - 插件生态丰富
  - 支持多种语言
  - 稳定可靠

- **推荐插件**：
  - Spring Tools 4：Spring 开发工具
  - m2eclipse：Maven 集成
  - EGit：Git 集成
  - Checkstyle：代码风格检查

### 1.3 Visual Studio Code

- **特点**：
  - 轻量级
  - 插件丰富
  - 跨平台
  - 支持多种语言

- **推荐插件**：
  - Extension Pack for Java：Java 开发插件包
  - Spring Boot Extension Pack：Spring Boot 开发
  - GitLens：Git 增强
  - Checkstyle for VS Code：代码风格检查

## 2. 构建工具

### 2.1 Maven

- **特点**：
  - 依赖管理
  - 项目构建
  - 插件系统
  - 标准化构建流程

- **常用命令**：
  ```bash
  # 清理项目
  mvn clean
  
  # 编译项目
  mvn compile
  
  # 运行测试
  mvn test
  
  # 打包项目
  mvn package
  
  # 安装到本地仓库
  mvn install
  
  # 部署到远程仓库
  mvn deploy
  ```

- **推荐插件**：
  - maven-compiler-plugin：编译插件
  - maven-surefire-plugin：测试插件
  - maven-jar-plugin：打包插件
  - maven-checkstyle-plugin：代码风格检查

### 2.2 Gradle

- **特点**：
  - 灵活的构建脚本
  - 增量构建
  - 快速的构建速度
  - 强大的依赖管理

- **常用命令**：
  ```bash
  # 清理项目
  ./gradlew clean
  
  # 编译项目
  ./gradlew build
  
  # 运行测试
  ./gradlew test
  
  # 打包项目
  ./gradlew assemble
  
  # 安装到本地仓库
  ./gradlew publishToMavenLocal
  ```

## 3. 版本控制

### 3.1 Git

- **特点**：
  - 分布式版本控制
  - 分支管理
  - 历史记录
  - 协作开发

- **常用命令**：
  ```bash
  # 克隆仓库
  git clone <url>
  
  # 查看状态
  git status
  
  # 添加文件
  git add <file>
  
  # 提交变更
  git commit -m "[类型] 描述"
  
  # 推送变更
  git push
  
  # 拉取变更
  git pull
  
  # 分支操作
  git branch
  git checkout <branch>
  git checkout -b <branch>
  git merge <branch>
  ```

### 3.2 代码托管平台

- **GitHub**：
  - 全球最大的代码托管平台
  - 丰富的开源项目
  - 强大的协作功能
  - GitHub Actions CI/CD

- **GitLab**：
  - 自托管选项
  - 完整的 DevOps 工具链
  - 强大的 CI/CD 功能
  - 企业级支持

- **Gitee（码云）**：
  - 国内代码托管平台
  - 访问速度快
  - 支持中文界面
  - 适合国内团队

## 4. 代码质量工具

### 4.1 Checkstyle

- **功能**：
  - 代码风格检查
  - 命名规范检查
  - 代码结构检查
  - 注释规范检查

- **配置文件**：
  - Google 风格：`google_checks.xml`
  - Alibaba 风格：`alibaba_checks.xml`

### 4.2 PMD

- **功能**：
  - 潜在 bug 检测
  - 未使用代码检测
  - 复杂表达式检测
  - 不良编程习惯检测

### 4.3 SonarQube

- **功能**：
  - 代码质量分析
  - 安全漏洞检测
  - 代码异味检测
  - 重复代码检测
  - 测试覆盖率分析

- **部署方式**：
  - 本地部署
  - 云服务（SonarCloud）

### 4.4 FindBugs/SpotBugs

- **功能**：
  - 静态代码分析
  - 潜在 bug 检测
  - 代码质量问题检测

## 5. 测试工具

### 5.1 JUnit 5

- **功能**：
  - 单元测试框架
  - 支持参数化测试
  - 支持嵌套测试
  - 支持动态测试

- **示例**：
  ```java
  import org.junit.jupiter.api.Test;
  import static org.junit.jupiter.api.Assertions.*;
  
  class CalculatorTest {
      
      @Test
      void testAdd() {
          Calculator calculator = new Calculator();
          assertEquals(5, calculator.add(2, 3));
      }
  }
  ```

### 5.2 Mockito

- **功能**：
  - 模拟对象
  - 行为验证
  -  stubbing 方法
  - 测试依赖隔离

- **示例**：
  ```java
  import org.mockito.Mockito;
  import static org.mockito.Mockito.*;
  
  class UserServiceTest {
      
      @Test
      void testGetUser() {
          UserRepository mockRepository = mock(UserRepository.class);
          when(mockRepository.findById(1L)).thenReturn(Optional.of(new User()));
          
          UserService userService = new UserService(mockRepository);
          User user = userService.getUserById(1L);
          
          assertNotNull(user);
          verify(mockRepository, times(1)).findById(1L);
      }
  }
  ```

### 5.3 Spring Test

- **功能**：
  - Spring 集成测试
  - 测试环境配置
  - 依赖注入支持
  - 数据库测试支持

- **示例**：
  ```java
  import org.springframework.boot.test.context.SpringBootTest;
  import org.springframework.test.context.junit.jupiter.SpringExtension;
  import org.junit.jupiter.api.extension.ExtendWith;
  
  @SpringBootTest
  @ExtendWith(SpringExtension.class)
  class UserControllerTest {
      
      @Autowired
      private WebApplicationContext context;
      
      private MockMvc mockMvc;
      
      @BeforeEach
      void setup() {
          mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
      }
      
      @Test
      void testGetUser() throws Exception {
          mockMvc.perform(get("/api/users/1"))
              .andExpect(status().isOk())
              .andExpect(jsonPath("$.id").value(1));
      }
  }
  ```

### 5.4 TestNG

- **功能**：
  - 测试框架
  - 支持数据驱动测试
  - 支持分组测试
  - 支持依赖测试

## 6. CI/CD 工具

### 6.1 Jenkins

- **功能**：
  - 持续集成
  - 持续部署
  - 自动化构建
  - 插件生态丰富

- **部署方式**：
  - 本地部署
  - 容器部署

### 6.2 GitHub Actions

- **功能**：
  - 与 GitHub 集成
  - 自动化工作流
  - 矩阵构建
  - 部署到各种平台

- **示例配置**：
  ```yaml
  name: CI
  
  on: [push, pull_request]
  
  jobs:
    build:
      runs-on: ubuntu-latest
      
      steps:
      - uses: actions/checkout@v2
      - name: Set up JDK
        uses: actions/setup-java@v2
        with:
          java-version: '17'
          distribution: 'adopt'
      - name: Build with Maven
        run: mvn clean package
      - name: Run tests
        run: mvn test
  ```

### 6.3 GitLab CI/CD

- **功能**：
  - 与 GitLab 集成
  - 自动化流水线
  - 容器镜像构建
  - 部署到 Kubernetes

- **示例配置**：
  ```yaml
  stages:
    - build
    - test
    - deploy
  
  build:
    stage: build
    script:
      - mvn clean package
  
  test:
    stage: test
    script:
      - mvn test
  
  deploy:
    stage: deploy
    script:
      - echo "Deploying to production"
  ```

### 6.4 CircleCI

- **功能**：
  - 快速构建
  - 并行测试
  - 缓存支持
  - 部署集成

## 7. 容器化工具

### 7.1 Docker

- **功能**：
  - 容器化应用
  - 环境一致性
  - 快速部署
  - 资源隔离

- **常用命令**：
  ```bash
  # 构建镜像
  docker build -t <image-name> .
  
  # 运行容器
  docker run -d -p 8080:8080 <image-name>
  
  # 查看容器
  docker ps
  
  # 查看镜像
  docker images
  
  # 停止容器
  docker stop <container-id>
  ```

- **Dockerfile 示例**：
  ```dockerfile
  FROM openjdk:17-jdk-slim
  WORKDIR /app
  COPY target/ai-model-chat.jar app.jar
  EXPOSE 8080
  ENTRYPOINT ["java", "-jar", "app.jar"]
  ```

### 7.2 Docker Compose

- **功能**：
  - 多容器编排
  - 服务定义
  - 网络配置
  - 卷管理

- **示例配置**：
  ```yaml
  version: '3'
  services:
    app:
      build: .
      ports:
        - "8080:8080"
      environment:
        - SPRING_PROFILES_ACTIVE=dev
      depends_on:
        - mysql
    mysql:
      image: mysql:8.0
      environment:
        - MYSQL_ROOT_PASSWORD=password
        - MYSQL_DATABASE=ai_study
      ports:
        - "3306:3306"
  ```

### 7.3 Kubernetes

- **功能**：
  - 容器编排
  - 自动扩缩容
  - 服务发现
  - 负载均衡
  - 滚动更新

- **部署示例**：
  ```yaml
  apiVersion: apps/v1
  kind: Deployment
  metadata:
    name: ai-model-chat
  spec:
    replicas: 3
    selector:
      matchLabels:
        app: ai-model-chat
    template:
      metadata:
        labels:
          app: ai-model-chat
      spec:
        containers:
        - name: ai-model-chat
          image: ai-model-chat:latest
          ports:
          - containerPort: 8080
  ```

## 8. 数据库工具

### 8.1 MySQL Workbench

- **功能**：
  - 数据库设计
  - SQL 开发
  - 数据库管理
  - 数据导入/导出

### 8.2 DBeaver

- **功能**：
  - 多数据库支持
  - SQL 编辑器
  - 数据可视化
  - 数据库管理

### 8.3 Navicat

- **功能**：
  - 数据库管理
  - SQL 开发
  - 数据同步
  - 数据备份/恢复

## 9. API 工具

### 9.1 Postman

- **功能**：
  - API 测试
  - 集合管理
  - 环境变量
  - 自动化测试
  - 文档生成

### 9.2 Swagger UI

- **功能**：
  - API 文档
  - 交互式测试
  - 代码生成
  - 规范验证

### 9.3 Insomnia

- **功能**：
  - API 测试
  - 集合管理
  - 环境变量
  - 协作功能

## 10. 监控工具

### 10.1 Spring Boot Actuator

- **功能**：
  - 健康检查
  - 指标监控
  - 日志管理
  - 应用信息

### 10.2 Prometheus + Grafana

- **功能**：
  - 指标收集
  - 可视化监控
  - 告警管理
  - 历史数据存储

### 10.3 ELK Stack

- **功能**：
  - 日志收集
  - 日志分析
  - 日志可视化
  - 搜索功能

## 11. 项目管理工具

### 11.1 Jira

- **功能**：
  - 问题跟踪
  - 项目管理
  - 敏捷开发
  - 工作流配置

### 11.2 Trello

- **功能**：
  - 看板管理
  - 任务跟踪
  - 团队协作
  - 简单易用

### 11.3 Asana

- **功能**：
  - 任务管理
  - 项目规划
  - 团队协作
  - 时间跟踪

## 12. 文档工具

### 12.1 Confluence

- **功能**：
  - 团队协作
  - 文档管理
  - 知识共享
  - 集成 Jira

### 12.2 GitBook

- **功能**：
  - 文档编写
  - 版本控制
  - 多格式输出
  - 团队协作

### 12.3 Markdown 编辑器

- **Typora**：所见即所得的 Markdown 编辑器
- **VS Code + Markdown 插件**：轻量级 Markdown 编辑
- **Atom + Markdown Preview**：开源 Markdown 编辑器

## 13. 其他工具

### 13.1 Lombok

- **功能**：
  - 简化代码
  - 自动生成 getter/setter
  - 自动生成构造方法
  - 自动生成 equals/hashCode

### 13.2 MapStruct

- **功能**：
  - 对象映射
  - 代码生成
  - 类型转换
  - 减少样板代码

### 13.3 Hutool

- **功能**：
  - 工具类库
  - 日期处理
  - 加密解密
  - HTTP 客户端
  - 各种工具方法

### 13.4 Guava

- **功能**：
  - 集合工具
  - 缓存
  - 并发工具
  - 字符串处理
  - 数学工具