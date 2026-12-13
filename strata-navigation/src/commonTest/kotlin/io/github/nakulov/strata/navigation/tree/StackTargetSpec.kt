package io.github.nakulov.strata.navigation.tree

import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.navigation.makeFeedEntry
import io.github.nakulov.strata.navigation.makeItemEntry
import io.kotest.core.spec.style.BehaviorSpec

class StackTargetSpec : BehaviorSpec({
    shouldReturnTest(expected = listOf(makeFeedEntry(), makeItemEntry())) {
        makeFeedTarget().entries
    }
    shouldReturnTest(expected = makeFeedRootState()) {
        makeFeedTarget().withEntries(listOf(makeFeedEntry()))
    }
})
