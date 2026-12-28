package io.github.nakulov.strata.sample.dagger.app.desktop.window

import io.github.nakulov.strata.sample.dagger.payment.main.router.UnpaidRoute

internal fun makePayment(): WindowContent {
    return WindowContent.Payment(startRoute = UnpaidRoute)
}

internal fun makeShopWindow(): Map<Int, WindowContent> {
    return mapOf(0 to WindowContent.Shop)
}

internal fun makeThreeWindows(): Map<Int, WindowContent> {
    return mapOf(
        0 to WindowContent.Shop,
        1 to WindowContent.Shop,
        2 to makePayment(),
    )
}

internal fun makeReopenedPayment(): Map<Int, WindowContent> {
    return mapOf(0 to WindowContent.Shop, 2 to makePayment())
}
