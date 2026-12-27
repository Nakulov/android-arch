package io.github.nakulov.strata.dagger.ksp.contract

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.TypeSpec
import dagger.Module
import dagger.Provides
import io.github.nakulov.strata.dagger.ksp.code.createIncludingModule

// Публичный модуль видит приложение, а контракт отдаёт внутренний: тип контракта может быть internal.
internal fun createContractFile(entry: ContractEntryModel, names: ContractNames): FileSpec {
    return FileSpec.builder(names.module)
        .addType(createIncludingModule(names.module, listOf(names.bindings)))
        .addType(createContractBindings(entry, names))
        .build()
}

private fun createContractBindings(entry: ContractEntryModel, names: ContractNames): TypeSpec {
    val module = AnnotationSpec.builder(Module::class)
        .build()
    val provideContract = FunSpec.builder(name = "provideContract")
        .addAnnotation(Provides::class)
        .returns(entry.contract)
        .addStatement(format = "return·%M()", entry.function)
        .build()
    return TypeSpec.objectBuilder(names.bindings)
        .addModifiers(KModifier.INTERNAL)
        .addAnnotation(module)
        .addFunction(provideContract)
        .build()
}
