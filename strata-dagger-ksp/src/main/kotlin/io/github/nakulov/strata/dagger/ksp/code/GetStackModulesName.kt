package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.ClassName

internal fun getStackModulesName(stack: ClassName): ClassName {
    val names = stack.simpleNames
    return ClassName(stack.packageName, names.joinToString(separator = "") + "Modules")
}
