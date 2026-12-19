package io.github.nakulov.strata.sample.picker.main.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.picker.api.model.PickerResult
import io.github.nakulov.strata.sample.picker.main.view.PickerActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Router выбора цвета: закрывает экран результатом контракта — о нём знает только Router.
internal class PickerRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<PickerNavigation, PickerActions>(
    navigationClass = PickerNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: PickerNavigation) {
        when (news) {
            is PickerNavigation.Picked -> finish(PickerResult.Picked(color = news.color))
            is PickerNavigation.Cleared -> finish(PickerResult.Cleared)
        }
    }

    private fun finish(result: PickerResult) {
        navigator.execute(NavigationCommand.Pop(result = result))
    }
}
