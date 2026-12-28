package io.github.nakulov.strata.sample.dagger.app.android

import io.github.nakulov.strata.dagger.activity.ActivityEntry
import io.github.nakulov.strata.dagger.activity.InjectedActivity
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.dagger.home.main.router.HomeRoute
import io.github.nakulov.strata.sample.dagger.launch.main.view.LaunchView
import io.github.nakulov.strata.sample.dagger.launch.main.view.model.LaunchViewState
import io.github.nakulov.strata.sample.dagger.launch.main.viewmodel.LaunchViewModel
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions

// Только открывает стек: все части, как и экраны, создаёт Dagger.
@ActivityEntry
class LaunchActivity :
    InjectedActivity<LaunchViewState, NoEvents, NoActions, NoNavigationRouter, LaunchView, LaunchViewModel>(
        viewModelClass = LaunchViewModel::class,
    ) {

    override val startRoute: Route = HomeRoute
}
