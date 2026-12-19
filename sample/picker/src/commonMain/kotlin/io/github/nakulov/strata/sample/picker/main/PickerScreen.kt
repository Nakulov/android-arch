package io.github.nakulov.strata.sample.picker.main

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.picker.main.feature.picker.PickerFeature
import io.github.nakulov.strata.sample.picker.main.router.PickerRouter
import io.github.nakulov.strata.sample.picker.main.view.PickerActions
import io.github.nakulov.strata.sample.picker.main.view.PickerView
import io.github.nakulov.strata.sample.picker.main.view.model.PickerViewState
import io.github.nakulov.strata.sample.picker.main.viewmodel.PickerViewModel
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

// selected — текущий цвет вызывающего из маршрута, null — не выбран.
internal class PickerScreen(
    private val selected: String?,
) : StrataScreen<PickerViewState, NoEvents, PickerActions, PickerRouter, PickerViewModel>(
    viewModelClass = PickerViewModel::class,
) {

    override val view: StrataView<PickerViewState, NoEvents, PickerActions> = PickerView()

    override fun createViewModel(): PickerViewModel {
        return PickerViewModel(PickerFeature(selected))
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): PickerRouter {
        return PickerRouter(navigator, logger)
    }
}
