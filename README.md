# Appli Vin

Application Android **gratuite et hors ligne** pour gérer sa cave à vin :

1. **Scanner l'étiquette** : le texte est lu sur le téléphone (ML Kit de Google, sans Internet, sans clé, sans abonnement).
2. **Identifier la bouteille** : domaine, appellation, couleur et millésime, reconnus grâce à une base de près de 200 appellations intégrée à l'appli (France surtout, plus quelques classiques d'Italie, d'Espagne et d'ailleurs). Tout reste modifiable à la main.
3. **Savoir quand l'ouvrir** : trop jeune (et combien d'années attendre), prêt, à son apogée, à boire vite.
4. **Savoir avec quoi le servir** : accords mets-vins, plats à éviter, température et carafage.
5. **Gérer sa cave** : chaque vin garde sa photo d'étiquette et son nombre de bouteilles (+ / −). Les vins à boire en premier sont en haut de la liste.

## Installer sur le téléphone

**Première fois** : sur le téléphone, ouvre la page [Releases](https://github.com/G0orge/appli-vin/releases/latest), touche `appli-vin.apk`, puis ouvre le fichier téléchargé et autorise l'installation.

**Ensuite** : l'appli vérifie seule à l'ouverture s'il existe une nouvelle version. Si oui, un bandeau « Nouvelle version disponible » apparaît : touche **Installer**. Le bouton « Mise à jour » en haut de la cave lance la vérification à la main. La cave est conservée.

Chaque envoi de code sur GitHub compile l'appli et publie automatiquement une nouvelle version.

## Organisation du code

- `vin-core/` : logique pure Kotlin, testée sans Android : base d'appellations (`BaseAppellations.kt`), familles d'accords (`Styles.kt`), reconnaissance du texte (`Reconnaissance.kt`), calcul de garde (`Garde.kt`), tri de la cave (`Cave.kt`).
- `app/` : application Android (Jetpack Compose) : appareil photo, lecture ML Kit, écrans cave et fiche, sauvegarde locale.

## Limites

- Les conseils de garde et d'accords sont ceux de l'**appellation** : un grand cru et un vin simple de la même appellation ont la même fenêtre. Ce sont des repères, pas des cotes.
- Une appellation absente de la base ne sera pas reconnue : choisis la plus proche à la main, ou ajoute-la dans `BaseAppellations.kt`.
- La cave est stockée sur le téléphone uniquement (pas de sauvegarde en ligne pour l'instant).
