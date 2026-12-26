package io.github.nakulov.strata.sample.dagger.checkout.review.viewmodel

import io.github.nakulov.strata.core.FeatureHandle
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutAction
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutState

// Что шагу нужно от контейнера: сам контейнер и его ViewModel шаг не видит.
internal data class ReviewParams(
    val checkout: FeatureHandle<CheckoutAction, CheckoutState>,
)
