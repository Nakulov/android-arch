package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.getAllSuperTypes
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.MemberName
import com.squareup.kotlinpoet.UNIT
import com.squareup.kotlinpoet.ksp.toClassName
import com.squareup.kotlinpoet.ksp.toTypeName

private const val SCREEN_DECLARATION = "io.github.nakulov.strata.dagger.entry.ScreenDeclaration"
private const val RESULT_ROUTE = "io.github.nakulov.strata.navigation.ResultRoute"
private const val CONNECT = "connect"

// Читает объявление `screenEntry<Route, Params, View, ViewModel>(…)` в модель.
internal class ScreenEntryReader {

    fun read(property: KSPropertyDeclaration): EntryReading {
        val declaration = property.type
            .resolve()
        if (isUnresolved(declaration)) return EntryReading.Unresolved
        if (!isScreenEntry(property, declaration)) return EntryReading.NotScreenEntry
        // Порядок — как в ScreenDeclaration: маршрут, данные, View, ViewModel.
        val types = declaration.arguments
            .map { argument -> requireNotNull(argument.type).resolve() }
        val router = findRouter(types.last())
        return if (router == null || isUnresolved(router)) {
            EntryReading.Unresolved
        } else {
            val entry = createModel(
                property,
                types,
                router,
            )
            EntryReading.Ready(entry = entry)
        }
    }

    private fun createModel(
        property: KSPropertyDeclaration,
        types: List<KSType>,
        router: KSType,
    ): ScreenEntryModel {
        val route = types[0]
        return ScreenEntryModel(
            property = createPropertyName(property),
            route = route.toTypeName(),
            isResultRoute = isResultRoute(route),
            view = types[2].toTypeName(),
            viewModel = types.last()
                .toClassName(),
            router = router.toTypeName(),
            params = types[1].toTypeName()
                .takeIf { type -> type != UNIT },
        )
    }

    private fun createPropertyName(property: KSPropertyDeclaration): MemberName {
        val packageName = property.packageName
        val simpleName = property.simpleName
        return MemberName(packageName.asString(), simpleName.asString())
    }

    private fun isUnresolved(type: KSType): Boolean {
        return type.isError || type.arguments
            .mapNotNull { argument -> argument.type }
            .any { argumentType -> isUnresolved(argumentType.resolve()) }
    }

    private fun isScreenEntry(property: KSPropertyDeclaration, type: KSType): Boolean {
        return property.parentDeclaration == null && getName(type) == SCREEN_DECLARATION
    }

    private fun isResultRoute(route: KSType): Boolean {
        return (route.declaration as KSClassDeclaration).getAllSuperTypes()
            .any { type -> getName(type) == RESULT_ROUTE }
    }

    // Тип Router известен только StrataViewModel: параметр её функции connect, увиденный из ViewModel экрана. Так
    // параметры типа промежуточных базовых классов подставляет сам KSP. null — базовый класс ещё не создан.
    private fun findRouter(viewModel: KSType): KSType? {
        val connect = (viewModel.declaration as KSClassDeclaration).getAllFunctions()
            .firstOrNull { function ->
                val name = function.simpleName
                name.asString() == CONNECT
            }
        return connect?.asMemberOf(viewModel)
            ?.parameterTypes
            ?.first()
    }

    private fun getName(type: KSType): String? {
        return type.declaration
            .qualifiedName
            ?.asString()
    }
}
