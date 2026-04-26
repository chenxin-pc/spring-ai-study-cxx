---
id: version-control
title: 版本控制规范
description: 包含Git工作流、.gitignore配置、提交规范和版本标签等详细内容
path: .trae/rules/version-control.md
topics:
  - git
  - version-control
  - commit-conventions
  - github
priority: 6
---

# 版本控制规范

## 1. Git 工作流

### 1.1 分支管理

- **主分支**：
  - `main`：生产环境分支，保持稳定
  - `develop`：开发分支，集成所有功能开发

- **特性分支**：
  - 格式：`feat/功能名称`
  - 示例：`feat/openai-integration`、`feat/claude-chat`

- **修复分支**：
  - 格式：`fix/问题描述`
  - 示例：`fix/api-error-handling`、`fix/database-connection`

- **发布分支**：
  - 格式：`release/版本号`
  - 示例：`release/1.0.0`

- **热修复分支**：
  - 格式：`hotfix/问题描述`
  - 示例：`hotfix/security-vulnerability`

### 1.2 分支操作

- **创建分支**：
  ```bash
  # 从 develop 分支创建特性分支
  git checkout develop
  git checkout -b feat/new-feature
  ```

- **合并分支**：
  ```bash
  # 将特性分支合并到 develop
  git checkout develop
  git merge feat/new-feature
  
  # 将 develop 分支合并到 main（发布时）
  git checkout main
  git merge develop
  ```

- **删除分支**：
  ```bash
  # 删除本地分支
  git branch -d feat/new-feature
  
  # 删除远程分支
  git push origin --delete feat/new-feature
  ```

## 2. .gitignore 配置

### 2.1 基本配置

```gitignore
# IDE 文件
.idea/
*.iml
*.ipr
*.iws
.vscode/
*.swp
*.swo
*~

# 编译产物
target/
build/
out/

# 环境配置
.env
.env.local
.env.*.local

# 日志文件
*.log
logs/
log/

# 临时文件
*.tmp
*.temp
.tmp/
.temp/

# 操作系统文件
.DS_Store
Thumbs.db

# 数据库文件
*.db
*.sqlite
*.sqlite3

# 依赖管理
node_modules/
jspm_packages/

# 测试覆盖率
coverage/
.nyc_output/

# 打包文件
*.jar
*.war
*.ear

# 编辑器目录和文件
.vscode/*
!.vscode/extensions.json
.idea/*
!.idea/runConfigurations/
```

### 2.2 语言特定配置

#### 2.2.1 Java 项目

```gitignore
# Java 编译产物
target/
*.class
*.log

# Maven
.mvn/

# Gradle
.gradle/
gradle-wrapper.jar

# IntelliJ IDEA
.idea/
*.iml
*.ipr
*.iws
```

#### 2.2.2 Node.js 项目

```gitignore
# Node.js
tnode_modules/
npm-debug.log*
yarn-debug.log*
yarn-error.log*
package-lock.json
yarn.lock
```

## 3. 提交规范

### 3.1 提交信息格式

```
[类型] 描述

可选的详细描述

# 关联的 issue 或任务
```

### 3.2 提交类型

| 类型       | 描述                           | 示例                             |
|-----------|--------------------------------|----------------------------------|
| `feat`    | 新功能                         | `[feat] 集成 OpenAI API`         |
| `fix`     | 修复 bug                       | `[fix] 修复 API 响应错误`        |
| `docs`    | 文档更新                       | `[docs] 更新 API 文档`           |
| `style`   | 代码风格调整                   | `[style] 格式化代码`             |
| `refactor`| 代码重构                       | `[refactor] 重构用户服务`        |
| `test`    | 测试代码                       | `[test] 添加单元测试`            |
| `chore`   | 构建或依赖更新                 | `[chore] 更新依赖版本`           |
| `ci`      | CI/CD 配置更新                 | `[ci] 优化 CI 流程`              |
| `perf`    | 性能优化                       | `[perf] 优化数据库查询性能`      |
| `revert`  | 回滚代码                       | `[revert] 回滚到上一个版本`      |

### 3.3 提交信息示例

#### 3.3.1 新功能

```
[feat] 集成 Claude AI 模型

- 添加 Claude API 客户端
- 实现 Claude 聊天功能
- 添加相关配置项

# 关联任务：TASK-123
```

#### 3.3.2 修复 bug

```
[fix] 修复用户登录失败问题

- 修复密码加密算法
- 完善错误处理逻辑

# 关联问题：BUG-456
```

#### 3.3.3 文档更新

```
[docs] 更新项目结构文档

- 补充目录结构说明
- 添加代码示例

# 关联任务：TASK-789
```

### 3.4 提交频率

- **小步提交**：每个逻辑变更单独提交
- **频繁提交**：每天至少提交一次
- **保持提交原子性**：每个提交只包含一个功能或修复

## 4. 版本标签

### 4.1 版本号格式

遵循 Semantic Versioning（语义化版本）规范：

```
MAJOR.MINOR.PATCH
```

- **MAJOR**：不兼容的 API 变更
- **MINOR**：向后兼容的功能添加
- **PATCH**：向后兼容的 bug 修复

### 4.2 标签操作

- **创建标签**：
  ```bash
  # 创建版本标签
  git tag v1.0.0
  
  # 推送标签到远程
  git push origin v1.0.0
  ```

- **列出标签**：
  ```bash
  git tag
  ```

- **查看标签信息**：
  ```bash
  git show v1.0.0
  ```

## 5. 代码审查流程

### 5.1 提交前检查

1. **代码风格**：确保代码符合团队规范
2. **测试**：运行相关测试，确保代码正常工作
3. **提交信息**：确保提交信息符合规范
4. **文件大小**：避免提交过大的文件

