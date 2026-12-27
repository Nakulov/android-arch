package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.TypeName

// Типы, с которыми класс экрана наследует InjectedScreen. parts — те же ViewModel и Router для проверки аннотаций.
internal data class CustomScreenTypes(
    val viewModel: ClassName,
    val router: TypeName,
    val parts: List<KSType>,
)
