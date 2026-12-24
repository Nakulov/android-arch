package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSType

// Типы, которыми View и ViewModel связаны друг с другом: у одного экрана они совпадают.
internal data class PartTypes(
    val state: KSType,
    val event: KSType,
    val actions: KSType,
)
