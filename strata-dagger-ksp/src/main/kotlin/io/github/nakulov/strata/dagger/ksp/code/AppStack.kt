package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.ClassName

// Стек приложения: name — основа имён созданного кода, modules — модули его компонента по порядку, activities —
// полные имена Activity, которые его открывают.
internal data class AppStack(
    val stack: ClassName,
    val name: String,
    val modules: List<ClassName>,
    val activities: List<String>,
)
