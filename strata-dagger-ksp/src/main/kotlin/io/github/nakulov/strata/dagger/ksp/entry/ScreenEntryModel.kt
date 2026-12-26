package io.github.nakulov.strata.dagger.ksp.entry

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.MemberName
import com.squareup.kotlinpoet.TypeName
import io.github.nakulov.strata.dagger.ksp.route.RouteEntry

// Объявление экрана: всё, что нужно для созданного кода. Дальше чтения типы KSP не идут.
internal data class ScreenEntryModel(
    val property: MemberName,
    val route: TypeName,
    val isResultRoute: Boolean,
    // Тот же маршрут для поиска повторов: класс без параметров типа.
    val routeEntry: RouteEntry,
    val kind: ScreenKind,
    val content: ScreenContent,
    // Модули Dagger, которые пользователь подключил только к этому экрану.
    val modules: List<ClassName>,
    // null — экрану не нужны данные при открытии.
    val params: TypeName? = null,
) {

    // ViewModel и Router есть у экрана в любой форме объявления.
    val viewModel: ClassName
        get() = content.viewModel
    val router: TypeName
        get() = content.router
}
