package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.joinToCode
import dagger.Module

// Модуль со всеми экранами приложения: его подключает пользователь.
internal fun createAppFile(packageName: String, screenModules: List<ClassName>): FileSpec {
    val includes = screenModules.map { module -> CodeBlock.of(format = "%T::class", module) }
        .joinToCode(
            separator = ",\n",
            prefix = "includes = [\n⇥",
            suffix = "\n⇤]",
        )
    val module = AnnotationSpec.builder(Module::class)
        .addMember(includes)
        .build()
    val appModule = TypeSpec.objectBuilder(StrataNames.APP_MODULE)
        .addModifiers(KModifier.INTERNAL)
        .addAnnotation(module)
        .build()
    return FileSpec.builder(ClassName(packageName, StrataNames.APP_MODULE))
        .addType(appModule)
        .build()
}
