// Les gestes de tous les jours, de l'écran jusqu'à la cave enregistrée dans le navigateur.
const { test, expect } = require('@playwright/test');
const axe = require.resolve('axe-core');

const pauillac = { id: 'p', ajouteeLe: 1, producteur: 'Château Lynch-Bages', appellationId: 'PAUILLAC-ROUGE', millesime: 2015,
  quantite: 2, contenance: '75 cl', notesDomaine: 'Cinquième cru classé' };
const chablis = { id: 'c', ajouteeLe: 2, producteur: 'William Fèvre', appellationId: 'CHABLIS-BLANC', millesime: 2020, quantite: 5, contenance: '75 cl' };
const beaucoup = Array.from({ length: 12 }, (_, i) => ({ ...chablis, id: 'n' + i, producteur: 'Domaine ' + i, noteSur100: 90,
  couleurPerso: ['ROUGE', 'BLANC', 'ROSE'][i % 3], emplacement: ['Casier 1', 'Casier 2, étagère du haut', ''][i % 3] }));

const ecrire = (page, valeurs) => page.evaluate(v => new Promise((ok, ko) => {
  const r = indexedDB.open('appli-vin', 1);
  r.onerror = ko;
  r.onsuccess = () => {
    const t = r.result.transaction('cave', 'readwrite');
    for (const cle in v) t.objectStore('cave').put(v[cle], cle);
    t.oncomplete = () => { r.result.close(); ok(); };
  };
}), valeurs);

const lire = page => page.evaluate(() => new Promise(ok => {
  const r = indexedDB.open('appli-vin', 1);
  r.onsuccess = () => {
    const q = r.result.transaction('cave').objectStore('cave').get('cave.json');
    q.onsuccess = () => { r.result.close(); ok(q.result); };
  };
}));
const cave = async page => JSON.parse(await lire(page));

async function ouvrir(page, valeurs) {
  // Les tests n'envoient rien à Sentry.
  await page.route(/sentry\.io/, r => r.abort());
  await page.addInitScript(() => localStorage.setItem('derniereSauvegarde', String(Date.now())));
  await page.goto('/');
  await page.locator('.onglet').first().waitFor();
  await ecrire(page, valeurs);
  await page.reload();
}
const avecCave = (page, c = [pauillac, chablis]) => ouvrir(page, { 'cave.json': JSON.stringify(c) });
const champ = (page, nom) => page.getByLabel(nom, { exact: true });
const modifier = async page => {
  await page.locator('.vin', { hasText: 'Lynch-Bages' }).locator('.vin-titre').click();
  await page.locator('.actions').getByText('Modifier').click();
};

test('modifier une fiche enregistre la cave sans toucher au reste', async ({ page }) => {
  await avecCave(page);
  await modifier(page);
  await champ(page, 'Domaine / château / cuvée').fill('Château Lynch-Moussas');
  await champ(page, 'Note perso').fill('Rangée du bas');
  await page.locator('.actions').getByText('Enregistrer').click();
  await expect.poll(async () => (await cave(page)).find(b => b.id === 'p').producteur).toBe('Château Lynch-Moussas');
  const [p, c] = await cave(page);
  expect(p).toMatchObject({ ...pauillac, producteur: 'Château Lynch-Moussas', note: 'Rangée du bas' });
  expect(c).toMatchObject(chablis);
});

// Une étiquette dessinée, lue par le vrai lecteur : la fiche doit s'ouvrir toute remplie après une seule photo.
async function scanner(page) {
  await avecCave(page);
  const etiquette = await page.evaluate(() => {
    const t = Object.assign(document.createElement('canvas'), { width: 1000, height: 1200 });
    const c = t.getContext('2d');
    c.fillStyle = '#fff'; c.fillRect(0, 0, 1000, 1200);
    c.fillStyle = '#000'; c.textAlign = 'center'; c.font = '64px serif';
    ['CHÂTEAU PONTET-CANET', '2016', 'PAUILLAC'].forEach((l, i) => c.fillText(l, 500, 350 + i * 200));
    return t.toDataURL('image/png').split(',')[1];
  });
  await page.getByText('Ajouter', { exact: true }).click();
  const choix = page.waitForEvent('filechooser');
  await page.getByText('Depuis une photo').click();
  await (await choix).setFiles({ name: 'etiquette.png', mimeType: 'image/png', buffer: Buffer.from(etiquette, 'base64') });
  await expect(champ(page, 'Domaine / château / cuvée')).toHaveValue(/Pontet.Canet/i, { timeout: 60_000 });
  await page.locator('.actions').getByText('Enregistrer').click();
  await expect.poll(async () => (await cave(page)).length).toBe(3);
  expect((await cave(page))[2]).toMatchObject({ appellationId: 'PAUILLAC-ROUGE', millesime: 2016, photo: expect.any(String) });
}

