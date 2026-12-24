package io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.saving

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.makeMug
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductState
import io.kotest.core.spec.style.BehaviorSpec

class ProductSaverSpec : BehaviorSpec({
    val saver = ProductSaver()

    shouldReturnTest(
        expected = ProductSaved(quantity = 2),
        options = TestOptions(name = "save отдаёт количество без товара"),
    ) {
        saver.save(ProductState(product = makeMug(), quantity = 2))
    }

    shouldReturnTest(
        expected = ProductState(quantity = 3),
        options = TestOptions(name = "restore берёт сохранённое количество"),
    ) {
        saver.restore(initial = ProductState(), saved = ProductSaved(quantity = 3))
    }

    // Сохранённое состояние переживает смену версии: смена имени поля потеряла бы количество.
    withJson {
        shouldDecodeTest(resource = PRODUCT_SAVED_RESOURCE, expected = ProductSaved(quantity = 3))
        shouldEncodeTest(value = ProductSaved(quantity = 3), resource = PRODUCT_SAVED_RESOURCE)
    }
})
