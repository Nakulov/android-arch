package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import dagger.Provides

// Отдаёт ActivityFactories: какая Activity какой стек открывает. Имена, а не классы: Activity чужого модуля может быть
// internal.
internal fun createActivityFactoriesProvider(stacks: List<AppStack>): FunSpec {
    val usedStacks = stacks.filter { stack ->
        stack.activities
            .isNotEmpty()
    }
    val parameters = usedStacks.map { stack ->
        val stackFactory = StrataNames.stackFactory
            .parameterizedBy(stack.stack)
        ParameterSpec(getParameterName(stack), stackFactory)
    }
    val entries = usedStacks.flatMap { stack ->
        stack.activities
            .map { activity ->
                CodeBlock.of(
                    format = "%S to %N",
                    activity,
                    getParameterName(stack),
                )
            }
    }
    return FunSpec.builder(name = "provideActivityFactories")
        .addAnnotation(Provides::class)
        .addParameters(parameters)
        .returns(StrataNames.activityFactories)
        .addStatement(
            format = "return·%T(%L)",
            StrataNames.activityFactories,
            createMapCode(entries),
        )
        .build()
}

private fun getParameterName(stack: AppStack): String {
    return stack.name
        .replaceFirstChar { char -> char.lowercase() }
}
