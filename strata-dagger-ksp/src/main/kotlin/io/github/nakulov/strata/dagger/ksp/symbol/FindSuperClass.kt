package io.github.nakulov.strata.dagger.ksp.symbol

import com.google.devtools.ksp.getAllSuperTypes
import com.google.devtools.ksp.symbol.KSClassDeclaration

// Базовый класс или интерфейс с полным именем name на любом уровне. null — класс от него не наследует.
internal fun KSClassDeclaration.findSuperClass(name: String): KSClassDeclaration? {
    return getAllSuperTypes().map { type -> type.declaration }
        .filterIsInstance<KSClassDeclaration>()
        .firstOrNull { declaration ->
            val qualifiedName = declaration.qualifiedName
            qualifiedName?.asString() == name
        }
}
