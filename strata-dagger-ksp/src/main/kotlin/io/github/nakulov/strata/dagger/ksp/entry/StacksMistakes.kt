package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSType
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
import io.github.nakulov.strata.dagger.ksp.symbol.getShortName
import io.github.nakulov.strata.dagger.ksp.symbol.hasAnnotation
import io.github.nakulov.strata.dagger.ksp.symbol.isInjected

// Находит ошибки в классе стеков контейнера. Маршрут стеков сверяет компилятор: его связывает ContainerStacks.
internal class StacksMistakes {

    fun find(stacks: KSType): List<String> {
        val name = stacks.getShortName()
        val stacksClass = stacks.declaration as KSClassDeclaration
        return listOfNotNull(
            "Добавь @Inject конструктору $name: стеки создаёт Dagger"
                .takeIf { _ -> !stacksClass.isInjected() },
            "Убери @ScreenScope с $name: стеки нужны раньше, чем создан экран"
                .takeIf { _ -> stacksClass.hasAnnotation(StrataTypes.SCREEN_SCOPE) },
        )
    }
}
