package io.github.nakulov.strata.dagger.ksp.duplicate

// Что можно объявить только один раз. title — как это называет текст ошибки.
internal enum class DeclaredKind(
    val title: String,
) {
    ROUTE(title = "Маршрут"),
    CONTRACT(title = "Контракт"),
}
