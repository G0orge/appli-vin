# Appli web (iPhone)

La même appli que sur Android, en version web installable : on l'ouvre dans Safari, puis
**Partager → Sur l'écran d'accueil**. Gratuite, sans Mac ni compte Apple payant.

- Adresse : https://g0orge.github.io/appli-vin/
- Tout reste sur le téléphone (cave et photos dans le navigateur), fonctionne sans Internet.
- Lecture des étiquettes sur le téléphone avec les modèles libres PP-OCRv6 (`lecture/`, `lecteur-worker.js`) ;
  Tesseract, moins précis, sert de secours si le téléphone ne sait pas les faire tourner.
- Sauvegarde .zip au même format qu'Android : on passe la cave d'un téléphone à l'autre.

## Organisation

- Le cœur `vin-core` n'est pas dupliqué : `build.gradle.kts` recopie ses sources à la compilation et
  les compile en JavaScript. Seuls `Texte.kt` (version web dans `src/jsMain/.../core/TexteWeb.kt`),
  `Math.round` et `putIfAbsent` (`CompatJvm.kt`) sont fournis à part. Les tests de `vin-core` sont
  rejoués sur la version web (`../gradlew -p web jsNodeTest`).
- `src/jsMain/kotlin/fr/fredo/vin/web/` : les écrans, en Kotlin, construits directement en HTML.
- `assembler.sh` : construit le site complet dans `web/site/` ; la CI (`.github/workflows/web.yml`)
  le publie sur la branche `gh-pages`.

Si du code ajouté à `vin-core` utilise une fonction propre à Java, la compilation web échoue :
ajouter son équivalent dans `CompatJvm.kt`.
