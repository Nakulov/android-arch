package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.MemberName
import com.squareup.kotlinpoet.UNIT
import com.squareup.kotlinpoet.ksp.toClassName
import com.squareup.kotlinpoet.ksp.toTypeName
import io.github.nakulov.strata.dagger.ksp.route.RouteEntry
import io.github.nakulov.strata.dagger.ksp.symbol.expandAlias
import io.github.nakulov.strata.dagger.ksp.symbol.findSuperClass
import io.github.nakulov.strata.dagger.ksp.symbol.isUnresolved

private const val SCREEN_DECLARATION = "io.github.nakulov.strata.dagger.entry.ScreenDeclaration"
private const val RESULT_ROUTE = "io.github.nakulov.strata.navigation.ResultRoute"
private const val NOT_SCREEN_ENTRY = "@ScreenEntry ставится на свойство верхнего уровня со значением screenEntry<…>(…)"

// Читает объявление `screenEntry<Route, Params, View, ViewModel>(…)` в модель.
internal class ScreenEntryReader {

    private val typesReader = ScreenTypesReader()
    private val mistakes = EntryMistakes()

    fun read(property: KSPropertyDeclaration): EntryReading {
        val declaration = property.type
            .resolve()
        if (declaration.isUnresolved()) return EntryReading.Unresolved
        if (!isScreenEntry(property, declaration)) return EntryReading.Rejected(messages = listOf(NOT_SCREEN_ENTRY))
        // Порядок — как в ScreenDeclaration: маршрут, данные, View, ViewModel.
        val arguments = declaration.arguments
            .map { argument -> requireNotNull(argument.type).resolve() }
        val view = arguments[2].expandAlias()
        val viewModel = arguments.last()
            .expandAlias()
        val types = typesReader.read(view, viewModel) ?: return EntryReading.Unresolved
        val messages = mistakes.find(
            property = property,
            view = view,
            viewModel = viewModel,
            types = types,
        )
        return if (messages.isEmpty()) {
            val entry = createModel(
                property,
                arguments,
                types.router,
            )
            EntryReading.Ready(entry = entry)
        } else {
            EntryReading.Rejected(messages = messages)
        }
    }

    private fun createModel(
        property: KSPropertyDeclaration,
        arguments: List<KSType>,
        router: KSType,
    ): ScreenEntryModel {
        val route = arguments.first()
            .expandAlias()
        val name = createPropertyName(property)
        return ScreenEntryModel(
            property = name,
            route = route.toTypeName(),
            isResultRoute = (route.declaration as KSClassDeclaration).findSuperClass(RESULT_ROUTE) != null,
            routeEntry = RouteEntry(route = route.toClassName(), entry = name.canonicalName),
            view = arguments[2].toTypeName(),
            viewModel = arguments.last()
                .expandAlias()
                .toClassName(),
            router = router.toTypeName(),
            params = arguments[1].toTypeName()
                .takeIf { type -> type != UNIT },
        )
    }

    private fun createPropertyName(property: KSPropertyDeclaration): MemberName {
        val packageName = property.packageName
        val simpleName = property.simpleName
        return MemberName(packageName.asString(), simpleName.asString())
    }

    private fun isScreenEntry(property: KSPropertyDeclaration, type: KSType): Boolean {
        val name = type.declaration
            .qualifiedName
        return property.parentDeclaration == null && name?.asString() == SCREEN_DECLARATION
    }
}
