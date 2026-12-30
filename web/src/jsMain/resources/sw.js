// Garde l'appli dans le téléphone pour qu'elle s'ouvre sans Internet.
// VERSION est remplacée à chaque publication : le changement fait apparaître le bouton « Mettre à jour ».
const VERSION = '__VERSION__';
const CACHE = 'appli-vin-' + VERSION;
// Le lecteur d'étiquettes (23 Mo) ne change presque jamais : gardé à part, il n'est pas retéléchargé à chaque mise à jour.
const LECTURE = 'appli-vin-lecture-1';
const FICHIERS = [
  './', 'index.html', 'style.css', 'appli-vin.js', 'manifest.webmanifest',
  'icones/icone-180.png', 'icones/icone-192.png', 'icones/icone-512.png',
  'lecteur-worker.js', 'vendor/jszip.min.js',
  'vins-connus.tsv',
];
// Le lecteur d'étiquettes, celui de secours (Tesseract) et les photos des plats sont gardés dès leur premier affichage.

self.addEventListener('install', (e) => {
  e.waitUntil(caches.open(CACHE).then((c) => c.addAll(FICHIERS)));
});

self.addEventListener('message', (e) => {
  if (e.data === 'activer') self.skipWaiting();
});

self.addEventListener('activate', (e) => {
  e.waitUntil(
    caches.keys()
      .then((cles) => Promise.all(cles.filter((k) => k.startsWith('appli-vin-') && k !== CACHE && k !== LECTURE).map((k) => caches.delete(k))))
      .then(() => self.clients.claim())
  );
});

self.addEventListener('fetch', (e) => {
  if (e.request.method !== 'GET' || new URL(e.request.url).origin !== self.location.origin) return;
  e.respondWith(
    caches.match(e.request, { ignoreSearch: true }).then((r) => r || fetch(e.request).then((rep) => {
      const chemin = new URL(e.request.url).pathname;
      if (rep.ok && chemin.match(/\/(vendor|plats)\//)) {
        const copie = rep.clone();
        caches.open(chemin.includes('/vendor/lecture/') ? LECTURE : CACHE).then((c) => c.put(e.request, copie));
      }
      return rep;
    }))
  );
});
