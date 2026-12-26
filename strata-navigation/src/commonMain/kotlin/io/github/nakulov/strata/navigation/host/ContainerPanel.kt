package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.nakulov.strata.navigation.screen.ContainerScope

/**
 * Оставляет панель контейнера на месте, пока экран внутри контейнера сменяется с анимацией.
 *
 * ### Когда
 * Панель вкладок, список разделов или общий заголовок в оболочке контейнера. Работает только внутри `StrataNavHost`.
 *
 * ### Пример
 * ```
 * HomeTabs(modifier = Modifier.containerPanel(scope))
 * ```
 *
 * @param scope область контейнера, которую получила оболочка
 * @return модификатор для панели
 * @throws IllegalStateException если вызван вне `StrataNavHost`
 */
@Composable
public fun Modifier.containerPanel(scope: ContainerScope): Modifier {
    return LocalContainerPanelTransition.current.createPanelModifier(this, scope)
}
