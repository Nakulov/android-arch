package io.github.nakulov.strata.sample.dagger.payment.shell

import android.content.Intent
import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createActivityRouteEntry
import io.github.nakulov.strata.sample.dagger.payment.shell.router.PaymentIntentFormat
import io.github.nakulov.strata.sample.dagger.payment.shell.router.PaymentRoute

// Стек — основной: PaymentActivity открывают экраны магазина, а не кассы.
@ScreenEntry
internal val paymentRouteEntry = createActivityRouteEntry<PaymentRoute>(
    intentFunction = { context, route ->
        PaymentIntentFormat.putOrderId(Intent(context, PaymentActivity::class.java), route.orderId)
    },
)
