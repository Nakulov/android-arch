package io.github.nakulov.strata.screen.fixture.news

import io.github.nakulov.strata.navigation.NavigationResult

// Результат, которого TestRouter не знает: Router отвечает на него предупреждением по умолчанию.
data class ScreenTestForeignResult(
    val count: Int,
) : NavigationResult
