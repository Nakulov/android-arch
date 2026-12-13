package io.github.nakulov.strata.screen.visibility

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import io.github.nakulov.strata.navigation.host.LocalNavHostLifecycleOwner
import io.github.nakulov.strata.screen.viewmodel.VisibilityReason

// Видимость экрана из композиции и lifecycle: вход и уход View, ON_START и ON_STOP — в VisibilityTracker.
// Вне StrataNavHost lifecycle экрана и есть lifecycle хоста.
@Composable
internal fun VisibilityEffect(visibleAction: () -> Unit, hiddenConsumer: (VisibilityReason) -> Unit) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val hostLifecycle = LocalNavHostLifecycleOwner.current?.lifecycle ?: lifecycle
    val reasonSource = rememberHideReasonSource()
    val currentVisibleAction by rememberUpdatedState(visibleAction)
    val currentHiddenConsumer by rememberUpdatedState(hiddenConsumer)
    DisposableEffect(lifecycle, hostLifecycle, reasonSource) {
        val tracker = VisibilityTracker(
            reasonSource = reasonSource,
            hostLifecycle = hostLifecycle,
            visibleAction = { currentVisibleAction() },
            hiddenConsumer = { reason -> currentHiddenConsumer(reason) },
        )
        val observer = LifecycleEventObserver { _, event -> tracker.onLifecycleEvent(event) }
        tracker.enterComposition()
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            tracker.leaveComposition()
        }
    }
}
