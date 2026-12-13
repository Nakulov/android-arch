package io.github.nakulov.strata.navigation.host

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith

private const val FADE_MILLIS = 300

/**
 * Переходы `StrataNavHost`: [forwardFunction] — вперёд, [backwardFunction] — назад, [predictiveBackFunction] — жест
 * predictive back (вход — край экрана, с которого начат жест). По умолчанию — [default], растворение.
 */
public class StrataTransitions(
    public val forwardFunction: AnimatedContentTransitionScope<*>.() -> ContentTransform,
    public val backwardFunction: AnimatedContentTransitionScope<*>.() -> ContentTransform,
    public val predictiveBackFunction: AnimatedContentTransitionScope<*>.(swipeEdge: Int) -> ContentTransform,
) {

    public companion object {

        /** Растворение старого экрана в новом во все стороны. */
        public val default: StrataTransitions = StrataTransitions(
            forwardFunction = { createFade() },
            backwardFunction = { createFade() },
            predictiveBackFunction = { _ -> createFade() },
        )

        private fun createFade(): ContentTransform {
            val enter = fadeIn(animationSpec = tween(durationMillis = FADE_MILLIS))
            val exit = fadeOut(animationSpec = tween(durationMillis = FADE_MILLIS))
            return enter togetherWith exit
        }
    }
}
