# Mofukey Circle 后台

面向 `circle.mofukey.top` 的轻量后台接口和管理面板，不依赖外部 Node 包，数据保存在 JSON 文件。

## 本地运行

```bash
cd server
ADMIN_TOKEN=local-admin-token DATA_FILE=./data.json PORT=3000 node server.js
```

打开 `http://localhost:3000/admin/`，使用 `ADMIN_TOKEN` 登录。

## 功能

- 统计概览：用户、帖子、待审举报、启用轮播数量
- 图表：近 7 天新增用户、新增帖子、举报趋势，以及用户角色分布
- 用户管理：角色切换、停用和恢复账号
- 帖子管理：精选、隐藏、恢复和删除
- 举报审核：查看举报原因与举报正文，标记已处理、驳回或重新打开
- 轮播控制：新增、排序、启用/停用、编辑图片、链接、标题和副标题
- 公开接口：`GET /api/carousel`、`POST /api/reports`、`GET /api/health`

## 管理员接口

所有 `/api/admin/*` 请求都要求：

```http
Authorization: Bearer <ADMIN_TOKEN>
```

主要接口：

```text
GET   /api/admin/stats
GET   /api/admin/users
PATCH /api/admin/users/:id
GET   /api/admin/posts
PATCH /api/admin/posts/:id
DELETE /api/admin/posts/:id
GET   /api/admin/reports
PATCH /api/admin/reports/:id
GET   /api/admin/carousel
PUT   /api/admin/carousel
```

公开举报接口：

```bash
curl -X POST https://circle.mofukey.top/api/reports \
  -H 'Content-Type: application/json' \
  -d '{"targetType":"post","targetId":"post-beach","reason":"垃圾广告","content":"具体举报内容","reporter":"mofukey"}'
```

## 部署

1. 准备服务器与域名解析：`circle.mofukey.top` → 服务器公网 IP。
2. 将本目录上传到服务器，例如 `/opt/mofukey-circle`。
3. 在服务器安装 Docker / Compose，创建 `.env` 并填写随机 `ADMIN_TOKEN`。
4. 启动容器：

```bash
cd /opt/mofukey-circle
docker compose up -d --build
curl -fsS http://127.0.0.1:3000/api/health
```

5. 将 `nginx.conf` 放到 `/etc/nginx/conf.d/circle.mofukey.top.conf`，签发 HTTPS 证书后重载 Nginx：

```bash
sudo certbot --nginx -d circle.mofukey.top
sudo nginx -t && sudo systemctl reload nginx
```

当前设备没有 `circle.mofukey.top` 的 SSH 登录凭据，且该域名当前解析结果为 `198.18.3.164`、443 无有效响应，因此本仓库已完成代码和本地接口验证，实际服务器上传与上线需要提供可登录的服务器入口后执行。
