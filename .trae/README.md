# 规则文件管理系统

## 概述

本系统用于管理项目中的规则文件，实现按需加载以减少token消耗，提高开发效率。

## 目录结构

```
.trae/
├── config.json          # 配置文件
├── rules_index.json     # 规则文件索引
├── rule_manager.py      # 规则文件管理器
├── cache/               # 缓存目录
└── rules/               # 规则文件目录
    ├── best-practices.md
    ├── code-quality.md
    ├── configuration.md
    ├── directory.md
    ├── naming.md
    ├── tools.md
    └── version-control.md
```

## 配置说明

### config.json

```json
{
  "rules": {
    "enabled": true,                    # 是否启用规则系统
    "load_strategy": "on_demand",      # 加载策略：on_demand（按需加载）或 eager（预加载）
    "index_enabled": true,              # 是否启用索引
    "index_path": ".trae/rules_index.json",  # 索引文件路径
    "auto_reload": false,               # 是否自动重新加载
    "reload_interval": 3600,            # 自动重新加载间隔（秒）
    "included_patterns": ["*.md"],      # 包含的文件模式
    "excluded_patterns": [],            # 排除的文件模式
    "priority": [                       # 规则文件优先级
      "best-practices.md",
      "code-quality.md",
      "configuration.md",
      "directory.md",
      "naming.md",
      "version-control.md",
      "tools.md"
    ]
  },
  "context": {
    "max_size": 10000,                 # 上下文最大大小
    "cache_enabled": true,              # 是否启用缓存
    "cache_ttl": 86400,                # 缓存过期时间（秒）
    "smart_loading": true              # 是否启用智能加载
  }
}
```

## 使用方法

### 1. 更新规则索引

当添加、修改或删除规则文件时，需要更新索引：

```bash
python3 .trae/rule_manager.py
```

### 2. 按需加载规则文件

在代码中使用RuleManager来按需加载规则文件：

```python
from .trae.rule_manager import RuleManager

# 初始化管理器
manager = RuleManager()

# 获取规则摘要
summary = manager.get_rules_summary()
print(summary)

# 搜索规则
results = manager.search_rules("code")
print(results)

# 获取特定规则
rule = manager.get_rule("best-practices")
if rule:
    print(f"Loaded rule: {rule['title']}")
    print(rule['content'])
```

### 3. 配置触发时机

通过修改`config.json`中的`load_strategy`来控制触发时机：

- **on_demand**：仅在需要时加载规则文件（推荐）
- **eager**：启动时预加载所有规则文件

## 最佳实践

1. **按需加载**：使用`on_demand`策略，仅在需要时加载规则文件
2. **缓存机制**：启用缓存，减少重复加载
3. **定期更新**：定期运行`rule_manager.py`更新索引
4. **智能加载**：启用`smart_loading`，根据上下文智能加载相关规则

## 性能优化

1. **减少文件大小**：保持规则文件简洁，避免过长的文件
2. **合理缓存**：设置适当的`cache_ttl`，平衡实时性和性能
3. **按需加载**：仅加载当前需要的规则文件
4. **索引优化**：使用索引快速定位规则文件

## 故障排除

### 规则文件未加载

1. 检查`config.json`中的`enabled`是否为`true`
2. 运行`rule_manager.py`更新索引
3. 检查规则文件是否存在于`rules`目录中

### 缓存问题

1. 清除`cache`目录中的缓存文件
2. 检查`cache_enabled`是否为`true`
3. 调整`cache_ttl`值

### 性能问题

1. 切换到`on_demand`加载策略
2. 启用缓存
3. 优化规则文件大小

## 扩展功能

- **自动索引**：设置`auto_reload`为`true`，定期自动更新索引
- **自定义加载**：根据项目需求修改`rule_manager.py`
- **集成IDE**：开发IDE插件，实现规则文件的智能提示

## 总结

本系统通过按需加载和缓存机制，有效减少了规则文件的触发频率，降低了token消耗，同时保持了规则文件的可访问性。通过合理配置，可以在开发效率和资源消耗之间取得平衡。