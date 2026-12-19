package io.github.nakulov.strata.sample.sheet.counter.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.sheet.api.model.SheetResult
import io.github.nakulov.strata.sample.sheet.counter.view.SheetActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Router экрана в sheet — такой же, как у экрана на всё окно: снимает свою запись с результатом.
internal class SheetRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<SheetNavigation, SheetActions>(
    navigationClass = SheetNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: SheetNavigation) {
        when (news) {
            is SheetNavigation.Finished -> finish(news.count)
        }
    }

    private fun finish(count: Int) {
        navigator.execute(NavigationCommand.Pop(result = SheetResult(count = count)))
    }
}
