package io.github.nakulov.strata.sample.list.detail.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Фильтр списка. Надписи для него — дело экранов: в результате и в сохранённом состоянии лежит значение. */
@Serializable
enum class ItemFilter {
    @SerialName("all")
    All,

    @SerialName("even")
    Even,

    @SerialName("odd")
    Odd,
}
