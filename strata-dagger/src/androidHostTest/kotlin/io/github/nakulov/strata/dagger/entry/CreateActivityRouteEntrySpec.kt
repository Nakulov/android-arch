package io.github.nakulov.strata.dagger.entry

import android.content.Context
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContract
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.ResultRoute
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.types.beInstanceOf
import io.mockk.every
import io.mockk.mockk

class CreateActivityRouteEntrySpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val context = mockk<Context>()
    val route = mockk<Route>()
    val intent = mockk<Intent>()
    val intentFunction = mockk<(Context, Route) -> Intent> {
        every { this@mockk(context, route) } returns intent
    }

    shouldReturnTest(expected = intent, options = TestOptions(name = "Intent из функции объявления")) {
        createActivityRouteEntry(intentFunction).intentFunction(context, route)
    }
    // Случай — только ради порога покрытия: тип результата уже гарантирует компилятор, а своих данных у объявления нет.
    // Форму с контрактом проверяет ActivityRouteReaderSpec в strata-dagger-ksp.
    shouldReturnTest(
        expected = beInstanceOf<ResultActivityRouteDeclaration<*, *, *>>(),
        options = TestOptions(name = "объявление с контрактом"),
    ) {
        createActivityRouteEntry<
            ResultRoute<NavigationResult>,
            NavigationResult,
            ActivityResultContract<ResultRoute<NavigationResult>, NavigationResult>,
            >()
    }
})
