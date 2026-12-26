package io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.createReactions
import io.github.nakulov.strata.core.processor.next
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutAction
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutEffect
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutParams
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutState
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.saving.CheckoutSaver
import io.github.nakulov.strata.sample.dagger.checkout.main.router.CheckoutNavigation
import javax.inject.Inject

// Общая фича шагов: живёт во ViewModel контейнера, шаги получают её как FeatureHandle.
internal class CheckoutFeature
@Inject constructor(
    params: CheckoutParams,
    actor: CheckoutActor,
) : Feature<CheckoutAction, CheckoutState, CheckoutEffect, CheckoutNavigation>(
    initialState = CheckoutState(quantity = params.quantity),
    actor = actor,
    reducer = { state, effect ->
        when (effect) {
            is CheckoutEffect.Loaded -> state.copy(product = effect.product)
            is CheckoutEffect.DeliverySelected -> state.copy(delivery = effect.delivery)
            is CheckoutEffect.ReviewOpened -> state
            is CheckoutEffect.DeliveryReturned -> state
            is CheckoutEffect.OrderRequested -> state.copy(isOrdered = true)
            is CheckoutEffect.Ordered -> state
            is CheckoutEffect.Closed -> state
        }
    },
    preProcessor = createReactions {
        on<CheckoutEffect.ReviewOpened> { _, _ -> out(CheckoutNavigation.OpenReview) }
        on<CheckoutEffect.DeliveryReturned> { _, _ -> out(CheckoutNavigation.ReturnToDelivery) }
        on<CheckoutEffect.OrderRequested> { _, state ->
            if (!state.isOrdered) {
                next(CheckoutAction.SaveOrder)
            }
        }
        on<CheckoutEffect.Ordered> { _, _ -> out(CheckoutNavigation.Finished) }
        on<CheckoutEffect.Closed> { _, _ -> out(CheckoutNavigation.Closed) }
    },
    saver = CheckoutSaver(),
)
