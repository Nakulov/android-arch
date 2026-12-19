package io.github.nakulov.strata.sample.sheet.home

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.sheet.home.feature.home.SheetHomeFeature
import io.github.nakulov.strata.sample.sheet.home.router.SheetHomeRouter
import io.github.nakulov.strata.sample.sheet.home.view.SheetHomeActions
import io.github.nakulov.strata.sample.sheet.home.view.SheetHomeView
import io.github.nakulov.strata.sample.sheet.home.view.model.SheetHomeViewState
import io.github.nakulov.strata.sample.sheet.home.viewmodel.SheetHomeViewModel
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

internal class SheetHomeScreen :
    StrataScreen<SheetHomeViewState, NoEvents, SheetHomeActions, SheetHomeRouter, SheetHomeViewModel>(
        viewModelClass = SheetHomeViewModel::class,
    ) {

    override val view: StrataView<SheetHomeViewState, NoEvents, SheetHomeActions> = SheetHomeView()

    override fun createViewModel(): SheetHomeViewModel {
        return SheetHomeViewModel(SheetHomeFeature())
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): SheetHomeRouter {
        return SheetHomeRouter(navigator, logger)
    }
}
