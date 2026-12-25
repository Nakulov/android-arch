package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.MemberName

// Имя созданного класса — из имени объявления экрана или контракта: правило у них одно.
internal fun MemberName.createClassName(suffix: String): ClassName {
    val prefix = simpleName.replaceFirstChar { char -> char.uppercase() }
    return ClassName(packageName, prefix + suffix)
}
