package io.github.nakulov.strata.dagger.ksp.activity

import com.google.devtools.ksp.symbol.KSType

// Типы частей, из которых собрана Activity.
internal data class ActivityParts(
    val view: KSType,
    val viewModel: KSType,
    val router: KSType,
)
