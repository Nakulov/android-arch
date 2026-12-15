package io.github.nakulov.strata.sample.palette

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.picker.api.PickerContract
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.view.StrataView

// Экран палитры: контракт выбора приходит параметром — модуль знает только api выбора.
internal class PaletteScreen(
    private val picker: PickerContract,
) : StrataScreen<PaletteState, Nothing, PaletteActions, PaletteRouter, PaletteViewModel>(
    viewModelClass = PaletteViewModel::class,
) {

    override val view: StrataView<PaletteState, Nothing, PaletteActions> = PaletteView()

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
