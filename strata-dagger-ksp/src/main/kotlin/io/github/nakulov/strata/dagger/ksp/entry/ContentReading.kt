package io.github.nakulov.strata.dagger.ksp.entry

// Прочитанное содержимое экрана и ошибки в нём: пусто — ошибок нет.
internal data class ContentReading(
    val content: ScreenContent,
    val messages: List<String>,
    val kind: ScreenKind = ScreenKind.Plain,
)
