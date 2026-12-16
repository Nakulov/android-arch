package io.github.nakulov.strata.navigation.material3.style

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp

// Оформление всех sheet приложения; dragHandleAction = null — без полоски.
internal data class BottomSheetStyle(
    val shape: Shape,
    val containerColor: Color,
    val maxWidth: Dp,
    val dragHandleAction: @Composable (() -> Unit)? = null,
)
