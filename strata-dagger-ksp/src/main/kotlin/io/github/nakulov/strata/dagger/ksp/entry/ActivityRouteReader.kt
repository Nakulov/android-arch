package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.ksp.toClassName
import com.squareup.kotlinpoet.ksp.toTypeName
import io.github.nakulov.strata.dagger.ksp.route.RouteEntry
import io.github.nakulov.strata.dagger.ksp.symbol.expandAlias
import io.github.nakulov.strata.dagger.ksp.symbol.getQualifiedName
import io.github.nakulov.strata.dagger.ksp.symbol.toMemberName

private const val ACTIVITY_ROUTE_DECLARATION = "io.github.nakulov.strata.dagger.entry.ActivityRouteDeclaration"
private const val RESULT_ACTIVITY_ROUTE_DECLARATION =
    "io.github.nakulov.strata.dagger.entry.ResultActivityRouteDeclaration"
private const val UNUSED_MODULES =
    "Убери modules: маршруту в Activity без результата Dagger ничего не создаёт"

// Читает объявление маршрута в другую Activity. Согласие результата и контракта с маршрутом сверяет компилятор.
internal class ActivityRouteReader {

    private val modulesReader = EntryModulesReader()
    private val stackReader = EntryStackReader()

    fun isActivityRoute(declaration: KSType): Boolean {
        val name = declaration.getQualifiedName()
        return name == ACTIVITY_ROUTE_DECLARATION || name == RESULT_ACTIVITY_ROUTE_DECLARATION
    }

    // Порядок типов — как в классах объявлений: маршрут, результат, контракт.
    fun read(property: KSPropertyDeclaration, declaration: KSType): EntryReading {
        val modules = modulesReader.read(property)
        val stack = stackReader.read(property)
        if (modules == null || stack == null) return EntryReading.Unresolved
        val types = declaration.arguments
            .map { argument -> requireNotNull(argument.type).resolve() }
        val answer = findAnswer(types.drop(n = 1))
        val messages = findPlaceMessages(property, stack) +
            listOfNotNull(UNUSED_MODULES.takeIf { _ -> answer == null && modules.isNotEmpty() })
        if (messages.isNotEmpty()) return EntryReading.Rejected(messages = messages)
        val route = types.first()
            .expandAlias()
        val name = property.toMemberName()
        val entry = ActivityRouteModel(
            property = name,
            route = route.toTypeName(),
            routeEntry = RouteEntry(
                route = route.toClassName(),
                entry = name.canonicalName,
                stack = stack.toClassName(),
            ),
            modules = modules,
            answer = answer,
        )
        return EntryReading.ReadyActivityRoute(entry = entry)
    }

    private fun findAnswer(types: List<KSType>): ActivityAnswer? {
        if (types.isEmpty()) return null
        val (result, contract) = types.map { type -> type.toTypeName() }
        return ActivityAnswer(result = result, contract = contract)
    }
}
