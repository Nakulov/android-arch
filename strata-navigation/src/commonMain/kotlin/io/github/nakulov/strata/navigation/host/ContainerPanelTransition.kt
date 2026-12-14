package io.github.nakulov.strata.navigation.host

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import io.github.nakulov.strata.navigation.screen.ContainerScope

private const val PANEL_KEY = "strata-container-panel:"

// Панель — общий элемент по id контейнера: в старой и новой сцене это одна панель, она стоит на месте, пока сцена
// анимируется. Делегирование даёт sharedElement без with (KT-FMT-7). permitTransformDuringDeferredTransition = false —
// и в отложенной фазе predictive back панель не движется с контейнером (KDoc SharedContentConfig).
internal class ContainerPanelTransition(
    sharedTransitionScope: SharedTransitionScope,
) : SharedTransitionScope by sharedTransitionScope {

    @Composable
    fun createPanelModifier(modifier: Modifier, scope: ContainerScope): Modifier {
        val contentState = rememberSharedContentState(
            key = PANEL_KEY + scope.containerId,
            config = SharedContentConfig(permitTransformDuringDeferredTransition = false),
        )
        return modifier.sharedElement(
            sharedContentState = contentState,
            animatedVisibilityScope = LocalNavAnimatedContentScope.current,
        )
    }
}
