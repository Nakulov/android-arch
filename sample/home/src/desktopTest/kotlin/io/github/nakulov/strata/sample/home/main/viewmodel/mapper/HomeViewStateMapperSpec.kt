package io.github.nakulov.strata.sample.home.main.viewmodel.mapper

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.kotest.core.spec.style.BehaviorSpec

class HomeViewStateMapperSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "состояние: ${case.arg1}" },
        case(arg1 = "два пункта", arg2 = makeTwoItemsState(), arg3 = makeTwoItemsViewState()),
        case(arg1 = "нет пунктов", arg2 = makeEmptyState(), arg3 = makeEmptyViewState()),
    ) { name, state, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            HomeViewStateMapper().map(state)
        }
    }
})
