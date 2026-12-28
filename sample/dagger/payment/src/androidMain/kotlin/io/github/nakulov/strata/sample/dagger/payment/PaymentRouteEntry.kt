package io.github.nakulov.strata.sample.dagger.payment

import android.content.Intent
import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createActivityRouteEntry
import io.github.nakulov.strata.sample.dagger.payment.activity.PaymentActivity
import io.github.nakulov.strata.sample.dagger.payment.activity.router.PaymentIntentFormat
import io.github.nakulov.strata.sample.dagger.payment.activity.router.PaymentRoute

// Стек — основной: PaymentActivity открывают экраны магазина, а не кассы.
@ScreenEntry
internal val paymentRouteEntry = createActivityRouteEntry<PaymentRoute>(
    intentFunction = { context, route ->
        PaymentIntentFormat.putOrderId(Intent(context, PaymentActivity::class.java), route.orderId)
    },
)
