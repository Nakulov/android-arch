package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.getDeclaredProperties
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSType
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
import io.github.nakulov.strata.dagger.ksp.symbol.findSuperClass
import io.github.nakulov.strata.dagger.ksp.symbol.getFunction
import io.github.nakulov.strata.dagger.ksp.symbol.isUnresolved

// Последние параметры Content у любой View: состояние и действия. У контейнера перед ними его область.
private const val CONTENT_TYPES = 2

// Типы известны только базовым классам Strata: это параметры их функций и типы свойств, увиденные из класса экрана.
// Так параметры типа промежуточных базовых классов подставляет сам KSP. Ищутся члены самого базового класса: у класса
// экрана могут быть свои с тем же именем. viewBase — базовый класс View.
internal class ScreenTypesReader(
    private val viewBase: String,
) {

    // null — базовый класс или один из типов ещё не найден.
    fun read(view: KSType, viewModel: KSType): ScreenTypes? {
        val viewBaseClass = findBase(view, viewBase)
        val viewModelBase = findBase(viewModel, StrataTypes.VIEW_MODEL)
        if (viewBaseClass == null || viewModelBase == null) return null
        val types = ScreenTypes(
            view = readView(view, viewBaseClass),
            viewModel = readViewModel(viewModel, viewModelBase),
            router = readParameters(
                viewModel,
                viewModelBase,
                name = "connect",
            ).first(),
        )
        return types.takeIf { found -> isResolved(found) }
    }

    private fun readView(view: KSType, base: KSClassDeclaration): PartTypes {
        val content = readParameters(
            view,
            base,
            name = "Content",
        )
            .takeLast(CONTENT_TYPES)
        val event = readParameters(
            view,
            base,
            name = "onEvent",
        )
        return PartTypes(
            state = content.first(),
            event = event.first(),
            actions = content.last(),
        )
    }

    // viewState и events — потоки: нужный тип — их параметр.
    private fun readViewModel(viewModel: KSType, base: KSClassDeclaration): PartTypes {
        val viewState = readProperty(
            viewModel,
            base,
            name = "viewState",
        )
        val events = readProperty(
            viewModel,
            base,
            name = "events",
        )
        return PartTypes(
            state = readArgument(viewState),
            event = readArgument(events),
            actions = readProperty(
                viewModel,
                base,
                name = "actions",
            ),
        )
    }

    private fun findBase(part: KSType, name: String): KSClassDeclaration? {
        return (part.declaration as KSClassDeclaration).findSuperClass(name)
    }

    private fun readParameters(
        part: KSType,
        base: KSClassDeclaration,
        name: String,
    ): List<KSType> {
        return base.getFunction(name, part)
            .parameterTypes
            .map { type -> requireNotNull(type) }
    }

    private fun readProperty(
        part: KSType,
        base: KSClassDeclaration,
        name: String,
    ): KSType {
        return base.getDeclaredProperties()
            .first { property ->
                val simpleName = property.simpleName
                simpleName.asString() == name
            }
            .asMemberOf(part)
    }

    private fun readArgument(type: KSType): KSType {
        val argument = type.arguments
            .first()
        return requireNotNull(argument.type).resolve()
    }

    private fun isResolved(types: ScreenTypes): Boolean {
        val partTypes = listOf(types.view, types.viewModel).flatMap { part ->
            listOf(
                part.state,
                part.event,
                part.actions,
            )
        }
        return (partTypes + types.router).none { type -> type.isUnresolved() }
    }
}
