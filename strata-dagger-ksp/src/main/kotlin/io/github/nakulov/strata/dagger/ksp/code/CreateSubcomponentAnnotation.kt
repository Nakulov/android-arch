package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.joinToCode
import dagger.Subcomponent

internal fun createSubcomponentAnnotation(modules: List<ClassName>): AnnotationSpec {
    val references = createModuleReferences(modules)
        .joinToCode(prefix = "modules = [", suffix = "]")
    return AnnotationSpec.builder(Subcomponent::class)
        .addMember(references)
        .build()
}
