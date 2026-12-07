package fr.fredo.vin.core

import java.io.File

/** Test depuis un PC : ANTHROPIC_API_KEY=... ./gradlew -PsansAndroid=true :vin-core:run --args=photo.jpg */
fun main(args: Array<String>) {
    val photo = File(args.firstOrNull() ?: error("Usage : <photo.jpg>"))
    val cle = System.getenv("ANTHROPIC_API_KEY") ?: error("ANTHROPIC_API_KEY manquante")
    val analyse = AnalyseurEtiquette(cle).analyser(photo.readBytes())
    println(analyse)
}
