package io.github.nakulov.strata.dagger.ksp.entry

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.TypeName

// Чем экран объявлен для навигации: от этого зависит только его фабрика. Содержимое — в ScreenContent.
internal sealed interface ScreenKind {

    data object Plain : ScreenKind

    // Экран, внутри которого открываются другие: stacks — класс, который называет их первые экраны.
    data class Container(
        val stacks: TypeName,
    ) : ScreenKind

    // Экран внутри контейнера, который берёт данные у его ViewModel.
    data class Nested(
        val containerViewModel: ClassName,
    ) : ScreenKind
}
