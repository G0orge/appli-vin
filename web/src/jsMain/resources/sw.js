// Garde l'appli dans le téléphone pour qu'elle s'ouvre sans Internet.
// VERSION est remplacée à chaque publication : le changement fait apparaître le bouton « Mettre à jour ».
const VERSION = '__VERSION__';
const CACHE = 'appli-vin-' + VERSION;
const FICHIERS = [
  './', 'index.html', 'style.css', 'appli-vin.js', 'manifest.webmanifest',
  'icones/icone-180.png', 'icones/icone-192.png', 'icones/icone-512.png',
  'vendor/tesseract.min.js', 'vendor/worker.min.js', 'vendor/fra.traineddata.gz', 'vendor/jszip.min.js',
  'vins-connus.tsv',
];
// Le moteur de lecture (3 variantes selon le téléphone) et les photos des plats sont gardés dès leur premier affichage.

self.addEventListener('install', (e) => {
  e.waitUntil(caches.open(CACHE).then((c) => c.addAll(FICHIERS)));
});

self.addEventListener('message', (e) => {
  if (e.data === 'activer') self.skipWaiting();
});

self.addEventListener('activate', (e) => {
  e.waitUntil(
    caches.keys()
      .then((cles) => Promise.all(cles.filter((k) => k.startsWith('appli-vin-') && k !== CACHE).map((k) => caches.delete(k))))
      .then(() => self.clients.claim())
  );
});

self.addEventListener('fetch', (e) => {
  if (e.request.method !== 'GET' || new URL(e.request.url).origin !== self.location.origin) return;
  e.respondWith(
    caches.match(e.request, { ignoreSearch: true }).then((r) => r || fetch(e.request).then((rep) => {
      if (rep.ok && new URL(e.request.url).pathname.match(/\/(vendor|plats)\//)) {
        const copie = rep.clone();
        caches.open(CACHE).then((c) => c.put(e.request, copie));
      }
      return rep;
    }))
  );
});
