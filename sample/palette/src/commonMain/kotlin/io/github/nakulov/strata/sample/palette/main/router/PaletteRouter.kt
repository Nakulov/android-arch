package io.github.nakulov.strata.sample.palette.main.router

import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.palette.main.view.PaletteActions
import io.github.nakulov.strata.sample.picker.api.PickerContract
import io.github.nakulov.strata.sample.picker.api.model.PickerInput
import io.github.nakulov.strata.sample.picker.api.model.PickerResult
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Router палитры: выбор цвета — экран другого модуля, открывается через контракт; его результат — в действия.
internal class PaletteRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
    private val picker: PickerContract,
) : Router<PaletteNavigation, PaletteActions>(navigationClass = PaletteNavigation::class, logger) {

    override fun onNavigation(news: PaletteNavigation) {
        when (news) {
            is PaletteNavigation.OpenPicker -> openPicker(news.selected)
        }
    }

    override fun onResult(result: NavigationResult, actions: PaletteActions) {
        when (result) {
            is PickerResult.Picked -> actions.select(result.color)
            is PickerResult.Cleared -> actions.clear()
            else -> super.onResult(result, actions)
        }
    }

    private fun openPicker(selected: String?) {
        navigator.execute(NavigationCommand.Push(route = picker.createRoute(PickerInput(selected = selected))))
    }
}
