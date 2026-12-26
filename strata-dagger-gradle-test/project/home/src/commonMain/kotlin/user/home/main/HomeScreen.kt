package user.home.main

import io.github.nakulov.strata.dagger.container.InjectedContainerScreen
import io.github.nakulov.strata.dagger.screen.ScreenParts
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import user.home.main.view.HomeView
import user.home.main.viewmodel.HomeViewModel
import user.shared.PlainViewState
import javax.inject.Inject

internal class HomeScreen
@Inject constructor(
    parts: ScreenParts<HomeView, HomeViewModel, NoNavigationRouter>,
) : InjectedContainerScreen<PlainViewState, NoEvents, NoActions, NoNavigationRouter, HomeViewModel>(
    HomeViewModel::class,
    parts,
)
