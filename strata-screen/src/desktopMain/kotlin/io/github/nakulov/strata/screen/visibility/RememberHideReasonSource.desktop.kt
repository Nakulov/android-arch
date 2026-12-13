package io.github.nakulov.strata.screen.visibility

import androidx.compose.runtime.Composable

@Composable
internal actual fun rememberHideReasonSource(): HideReasonSource {
    return WindowHideReasonSource
}
