// Seen 生产服务器
// 静态文件服务 + API 反向代理 + Gzip 压缩
const http = require('http');
const fs = require('fs');
const zlib = require('zlib');
const path = require('path');

const DIST = 'F:/Seen/web/vue-project/dist';
const BACKEND = 'http://127.0.0.1:8001';
const PORT = 5173;

const MIME = {
  '.html': 'text/html', '.js': 'application/javascript', '.css': 'text/css',
  '.json': 'application/json', '.png': 'image/png', '.jpg': 'image/jpeg',
  '.svg': 'image/svg+xml', '.ico': 'image/x-icon', '.webp': 'image/webp',
};

// 可压缩的 MIME 类型
const COMPRESSIBLE = ['text/html', 'application/javascript', 'text/css', 'application/json'];

function serveStatic(filePath, req, res) {
  const ext = path.extname(filePath);
  const contentType = MIME[ext] || 'application/octet-stream';
  const acceptEncoding = req.headers['accept-encoding'] || '';

  const headers = { 'Content-Type': contentType };

  // 开启 Gzip
  if (COMPRESSIBLE.includes(contentType) && acceptEncoding.includes('gzip')) {
    headers['Content-Encoding'] = 'gzip';
    res.writeHead(200, headers);
    fs.createReadStream(filePath).pipe(zlib.createGzip()).pipe(res);
  } else {
    res.writeHead(200, headers);
    fs.createReadStream(filePath).pipe(res);
  }
}

http.createServer((req, res) => {
  // API / uploads -> 反向代理到后端
  if (req.url.startsWith('/api/') || req.url.startsWith('/uploads/')) {
    const options = {
      hostname: '127.0.0.1',
      port: 8001,
      path: req.url,
      method: req.method,
      headers: { ...req.headers, host: '127.0.0.1:8001' },
    };
    const proxy = http.request(options, (proxyRes) => {
      res.writeHead(proxyRes.statusCode, proxyRes.headers);
      proxyRes.pipe(res);
    });
    proxy.on('error', () => { res.writeHead(502); res.end('502 Bad Gateway'); });
    req.pipe(proxy);
    return;
  }

  // 静态文件
  let filePath = path.join(DIST, req.url === '/' ? 'index.html' : req.url);

  // SPA: 找不到文件就返回 index.html
  if (!fs.existsSync(filePath) || fs.statSync(filePath).isDirectory()) {
    filePath = path.join(DIST, 'index.html');
  }

  serveStatic(filePath, req, res);
}).listen(PORT, '0.0.0.0', () => {
  console.log(`✅ Seen server running on http://0.0.0.0:${PORT} (gzip enabled)`);
});
