package io.github.nakulov.strata.sample.dagger.catalog

import io.github.nakulov.strata.navigation.ResultRoute
import io.github.nakulov.strata.sample.dagger.checkout.api.model.CheckoutResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Вместо маршрута оформления: сам модуль checkout каталог не видит.
@Serializable
@SerialName("catalog_test_checkout")
internal data object CheckoutTestRoute : ResultRoute<CheckoutResult>
