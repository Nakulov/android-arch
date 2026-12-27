package io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

// order = null — заказ ещё не загружен или его нет. isPaymentSent — оплата уже отправлена: второе нажатие не отправит
// её ещё раз.
internal data class ConfirmState(
    val isPaymentSent: Boolean = false,
    val order: OrderModel? = null,
)
