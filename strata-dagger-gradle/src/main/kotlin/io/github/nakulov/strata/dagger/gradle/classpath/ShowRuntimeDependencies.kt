package io.github.nakulov.strata.dagger.gradle.classpath

import org.gradle.api.Project
import org.gradle.api.attributes.Usage

// Показывает компиляции зависимости зависимостей: Dagger собирает граф из классов, которые модули прячут за
// implementation. Для этого компиляция просит у зависимостей вариант для запуска вместо варианта для сборки.
internal fun Project.showRuntimeDependencies(configurationName: String) {
    val runtime = objects.named(Usage::class.java, Usage.JAVA_RUNTIME)
    configurations.named(configurationName)
        .configure { configuration ->
            configuration.attributes
                .attribute(Usage.USAGE_ATTRIBUTE, runtime)
        }
}
