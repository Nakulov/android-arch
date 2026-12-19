package io.github.nakulov.strata.sample.app.android.counter.main

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.app.android.counter.main.feature.counter.CounterFeature
import io.github.nakulov.strata.sample.app.android.counter.main.router.CounterRouter
import io.github.nakulov.strata.sample.app.android.counter.main.view.CounterActions
import io.github.nakulov.strata.sample.app.android.counter.main.view.CounterView
import io.github.nakulov.strata.sample.app.android.counter.main.view.SavedCountNotice
import io.github.nakulov.strata.sample.app.android.counter.main.view.model.CounterEvent
import io.github.nakulov.strata.sample.app.android.counter.main.view.model.CounterViewState
import io.github.nakulov.strata.sample.app.android.counter.main.viewmodel.CounterViewModel
import io.github.nakulov.strata.sample.counter.api.CounterPickerContract
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.view.StrataView

internal class CounterScreen(
    private val picker: CounterPickerContract,
    notice: SavedCountNotice,
) : StrataScreen<CounterViewState, CounterEvent, CounterActions, CounterRouter, CounterViewModel>(
    viewModelClass = CounterViewModel::class,
) {

    override val view: StrataView<CounterViewState, CounterEvent, CounterActions> = CounterView(notice)

    override fun createViewModel(): CounterViewModel {
        return CounterViewModel(CounterFeature())
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): CounterRouter {
        return CounterRouter(
            navigator,
            logger,
            picker,
        )
    }
}
