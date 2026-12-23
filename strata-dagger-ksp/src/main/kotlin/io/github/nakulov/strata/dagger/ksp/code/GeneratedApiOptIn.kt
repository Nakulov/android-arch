package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName

// Имя, а не OptIn::class: компилятор не даёт ссылаться на OptIn как на класс.
internal fun createGeneratedApiOptIn(): AnnotationSpec {
    return AnnotationSpec.builder(ClassName(packageName = "kotlin", "OptIn"))
        .addMember(format = "%T::class", StrataNames.generatedApi)
        .build()
}
