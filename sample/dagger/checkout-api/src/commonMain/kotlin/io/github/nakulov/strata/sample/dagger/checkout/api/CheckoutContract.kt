package io.github.nakulov.strata.sample.dagger.checkout.api

import io.github.nakulov.strata.navigation.contract.ResultScreenContract
import io.github.nakulov.strata.sample.dagger.checkout.api.model.CheckoutInput
import io.github.nakulov.strata.sample.dagger.checkout.api.model.CheckoutResult

/**
 * Открытие оформления заказа из другого модуля: сам маршрут — `internal` в `sample:dagger:checkout`. Когда заказ
 * сохранён, [CheckoutResult] приходит в `Router.onResult` открывшего экрана; закрыли без заказа — не приходит ничего.
 */
fun interface CheckoutContract : ResultScreenContract<CheckoutInput, CheckoutResult>
