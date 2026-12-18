package io.github.nakulov.strata.screen.visibility

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

private const val NO_ACTIVITY = "Нет LocalActivity: экран Strata на Android рисуется внутри Activity"

@Composable
internal actual fun rememberHideReasonSource(): HideReasonSource {
    val activity = checkNotNull(LocalActivity.current) { NO_ACTIVITY }
    return remember(activity) { createActivityHideReasonSource(activity) }
}
