#!/usr/bin/env python3
"""
规则文件管理器
用于管理规则文件的索引、加载和缓存，实现按需加载以减少token消耗
"""

import os
import json
import time
import hashlib
import yaml
from pathlib import Path

class RuleManager:
    def __init__(self, base_dir=".trae"):
        self.base_dir = Path(base_dir)
        self.config_file = self.base_dir / "config.json"
        self.index_file = self.base_dir / "rules_index.json"
        self.rules_dir = self.base_dir / "rules"
        self.cache_dir = self.base_dir / "cache"
        
        # 创建必要的目录
        self.cache_dir.mkdir(exist_ok=True)
        
        # 加载配置
        self.config = self._load_config()
        # 加载或初始化索引
        self.index = self._load_index()
        
    def _load_config(self):
        """加载配置文件"""
        if self.config_file.exists():
            with open(self.config_file, 'r', encoding='utf-8') as f:
                return json.load(f)
        else:
            # 默认配置
            return {
                "rules": {
                    "enabled": True,
                    "load_strategy": "on_demand",
                    "index_enabled": True,
                    "index_path": str(self.index_file),
                    "auto_reload": False,
                    "reload_interval": 3600,
                    "included_patterns": ["*.md"],
                    "excluded_patterns": [],
                    "priority": []
                },
                "context": {
                    "max_size": 10000,
                    "cache_enabled": True,
                    "cache_ttl": 86400,
                    "smart_loading": True
                }
            }
    
    def _load_index(self):
        """加载索引文件"""
        if self.index_file.exists():
            with open(self.index_file, 'r', encoding='utf-8') as f:
                return json.load(f)
        else:
            # 初始化索引
            return {
                "last_updated": time.strftime("%Y-%m-%dT%H:%M:%SZ"),
                "rules": []
            }
    
    def _load_rule_metadata(self, file_path):
        """从规则文件中加载元数据"""
        with open(file_path, 'r', encoding='utf-8') as f:
            content = f.read()
        
        # 检查是否有YAML元数据头部
        if content.startswith('---'):
            # 找到第二个---
            end_idx = content.find('---', 3)
            if end_idx != -1:
                # 解析YAML元数据
                yaml_content = content[3:end_idx].strip()
                try:
                    metadata = yaml.safe_load(yaml_content)
                    return metadata
                except yaml.YAMLError:
                    pass
        
        # 如果没有元数据，返回默认值
        file_name = file_path.name
        return {
            "id": file_name.replace('.md', ''),
            "title": file_name.replace('.md', '').replace('-', ' ').title(),
            "description": f"{file_name.replace('.md', '').replace('-', ' ').title()} 规范文件",
            "path": str(file_path.relative_to(self.base_dir.parent)),
            "topics": [file_name.replace('.md', '')],
            "priority": 999
        }
    
    def update_index(self):
        """更新规则文件索引"""
        if not self.config.get("rules", {}).get("index_enabled", True):
            return
        
        rules = []
        for file_path in self.rules_dir.glob("*.md"):
            file_size = file_path.stat().st_size
            last_modified = time.strftime("%Y-%m-%dT%H:%M:%SZ", time.gmtime(file_path.stat().st_mtime))
            
            # 加载元数据
            metadata = self._load_rule_metadata(file_path)
            
            rules.append({
                "id": metadata.get("id", file_path.name.replace('.md', '')),
                "file": file_path.name,
                "title": metadata.get("title", file_path.name.replace('.md', '').replace('-', ' ').title()),
                "description": metadata.get("description", f"{file_path.name.replace('.md', '').replace('-', ' ').title()} 规范文件"),
                "path": metadata.get("path", str(file_path.relative_to(self.base_dir.parent))),
                "size": file_size,
                "last_modified": last_modified,
                "topics": metadata.get("topics", [file_path.name.replace('.md', '')]),
                "priority": metadata.get("priority", 999)
            })
        
        # 按优先级排序
        rules.sort(key=lambda x: x.get("priority", 999))
        
        # 更新索引
        self.index = {
            "last_updated": time.strftime("%Y-%m-%dT%H:%SZ"),
            "rules": rules
        }
        
        # 保存索引
        with open(self.index_file, 'w', encoding='utf-8') as f:
            json.dump(self.index, f, ensure_ascii=False, indent=2)
        
        print(f"Updated rules index: {len(rules)} rules found")
    
    def _extract_rule_content(self, file_path):
        """提取规则文件内容，去除YAML元数据部分"""
        with open(file_path, 'r', encoding='utf-8') as f:
            content = f.read()
        
        # 检查是否有YAML元数据头部
        if content.startswith('---'):
            # 找到第二个---
            end_idx = content.find('---', 3)
            if end_idx != -1:
                # 返回元数据之后的内容
                return content[end_idx + 3:].strip()
        
        # 如果没有元数据，返回全部内容
        return content
    
    def get_rule(self, rule_id):
        """获取规则文件内容（按需加载）"""
        # 查找规则
        rule_info = None
        for rule in self.index.get("rules", []):
            if rule["id"] == rule_id:
                rule_info = rule
                break
        
        if not rule_info:
            return None
        
        # 检查缓存
        cache_key = hashlib.md5(f"{rule_id}:{rule_info['last_modified']}".encode()).hexdigest()
        cache_file = self.cache_dir / f"{cache_key}.json"
        
        if self.config.get("context", {}).get("cache_enabled", True) and cache_file.exists():
            # 检查缓存是否过期
            cache_mtime = cache_file.stat().st_mtime
            current_time = time.time()
            ttl = self.config.get("context", {}).get("cache_ttl", 86400)
            
            if current_time - cache_mtime < ttl:
                with open(cache_file, 'r', encoding='utf-8') as f:
                    return json.load(f)
        
        # 加载文件内容
        rule_file = self.rules_dir / rule_info["file"]
        if not rule_file.exists():
            return None
        
        # 提取规则内容（去除元数据）
        content = self._extract_rule_content(rule_file)
        
        # 构建规则数据
        rule_data = {
            "id": rule_info["id"],
            "file": rule_info["file"],
            "title": rule_info["title"],
            "description": rule_info["description"],
            "path": rule_info.get("path", str(rule_file.relative_to(self.base_dir.parent))),
            "content": content,
            "size": len(content),
            "last_modified": rule_info["last_modified"],
            "topics": rule_info.get("topics", []),
            "priority": rule_info.get("priority", 999)
        }
        
        # 保存到缓存
        if self.config.get("context", {}).get("cache_enabled", True):
            with open(cache_file, 'w', encoding='utf-8') as f:
                json.dump(rule_data, f, ensure_ascii=False, indent=2)
        
        return rule_data
    
    def search_rules(self, query):
        """搜索规则文件"""
        results = []
        query_lower = query.lower()
        
        for rule in self.index.get("rules", []):
            if (query_lower in rule["title"].lower() or
                query_lower in rule["description"].lower() or
                any(query_lower in topic.lower() for topic in rule.get("topics", []))):
                results.append(rule)
        
        return results
    
    def get_rules_summary(self):
        """获取规则文件摘要"""
        return {
            "total_rules": len(self.index.get("rules", [])),
            "last_updated": self.index.get("last_updated", ""),
            "rules": [
                {
                    "id": rule["id"],
                    "title": rule["title"],
                    "description": rule["description"],
                    "path": rule.get("path", ""),
                    "size": rule["size"],
                    "last_modified": rule["last_modified"],
                    "topics": rule.get("topics", []),
                    "priority": rule.get("priority", 999)
                }
                for rule in self.index.get("rules", [])
            ]
        }

if __name__ == "__main__":
    # 示例用法
    manager = RuleManager()
    
    # 更新索引
    manager.update_index()
    
    # 获取规则摘要
    summary = manager.get_rules_summary()
    print("Rules Summary:")
    print(json.dumps(summary, ensure_ascii=False, indent=2))
    
    # 搜索规则
    search_results = manager.search_rules("code")
    print("\nSearch Results for 'code':")
    print(json.dumps(search_results, ensure_ascii=False, indent=2))
    
    # 获取特定规则
    best_practices = manager.get_rule("best-practices")
    if best_practices:
        print(f"\nLoaded rule: {best_practices['title']}")
        print(f"Size: {best_practices['size']} bytes")
        print(f"Last modified: {best_practices['last_modified']}")
