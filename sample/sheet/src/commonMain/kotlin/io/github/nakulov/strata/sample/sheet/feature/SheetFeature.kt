package io.github.nakulov.strata.sample.sheet.feature

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction
import io.github.nakulov.strata.sample.sheet.navigation.SheetNavigation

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
        postProcessor = { state, effect ->
            when (effect) {
                is SheetAction.Finish -> listOf(Reaction.Out(news = SheetNavigation.Finished(count = state.count)))
                is SheetAction.Increment -> emptyList()
            }
        },
    )
