package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.TypeSpec
import dagger.Module

// Публичный модуль: только его пользователь видит и подключает к своему компоненту.
internal fun createIncludingModule(name: ClassName, bindings: ClassName): TypeSpec {
    val module = AnnotationSpec.builder(Module::class)
        .addMember(format = "includes = [%T::class]", bindings)
        .build()
    return TypeSpec.objectBuilder(name)
        .addAnnotation(module)
        .build()
}
