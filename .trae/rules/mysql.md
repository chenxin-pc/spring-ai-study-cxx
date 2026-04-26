---
id: mysql
title: MySQL数据库规范
description: 包含MySQL数据库设计、表结构、字段命名、索引设计、SQL编写等规范
path: .trae/rules/mysql.md
topics:
  - mysql
  - database
  - sql
  - performance
  - security
priority: 8
---

# MySQL数据库规范

## 1. 数据库设计规范

### 1.1 数据库命名

- **格式**：使用小写字母，单词间用下划线 `_` 分隔
- **规则**：
  - 数据库名应反映业务领域
  - 避免使用保留字
  - 长度不超过 64 个字符

- **示例**：
  - `ai_study`
  - `user_management`
  - `order_system`

### 1.2 字符集与校对规则

- **字符集**：使用 `utf8mb4`（支持完整的 Unicode 字符）
- **校对规则**：使用 `utf8mb4_unicode_ci`（大小写不敏感）

- **配置示例**：
  ```sql
  CREATE DATABASE ai_study 
  CHARACTER SET utf8mb4 
  COLLATE utf8mb4_unicode_ci;
  ```

### 1.3 存储引擎

- **推荐使用**：`InnoDB`（支持事务、外键、行级锁）
- **不推荐**：`MyISAM`（不支持事务）

- **配置示例**：
  ```sql
  CREATE TABLE users (
      id INT PRIMARY KEY AUTO_INCREMENT
  ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
  ```

## 2. 表结构设计规范

### 2.1 表命名

- **格式**：使用小写字母，单词间用下划线 `_` 分隔
- **规则**：
  - 表名应使用名词复数形式
  - 避免使用保留字
  - 长度不超过 64 个字符
  - 前缀：可选，用于区分不同业务模块

- **示例**：
  - `users`
  - `order_items`
  - `product_categories`
  - `sys_configs`（系统配置表）

### 2.2 字段设计

#### 2.2.1 字段命名

- **格式**：使用小写字母，单词间用下划线 `_` 分隔
- **规则**：
  - 字段名应清晰表达其含义
  - 避免使用保留字
  - 长度不超过 64 个字符

- **示例**：
  - `user_id`
  - `user_name`
  - `create_time`
  - `is_deleted`

#### 2.2.2 字段类型选择

| 字段类型 | 用途 | 示例 |
|---------|------|------|
| `TINYINT` | 布尔值、小整数（-128 到 127） | `is_active` (0/1) |
| `SMALLINT` | 小整数（-32768 到 32767） | `age` |
| `INT` | 整数（-2147483648 到 2147483647） | `user_id` |
| `BIGINT` | 大整数（-9223372036854775808 到 9223372036854775807） | `order_id` |
| `DECIMAL` | 精确小数 | `price` (DECIMAL(10,2)) |
| `VARCHAR` | 可变长度字符串 | `user_name` (VARCHAR(50)) |
| `TEXT` | 长文本 | `description` |
| `DATETIME` | 日期时间（YYYY-MM-DD HH:MM:SS） | `create_time` |
| `DATE` | 日期（YYYY-MM-DD） | `birth_date` |
| `TIMESTAMP` | 时间戳（自动更新） | `update_time` |

#### 2.2.3 字段约束

- **PRIMARY KEY**：主键，唯一标识记录
- **NOT NULL**：非空约束
- **UNIQUE**：唯一约束
- **DEFAULT**：默认值
- **FOREIGN KEY**：外键约束

- **示例**：
  ```sql
  CREATE TABLE users (
      user_id INT PRIMARY KEY AUTO_INCREMENT,
      user_name VARCHAR(50) NOT NULL,
      email VARCHAR(100) UNIQUE NOT NULL,
      is_active TINYINT DEFAULT 1,
      create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
      update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
  );
  ```

### 2.3 表结构示例

