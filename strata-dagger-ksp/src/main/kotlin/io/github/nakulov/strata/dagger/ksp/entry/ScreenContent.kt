package io.github.nakulov.strata.dagger.ksp.entry

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.TypeName

// Что создаёт компонент экрана: части, из которых экран соберёт plainScreen, или готовый экран своего класса.
internal sealed interface ScreenContent {

    val viewModel: ClassName
    val router: TypeName

    data class Parts(
        val view: TypeName,
        override val viewModel: ClassName,
        override val router: TypeName,
    ) : ScreenContent

    data class Custom(
        val screen: TypeName,
        override val viewModel: ClassName,
        override val router: TypeName,
    ) : ScreenContent
}
