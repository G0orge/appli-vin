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
