package io.github.nakulov.strata.sample.palette.main

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.palette.main.feature.palette.PaletteFeature
import io.github.nakulov.strata.sample.palette.main.router.PaletteRouter
import io.github.nakulov.strata.sample.palette.main.view.PaletteActions
import io.github.nakulov.strata.sample.palette.main.view.PaletteView
import io.github.nakulov.strata.sample.palette.main.view.model.PaletteViewState
import io.github.nakulov.strata.sample.palette.main.viewmodel.PaletteViewModel
import io.github.nakulov.strata.sample.picker.api.PickerContract
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

// Экран палитры: контракт выбора приходит параметром — модуль знает только api выбора.
internal class PaletteScreen(
    private val picker: PickerContract,
) : StrataScreen<PaletteViewState, NoEvents, PaletteActions, PaletteRouter, PaletteViewModel>(
    viewModelClass = PaletteViewModel::class,
) {

    override val view: StrataView<PaletteViewState, NoEvents, PaletteActions> = PaletteView()

    override fun createViewModel(): PaletteViewModel {
        return PaletteViewModel(PaletteFeature())
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): PaletteRouter {
        return PaletteRouter(
            navigator,
            logger,
            picker,
        )
    }
}
