package io.github.nakulov.strata.sample.dagger.app.desktop.window

internal fun makeShopWindow(): Map<Int, WindowKind> {
    return mapOf(0 to WindowKind.SHOP)
}

internal fun makeThreeWindows(): Map<Int, WindowKind> {
    return mapOf(
        0 to WindowKind.SHOP,
        1 to WindowKind.SHOP,
        2 to WindowKind.PAYMENT,
    )
}

internal fun makeReopenedPayment(): Map<Int, WindowKind> {
    return mapOf(0 to WindowKind.SHOP, 2 to WindowKind.PAYMENT)
}
