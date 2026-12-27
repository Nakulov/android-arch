package io.github.nakulov.strata.dagger.graph.suggestions

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.dagger.graph.ResultsAppComponent
import io.github.nakulov.strata.dagger.stack.rememberStack
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.host.rememberNavigationHolder

// Исключение KT-TEST-6: окно со своим владельцем, как у пользователя. Стек просят раньше навигации — при этом порядке
// хранилище отпускает его раньше экранов.
@Composable
fun StackWindow(owner: ViewModelStoreOwner, component: ResultsAppComponent) {
    CompositionLocalProvider(LocalViewModelStoreOwner provides owner) {
        val stack = rememberStack(component.getSuggestionsStack())
        StrataNavHost(rememberNavigationHolder(stack.screens, SearchRoute.Suggestions(query = "k")))
    }
}
