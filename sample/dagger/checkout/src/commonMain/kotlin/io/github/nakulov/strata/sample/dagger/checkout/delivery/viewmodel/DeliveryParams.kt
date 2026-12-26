package io.github.nakulov.strata.sample.dagger.checkout.delivery.viewmodel

import io.github.nakulov.strata.core.FeatureHandle
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutAction
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutState

// Что шагу нужно от контейнера: сам контейнер и его ViewModel шаг не видит.
internal data class DeliveryParams(
    val checkout: FeatureHandle<CheckoutAction, CheckoutState>,
)
