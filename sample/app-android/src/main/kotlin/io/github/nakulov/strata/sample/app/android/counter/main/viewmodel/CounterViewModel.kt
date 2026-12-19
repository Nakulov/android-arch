package io.github.nakulov.strata.sample.app.android.counter.main.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.app.android.counter.main.feature.counter.CounterFeature
import io.github.nakulov.strata.sample.app.android.counter.main.feature.counter.model.CounterAction
import io.github.nakulov.strata.sample.app.android.counter.main.router.CounterRouter
import io.github.nakulov.strata.sample.app.android.counter.main.view.CounterActions
import io.github.nakulov.strata.sample.app.android.counter.main.view.model.CounterEvent
import io.github.nakulov.strata.sample.app.android.counter.main.view.model.CounterViewState
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

// Журнал видимости — для ручной проверки причин onCreate / onVisible / onHidden на устройстве.
internal class CounterViewModel(
    private val feature: CounterFeature,
) : StrataViewModel<CounterViewState, CounterEvent, CounterActions, CounterRouter>(
    features = listOf(feature),
    eventClass = CounterEvent::class,
),
    CounterActions {

    override val viewState: StateFlow<CounterViewState> = viewStateOf(feature) { state ->
        CounterViewState(count = state.count, visibilityLog = state.visibilityLog)
    }

    override val actions: CounterActions
        get() = this

    override fun increment() {
        feature.accept(CounterAction.Increment)
    }

    override fun save() {
        feature.accept(CounterAction.Save)
    }

    override fun openPicker() {
        feature.accept(CounterAction.OpenPicker)
    }

    override fun applyPicked(id: Long) {
        feature.accept(CounterAction.Pick(count = id.toInt()))
    }

    override fun onCreate() {
        feature.accept(CounterAction.Record(entry = "onCreate"))
    }

    override fun onVisible(reason: VisibilityReason) {
        feature.accept(CounterAction.Record(entry = "onVisible($reason)"))
    }

    override fun onHidden(reason: VisibilityReason) {
        feature.accept(CounterAction.Record(entry = "onHidden($reason)"))
    }
}