test('une seule photo de l\'étiquette ouvre directement la fiche', async ({ page }) => {
  const secours = [];
  page.on('request', (r) => { if (r.url().includes('tesseract')) secours.push(r.url()); });
  await scanner(page);
  expect(secours).toEqual([]);
});

test('le lecteur de secours prend la suite si le premier ne démarre pas', async ({ page }) => {
  await page.route('**/lecture.onnx', (r) => r.abort());
  await scanner(page);
});

test('après deux lectures interrompues, le lecteur de secours est choisi', async ({ page }) => {
  const modeles = [];
  page.on('request', (r) => { if (r.url().includes('/vendor/lecture/')) modeles.push(r.url()); });
  await page.addInitScript(() => localStorage.setItem('lecteurEssais', '2'));
  await scanner(page);
  expect(modeles).toEqual([]);
});

test('ranger une bouteille puis la retrouver par son emplacement', async ({ page }) => {
  await avecCave(page);
  await page.locator('.vin', { hasText: 'Lynch-Bages' }).locator('.vin-titre').click();
  await page.getByText('Noter l\'emplacement').click();
  await champ(page, 'Emplacement').fill('Casier 2');
  await page.getByText('Ranger ici').click();
  await expect.poll(async () => (await cave(page))[0].emplacement).toBe('Casier 2');
  expect((await cave(page))[0]).toMatchObject(pauillac);
  await page.locator('.lien-retour').click();
  await page.locator('input[type=search]').fill('casier 2');
  await expect(page.locator('.vin')).toHaveCount(1);
  await expect(page.locator('.vin')).toContainText('Lynch-Bages');
  // L'emplacement déjà utilisé est proposé pour les autres vins.
  await page.locator('input[type=search]').fill('');
  await page.locator('.vin', { hasText: 'Fèvre' }).locator('.vin-titre').click();
  await page.locator('.actions').getByText('Modifier').click();
  await page.getByRole('button', { name: 'Casier 2', exact: true }).click();
  await page.locator('.actions').getByText('Enregistrer').click();
  await expect.poll(async () => (await cave(page)).map(b => b.emplacement)).toEqual(['Casier 2', 'Casier 2']);
  await page.locator('.lien-retour').click();
  await page.locator('.trier').click();
  await page.getByRole('button', { name: 'Emplacement', exact: true }).click();
  await expect(page.locator('.groupe')).toHaveText(['CASIER 2 · 7 BOUTEILLES']);
});

test('quitter une saisie sans l\'enregistrer demande confirmation', async ({ page }) => {
  await avecCave(page);
  await modifier(page);
  await champ(page, 'Domaine / château / cuvée').fill('Brouillon');
  await page.locator('.lien-retour').click();
  await page.getByText('Quitter sans enregistrer').click();
  await expect(page.locator('h1')).toContainText('Ma cave');
  expect(await lire(page)).not.toContain('Brouillon');
});

test('ajouter une bouteille à la main', async ({ page }) => {
  await avecCave(page);
  await page.locator('.fab').click();
  await page.getByText('Saisir à la main').click();
  await champ(page, 'Domaine / château / cuvée').fill('Domaine Tempier');
  await page.locator('.actions').getByText('Enregistrer').click();
  await expect.poll(async () => (await cave(page)).length).toBe(3);
});

test('une cave abîmée est remplacée par la dernière copie', async ({ page }) => {
  await ouvrir(page, { 'cave.json': '[{"id":"p", CASSE', ['cave-version-' + (Date.now() - 864e5) + '.json']: JSON.stringify([pauillac]) });
  await expect(page.getByRole('dialog')).toContainText('copie');
  expect(await cave(page)).toMatchObject([pauillac]);
});

test('la vue compacte est retenue', async ({ page }) => {
  await avecCave(page);
  await page.locator('.trier').click();
  await page.getByText('Vue compacte').click();
  await expect(page.locator('.compact')).toHaveCount(2);
  await page.reload();
  await expect(page.locator('.compact')).toHaveCount(2);
});

