package io.github.nakulov.strata.sample.dagger.app.android

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.sample.dagger.home.main.router.HomeRoute
import io.github.nakulov.strata.sample.dagger.launch.main.feature.launch.LaunchFeature
import io.github.nakulov.strata.sample.dagger.launch.main.view.LaunchView
import io.github.nakulov.strata.sample.dagger.launch.main.view.model.LaunchViewState
import io.github.nakulov.strata.sample.dagger.launch.main.viewmodel.LaunchViewModel
import io.github.nakulov.strata.screen.host.ActivityCloser
import io.github.nakulov.strata.screen.host.StrataActivity
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StackSlot
import io.github.nakulov.strata.screen.view.StrataView

// Только открывает стек. Экраны собирает Dagger, а свои части — руками, до задачи #277.
class LaunchActivity :
    StrataActivity<LaunchViewState, NoEvents, NoActions, NoNavigationRouter, LaunchViewModel>(
        viewModelClass = LaunchViewModel::class,
    ) {

    // by lazy: Application у Activity появляется после конструктора.
    override val screens: Screens by lazy {
        (application as ShopApplication).component
            .getMainStack()
            .getOrCreate(owner = this)
            .screens
    }

    override val startRoute: Route = HomeRoute

    override fun createViewModel(): LaunchViewModel {
        return LaunchViewModel(LaunchFeature())
    }

    override fun createRouter(
        holder: NavigationHolder,
        closer: ActivityCloser,
        logger: StrataScreenLogger,
    ): NoNavigationRouter {
        return NoNavigationRouter(logger)
    }

    override fun createView(stack: StackSlot): StrataView<LaunchViewState, NoEvents, NoActions> {
        return LaunchView(stack)
    }
}
