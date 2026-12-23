package io.github.nakulov.strata.dagger.gradle.fixture

// Что плагин сделал с модулем: к каким конфигурациям подключил библиотеку и процессор, какие компиляции видят
// зависимости зависимостей и какие задачи KSP знают, что модуль не приложение.
internal data class ConfiguredModule(
    val library: List<String>,
    val processor: List<String>,
    val wideClasspaths: List<String>,
    val notAppTasks: List<String>,
)
