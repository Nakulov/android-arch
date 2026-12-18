package io.github.nakulov.strata.sample.list.detail.navigation

import io.github.nakulov.strata.navigation.NavigationResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Результат фильтра списку, который его открыл: название выбранного фильтра. */
@Serializable
@SerialName("list_detail_filter_result")
data class FilterResult(
    @SerialName("name")
    val name: String,
) : NavigationResult
