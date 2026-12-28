package io.github.nakulov.strata.dagger.ksp.app

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.contract.CONTRACT_LIBRARY_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileAndroid
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.github.nakulov.strata.dagger.ksp.fixture.compileWithLibrary
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.collections.beIn

class AppGeneratorSpec : BehaviorSpec({
    // Модуль экранов, подключённый к приложению: один на все случаи, приложение его не меняет.
    val library = compileEntry(SCREEN_CODE, LIBRARY_CODE)

    // Второй модуль экранов с маршрутом из library: приложение, которое подключает его, видит оба модуля.
    val promo = compileWithLibrary(library, PROMO_CODE)

    // Модуль с контрактом: его повтор ищут в другом модуле и в приложении.
    val contracts = compileEntry(SCREEN_CODE, CONTRACT_CODE)

    shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "подключённый модуль собирается")) {
        library.outcome
    }

    withGivens(
        nameFn = { case -> "приложение: ${case.arg1}" },
        case(
            arg1 = "экраны подключённого модуля и свой",
            arg2 = library,
            arg3 = makeOwnEntryApp(),
            arg4 = APP_MODULE_CODE,
        ),
        case(
            arg1 = "тип своего экрана создаёт другой процессор",
            arg2 = library,
            arg3 = makeGeneratedRouterApp(),
            arg4 = APP_MODULE_CODE,
        ),
        case(
            arg1 = "контракты подключённого модуля и свой",
            arg2 = compileEntry(SCREEN_CODE, CONTRACT_LIBRARY_CODE),
            arg3 = makeContractsApp(),
            arg4 = CONTRACTS_APP_MODULE_CODE,
        ),
    ) { _, connected, app, expected ->
        val compiled = compileWithLibrary(connected, app)
        shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "собирается с Dagger")) {
            compiled.outcome
        }
        shouldReturnTest(expected, options = TestOptions(name = "текст StrataAppModule")) {
            compiled.files["StrataAppModule.kt"]
        }
    }

    withGivens(
        nameFn = { case -> "сборка приложения: ${case.arg1}" },
        case(
            arg1 = "два @StrataApp в одном пакете",
            arg2 = library,
            arg3 = TWO_APPS_CODE,
            arg4 = emptyMap(),
            arg5 = makeAppModuleExists(line = 12),
        ),
        case(
            arg1 = "StrataAppModule в пакете уже есть",
            arg2 = library,
            arg3 = EXISTING_MODULE_APP_CODE,
            arg4 = emptyMap(),
            arg5 = makeAppModuleExists(line = 10),
        ),
        case(
            arg1 = "тесты приложения видят StrataAppModule из основного кода",
            arg2 = compileEntry(SCREEN_CODE, MAIN_CODE),
            arg3 = BARE_APP_CODE,
            arg4 = emptyMap(),
            arg5 = makeAppModuleExists(line = 8),
        ),
        case(
            arg1 = "тип в объявлении не найден",
            arg2 = library,
            arg3 = makeMissingTypeApp(),
            arg4 = emptyMap(),
            arg5 = makeMissingType(),
        ),
        case(
            arg1 = "маршрут объявлен в двух подключённых модулях",
            arg2 = promo,
            arg3 = BARE_APP_CODE,
            arg4 = emptyMap(),
            arg5 = makeModulesRepeat(),
        ),
        case(
            arg1 = "маршрут объявлен в модуле и в приложении",
            arg2 = library,
            arg3 = makeRepeatedRouteApp(),
            arg4 = emptyMap(),
            arg5 = makeRepeatedRoute(),
        ),
        case(
            arg1 = "маршрут объявлен в одном стеке, не основном, в модуле и в приложении",
            arg2 = compileEntry(SCREEN_CODE, STACK_LIBRARY_CODE),
            arg3 = makeRepeatedStackApp(),
            arg4 = emptyMap(),
            arg5 = makeRepeatedStack(),
        ),
        case(
            arg1 = "маршрут объявлен в двух подключённых модулях и в приложении",
            arg2 = promo,
            arg3 = makeRepeatedRouteApp(),
            arg4 = emptyMap(),
            arg5 = makeThreeRepeats(),
        ),
        // Повтор внутри приложения — одна ошибка на объявлении, без второй на компоненте.
        case(
            arg1 = "маршрут объявлен дважды в самом приложении",
            arg2 = library,
            arg3 = makeOwnRepeatApp(),
            arg4 = emptyMap(),
            arg5 = makeOwnRepeat(),
        ),
        case(
            arg1 = "контракт объявлен в двух подключённых модулях",
            arg2 = compileWithLibrary(contracts, PROMO_CONTRACT_CODE),
            arg3 = BARE_APP_CODE,
            arg4 = emptyMap(),
            arg5 = makeContractRepeat(),
        ),
        case(
            arg1 = "контракт объявлен в модуле и в приложении",
            arg2 = contracts,
            arg3 = makeRepeatedContractApp(),
            arg4 = emptyMap(),
            arg5 = makeRepeatedContract(),
        ),
        // Как у маршрута: одна ошибка на объявлении, без второй на компоненте.
        case(
            arg1 = "контракт объявлен дважды в самом приложении",
            arg2 = contracts,
            arg3 = makeOwnContractRepeatApp(),
            arg4 = emptyMap(),
            arg5 = makeOwnContractRepeat(),
        ),
        case(
            arg1 = "плагин .app не подключён",
            arg2 = library,
            arg3 = BARE_APP_CODE,
            arg4 = makeMissingPluginOptions(),
            arg5 = makeAppPluginMissing(),
        ),
    ) { _, connected, app, options, expected ->
        shouldReturnTest(expected) {
            val compiled = compileWithLibrary(
                connected,
                app,
                options = options,
            )
            compiled.outcome
        }
    }

    // Причина одна, поэтому и ошибка одна — на первом компоненте. Какой файл первый, решает порядок файлов в папке: он
    // зависит от файловой системы, поэтому подходит любой из двух.
    shouldReturnTest(
        expected = beIn(makeOneOfAppsRepeat()),
        options = TestOptions(name = "маршрут объявлен в двух подключённых модулях, @StrataApp в двух пакетах"),
    ) {
        val compiled = compileWithLibrary(
            promo,
            BARE_APP_CODE,
            OTHER_PACKAGE_BARE_APP_CODE,
        )
        compiled.outcome
    }

    withGivens(
        nameFn = { case -> "сборка без подключённых модулей: ${case.arg1}" },
        case(
            arg1 = "приложение без экранов",
            arg2 = compileEntry(SCREEN_CODE, EMPTY_APP_CODE),
            arg3 = makeCompiled(),
        ),
        // Каждому компоненту нужен StrataAppModule своего пакета: не создан хотя бы один — сборка падает.
        case(
            arg1 = "два @StrataApp в разных пакетах",
            arg2 = compileEntry(
                SCREEN_CODE,
                EMPTY_APP_CODE,
                OTHER_PACKAGE_APP_CODE,
            ),
            arg3 = makeCompiled(),
        ),
        case(
            arg1 = "тип контракта создаёт другой процессор",
            arg2 = compileEntry(SCREEN_CODE, makeGeneratedContractApp()),
            arg3 = makeCompiled(),
        ),
        case(
            arg1 = "тип контракта не найден",
            arg2 = compileEntry(SCREEN_CODE, makeMissingContractApp()),
            arg3 = makeMissingContractError(),
        ),
        case(
            arg1 = "модуль из @StackModules не найден",
            arg2 = compileEntry(SCREEN_CODE, makeMissingStackModuleApp()),
            arg3 = makeMissingStackModule(),
        ),
        case(
            arg1 = "в стеке Activity нет экранов",
            arg2 = compileAndroid(SCREEN_CODE, makeEmptyStackActivityApp()),
            arg3 = makeEmptyStackActivityErrors(),
        ),
    ) { _, compiled, expected ->
        shouldReturnTest(expected) { compiled.outcome }
    }
})
