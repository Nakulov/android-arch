package io.github.nakulov.strata.buildlogic.config

import org.gradle.api.Project
import java.io.File

// Общий файл репозитория. strata-dagger-gradle — отдельная сборка: для неё он лежит на уровень выше корня сборки.
internal fun Project.findRepositoryFile(name: String): File {
    return listOf(rootDir, rootDir.parentFile)
        .map { directory -> directory.resolve(name) }
        .first { file -> file.exists() }
}
