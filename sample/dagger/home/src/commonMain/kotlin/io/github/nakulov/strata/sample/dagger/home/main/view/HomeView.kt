package io.github.nakulov.strata.sample.dagger.home.main.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.navigation.host.containerPanel
import io.github.nakulov.strata.navigation.screen.ContainerScope
import io.github.nakulov.strata.sample.dagger.home.main.view.model.HomeViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataContainerView
import javax.inject.Inject

// Панель разделов внизу помечена containerPanel — стоит на месте при переходах.
internal class HomeView
@Inject constructor() : StrataContainerView<HomeViewState, NoEvents, HomeActions>() {

    @Composable
    override fun Content(
        scope: ContainerScope,
        state: HomeViewState,
        actions: HomeActions,
    ) {
        Scaffold(
            bottomBar = {
                Sections(
                    scope,
                    state,
                    actions,
                )
            },
            // Отступ от строки состояния делает экран раздела: у него своя верхняя панель.
            contentWindowInsets = WindowInsets(0.dp),
        ) { padding ->
            Box(
                modifier = Modifier.padding(padding)
                    .consumeWindowInsets(padding),
            ) {
                scope.Content()
            }
        }
    }

    // Стек без подписи не показывается: он пришёл из сохранённого дерева, а раздела в приложении больше нет.
    @Composable
    private fun Sections(
        scope: ContainerScope,
        state: HomeViewState,
        actions: HomeActions,
    ) {
        NavigationBar(modifier = Modifier.containerPanel(scope)) {
            scope.stacks
                .forEach { stack ->
                    state.titles[stack]
                        ?.let { title ->
                            NavigationBarItem(
                                selected = stack == scope.activeStack,
                                onClick = { actions.selectSection(stack) },
                                icon = {},
                                label = { Text(text = title) },
                            )
                        }
                }
        }
    }
}
