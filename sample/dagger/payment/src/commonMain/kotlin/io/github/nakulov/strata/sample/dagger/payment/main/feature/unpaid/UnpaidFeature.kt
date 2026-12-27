package io.github.nakulov.strata.sample.dagger.payment.main.feature.unpaid

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.createReactions
import io.github.nakulov.strata.sample.dagger.payment.main.feature.unpaid.model.UnpaidAction
import io.github.nakulov.strata.sample.dagger.payment.main.feature.unpaid.model.UnpaidEffect
import io.github.nakulov.strata.sample.dagger.payment.main.feature.unpaid.model.UnpaidState
import io.github.nakulov.strata.sample.dagger.payment.main.router.UnpaidNavigation
import javax.inject.Inject

internal class UnpaidFeature
@Inject constructor(
    actor: UnpaidActor,
) : Feature<UnpaidAction, UnpaidState, UnpaidEffect, UnpaidNavigation>(
    initialState = UnpaidState(orders = emptyList()),
    actor = actor,
    reducer = { state, effect ->
        when (effect) {
            is UnpaidEffect.Loaded -> state.copy(orders = effect.orders)
            is UnpaidEffect.OrderOpened -> state
        }
    },
    preProcessor = createReactions {
        on<UnpaidEffect.OrderOpened> { effect, _ -> out(UnpaidNavigation.OpenConfirm(orderId = effect.orderId)) }
    },
)
