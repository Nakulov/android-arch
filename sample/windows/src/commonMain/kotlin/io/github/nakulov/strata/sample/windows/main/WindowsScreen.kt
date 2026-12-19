package io.github.nakulov.strata.sample.windows.main

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.windows.main.feature.windows.WindowsFeature
import io.github.nakulov.strata.sample.windows.main.router.WindowOpener
import io.github.nakulov.strata.sample.windows.main.router.WindowsRouter
import io.github.nakulov.strata.sample.windows.main.view.WindowsActions
import io.github.nakulov.strata.sample.windows.main.view.WindowsView
import io.github.nakulov.strata.sample.windows.main.view.model.WindowsViewState
import io.github.nakulov.strata.sample.windows.main.viewmodel.WindowsViewModel
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

// Поле ввода и диалог — для ручной проверки Esc; страница в этом окне и новое окно со своим стеком.
internal class WindowsScreen(
    private val opener: WindowOpener,
) : StrataScreen<WindowsViewState, NoEvents, WindowsActions, WindowsRouter, WindowsViewModel>(
    viewModelClass = WindowsViewModel::class,
) {

    override val view: StrataView<WindowsViewState, NoEvents, WindowsActions> = WindowsView()

    override fun createViewModel(): WindowsViewModel {
        return WindowsViewModel(WindowsFeature())
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): WindowsRouter {
        return WindowsRouter(
            navigator,
            opener,
            logger,
        )
    }
}
