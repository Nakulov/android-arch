package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.squareup.kotlinpoet.ClassName
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
import io.github.nakulov.strata.dagger.ksp.symbol.findAnnotation
import io.github.nakulov.strata.dagger.ksp.symbol.readClasses

// Читает modules из @ScreenEntry. Подходит ли класс Dagger, проверяет сам Dagger.
internal class EntryModulesReader {

    // null — один из модулей ещё не найден.
    fun read(property: KSPropertyDeclaration): List<ClassName>? {
        val annotation = requireNotNull(property.findAnnotation(StrataTypes.SCREEN_ENTRY))
        return annotation.readClasses(name = "modules")
    }
}
