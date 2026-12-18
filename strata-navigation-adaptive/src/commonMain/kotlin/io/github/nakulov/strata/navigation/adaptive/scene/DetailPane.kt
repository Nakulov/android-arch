package io.github.nakulov.strata.navigation.adaptive.scene

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.SeekableTransitionState
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavEntry
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.NavigationEventTransitionState
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.github.nakulov.strata.navigation.Route

private const val FADE_MILLIS = 300

// Правая панель. «Назад» при открытой детали ловит сама: сцена списка с деталью и без неё для NavDisplay одна и та же,
// и жест он показал бы мгновенной заменой. previousDetail видна только по ходу жеста и в записи сцены не входит.
@Composable
internal fun DetailPane(
    detail: NavEntry<Route>?,
    previousDetail: NavEntry<Route>?,
    placeholderAction: @Composable () -> Unit,
    onBackAction: () -> Unit,
) {
    val backState = rememberNavigationEventState(currentInfo = NavigationEventInfo.None)
    NavigationBackHandler(
        state = backState,
        isBackEnabled = detail != null,
        onBackCompleted = onBackAction,
    )
    val shownState = remember { SeekableTransitionState(detail) }
    val gesture = backState.transitionState
    if (gesture is NavigationEventTransitionState.InProgress) {
        val progress = gesture.latestEvent
            .progress
        LaunchedEffect(progress, previousDetail) { shownState.seekTo(progress, previousDetail) }
    } else {
        // Завершённый жест доигрывает с того же места, отменённый и обычная смена — от текущего к нужному.
        LaunchedEffect(detail) { shownState.animateTo(detail) }
    }
    rememberTransition(shownState).AnimatedContent(
        transitionSpec = { fadeIn(tween(FADE_MILLIS)) togetherWith fadeOut(tween(FADE_MILLIS)) },
        contentKey = { shownDetail -> shownDetail?.contentKey },
    ) { shownDetail ->
        if (shownDetail == null) {
            placeholderAction()
        } else {
            shownDetail.Content()
        }
    }
}
