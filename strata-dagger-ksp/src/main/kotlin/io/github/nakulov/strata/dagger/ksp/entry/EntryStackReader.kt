package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.google.devtools.ksp.symbol.KSType
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
import io.github.nakulov.strata.dagger.ksp.symbol.expandAlias
import io.github.nakulov.strata.dagger.ksp.symbol.findAnnotation
import io.github.nakulov.strata.dagger.ksp.symbol.getArgument
import io.github.nakulov.strata.dagger.ksp.symbol.isUnresolved

// Читает stack из @ScreenEntry. Что это стек, проверяет компилятор: чужой класс не подходит по типу.
internal class EntryStackReader {

    // null — стек ещё не найден.
    fun read(property: KSPropertyDeclaration): KSClassDeclaration? {
        val annotation = requireNotNull(property.findAnnotation(StrataTypes.SCREEN_ENTRY))
        val stack = annotation.getArgument(name = "stack") as? KSType
        if (stack == null || stack.isUnresolved()) return null
        return stack.expandAlias()
            .declaration as KSClassDeclaration
    }
}
