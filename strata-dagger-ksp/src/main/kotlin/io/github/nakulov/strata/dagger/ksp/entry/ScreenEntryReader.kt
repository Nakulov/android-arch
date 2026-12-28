package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.UNIT
import com.squareup.kotlinpoet.ksp.toClassName
import com.squareup.kotlinpoet.ksp.toTypeName
import io.github.nakulov.strata.dagger.ksp.route.RouteEntry
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
import io.github.nakulov.strata.dagger.ksp.symbol.expandAlias
import io.github.nakulov.strata.dagger.ksp.symbol.findSuperClass
import io.github.nakulov.strata.dagger.ksp.symbol.getQualifiedName
import io.github.nakulov.strata.dagger.ksp.symbol.isUnresolved
import io.github.nakulov.strata.dagger.ksp.symbol.toMemberName

private const val SCREEN_DECLARATION = "io.github.nakulov.strata.dagger.entry.ScreenDeclaration"
private const val CUSTOM_SCREEN_DECLARATION = "io.github.nakulov.strata.dagger.entry.CustomScreenDeclaration"
private const val CONTAINER_DECLARATION = "io.github.nakulov.strata.dagger.entry.ContainerDeclaration"
private const val CUSTOM_CONTAINER_DECLARATION = "io.github.nakulov.strata.dagger.entry.CustomContainerDeclaration"
private const val NESTED_SCREEN_DECLARATION = "io.github.nakulov.strata.dagger.entry.NestedScreenDeclaration"
private const val CUSTOM_NESTED_SCREEN_DECLARATION =
    "io.github.nakulov.strata.dagger.entry.CustomNestedScreenDeclaration"
private const val VIEW = "io.github.nakulov.strata.screen.view.StrataView"
private const val CONTAINER_VIEW = "io.github.nakulov.strata.screen.view.StrataContainerView"
private const val RESULT_ROUTE = "io.github.nakulov.strata.navigation.ResultRoute"
private const val NOT_SCREEN_ENTRY = "@ScreenEntry ставится на свойство верхнего уровня, значение которого создаёт " +
    "функция объявления экрана, например createScreenEntry<…>(…)"

// Маршрут и данные: они есть у всех форм объявления и стоят первыми.
private const val COMMON_ARGUMENTS = 2

// Читает объявление экрана в модель. Форму объявления называет класс его значения.
internal class ScreenEntryReader {

    private val modulesReader = EntryModulesReader()
    private val stackReader = EntryStackReader()
    private val activityRouteReader = ActivityRouteReader()
    private val contentReaders = mapOf(
        SCREEN_DECLARATION to PartsContentReader(VIEW),
        CUSTOM_SCREEN_DECLARATION to CustomContentReader(StrataTypes.INJECTED_SCREEN),
        CONTAINER_DECLARATION to ContainerContentReader(PartsContentReader(CONTAINER_VIEW)),
        CUSTOM_CONTAINER_DECLARATION to
            ContainerContentReader(CustomContentReader(StrataTypes.INJECTED_CONTAINER_SCREEN)),
        NESTED_SCREEN_DECLARATION to NestedContentReader(PartsContentReader(VIEW)),
        CUSTOM_NESTED_SCREEN_DECLARATION to NestedContentReader(CustomContentReader(StrataTypes.INJECTED_SCREEN)),
    )

    fun read(property: KSPropertyDeclaration): EntryReading {
        val declaration = property.type
            .resolve()
        if (declaration.isUnresolved()) return EntryReading.Unresolved
        if (activityRouteReader.isActivityRoute(declaration)) return readActivityRoute(property, declaration)
        val contentReader = contentReaders[declaration.getQualifiedName()]
            ?: return EntryReading.Rejected(messages = listOf(NOT_SCREEN_ENTRY))
        // Порядок — как в классах объявлений: маршрут, данные, содержимое экрана.
        val arguments = declaration.arguments
            .map { argument -> requireNotNull(argument.type).resolve() }
        val reading = contentReader.read(arguments.drop(COMMON_ARGUMENTS)) ?: return EntryReading.Unresolved
        val modules = modulesReader.read(property)
        val stack = stackReader.read(property)
        if (modules == null || stack == null) return EntryReading.Unresolved
        val messages = findMessages(
            property,
            stack,
            reading,
        )
        return if (messages.isEmpty()) {
            val entry = createModel(
                property = property,
                arguments = arguments,
                reading = reading,
                modules = modules,
                stack = stack.toClassName(),
            )
            EntryReading.Ready(entry = entry)
        } else {
            EntryReading.Rejected(messages = messages, content = reading.content)
        }
    }

    private fun findMessages(
        property: KSPropertyDeclaration,
        stack: KSClassDeclaration,
        reading: ContentReading,
    ): List<String> {
        if (property.parentDeclaration != null) return listOf(NOT_SCREEN_ENTRY)
        return findPlaceMessages(property, stack) + reading.messages
    }

    private fun readActivityRoute(property: KSPropertyDeclaration, declaration: KSType): EntryReading {
        return if (property.parentDeclaration == null) {
            activityRouteReader.read(property, declaration)
        } else {
            EntryReading.Rejected(messages = listOf(NOT_SCREEN_ENTRY))
        }
    }

    private fun createModel(
        property: KSPropertyDeclaration,
        arguments: List<KSType>,
        reading: ContentReading,
        modules: List<ClassName>,
        stack: ClassName,
    ): ScreenEntryModel {
        val route = arguments.first()
            .expandAlias()
        val name = property.toMemberName()
        val kind = reading.kind
        val routeEntry = RouteEntry(
            route = route.toClassName(),
            entry = name.canonicalName,
            stack = stack,
            ownContainer = reading.content
                .viewModel
                .takeIf { _ -> kind is ScreenKind.Container },
            parentContainer = (kind as? ScreenKind.Nested)?.containerViewModel,
        )
        return ScreenEntryModel(
            property = name,
            route = route.toTypeName(),
            isResultRoute = (route.declaration as KSClassDeclaration).findSuperClass(RESULT_ROUTE) != null,
            routeEntry = routeEntry,
            kind = kind,
            content = reading.content,
            modules = modules,
            params = arguments[1].toTypeName()
                .takeIf { type -> type != UNIT },
        )
    }
}
