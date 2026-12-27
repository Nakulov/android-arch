package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.joinToCode
import dagger.Module

// Модуль Dagger с модулями одного стека: `FilterStack` → `FilterStackModules`. Его подключает приложение, поэтому сами
// модули стека могут быть internal.
internal fun createStackModulesFile(stack: ClassName, modules: List<ClassName>): FileSpec {
    val includes = createModuleReferences(modules)
        .joinToCode(prefix = "includes = [", suffix = "]")
    val annotation = AnnotationSpec.builder(Module::class)
        .addMember(includes)
        .build()
    val name = getStackModulesName(stack)
    val module = TypeSpec.objectBuilder(name)
        .addAnnotation(annotation)
        .build()
    return FileSpec.builder(name)
        .addType(module)
        .build()
}

internal fun getStackModulesName(stack: ClassName): ClassName {
    val names = stack.simpleNames
    return ClassName(stack.packageName, names.joinToString(separator = "") + "Modules")
}
