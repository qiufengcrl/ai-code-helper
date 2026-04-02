# pgvector 部署指南

## 一、快速开始（Windows）

### 1. 创建 docker-compose.yml

在远程 Windows 电脑上新建文件夹，创建 `docker-compose.yml`：

```yaml
name: ai-code-helper

services:
  # PostgreSQL + pgvector
  postgres:
    image: pgvector/pgvector:pg15
    container_name: ai-postgres
    environment:
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres123456
      POSTGRES_DB: ai_code_helper
    ports:
      - "5432:5432"
    volumes:
      - postgres-data:/var/lib/postgresql/data
    restart: always

  # Redis（用于会话记忆）
  redis:
    image: redis:7-alpine
    container_name: ai-redis
    ports:
      - "6379:6379"
    volumes:
      - redis-data:/data
    restart: always

volumes:
  postgres-data:
  redis-data:
```

### 2. 启动服务

打开 CMD 或 PowerShell，进入文件夹：

```cmd
cd D:\数据库
docker-compose up -d
```

### 3. 查看状态

```cmd
docker-compose ps
```

看到 `Up` 状态表示成功！

### 4. Windows 防火墙设置

在远程 Windows 电脑上开放端口：

```cmd
# 开放 5432 端口 (PostgreSQL)
netsh advfirewall firewall add rule name="PostgreSQL" dir=in action=allow protocol=TCP localport=5432

# 开放 6379 端口 (Redis)
netsh advfirewall firewall add rule name="Redis" dir=in action=allow protocol=TCP localport=6379
```

---

## 二、Linux 服务器部署

### 1. 创建安装脚本

创建 `install-pgvector.sh`：

```bash
#!/bin/bash

echo "=========================================="
echo "开始安装 pgvector..."
echo "=========================================="

# 检查 Docker
if ! command -v docker &> /dev/null; then
    echo "❌ 错误：Docker 未安装"
    exit 1
fi

echo "✓ Docker 已安装：$(docker --version)"

# 创建 docker-compose.yml
cat > docker-compose.yml << 'EOF'
name: ai-code-helper

services:
  postgres:
    image: pgvector/pgvector:pg15
    container_name: ai-postgres
    environment:
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres123456
      POSTGRES_DB: ai_code_helper
    ports:
      - "5432:5432"
    volumes:
      - postgres-data:/var/lib/postgresql/data
    restart: always

  redis:
    image: redis:7-alpine
    container_name: ai-redis
    ports:
      - "6379:6379"
    volumes:
      - redis-data:/data
    restart: always

volumes:
  postgres-data:
  redis-data:
EOF

# 启动服务
docker-compose up -d

echo "✅ 安装完成！"
echo ""
echo "连接信息："
echo "  PostgreSQL: localhost:5432"
echo "  数据库：ai_code_helper"
echo "  用户：postgres"
echo "  密码：postgres123456"
echo ""
echo "  Redis: localhost:6379"
```

### 2. 执行安装

```bash
chmod +x install-pgvector.sh
./install-pgvector.sh
```

### 3. 防火墙设置

```bash
# Ubuntu/Debian
sudo ufw allow 5432/tcp
sudo ufw allow 6379/tcp

# CentOS/RHEL
sudo firewall-cmd --permanent --add-port=5432/tcp
sudo firewall-cmd --permanent --add-port=6379/tcp
sudo firewall-cmd --reload
```

---

## 三、本地项目配置

### 1. 修改 application-local.yml

```yaml
ai:
  storage:
    enabled: true
    storage-type: pgvector
    
    # Redis 配置
    redis-host: 远程电脑 IP
    redis-port: 6379
    redis-password:
    redis-database: 0
    
    # PostgreSQL 配置
    postgres-host: 远程电脑 IP  # 修改为远程电脑 IP
    postgres-port: 5432
    postgres-database: ai_code_helper
    postgres-username: postgres
    postgres-password: postgres123456
    pgvector-table-name: embeddings
    vector-dimension: 1536
```

### 2. 启动项目

```bash
mvn spring-boot:run
```

查看日志确认连接成功：

```
PGVector 向量存储初始化成功
```

---

## 四、常用管理命令

### Docker Compose 管理

```cmd
# 查看状态
docker-compose ps

# 查看日志
docker-compose logs -f

# 停止服务
docker-compose down

# 重启服务
docker-compose restart

# 重新启动
docker-compose up -d
```

### 数据库操作

```cmd
# 进入 PostgreSQL
docker exec -it ai-postgres psql -U postgres -d ai_code_helper

# 进入 Redis
docker exec -it ai-redis redis-cli

# 备份数据库
docker exec ai-postgres pg_dump -U postgres ai_code_helper > backup.sql

# 恢复数据库
docker exec -i ai-postgres psql -U postgres ai_code_helper < backup.sql
```

