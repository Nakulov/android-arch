package io.github.nakulov.strata.sample.home.main.feature.home.model

import io.github.nakulov.strata.navigation.Route

/**
 * Пункт главного экрана: надпись и пример, который она открывает.
 *
 * @property id отличает пункт от остальных в списке; повтор — ошибка `createHomeScreens`
 * @property title надпись на экране
 * @property route экран примера; приложение регистрирует его в своём `Screens`
 */
data class HomeItem(
    val id: String,
    val title: String,
    val route: Route,
)
