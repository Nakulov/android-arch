package io.github.nakulov.strata.screen.fixture.feature

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.screen.news.FeatureNews
import io.github.nakulov.strata.screen.news.NavigationNews
import io.github.nakulov.strata.screen.news.ViewNews

// Набор News для тестов по получателям. Тип News фичи — ScreenNews: он sealed, и этот набор его не наследует.
sealed interface ScreenTestNews {

    data class Shown(
        val count: Int,
    ) : ScreenTestNews, ViewNews

    data class Opened(
        override val command: NavigationCommand,
    ) : ScreenTestNews, ScreenTestNavigation

    data class Counted(
        val count: Int,
    ) : ScreenTestNews, FeatureNews

    // ViewNews не того типа, что ждёт View экрана.
    data class Foreign(
        val count: Int,
    ) : ScreenTestNews, ViewNews

    // NavigationNews не того типа, что ждёт Router экрана.
    data class Stray(
        val count: Int,
    ) : ScreenTestNews, NavigationNews
}
