package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.ksp.toClassName
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
import io.github.nakulov.strata.dagger.ksp.symbol.expandAlias
import io.github.nakulov.strata.dagger.ksp.symbol.findAnnotation
import io.github.nakulov.strata.dagger.ksp.symbol.isUnresolved

// Читает modules из @ScreenEntry. Подходит ли класс Dagger, проверяет сам Dagger.
internal class EntryModulesReader {

    // null — один из модулей ещё не найден.
    fun read(property: KSPropertyDeclaration): List<ClassName>? {
        val annotation = requireNotNull(property.findAnnotation(StrataTypes.SCREEN_ENTRY))
        // Аргумент у аннотации один.
        val argument = annotation.arguments
            .single()
        val modules = (argument.value as List<*>).map { module -> module as? KSType }
        if (modules.any { module -> module == null || module.isUnresolved() }) return null
        return modules.filterNotNull()
            .map { module -> module.expandAlias() }
            .map { module -> module.toClassName() }
    }
}
