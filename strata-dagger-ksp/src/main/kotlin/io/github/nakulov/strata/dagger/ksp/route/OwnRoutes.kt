package io.github.nakulov.strata.dagger.ksp.route

import com.google.devtools.ksp.KspExperimental
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSPropertyDeclaration

// Маршруты, объявленные в самом модуле: их повтор показывает модуль, не дожидаясь сборки приложения.
internal class OwnRoutes(
    private val logger: KSPLogger,
) {

    private val routes = mutableListOf<RouteEntry>()
    private var duplicates = emptyMap<DuplicateRoute, KSPropertyDeclaration?>()

    fun add(route: RouteEntry) {
        routes += route
    }

    // Вызывается в конце каждого прохода: объявление из прошлого прохода KSP показать уже не может и падает.
    // Ошибка — на втором объявлении: первое появилось раньше и, скорее всего, верное.
    @OptIn(KspExperimental::class)
    fun updateDuplicates(resolver: Resolver) {
        duplicates = findDuplicateRoutes(routes).associateWith { duplicate ->
            val name = resolver.getKSNameFromString(duplicate.entries[1])
            resolver.getPropertyDeclarationByName(name, includeTopLevel = true)
        }
    }

    fun reportDuplicates() {
        duplicates.forEach { (duplicate, property) -> logger.error(duplicate.message, property) }
    }
}
