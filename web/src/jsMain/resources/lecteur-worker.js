// Lecture d'étiquettes à côté de l'écran, pour ne pas le figer : un premier modèle trouve les lignes de texte, un second les lit.
// Modèles PP-OCRv6 et ONNX Runtime, fournis avec l'appli (voir web/lecture/LISEZMOI.md). Tout se fait sur le téléphone.
const DOSSIER = 'vendor/lecture/';
importScripts(DOSSIER + 'ort.wasm.min.js');
/** Côté de l'image donnée au premier modèle, seuils « c'est du texte », marge ajoutée autour des lignes, confiance minimale. */
const reglages = { cote: 960, seuil: 0.3, seuilBoite: 0.5, marge: 1.5, confiance: 0.5 };
let det, rec, dico;

onmessage = async ({ data }) => {
  try {
    if (data.type === 'charger') { await charger(); postMessage({ type: 'pret' }); }
    else postMessage({ type: 'lu', ...(await lire(data.image)) });
  } catch (e) { postMessage({ type: 'erreur', message: String(e && e.message || e) }); }
};

async function charger() {
  ort.env.wasm.numThreads = 1;
  const moteur = new URL(DOSSIER + 'ort-wasm-simd-threaded', self.location.href).href;
  ort.env.wasm.wasmPaths = { mjs: moteur + '.js', wasm: moteur + '.wasm' };
  const options = { executionProviders: ['wasm'], graphOptimizationLevel: 'all' };
  det = await ort.InferenceSession.create(DOSSIER + 'detection.onnx', options);
  rec = await ort.InferenceSession.create(DOSSIER + 'lecture.onnx', options);
  const reponse = await fetch(DOSSIER + 'caracteres.txt');
  if (!reponse.ok) throw new Error('caracteres.txt introuvable');
  dico = ['', ...(await reponse.text()).replace(/\r/g, '').replace(/\n$/, '').split('\n'), ' '];
}

const toile = (l, h) => { const t = new OffscreenCanvas(l, h); return [t, t.getContext('2d', { willReadFrequently: true })]; };

/** Image en nombres, couleurs dans l'ordre bleu, vert, rouge attendu par les modèles. */
function tenseur(pixels, l, h, moyenne, ecart) {
  const n = l * h, x = new Float32Array(3 * n);
  for (let c = 0; c < 3; c++) for (let i = 0; i < n; i++) x[c * n + i] = (pixels[4 * i + 2 - c] / 255 - moyenne[c]) / ecart[c];
  return new ort.Tensor('float32', x, [1, 3, h, l]);
}

async function lire(image) {
  const L = image.width, H = image.height;
  const e = Math.min(1, reglages.cote / Math.max(L, H));
  const l = Math.max(32, Math.round(L * e / 32) * 32), h = Math.max(32, Math.round(H * e / 32) * 32);
  const [, c] = toile(l, h);
  c.drawImage(image, 0, 0, l, h);
  const entree = tenseur(c.getImageData(0, 0, l, h).data, l, h, [0.485, 0.456, 0.406], [0.229, 0.224, 0.225]);
  const carte = Object.values(await det.run({ [det.inputNames[0]]: entree }))[0];
  const boites = trouverBoites(carte.data, l, h).map((b) => ({ ...b, sx: L / l, sy: H / h }));
  const lignes = [];
  for (const b of boites) { const r = await lireBoite(image, b); if (r && r.sur >= reglages.confiance) lignes.push(r); }
  return { lignes };
}

/** Taches de texte de la carte rendue par le premier modèle, entourées chacune d'un rectangle un peu élargi. */
function trouverBoites(p, l, h) {
  const vu = new Uint8Array(l * h), pile = new Int32Array(l * h), boites = [];
  for (let d = 0; d < l * h; d++) {
    if (vu[d] || p[d] <= reglages.seuil) continue;
    let haut = 0, n = 0, somme = 0; pile[haut++] = d; vu[d] = 1;
    const gauche = new Map(), droite = new Map();
    while (haut) {
      const i = pile[--haut], x = i % l, y = (i / l) | 0; n++; somme += p[i];
      if (!(gauche.get(y) <= x)) gauche.set(y, x);
      if (!(droite.get(y) >= x)) droite.set(y, x);
      for (let dy = -1; dy <= 1; dy++) for (let dx = -1; dx <= 1; dx++) {
        const X = x + dx, Y = y + dy, k = Y * l + X;
        if (X >= 0 && Y >= 0 && X < l && Y < h && !vu[k] && p[k] > reglages.seuil) { vu[k] = 1; pile[haut++] = k; }
      }
    }
    if (n < 12 || somme / n < reglages.seuilBoite) continue;
    const points = []; for (const [y, x] of gauche) points.push([x, y], [droite.get(y), y]);
    const r = rectangle(enveloppe(points));
    if (Math.min(r.l, r.h) < 3) continue;
    const m = r.l * r.h * reglages.marge / (2 * (r.l + r.h));
    boites.push({ ...r, l: r.l + 2 * m, h: r.h + 2 * m });
  }
  return boites;
}

