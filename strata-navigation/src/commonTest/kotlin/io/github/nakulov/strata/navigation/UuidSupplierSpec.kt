package io.github.nakulov.strata.navigation

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.string.shouldHaveLength

// Единственный тест с Uuid.random(): дальше код и тесты работают с idSupplier.
class UuidSupplierSpec : BehaviorSpec({
    given(name = "новый id") {
        `when` {
            val id = UuidSupplier()()
            then {
                id shouldHaveLength UUID_LENGTH
            }
        }
    }
})
