package io.github.nakulov.strata.sample.app.android.counter

import android.content.Context
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.view.StrataView

class CounterScreen(
    context: Context,
) : StrataScreen<CounterState, CounterNews.Saved, CounterActions, CounterRouter, CounterViewModel>(
    viewModelClass = CounterViewModel::class,
) {

    override val view: StrataView<CounterState, CounterNews.Saved, CounterActions> = CounterView(context)

    override fun createViewModel(): CounterViewModel {
        return CounterViewModel(CounterFeature())
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): CounterRouter {
        return CounterRouter(navigator, logger)
    }
}
