package io.github.nakulov.strata.dagger.ksp.symbol

import com.google.devtools.ksp.symbol.KSDeclaration
import com.squareup.kotlinpoet.MemberName

// Имя объявления верхнего уровня — для созданного кода, который его вызывает.
internal fun KSDeclaration.toMemberName(): MemberName {
    val declarationPackage = packageName
    val declarationName = simpleName
    return MemberName(declarationPackage.asString(), declarationName.asString())
}
