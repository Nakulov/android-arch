package io.github.nakulov.strata.sample.counter.picker.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.counter.api.model.CounterPickerResult
import io.github.nakulov.strata.sample.counter.picker.view.CounterPickerActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Router выбора числа: снимает свою запись с результатом.
internal class CounterPickerRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<CounterPickerNavigation, CounterPickerActions>(
    navigationClass = CounterPickerNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: CounterPickerNavigation) {
        when (news) {
            is CounterPickerNavigation.Picked -> finish(news.id)
        }
    }

    private fun finish(id: Long) {
        navigator.execute(NavigationCommand.Pop(result = CounterPickerResult(id = id)))
    }
}
