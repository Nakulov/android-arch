package io.github.nakulov.strata.buildlogic.config

import org.gradle.accessors.dm.LibrariesForLibs
import org.gradle.api.Project
import org.gradle.kotlin.dsl.the

// Скриптовым плагинам Gradle не генерирует accessor `libs`, как build.gradle.kts модуля: каталог — по его типу.
internal val Project.libs: LibrariesForLibs
    get() = the<LibrariesForLibs>()
