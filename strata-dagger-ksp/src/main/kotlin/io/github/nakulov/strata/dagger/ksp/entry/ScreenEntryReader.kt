package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.getAllSuperTypes
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.MemberName
import com.squareup.kotlinpoet.UNIT
import com.squareup.kotlinpoet.ksp.toClassName
import com.squareup.kotlinpoet.ksp.toTypeName

private const val RESULT_ROUTE = "io.github.nakulov.strata.navigation.ResultRoute"
private const val CONNECT = "connect"

// Читает объявление `screenEntry<Route, Params, View, ViewModel>(…)` в модель.
internal class ScreenEntryReader {

    fun read(property: KSPropertyDeclaration): ScreenEntryModel {
        // Порядок — как в ScreenDeclaration: маршрут, данные, View, ViewModel.
        val types = property.type
            .resolve()
            .arguments
            .map { argument -> requireNotNull(argument.type).resolve() }
        val route = types[0]
        val viewModel = types.last()
        return ScreenEntryModel(
            property = createPropertyName(property),
            route = route.toTypeName(),
            isResultRoute = isResultRoute(route),
            view = types[2].toTypeName(),
            viewModel = viewModel.toClassName(),
            router = getRouter(viewModel).toTypeName(),
            params = types[1].toTypeName()
                .takeIf { type -> type != UNIT },
        )
    }

    private fun createPropertyName(property: KSPropertyDeclaration): MemberName {
        val packageName = property.packageName
        val simpleName = property.simpleName
        return MemberName(packageName.asString(), simpleName.asString())
    }

    private fun isResultRoute(route: KSType): Boolean {
        return (route.declaration as KSClassDeclaration).getAllSuperTypes()
            .any { type -> getName(type) == RESULT_ROUTE }
    }

    // Тип Router известен только StrataViewModel: параметр её функции connect, увиденный из ViewModel экрана. Так
    // параметры типа промежуточных базовых классов подставляет сам KSP.
    private fun getRouter(viewModel: KSType): KSType {
        val connect = (viewModel.declaration as KSClassDeclaration).getAllFunctions()
            .first { function ->
                val name = function.simpleName
                name.asString() == CONNECT
            }
        val router = connect.asMemberOf(viewModel)
            .parameterTypes
            .first()
        return requireNotNull(router)
    }

    private fun getName(type: KSType): String? {
        return type.declaration
            .qualifiedName
            ?.asString()
    }
}
