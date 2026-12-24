package io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.saving

import io.github.nakulov.strata.core.saving.Saver
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductState
import kotlinx.serialization.serializer

// Товар не сохраняется: после убийства процесса его снова даёт хранилище по номеру из params.
internal class ProductSaver : Saver<ProductState, ProductSaved>(serializer<ProductSaved>()) {

    override fun save(state: ProductState): ProductSaved {
        return ProductSaved(quantity = state.quantity)
    }

    override fun restore(initial: ProductState, saved: ProductSaved): ProductState {
        return initial.copy(quantity = saved.quantity)
    }
}
