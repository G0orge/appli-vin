plugins {
    id("com.android.application")
    kotlin("android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "fr.fredo.vin"
    compileSdk = 36

    // Liste des vins connus (X-Wines), partagée avec l'appli web : lue au démarrage pour reconnaître domaines et cuvées.
    sourceSets.getByName("main").assets.srcDir("../vin-core/donnees")
    // Modèles du lecteur d'étiquettes, partagés avec l'appli web (voir web/lecture/LISEZMOI.md).
    sourceSets.getByName("main").assets.srcDir("../web/lecture")

    defaultConfig {
        applicationId = "fr.fredo.vin"
        minSdk = 26
        targetSdk = 36
        // Numéro de version = numéro de la compilation GitHub, pour que l'appli détecte les mises à jour.
        val numero = (findProperty("numeroVersion") as String?)?.toIntOrNull() ?: 1
        versionCode = numero
        versionName = "1.$numero"
    }

    // Clé de signature fixe, enregistrée dans le dépôt : chaque nouvelle version peut s'installer
    // par-dessus la précédente sans effacer la cave. (Appli perso : ce n'est pas une clé de publication.)
    signingConfigs {
        getByName("debug") {
            storeFile = file("appli-vin.keystore")
            storePassword = "appli-vin"
            keyAlias = "appli-vin"
            keyPassword = "appli-vin"
        }
    }

    buildTypes {
        // Version publiée : même clé que les versions précédentes, donc elle s'installe par-dessus sans toucher à la cave.
        release {
            signingConfig = signingConfigs.getByName("debug")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Processeurs des téléphones Android ; x86 ne sert qu'aux émulateurs (-Pemulateur pour l'ajouter).
            ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a") + if (hasProperty("emulateur")) listOf("x86_64") else emptyList() }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    // Tests d'écran et d'enregistrement de la cave, sans téléphone (Robolectric).
    testOptions { unitTests.isIncludeAndroidResources = true }

    packaging {
        jniLibs {
            // Bibliothèques compressées dans l'APK : la mise à jour se télécharge plus vite.
            useLegacyPackaging = true
            // Anciens téléphones 32 bits : trop lents pour le nouveau lecteur, ML Kit y lit seul.
            excludes += "lib/armeabi-v7a/libonnxruntime*.so"
        }
        resources {
            excludes += setOf(
                "META-INF/DEPENDENCIES", "META-INF/LICENSE*", "META-INF/NOTICE*",
                "META-INF/versions/9/OSGI-INF/MANIFEST.MF", "META-INF/INDEX.LIST",
            )
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":vin-core"))

    val composeBom = platform("androidx.compose:compose-bom:2025.06.00")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    // Icônes Material (barre d'onglets, menu) : dessins vectoriels inclus dans l'appli, sans Internet.
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")

    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.exifinterface:exifinterface:1.4.1")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.10.2")

    // Moteur du lecteur d'étiquettes PP-OCRv6 (LecteurModeles), gratuit et hors ligne.
    implementation("com.microsoft.onnxruntime:onnxruntime-android:1.31.1")
    // Seconde lecture de l'étiquette, elle aussi gratuite et hors ligne (modèle intégré à l'APK).
    implementation("com.google.mlkit:text-recognition:16.0.1")
    // Lecture du code-barres de la contre-étiquette (gratuit, hors ligne).
    implementation("com.google.mlkit:barcode-scanning:17.3.0")
    // Rapports de plantage envoyés à Sentry (offre gratuite) : seulement l'erreur et le modèle de téléphone, aucune donnée de la cave.
    implementation("io.sentry:sentry-android:8.69.0")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.16.1")
    // Le même moteur pour ordinateur : les tests lisent une vraie image.
    testImplementation("com.microsoft.onnxruntime:onnxruntime:1.31.1")
    testImplementation(composeBom)
    testImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
