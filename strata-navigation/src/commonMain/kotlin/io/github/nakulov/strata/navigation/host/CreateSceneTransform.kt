package io.github.nakulov.strata.navigation.host

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.togetherWith
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.get
import androidx.navigation3.scene.Scene
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.host.transition.EntrySnapshot
import io.github.nakulov.strata.navigation.host.transition.EntrySnapshotKey
import io.github.nakulov.strata.navigation.host.transition.TransitionFunction
import io.github.nakulov.strata.navigation.host.transition.TransitionSelector

internal fun AnimatedContentTransitionScope<Scene<Route>>.createForwardTransform(
    selector: TransitionSelector,
): ContentTransform {
    return createSceneTransform(selector.selectForward(initialState.findTopSnapshot(), targetState.findTopSnapshot()))
}

internal fun AnimatedContentTransitionScope<Scene<Route>>.createBackwardTransform(
    selector: TransitionSelector,
): ContentTransform {
    return createSceneTransform(selector.selectBackward(initialState.findTopSnapshot(), targetState.findTopSnapshot()))
}

internal fun AnimatedContentTransitionScope<Scene<Route>>.createPredictiveBackTransform(
    selector: TransitionSelector,
    swipeEdge: Int,
): ContentTransform {
    val transitionFunction = selector.selectPredictiveBack(initialState.findTopSnapshot())
    return transitionFunction(this, swipeEdge)
}

// Верхняя запись у обеих сцен одна — это не навигация: стратегия показала те же экраны иначе, например окно стало
// шире и список встал рядом с деталью. Такая смена — сразу, без перехода приложения.
private fun AnimatedContentTransitionScope<Scene<Route>>.createSceneTransform(
    transitionFunction: TransitionFunction,
): ContentTransform {
    return if (initialState.getTopEntry().contentKey == targetState.getTopEntry().contentKey) {
        EnterTransition.None togetherWith ExitTransition.None
    } else {
        transitionFunction(this)
    }
}

private fun Scene<Route>.findTopSnapshot(): EntrySnapshot? {
    return getTopEntry().metadata[EntrySnapshotKey]
}

private fun Scene<Route>.getTopEntry(): NavEntry<Route> {
    return entries.last()
}
