package io.github.nakulov.strata.sample.dagger.checkout.api.model

import io.github.nakulov.strata.navigation.NavigationResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Результат оформления экрану, который его открыл: заказ сохранён. */
@Serializable
@SerialName("checkout_result")
data object CheckoutResult : NavigationResult
