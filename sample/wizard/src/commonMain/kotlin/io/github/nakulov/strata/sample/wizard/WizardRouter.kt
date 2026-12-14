package io.github.nakulov.strata.sample.wizard

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Router оболочки: Navigator записи-контейнера кладёт шаг в стек мастера и снимает мастер с результатом.
internal class WizardRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<WizardNavigation, Unit>(
    navigationClass = WizardNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: WizardNavigation) {
        when (news) {
            is WizardNavigation.OpenStep -> openStep(news.step)
            is WizardNavigation.Finished -> finish(news.marks)
        }
    }

    private fun openStep(step: WizardRoute) {
        navigator.execute(NavigationCommand.OnChild(command = NavigationCommand.Push(route = step)))
    }

    private fun finish(marks: Int) {
        navigator.execute(NavigationCommand.Pop(result = WizardResult(marks = marks)))
    }
}
