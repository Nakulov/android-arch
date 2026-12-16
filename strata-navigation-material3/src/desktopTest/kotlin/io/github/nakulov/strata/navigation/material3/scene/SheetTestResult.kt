package io.github.nakulov.strata.navigation.material3.scene

import io.github.nakulov.strata.navigation.NavigationResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("sheet_test_result")
internal data class SheetTestResult(
    @SerialName("id")
    val id: Long,
) : NavigationResult
