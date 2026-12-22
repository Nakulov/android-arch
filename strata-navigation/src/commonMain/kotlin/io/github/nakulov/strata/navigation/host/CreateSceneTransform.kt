package io.github.nakulov.strata.navigation.host

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.togetherWith
import androidx.navigation3.scene.Scene
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.host.transition.TransitionFunction

// Верхняя запись у обеих сцен одна — это не навигация: стратегия показала те же экраны иначе, например окно стало
// шире и список встал рядом с деталью. Такая смена — сразу, без перехода приложения.
internal fun AnimatedContentTransitionScope<Scene<Route>>.createSceneTransform(
    transitionFunction: TransitionFunction,
): ContentTransform {
    return if (initialState.getTopKey() == targetState.getTopKey()) {
        EnterTransition.None togetherWith ExitTransition.None
    } else {
        transitionFunction(this)
    }
}

private fun Scene<Route>.getTopKey(): Any {
    return entries.last()
        .contentKey
}
