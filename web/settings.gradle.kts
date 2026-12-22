// Build autonome de l'appli web (iPhone) : séparé de la racine, qui déclare le plugin Android.
pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
}
rootProject.name = "appli-vin-web"
