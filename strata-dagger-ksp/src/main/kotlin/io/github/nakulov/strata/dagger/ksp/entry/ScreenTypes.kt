package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSType

// Типы, с которыми View и ViewModel экрана наследуют базовые классы Strata.
internal data class ScreenTypes(
    val view: PartTypes,
    val viewModel: PartTypes,
    val router: KSType,
)
