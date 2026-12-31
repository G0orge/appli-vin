# On retire le code inutilisé, sans renommer le reste : les rapports de plantage (Sentry) restent lisibles.
-dontobfuscate
-keepattributes SourceFile,LineNumberTable
# Classe d'une version d'Android plus récente que celle visée ; Sentry vérifie sa présence avant de s'en servir.
-dontwarn android.app.AnrWarningResult
# Moteur du lecteur d'étiquettes : son code natif appelle ces classes par leur nom.
-keep class ai.onnxruntime.** { *; }
