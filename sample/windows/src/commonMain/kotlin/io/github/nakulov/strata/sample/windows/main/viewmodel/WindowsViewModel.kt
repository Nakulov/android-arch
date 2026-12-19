package io.github.nakulov.strata.sample.windows.main.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.windows.main.feature.windows.WindowsFeature
import io.github.nakulov.strata.sample.windows.main.feature.windows.model.WindowsAction
import io.github.nakulov.strata.sample.windows.main.router.WindowsRouter
import io.github.nakulov.strata.sample.windows.main.view.WindowsActions
import io.github.nakulov.strata.sample.windows.main.view.model.WindowsViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

internal class WindowsViewModel(
    private val feature: WindowsFeature,
) : StrataViewModel<WindowsViewState, NoEvents, WindowsActions, WindowsRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    WindowsActions {

    override val viewState: StateFlow<WindowsViewState> = viewStateOf(feature) { state ->
        WindowsViewState(text = state.text)
    }

    override val actions: WindowsActions
        get() = this

    override fun changeText(text: String) {
        feature.accept(WindowsAction.ChangeText(text = text))
    }

    override fun showDialog() {
        feature.accept(WindowsAction.ShowDialog)
    }

    override fun openPage() {
        feature.accept(WindowsAction.OpenPage)
    }

    override fun openWindow() {
        feature.accept(WindowsAction.OpenWindow)
    }
}
