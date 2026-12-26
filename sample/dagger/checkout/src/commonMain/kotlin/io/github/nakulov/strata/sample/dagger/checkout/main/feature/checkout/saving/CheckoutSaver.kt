package io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.saving

import io.github.nakulov.strata.core.saving.Saver
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutState
import kotlinx.serialization.serializer

// Сохраняется только выбор пользователя: количество приходит из маршрута, товар снова даёт хранилище.
internal class CheckoutSaver : Saver<CheckoutState, CheckoutSaved>(serializer<CheckoutSaved>()) {

    override fun save(state: CheckoutState): CheckoutSaved {
        return CheckoutSaved(delivery = state.delivery)
    }

    override fun restore(initial: CheckoutState, saved: CheckoutSaved): CheckoutState {
        return initial.copy(delivery = saved.delivery)
    }
}
