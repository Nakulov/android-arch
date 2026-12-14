package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf

private const val NO_PANEL_TRANSITION = "Нет перехода панели: containerPanel работает только в оболочке StrataNavHost"

internal val LocalContainerPanelTransition: ProvidableCompositionLocal<ContainerPanelTransition> =
    staticCompositionLocalOf { error(NO_PANEL_TRANSITION) }
