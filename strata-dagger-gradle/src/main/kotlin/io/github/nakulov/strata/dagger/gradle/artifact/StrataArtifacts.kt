package io.github.nakulov.strata.dagger.gradle.artifact

import java.util.Properties

private const val GROUP = "io.github.nakulov.strata"
private const val VERSION_FILE = "/strata-dagger-gradle.properties"

// Библиотека и процессор той же версии, что и плагин: он выпускается вместе с ними.
internal object StrataArtifacts {

    val library: String = "$GROUP:strata-dagger:${readVersion()}"
    val processor: String = "$GROUP:strata-dagger-ksp:${readVersion()}"

    private fun readVersion(): String {
        val properties = Properties()
        StrataArtifacts::class.java
            .getResourceAsStream(VERSION_FILE)
            .use { stream -> properties.load(stream) }
        return properties.getProperty(/* key = */ "version")
    }
}
