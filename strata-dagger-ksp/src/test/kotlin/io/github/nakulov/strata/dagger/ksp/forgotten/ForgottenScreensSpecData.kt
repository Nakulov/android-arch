package io.github.nakulov.strata.dagger.ksp.forgotten

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR
import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE

private const val FORGOTTEN = "Экран SearchScreen не объявлен: добавь @ScreenEntry с " +
    "createCustomScreenEntry<…, SearchScreen>(). Если это базовый класс, сделай его abstract"
private const val PLAIN_ENTRY =
    "@ScreenEntry internal val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()"
private const val PARAMETERS = "parts: ScreenParts<SearchView, SearchViewModel, SearchRouter>"
private const val BASE =
    "InjectedScreen<SearchViewState, NoEvents, NoActions, SearchRouter, SearchViewModel>(SearchViewModel::class, parts)"
private const val SCREEN = "class SearchScreen @Inject constructor($PARAMETERS) : $BASE"

const val SCREENS_CODE = """// search.SearchScreen
package io.github.nakulov.strata.dagger.index

"""

fun makeForgottenScreen(): String {
    return makeScreenCode(code = SCREEN)
}

fun makeForgottenScreenError(): List<String> {
    return listOf(COMPILATION_ERROR, "Source1.kt:11: $FORGOTTEN")
}

fun makeUnusedScreen(): String {
    return makeScreenCode(
        code = """$PLAIN_ENTRY
        $SCREEN""",
    )
}

fun makeUnusedScreenError(): List<String> {
    return listOf(COMPILATION_ERROR, "Source1.kt:12: $FORGOTTEN")
}

fun makeManualScreen(): String {
    return makeScreenCode(
        code = """$PLAIN_ENTRY
        class SearchScreen($PARAMETERS) : $BASE""",
    )
}

fun makeBaseScreen(): String {
    return makeScreenCode(
        code = """$PLAIN_ENTRY
        abstract class SearchScreen($PARAMETERS) : $BASE""",
    )
}

// ViewModel этого класса — параметр типа, а не класс.
fun makeOpenBaseScreen(): String {
    return makeScreenCode(
        code = """$PLAIN_ENTRY
        open class SearchScreen<VM : StrataViewModel<SearchViewState, NoEvents, NoActions, SearchRouter>>
        @Inject constructor(
            viewModelClass: kotlin.reflect.KClass<VM>,
            parts: ScreenParts<SearchView, VM, SearchRouter>,
        ) : InjectedScreen<SearchViewState, NoEvents, NoActions, SearchRouter, VM>(viewModelClass, parts)""",
    )
}

fun makeRejectedScreen(): String {
    return makeScreenCode(
        code = """@ScreenEntry private val searchEntry = createCustomScreenEntry<SearchRoute, SearchScreen>()
        $SCREEN""",
    )
}

fun makeRejectedScreenError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:11: Объявление экрана не может быть private: сделай его internal",
    )
}

fun makeUnresolvedScreen(): String {
    return makeScreenCode(
        code = """$PLAIN_ENTRY
        class SearchScreen @Inject constructor(parts: ScreenParts<SearchView, MissingViewModel, SearchRouter>) :
            InjectedScreen<SearchViewState, NoEvents, NoActions, SearchRouter, MissingViewModel>(
                MissingViewModel::class,
                parts,
            )""",
    )
}

fun makeUnresolvedScreenError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:12: $FORGOTTEN",
        "e: [ksp] InjectProcessingStep was unable to process 'SearchScreen(io.github.nakulov.strata.dagger.screen." +
            "ScreenParts<search.SearchView,MissingViewModel,search.SearchRouter>)' because 'MissingViewModel' could " +
            "not be resolved.",
    )
}

fun makeDeclaredScreen(): String {
    return makeScreenCode(
        code = """@ScreenEntry internal val searchEntry = createCustomScreenEntry<SearchRoute, SearchScreen>()
        $SCREEN""",
    )
}

private fun makeScreenCode(code: String): String {
    return """
        package search

        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.dagger.screen.*
        import io.github.nakulov.strata.screen.news.*
        import io.github.nakulov.strata.screen.view.*
        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
        import javax.inject.Inject
        import kotlinx.coroutines.flow.*

        $code
        $VIEW_MODEL_CODE
    """
}
