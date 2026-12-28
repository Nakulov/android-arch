package io.github.nakulov.strata.sample.dagger.app.desktop.window

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.dagger.payment.api.PaymentOpener
import io.github.nakulov.strata.sample.dagger.payment.createPaymentStartRoute
import javax.inject.Inject

// Оплата на desktop — новое окно кассы с этим заказом. navigator не нужен: окно открывается мимо стека.
internal class WindowPaymentOpener
@Inject constructor(
    private val openWindows: OpenWindows,
) : PaymentOpener {

    override fun open(navigator: Navigator, orderId: Long) {
        openWindows.open(WindowContent.Payment(startRoute = createPaymentStartRoute(orderId)))
    }
}
