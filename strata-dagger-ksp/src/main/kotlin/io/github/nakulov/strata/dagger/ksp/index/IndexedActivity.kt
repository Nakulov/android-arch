package io.github.nakulov.strata.dagger.ksp.index

import com.squareup.kotlinpoet.ClassName

// Activity, какой её знает указатель: модуль Dagger, имя класса для JVM и стек.
internal data class IndexedActivity(
    val module: ClassName,
    val activity: String,
    val stack: ClassName,
)
