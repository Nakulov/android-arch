package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSType
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
import io.github.nakulov.strata.dagger.ksp.symbol.getShortName
import io.github.nakulov.strata.dagger.ksp.symbol.hasAnnotation

// null — у View нет @ScreenScope. Ошибка одна у обеих форм объявления.
internal fun findScopedViewMessage(view: KSType): String? {
    val viewClass = view.declaration
    return "Убери @ScreenScope с ${view.getShortName()}: View переживёт поворот и останется со старыми данными"
        .takeIf { _ -> viewClass.hasAnnotation(StrataTypes.SCREEN_SCOPE) }
}
