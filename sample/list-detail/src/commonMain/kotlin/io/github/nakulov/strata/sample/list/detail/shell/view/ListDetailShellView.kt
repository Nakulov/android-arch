package io.github.nakulov.strata.sample.list.detail.shell.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.nakulov.strata.navigation.host.containerPanel
import io.github.nakulov.strata.navigation.screen.ContainerScope
import io.github.nakulov.strata.sample.list.detail.shell.view.model.ListDetailShellViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataContainerView

// Панель вкладок видна, пока виден список: на узком окне открытый элемент занимает всё окно, и панель уезжает с ним.
internal class ListDetailShellView :
    StrataContainerView<ListDetailShellViewState, NoEvents, ListDetailShellActions>() {

    @Composable
    override fun Content(
        scope: ContainerScope,
        state: ListDetailShellViewState,
        actions: ListDetailShellActions,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(weight = 1f)) {
                scope.Content()
            }
            if (scope.activeStack in scope.shownRoutes) {
                TabsPanel(
                    tabs = scope.stacks,
                    activeTab = scope.activeStack,
                    titles = state.titles,
                    tabConsumer = { tab -> actions.selectTab(tab) },
                    modifier = Modifier.containerPanel(scope),
                )
            }
        }
    }
}
