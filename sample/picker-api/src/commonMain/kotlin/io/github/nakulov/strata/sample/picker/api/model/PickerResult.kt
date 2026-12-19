package io.github.nakulov.strata.sample.picker.api.model

import io.github.nakulov.strata.navigation.NavigationResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// @Serializable у родителя: Screens регистрирует sealed-результат целиком (ResultType.registerIn).
/** Результат выбора цвета экрану, который его открыл: цвет выбран или сброшен. */
@Serializable
sealed interface PickerResult : NavigationResult {

    @Serializable
    @SerialName("picker_picked")
    data class Picked(
        @SerialName("color")
        val color: String,
    ) : PickerResult

    @Serializable
    @SerialName("picker_cleared")
    data object Cleared : PickerResult
}
