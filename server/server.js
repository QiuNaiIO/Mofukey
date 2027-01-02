'use strict';

const http = require('http');
const fs = require('fs');
const path = require('path');
const crypto = require('crypto');
const { createPayments } = require('./payments');

const PORT = Number(process.env.PORT || 3000);
const ADMIN_TOKEN = process.env.ADMIN_TOKEN || '';
const DATA_FILE = process.env.DATA_FILE || path.join(__dirname, 'data.json');
const PUBLIC_DIR = path.join(__dirname, 'public');
const MAX_BODY = 1024 * 1024;

if (ADMIN_TOKEN.length < 8) {
  console.error('ADMIN_TOKEN 未设置或长度不足 8 位，拒绝启动后台服务。');
  process.exit(1);
}

const MIME = {
  '.html': 'text/html; charset=utf-8',
  '.css': 'text/css; charset=utf-8',
  '.js': 'text/javascript; charset=utf-8',
  '.json': 'application/json; charset=utf-8',
  '.png': 'image/png',
  '.jpg': 'image/jpeg',
  '.jpeg': 'image/jpeg',
  '.gif': 'image/gif',
  '.svg': 'image/svg+xml',
  '.ico': 'image/x-icon'
};

let db = loadDb();
const payments = createPayments({ db, saveDb, sendJson, readJson, now, newId });

function loadDb() {
  const raw = fs.readFileSync(DATA_FILE, 'utf8');
  const parsed = JSON.parse(raw);
  return {
    users: Array.isArray(parsed.users) ? parsed.users : [],
    posts: Array.isArray(parsed.posts) ? parsed.posts : [],
    reports: Array.isArray(parsed.reports) ? parsed.reports : [],
    carousel: Array.isArray(parsed.carousel) ? parsed.carousel : [],
    orders: Array.isArray(parsed.orders) ? parsed.orders : [],
    entitlements: Array.isArray(parsed.entitlements) ? parsed.entitlements : []
  };
}

function saveDb() {
  const temporary = `${DATA_FILE}.${process.pid}.tmp`;
  fs.writeFileSync(temporary, `${JSON.stringify(db, null, 2)}\n`, 'utf8');
  fs.renameSync(temporary, DATA_FILE);
}

function now() {
  return new Date().toISOString();
}

function newId(prefix) {
  return `${prefix}_${crypto.randomUUID()}`;
}

function sendJson(res, status, payload) {
  const body = JSON.stringify(payload);
  res.writeHead(status, {
    'Content-Type': 'application/json; charset=utf-8',
    'Content-Length': Buffer.byteLength(body),
    'Cache-Control': 'no-store',
    'Access-Control-Allow-Origin': '*',
    'Access-Control-Allow-Headers': 'Authorization, Content-Type',
    'Access-Control-Allow-Methods': 'GET, POST, PATCH, PUT, DELETE, OPTIONS'
  });
  res.end(body);
}

function readBody(req) {
  return new Promise((resolve, reject) => {
    let length = 0;
    const chunks = [];
    req.on('data', (chunk) => {
      length += chunk.length;
      if (length > MAX_BODY) {
        reject(new Error('request body too large'));
        req.destroy();
        return;
      }
      chunks.push(chunk);
    });
    req.on('end', () => resolve(Buffer.concat(chunks).toString('utf8')));
    req.on('error', reject);
  });
}

async function readJson(req) {
  const text = await readBody(req);
  if (!text.trim()) return {};
  return JSON.parse(text);
}

function authorized(req) {
  const header = req.headers.authorization || '';
  return header === `Bearer ${ADMIN_TOKEN}`;
}

function dayKey(date) {
  return date.toISOString().slice(0, 10);
}

function isDate(value, key) {
  return typeof value === 'string' && value.slice(0, 10) === key;
}

