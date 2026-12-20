package io.github.nakulov.strata.sample.home.main.feature.home

import io.github.nakulov.strata.sample.home.HomeTestRoute
import io.github.nakulov.strata.sample.home.main.feature.home.model.HomeItem

const val SECOND_ITEM_ID = "second"

fun makeFeatureItems(): List<HomeItem> {
    return listOf(
        HomeItem(
            id = "first",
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
