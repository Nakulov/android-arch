package io.github.nakulov.strata.sample.windows.dialog.feature.dialog

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction
import io.github.nakulov.strata.sample.windows.dialog.feature.dialog.model.DialogAction
import io.github.nakulov.strata.sample.windows.dialog.feature.dialog.model.DialogState
import io.github.nakulov.strata.sample.windows.dialog.router.DialogNavigation

private const val INITIAL_TEXT = "Esc закрывает только диалог"

// Фича диалога: закрытие кнопкой — News в Router. Esc и касание вне диалога закрывает навигация, мимо фичи.
internal class DialogFeature :
    Feature<DialogAction, DialogState, DialogAction, DialogNavigation>(
        initialState = DialogState(text = INITIAL_TEXT),
        actor = DialogActor(),
        reducer = { state, _ -> state },
        postProcessor = { _, effect ->
            when (effect) {
                is DialogAction.Close -> listOf(Reaction.Out(news = DialogNavigation.Closed))
            }
        },
    )
