package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.nakulov.strata.navigation.screen.ContainerScope

/**
 * Помечает панель оболочки контейнера [scope]: при смене вкладки и переходе внутри вкладки панель стоит на месте,
 * а экран вкладки анимируется. Работает только в оболочке, которую рисует `StrataNavHost`.
 */
@Composable
public fun Modifier.containerPanel(scope: ContainerScope): Modifier {
    return LocalContainerPanelTransition.current.createPanelModifier(this, scope)
}
