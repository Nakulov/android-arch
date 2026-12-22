package io.github.nakulov.strata.navigation.host

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.navigation3.scene.Scene
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.host.transition.TransitionSelector

internal fun AnimatedContentTransitionScope<Scene<Route>>.createBackwardTransform(
    selector: TransitionSelector,
): ContentTransform {
    return createSceneTransform(selector.selectBackward(initialState.findTopSnapshot(), targetState.findTopSnapshot()))
}