### 5.2 Pull Request 流程

1. **创建 PR**：从特性分支向 develop 分支创建 PR
2. **添加描述**：详细描述 PR 的内容和目的
3. **请求审查**：邀请团队成员进行代码审查
4. **处理反馈**：根据审查意见修改代码
5. **合并 PR**：审查通过后合并到目标分支

### 5.3 审查要点

- **代码质量**：是否符合代码规范
- **功能实现**：是否正确实现需求
- **性能**：是否存在性能问题
- **安全性**：是否存在安全漏洞
- **测试覆盖**：是否有相应的测试用例

## 6. 版本控制最佳实践

1. **分支管理**：严格遵循分支管理规范
2. **提交规范**：使用标准化的提交信息格式
3. **代码审查**：所有代码变更必须经过审查
4. **版本标签**：使用语义化版本号
5. **定期合并**：定期将 develop 分支合并到 main 分支
6. **备份**：确保代码仓库有备份
7. **权限控制**：合理设置仓库权限
8. **文档**：维护版本控制相关文档

## 7. 常见问题处理

### 7.1 冲突解决

- **拉取最新代码**：`git pull --rebase`
- **解决冲突**：编辑冲突文件，标记冲突已解决
- **继续 rebase**：`git rebase --continue`
- **完成后推送**：`git push -f`

### 7.2 误提交处理

- **撤销最后一次提交**：
  ```bash
  # 保留修改
  git reset --soft HEAD~1
  
  # 不保留修改
  git reset --hard HEAD~1
  ```

- **修改提交信息**：
  ```bash
  git commit --amend
  ```

### 7.3 大文件处理

- **使用 Git LFS**：管理大文件
- **避免提交**：将大文件添加到 .gitignore
- **清理历史**：使用 `git filter-branch` 清理历史中的大文件

## 8. GitHub 配置与操作

### 8.1 GitHub 仓库设置

1. **创建 GitHub 仓库**：
   - 登录 GitHub，点击 "New repository"
   - 填写仓库名称，选择可见性（公开/私有）
   - 勾选 "Add a README file" 和 ".gitignore"（选择 Java 模板）
   - 点击 "Create repository"

2. **关联本地仓库**：
   ```bash
   # 查看当前远程仓库
   git remote -v
   
   # 添加 GitHub 远程仓库
   git remote add origin <github-repo-url>
   
   # 验证远程仓库
   git remote -v
   ```

3. **分支保护**：
   - 进入 GitHub 仓库 → Settings → Branches
   - 为 main 分支添加保护规则：
     - 要求 Pull Request 审查
     - 要求状态检查通过
     - 禁用强制推送
     - 要求线性历史

### 8.2 GitHub Actions CI/CD 配置

在 `.github/workflows/` 目录下创建 CI 配置文件：

#### 8.2.1 Java 项目 CI 配置 (`.github/workflows/ci.yml`)

```yaml
name: Java CI

on:
  push:
    branches: [ main, develop ]
  pull_request:
    branches: [ main, develop ]

jobs:
  build:
    runs-on: ubuntu-latest
    
    steps:
    - uses: actions/checkout@v4
    
    - name: Set up JDK
      uses: actions/setup-java@v4
      with:
        java-version: '21'
        distribution: 'temurin'
        cache: maven
    
    - name: Build with Maven
      run: mvn -B package --file pom.xml
    
    - name: Run tests
      run: mvn test
```

### 8.3 推送到 GitHub 流程

1. **首次推送**：
   ```bash
   # 提交代码
   git add .
   git commit -m "[feat] 初始化项目"
   
   # 推送 main 分支
   git push -u origin main
   
   # 推送其他分支
   git push origin develop
   ```

2. **后续推送**：
   ```bash
   # 拉取最新代码
   git pull origin <branch>
   
   # 提交更改
   git add .
   git commit -m "[类型] 描述"
   
   # 推送代码
   git push origin <branch>
   ```

3. **创建 Pull Request**：
   - 在 GitHub 仓库页面点击 "Pull requests"
   - 点击 "New pull request"
   - 选择源分支（如 feat/xxx）和目标分支（如 develop）
   - 填写 PR 标题和描述
   - 点击 "Create pull request"

### 8.4 GitHub 发布流程

1. **创建发布标签**：
   ```bash
   # 创建版本标签
   git tag v1.0.0
   
   # 推送标签
   git push origin v1.0.0
   ```

2. **在 GitHub 上创建发布**：
   - 进入 GitHub 仓库 → Releases
   - 点击 "Draft a new release"
   - 选择标签 v1.0.0
   - 填写发布标题和描述
   - 点击 "Publish release"

## 9. Git 命令速查

### 9.1 基本命令

- **初始化仓库**：`git init`
- **克隆仓库**：`git clone <url>`
- **查看状态**：`git status`
- **添加文件**：`git add <file>` 或 `git add .`
- **提交**：`git commit -m "[类型] 描述"`
- **推送**：`git push origin <branch>`
- **拉取**：`git pull origin <branch>`
- **分支**：`git branch`、`git checkout <branch>`、`git checkout -b <branch>`
- **合并**：`git merge <branch>`
- **日志**：`git log`、`git log --oneline`
- **差异**：`git diff`、`git diff <branch1> <branch2>`

### 9.2 高级命令

- **重置**：`git reset <commit>`、`git reset --hard <commit>`
- **变基**：`git rebase <branch>`
- **标签**：`git tag <tag>`、`git push origin <tag>`
- ** stash**：`git stash`、`git stash pop`
- **远程**：`git remote -v`、`git remote add <name> <url>`