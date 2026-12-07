pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "appli-vin"

include(":vin-core")
// -PsansAndroid=true permet de compiler/tester le coeur sans SDK Android.
if (providers.gradleProperty("sansAndroid").orNull != "true") {
    include(":app")
}
