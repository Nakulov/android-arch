package io.github.nakulov.strata.sample.tabs.shell.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.nakulov.strata.navigation.host.containerPanel
import io.github.nakulov.strata.navigation.screen.ContainerScope
import io.github.nakulov.strata.sample.tabs.shell.view.model.TabsViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataContainerView

// Оболочка вкладок: сверху страница, под ней панель. Панель помечена containerPanel — стоит на месте при переходах.
internal class TabsShellView : StrataContainerView<TabsViewState, NoEvents, TabsActions>() {

    @Composable
    override fun Content(
        scope: ContainerScope,
        state: TabsViewState,
        actions: TabsActions,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(weight = 1f)) {
                scope.Content()
            }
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
