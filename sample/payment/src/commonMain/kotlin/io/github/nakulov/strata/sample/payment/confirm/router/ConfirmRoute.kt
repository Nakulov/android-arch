package io.github.nakulov.strata.sample.payment.confirm.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("payment")
internal data object ConfirmRoute : Route
