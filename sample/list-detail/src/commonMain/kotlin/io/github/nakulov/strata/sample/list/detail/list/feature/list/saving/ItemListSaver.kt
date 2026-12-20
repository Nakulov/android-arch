package io.github.nakulov.strata.sample.list.detail.list.feature.list.saving

import io.github.nakulov.strata.core.saving.Saver
import io.github.nakulov.strata.sample.list.detail.list.feature.list.model.ItemListState
import kotlinx.serialization.serializer

// Результат фильтра приходит один раз: без сохранения убийство процесса его бы потеряло.
internal class ItemListSaver : Saver<ItemListState, ItemListSaved>(serializer<ItemListSaved>()) {

    override fun save(state: ItemListState): ItemListSaved {
        return ItemListSaved(filter = state.filter)
    }

    override fun restore(initial: ItemListState, saved: ItemListSaved): ItemListState {
        return initial.copy(filter = saved.filter)
    }
}
