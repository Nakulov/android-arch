package io.github.nakulov.strata.screen.visibility

import androidx.compose.runtime.Composable
import io.github.nakulov.strata.screen.viewmodel.VisibilityReason

// Экран для теста видимости: isShown = false снимает его из композиции до конца теста.
@Composable
fun VisibilityHost(
    isShown: Boolean,
    visibleAction: () -> Unit,
    hiddenConsumer: (VisibilityReason) -> Unit,
) {
    if (!isShown) return
    VisibilityEffect(visibleAction = visibleAction, hiddenConsumer = hiddenConsumer)
}
