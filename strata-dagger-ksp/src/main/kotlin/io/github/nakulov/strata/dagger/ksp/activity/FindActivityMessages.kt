package io.github.nakulov.strata.dagger.ksp.activity

import com.google.devtools.ksp.isPrivate
import com.google.devtools.ksp.symbol.KSClassDeclaration
import io.github.nakulov.strata.dagger.ksp.entry.findPrivateStackMessage
import io.github.nakulov.strata.dagger.ksp.entry.findScopedViewMessage
import io.github.nakulov.strata.dagger.ksp.entry.findStackScopeMessages

// Ошибки в объявлении Activity, все типы которого известны. Чужую View ловит компилятор: её связывает InjectedActivity.
internal fun findActivityMessages(
    activity: KSClassDeclaration,
    stack: KSClassDeclaration,
    parts: ActivityParts,
): List<String> {
    val name = activity.simpleName
    val partTypes = listOf(
        parts.view,
        parts.viewModel,
        parts.router,
    )
    return listOfNotNull(
        "${name.asString()} не может быть private: сделай её internal"
            .takeIf { _ -> activity.isPrivate() },
        findPrivateStackMessage(stack),
        findScopedViewMessage(parts.view),
    ) + findStackScopeMessages(partTypes)
}
