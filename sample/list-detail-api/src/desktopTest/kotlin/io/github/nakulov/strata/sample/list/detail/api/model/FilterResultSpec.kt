package io.github.nakulov.strata.sample.list.detail.api.model

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.NavigationResult
import io.kotest.core.spec.style.BehaviorSpec

private const val ALL_RESOURCE = "list_detail/filter_result_all.json"
private const val EVEN_RESOURCE = "list_detail/filter_result_even.json"
private const val ODD_RESOURCE = "list_detail/filter_result_odd.json"

class FilterResultSpec : BehaviorSpec({
    // Незабранный результат попадает в сохранённое дерево: образец ловит смену имени и формата.
    withJson(json = makeResultsJson()) {
        shouldDecodeTest<NavigationResult>(resource = ALL_RESOURCE, expected = FilterResult(filter = ItemFilter.All))
        shouldDecodeTest<NavigationResult>(resource = EVEN_RESOURCE, expected = FilterResult(filter = ItemFilter.Even))
        shouldDecodeTest<NavigationResult>(resource = ODD_RESOURCE, expected = FilterResult(filter = ItemFilter.Odd))
        shouldEncodeTest<NavigationResult>(value = FilterResult(filter = ItemFilter.All), resource = ALL_RESOURCE)
        shouldEncodeTest<NavigationResult>(value = FilterResult(filter = ItemFilter.Even), resource = EVEN_RESOURCE)
        shouldEncodeTest<NavigationResult>(value = FilterResult(filter = ItemFilter.Odd), resource = ODD_RESOURCE)
    }
})
