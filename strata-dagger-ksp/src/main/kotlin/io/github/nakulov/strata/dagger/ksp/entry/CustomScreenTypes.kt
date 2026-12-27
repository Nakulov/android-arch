package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.TypeName

// Типы, с которыми класс экрана наследует InjectedScreen.
internal data class CustomScreenTypes(
    val viewModel: ClassName,
    val router: TypeName,
    val viewModelAndRouter: List<KSType>,
)
