package io.github.nakulov.strata.sample.home

import androidx.compose.foundation.text.BasicText
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.home.main.feature.home.model.HomeItem

const val HOME_TITLE_TEXT = "Главный"
const val FIRST_ITEM_TEXT = "Первый пример"
const val SECOND_ITEM_TEXT = "Второй пример"
const val SECOND_SCREEN_TEXT = "Экран 2"
const val REPEATED_IDS_MESSAGE = "Повторяются id пунктов: first"

private const val FIRST_ITEM_ID = "first"

fun makeHomeTestScreens(): Screens {
    return Screens(
        createHomeScreens(makeScreenItems(secondId = "second")) +
            screen<HomeTestRoute> { route -> BasicText(text = "Экран ${route.number}") },
    )
}

fun makeRepeatedItems(): List<HomeItem> {
    return makeScreenItems(secondId = FIRST_ITEM_ID)
}

private fun makeScreenItems(secondId: String): List<HomeItem> {
    return listOf(
        HomeItem(
            id = FIRST_ITEM_ID,
            title = FIRST_ITEM_TEXT,
            route = HomeTestRoute(number = 1),
        ),
        HomeItem(
            id = secondId,
            title = SECOND_ITEM_TEXT,
            route = HomeTestRoute(number = 2),
        ),
    )
}
