package user.app

import io.github.nakulov.strata.dagger.activity.ActivityEntry
import io.github.nakulov.strata.dagger.activity.InjectedActivity
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import user.home.launch.viewmodel.LaunchViewModel
import user.home.main.router.HomeRoute
import user.shared.PlainView
import user.shared.PlainViewState

@ActivityEntry
class LaunchActivity :
    InjectedActivity<PlainViewState, NoEvents, NoActions, NoNavigationRouter, PlainView, LaunchViewModel>(
        LaunchViewModel::class,
    ) {

    override val startRoute: Route = HomeRoute
}
