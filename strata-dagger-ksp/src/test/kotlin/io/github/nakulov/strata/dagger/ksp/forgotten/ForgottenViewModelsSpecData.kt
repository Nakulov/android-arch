package io.github.nakulov.strata.dagger.ksp.forgotten

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR

// Первая строка кода случая в makeModuleCode.
private const val CODE_PLACE = "Source1.kt:11"
private const val ITEM_FORGOTTEN = "Экран с ItemViewModel не объявлен: добавь @ScreenEntry с " +
    "createScreenEntry<…, ItemViewModel>() или createContainerEntry<…, ItemViewModel>()"
private const val ITEM_ERROR = "$CODE_PLACE: $ITEM_FORGOTTEN"
private const val PROMO_FORGOTTEN = "Экран с PromoViewModel не объявлен: добавь @ScreenEntry с " +
    "createScreenEntry<…, PromoViewModel>() или createContainerEntry<…, PromoViewModel>()"
private const val PRIVATE_ERROR = "$CODE_PLACE: Объявление экрана не может быть private: сделай его internal"

const val VIEW_MODELS_CODE = """// search.ItemViewModel
// search.SearchViewModel
package io.github.nakulov.strata.dagger.index

"""

fun makeForgotten(): String {
    return makeModuleCode(code = "class ItemViewModel @Inject constructor() : BaseViewModel()")
}

fun makeForgottenError(): List<String> {
    return listOf(COMPILATION_ERROR, ITEM_ERROR)
}

fun makeJakartaForgotten(): String {
    return makeModuleCode(code = "class ItemViewModel @jakarta.inject.Inject constructor() : BaseViewModel()")
}

fun makeOpenForgotten(): String {
    return makeModuleCode(code = "open class ItemViewModel @Inject constructor() : BaseViewModel()")
}

fun makeOpenForgottenError(): List<String> {
    return listOf(COMPILATION_ERROR, "$ITEM_ERROR. Если это базовый класс, убери @Inject")
}

fun makeForgottenChild(): String {
    return makeModuleCode(
        code = """open class ListViewModel : BaseViewModel()
        class ItemViewModel @Inject constructor() : ListViewModel()
        """,
    )
}

fun makeForgottenChildError(): List<String> {
    return listOf(COMPILATION_ERROR, "Source1.kt:12: $ITEM_FORGOTTEN")
}

fun makeNestedForgotten(): String {
    return makeModuleCode(code = "object Item { class ItemViewModel @Inject constructor() : BaseViewModel() }")
}

fun makeNestedForgottenError(): List<String> {
    return listOf(COMPILATION_ERROR, ITEM_ERROR)
}

fun makeTwoForgotten(): String {
    return makeModuleCode(
        code = """class ItemViewModel @Inject constructor() : BaseViewModel()
        class PromoViewModel @Inject constructor() : BaseViewModel()
        """,
    )
}

fun makeTwoForgottenErrors(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        ITEM_ERROR,
        "Source1.kt:12: $PROMO_FORGOTTEN",
    )
}

fun makeManual(): String {
    return makeModuleCode(code = "class ItemViewModel : BaseViewModel()")
}

fun makeAbstractInjected(): String {
    return makeModuleCode(code = "abstract class ItemViewModel @Inject constructor() : BaseViewModel()")
}

fun makeAbstractInjectedError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$CODE_PLACE: @Inject is nonsense on the constructor of an abstract class",
    )
}

fun makeRejectedEntry(): String {
    return makeModuleCode(
        code = """@ScreenEntry private val itemEntry = createScreenEntry<SearchRoute, SearchView, ItemViewModel>()
        class ItemViewModel @Inject constructor() : BaseViewModel()
        """,
    )
}

fun makeRejectedEntryError(): List<String> {
    return listOf(COMPILATION_ERROR, PRIVATE_ERROR)
}

fun makeRejectedNearby(): String {
    return makeModuleCode(
        code = """@ScreenEntry private val itemEntry = createScreenEntry<SearchRoute, SearchView, ItemViewModel>()
        class ItemViewModel @Inject constructor() : BaseViewModel()
        class PromoViewModel @Inject constructor() : BaseViewModel()
        """,
    )
}

fun makeRejectedNearbyError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        PRIVATE_ERROR,
        "Source1.kt:13: $PROMO_FORGOTTEN",
    )
}

fun makeUnresolvedNearby(): String {
    return makeModuleCode(
        code = """@ScreenEntry internal val itemEntry = createScreenEntry<SearchRoute, SearchView, MissingViewModel>()
        class ItemViewModel @Inject constructor() : BaseViewModel()
        """,
    )
}

fun makeUnresolvedNearbyError(): List<String> {
    return listOf(COMPILATION_ERROR, "$CODE_PLACE:82 Unresolved reference 'MissingViewModel'.")
}

fun makeLateViewModel(): String {
    return makeModuleCode(
        code = """@ScreenEntry internal val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
        @ScreenEntry internal val itemEntry = createScreenEntry<ItemRoute, SearchView, ItemViewModel>()

        object ItemRoute : io.github.nakulov.strata.navigation.Route
        class SearchViewModel @Inject constructor() : BaseViewModel()
        class ItemViewModel @Inject constructor() : GeneratedViewModel() {
            override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
            override val actions: NoActions = NoActions
        }
        """,
    )
}

private fun makeModuleCode(code: String): String {
    return """
        package search

        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.screen.news.*
        import io.github.nakulov.strata.screen.view.NoActions
        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
        import javax.inject.Inject
        import kotlinx.coroutines.flow.MutableStateFlow
        import kotlinx.coroutines.flow.StateFlow

        $code

        abstract class BaseViewModel : StrataViewModel<SearchViewState, NoEvents, NoActions, SearchRouter>(
            features = emptyList(),
            eventClass = NoEvents::class,
        ) {
            override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
            override val actions: NoActions = NoActions
        }
    """
}
