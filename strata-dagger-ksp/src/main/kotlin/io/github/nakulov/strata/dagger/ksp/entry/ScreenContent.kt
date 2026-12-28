package io.github.nakulov.strata.dagger.ksp.entry

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.ParameterizedTypeName
import com.squareup.kotlinpoet.TypeName

// Что создаёт компонент экрана: части, из которых экран соберёт plainScreen, или готовый экран своего класса.
internal sealed interface ScreenContent {

    val viewModel: ClassName
    val router: TypeName

    // Классы, которые объявление использует: приложение не считает их забытыми.
    val uses: List<ClassName>

    data class Parts(
        val view: TypeName,
        override val viewModel: ClassName,
        override val router: TypeName,
    ) : ScreenContent {

        override val uses: List<ClassName>
            get() = listOf(viewModel)
    }

    data class Custom(
        val screen: TypeName,
        override val viewModel: ClassName,
        override val router: TypeName,
    ) : ScreenContent {

        // Объявление называет экран вместе с параметрами типа, а сравниваются классы.
        override val uses: List<ClassName>
            get() = listOf(viewModel, (screen as? ParameterizedTypeName)?.rawType ?: screen as ClassName)
    }
}
