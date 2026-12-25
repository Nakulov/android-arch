package io.github.nakulov.strata.dagger.ksp.duplicate

import com.google.devtools.ksp.KspExperimental
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSDeclaration
import com.google.devtools.ksp.symbol.KSName
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
import io.github.nakulov.strata.dagger.ksp.symbol.hasAnnotation

// Маршруты и контракты, объявленные в самом модуле: их повтор показывает модуль, не дожидаясь сборки приложения.
internal class OwnDeclarations(
    private val logger: KSPLogger,
) {

    private val declarations = mutableListOf<Declared>()
    private var duplicates = emptyMap<Duplicate, KSDeclaration?>()

    fun add(declared: Declared) {
        declarations += declared
    }

    // Вызывается в конце каждого прохода: объявление из прошлого прохода KSP показать уже не может и падает.
    // Ошибка — на втором объявлении: первое появилось раньше и, скорее всего, верное.
    fun updateDuplicates(resolver: Resolver) {
        duplicates = findDuplicates(declarations)
            .associateWith { duplicate -> findSecond(resolver, duplicate) }
    }

    fun reportDuplicates() {
        duplicates.forEach { (duplicate, declaration) -> logger.error(duplicate.message, declaration) }
    }

    // Поиск по имени в KSP помечен экспериментальным: другого способа найти в новом проходе объявление, прочитанное
    // раньше, у него нет.
    @OptIn(KspExperimental::class)
    private fun findSecond(resolver: Resolver, duplicate: Duplicate): KSDeclaration? {
        val name = resolver.getKSNameFromString(duplicate.entries[1])
        return when (duplicate.kind) {
            DeclaredKind.ROUTE -> resolver.getPropertyDeclarationByName(name, includeTopLevel = true)
            DeclaredKind.CONTRACT -> findContractFunction(resolver, name)
        }
    }

    // У функции может быть перегрузка с параметрами: объявление — та, что с аннотацией.
    @OptIn(KspExperimental::class)
    private fun findContractFunction(resolver: Resolver, name: KSName): KSDeclaration? {
        return resolver.getFunctionDeclarationsByName(name, includeTopLevel = true)
            .firstOrNull { function -> function.hasAnnotation(StrataTypes.CONTRACT_ENTRY) }
    }
}