/** Contour convexe d'un nuage de points. */
function enveloppe(pts) {
  pts.sort((a, b) => a[0] - b[0] || a[1] - b[1]);
  const tourne = (a, b, c) => (b[0] - a[0]) * (c[1] - a[1]) - (b[1] - a[1]) * (c[0] - a[0]);
  const demi = (suite) => {
    const o = [];
    for (const p of suite) { while (o.length > 1 && tourne(o.at(-2), o.at(-1), p) <= 0) o.pop(); o.push(p); }
    o.pop();
    return o;
  };
  return [...demi(pts), ...demi([...pts].reverse())];
}

/** Plus petit rectangle, penché ou non, autour d'un contour : centre, longueur dans le sens de lecture, hauteur, angle. */
function rectangle(e) {
  let mieux = null;
  for (let i = 0; i < e.length; i++) {
    const a = e[i], b = e[(i + 1) % e.length], t = Math.atan2(b[1] - a[1], b[0] - a[0]), c = Math.cos(t), s = Math.sin(t);
    let u0 = 1e9, u1 = -1e9, v0 = 1e9, v1 = -1e9;
    for (const [x, y] of e) { const u = x * c + y * s, v = y * c - x * s; u0 = Math.min(u0, u); u1 = Math.max(u1, u); v0 = Math.min(v0, v); v1 = Math.max(v1, v); }
    const aire = (u1 - u0 + 1) * (v1 - v0 + 1);
    if (!mieux || aire < mieux.aire) { const u = (u0 + u1) / 2, v = (v0 + v1) / 2; mieux = { aire, x: u * c - v * s, y: u * s + v * c, l: u1 - u0 + 1, h: v1 - v0 + 1, t }; }
  }
  let { x, y, l, h, t } = mieux || { x: 0, y: 0, l: 0, h: 0, t: 0 };
  while (t > Math.PI / 4) { t -= Math.PI / 2; [l, h] = [h, l]; }
  while (t <= -Math.PI / 4) { t += Math.PI / 2; [l, h] = [h, l]; }
  return { x, y, l, h, t };
}

/** Une ligne debout (collerette, bord d'étiquette) est lue dans les deux sens ; on garde le plus sûr. */
async function lireBoite(image, b) {
  let l = b.l * b.sx, h = b.h * b.sy, t = b.t;
  const x = (b.x + 0.5) * b.sx, y = (b.y + 0.5) * b.sy;
  const c = Math.abs(Math.cos(t)), s = Math.abs(Math.sin(t)), dx = (l * c + h * s) / 2, dy = (l * s + h * c) / 2;
  const essais = h > 1.5 * l ? [t - Math.PI / 2, t + Math.PI / 2] : [t];
  if (essais.length > 1) [l, h] = [h, l];
  let mieux = null;
  for (const angle of essais) { const r = await lireBande(image, x, y, l, h, angle); if (!mieux || r.sur > mieux.sur) mieux = r; }
  return mieux.texte ? { ...mieux, g: x - dx, h: y - dy, d: x + dx, b: y + dy } : null;
}

/** Redresse la ligne sur 48 points de haut, puis la lit : à chaque pas, la lettre la plus probable, sans les répétitions. */
async function lireBande(image, x, y, l, h, angle) {
  const H = 48, L = Math.min(2400, Math.max(48, Math.ceil(l * H / h / 8) * 8)), [, c] = toile(L, H);
  c.imageSmoothingQuality = 'high';
  c.setTransform(L / l, 0, 0, H / h, L / 2, H / 2); c.rotate(-angle); c.translate(-x, -y); c.drawImage(image, 0, 0);
  const sortie = Object.values(await rec.run({ [rec.inputNames[0]]: tenseur(c.getImageData(0, 0, L, H).data, L, H, [0.5, 0.5, 0.5], [0.5, 0.5, 0.5]) }))[0];
  const [, pas, n] = sortie.dims, p = sortie.data;
  let texte = '', somme = 0, nb = 0, avant = 0;
  for (let i = 0; i < pas; i++) {
    let k = 0, v = -1; for (let j = 0; j < n; j++) if (p[i * n + j] > v) { v = p[i * n + j]; k = j; }
    if (k && k !== avant) { texte += dico[k] ?? ''; somme += v; nb++; }
    avant = k;
  }
  return { texte: texte.trim(), sur: nb ? somme / nb : 0 };
}
