package io.github.nakulov.strata.dagger.ksp.route

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR

fun makeTwiceEntries(): String {
    return makeEntries(
        code = """@ScreenEntry internal val searchEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()
        @ScreenEntry internal val promoEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()
        """,
    )
}

fun makeTwiceError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:12: Маршрут search.SearchRoute объявлен дважды: search.searchEntry и search.promoEntry. " +
            "Оставь одно объявление",
    )
}

fun makeThriceEntries(): String {
    return makeEntries(
        code = """@ScreenEntry internal val searchEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()
        @ScreenEntry internal val promoEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()
        @ScreenEntry internal val saleEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()
        """,
    )
}

fun makeThriceError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:12: Маршрут search.SearchRoute объявлен несколько раз: search.searchEntry, search.promoEntry, " +
            "search.saleEntry. Оставь одно объявление",
    )
}

// lateEntry читается вторым, хотя в файле стоит первым: до этого нет GeneratedRouter.
fun makeLateEntries(): String {
    return makeEntries(
        code = """@ScreenEntry internal val lateEntry = screenEntry<SearchRoute, SearchView, LateViewModel>()
        @ScreenEntry internal val searchEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()

        class LateViewModel @Inject constructor() :
            StrataViewModel<SearchViewState, NoEvents, NoActions, GeneratedRouter>(
                features = emptyList(),
                eventClass = NoEvents::class,
            ) {
            override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
            override val actions: NoActions = NoActions
        }
        """,
    )
}

fun makeLateError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:11: Маршрут search.SearchRoute объявлен дважды: search.searchEntry и search.lateEntry. " +
            "Оставь одно объявление",
    )
}

fun makePrivateNearbyEntries(): String {
    return makeEntries(
        code = """@ScreenEntry internal val searchEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()
        @ScreenEntry internal val promoEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()
        @ScreenEntry private val itemEntry = screenEntry<ItemRoute, SearchView, SearchViewModel>()

        object ItemRoute : Route
        """,
    )
}

fun makePrivateNearbyError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:13: Объявление экрана не может быть private: сделай его internal",
        "Source1.kt:12: Маршрут search.SearchRoute объявлен дважды: search.searchEntry и search.promoEntry. " +
            "Оставь одно объявление",
    )
}

// Вложенный SearchRoute: короткое имя то же, а класс другой.
fun makeSameNameEntries(): String {
    return makeEntries(
        code = """@ScreenEntry internal val searchEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()
        @ScreenEntry internal val promoEntry = screenEntry<Promo.SearchRoute, SearchView, SearchViewModel>()

        object Promo { object SearchRoute : Route }
        """,
    )
}

// Без компонента приложения: повтор показывает сам модуль.
private fun makeEntries(code: String): String {
    return """
        package search

        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.navigation.Route
        import io.github.nakulov.strata.screen.news.NoEvents
        import io.github.nakulov.strata.screen.view.NoActions
        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
        import javax.inject.Inject
        import kotlinx.coroutines.flow.*

        $code
    """
}
