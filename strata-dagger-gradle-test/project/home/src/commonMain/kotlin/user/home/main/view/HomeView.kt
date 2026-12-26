package user.home.main.view

import androidx.compose.runtime.Composable
import io.github.nakulov.strata.navigation.screen.ContainerScope
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StrataContainerView
import user.shared.PlainViewState
import javax.inject.Inject

internal class HomeView
@Inject constructor() : StrataContainerView<PlainViewState, NoEvents, NoActions>() {

    @Composable
    override fun Content(
        scope: ContainerScope,
        state: PlainViewState,
        actions: NoActions,
    ) {
        scope.Content()
    }
}
