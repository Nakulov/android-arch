package io.github.nakulov.strata.dagger.ksp.entry

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.TypeName

// Типы, с которыми класс экрана наследует InjectedScreen.
internal data class CustomScreenTypes(
    val viewModel: ClassName,
    val router: TypeName,
)
