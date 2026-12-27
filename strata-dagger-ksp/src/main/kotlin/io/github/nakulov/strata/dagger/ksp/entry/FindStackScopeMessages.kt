package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSType
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
import io.github.nakulov.strata.dagger.ksp.symbol.expandAlias
import io.github.nakulov.strata.dagger.ksp.symbol.getShortName
import io.github.nakulov.strata.dagger.ksp.symbol.hasAnnotation

// parts — классы, которые принадлежат одному экрану. С @StackScope Dagger отдал бы один объект всем экранам стека.
internal fun findStackScopeMessages(parts: List<KSType>): List<String> {
    return parts.map { part -> part.expandAlias() }
        .filter { part ->
            val declaration = part.declaration
            declaration.hasAnnotation(StrataTypes.STACK_SCOPE)
        }
        .map { part -> "Убери @StackScope с ${part.getShortName()}: один объект достался бы всем экранам стека" }
}
