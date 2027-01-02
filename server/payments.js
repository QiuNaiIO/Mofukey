'use strict';

const crypto = require('crypto');
const fs = require('fs');

const PRODUCTS = {
  membership_monthly: {
    id: 'membership_monthly',
    title: 'Mofukey 月度会员',
    amountCents: 300,
    days: 30,
    tier: 'Monthly'
  },
  membership_annual: {
    id: 'membership_annual',
    title: 'Mofukey 年度会员',
    amountCents: 6800,
    days: 365,
    tier: 'Annual'
  }
};

const METHODS = [
  { id: 'wechat', label: '微信支付', description: '微信支付 Native 收银台' },
  { id: 'alipay', label: '支付宝', description: '支付宝当面付收银台' },
  { id: 'card', label: '银行卡', description: 'Stripe Checkout 银行卡收银台' }
];

const PAYMENT_MODE = (process.env.PAYMENT_MODE || 'demo').toLowerCase() === 'live' ? 'live' : 'demo';
const PAYMENTS_ENABLED = process.env.PAYMENTS_ENABLED !== 'false';

function readSecretFile(value) {
  if (!value) return '';
  return value.includes('-----BEGIN')
    ? value
    : fs.readFileSync(value, 'utf8');
}

function secureEqual(left, right) {
  const a = Buffer.from(String(left || ''));
  const b = Buffer.from(String(right || ''));
  return a.length === b.length && crypto.timingSafeEqual(a, b);
}

function wechatConfig() {
  return {
    appId: process.env.WECHAT_APP_ID || '',
    mchId: process.env.WECHAT_MCH_ID || '',
    serialNo: process.env.WECHAT_MERCHANT_SERIAL_NO || '',
    privateKey: readSecretFile(process.env.WECHAT_MERCHANT_PRIVATE_KEY || process.env.WECHAT_MERCHANT_PRIVATE_KEY_PATH || ''),
    notifyUrl: process.env.WECHAT_NOTIFY_URL || ''
  };
}

function alipayConfig() {
  return {
    appId: process.env.ALIPAY_APP_ID || '',
    privateKey: readSecretFile(process.env.ALIPAY_PRIVATE_KEY || process.env.ALIPAY_PRIVATE_KEY_PATH || ''),
    publicKey: readSecretFile(process.env.ALIPAY_PUBLIC_KEY || process.env.ALIPAY_PUBLIC_KEY_PATH || ''),
    gateway: process.env.ALIPAY_GATEWAY || 'https://openapi.alipay.com/gateway.do',
    notifyUrl: process.env.ALIPAY_NOTIFY_URL || ''
  };
}

function stripeConfig() {
  return {
    secretKey: process.env.STRIPE_SECRET_KEY || '',
    publicBaseUrl: process.env.PUBLIC_BASE_URL || ''
  };
}

function methodConfigured(method) {
  if (method === 'wechat') {
    const c = wechatConfig();
    return Boolean(c.appId && c.mchId && c.serialNo && c.privateKey && c.notifyUrl);
  }
  if (method === 'alipay') {
    const c = alipayConfig();
    return Boolean(c.appId && c.privateKey && c.notifyUrl);
  }
  if (method === 'card') {
    const c = stripeConfig();
    return Boolean(c.secretKey && c.publicBaseUrl);
  }
  return false;
}

