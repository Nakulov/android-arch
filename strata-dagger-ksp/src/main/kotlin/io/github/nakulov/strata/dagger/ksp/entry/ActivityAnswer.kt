package io.github.nakulov.strata.dagger.ksp.entry

import com.squareup.kotlinpoet.TypeName

// Ответ другой Activity: тип результата и контракт, который его читает.
internal data class ActivityAnswer(
    val result: TypeName,
    val contract: TypeName,
)
