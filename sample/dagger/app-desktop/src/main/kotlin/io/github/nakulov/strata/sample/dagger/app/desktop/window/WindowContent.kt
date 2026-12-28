package io.github.nakulov.strata.sample.dagger.app.desktop.window

import io.github.nakulov.strata.navigation.Route

// Что показывает окно: от этого зависит, какой стек оно просит.
internal sealed interface WindowContent {

    data object Shop : WindowContent

    // startRoute — первый экран кассы: список неоплаченных или сразу один заказ.
    data class Payment(
        val startRoute: Route,
    ) : WindowContent
}
