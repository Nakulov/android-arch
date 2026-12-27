package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.joinToCode
import dagger.Module

// Публичный модуль: только его пользователь видит и подключает к своему компоненту.
internal fun createIncludingModule(name: ClassName, modules: List<ClassName>): TypeSpec {
    val includes = createModuleReferences(modules)
        .joinToCode(prefix = "includes = [", suffix = "]")
    val module = AnnotationSpec.builder(Module::class)
        .addMember(includes)
        .build()
    return TypeSpec.objectBuilder(name)
        .addAnnotation(module)
        .build()
}
