package io.github.nakulov.strata.sample.list.detail.detail.feature.detail.saving

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.sample.list.detail.detail.feature.detail.model.ItemDetailState
import io.kotest.core.spec.style.BehaviorSpec

class ItemDetailSaverSpec : BehaviorSpec({
    val saver = ItemDetailSaver()

    shouldReturnTest(
        expected = ItemDetailSaved(count = 2),
        options = TestOptions(name = "save отдаёт только счёт"),
    ) {
        saver.save(ItemDetailState(id = 1, count = 2))
    }

    shouldReturnTest(
        expected = ItemDetailState(id = 1, count = 2),
        options = TestOptions(name = "restore берёт счёт, номер — из маршрута"),
    ) {
        saver.restore(initial = ItemDetailState(id = 1, count = 0), saved = ItemDetailSaved(count = 2))
    }

    // Сохранённое состояние переживает смену версии: смена имени поля потеряла бы счёт элемента.
    withJson {
        shouldDecodeTest(resource = ITEM_DETAIL_SAVED_RESOURCE, expected = ItemDetailSaved(count = 2))
        shouldEncodeTest(value = ItemDetailSaved(count = 2), resource = ITEM_DETAIL_SAVED_RESOURCE)
    }
})