function createPayments({ db, saveDb, sendJson, readJson, now, newId }) {
  async function wechatFetch(method, path, body) {
    const config = wechatConfig();
    const payload = body == null ? '' : JSON.stringify(body);
    const timestamp = Math.floor(Date.now() / 1000).toString();
    const nonce = crypto.randomBytes(16).toString('hex');
    const message = `${method}\n${path}\n${timestamp}\n${nonce}\n${payload}\n`;
    const signature = crypto.createSign('RSA-SHA256').update(message).sign(config.privateKey, 'base64');
    const authorization =
      `WECHATPAY2-SHA256-RSA2048 mchid="${config.mchId}",nonce_str="${nonce}",` +
      `signature="${signature}",timestamp="${timestamp}",serial_no="${config.serialNo}"`;
    const response = await fetch(`https://api.mch.weixin.qq.com${path}`, {
      method,
      headers: {
        Accept: 'application/json',
        'Content-Type': 'application/json',
        Authorization: authorization,
        'User-Agent': 'Mofukey/1.0'
      },
      body: body == null ? undefined : payload
    });
    const text = await response.text();
    let data = {};
    try {
      data = JSON.parse(text);
    } catch (_) {
      data = { raw: text };
    }
    if (!response.ok) {
      throw new Error(data.message || data.error || `微信支付请求失败（${response.status}）`);
    }
    return data;
  }

  async function createWechatNative(order) {
    const config = wechatConfig();
    const result = await wechatFetch('POST', '/v3/pay/transactions/native', {
      appid: config.appId,
      mchid: config.mchId,
      description: order.title,
      out_trade_no: order.outTradeNo,
      notify_url: config.notifyUrl,
      amount: { total: order.amountCents, currency: 'CNY' }
    });
    if (!result.code_url) throw new Error('微信支付没有返回支付链接');
    return result.code_url;
  }

  async function queryWechat(order) {
    const config = wechatConfig();
    const path =
      `/v3/pay/transactions/out-trade-no/${encodeURIComponent(order.outTradeNo)}` +
      `?mchid=${encodeURIComponent(config.mchId)}`;
    return wechatFetch('GET', path, null);
  }

  function alipaySign(params, privateKey) {
    const content = Object.keys(params)
      .filter((key) => key !== 'sign' && params[key] !== undefined && params[key] !== null && params[key] !== '')
      .sort()
      .map((key) => `${key}=${params[key]}`)
      .join('&');
    return crypto.createSign('RSA-SHA256').update(content, 'utf8').sign(privateKey, 'base64');
  }

  async function alipayRequest(method, bizContent) {
    const config = alipayConfig();
    const params = {
      app_id: config.appId,
      method,
      format: 'JSON',
      charset: 'utf-8',
      sign_type: 'RSA2',
      timestamp: new Date().toLocaleString('sv-SE', { timeZone: 'Asia/Shanghai' }),
      version: '1.0',
      notify_url: config.notifyUrl,
      biz_content: JSON.stringify(bizContent)
    };
    params.sign = alipaySign(params, config.privateKey);
    const response = await fetch(config.gateway, {
      method: 'POST',
      headers: { 'Content-Type': 'application/x-www-form-urlencoded;charset=utf-8' },
      body: new URLSearchParams(params)
    });
    const text = await response.text();
    if (!response.ok) throw new Error(`支付宝请求失败（${response.status}）`);
    let data;
    try {
      data = JSON.parse(text);
    } catch (_) {
      throw new Error('支付宝返回了无法解析的数据');
    }
    const result = data[`${method.replace(/\./g, '_')}_response`];
    if (!result || result.code !== '10000') {
      throw new Error((result && (result.sub_msg || result.msg)) || '支付宝下单失败');
    }
    return result;
  }

  async function createAlipayPrecreate(order) {
    const result = await alipayRequest('alipay.trade.precreate', {
      out_trade_no: order.outTradeNo,
      total_amount: (order.amountCents / 100).toFixed(2),
      subject: order.title,
      product_code: 'FACE_TO_FACE_PAYMENT'
    });
    if (!result.qr_code) throw new Error('支付宝没有返回支付二维码');
    return result.qr_code;
  }

  async function queryAlipay(order) {
    return alipayRequest('alipay.trade.query', { out_trade_no: order.outTradeNo });
  }

  async function stripeRequest(path, params) {
    const config = stripeConfig();
    const response = await fetch(`https://api.stripe.com${path}`, {
      method: params ? 'POST' : 'GET',
      headers: {
        Authorization: `Bearer ${config.secretKey}`,
        ...(params ? { 'Content-Type': 'application/x-www-form-urlencoded' } : {})
      },
      body: params ? new URLSearchParams(params) : undefined
    });
    const data = await response.json();
    if (!response.ok) throw new Error(data.error?.message || `Stripe 请求失败（${response.status}）`);
    return data;
  }

  async function createStripeCheckout(order) {
    const config = stripeConfig();
    const base = config.publicBaseUrl.replace(/\/+$/, '');
    const params = {
      mode: 'payment',
      'payment_method_types[0]': 'card',
      'line_items[0][quantity]': '1',
      'line_items[0][price_data][currency]': 'cny',
      'line_items[0][price_data][unit_amount]': String(order.amountCents),
      'line_items[0][price_data][product_data][name]': order.title,
      success_url: `${base}/api/payments/result?order=${encodeURIComponent(order.id)}&result=success`,
      cancel_url: `${base}/api/payments/result?order=${encodeURIComponent(order.id)}&result=cancel`,
      client_reference_id: order.id,
      'metadata[orderId]': order.id,
    };
    if (order.userId.includes('@')) params.customer_email = order.userId;
    const session = await stripeRequest('/v1/checkout/sessions', params);
    if (!session.url || !session.id) throw new Error('Stripe 没有返回收银台链接');
    order.providerSessionId = session.id;
    return session.url;
  }

  async function queryStripe(order) {
    if (!order.providerSessionId) return { payment_status: 'unpaid' };
    return stripeRequest(`/v1/checkout/sessions/${encodeURIComponent(order.providerSessionId)}`, null);
  }

  function methodAvailable(method) {
    if (!PAYMENTS_ENABLED) return false;
    if (PAYMENT_MODE === 'demo') return true;
    try {
      return methodConfigured(method);
    } catch (_) {
      return false;
    }
  }

  function publicOrder(order) {
    return {
      id: order.id,
      status: order.status,
      method: order.method,
      amountCents: order.amountCents,
      tier: order.tier,
      token: order.token,
      clientAction: order.clientAction,
      message: order.message || ''
    };
  }

  function fulfillOrder(order) {
    if (order.status === 'fulfilled' || order.fulfilledAt) return;
    const paidAt = order.paidAt || now();
    const expiresAt = order.expiresAt || new Date(Date.now() + order.days * 86400000).toISOString();
    order.status = 'fulfilled';
    order.paidAt = paidAt;
    order.fulfilledAt = now();
    order.expiresAt = expiresAt;
    order.updatedAt = now();
    const entitlement = {
      id: newId('ent'),
      userId: order.userId,
      orderId: order.id,
      productId: order.productId,
      tier: order.tier,
      provider: order.method,
      status: 'active',
      autoRenew: false,
      startsAt: paidAt,
      expiresAt,
      createdAt: now()
    };
    db.entitlements.push(entitlement);
    saveDb();
  }

  async function syncOrder(order) {
    if (order.status === 'fulfilled' || order.status === 'failed' || order.status === 'expired') return;
    if (PAYMENT_MODE === 'demo') return;
    try {
      if (order.method === 'wechat') {
        const result = await queryWechat(order);
        if (result.trade_state === 'SUCCESS') {
          fulfillOrder(order);
        } else if (['CLOSED', 'REVOKED', 'PAYERROR'].includes(result.trade_state)) {
          order.status = 'expired';
        }
      } else if (order.method === 'alipay') {
        const result = await queryAlipay(order);
        if (['TRADE_SUCCESS', 'TRADE_FINISHED'].includes(result.trade_status)) {
          fulfillOrder(order);
        } else if (result.trade_status === 'TRADE_CLOSED') {
          order.status = 'expired';
        }
      } else if (order.method === 'card') {
        const result = await queryStripe(order);
        if (result.payment_status === 'paid') {
          fulfillOrder(order);
        } else if (result.status === 'expired') {
          order.status = 'expired';
        }
      }
      order.updatedAt = now();
      saveDb();
    } catch (error) {
      order.message = error.message || '查询支付状态失败';
      order.updatedAt = now();
      saveDb();
    }
  }

  async function createOrder(order) {
    if (PAYMENT_MODE === 'demo') {
      order.clientAction = {
        type: 'demo',
        text: '当前为演示支付：点击「模拟支付成功」完成会员开通。'
      };
      order.message = '演示支付订单';
      return;
    }
    if (!methodConfigured(order.method)) {
      throw new Error('该支付方式尚未配置商户参数');
    }
    if (order.method === 'wechat') {
      order.clientAction = {
        type: 'open_url',
        url: await createWechatNative(order),
        text: '请打开微信完成支付'
      };
    } else if (order.method === 'alipay') {
      order.clientAction = {
        type: 'open_url',
        url: await createAlipayPrecreate(order),
        text: '请打开支付宝完成支付'
      };
    } else if (order.method === 'card') {
      order.clientAction = {
        type: 'open_url',
        url: await createStripeCheckout(order),
        text: '请打开银行卡收银台完成支付'
      };
    }
  }

  function findProduct(productId) {
    if (PRODUCTS[productId]) return PRODUCTS[productId];
    return Object.values(PRODUCTS).find((product) => product.id === productId) || null;
  }

  function findOrder(orderId, token) {
    const order = db.orders.find((item) => item.id === orderId);
    if (!order || !secureEqual(order.token, token)) return null;
    return order;
  }

  async function handle(req, res, url) {
    const method = req.method || 'GET';
    const { pathname } = url;

    // The active flow polls the provider through /sync. These endpoints keep
    // provider retries quiet; they never grant an entitlement without a query.
    if (pathname === '/api/payments/webhooks/wechat' && method === 'POST') {
      sendJson(res, 200, { code: 'SUCCESS', message: '成功' });
      return true;
    }
    if (pathname === '/api/payments/webhooks/alipay' && method === 'POST') {
      res.writeHead(200, { 'Content-Type': 'text/plain; charset=utf-8', 'Cache-Control': 'no-store' });
      res.end('success');
      return true;
    }

    if (pathname === '/api/payments/result' && method === 'GET') {
      const result = url.searchParams.get('result') === 'cancel' ? '支付已取消' : '支付已完成';
      const html =
        '<!doctype html><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">' +
        '<title>Mofukey 支付</title>' +
        '<style>body{font-family:system-ui,sans-serif;padding:48px 24px;line-height:1.7;color:#1c2a25;background:#f7f8f3}' +
        'main{max-width:32rem;margin:0 auto;background:#fff;border-radius:24px;padding:28px}</style>' +
        `<main><h1>${result}</h1><p>请返回 Mofukey 应用，在会员页点击「我已支付」同步结果。</p></main>`;
      res.writeHead(200, {
        'Content-Type': 'text/html; charset=utf-8',
        'Content-Length': Buffer.byteLength(html),
        'Cache-Control': 'no-store'
      });
      res.end(html);
      return true;
    }

    if (pathname === '/api/payments/methods' && method === 'GET') {
      sendJson(res, 200, {
        mode: PAYMENT_MODE,
        methods: METHODS.map((item) => ({
          ...item,
          enabled: methodAvailable(item.id),
          reason: methodAvailable(item.id) ? '' : 'missing_config'
        }))
      });
      return true;
    }

    if (pathname === '/api/payments/orders' && method === 'POST') {
      if (!PAYMENTS_ENABLED) {
        sendJson(res, 503, { error: '支付功能暂未开启' });
        return true;
      }
      const body = await readJson(req);
      const product = findProduct(String(body.productId || ''));
      if (!product) {
        sendJson(res, 400, { error: '未知的会员商品' });
        return true;
      }
      const methodId = String(body.method || '');
      if (!METHODS.some((item) => item.id === methodId)) {
        sendJson(res, 400, { error: '未知的支付方式' });
        return true;
      }
      if (!methodAvailable(methodId)) {
        sendJson(res, 409, { error: '该支付方式尚未配置商户参数' });
        return true;
      }
      const order = {
        id: newId('ord'),
        token: crypto.randomBytes(24).toString('hex'),
        outTradeNo: `MFK${Date.now().toString(36)}${crypto.randomBytes(6).toString('hex')}`,
        userId: String(body.userId || 'local').slice(0, 160),
        platform: String(body.platform || '').slice(0, 40),
        productId: product.id,
        title: product.title,
        amountCents: product.amountCents,
        days: product.days,
        tier: product.tier,
        method: methodId,
        status: 'pending',
        clientAction: null,
        message: '',
        providerTradeNo: '',
        providerSessionId: '',
        createdAt: now(),
        updatedAt: now()
      };
      try {
        await createOrder(order);
      } catch (error) {
        sendJson(res, 502, { error: error.message || '创建支付订单失败' });
        return true;
      }
      db.orders.push(order);
      saveDb();
      sendJson(res, 201, publicOrder(order));
      return true;
    }

    const demoMatch = pathname.match(/^\/api\/payments\/demo\/orders\/([^/]+)\/complete$/);
    if (demoMatch && method === 'POST') {
      if (PAYMENT_MODE !== 'demo') {
        sendJson(res, 404, { error: '演示支付未开启' });
        return true;
      }
      const order = findOrder(decodeURIComponent(demoMatch[1]), url.searchParams.get('token'));
      if (!order) {
        sendJson(res, 404, { error: '订单不存在或令牌无效' });
        return true;
      }
      fulfillOrder(order);
      sendJson(res, 200, publicOrder(order));
      return true;
    }

    const orderMatch = pathname.match(/^\/api\/payments\/orders\/([^/]+)(\/sync)?$/);
    if (orderMatch && (method === 'GET' || method === 'POST')) {
      if (method === 'POST' && !orderMatch[2]) {
        sendJson(res, 405, { error: '请使用 GET 查询订单或 POST /sync 同步' });
        return true;
      }
      if (method === 'GET' && orderMatch[2]) {
        sendJson(res, 405, { error: '同步请使用 POST' });
        return true;
      }
      const order = findOrder(decodeURIComponent(orderMatch[1]), url.searchParams.get('token'));
      if (!order) {
        sendJson(res, 404, { error: '订单不存在或令牌无效' });
        return true;
      }
      await syncOrder(order);
      sendJson(res, 200, publicOrder(order));
      return true;
    }

    return false;
  }

  return { handle, products: PRODUCTS };
}

module.exports = { createPayments };
