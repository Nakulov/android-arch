package io.github.nakulov.strata.sample.list.detail.api.model

import io.github.nakulov.strata.navigation.NavigationResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Результат фильтра списку, который его открыл: выбранное значение. */
@Serializable
@SerialName("list_detail_filter_result")
data class FilterResult(
    @SerialName("filter")
    val filter: ItemFilter,
) : NavigationResult
