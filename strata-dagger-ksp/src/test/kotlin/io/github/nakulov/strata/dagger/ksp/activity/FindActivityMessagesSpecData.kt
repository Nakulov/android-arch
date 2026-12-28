package io.github.nakulov.strata.dagger.ksp.activity

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR

private const val ACTIVITY_PLACE = "Source1.kt:18"
private const val APP_PLACE = "Source1.kt:20"
private const val APP_MODULE_UNRESOLVED_TEXT = "e: [ksp] ComponentProcessingStep was unable to process " +
    "'search.AppComponent' because 'StrataAppModule' could not be resolved."
private const val IMPORTS = """
        import androidx.compose.runtime.Composable
        import dagger.Component
        import io.github.nakulov.strata.dagger.activity.*
        import io.github.nakulov.strata.dagger.app.StrataApp
        import io.github.nakulov.strata.dagger.scope.ScreenScope
        import io.github.nakulov.strata.dagger.stack.*
        import io.github.nakulov.strata.navigation.Route
        import io.github.nakulov.strata.screen.log.StrataScreenLogger
        import io.github.nakulov.strata.screen.news.*
        import io.github.nakulov.strata.screen.view.*
        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
        import javax.inject.Inject
        import kotlinx.coroutines.flow.MutableStateFlow"""
private const val ACTIVITY_BASE =
    "InjectedActivity<SearchViewState, NoEvents, NoActions, MainRouter, MainView, MainViewModel>(MainViewModel::class)"
private const val START_ROUTE = "override val startRoute: Route = SearchRoute"

fun makeForgottenActivity(): String {
    return makeCode(code = "class MainActivity : $ACTIVITY_BASE { $START_ROUTE }")
}

fun makeForgottenActivityError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$ACTIVITY_PLACE: Добавь @ActivityEntry классу MainActivity: части Activity создаёт Dagger",
    )
}

fun makeNotActivity(): String {
    return makeCode(code = "@ActivityEntry class SearchHelper")
}

fun makeNotActivityError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$ACTIVITY_PLACE: @ActivityEntry ставится на Activity: унаследуй SearchHelper от InjectedActivity",
    )
}

fun makeAbstractActivity(): String {
    return makeCode(code = "@ActivityEntry abstract class BaseActivity : $ACTIVITY_BASE")
}

fun makeAbstractActivityError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$ACTIVITY_PLACE: @ActivityEntry ставится на саму Activity, а не на базовый класс: убери её с BaseActivity",
    )
}

fun makeMistakenActivity(): String {
    return makeCode(
        code = """@ActivityEntry(stack = FilterStack::class) private class MainActivity : $ACTIVITY_BASE { $START_ROUTE }
        private interface FilterStack : Stack""",
        viewScope = "@ScreenScope",
        partScope = "@StackScope",
    )
}

fun makeMistakenActivityErrors(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$ACTIVITY_PLACE: MainActivity не может быть private: сделай её internal",
        "$ACTIVITY_PLACE: Стек FilterStack не может быть private: приложение его не увидит, убери private",
        "$ACTIVITY_PLACE: Убери @ScreenScope с MainView: View переживёт поворот и останется со старыми данными",
        "$ACTIVITY_PLACE: Убери @StackScope с MainViewModel: один объект достался бы всем экранам стека",
        "$ACTIVITY_PLACE: Убери @StackScope с MainRouter: один объект достался бы всем экранам стека",
    )
}

// Без StrataAppModule в modules: иначе добавилась бы ошибка Dagger о ненайденном модуле.
fun makeEmptyStackActivity(): String {
    return makeCode(
        code = """@StrataApp
        @Component
        interface AppComponent

        @ActivityEntry(stack = FilterStack::class)
        class MainActivity : $ACTIVITY_BASE { $START_ROUTE }
        interface FilterStack : Stack""",
    )
}

fun makeEmptyStackActivityErrors(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$APP_PLACE: В FilterStack нет экранов: добавь @ScreenEntry(stack = FilterStack::class) или подключи " +
            "модуль с ними",
    )
}

fun makeMissingStackActivity(): String {
    return makeCode(
        code = """@ActivityEntry(stack = MissingStack::class) class MainActivity : $ACTIVITY_BASE { $START_ROUTE }

        @StrataApp
        @Component(modules = [StrataAppModule::class])
        interface AppComponent""",
    )
}

fun makeMissingStackActivityErrors(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$ACTIVITY_PLACE: Тип в объявлении Activity не найден, поэтому StrataAppModule не создан",
        APP_MODULE_UNRESOLVED_TEXT,
    )
}

fun makeBaseActivity(): String {
    return makeCode(code = "abstract class BaseActivity : $ACTIVITY_BASE")
}

fun makePlainAndroidActivity(): String {
    return makeCode(code = "class AboutActivity : android.app.Activity()")
}

// Проверяемый код — первым после импортов: место ошибки у всех случаев одно.
private fun makeCode(
    code: String,
    viewScope: String = "",
    partScope: String = "",
): String {
    return """
        package search

        $IMPORTS

        $code

        $viewScope
        class MainView @Inject constructor() : StrataView<SearchViewState, NoEvents, NoActions>() {
            @Composable
            override fun Content(state: SearchViewState, actions: NoActions) = Unit
        }

        $partScope
        class MainRouter @Inject constructor(
            logger: StrataScreenLogger,
        ) : Router<NoNavigation, NoActions>(NoNavigation::class, logger) {
            override fun onNavigation(news: NoNavigation) = Unit
        }

        $partScope
        class MainViewModel @Inject constructor() : StrataViewModel<SearchViewState, NoEvents, NoActions, MainRouter>(
            features = emptyList(),
            eventClass = NoEvents::class,
        ) {
            override val viewState = MutableStateFlow(SearchViewState())
            override val actions: NoActions = NoActions
        }
    """
}
