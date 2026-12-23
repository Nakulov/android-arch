package io.github.nakulov.strata.dagger.gradle.fixture

// Что плагин сделал с модулем: к каким конфигурациям подключил библиотеку и процессор.
internal data class ConfiguredModule(
    val library: List<String>,
    val processor: List<String>,
)
