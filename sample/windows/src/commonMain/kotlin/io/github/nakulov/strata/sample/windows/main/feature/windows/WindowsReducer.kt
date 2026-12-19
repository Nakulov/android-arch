package io.github.nakulov.strata.sample.windows.main.feature.windows

import io.github.nakulov.strata.core.Reducer
import io.github.nakulov.strata.sample.windows.main.feature.windows.model.WindowsAction
import io.github.nakulov.strata.sample.windows.main.feature.windows.model.WindowsState

internal object WindowsReducer : Reducer<WindowsState, WindowsAction> {

    override fun reduce(state: WindowsState, effect: WindowsAction): WindowsState {
        return when (effect) {
            is WindowsAction.ChangeText -> state.copy(text = effect.text)
            is WindowsAction.ShowDialog -> state
            is WindowsAction.OpenPage -> state
            is WindowsAction.OpenWindow -> state
        }
    }
}
