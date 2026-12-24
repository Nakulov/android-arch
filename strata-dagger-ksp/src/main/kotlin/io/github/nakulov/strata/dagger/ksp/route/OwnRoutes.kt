package io.github.nakulov.strata.dagger.ksp.route

import com.google.devtools.ksp.KspExperimental
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSPropertyDeclaration

// Маршруты, объявленные в самом модуле: их повтор показывает модуль, не дожидаясь сборки приложения.
internal class OwnRoutes(
    private val logger: KSPLogger,
) {

    private val routeEntries = mutableListOf<RouteEntry>()
    private var duplicates = emptyMap<DuplicateRoute, KSPropertyDeclaration?>()

    fun add(routeEntry: RouteEntry) {
        routeEntries += routeEntry
    }

    // Вызывается в конце каждого прохода: объявление из прошлого прохода KSP показать уже не может и падает.
    // Ошибка — на втором объявлении: первое появилось раньше и, скорее всего, верное.
    // Поиск свойства по имени в KSP помечен экспериментальным: другого способа найти в новом проходе объявление,
    // прочитанное раньше, у него нет.
    @OptIn(KspExperimental::class)
    fun updateDuplicates(resolver: Resolver) {
        duplicates = findDuplicateRoutes(routeEntries).associateWith { duplicate ->
            val name = resolver.getKSNameFromString(duplicate.entries[1])
            resolver.getPropertyDeclarationByName(name, includeTopLevel = true)
        }
    }

    fun reportDuplicates() {
        duplicates.forEach { (duplicate, property) -> logger.error(duplicate.message, property) }
    }
}
