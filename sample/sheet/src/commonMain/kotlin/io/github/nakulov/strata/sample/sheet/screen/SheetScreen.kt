package io.github.nakulov.strata.sample.sheet.screen

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.sheet.feature.SheetFeature
import io.github.nakulov.strata.sample.sheet.feature.SheetState
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.view.StrataView

internal class SheetScreen :
    StrataScreen<SheetState, Nothing, SheetActions, SheetRouter, SheetViewModel>(
        viewModelClass = SheetViewModel::class,
    ) {

    override val view: StrataView<SheetState, Nothing, SheetActions> = SheetView()

    override fun createViewModel(): SheetViewModel {
        return SheetViewModel(SheetFeature())
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): SheetRouter {
        return SheetRouter(navigator, logger)
    }
}
