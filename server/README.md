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
- 支付订单：`GET /api/payments/methods`、`POST /api/payments/orders`、订单查询 / 同步、演示完成、支付回调应答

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

## 支付接口

默认 `PAYMENT_MODE=demo`；演示模式会真实生成订单、保存订单和会员权益，但不会向支付通道扣款。线上模式改为 `live` 后，只启用已在环境变量中配置的通道。客户端不会把金额传给服务端，金额以 `server/payments.js` 的商品表为准。

```text
GET  /api/payments/methods
POST /api/payments/orders
GET  /api/payments/orders/:id?token=...
POST /api/payments/orders/:id/sync?token=...
POST /api/payments/demo/orders/:id/complete?token=...
POST /api/payments/webhooks/wechat
POST /api/payments/webhooks/alipay
```

回调入口只作应答，不会直接发放权益；权益由服务端向通道查询确认后发放。配置方法见 `.env.example`：

```text
PAYMENT_MODE=demo
WECHAT_APP_ID=...
WECHAT_MCH_ID=...
WECHAT_MERCHANT_SERIAL_NO=...
WECHAT_MERCHANT_PRIVATE_KEY_PATH=/secrets/wechat_merchant_key.pem
WECHAT_NOTIFY_URL=https://<public-host>/api/payments/webhooks/wechat
ALIPAY_APP_ID=...
ALIPAY_PRIVATE_KEY_PATH=/secrets/alipay_private_key.pem
ALIPAY_NOTIFY_URL=https://<public-host>/api/payments/webhooks/alipay
STRIPE_SECRET_KEY=...
PUBLIC_BASE_URL=https://<public-host>
```

微信支付使用 APIv3 Native 下单，客户端拿到 `code_url` 后在微信中完成支付；支付宝使用当面付 precreate；银行卡使用 Stripe Checkout。`WECHAT_MERCHANT_PRIVATE_KEY_PATH` 和支付宝私钥文件通过 Compose 的 `./secrets:/secrets:ro` 只读挂载。正式上线还需要服务端用户鉴权和回调验签，这两项不在当前轻量 JSON 演示后端的范围内。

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
