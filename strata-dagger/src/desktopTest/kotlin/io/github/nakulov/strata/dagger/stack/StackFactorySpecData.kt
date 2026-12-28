package io.github.nakulov.strata.dagger.stack

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.graph.SuggestionsStack
import io.github.nakulov.strata.navigation.screen.ScreenFactory

const val RESULTS_IN_MAIN_MESSAGE =
    "Экран Results объявлен в MainStack, а открыт в SuggestionsStack: открой его в MainStack или объяви и в " +
        "SuggestionsStack"
const val RESULTS_IN_TWO_STACKS_MESSAGE =
    "Экран Results объявлен в FilterStack, MainStack, а открыт в SuggestionsStack: открой его в FilterStack, " +
        "MainStack или объяви и в SuggestionsStack"
const val RESULTS_IN_SAME_NAME_MESSAGE =
    "Экран Results объявлен в search.SuggestionsStack, а открыт в " +
        "io.github.nakulov.strata.dagger.graph.SuggestionsStack: открой его в search.SuggestionsStack или объяви и в " +
        "io.github.nakulov.strata.dagger.graph.SuggestionsStack"
const val UNDECLARED_MESSAGE =
    "Экран Undeclared не объявлен ни в одном стеке: добавь @ScreenEntry или подключи его модуль к приложению"

private const val RESULTS_ROUTE = "io.github.nakulov.strata.dagger.fixture.SearchRoute.Results"

fun makeTwoStacksFactory(): StackFactory<SuggestionsStack> {
    return makeSuggestionsFactory(
        resultsStacks = listOf("search.FilterStack", "io.github.nakulov.strata.dagger.stack.MainStack"),
    )
}

fun makeSameNameFactory(): StackFactory<SuggestionsStack> {
    return makeSuggestionsFactory(resultsStacks = listOf(element = "search.SuggestionsStack"))
}

// Стек без экранов: маршрут Results объявлен только в resultsStacks.
@OptIn(StrataDaggerGeneratedApi::class)
private fun makeSuggestionsFactory(resultsStacks: List<String>): StackFactory<SuggestionsStack> {
    val component = object : StackComponent {
        override fun screens(): Set<ScreenFactory<*>> = emptySet()
    }
    return StackFactory(SuggestionsStack::class, mapOf(RESULTS_ROUTE to resultsStacks)) { _ -> component }
}
