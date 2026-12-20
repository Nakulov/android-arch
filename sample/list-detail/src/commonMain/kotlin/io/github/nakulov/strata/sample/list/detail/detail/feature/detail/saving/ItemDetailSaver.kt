package io.github.nakulov.strata.sample.list.detail.detail.feature.detail.saving

import io.github.nakulov.strata.core.saving.Saver
import io.github.nakulov.strata.sample.list.detail.detail.feature.detail.model.ItemDetailState
import kotlinx.serialization.serializer

// Номер не сохраняется: он приходит из маршрута элемента.
internal class ItemDetailSaver : Saver<ItemDetailState, ItemDetailSaved>(serializer<ItemDetailSaved>()) {

    override fun save(state: ItemDetailState): ItemDetailSaved {
        return ItemDetailSaved(count = state.count)
    }

    override fun restore(initial: ItemDetailState, saved: ItemDetailSaved): ItemDetailState {
        return initial.copy(count = saved.count)
    }
}
