package io.github.nakulov.strata.sample.sheet.home.router

import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.sheet.api.model.SheetResult
import io.github.nakulov.strata.sample.sheet.counter.router.SheetRoute
import io.github.nakulov.strata.sample.sheet.home.view.SheetHomeActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Router экрана под sheet: открывает sheet, его результат — в действия.
internal class SheetHomeRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<SheetHomeNavigation, SheetHomeActions>(
    navigationClass = SheetHomeNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: SheetHomeNavigation) {
        when (news) {
            is SheetHomeNavigation.OpenSheet -> navigator.execute(NavigationCommand.Push(route = SheetRoute))
        }
    }

    override fun onResult(result: NavigationResult, actions: SheetHomeActions) {
        when (result) {
            is SheetResult -> actions.showResult(result.count)
            else -> super.onResult(result, actions)
        }
    }
}
