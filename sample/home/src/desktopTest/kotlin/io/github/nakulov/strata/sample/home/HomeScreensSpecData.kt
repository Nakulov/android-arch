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
const val SEVERAL_REPEATED_IDS_MESSAGE = "Повторяются id пунктов: first, second"

private const val FIRST_ITEM_ID = "first"
private const val SECOND_ITEM_ID = "second"

fun makeHomeTestScreens(): Screens {
    return makeTestScreens(makeScreenItems(secondId = SECOND_ITEM_ID))
}

fun makeEmptyHomeTestScreens(): Screens {
    return makeTestScreens(emptyList())
}

fun makeRepeatedItems(): List<HomeItem> {
    return makeScreenItems(secondId = FIRST_ITEM_ID)
}

fun makeSeveralRepeatedItems(): List<HomeItem> {
    return makeScreenItems(secondId = SECOND_ITEM_ID) + makeScreenItems(secondId = SECOND_ITEM_ID)
}

private fun makeTestScreens(items: List<HomeItem>): Screens {
    return Screens(
        createHomeScreens(items) +
            screen<HomeTestRoute> { route -> BasicText(text = "Экран ${route.number}") },
    )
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
