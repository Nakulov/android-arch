package io.github.nakulov.strata.sample.sheet.counter

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.sheet.counter.feature.sheet.SheetFeature
import io.github.nakulov.strata.sample.sheet.counter.router.SheetRouter
import io.github.nakulov.strata.sample.sheet.counter.view.SheetActions
import io.github.nakulov.strata.sample.sheet.counter.view.SheetView
import io.github.nakulov.strata.sample.sheet.counter.view.model.SheetViewState
import io.github.nakulov.strata.sample.sheet.counter.viewmodel.SheetViewModel
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

internal class SheetScreen :
    StrataScreen<SheetViewState, NoEvents, SheetActions, SheetRouter, SheetViewModel>(
        viewModelClass = SheetViewModel::class,
    ) {

    override val view: StrataView<SheetViewState, NoEvents, SheetActions> = SheetView()

    override fun createViewModel(): SheetViewModel {
        return SheetViewModel(SheetFeature())
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): SheetRouter {
        return SheetRouter(navigator, logger)
    }
}
