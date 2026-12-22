package io.github.nakulov.strata.detekt.type

import org.jetbrains.kotlin.analysis.api.analyze
import org.jetbrains.kotlin.name.ClassId
import org.jetbrains.kotlin.psi.KtClassOrObject

/** Есть ли [classId] среди родителей класса, на любой глубине. Сам класс [classId] своим наследником не считается. */
internal fun KtClassOrObject.isSubclassOf(classId: ClassId): Boolean {
    val declaration = this
    return analyze(declaration) {
        declaration.classSymbol
            ?.superTypes
            .orEmpty()
            .any { superType -> superType.isSubtypeOf(classId) }
    }
}
