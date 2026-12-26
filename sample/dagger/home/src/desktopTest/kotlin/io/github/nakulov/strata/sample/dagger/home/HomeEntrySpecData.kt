package io.github.nakulov.strata.sample.dagger.home

import androidx.compose.material3.Text
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.dagger.catalog.api.CatalogContract
import io.github.nakulov.strata.sample.dagger.orders.api.OrdersContract

const val CATALOG_TITLE = "Каталог"
const val ORDERS_TITLE = "Заказы"
const val CATALOG_TEXT = "Экран каталога"
const val PRODUCT_TEXT = "Экран товара"
const val ORDERS_TEXT = "Экран заказов"
const val REMOVED_TEXT = "Экран из прошлой версии"

fun makeScreens(catalog: CatalogContract, orders: OrdersContract): Screens {
    val component = DaggerHomeTestComponent.factory()
        .create(catalog, orders)
    return Screens(component.screens() + screen<SectionTestRoute> { route -> Text(text = route.text) })
}
