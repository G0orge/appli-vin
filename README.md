# Appli Vin

Application Android qui photographie l'étiquette d'une bouteille de vin et répond à trois questions :

1. **Quel vin est-ce ?** producteur, cuvée, appellation, millésime, couleur, cépages.
2. **Est-il prêt à boire ?** trop jeune (et combien d'années attendre), prêt, à son apogée, sur le déclin.
3. **Avec quoi le servir ?** accords mets-vins, plats à éviter, température et carafage.

L'analyse de la photo est faite par Claude (modèle `claude-opus-5-5`) avec une réponse JSON structurée.

## Organisation

- `vin-core/` : logique pure Kotlin (modèle de données, appel à l'API Anthropic). Testable sans Android.
- `app/` : application Android (Jetpack Compose) : prise de photo, réglages, écran de résultat.

## Essayer

**Sur le téléphone** : récupère l'APK dans l'onglet *Actions* de GitHub (dernière compilation, artefact `appli-vin-debug`), installe-le, puis dans *Réglages* colle une clé API créée sur [console.anthropic.com](https://console.anthropic.com).

**Avec Android Studio** : ouvre le dossier, laisse Gradle se synchroniser, lance l'application.

**Depuis un PC, sans Android** :

```bash
ANTHROPIC_API_KEY=sk-ant-... ./gradlew -PsansAndroid=true :vin-core:run --args=/chemin/photo.jpg
```

## Limites de cette première version

- La clé API est stockée sur le téléphone : très bien pour un usage perso, mais pour distribuer l'appli il faudra un petit serveur intermédiaire qui garde la clé.
- La fenêtre de garde est une estimation de sommelier (appellation, millésime, style du producteur), pas une base de données de cotes.
- Chaque analyse coûte quelques centimes d'API.

## Pistes pour la suite

- Historique / cave : garder les bouteilles scannées et rappeler quand les ouvrir.
- Mode « j'ai ce plat, quelle bouteille de ma cave ? ».
- Lecture du code-barres en complément de l'étiquette.
