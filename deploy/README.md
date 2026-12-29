# 估闲 · AI 二手闲置交易平台 —— 部署指南

用 Docker Compose 把「前端 + 后端 + AI 服务 + MySQL + Redis + RabbitMQ」一次性编排起来，跑在一台 Linux 服务器上。

## 架构

```
                 ┌─────────────────────────────────────┐
  用户浏览器 ───▶ │  nginx (对外端口，默认 8080)          │
                 │    · 托管前端静态文件（Vue dist）      │
                 │    · 反代 /api、/ws、/uploads → 后端   │
                 └──────────────┬──────────────────────┘
                                │ docker 内网
                 ┌──────────────▼──────────────────────┐
                 │  backend (Spring Boot, 8080)         │
                 │    ├─ MySQL    (3306)                 │
                 │    ├─ Redis    (6379, 缓存/锁)         │
                 │    ├─ RabbitMQ (5672, 异步通知)        │
                 │    └─ ai-service (FastAPI, 8000, 估价) │
                 └──────────────────────────────────────┘
```

只有 nginx 对外暴露端口，其余服务都只在 docker 内网里，安全。

## 一、服务器准备（Ubuntu，例如腾讯云 Lighthouse）

### 1. 安装 Docker + Compose

```bash
# 官方脚本（国内可改用阿里云镜像脚本）
curl -fsSL https://get.docker.com | bash -s docker --mirror Aliyun

# 验证（Compose v2 是 docker compose，不是 docker-compose）
docker --version
docker compose version
```

### 2. 配置 Docker 镜像加速（国内必须，否则拉镜像很慢/失败）

在腾讯云/阿里云控制台拿到你自己的「镜像加速器地址」，然后：

```bash
sudo mkdir -p /etc/docker
sudo tee /etc/docker/daemon.json > /dev/null <<'EOF'
{
  "registry-mirrors": ["https://换成你自己的加速地址.mirror.aliyuncs.com"]
}
EOF
sudo systemctl daemon-reload
sudo systemctl restart docker
```

### 3. 内存不足就加 swap（2G 服务器建议）

```bash
sudo fallocate -l 2G /swapfile && sudo chmod 600 /swapfile
sudo mkswap /swapfile && sudo swapon /swapfile
echo '/swapfile none swap sw 0 0' | sudo tee -a /etc/fstab
```

### 4. 开放防火墙端口

在云控制台的防火墙里放行你选的 `WEB_PORT`（默认 8080，TCP）。**未备案时不要用 80/443**（见下方「备案」）。

## 二、把代码弄到服务器上

先确保代码已 push 到 GitHub，然后任选一种：

```bash
# 方式 A：走国内镜像 clone（github.com 直连慢）
git clone https://gh-proxy.com/https://github.com/dsadfagfhw/idle-trade.git
cd idle-trade

# 方式 B：本地直接 scp 上传（如果 clone 失败）
# 在你本地电脑执行：
#   scp -r idle-trade root@81.71.135.150:/root/idle-trade
```

## 三、配置密钥并启动

```bash
cd deploy
cp .env.example .env
vim .env        # 填入 DEEPSEEK_API_KEY（必填）、SILICONFLOW_API_KEY（可选）等
```

然后一键启动：

```bash
docker compose up -d --build
```

首次启动会自动：建 MySQL 库表 + 8 个分类 → 后端等 MySQL 就绪 → AI 服务向量化种子数据（若配了 SiliconFlow）。

## 四、验证

```bash
docker compose ps          # 6 个服务都应 Up
curl http://localhost:8080 # 应返回前端 HTML
```

浏览器打开 `http://服务器IP:8080`（例如 `http://81.71.135.150:8080`）。

## 五、常用命令

```bash
docker compose logs -f backend        # 看后端日志
docker compose logs -f ai-service     # 看 AI 日志
docker compose restart backend        # 重启单个服务
docker compose down                   # 停止（数据在 volume 里，不会丢）
docker compose up -d --build          # 更新代码后重新构建启动
docker compose exec ai-service python seed.py   # 手动重新向量化种子数据
```

## 六、注意事项

- **备案**：大陆服务器用域名 + 80/443 端口对外提供服务需要 ICP 备案。未备案就先走 `IP:端口` 访问。
- **AI 估价**：依赖 DeepSeek（必填）和 SiliconFlow（可选）两个云端 API，密钥配在 `.env` 里即可，服务器本身不跑大模型。
- **RabbitMQ 管理界面**（15672）默认不对外。想看队列，临时执行：
  ```bash
  docker compose exec rabbitmq rabbitmqctl list_queues
  ```
- **数据持久化**：MySQL / Redis / RabbitMQ / 上传图片 / Chroma 向量库都用了 named volume，`docker compose down` 不会丢数据；要彻底清空用 `docker compose down -v`。
- **种子商品**：服务器首次启动只有 8 个分类、无商品（真实市场，靠用户发布）。想预置演示商品，注册个账号手动发几件即可。