// ---- Cave en 3D
const enPlace = [{ ...pauillac, places: ['s:0:0:0', 's:1:2:0'], emplacement: 'Salon, rangées 1 et 2' }, { ...chablis, places: ['s:0:1:0'], emplacement: 'Salon, rangée 1' }];
const avec3D = async (page, c = enPlace, casiers = 's\t4\t6\t1\tSalon') => {
  await ouvrir(page, { 'cave.json': JSON.stringify(c), 'casiers.txt': casiers });
  await page.locator('.onglet', { hasText: 'Cave 3D' }).click();
  await page.waitForTimeout(1600);
};
/** Combien de points de la toile sont du vert des bouteilles cherchées. */
const vert = page => page.locator('.toile-cave').evaluate(t => {
  const d = t.getContext('2d').getImageData(0, 0, t.width, t.height).data;
  let n = 0;
  for (let i = 0; i < d.length; i += 4) if (d[i + 3] > 200 && d[i + 1] > 90 && d[i + 1] > d[i] * 1.8 && d[i + 1] > d[i + 2] * 1.25) n++;
  return n;
});

test('construire sa cave puis y ranger une bouteille', async ({ page }) => {
  await avecCave(page);
  await page.locator('.onglet', { hasText: 'Cave 3D' }).click();
  await page.getByText('Construire ma cave').click();
  await champ(page, 'Nom').fill('Cave du salon');
  await page.getByRole('button', { name: 'Rangées : une de moins' }).click();
  await expect(page.getByText('24 places')).toBeVisible();
  await page.getByText('Construire', { exact: true }).click();
  await page.getByText('7 bouteilles à ranger').click();
  await page.getByRole('dialog').getByText('Lynch-Bages').click();
  await page.getByText('Une par une').click();
  await page.waitForTimeout(1600);
  // Le milieu de la toile tombe entre deux rangées : on descend jusqu'à toucher une place.
  const toile = page.locator('.toile-cave');
  for (let y = 0.4; y < 0.7 && !(await cave(page))[0].places; y += 0.03) {
    const { width, height } = await toile.boundingBox();
    await toile.click({ position: { x: width / 2, y: height * y } });
    await page.waitForTimeout(80);
  }
  const p = (await cave(page))[0];
  expect(p.places).toHaveLength(1);
  expect(p.emplacement).toMatch(/^Cave du salon, rangée [23]$/);
  await expect(page.locator('.panneau-cave')).toContainText('Encore 1 bouteille');
  // Le casier et la place survivent à la fermeture de l'appli.
  await page.reload();
  await page.locator('.onglet', { hasText: 'Cave 3D' }).click();
  await expect(toile).toHaveAttribute('aria-label', /^Cave du salon en 3D : 1 bouteille sur 24 places/);
});

test('les bouteilles cherchées passent au vert, puis reprennent leur couleur', async ({ page }) => {
  await avec3D(page);
  expect(await vert(page)).toBe(0);
  await page.locator('input[type=search]').fill('lynch');
  await expect(page.locator('.resultat-cave')).toHaveText('2 bouteilles en vert.');
  await expect.poll(() => vert(page)).toBeGreaterThan(500);
  await page.locator('input[type=search]').fill('');
  await expect.poll(() => vert(page)).toBe(0);
});

test('retrouver un vin en 3D depuis sa fiche, puis le sortir de sa place', async ({ page }) => {
  await avec3D(page);
  await page.locator('.onglet', { hasText: 'Ma cave' }).click();
  await page.locator('.vin', { hasText: 'Lynch-Bages' }).locator('.vin-titre').click();
  await page.getByText('Voir dans la cave 3D').click();
  await expect(page.locator('.panneau-cave')).toContainText('Rangée 1, place 1 · 2 bouteilles de ce vin ici');
  await expect.poll(() => vert(page)).toBeGreaterThan(500);
  await page.locator('.panneau-cave').getByText('Sortir').click();
  await page.getByText('Sortir de la cave').click();
  await expect.poll(async () => (await cave(page))[0].quantite).toBe(1);
  expect((await cave(page))[0]).toMatchObject({ places: ['s:1:2:0'], emplacement: 'Salon, rangée 2' });
  expect((await cave(page))[1]).toMatchObject(enPlace[1]);
});

test('glisser fait tourner la cave sans rien toucher', async ({ page }) => {
  await avec3D(page);
  const image = () => page.locator('.toile-cave').evaluate(t => t.toDataURL().length);
  const avant = await image();
  const c = await page.locator('.toile-cave').boundingBox();
  await page.mouse.move(c.x + 200, c.y + 120);
  await page.mouse.down();
  await page.mouse.move(c.x + 60, c.y + 120, { steps: 6 });
  await page.mouse.up();
  await page.waitForTimeout(200);
  expect(await image()).not.toBe(avant);
  await expect(page.locator('.panneau-cave')).toBeEmpty();
  await expect(page.getByRole('dialog')).toHaveCount(0);
});

