---
id: directory
title: 目录结构规范
description: 包含整体目录结构、代码目录结构、资源文件目录和测试目录结构的详细规范
path: .trae/rules/directory.md
topics:
  - directory-structure
  - project-layout
priority: 4
---

# 目录结构规范

## 1. 整体目录结构

```
spring-ai-study-cxx/
├── ai-model-chat/             # 模块名称
│   ├── src/                    # 源代码目录
│   │   ├── main/               # 主要代码
│   │   │   ├── java/          # Java源代码
│   │   │   ├── resources/     # 资源文件
│   │   ├── test/              # 测试代码
│   ├── pom.xml                # 模块依赖配置
├── .gitignore                 # Git忽略文件
├── Claude.md                  # Claude AI 相关文档
├── pom.xml                    # 父项目依赖配置
```

## 2. 代码目录结构 (src/main/java)

### 2.1 包结构规范

```
ai.cxx/                        # 基础包路径
├── configuration/             # 配置类
├── controller/                # 控制器
├── service/                   # 服务层接口
├── service/impl/              # 服务实现
├── manager/                   # 业务管理层
├── repository/                # 数据访问层
├── entity/                    # 实体类
├── dto/                       # 数据传输对象
├── vo/                        # 视图对象
├── exception/                 # 异常处理
├── utils/                     # 工具类
├── constant/                  # 常量定义
├── SpringAiDemo1Application.java  # 应用启动类
```

### 2.2 分层职责

| 层级       | 职责说明                           | 示例文件                     |
|-----------|----------------------------------|-----------------------------|
| Controller | 参数校验、响应封装、请求转发         | `OpenAiChatController.java` |
| Service   | 业务逻辑处理、事务管理              | `MilvusService.java`        |
| Manager   | 复杂业务协调、跨服务调用            | -                           |
| Repository | 数据访问、数据库操作               | -                           |
| Entity    | 数据库实体映射                     | -                           |
| DTO       | 数据传输对象（请求/响应）           | -                           |
| VO        | 视图对象（前端展示）                | -                           |

## 3. 资源文件目录 (src/main/resources)

```
resources/
├── application.yml           # 主配置文件
├── application-dev.yml       # 开发环境配置
├── application-test.yml      # 测试环境配置
├── application-prod.yml      # 生产环境配置
├── static/                   # 静态资源
├── templates/                # 模板文件
└── META-INF/                 # 元数据信息
```

## 4. 测试目录结构 (src/test/java)

```
test/
├── java/                     # 测试代码
│   ├── controller/           # 控制器测试
│   ├── service/              # 服务层测试
│   ├── utils/                # 工具类测试
├── resources/                # 测试资源文件
```

## 5. 模块划分原则

1. **按功能模块划分**：每个功能模块独立成一个子模块
2. **按技术领域划分**：如 AI 模型、数据存储等
3. **保持模块内聚**：模块内部功能相关，模块间边界清晰
4. **避免循环依赖**：模块间依赖关系应单向，避免循环引用

## 6. 目录命名规范

- 目录名使用小写字母，单词间用连字符 `-` 分隔
- 包名使用小写字母，单词间用点 `.` 分隔
- 避免使用特殊字符和空格
- 保持目录层次清晰，避免过深的嵌套（建议不超过 4 层）