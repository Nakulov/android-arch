package io.github.nakulov.strata.sample.home.main.viewmodel.mapper

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.kotest.core.spec.style.BehaviorSpec

class HomeViewStateMapperSpec : BehaviorSpec({
    shouldReturnTest(expected = makeTwoItemsViewState(), options = TestOptions(name = "два пункта")) {
        HomeViewStateMapper().map(makeTwoItemsState())
    }
})
