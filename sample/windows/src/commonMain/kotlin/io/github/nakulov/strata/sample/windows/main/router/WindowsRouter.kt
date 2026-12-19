package io.github.nakulov.strata.sample.windows.main.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.windows.dialog.router.DialogRoute
import io.github.nakulov.strata.sample.windows.main.view.WindowsActions
import io.github.nakulov.strata.sample.windows.page.router.PageRoute
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Router главного экрана: диалог и страница — в стек этого окна, новое окно — через opener приложения, мимо стека.
internal class WindowsRouter(
    private val navigator: Navigator,
    private val opener: WindowOpener,
    logger: StrataScreenLogger,
) : Router<WindowsNavigation, WindowsActions>(
    navigationClass = WindowsNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: WindowsNavigation) {
        when (news) {
            is WindowsNavigation.OpenDialog -> navigator.execute(NavigationCommand.Push(route = DialogRoute))
            is WindowsNavigation.OpenPage -> openPage(news.number)
            is WindowsNavigation.OpenWindow -> opener.open(PageRoute(number = news.number))
        }
    }

    private fun openPage(number: Int) {
        navigator.execute(NavigationCommand.Push(route = PageRoute(number = number)))
    }
}
