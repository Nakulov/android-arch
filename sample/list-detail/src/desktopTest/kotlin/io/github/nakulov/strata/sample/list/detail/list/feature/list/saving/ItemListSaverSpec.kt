package io.github.nakulov.strata.sample.list.detail.list.feature.list.saving

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.sample.list.detail.list.feature.list.makeEvenList
import io.github.nakulov.strata.sample.list.detail.list.feature.list.makeNewList
import io.kotest.core.spec.style.BehaviorSpec

class ItemListSaverSpec : BehaviorSpec({
    val saver = ItemListSaver()

    shouldReturnTest(
        expected = ItemListSaved(filter = ItemFilter.Even),
        options = TestOptions(name = "save отдаёт только фильтр"),
    ) {
        saver.save(makeEvenList())
    }

    shouldReturnTest(
        expected = makeEvenList(),
        options = TestOptions(name = "restore берёт фильтр, остальное — начальное"),
    ) {
        saver.restore(initial = makeNewList(), saved = ItemListSaved(filter = ItemFilter.Even))
    }

    // Сохранённое состояние переживает смену версии: смена имени поля или значения потеряла бы фильтр.
    withJson {
        shouldDecodeTest(resource = ITEM_LIST_SAVED_RESOURCE, expected = ItemListSaved(filter = ItemFilter.Even))
        shouldEncodeTest(value = ItemListSaved(filter = ItemFilter.Even), resource = ITEM_LIST_SAVED_RESOURCE)
    }
})
