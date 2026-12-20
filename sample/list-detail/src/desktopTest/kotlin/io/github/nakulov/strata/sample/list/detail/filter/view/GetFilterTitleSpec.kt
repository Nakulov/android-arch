package io.github.nakulov.strata.sample.list.detail.filter.view

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.kotest.core.spec.style.BehaviorSpec

class GetFilterTitleSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "фильтр ${case.arg2}" },
        case(arg1 = "Все", arg2 = ItemFilter.All),
        case(arg1 = "Чётные", arg2 = ItemFilter.Even),
        case(arg1 = "Нечётные", arg2 = ItemFilter.Odd),
    ) { expected, filter ->
        shouldReturnTest(expected) {
            getFilterTitle(filter)
        }
    }
})