---

## 五、验证连接

### 1. 验证 PostgreSQL

```cmd
# 本地连接
docker exec -it ai-postgres psql -U postgres -d ai_code_helper

# 远程连接（在本地电脑）
psql -h 远程电脑 IP -U postgres -d ai_code_helper
```

### 2. 验证 Redis

```cmd
# 本地连接
docker exec -it ai-redis redis-cli ping

# 远程连接（在本地电脑）
redis-cli -h 远程电脑 IP ping
```

应该返回 `PONG`

### 3. 查看 pgvector 扩展

```sql
-- 查看扩展
\dx

-- 查看向量表
\d embeddings

-- 查看数据量
SELECT COUNT(*) FROM embeddings;
```

---

## 六、常见问题

### Q1: version 属性警告

**问题：**
```
the attribute `version` is obsolete, it will be ignored
```

**解决：**
删除 `version: '3.8'`，添加 `name: ai-code-helper`

### Q2: 项目名为空错误

**问题：**
```
project name must not be empty
```

**解决：**
在 docker-compose.yml 第一行添加：
```yaml
name: ai-code-helper
```

### Q3: 端口被占用

**问题：**
```
Bind for 0.0.0.0:5432 failed: port is already allocated
```

**解决：**
修改端口映射：
```yaml
ports:
  - "5433:5432"  # 使用 5433 端口
```

### Q4: 无法远程连接

**解决：**
1. 检查防火墙是否开放端口
2. 检查 PostgreSQL 是否允许远程连接
3. 确认 IP 地址正确

### Q5: pgvector 扩展未找到

**解决：**
```sql
-- 连接数据库
psql -U postgres -d ai_code_helper

-- 创建扩展
CREATE EXTENSION IF NOT EXISTS vector;

-- 验证
\dx
```

---

## 七、连接信息汇总

| 服务 | 主机 | 端口 | 数据库/键空间 | 用户 | 密码 |
|------|------|------|--------------|------|------|
| PostgreSQL | 远程电脑 IP | 5432 | ai_code_helper | postgres | postgres123456 |
| Redis | 远程电脑 IP | 6379 | 0 | - | - |

---

## 八、下一步

1. ✅ 部署 pgvector 和 Redis
2. ✅ 修改本地项目配置
3. ✅ 启动项目测试连接
4. 📝 实现会话持久化
5. 📝 实现 RAG 知识库增量更新

---

## 九、管理脚本（可选）

创建 `manage.sh`（Linux）或 `manage.bat`（Windows）：

### Linux 版本

```bash
#!/bin/bash

case "$1" in
  start)
    docker-compose up -d
    echo "✓ 服务已启动"
    ;;
  stop)
    docker-compose down
    echo "✓ 服务已停止"
    ;;
  restart)
    docker-compose restart
    echo "✓ 服务已重启"
    ;;
  status)
    docker-compose ps
    ;;
  logs)
    docker-compose logs -f
    ;;
  psql)
    docker exec -it ai-postgres psql -U postgres -d ai_code_helper
    ;;
  redis)
    docker exec -it ai-redis redis-cli
    ;;
  backup)
    BACKUP_FILE="backup_$(date +%Y%m%d_%H%M%S).sql"
    docker exec ai-postgres pg_dump -U postgres ai_code_helper > "$BACKUP_FILE"
    echo "✓ 备份完成：$BACKUP_FILE"
    ;;
  *)
    echo "用法：$0 {start|stop|restart|status|logs|psql|redis|backup}"
    exit 1
    ;;
esac
```

### Windows 版本

```batch
@echo off
if "%1"=="start" docker-compose up -d & echo ✓ 服务已启动 & goto :end
if "%1"=="stop" docker-compose down & echo ✓ 服务已停止 & goto :end
if "%1"=="restart" docker-compose restart & echo ✓ 服务已重启 & goto :end
if "%1"=="status" docker-compose ps & goto :end
if "%1"=="logs" docker-compose logs -f & goto :end
if "%1"=="psql" docker exec -it ai-postgres psql -U postgres -d ai_code_helper & goto :end
if "%1"=="redis" docker exec -it ai-redis redis-cli & goto :end
echo 用法：manage.bat {start^|stop^|restart^|status^|logs^|psql^|redis}
:end
```

---

## 十、总结

✅ **优点：**
- 数据持久化，重启不丢失
- RAG 知识库无需重新切片
- 支持多用户并发访问
- 易于备份和恢复

⚠️ **注意事项：**
- 生产环境使用强密码
- 限制数据库访问 IP
- 定期备份重要数据
- 监控磁盘空间使用

🎯 **推荐配置：**
- 开发环境：使用默认配置
- 生产环境：修改密码、限制访问、启用 SSL