function computeStats() {
  const days = [];
  for (let offset = 6; offset >= 0; offset -= 1) {
    const date = new Date(Date.now() - offset * 86400000);
    const key = dayKey(date);
    days.push({
      date: key,
      users: db.users.filter((item) => isDate(item.createdAt, key)).length,
      posts: db.posts.filter((item) => isDate(item.createdAt, key)).length,
      reports: db.reports.filter((item) => isDate(item.createdAt, key)).length
    });
  }
  const roles = { admin: 0, creator: 0, user: 0 };
  for (const user of db.users) {
    roles[user.role] = (roles[user.role] || 0) + 1;
  }
  return {
    generatedAt: now(),
    counts: {
      users: db.users.length,
      disabledUsers: db.users.filter((item) => item.disabled).length,
      posts: db.posts.length,
      hiddenPosts: db.posts.filter((item) => item.hidden).length,
      reports: db.reports.length,
      pendingReports: db.reports.filter((item) => item.status === 'pending').length,
      carousel: db.carousel.filter((item) => item.active).length
    },
    series: days,
    roles,
    content: {
      published: db.posts.filter((item) => !item.hidden).length,
      hidden: db.posts.filter((item) => item.hidden).length,
      featured: db.posts.filter((item) => item.featured).length
    },
    topPosts: [...db.posts]
      .sort((left, right) => (right.views || 0) - (left.views || 0))
      .slice(0, 5)
  };
}

function normalizeCarousel(items) {
  if (!Array.isArray(items)) throw new Error('轮播必须是数组');
  return items.map((item, index) => ({
    id: item.id || newId('slide'),
    title: String(item.title || '').trim().slice(0, 80),
    subtitle: String(item.subtitle || '').trim().slice(0, 120),
    image: String(item.image || '').trim().slice(0, 500),
    link: String(item.link || '').trim().slice(0, 500),
    active: item.active !== false,
    order: index + 1
  }));
}

async function handleApi(req, res, url) {
  const { pathname } = url;
  const method = req.method || 'GET';

  if (method === 'OPTIONS') {
    res.writeHead(204, {
      'Access-Control-Allow-Origin': '*',
      'Access-Control-Allow-Headers': 'Authorization, Content-Type',
      'Access-Control-Allow-Methods': 'GET, POST, PATCH, PUT, DELETE, OPTIONS'
    });
    res.end();
    return;
  }

  if (pathname === '/api/health' && method === 'GET') {
    sendJson(res, 200, { ok: true, service: 'mofukey-circle', time: now() });
    return;
  }

  if (pathname === '/api/carousel' && method === 'GET') {
    sendJson(res, 200, {
      items: db.carousel
        .filter((item) => item.active)
        .sort((left, right) => left.order - right.order)
    });
    return;
  }

  if (pathname === '/api/reports' && method === 'POST') {
    const body = await readJson(req);
    const content = String(body.content || '').trim().slice(0, 1000);
    const reason = String(body.reason || '').trim().slice(0, 80);
    const targetType = body.targetType === 'user' ? 'user' : 'post';
    const targetId = String(body.targetId || '').trim().slice(0, 120);
    if (!targetId) {
      sendJson(res, 400, { error: '缺少被举报对象' });
      return;
    }
    if (!content && !reason) {
      sendJson(res, 400, { error: '请填写举报内容' });
      return;
    }
    const report = {
      id: newId('rpt'),
      targetType,
      targetId,
      reason,
      content,
      reporter: String(body.reporter || '匿名').trim().slice(0, 80),
      status: 'pending',
      createdAt: now()
    };
    db.reports.push(report);
    saveDb();
    sendJson(res, 201, { id: report.id, status: report.status });
    return;
  }

  if (await payments.handle(req, res, url)) {
    return;
  }

  if (pathname.startsWith('/api/admin/') && !authorized(req)) {
    sendJson(res, 401, { error: '需要管理员登录' });
    return;
  }

  if (pathname === '/api/admin/session' && method === 'GET') {
    sendJson(res, 200, { ok: true });
    return;
  }

  if (pathname === '/api/admin/stats' && method === 'GET') {
    sendJson(res, 200, computeStats());
    return;
  }

  if (pathname === '/api/admin/users' && method === 'GET') {
    sendJson(res, 200, { items: db.users });
    return;
  }

  if (pathname.startsWith('/api/admin/users/') && method === 'PATCH') {
    const id = decodeURIComponent(pathname.slice('/api/admin/users/'.length));
    const user = db.users.find((item) => item.id === id);
    if (!user) {
      sendJson(res, 404, { error: '用户不存在' });
      return;
    }
    const body = await readJson(req);
    if (typeof body.disabled === 'boolean') user.disabled = body.disabled;
    if (['admin', 'creator', 'user'].includes(body.role)) user.role = body.role;
    if (typeof body.name === 'string' && body.name.trim()) user.name = body.name.trim().slice(0, 50);
    saveDb();
    sendJson(res, 200, { item: user });
    return;
  }

  if (pathname === '/api/admin/posts' && method === 'GET') {
    sendJson(res, 200, { items: db.posts });
    return;
  }

  if (pathname.startsWith('/api/admin/posts/') && method === 'PATCH') {
    const id = decodeURIComponent(pathname.slice('/api/admin/posts/'.length));
    const post = db.posts.find((item) => item.id === id);
    if (!post) {
      sendJson(res, 404, { error: '帖子不存在' });
      return;
    }
    const body = await readJson(req);
    if (typeof body.featured === 'boolean') post.featured = body.featured;
    if (typeof body.hidden === 'boolean') post.hidden = body.hidden;
    if (typeof body.title === 'string' && body.title.trim()) post.title = body.title.trim().slice(0, 120);
    saveDb();
    sendJson(res, 200, { item: post });
    return;
  }

  if (pathname.startsWith('/api/admin/posts/') && method === 'DELETE') {
    const id = decodeURIComponent(pathname.slice('/api/admin/posts/'.length));
    const before = db.posts.length;
    db.posts = db.posts.filter((item) => item.id !== id);
    if (db.posts.length === before) {
      sendJson(res, 404, { error: '帖子不存在' });
      return;
    }
    saveDb();
    sendJson(res, 200, { ok: true });
    return;
  }

  if (pathname === '/api/admin/reports' && method === 'GET') {
    const sorted = [...db.reports].sort((left, right) =>
      String(right.createdAt || '').localeCompare(String(left.createdAt || ''))
    );
    sendJson(res, 200, { items: sorted });
    return;
  }

  if (pathname.startsWith('/api/admin/reports/') && method === 'PATCH') {
    const id = decodeURIComponent(pathname.slice('/api/admin/reports/'.length));
    const report = db.reports.find((item) => item.id === id);
    if (!report) {
      sendJson(res, 404, { error: '举报不存在' });
      return;
    }
    const body = await readJson(req);
    if (['pending', 'resolved', 'dismissed'].includes(body.status)) report.status = body.status;
    saveDb();
    sendJson(res, 200, { item: report });
    return;
  }

  if (pathname === '/api/admin/carousel' && method === 'GET') {
    sendJson(res, 200, {
      items: [...db.carousel].sort((left, right) => left.order - right.order)
    });
    return;
  }

  if (pathname === '/api/admin/carousel' && method === 'PUT') {
    const body = await readJson(req);
    db.carousel = normalizeCarousel(body.items);
    saveDb();
    sendJson(res, 200, { items: db.carousel });
    return;
  }

  sendJson(res, 404, { error: '接口不存在' });
}

