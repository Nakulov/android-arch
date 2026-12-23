package io.github.nakulov.strata.sample.dagger.products

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.withGivens
import io.kotest.core.spec.style.BehaviorSpec

class ConstantProductStorageSpec : BehaviorSpec({
    val storage = ConstantProductStorage()

    shouldReturnTest(expected = makeProducts(), options = TestOptions(name = "все товары")) {
        storage.getProducts()
    }

    withGivens(
        nameFn = { case -> "товар: ${case.arg1}" },
        case(arg1 = KETTLE_ID, arg2 = makeKettle()),
        case(arg1 = SPOON_ID, arg2 = makeSpoon()),
    ) { id, expected ->
        shouldReturnTest(expected) {
            storage.getProduct(id)
        }
    }

    shouldThrowWithMessageTest<IllegalStateException>(message = "Нет товара с id 4") {
        storage.getProduct(id = 4)
    }
})