```sql
-- 用户表
CREATE TABLE users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    user_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    is_active TINYINT DEFAULT 1,
    is_deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 订单表
CREATE TABLE orders (
    order_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    order_no VARCHAR(32) UNIQUE NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    status TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

## 3. 索引设计规范

### 3.1 索引类型

- **PRIMARY KEY**：主键索引（唯一，非空）
- **UNIQUE**：唯一索引（唯一，可空）
- **INDEX**：普通索引
- **FULLTEXT**：全文索引

### 3.2 索引命名

- **主键索引**：默认使用 `PRIMARY`
- **唯一索引**：`uk_表名_字段名`
- **普通索引**：`idx_表名_字段名`
- **复合索引**：`idx_表名_字段1_字段2`

- **示例**：
  ```sql
  -- 唯一索引
  CREATE UNIQUE INDEX uk_users_email ON users(email);
  
  -- 普通索引
  CREATE INDEX idx_orders_user_id ON orders(user_id);
  
  -- 复合索引
  CREATE INDEX idx_orders_user_id_status ON orders(user_id, status);
  ```

### 3.3 索引设计原则

- **选择性**：选择区分度高的字段建立索引
- **前缀索引**：对于长字符串，使用前缀索引
- **复合索引**：遵循最左前缀原则
- **避免过度索引**：每个表的索引数量不超过 5 个
- **覆盖索引**：设计包含查询所需所有字段的索引

### 3.4 索引使用场景

| 场景 | 建议索引 |
|------|----------|
| 主键查询 | 主键索引 |
| 唯一值查询 | 唯一索引 |
| 范围查询 | 普通索引 |
| 排序 | 普通索引 |
| 分组 | 普通索引 |
| 多表关联 | 外键字段索引 |

## 4. SQL编写规范

### 4.1 基本规范

- **大小写**：SQL 关键字使用大写，表名和字段名使用小写
- **缩进**：使用 4 个空格进行缩进
- **换行**：复杂 SQL 语句按逻辑换行
- **注释**：添加必要的注释

- **示例**：
  ```sql
  -- 查询用户信息
  SELECT
      user_id,
      user_name,
      email
  FROM
      users
  WHERE
      is_active = 1
      AND is_deleted = 0
  ORDER BY
      create_time DESC
  LIMIT 10;
  ```

### 4.2 SELECT 语句规范

- **避免使用 SELECT ***：只查询必要的字段
- **使用 LIMIT**：限制返回行数
- **合理使用 JOIN**：避免过多表关联
- **使用覆盖索引**：减少回表操作

- **反例**：
  ```sql
  SELECT * FROM users; -- 避免使用 SELECT *
  ```

- **正例**：
  ```sql
  SELECT user_id, user_name, email FROM users WHERE is_active = 1 LIMIT 10;
  ```

### 4.3 INSERT 语句规范

- **指定字段名**：明确指定插入的字段名
- **批量插入**：使用批量插入提高性能
- **示例**：
  ```sql
  -- 单条插入
  INSERT INTO users (user_name, email, password_hash) 
  VALUES ('张三', 'zhangsan@example.com', 'hash123');
  
  -- 批量插入
  INSERT INTO users (user_name, email, password_hash) 
  VALUES 
  ('张三', 'zhangsan@example.com', 'hash123'),
  ('李四', 'lisi@example.com', 'hash456'),
  ('王五', 'wangwu@example.com', 'hash789');
  ```

### 4.4 UPDATE 语句规范

- **使用 WHERE 子句**：避免全表更新
- **限制更新行数**：使用 LIMIT 限制更新范围
- **示例**：
  ```sql
  -- 更新用户状态
  UPDATE users 
  SET is_active = 0 
  WHERE user_id = 1 
  LIMIT 1;
  ```

### 4.5 DELETE 语句规范

- **使用 WHERE 子句**：避免全表删除
- **限制删除行数**：使用 LIMIT 限制删除范围
- **优先使用逻辑删除**：使用 `is_deleted` 字段标记删除

- **示例**：
  ```sql
  -- 逻辑删除
  UPDATE users 
  SET is_deleted = 1 
  WHERE user_id = 1 
  LIMIT 1;
  
  -- 物理删除（谨慎使用）
  DELETE FROM users 
  WHERE user_id = 1 
  LIMIT 1;
  ```

### 4.6 子查询规范

- **避免嵌套过深**：子查询嵌套不超过 2 层
- **使用 JOIN 替代子查询**：在某些情况下 JOIN 性能更好
- **示例**：
  ```sql
  -- 使用 JOIN
  SELECT u.user_id, u.user_name, o.order_no
  FROM users u
  JOIN orders o ON u.user_id = o.user_id
  WHERE u.is_active = 1;
  ```

## 5. 性能优化

### 5.1 数据库层面优化

- **配置优化**：调整 `my.cnf` 配置参数
- **分区表**：对于大表使用分区表
- **分库分表**：数据量过大时使用分库分表
- **读写分离**：主库写，从库读

### 5.2 SQL 层面优化

- **使用索引**：为查询字段建立合适的索引
- **避免全表扫描**：使用 WHERE 子句过滤数据
- **避免临时表**：优化 GROUP BY 和 ORDER BY
- **使用 EXPLAIN**：分析 SQL 执行计划

- **示例**：
  ```sql
  -- 分析执行计划
  EXPLAIN SELECT user_id, user_name FROM users WHERE is_active = 1;
  ```

### 5.3 应用层面优化

- **连接池**：使用数据库连接池
- **缓存**：使用 Redis 缓存热点数据
- **批量操作**：减少数据库交互次数
- **事务管理**：合理使用事务，避免长事务

## 6. 安全规范

### 6.1 权限管理

- **最小权限原则**：只授予必要的权限
- **定期审核**：定期审核用户权限
- **密码策略**：设置强密码策略

- **示例**：
  ```sql
  -- 创建只读用户
  CREATE USER 'readonly'@'%' IDENTIFIED BY 'password';
  GRANT SELECT ON ai_study.* TO 'readonly'@'%';
  
  -- 创建读写用户
  CREATE USER 'readwrite'@'%' IDENTIFIED BY 'password';
  GRANT SELECT, INSERT, UPDATE, DELETE ON ai_study.* TO 'readwrite'@'%';
  ```

### 6.2 SQL 注入防护

- **使用参数化查询**：避免拼接 SQL
- **输入验证**：对用户输入进行验证
- **使用 ORM 框架**：如 MyBatis、JPA

- **反例**：
  ```java
  // 容易受到 SQL 注入攻击
  String sql = "SELECT * FROM users WHERE user_name = '" + userName + "'";
  ```

- **正例**：
  ```java
  // 使用参数化查询
  String sql = "SELECT * FROM users WHERE user_name = ?";
  preparedStatement.setString(1, userName);
  ```

### 6.3 数据安全

- **敏感数据加密**：对密码等敏感数据进行加密
- **数据脱敏**：对敏感信息进行脱敏处理
- **备份策略**：定期备份数据库
- **日志审计**：记录重要操作日志

## 7. 数据库维护

### 7.1 定期优化

- **分析表**：`ANALYZE TABLE` 更新统计信息
- **优化表**：`OPTIMIZE TABLE` 回收空间
- **检查表**：`CHECK TABLE` 检查表结构

- **示例**：
  ```sql
  -- 分析表
  ANALYZE TABLE users;
  
  -- 优化表
  OPTIMIZE TABLE users;
  
  -- 检查表
  CHECK TABLE users;
  ```

### 7.2 备份与恢复

- **逻辑备份**：使用 `mysqldump`
- **物理备份**：使用 `xtrabackup`
- **定期备份**：设置定期备份计划
- **备份验证**：定期验证备份文件

- **示例**：
  ```bash
  # 备份数据库
  mysqldump -u root -p ai_study > ai_study_backup.sql
  
  # 恢复数据库
  mysql -u root -p ai_study < ai_study_backup.sql
  ```

### 7.3 监控

- **性能监控**：监控查询执行时间
- **连接监控**：监控数据库连接数
- **空间监控**：监控磁盘空间使用情况
- **错误监控**：监控数据库错误日志

## 8. 最佳实践

1. **数据库设计**：遵循范式，合理设计表结构
2. **索引设计**：为常用查询字段建立索引
3. **SQL 编写**：编写高效、清晰的 SQL 语句
4. **性能优化**：定期优化数据库和 SQL
5. **安全防护**：防止 SQL 注入，保护敏感数据
6. **备份恢复**：定期备份，确保数据安全
7. **监控告警**：建立监控机制，及时发现问题
8. **文档管理**：维护数据库设计文档

## 9. 常见问题与解决方案

### 9.1 性能问题

- **症状**：查询速度慢
- **解决方案**：
  - 分析执行计划
  - 添加合适的索引
  - 优化 SQL 语句
  - 考虑分库分表

### 9.2 死锁问题

- **症状**：事务执行过程中出现死锁
- **解决方案**：
  - 优化事务逻辑
  - 减少事务持有时间
  - 统一锁顺序
  - 使用合适的隔离级别

### 9.3 数据一致性问题

- **症状**：数据不一致
- **解决方案**：
  - 使用事务
  - 合理设置隔离级别
  - 实现乐观锁或悲观锁
  - 定期数据校验

### 9.4 空间问题

- **症状**：磁盘空间不足
- **解决方案**：
  - 清理过期数据
  - 优化表结构
  - 分区表
  - 考虑数据归档