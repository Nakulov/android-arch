package io.github.nakulov.strata.sample.counter.main.router

import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.counter.api.model.CounterPickerResult
import io.github.nakulov.strata.sample.counter.main.view.CounterActions
import io.github.nakulov.strata.sample.counter.picker.router.CounterPickerRoute
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Router счётчика: выбор числа — второй экран модуля, открывается своим маршрутом; его результат — в действия.
internal class CounterRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<CounterNavigation, CounterActions>(
    navigationClass = CounterNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: CounterNavigation) {
        when (news) {
            is CounterNavigation.OpenPicker -> navigator.execute(NavigationCommand.Push(route = CounterPickerRoute))
        }
    }

    override fun onResult(result: NavigationResult, actions: CounterActions) {
        when (result) {
            is CounterPickerResult -> actions.applyPicked(result.id)
            else -> super.onResult(result, actions)
        }
    }
}
