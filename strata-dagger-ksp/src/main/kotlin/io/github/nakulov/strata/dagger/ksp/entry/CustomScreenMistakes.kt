package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.getConstructors
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSType
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
import io.github.nakulov.strata.dagger.ksp.symbol.expandAlias
import io.github.nakulov.strata.dagger.ksp.symbol.getQualifiedName
import io.github.nakulov.strata.dagger.ksp.symbol.getShortName
import io.github.nakulov.strata.dagger.ksp.symbol.hasAnnotation
import io.github.nakulov.strata.dagger.ksp.symbol.isInjected

// Находит ошибки в своём классе экрана. Типы частей сверяет компилятор: их связывает InjectedScreen.
internal class CustomScreenMistakes {

    // parts — ViewModel и Router экрана.
    fun find(screen: KSType, parts: List<KSType>): List<String> {
        val name = screen.getShortName()
        val screenClass = screen.declaration as KSClassDeclaration
        val view = findView(screenClass)
        return listOfNotNull(
            "Добавь @Inject конструктору $name: экран создаёт Dagger"
                .takeIf { _ -> !screenClass.isInjected() },
            "Убери @ScreenScope с $name: экран переживёт поворот вместе со старой View"
                .takeIf { _ -> screenClass.hasAnnotation(StrataTypes.SCREEN_SCOPE) },
            view?.let { type -> findScopedViewMessage(type) },
        ) + findStackScopeMessages(parts = listOfNotNull(screen, view) + parts)
    }

    // InjectedScreen знает только StrataView<…>. Сам класс View виден в частях, которые экран просит у Dagger.
    private fun findView(screenClass: KSClassDeclaration): KSType? {
        val parts = screenClass.getConstructors()
            .flatMap { constructor -> constructor.parameters }
            .map { parameter -> parameter.type }
            .map { reference -> reference.resolve() }
            .map { type -> type.expandAlias() }
            .firstOrNull { type -> type.getQualifiedName() == StrataTypes.SCREEN_PARTS }
        val view = parts?.let { type ->
            type.arguments
                .first()
        }
        return view?.type
            ?.resolve()
            ?.expandAlias()
    }
}
