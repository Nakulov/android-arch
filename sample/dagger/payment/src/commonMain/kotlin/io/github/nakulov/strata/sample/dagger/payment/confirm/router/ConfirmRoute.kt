package io.github.nakulov.strata.sample.dagger.payment.confirm.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// isOpenedFromList = false — экран первый в стеке: возвращаться некуда, кнопки «Назад» на нём нет.
@Serializable
@SerialName("confirm")
internal data class ConfirmRoute(
    @SerialName("orderId")
    val orderId: Long,
    @SerialName("isOpenedFromList")
    val isOpenedFromList: Boolean,
) : Route
