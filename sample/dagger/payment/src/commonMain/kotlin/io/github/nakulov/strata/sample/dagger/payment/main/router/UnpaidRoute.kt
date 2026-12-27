package io.github.nakulov.strata.sample.dagger.payment.main.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Неоплаченные заказы — первый экран кассы: с него приложение начинает её окно. */
@Serializable
@SerialName("unpaid")
data object UnpaidRoute : Route
