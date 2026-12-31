# Appli Vin

Application **gratuite et hors ligne** pour gérer sa cave à vin, sur Android et sur iPhone ([appli web installable](web/README.md)) :

1. **Scanner l'étiquette** : le texte est lu sur le téléphone (modèles libres PP-OCRv6, complétés sur Android par ML Kit de Google, sans Internet, sans clé, sans abonnement).
2. **Identifier la bouteille** : domaine, appellation, couleur et millésime, reconnus grâce à une base de plus de 950 appellations (France, Europe, États-Unis) et d'une liste d'environ 9 000 domaines français, intégrées à l'appli. Tout reste modifiable à la main.
3. **Savoir quand l'ouvrir** : trop jeune (et combien d'années attendre), prêt, à son apogée, à boire vite.
   L'appli signale les vins qui arrivent à leur apogée ou qu'il faut boire bientôt : en haut de Ma cave et, sur Android, par une notification même quand elle est fermée.
4. **Savoir avec quoi le servir** : accords mets-vins, plats à éviter, température et carafage.
5. **Gérer sa cave** : chaque vin garde sa photo d'étiquette et son nombre de bouteilles (+ / −). Les vins à boire en premier sont en haut de la liste.
6. **Voir sa cave en 3D** : on construit ses casiers (rangée par rangée : bouteilles côte à côte, couches empilées, profondeur), on y range ses bouteilles (une par une, ou l'appli choisit les places), et celles qu'on cherche passent au vert.

## Installer sur le téléphone

**Première fois** : sur le téléphone, ouvre la page [Releases](https://github.com/G0orge/appli-vin/releases/latest), touche `appli-vin.apk`, puis ouvre le fichier téléchargé et autorise l'installation.

**Ensuite** : l'appli vérifie seule à l'ouverture s'il existe une nouvelle version. Si oui, un bouton doré « Mettre à jour » apparaît en haut. Le menu ⋮ permet aussi de lancer la vérification à la main. La cave est conservée.

## Branches et publication

- `sans-cle-et-cave` : la branche de travail. Tout ce qui y est fusionné est **publié aussitôt**, sur Android (Release) et sur iPhone (site).
- `main` : la page d'accueil du dépôt, remise au même point après chaque publication. Elle ne publie rien.
- `gh-pages` : le site iPhone, fabriqué par la CI. Ne pas la modifier à la main.

Une demande de fusion vers `sans-cle-et-cave` lance tous les tests sans rien publier.

## Organisation du code

- `vin-core/` : logique pure Kotlin, testée sans Android : base d'appellations (`BaseAppellations.kt`), familles d'accords (`Styles.kt`, `Gouts.kt`), recherche par plat (`RechercheParPlat.kt`), reconnaissance du texte (`Reconnaissance.kt`, `Producteurs.kt`), calcul de garde (`Garde.kt`), tri de la cave (`Cave.kt`), casiers et places (`Casiers.kt`), dessin et animation de la cave en 3D (`Cave3D.kt`).
- `web/` : la même appli pour iPhone, qui compile `vin-core` en JavaScript.
- `app/` : application Android (Jetpack Compose) : appareil photo, lecture de l'étiquette, écrans cave, fiche, mets & vins et statistiques, sauvegarde locale, mise à jour depuis GitHub.

Tests, tous lancés par la CI :

- cœur : `./gradlew :vin-core:test` ;
- écrans Android et enregistrement de la cave, sans téléphone : `./gradlew :app:testDebugUnitTest` ;
- écrans iPhone et accessibilité, dans un navigateur : `web/assembler.sh`, puis `npm ci && npx playwright test` dans `web/tests/`.

## Limites

- Les conseils de garde et d'accords sont ceux de l'**appellation** (ajustés pour les seconds vins et les grands formats) : un grand cru et un vin simple de la même appellation ont la même fenêtre. Pour une cuvée précise, saisis ta propre fenêtre « Prêt dès / À boire avant » dans la fiche.
- Une appellation absente de la base ne sera pas reconnue : choisis la plus proche à la main, ou ajoute-la dans `BaseAppellations.kt`.
- La cave est stockée sur le téléphone uniquement (sauvegarde .zip à faire depuis le menu, par exemple vers Google Drive).
