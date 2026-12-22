// Sert web/site (construit par assembler.sh) pendant les tests.
const http = require('http'), fs = require('fs'), path = require('path');
const racine = path.resolve(__dirname, '../site');
const types = { '.js': 'text/javascript', '.html': 'text/html', '.css': 'text/css', '.jpg': 'image/jpeg', '.png': 'image/png',
  '.webmanifest': 'application/json', '.tsv': 'text/plain' };
http.createServer((q, r) => {
  let f = path.join(racine, decodeURIComponent(new URL(q.url, 'http://x').pathname));
  if (f.endsWith(path.sep)) f += 'index.html';
  fs.readFile(f, (erreur, contenu) => {
    if (erreur) { r.writeHead(404); r.end(); return; }
    r.writeHead(200, { 'content-type': types[path.extname(f)] || 'application/octet-stream' });
    r.end(contenu);
  });
}).listen(8126, '127.0.0.1');
