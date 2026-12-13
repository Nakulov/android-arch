package io.github.nakulov.strata.navigation

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("foreign")
data object ForeignResult : NavigationResult
