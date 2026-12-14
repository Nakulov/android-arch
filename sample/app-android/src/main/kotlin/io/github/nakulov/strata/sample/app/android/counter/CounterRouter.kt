package io.github.nakulov.strata.sample.app.android.counter

import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.app.android.navigation.DemoResult
import io.github.nakulov.strata.sample.app.android.navigation.DemoRoute
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

class CounterRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<CounterNavigation, CounterActions>(
    navigationClass = CounterNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: CounterNavigation) {
        when (news) {
            is CounterNews.OpenPicker -> navigator.execute(NavigationCommand.Push(route = DemoRoute.Picker))
        }
    }

    override fun onResult(result: NavigationResult, actions: CounterActions) {
        when (result) {
            is DemoResult -> actions.applyPicked(result.id)
            else -> super.onResult(result, actions)
        }
    }
}
