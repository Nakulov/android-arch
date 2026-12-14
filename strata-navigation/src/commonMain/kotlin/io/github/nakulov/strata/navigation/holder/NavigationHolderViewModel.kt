package io.github.nakulov.strata.navigation.holder

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.Screens
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

private const val STATE_KEY = "io.github.nakulov.strata.navigation.state"

// ViewModel у владельца (Activity, окно) — держатель переживает поворот; дерево — строкой в SavedStateHandle на случай
// убийства процесса.
internal class NavigationHolderViewModel(
    handle: SavedStateHandle,
    screens: Screens,
    start: Route,
    logger: StrataNavigationLogger,
) : ViewModel() {

    val holder: NavigationHolder = createNavigationHolder(
        screens = screens,
        start = start,
        savedText = handle.get<String>(STATE_KEY),
        logger = logger,
    )

    // Сбор StateFlow пишет последнее дерево последним — в handle всегда текущее, даже при гонке команд.
    init {
        holder.state
            .onEach { state -> handle[STATE_KEY] = holder.encodeState(state) }
            .launchIn(viewModelScope)
    }
}
