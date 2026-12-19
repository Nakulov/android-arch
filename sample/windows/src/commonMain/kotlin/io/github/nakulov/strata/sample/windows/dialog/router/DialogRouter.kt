package io.github.nakulov.strata.sample.windows.dialog.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.windows.dialog.view.DialogActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Router диалога: снимает свою запись стека, результата у диалога нет.
internal class DialogRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<DialogNavigation, DialogActions>(
    navigationClass = DialogNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: DialogNavigation) {
        when (news) {
            is DialogNavigation.Closed -> navigator.execute(NavigationCommand.Pop())
        }
    }
}
