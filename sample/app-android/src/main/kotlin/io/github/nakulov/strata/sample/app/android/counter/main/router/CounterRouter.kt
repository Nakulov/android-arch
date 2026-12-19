package io.github.nakulov.strata.sample.app.android.counter.main.router

import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.contract.createRoute
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.app.android.counter.main.view.CounterActions
import io.github.nakulov.strata.sample.counter.api.CounterPickerContract
import io.github.nakulov.strata.sample.counter.api.model.CounterPickerResult
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Router счётчика: выбор числа — экран приложения, открывается через контракт; его результат — в действия.
internal class CounterRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
    private val picker: CounterPickerContract,
) : Router<CounterNavigation, CounterActions>(
    navigationClass = CounterNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: CounterNavigation) {
        when (news) {
            is CounterNavigation.OpenPicker -> navigator.execute(NavigationCommand.Push(route = picker.createRoute()))
        }
    }

    override fun onResult(result: NavigationResult, actions: CounterActions) {
        when (result) {
            is CounterPickerResult -> actions.applyPicked(result.id)
            else -> super.onResult(result, actions)
        }
    }
}
