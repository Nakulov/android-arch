package io.github.nakulov.strata.sample.tabs.page.feature.page.saving

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.kotestkit.shouldReturnTest
import io.kotest.core.spec.style.BehaviorSpec

class PageSaverSpec : BehaviorSpec({
    val saver = PageSaver()

    shouldReturnTest(expected = PageSaved(count = 2), options = TestOptions(name = "save отдаёт только счёт")) {
        saver.save(makeCountedPage())
    }

    shouldReturnTest(
        expected = makeCountedPage(),
        options = TestOptions(name = "restore берёт счёт, остальное — из маршрута"),
    ) {
        saver.restore(initial = makeNewPage(), saved = PageSaved(count = 2))
    }

    // Сохранённое состояние переживает смену версии: смена имени поля потеряла бы счёт страницы.
    withJson {
        shouldDecodeTest(resource = PAGE_SAVED_RESOURCE, expected = PageSaved(count = 2))
        shouldEncodeTest(value = PageSaved(count = 2), resource = PAGE_SAVED_RESOURCE)
    }
})
