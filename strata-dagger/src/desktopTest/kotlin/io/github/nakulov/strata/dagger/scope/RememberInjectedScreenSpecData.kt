package io.github.nakulov.strata.dagger.scope

import androidx.compose.foundation.text.BasicText
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.navigation.test.testNavigationHolder

const val RESULTS_COMPONENT = "компонент"
const val RESULTS_TEXT = "Найденное"
const val HOME_TEXT = "Поиск"

// Компонент и экран — строки: проверяется, когда они создаются, а не что внутри.
@OptIn(StrataDaggerGeneratedApi::class)
fun makeSearchHolder(
    componentSupplier: () -> String,
    screenFunction: (String) -> String,
    logger: StrataNavigationLogger,
): NavigationHolder {
    return testNavigationHolder(
        Screens(
            setOf(
                screen<SearchRoute.Home> { _ -> BasicText(text = HOME_TEXT) },
                screen<SearchRoute.Results> { _ ->
                    val text = rememberInjectedScreen(
                        key = "results",
                        componentSupplier,
                        screenFunction,
                    )
                    BasicText(text)
                },
            ),
        ),
        SearchRoute.Home,
        logger,
    )
}

fun makeResultsRoute(): SearchRoute.Results {
    return SearchRoute.Results(query = "kotlin")
}
