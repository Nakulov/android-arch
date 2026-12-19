package io.github.nakulov.strata.sample.palette.main.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.FakeContractRoute
import io.github.nakulov.strata.sample.picker.api.model.PickerInput

const val PALETTE_RED = "красный"
const val PALETTE_GREEN = "зелёный"
const val PALETTE_UNHANDLED_MESSAGE = "PaletteRouter: результат не обработан — PaletteForeignResult"

fun makeOpenPickerCommand(): NavigationCommand {
    return NavigationCommand.Push(route = FakeContractRoute(input = PickerInput(selected = PALETTE_RED)))
}