function serveStatic(req, res, url) {
  let pathname = decodeURIComponent(url.pathname);
  if (pathname === '/') {
    res.writeHead(302, { Location: '/admin/' });
    res.end();
    return;
  }
  if (pathname === '/admin') {
    pathname = '/admin/';
  }
  if (pathname === '/admin/') {
    pathname = '/index.html';
  }
  const relative = pathname.replace(/^\/+/, '');
  const target = path.resolve(PUBLIC_DIR, relative);
  if (!target.startsWith(`${path.resolve(PUBLIC_DIR)}${path.sep}`) && target !== path.resolve(PUBLIC_DIR)) {
    res.writeHead(403);
    res.end('Forbidden');
    return;
  }
  fs.stat(target, (error, stat) => {
    if (error || !stat.isFile()) {
      res.writeHead(404);
      res.end('Not found');
      return;
    }
    const type = MIME[path.extname(target).toLowerCase()] || 'application/octet-stream';
    res.writeHead(200, {
      'Content-Type': type,
      'Content-Length': stat.size,
      'Cache-Control': pathname.startsWith('/assets/') ? 'public, max-age=3600' : 'no-store'
    });
    fs.createReadStream(target).pipe(res);
  });
}

const server = http.createServer(async (req, res) => {
  try {
    const url = new URL(req.url || '/', `http://${req.headers.host || 'localhost'}`);
    if (url.pathname.startsWith('/api/')) {
      await handleApi(req, res, url);
    } else if (req.method === 'GET') {
      serveStatic(req, res, url);
    } else {
      res.writeHead(405);
      res.end('Method not allowed');
    }
  } catch (error) {
    console.error(error);
    if (!res.headersSent) {
      sendJson(res, 400, { error: error.message || '请求失败' });
    } else {
      res.end();
    }
  }
});

server.listen(PORT, '0.0.0.0', () => {
  console.log(`Mofukey Circle server listening on http://0.0.0.0:${PORT}`);
  console.log(`Admin panel: http://localhost:${PORT}/admin/`);
});
