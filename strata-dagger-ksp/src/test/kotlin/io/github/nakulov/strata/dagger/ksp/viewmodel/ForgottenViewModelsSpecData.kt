package io.github.nakulov.strata.dagger.ksp.viewmodel

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR

private const val ITEM_FORGOTTEN =
    "Экран с ItemViewModel не объявлен: добавь @ScreenEntry со screenEntry<…, ItemViewModel>()"

const val VIEW_MODELS_CODE = """// search.ItemViewModel
// search.SearchViewModel
package io.github.nakulov.strata.dagger.index

"""

fun makeForgotten(): String {
    return makeModuleCode(code = "class ItemViewModel @Inject constructor() : BaseViewModel()")
}

fun makeForgottenError(): List<String> {
    return listOf(COMPILATION_ERROR, "Source1.kt:11: $ITEM_FORGOTTEN")
}

fun makeOpenForgotten(): String {
    return makeModuleCode(code = "open class ItemViewModel @Inject constructor() : BaseViewModel()")
}

fun makeOpenForgottenError(): List<String> {
    return listOf(COMPILATION_ERROR, "Source1.kt:11: $ITEM_FORGOTTEN. Если это базовый класс, убери @Inject")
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
    return listOf(COMPILATION_ERROR, "Source1.kt:11: $ITEM_FORGOTTEN")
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
        "Source1.kt:11: $ITEM_FORGOTTEN",
        "Source1.kt:12: Экран с PromoViewModel не объявлен: добавь @ScreenEntry со screenEntry<…, PromoViewModel>()",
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
        "Source1.kt:11: @Inject is nonsense on the constructor of an abstract class",
    )
}

fun makeRejectedEntry(): String {
    return makeModuleCode(
        code = """@ScreenEntry private val itemEntry = screenEntry<SearchRoute, SearchView, ItemViewModel>()
        class ItemViewModel @Inject constructor() : BaseViewModel()
        """,
    )
}

fun makeRejectedEntryError(): List<String> {
    return listOf(COMPILATION_ERROR, "Source1.kt:11: Объявление экрана не может быть private: сделай его internal")
}

fun makeUnresolvedNearby(): String {
    return makeModuleCode(
        code = """@ScreenEntry internal val itemEntry = screenEntry<SearchRoute, SearchView, MissingViewModel>()
        class ItemViewModel @Inject constructor() : BaseViewModel()
        """,
    )
}

fun makeUnresolvedNearbyError(): List<String> {
    return listOf(COMPILATION_ERROR, "Source1.kt:11:76 Unresolved reference 'MissingViewModel'.")
}

fun makeLateViewModel(): String {
    return makeModuleCode(
        code = """@ScreenEntry internal val searchEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()
        @ScreenEntry internal val itemEntry = screenEntry<ItemRoute, SearchView, ItemViewModel>()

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
