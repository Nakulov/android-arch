package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.isPrivate
import com.google.devtools.ksp.symbol.KSClassDeclaration

// null — приложение видит стек. Ошибка одна у экрана, маршрута в другую Activity и самой Activity.
internal fun findPrivateStackMessage(stack: KSClassDeclaration): String? {
    val name = stack.simpleName
    return "Стек ${name.asString()} не может быть private: приложение его не увидит, убери private"
        .takeIf { _ -> stack.isPrivate() }
}
