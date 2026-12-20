package io.github.nakulov.strata.sample.home.main.feature.home

import io.github.nakulov.strata.sample.home.HomeTestRoute
import io.github.nakulov.strata.sample.home.main.feature.home.model.HomeItem

const val FIRST_ITEM_ID = "first"
const val SECOND_ITEM_ID = "second"
const val UNKNOWN_ITEM_ID = "unknown"

fun makeFeatureItems(): List<HomeItem> {
    return listOf(
        HomeItem(
            id = FIRST_ITEM_ID,
            title = "Первый",
            route = HomeTestRoute(number = 1),
        ),
        HomeItem(
            id = SECOND_ITEM_ID,
            title = "Второй",
            route = HomeTestRoute(number = 2),
        ),
    )
}
