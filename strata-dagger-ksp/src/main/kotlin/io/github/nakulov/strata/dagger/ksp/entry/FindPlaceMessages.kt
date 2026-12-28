package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.isPrivate
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSPropertyDeclaration

private const val PRIVATE_ENTRY = "Объявление экрана не может быть private: сделай его internal"

// Ошибки места: видит ли созданный код объявление и его стек. Одни для экрана и для маршрута в другую Activity.
internal fun findPlaceMessages(property: KSPropertyDeclaration, stack: KSClassDeclaration): List<String> {
    val stackName = stack.simpleName
    return listOfNotNull(
        PRIVATE_ENTRY.takeIf { _ -> property.isPrivate() },
        "Стек ${stackName.asString()} не может быть private: приложение его не увидит, убери private"
            .takeIf { _ -> stack.isPrivate() },
    )
}
