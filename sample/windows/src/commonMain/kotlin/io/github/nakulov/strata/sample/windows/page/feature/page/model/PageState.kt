package io.github.nakulov.strata.sample.windows.page.feature.page.model

// Не сохраняется: номер приходит из маршрута, а маршрут лежит в сохранённом дереве.
internal data class PageState(
    val number: Int,
)
