import org.gradle.api.file.DuplicatesStrategy

plugins {
    kotlin("multiplatform") version "2.2.21"
}

/*
 * Le cœur (vin-core) est écrit pour la JVM. On en recopie les sources telles quelles pour les compiler en JavaScript,
 * avec deux retouches automatiques, pour ne jamais toucher au code de l'appli Android :
 *  - Texte.kt est remplacé par une version web (src/jsMain/kotlin/.../TexteWeb.kt) : java.text.Normalizer n'existe pas en JS ;
 *  - les expressions régulières « (?iu)… » (option en ligne inconnue de JavaScript) reçoivent RegexOption.IGNORE_CASE.
 * Math.round est fourni par MathWeb.kt (même paquet).
 */
val sourcesCoeur = layout.buildDirectory.dir("coeur/kotlin")
val copierCoeur by tasks.registering(Sync::class) {
    from("../vin-core/src/main/kotlin") {
        exclude("**/Texte.kt", "**/Cli.kt")
    }
    into(sourcesCoeur)
    duplicatesStrategy = DuplicatesStrategy.FAIL
    val enLigne = Regex("\"\\(\\?iu\\)((?:[^\"\\\\]|\\\\.)*)\"")
    filter { ligne -> enLigne.replace(ligne) { m -> "\"" + m.groupValues[1] + "\", RegexOption.IGNORE_CASE" } }
}

// Les tests de vin-core sont rejoués sur la version JavaScript : le web et Android doivent répondre pareil.
val testsCoeur = layout.buildDirectory.dir("coeur/tests")
val copierTestsCoeur by tasks.registering(Sync::class) {
    from("../vin-core/src/test/kotlin") {
        exclude("**/FichierVinsConnusTest.kt") // lit le fichier sur le disque (JVM)
    }
    into(testsCoeur)
}

kotlin {
    js {
        outputModuleName = "appli-vin"
        browser {
            commonWebpackConfig {
                outputFileName = "appli-vin.js"
            }
        }
        nodejs()
        binaries.executable()
    }
    sourceSets {
        jsMain {
            kotlin.srcDir(copierCoeur)
            dependencies {
                implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
                // Rapports de plantage (Sentry, offre gratuite).
                implementation(npm("@sentry/browser", "10.78.2"))
            }
        }
        jsTest {
            kotlin.srcDir(copierTestsCoeur)
            dependencies { implementation(kotlin("test")) }
        }
    }
}
