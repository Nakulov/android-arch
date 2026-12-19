package io.github.nakulov.strata.sample.counter.picker

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.counter.picker.feature.picker.CounterPickerFeature
import io.github.nakulov.strata.sample.counter.picker.router.CounterPickerRouter
import io.github.nakulov.strata.sample.counter.picker.view.CounterPickerActions
import io.github.nakulov.strata.sample.counter.picker.view.CounterPickerView
import io.github.nakulov.strata.sample.counter.picker.view.model.CounterPickerViewState
import io.github.nakulov.strata.sample.counter.picker.viewmodel.CounterPickerViewModel
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

internal class CounterPickerScreen :
    StrataScreen<CounterPickerViewState, NoEvents, CounterPickerActions, CounterPickerRouter, CounterPickerViewModel>(
        viewModelClass = CounterPickerViewModel::class,
    ) {

    override val view: StrataView<CounterPickerViewState, NoEvents, CounterPickerActions> = CounterPickerView()

    override fun createViewModel(): CounterPickerViewModel {
        return CounterPickerViewModel(CounterPickerFeature())
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): CounterPickerRouter {
        return CounterPickerRouter(navigator, logger)
    }
}
