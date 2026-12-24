package io.github.nakulov.strata.sample.sheet.counter.feature.sheet

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.createReactions
import io.github.nakulov.strata.sample.sheet.counter.feature.sheet.model.SheetAction
import io.github.nakulov.strata.sample.sheet.counter.feature.sheet.model.SheetState
import io.github.nakulov.strata.sample.sheet.counter.router.SheetNavigation

// Фича экрана в sheet: счёт; завершение — News в Router. О том, что экран показан в sheet, фича не знает.
internal class SheetFeature :
    Feature<SheetAction, SheetState, SheetAction, SheetNavigation>(
        initialState = SheetState(count = 0),
        actor = SheetActor(),
        reducer = { state, effect ->
            when (effect) {
                is SheetAction.Increment -> state.copy(count = state.count + 1)
                is SheetAction.Finish -> state
            }
        },
        postProcessor = createReactions {
            on<SheetAction.Finish> { _, state -> out(SheetNavigation.Finished(count = state.count)) }
        },
    )