test('ranger douze bouteilles d\'un coup, annuler, puis tout ranger', async ({ page }) => {
  await avec3D(page, [{ ...pauillac, quantite: 12 }, chablis]);
  const places = async () => (await cave(page)).map(b => (b.places || []).length);
  await page.getByText('17 bouteilles à ranger').click();
  await page.getByRole('dialog').getByText('Lynch-Bages').click();
  await page.getByText('Choisir pour moi').click();
  await expect(page.locator('.panneau-cave')).toContainText('12 bouteilles rangées');
  await expect(page.locator('.toile-cave')).toHaveAttribute('aria-label', /12 en vert/);
  await expect.poll(places).toEqual([12, 0]);
  expect((await cave(page))[0].emplacement).toBe('Salon, rangées 1 et 2');
  await page.locator('.panneau-cave').getByText('Annuler').click();
  await expect.poll(places).toEqual([0, 0]);
  expect((await cave(page)).map(b => b.emplacement)).toEqual(['', '']);
  // Toucher une seule place suffit pour les douze.
  await page.waitForTimeout(1200);
  const { width, height } = await page.locator('.toile-cave').boundingBox();
  for (let y = 0.4; y < 0.7 && !(await places())[0]; y += 0.03) {
    await page.locator('.toile-cave').click({ position: { x: width / 2, y: height * y } });
    await page.waitForTimeout(80);
  }
  expect(await places()).toEqual([12, 0]);
  await page.locator('.panneau-cave').getByText('OK').click();
  await page.locator('.panneau-cave').getByText('Annuler').waitFor({ state: 'detached' });
  await page.getByText('5 bouteilles à ranger').click();
  await page.getByRole('dialog').getByText('Fèvre').click();
  await page.getByText('Choisir pour moi').click();
  await expect.poll(places).toEqual([12, 5]);
});

test('tout ranger en un geste', async ({ page }) => {
  await avec3D(page, [{ ...pauillac, quantite: 12 }, { ...chablis, quantite: 18 }]);
  await page.getByText('30 bouteilles à ranger').click();
  await page.getByText('Tout ranger pour moi').click();
  await expect(page.locator('.panneau-cave')).toContainText('24 bouteilles rangées');
  await expect(page.locator('.panneau-cave')).toContainText('6 bouteilles restent à ranger');
  await expect.poll(async () => (await cave(page)).map(b => b.places.length)).toEqual([12, 12]);
});

test('régler une seule rangée : couches empilées, bouteilles vues par le fond', async ({ page }) => {
  await avec3D(page);
  await page.getByText('Modifier ce casier').click();
  await page.getByText('Les fonds de bouteille').click();
  await page.getByRole('button', { name: 'R3', exact: true }).click();
  const plus = nom => page.getByRole('button', { name: nom + ' : une de plus' }).click();
  await plus('Couches empilées'); await plus('Couches empilées'); await plus('Bouteilles en profondeur');
  await page.getByRole('button', { name: 'Toutes', exact: true }).click();
  await expect(page.locator('.reglage-casier', { hasText: 'Couches' })).toContainText('1 à 3');
  await expect(page.getByText('54 places')).toBeVisible();
  await page.getByText('Enregistrer', { exact: true }).click();
  await expect(page.locator('.toile-cave')).toHaveAttribute('aria-label', /3 bouteilles sur 54 places/);
  // Les bouteilles déjà rangées n'ont pas bougé, et tout se retrouve à la réouverture.
  expect((await cave(page))[0]).toMatchObject(enPlace[0]);
  await page.reload();
  await page.locator('.onglet', { hasText: 'Cave 3D' }).click();
  await expect(page.locator('.toile-cave')).toHaveAttribute('aria-label', /3 bouteilles sur 54 places/);
});

test('supprimer un casier garde les bouteilles', async ({ page }) => {
  await avec3D(page);
  await page.getByText('Modifier ce casier').click();
  await page.getByText('Supprimer ce casier').click();
  await page.getByText('Supprimer le casier').click();
  await expect(page.getByText('Construire ma cave')).toBeVisible();
  await expect.poll(async () => (await cave(page)).map(b => [b.quantite, b.places, b.emplacement])).toEqual([[2, undefined, ''], [5, undefined, '']]);
});

const annee = new Date().getFullYear();
const aBoire = { ...chablis, id: 'v', producteur: 'Domaine Pressé', boireDes: annee - 5, boireAvant: annee + 1 };
const apogee = { ...chablis, id: 'a', producteur: 'Domaine Prêt', boireDes: annee, boireAvant: annee + 3 };
const aGarder = { ...chablis, id: 'g', producteur: 'Domaine Jeune', boireDes: annee + 5, boireAvant: annee + 20 };

