package io.github.nakulov.strata.sample.sheet.home.feature.home

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction
import io.github.nakulov.strata.sample.sheet.home.feature.home.model.SheetHomeAction
import io.github.nakulov.strata.sample.sheet.home.feature.home.model.SheetHomeState
import io.github.nakulov.strata.sample.sheet.home.feature.home.saving.SheetHomeSaver
import io.github.nakulov.strata.sample.sheet.home.router.SheetHomeNavigation

// Фича экрана под sheet: последний результат sheet; открытие sheet — News в Router.
internal class SheetHomeFeature :
    Feature<SheetHomeAction, SheetHomeState, SheetHomeAction, SheetHomeNavigation>(
        initialState = SheetHomeState(),
        actor = SheetHomeActor(),
        reducer = { state, effect ->
            when (effect) {
                is SheetHomeAction.ShowResult -> state.copy(count = effect.count)
                is SheetHomeAction.OpenSheet -> state
            }
        },
        postProcessor = { _, effect ->
            when (effect) {
                is SheetHomeAction.OpenSheet -> listOf(Reaction.Out(news = SheetHomeNavigation.OpenSheet))
                is SheetHomeAction.ShowResult -> emptyList()
            }
        },
        saver = SheetHomeSaver(),
    )
