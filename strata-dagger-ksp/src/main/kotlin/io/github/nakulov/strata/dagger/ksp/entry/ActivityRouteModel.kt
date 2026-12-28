package io.github.nakulov.strata.dagger.ksp.entry

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.MemberName
import com.squareup.kotlinpoet.TypeName
import io.github.nakulov.strata.dagger.ksp.route.RouteEntry

// Маршрут в другую Activity: View и ViewModel у него нет, поэтому это не ScreenEntryModel.
internal data class ActivityRouteModel(
    val property: MemberName,
    val route: TypeName,
    val routeEntry: RouteEntry,
    // Модули Dagger, которые видит только контракт.
    val modules: List<ClassName>,
    // null — Activity открывают без результата.
    val answer: ActivityAnswer? = null,
)
