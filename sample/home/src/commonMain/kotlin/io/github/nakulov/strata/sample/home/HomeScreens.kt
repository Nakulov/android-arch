package io.github.nakulov.strata.sample.home

import androidx.compose.runtime.remember
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.home.main.HomeScreen
import io.github.nakulov.strata.sample.home.main.feature.home.model.HomeItem
import io.github.nakulov.strata.sample.home.main.router.HomeRoute

/**
 * Главный экран сэмплов для `Screens` приложения; открывается маршрутом [HomeRoute].
 *
 * @param items пункты по порядку показа; маршрут каждого приложение регистрирует само
 * @throws IllegalArgumentException если id пунктов повторяются
 */
fun createHomeScreens(items: List<HomeItem>): Set<ScreenFactory<*>> {
    val repeatedIds = items.groupBy { item -> item.id }
        .filterValues { sameId -> sameId.size > 1 }
        .keys
    require(repeatedIds.isEmpty()) { "Повторяются id пунктов: ${repeatedIds.joinToString()}" }
    return setOf(
        screen<HomeRoute> { _ ->
            val homeScreen = remember { HomeScreen(items) }
            homeScreen.Content()
        },
    )
}
