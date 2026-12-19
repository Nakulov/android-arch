package io.github.nakulov.strata.sample.wizard.shell.router

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.wizard.api.model.WizardResult
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router
import io.github.nakulov.strata.screen.view.NoActions

// Router оболочки: Navigator записи-контейнера кладёт шаг в стек мастера и снимает мастер с результатом.
internal class WizardRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<WizardNavigation, NoActions>(
    navigationClass = WizardNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: WizardNavigation) {
        when (news) {
            is WizardNavigation.OpenStep -> openStep(news.step)
            is WizardNavigation.Finished -> finish(news.marks)
        }
    }

    private fun openStep(step: Route) {
        navigator.execute(NavigationCommand.OnChild(command = NavigationCommand.Push(route = step)))
    }

    private fun finish(marks: Int) {
        navigator.execute(NavigationCommand.Pop(result = WizardResult(marks = marks)))
    }
}