test('les vins à boire bientôt sont signalés, jusqu\'à ce qu\'on ferme le bandeau', async ({ page }) => {
  await avecCave(page, [aBoire, apogee, aGarder]);
  await expect(page.locator('.alerte')).toHaveText([/1 vin à boire bientôt/, /1 vin arrive à son apogée cette année/]);
  await page.locator('.alerte').first().click();
  await expect(page.locator('.vin-domaine')).toHaveText(['Domaine Pressé']);
  await expect(page.locator('.alertes')).toHaveCount(0);
  await page.locator('.pastille-filtre').click();
  await page.locator('.alertes-fermer').click();
  await expect(page.locator('.alertes')).toHaveCount(0);
  await page.reload();
  await expect(page.locator('.vin')).toHaveCount(3);
  await expect(page.locator('.alertes')).toHaveCount(0);
});

test('« Ajouter » s\'efface en descendant et revient en remontant', async ({ page }) => {
  await avecCave(page, beaucoup);
  await expect(page.locator('.vin')).toHaveCount(12);
  await page.mouse.wheel(0, 600);
  await expect(page.locator('.fab')).toHaveClass(/efface/);
  await page.mouse.wheel(0, -200);
  await expect(page.locator('.fab')).not.toHaveClass(/efface/);
});

test('au clavier : ouvrir une fiche, fermer une fenêtre', async ({ page }) => {
  await avecCave(page);
  await page.getByRole('button', { name: /Lynch-Bages/ }).focus();
  await page.keyboard.press('Enter');
  await expect(page.locator('h1')).toContainText('Ma bouteille');
  await page.locator('.lien-retour').click();
  await page.locator('.fab').click();
  await expect(page.getByRole('dialog')).toBeVisible();
  await page.keyboard.press('Escape');
  await expect(page.getByRole('dialog')).toHaveCount(0);
  await expect(page.locator('.fab')).toBeFocused();
});

test('rien ne déborde sur un petit téléphone', async ({ page }) => {
  await page.setViewportSize({ width: 320, height: 568 });
  await avecCave(page);
  const deborde = () => page.evaluate(() => document.documentElement.scrollWidth - innerWidth);
  expect(await deborde()).toBeLessThanOrEqual(0);
  await modifier(page);
  expect(await deborde()).toBeLessThanOrEqual(0);
  await avec3D(page);
  expect(await deborde()).toBeLessThanOrEqual(0);
});

// Contrastes, noms des boutons, rôles : contrôle automatique sur chaque écran.
const ecrans = {
  'Ma cave': async page => {},
  'alertes': async page => { await ecrire(page, { 'cave.json': JSON.stringify([aBoire, apogee, aGarder]) }); await page.reload(); await page.locator('.alertes').waitFor(); },
  'tri ouvert': async page => { await page.locator('.trier').click(); await page.getByText('Rosé', { exact: true }).click(); },
  'fiche': async page => { await page.locator('.vin-titre').first().click(); await page.locator('.resume-garde').waitFor(); },
  'édition': async page => { await page.locator('.vin-titre').first().click(); await page.locator('.actions').getByText('Modifier').click();
    await page.getByText('Plus de détails').click(); },
  'Statistiques': async page => { await page.locator('.onglet', { hasText: 'Statistiques' }).click(); },
  'Cave 3D vide': async page => { await page.locator('.onglet', { hasText: 'Cave 3D' }).click(); },
  'Cave 3D': async page => { await avec3D(page, enPlace, 's\t4\t6\t1\tSalon\nk\t2\t3\t2\tCellier'); await page.locator('input[type=search]').fill('lynch'); },
  'construction': async page => { await avec3D(page); await page.getByText('Modifier ce casier').click(); await page.getByRole('button', { name: 'R2', exact: true }).click(); },
  'Mets & vins': async page => { await page.locator('.onglet', { hasText: 'Mets' }).click(); await page.locator('input[type=search]').fill('gigot'); },
};
for (const [nom, aller] of Object.entries(ecrans)) {
  test('accessibilité : ' + nom, async ({ page }) => {
    await avecCave(page, beaucoup);
    await aller(page);
    await page.waitForTimeout(400);
    await page.addScriptTag({ path: axe });
    const fautes = await page.evaluate(async () => (await axe.run({ runOnly: ['wcag2a', 'wcag2aa', 'wcag21aa'] })).violations
      .map(v => `${v.id} : ${v.nodes.slice(0, 4).map(n => n.html.slice(0, 130) + ' ' + (n.any[0]?.message || '')).join(' | ')}`));
    expect(fautes).toEqual([]);
  });
}
