package io.github.nakulov.strata.dagger.ksp.duplicate

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR
import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE

private const val SEARCH_ENTRY =
    "@ScreenEntry internal val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()"
private const val PROMO_ENTRY =
    "@ScreenEntry internal val promoEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()"
private const val TWICE_TEXT =
    "Source1.kt:12: Маршрут search.SearchRoute объявлен в MainStack дважды: search.searchEntry и " +
        "search.promoEntry. Оставь одно объявление"

fun makeTwiceEntries(): String {
    return makeEntries(
        code = """$SEARCH_ENTRY
        $PROMO_ENTRY
        """,
    )
}

fun makeTwiceError(): List<String> {
    return listOf(COMPILATION_ERROR, TWICE_TEXT)
}

fun makeThriceEntries(): String {
    return makeEntries(
        code = """$SEARCH_ENTRY
        $PROMO_ENTRY
        @ScreenEntry internal val saleEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
        """,
    )
}

fun makeThriceError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:12: Маршрут search.SearchRoute объявлен в MainStack несколько раз: search.searchEntry, " +
            "search.promoEntry, search.saleEntry. Оставь одно объявление",
    )
}

fun makeTwoRepeatsEntries(): String {
    return makeEntries(
        code = """$SEARCH_ENTRY
        $PROMO_ENTRY
        @ScreenEntry internal val itemEntry = createScreenEntry<ItemRoute, SearchView, SearchViewModel>()
        @ScreenEntry internal val saleEntry = createScreenEntry<ItemRoute, SearchView, SearchViewModel>()

        object ItemRoute : Route
        """,
    )
}

fun makeTwoRepeatsError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        TWICE_TEXT,
        "Source1.kt:14: Маршрут search.ItemRoute объявлен в MainStack дважды: search.itemEntry и search.saleEntry. " +
            "Оставь одно объявление",
    )
}

// lateEntry читается вторым, хотя в файле стоит первым: до этого нет GeneratedRouter.
fun makeLateEntries(): String {
    return makeEntries(
        code = """@ScreenEntry internal val lateEntry = createScreenEntry<SearchRoute, SearchView, LateViewModel>()
        $SEARCH_ENTRY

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
        "Source1.kt:11: Маршрут search.SearchRoute объявлен в MainStack дважды: search.searchEntry и " +
            "search.lateEntry. Оставь одно объявление",
    )
}

fun makePrivateNearbyEntries(): String {
    return makeEntries(
        code = """$SEARCH_ENTRY
        $PROMO_ENTRY
        @ScreenEntry private val itemEntry = createScreenEntry<ItemRoute, SearchView, SearchViewModel>()

        object ItemRoute : Route
        """,
    )
}

fun makePrivateNearbyError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:13: Объявление экрана не может быть private: сделай его internal",
        TWICE_TEXT,
    )
}

// Вложенный SearchRoute: короткое имя то же, а класс другой.
fun makeSameNameEntries(): String {
    return makeEntries(
        code = """$SEARCH_ENTRY
        @ScreenEntry internal val promoEntry = createScreenEntry<Promo.SearchRoute, SearchView, SearchViewModel>()

        object Promo { object SearchRoute : Route }
        """,
    )
}

// Указатель публичный, а маршрут — нет.
fun makeInternalRouteEntry(): String {
    return makeEntries(
        code = """@ScreenEntry internal val itemEntry = createScreenEntry<ItemRoute, SearchView, SearchViewModel>()

        internal object ItemRoute : Route
        """,
    )
}

fun makeTwiceContract(): String {
    return makeContracts(
        code = """@ContractEntry internal fun createItemContract(): ItemContract = ItemContract { _ -> SearchRoute }
        internal fun createPromoContract(route: Route): ItemContract = ItemContract { _ -> route }
        @ContractEntry internal fun createPromoContract(): ItemContract = ItemContract { _ -> SearchRoute }

        fun interface ItemContract : ScreenContract<Unit>
        """,
    )
}

fun makeTwiceContractError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:9: Контракт search.ItemContract объявлен дважды: search.createItemContract и " +
            "search.createPromoContract. Оставь одно объявление",
    )
}

fun makeAliasArgumentContracts(): String {
    return makeContracts(
        code = """@ContractEntry
        internal fun createTextsContract(): ScreenContract<Map<*, String?>> = ScreenContract { _ -> SearchRoute }
        @ContractEntry
        internal fun createAliasContract(): ScreenContract<Items<Text>> = ScreenContract { _ -> SearchRoute }

        typealias Text = String?
        typealias Items<T> = Map<*, T>
        """,
    )
}

fun makeAliasArgumentError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:10: Контракт io.github.nakulov.strata.navigation.contract.ScreenContract<" +
            "kotlin.collections.Map<*, kotlin.String?>> объявлен дважды: search.createTextsContract и " +
            "search.createAliasContract. Оставь одно объявление",
    )
}

fun makeOtherArgumentContracts(): String {
    return makeContracts(
        code = """@ContractEntry
        internal fun createTextContract(): ScreenContract<String> = ScreenContract { _ -> SearchRoute }
        @ContractEntry
        internal fun createNumberContract(): ScreenContract<Int> = ScreenContract { _ -> SearchRoute }
        """,
    )
}

private fun makeContracts(code: String): String {
    return """
        package search

        import io.github.nakulov.strata.dagger.contract.ContractEntry
        import io.github.nakulov.strata.navigation.Route
        import io.github.nakulov.strata.navigation.contract.ScreenContract

        $code
    """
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
        $VIEW_MODEL_CODE
    """
}
