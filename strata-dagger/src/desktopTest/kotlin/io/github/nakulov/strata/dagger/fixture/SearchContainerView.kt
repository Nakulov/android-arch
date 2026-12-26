package io.github.nakulov.strata.dagger.fixture

import androidx.compose.runtime.Composable
import io.github.nakulov.strata.navigation.screen.ContainerScope
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StrataContainerView

class SearchContainerView : StrataContainerView<SearchViewState, NoEvents, NoActions>() {

    @Composable
    override fun Content(
        scope: ContainerScope,
        state: SearchViewState,
        actions: NoActions,
    ) {
        scope.Content()
    }
}
