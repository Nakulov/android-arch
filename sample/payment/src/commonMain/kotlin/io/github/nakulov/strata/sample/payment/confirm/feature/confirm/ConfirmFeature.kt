package io.github.nakulov.strata.sample.payment.confirm.feature.confirm

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.sample.payment.confirm.feature.confirm.model.ConfirmAction
import io.github.nakulov.strata.sample.payment.confirm.feature.confirm.model.ConfirmState
import io.github.nakulov.strata.sample.payment.confirm.feature.confirm.saving.ConfirmSaver
import io.github.nakulov.strata.screen.news.NoNavigation

// Фича подтверждения: раскрывает и прячет пояснение. Переходов нет — «Оплатить» и «Отменить» нажимают на панели.
internal class ConfirmFeature :
    Feature<ConfirmAction, ConfirmState, ConfirmAction, NoNavigation>(
        initialState = ConfirmState(),
        actor = ConfirmActor(),
        reducer = { state, effect ->
            when (effect) {
                is ConfirmAction.ToggleHint -> state.copy(isHintShown = !state.isHintShown)
            }
        },
        saver = ConfirmSaver(),
    )
