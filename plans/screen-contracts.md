# Связь модулей экранов через контракты

**Цель:** экран открывает экран другого модуля через контракт, не видя его route и типов аргументов, а тип результата объявляется на route и сверяется компилятором.
**Архитектура:** в `strata-navigation` — `ResultRoute<out O>` и регистрация `screen/container<R, O>` вместо параметра `result =`; базы `ScreenContract<I>` и `ResultScreenContract<I, O>` (`fun interface`); в `strata-navigation-test` — `FakeContractRoute<I>`. Пример — модули `sample:picker-api` (контракт), `sample:picker` (`internal` route, экран, реализация контракта) и `sample:palette` (вызывающий экран с Router), пункт в демо Android и десктопа.
**Стек:** Kotlin Multiplatform (Android + desktop), Compose, kotlinx.serialization, Kotest + KotestKit, MockK, Kover, валидация ABI KGP.

---

## Ограничения
- Порог покрытия модулей не снижается (KT-TEST-7): `strata-navigation-test` — 100, `sample:app-desktop` — 100, `sample:wizard` — 97.
- Привязка контракта в Dagger — не здесь, задача #10: приложение собирает контракт руками.
- Примеры нейтральные: выбор цвета и палитра, без предметки jisho.
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: тип результата на маршруте (`ResultRoute<O>`), регистрация `screen<R, O>` / `container<R, O>`, базы контрактов, фейк контракта для тестов Router, пример «между модулями».
- Какую проблему решает, что даёт: экран, открывающий экран другого модуля, сейчас зависит от его route и типов аргументов, и они протекают дальше (#7, «Проблема»). С контрактом вызывающий видит только контракт, вход и результат из api-модуля; route — `internal`.
- Как встраивается: контракт создаёт route, вызывающий отдаёт его в `NavigationCommand.Push`; модуль экрана отдаёт `create…Screens()` и `create…Contract()` отдельно; результат приходит в `Router.onResult` как раньше.
- Критерии цели:
  - экран из другого модуля открывается через контракт, его route `internal` и вызывающему не виден (`sample:palette` зависит только от `sample:picker-api`);
  - тип результата контракта и route не совпадают — ошибка компиляции; параметра `result =` у `screen` / `container` больше нет;
  - Router вызывающего тестируется с `FakeContractRoute` — проверяет и экран, и вход;
  - пункт «Пример: между модулями» в демо Android и десктопа: выбор цвета в экране другого модуля возвращает цвет вызывающему; на десктопе — UI-тест;
  - `./gradlew build` — `BUILD SUCCESSFUL`.

## Контекст
- Задействованные файлы:
  - `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/ScreenBuilder.kt:14,27` — `screen<R>` с параметром `result: ResultType<*>?`
  - `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/ContainerBuilder.kt:13` — `container<R>` с `result`
  - `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/ResultType.kt:15` — `ResultType.of<T>()`, регистрация сериализатора результата
  - `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/Screens.kt:11,49` — `UNDECLARED_RESULT`, `requireDeclaredResult`
  - `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/Screens.kt:41` — `requireFactory`: route без фабрики — ошибка при первом `Push` (`EntryFactory.kt:17`)
  - `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/news/Router.kt:25` — `onResult(result: NavigationResult, actions)`
  - `sample/wizard/**` — образец модуля-примера: `createWizardScreens()`, MVI-экран, UI-тест с `testNavigationHolder`
  - `strata-navigation/api/{android,desktop}/strata-navigation.api`, `strata-navigation-test/api/{android,desktop}/strata-navigation-test.api` — дампы ABI, обновляются `./gradlew :<модуль>:updateLegacyAbi` (`README.md:23`)
- Паттерны:
  - модуль-пример: `strata.sample.library` + `strata.serialization`, тесты — `desktopTest`, `standards { coverageMinBound }` (`sample/wizard/build.gradle.kts`);
  - маршрут примера — `@SerialName` с префиксом модуля: `Screens` приложения держит маршруты всех примеров (`WizardRoute.kt:7`);
  - Router примера — `WizardRouter.kt`, `CounterRouter.kt` (`onResult` с `when` по типу и `else -> super.onResult`);
  - экран под диалогом в UI-тесте — `HostTestRoute.kt`, `ResultTestScreen.kt` в `sample/wizard/src/desktopTest`.
- Зависимости: опыт компиляции (kotlinc, 2026-12-15, временная папка сессии):
  - `screen<R : Route>` и `screen<R : ResultRoute<O>, O>` с одинаковыми параметрами — `platform declaration clash` без `@JvmName`; с `@JvmName` компилируются, выбор — по числу аргументов типа;
  - `screen<PickerRoute, OtherResult>` — `none of the following candidates is applicable`; контракт, возвращающий `ResultRoute<OtherResult>`, — `return type mismatch`;
  - `fun interface ResultScreenContract<I, O> : ScreenContract<I>` с `override fun createRoute(input: I): ResultRoute<O>` компилируется; лямбда `PickerContract { input -> FakeContractRoute(input) }` с `FakeContractRoute<I> : ResultRoute<Nothing>` — тоже;
  - `screen<PickerRoute>` без `O` компилируется: результат не объявлен — `Pop(result = …)` падает при выполнении в `requireDeclaredResult`, как сейчас.

## Структура файлов
Отвечает за тип результата на маршруте (PR 1, PR 2):
- Создать: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/ResultRoute.kt` — маршрут с типом результата; вход: `interface ResultRoute<out O : NavigationResult> : Route`
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/ScreenBuilder.kt` — `screen<R, O>`, без `result =`
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/ContainerBuilder.kt` — `container<R, O>`, без `result =`
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/ResultType.kt:11` — KDoc: тип строится из маршрута
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/Screens.kt:11` — текст ошибки необъявленного результата
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/NavigationResult.kt:3` — KDoc: тип объявляется на маршруте
- Изменить: `strata-navigation/api/android/strata-navigation.api`, `strata-navigation/api/desktop/strata-navigation.api` — порождённые дампы ABI
- Изменить: `strata-navigation/README.md:25-62,159` — регистрация и результат через `ResultRoute`
- Изменить: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/TestRoute.kt` — `Picker`, `Flow` — `ResultRoute<TestResult>`
- Изменить: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/screen/ScreenSpecData.kt:13,23` — фабрики на `screen/container<R, O>`
- Изменить: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/screen/ScreenBuilderSpec.kt` — тип результата с маршрута, экран без результата
- Изменить: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/screen/ContainerBuilderSpec.kt` — контейнер без результата
- Изменить: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/tree/NavigationStateCodecSpecData.kt:19` — регистрация `Picker` на `screen<R, O>`
- Изменить: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/StrataNavHostSpecData.kt:280,324` — то же
- Изменить: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture/view/ScreenTestRoute.kt` — `Next`, `Picker` — `ResultRoute<ScreenTestResult>`
- Изменить: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/host/StrataScreenSpecData.kt:68-74` — регистрация на `screen<R, O>`
- Изменить: `sample/wizard/src/commonMain/kotlin/io/github/nakulov/strata/sample/wizard/WizardRoute.kt`, `WizardScreens.kt:44` — мастер на `ResultRoute<WizardResult>`
- Изменить: `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/navigation/DemoRoute.kt`, `DemoScreens.kt:59` — диалог выбора на `ResultRoute<DemoResult>`
- Изменить: `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/navigation/DemoRoute.kt`, `DemoScreens.kt:65` — то же

Отвечает за контракты экранов (PR 3):
- Создать: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/contract/ScreenContract.kt` — открытие экрана по входу; вход: `fun interface ScreenContract<I> { fun createRoute(input: I): Route }`, `fun ScreenContract<Unit>.createRoute(): Route`
- Создать: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/contract/ResultScreenContract.kt` — открытие экрана с результатом; вход: `fun interface ResultScreenContract<I, O : NavigationResult> : ScreenContract<I>`
- Создать: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/contract/ScreenContractSpec.kt` — маршрут экрана без входа
- Создать: `strata-navigation-test/src/commonMain/kotlin/io/github/nakulov/strata/navigation/test/FakeContractRoute.kt` — маршрут фейкового контракта; вход: `data class FakeContractRoute<I>(val input: I) : ResultRoute<Nothing>`
- Создать: `strata-navigation-test/src/commonTest/kotlin/io/github/nakulov/strata/navigation/test/FakeContractRouteSpec.kt`, `FakeContractRouteSpecData.kt` — фейк подходит контракту с результатом
- Изменить: `strata-navigation-test/api/android/strata-navigation-test.api`, `strata-navigation-test/api/desktop/strata-navigation-test.api` — порождённые дампы ABI
- Изменить: `strata-navigation/README.md` — разделы «Контракт экрана» и «Тесты»

Отвечает за пример экрана с контрактом (PR 4):
- Изменить: `settings.gradle.kts:73` — модули `:sample:picker-api`, `:sample:picker` перед `include(":sample:tabs")`
- Создать: `sample/picker-api/build.gradle.kts` — api-модуль выбора цвета
- Создать: `sample/picker-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/api/PickerContract.kt` — контракт выбора цвета
- Создать: `sample/picker-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/api/PickerInput.kt` — вход: текущий цвет
- Создать: `sample/picker-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/api/PickerResult.kt` — результат: цвет выбран или сброшен
- Создать: `sample/picker-api/src/desktopTest/kotlin/io/github/nakulov/strata/sample/picker/api/PickerResultSpec.kt`, `PickerResultSpecData.kt`, `sample/picker-api/src/desktopTest/resources/picker/picked.json`, `cleared.json` — формат результата в сохранённом дереве
- Создать: `sample/picker-api/src/desktopTest/kotlin/io/github/nakulov/strata/sample/picker/api/PickerInputSpec.kt` — вход без цвета
- Создать: `sample/picker/build.gradle.kts` — модуль экрана выбора цвета
- Создать: `sample/picker/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/PickerRoute.kt` — `internal` маршрут экрана
- Создать: `sample/picker/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/PickerScreen.kt` — экран выбора цвета
- Создать: `sample/picker/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/PickerScreens.kt` — фабрики для `Screens`; вход: `fun createPickerScreens(): Set<ScreenFactory<*>>`
- Создать: `sample/picker/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/CreatePickerContract.kt` — реализация контракта; вход: `fun createPickerContract(): PickerContract`
- Создать: `sample/picker/src/desktopTest/kotlin/io/github/nakulov/strata/sample/picker/PickerScreensSpec.kt`, `PickerScreensSpecData.kt` — открытие через контракт, результат
- Создать: `sample/picker/src/desktopTest/kotlin/io/github/nakulov/strata/sample/picker/PickerHostTestRoute.kt`, `PickerHostTestScreen.kt` — экран под выбором в UI-тесте

Отвечает за вызывающий экран (PR 5):
- Изменить: `settings.gradle.kts` — модуль `:sample:palette`
- Создать: `sample/palette/build.gradle.kts` — модуль вызывающего экрана, зависит от `sample:picker-api`, не от `sample:picker`
- Создать: `sample/palette/src/commonMain/kotlin/io/github/nakulov/strata/sample/palette/PaletteNavigation.kt` — News открытия выбора
- Создать: `.../palette/PaletteActions.kt` — действия экрана
- Создать: `.../palette/PaletteRouter.kt` — открытие выбора через контракт, приём результата
- Создать: `.../palette/PaletteRoute.kt` — маршрут примера
- Создать: `.../palette/PaletteState.kt` — выбранный цвет
- Создать: `.../palette/PaletteAction.kt` — действия фичи
- Создать: `.../palette/PaletteActor.kt` — эффекты фичи
- Создать: `.../palette/PaletteFeature.kt` — фича палитры
- Создать: `.../palette/PaletteViewModel.kt` — ViewModel экрана
- Создать: `.../palette/PaletteView.kt` — вид экрана
- Создать: `.../palette/PaletteScreen.kt` — экран с контрактом выбора
- Создать: `.../palette/PaletteScreens.kt` — фабрики для `Screens`; вход: `fun createPaletteScreens(picker: PickerContract): Set<ScreenFactory<*>>`
- Создать: `sample/palette/src/desktopTest/kotlin/io/github/nakulov/strata/sample/palette/PaletteRouterSpec.kt`, `PaletteRouterSpecData.kt`, `PaletteForeignResult.kt` — Router с `FakeContractRoute`
- Создать: `sample/palette/src/desktopTest/kotlin/io/github/nakulov/strata/sample/palette/PaletteScreensSpec.kt`, `PaletteScreensSpecData.kt` — выбор цвета в экране другого модуля

Отвечает за пункт в демо (PR 6):
- Изменить: `sample/app-desktop/build.gradle.kts`, `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/navigation/DemoScreens.kt` — пункт «Пример: между модулями»
- Изменить: `sample/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/app/desktop/DemoAppSpec.kt`, `DemoAppSpecData.kt` — UI-тест пункта
- Изменить: `sample/app-android/build.gradle.kts`, `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/navigation/DemoScreens.kt` — пункт «Пример: между модулями»

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.
- ⚠️ Задача 11: `koverVerify` в `sample:picker-api` — замер 71,43 % < 100 (сериализатор sealed-родителя вызывает только Screens приложения); порог `coverageMinBound = 71`.

## Обзор решения
- Подход и архитектура: из груминга (`plans/journal/groom-7.md`, пункты 1–7). Тип результата — параметр типа маршрута; регистрация берёт его оттуда, контракт с результатом возвращает `ResultRoute<O>` — несовпадение ловит компилятор. Контракт — `fun interface`: реализация в модуле экрана — лямбда над `internal` route, фейк в тесте — лямбда над `FakeContractRoute`.
- Решения:
  - `ResultRoute` — в корневом пакете рядом с `Route`; контракты — в пакете `contract`: меняются вместе, отдельно от реестра экранов;
  - перегрузки с результатом — `@JvmName("screenWithResult")` / `@JvmName("containerWithResult")`: без него `platform declaration clash` (опыт компиляции, «Контекст»);
  - PR 1 добавляет `screen/container<R, O>`, не убирая `result =`; PR 2 переводит все места и убирает параметр — каждый блок собирается сам;
  - наследник `ScreenFactory` по-прежнему передаёт `resultType` в конструктор — груминг меняет только сборщики `screen` / `container`; фабрики с зависимостями — #10;
  - `screen<R>` для `ResultRoute` без `O` компилируется (опыт) — результат не объявлен, `Pop(result = …)` падает при выполнении, как сейчас; в README — строкой;
  - проверку регистрации контракта не добавляем: route без фабрики падает при первом `Push` (`Screens.kt:41`), в README — строкой (груминг, п. 4);
  - `onResult` Router — нетипизированный, разбор `when` по типу результата (груминг, п. 6);
  - пример: результат выбора — `sealed` (`Picked`, `Cleared`) — показывает разбор в `onResult`; состояние палитры не сохраняется — сохранение показывает пример мастера;
  - имена маршрутов примеров с префиксом модуля: `color_picker`, `palette` — `picker` уже занят `DemoRoute.Picker`.
- Как вписывается в систему: `Screens`, `PopReducer`, `ResultType.registerIn` не меняются — `ResultType` по-прежнему лежит в фабрике, только строится сборщиком из `O`.
- Обратная совместимость: не нужна — библиотека до первого выпуска, все места использования в репозитории переводятся в PR 2.
- Запасной: `ResultType` в контракте, регистрация берёт его оттуда — переходим, если перегрузки `screen<R, O>` не соберутся на одной из платформ (Android, desktop).
- Отклонено:
  - отдельные базы без входа — четыре базы вместо двух, обвязка удваивается (груминг, п. 1);
  - `ResultType` в контракте — соглашение, а не гарантия (груминг, п. 2);
  - `ScreenModule` (контракт + фабрики одним объектом) — смешивает «что зарегистрировать» и «как открыть» (груминг, п. 3);
  - помощник `screens.shouldOpen(route)` — список контрактов в тесте отстаёт так же (груминг, п. 4);
  - фейк-класс на каждый контракт — класс в каждом модуле-вызывающем (груминг, п. 5);
  - ключ запроса в командах навигации — переделка команд и дерева, вызывающий и так знает свой контекст (груминг, п. 6);
  - пример в #11 — разделение модулей до #11 ничем не проверено (груминг, п. 7).

## Технические детали
- Структуры данных и изменения:
  - `public interface ResultRoute<out O : NavigationResult> : Route` — `out`: `FakeContractRoute : ResultRoute<Nothing>` подходит любому `ResultRoute<O>`;
  - `public fun interface ScreenContract<I> { public fun createRoute(input: I): Route }`;
  - `public fun interface ResultScreenContract<I, O : NavigationResult> : ScreenContract<I> { override fun createRoute(input: I): ResultRoute<O> }`;
  - `public data class FakeContractRoute<I>(public val input: I) : ResultRoute<Nothing>` — не `@Serializable`.
- Параметры и форматы: `PickerResult` — `@Serializable sealed interface`: `ResultType.registerIn` регистрирует `sealed`-родителя через `subclassesOfSealed` (`ResultType.kt:31`); имена: `picker_picked`, `picker_cleared`.
- Поток обработки: View палитры → `PaletteAction.OpenPicker` → News `PaletteNavigation.OpenPicker(selected)` → `PaletteRouter` → `Push(route = picker.createRoute(PickerInput(selected)))` → экран выбора `Pop(result = PickerResult.Picked(color))` → `StrataScreen` палитры (`ResultEffect`) → `PaletteRouter.onResult` → `actions.select(color)` → состояние палитры.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: Тип результата объявляется на маршруте
  - [x] Задача 1: `ResultRoute` и `screen<R, O>`
  - [x] Задача 2: `container<R, O>`
  - [x] Приёмка
- PR 2: Все экраны с результатом — на `ResultRoute`, параметр `result =` убран
  - [x] Задача 3: тесты `strata-navigation` на `screen<R, O>`
  - [x] Задача 4: тесты `strata-screen` на `ResultRoute`
  - [x] Задача 5: примеры на `ResultRoute`
  - [x] Задача 6: параметр `result =` убран
  - [x] Задача 7: README навигации — результат на маршруте
  - [x] Приёмка
- PR 3: Экран другого модуля открывается через контракт
  - [x] Задача 8: `ScreenContract` и `ResultScreenContract`
  - [x] Задача 9: `FakeContractRoute`
  - [x] Задача 10: README навигации — контракт экрана
  - [x] Приёмка
- PR 4: Пример экрана, открываемого через контракт
  - [x] Задача 11: модуль `sample:picker-api`
  - [x] Задача 12: модуль `sample:picker`
  - [x] Приёмка
- PR 5: Пример экрана, открывающего чужой экран через контракт
  - [x] Задача 13: Router палитры
  - [x] Задача 14: экран палитры
  - [x] Приёмка
- PR 6: Пункт «Пример: между модулями» в демо
  - [x] Задача 15: пункт в демо десктопа
  - [x] Задача 16: пункт в демо Android
  - [x] Приёмка

**После завершения** (внешнее, без чекбоксов):
- Ручная проверка на Android-устройстве и в десктопном демо — раздел «После завершения».
- Решение #5 («тип результата — параметр регистрации») изменено: тип объявляется на маршруте — отмечено в #7.

## PR 1: Тип результата объявляется на маршруте
**Объём:** `ResultRoute`, перегрузки `screen<R, O>` и `container<R, O>`, их тесты и дампы ABI; ≈ 9 файлов

### Задача 1: `ResultRoute` и `screen<R, O>` — тип результата экрана берётся с маршрута
- Создать: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/ResultRoute.kt` — маршрут с типом результата
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/ScreenBuilder.kt` — две перегрузки `screen<R, O>`
- Изменить: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/TestRoute.kt` — `Picker`, `Flow` — `ResultRoute<TestResult>`
- Изменить: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/screen/ScreenSpecData.kt:13` — `makePickerScreen` на `screen<R, O>`, новая `makePickerStepScreen`
- Изменить: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/screen/ScreenBuilderSpec.kt` — тип результата с маршрута, экран без результата
- Изменить: `strata-navigation/api/android/strata-navigation.api`, `strata-navigation/api/desktop/strata-navigation.api` — порождённые

- [x] 1. Тест: тип результата обеих перегрузок `screen<R, O>` — с маршрута; `screen<R>` — без результата.

  `TestRoute.kt` — `Picker` и `Flow` с результатом (остальное без изменений):
  ```kotlin
  package io.github.nakulov.strata.navigation

  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  @Serializable
  sealed interface TestRoute : Route {

      @Serializable
      @SerialName("home")
      data object Home : TestRoute

      @Serializable
      @SerialName("item")
      data class Item(
          @SerialName("id")
          val id: Long,
      ) : TestRoute

      @Serializable
      @SerialName("picker")
      data object Picker : TestRoute, ResultRoute<TestResult>

      @Serializable
      @SerialName("tabs")
      data object Tabs : TestRoute

      @Serializable
      @SerialName("feed")
      data object Feed : TestRoute

      @Serializable
      @SerialName("profile")
      data object Profile : TestRoute

      @Serializable
      @SerialName("flow")
      data class Flow(
          @SerialName("item_id")
          val itemId: Long,
      ) : TestRoute,
          ResultRoute<TestResult>
  }
  ```

  `ScreenSpecData.kt` — `makePickerScreen` заменить, `makePickerStepScreen` добавить под ней:
  ```kotlin
  fun makePickerScreen(): ScreenFactory<TestRoute.Picker> {
      return screen<TestRoute.Picker, TestResult> { _ -> }
  }

  fun makePickerStepScreen(): ScreenFactory<TestRoute.Picker> {
      return screen<TestRoute.Picker, TestResult> { _, _ -> }
  }
  ```

  `ScreenBuilderSpec.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.navigation.screen

  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.strata.navigation.TestResult
  import io.github.nakulov.strata.navigation.TestRoute
  import io.kotest.core.spec.style.BehaviorSpec

  class ScreenBuilderSpec : BehaviorSpec({
      val factory = makePickerScreen()

      shouldReturnTest(expected = TestRoute.Picker::class) {
          factory.routeClass
      }
      shouldReturnTest(expected = makePickerRouteSerializer()) {
          factory.routeSerializer
      }
      shouldReturnTest(expected = FullScreenPresentation) {
          factory.presentation
      }
      withGivens(
          nameFn = { case -> "тип результата с маршрута: ${case.arg1}" },
          case(arg1 = "экран", arg2 = makePickerScreen()),
          case(arg1 = "шаг контейнера", arg2 = makePickerStepScreen()),
      ) { _, resultFactory ->
          shouldReturnTest(expected = TestResult::class) {
              resultFactory.resultType
                  ?.resultClass
          }
      }
      shouldReturnTest(expected = null, options = TestOptions(name = "экран без результата")) {
          makeHomeScreen().resultType
      }
  })
  ```
  `makeHomeScreen()` — `ScreensSpecData.kt:12`.

- [x] 2. Минимальный код: `ResultRoute` и перегрузки `screen<R, O>`.

  `ResultRoute.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation

  /**
   * Маршрут экрана с результатом: [O] — тип результата `Pop(result = …)` экрану под ним; несколько результатов —
   * `sealed`-родитель. Регистрация берёт тип отсюда: `screen<PickerRoute, PickerResult> { … }` — другой тип не
   * компилируется.
   */
  public interface ResultRoute<out O : NavigationResult> : Route
  ```

  `ScreenBuilder.kt` — импорты дополнить, две функции добавить в конец файла (прежние две — без изменений):
  ```kotlin
  import io.github.nakulov.strata.navigation.NavigationResult
  import io.github.nakulov.strata.navigation.ResultRoute
  import kotlin.jvm.JvmName
  ```
  ```kotlin
  // JvmName: без параметра result у screen<R> сигнатура на JVM та же — тип результата лишь параметр типа.

  /**
   * Фабрика экрана с результатом: тип результата [O] — с маршрута `ResultRoute<O>`, другой тип не компилируется:
   * `screen<PickerRoute, PickerResult>(presentation = DialogPresentation()) { _ -> PickerScreen() }`. Без [O]
   * (`screen<PickerRoute>`) результат не объявлен — `Pop(result = …)` падает при выполнении.
   */
  @JvmName("screenWithResult")
  public inline fun <reified R : ResultRoute<O>, reified O : NavigationResult> screen(
      presentation: Presentation = FullScreenPresentation,
      noinline contentConsumer: @Composable (R) -> Unit,
  ): ScreenFactory<R> {
      return screen<R, O>(presentation) { route, _ -> contentConsumer(route) }
  }

  // JvmName — как у перегрузки выше.

  /**
   * Шаг контейнера с результатом: `screen<EditStep, EditResult> { route, parent -> … }`, [O] — с маршрута
   * `ResultRoute<O>`; второй параметр лямбды — хранилище ViewModel ближайшего контейнера, как у `screen<R>`.
   */
  @JvmName("screenWithResult")
  public inline fun <reified R : ResultRoute<O>, reified O : NavigationResult> screen(
      presentation: Presentation = FullScreenPresentation,
      noinline contentConsumer: @Composable (R, ViewModelStoreOwner) -> Unit,
  ): ScreenFactory<R> {
      return LambdaScreenFactory(
          routeClass = R::class,
          routeSerializer = serializer<R>(),
          presentation = presentation,
          resultType = ResultType.of<O>(),
          contentConsumer = contentConsumer,
      )
  }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*ScreenBuilderSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Обновить дамп ABI: `./gradlew :strata-navigation:updateLegacyAbi` — `BUILD SUCCESSFUL`, в `strata-navigation/api/*/strata-navigation.api` — `ResultRoute` и `screenWithResult`
- [x] 5. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест и код вместе: «Тип результата экрана — на маршруте: screen<R, O>»

### Задача 2: `container<R, O>` — тип результата контейнера берётся с маршрута
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/ContainerBuilder.kt` — перегрузка `container<R, O>`
- Изменить: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/screen/ScreenSpecData.kt:23` — `makeFlowContainer` на `container<R, O>`
- Изменить: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/screen/ContainerBuilderSpec.kt` — контейнер без результата
- Изменить: `strata-navigation/api/android/strata-navigation.api`, `strata-navigation/api/desktop/strata-navigation.api` — порождённые

- [x] 1. Тест: `makeFlowContainer` на новой перегрузке — существующая проверка `resultClass == TestResult::class` (`ContainerBuilderSpec.kt:30`) идёт через неё; контейнер без результата — `null`.

  `ScreenSpecData.kt` — `makeFlowContainer` заменить:
  ```kotlin
  // Мастер: первый шаг получает поле маршрута контейнера.
  fun makeFlowContainer(): ScreenFactory<TestRoute.Flow> {
      return container<TestRoute.Flow, TestResult>(
          tabsFunction = { route -> listOf(TestRoute.Item(id = route.itemId)) },
      ) { _, _ -> }
  }
  ```

  `ContainerBuilderSpec.kt` — импорт `io.github.nakulov.kotestkit.TestOptions`; после проверки `factory.resultType?.resultClass` добавить:
  ```kotlin
      shouldReturnTest(expected = null, options = TestOptions(name = "контейнер без результата")) {
          makeSlotContainer().resultType
      }
  ```
- [x] 2. Минимальный код: `ContainerBuilder.kt` — импорты и функция в конец файла (прежняя — без изменений):
  ```kotlin
  import io.github.nakulov.strata.navigation.NavigationResult
  import io.github.nakulov.strata.navigation.ResultRoute
  import kotlin.jvm.JvmName
  ```
  ```kotlin
  // JvmName: без параметра result у container<R> сигнатура на JVM та же — тип результата лишь параметр типа.

  /**
   * Фабрика контейнера с результатом: тип результата [O] для `Pop(result = …)`, снимающего контейнер, — с маршрута
   * `ResultRoute<O>`: `container<EditFlow, EditResult>(tabsFunction = { route -> listOf(EditStep(route.id)) }) { … }`.
   */
  @JvmName("containerWithResult")
  public inline fun <reified R : ResultRoute<O>, reified O : NavigationResult> container(
      noinline tabsFunction: (R) -> List<Route>,
      noinline contentConsumer: @Composable (R, ContainerScope) -> Unit,
  ): ScreenFactory<R> {
      return LambdaContainerFactory(
          routeClass = R::class,
          routeSerializer = serializer<R>(),
          resultType = ResultType.of<O>(),
          tabsFunction = tabsFunction,
          contentConsumer = contentConsumer,
      )
  }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*ContainerBuilderSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Обновить дамп ABI: `./gradlew :strata-navigation:updateLegacyAbi` — `BUILD SUCCESSFUL`, в дампах — `containerWithResult`
- [x] 5. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест и код вместе: «Тип результата контейнера — на маршруте: container<R, O>»

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `screen<R, O>` и `container<R, O>` берут тип результата с маршрута (`ScreenBuilderSpec`, `ContainerBuilderSpec`)
- [x] Крайние случаи обработаны: экран и контейнер без результата — `resultType == null`; шаг контейнера с результатом
- [x] Документация: README — в PR 2, вместе с уходом `result =`

## PR 2: Все экраны с результатом — на `ResultRoute`, параметр `result =` убран
**Объём:** тестовые данные `strata-navigation` и `strata-screen`, примеры wizard и демо, сборщики без `result`, KDoc, README, дампы ABI; ≈ 18 файлов

### Задача 3: тесты `strata-navigation` на `screen<R, O>`
- Изменить: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/tree/NavigationStateCodecSpecData.kt:7,19`
- Изменить: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/StrataNavHostSpecData.kt:20,280,324`

Рефакторинг тестовых данных без изменения поведения: проверки спек прежние, регистрация — новой формой.
- [x] 1. Тест: данные под новую регистрацию.

  `NavigationStateCodecSpecData.kt` — удалить `import io.github.nakulov.strata.navigation.screen.ResultType`; строку `:19` заменить:
  ```kotlin
              screen<TestRoute.Picker, TestResult> { _ -> },
  ```

  `StrataNavHostSpecData.kt` — удалить `import io.github.nakulov.strata.navigation.screen.ResultType`; строку `:280` заменить:
  ```kotlin
      return screen<TestRoute.Picker, TestResult>(presentation = DialogPresentation()) { _ ->
  ```
  строку `:324` заменить:
  ```kotlin
              screen<TestRoute.Picker, TestResult>(presentation = DialogPresentation()) { _ ->
  ```
- [x] 2. Минимальный код: не нужен — `screen<R, O>` из задачи 1.
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*NavigationStateCodecSpec*' --tests '*StrataNavHostSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит: «Тесты навигации регистрируют результат на маршруте»

### Задача 4: тесты `strata-screen` на `ResultRoute`
- Изменить: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture/view/ScreenTestRoute.kt`
- Изменить: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/host/StrataScreenSpecData.kt:8,68-74`

Рефакторинг тестовых данных без изменения поведения.
- [x] 1. Тест: данные под новую регистрацию.

  `ScreenTestRoute.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.screen.fixture.view

  import io.github.nakulov.strata.navigation.ResultRoute
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.screen.fixture.news.ScreenTestResult
  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  // Без @Serializable: родитель не корень сериализации — Screens сохраняет маршруты полиморфно по классам экранов.
  sealed interface ScreenTestRoute : Route {

      @Serializable
      @SerialName("home")
      data object Home : ScreenTestRoute

      @Serializable
      @SerialName("next")
      data object Next : ScreenTestRoute, ResultRoute<ScreenTestResult>

      @Serializable
      @SerialName("picker")
      data object Picker : ScreenTestRoute, ResultRoute<ScreenTestResult>
  }
  ```

  `StrataScreenSpecData.kt` — удалить `import io.github.nakulov.strata.navigation.screen.ResultType`; строки `:68-74` заменить:
  ```kotlin
              screen<ScreenTestRoute.Next, ScreenTestResult> { _ -> BasicText(text = SCREEN_NEXT_TITLE) },
              screen<ScreenTestRoute.Picker, ScreenTestResult>(presentation = DialogPresentation()) { _ ->
                  BasicText(text = SCREEN_PICKER_TITLE)
              },
  ```
- [x] 2. Минимальный код: не нужен.
- [x] 3. Запустить `./gradlew :strata-screen:desktopTest --tests '*StrataScreenSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит: «Тесты экрана объявляют результат на маршруте»

### Задача 5: примеры на `ResultRoute`
- Изменить: `sample/wizard/src/commonMain/kotlin/io/github/nakulov/strata/sample/wizard/WizardRoute.kt` — `Container` с результатом
- Изменить: `sample/wizard/src/commonMain/kotlin/io/github/nakulov/strata/sample/wizard/WizardScreens.kt:4,44-48`
- Изменить: `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/navigation/DemoRoute.kt`, `DemoScreens.kt:5,59-68`
- Изменить: `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/navigation/DemoRoute.kt`, `DemoScreens.kt:7,65-74`

Рефакторинг без изменения поведения: проверки — `WizardScreensSpec` (результат мастера экрану под ним), `DemoAppSpec` (результат диалога выбора).
- [x] 1. Тест: существующие `WizardScreensSpec`, `DemoAppSpec` — без изменений.
- [x] 2. Код.

  `WizardRoute.kt` — импорт `io.github.nakulov.strata.navigation.ResultRoute`; `Container`:
  ```kotlin
      @Serializable
      @SerialName("wizard")
      data object Container : WizardRoute, ResultRoute<WizardResult>
  ```

  `WizardScreens.kt` — удалить `import io.github.nakulov.strata.navigation.screen.ResultType`; `createContainer`:
  ```kotlin
  private fun createContainer(): ScreenFactory<WizardRoute.Container> {
      return container<WizardRoute.Container, WizardResult>(
          tabsFunction = { _ -> listOf(WizardRoute.First) },
      ) { _, scope -> WizardShell(scope) }
  }
  ```

  `sample/app-desktop/.../DemoRoute.kt` и `sample/app-android/.../DemoRoute.kt` — импорт `io.github.nakulov.strata.navigation.ResultRoute`; `Picker`:
  ```kotlin
      @Serializable
      @SerialName("picker")
      data object Picker : DemoRoute, ResultRoute<DemoResult>
  ```

  `sample/app-desktop/.../DemoScreens.kt` и `sample/app-android/.../DemoScreens.kt` — удалить `import io.github.nakulov.strata.navigation.screen.ResultType`; `createPickerScreen`:
  ```kotlin
  private fun createPickerScreen(): ScreenFactory<DemoRoute.Picker> {
      return screen<DemoRoute.Picker, DemoResult>(presentation = DialogPresentation()) { _ ->
          DemoScreen(
              title = PICKER_TITLE,
              actions = mapOf(PICK + PICKED_ID to NavigationCommand.Pop(result = DemoResult(id = PICKED_ID))),
          )
      }
  }
  ```
- [x] 3. Запустить `./gradlew :sample:wizard:desktopTest --tests '*WizardScreensSpec*' :sample:app-desktop:test --tests '*DemoAppSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:wizard:check :sample:app-desktop:check :sample:app-android:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит: «Примеры объявляют результат на маршруте»

### Задача 6: параметр `result =` убран
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/ScreenBuilder.kt` — без `result`
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/ContainerBuilder.kt` — без `result`
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/ResultType.kt:11-14` — KDoc
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/Screens.kt:11` — текст ошибки
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/NavigationResult.kt:3-6` — KDoc
- Изменить: `strata-navigation/api/android/strata-navigation.api`, `strata-navigation/api/desktop/strata-navigation.api` — порождённые

Изменение API без нового поведения: проверки — существующие спеки (`ScreenBuilderSpec`, `ContainerBuilderSpec`, `ScreensSpec`, `PopReducerSpec`); после задач 3–5 параметра никто не передаёт.
- [x] 1. Тест: существующие спеки — без изменений.
- [x] 2. Код.

  `ScreenBuilder.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.navigation.screen

  import androidx.compose.runtime.Composable
  import androidx.lifecycle.ViewModelStoreOwner
  import io.github.nakulov.strata.navigation.NavigationResult
  import io.github.nakulov.strata.navigation.ResultRoute
  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.serializer
  import kotlin.jvm.JvmName

  /**
   * Фабрика экрана без зависимостей: `screen<Item> { route -> ItemScreen(route.id) }`. [presentation] — вид показа.
   * Экран с результатом — `screen<R, O>`.
   */
  public inline fun <reified R : Route> screen(
      presentation: Presentation = FullScreenPresentation,
      noinline contentConsumer: @Composable (R) -> Unit,
  ): ScreenFactory<R> {
      return screen<R>(presentation) { route, _ -> contentConsumer(route) }
  }

  /**
   * Фабрика шага контейнера: `screen<EditStep> { route, parent -> EditStepScreen(route, parent) }`. [parent] —
   * хранилище ViewModel ближайшего контейнера записи, и у шага-диалога тоже: шаг мастера берёт из него ViewModel
   * оболочки. Запись не в контейнере — ошибка при обращении к [parent].
   */
  public inline fun <reified R : Route> screen(
      presentation: Presentation = FullScreenPresentation,
      noinline contentConsumer: @Composable (R, ViewModelStoreOwner) -> Unit,
  ): ScreenFactory<R> {
      return LambdaScreenFactory(
          routeClass = R::class,
          routeSerializer = serializer<R>(),
          presentation = presentation,
          resultType = null,
          contentConsumer = contentConsumer,
      )
  }

  // JvmName: сигнатура на JVM та же, что у screen<R>, — тип результата лишь параметр типа.

  /**
   * Фабрика экрана с результатом: тип результата [O] — с маршрута `ResultRoute<O>`, другой тип не компилируется:
   * `screen<PickerRoute, PickerResult>(presentation = DialogPresentation()) { _ -> PickerScreen() }`. Без [O]
   * (`screen<PickerRoute>`) результат не объявлен — `Pop(result = …)` падает при выполнении.
   */
  @JvmName("screenWithResult")
  public inline fun <reified R : ResultRoute<O>, reified O : NavigationResult> screen(
      presentation: Presentation = FullScreenPresentation,
      noinline contentConsumer: @Composable (R) -> Unit,
  ): ScreenFactory<R> {
      return screen<R, O>(presentation) { route, _ -> contentConsumer(route) }
  }

  // JvmName — как у перегрузки выше.

  /**
   * Шаг контейнера с результатом: `screen<EditStep, EditResult> { route, parent -> … }`, [O] — с маршрута
   * `ResultRoute<O>`; второй параметр лямбды — хранилище ViewModel ближайшего контейнера, как у `screen<R>`.
   */
  @JvmName("screenWithResult")
  public inline fun <reified R : ResultRoute<O>, reified O : NavigationResult> screen(
      presentation: Presentation = FullScreenPresentation,
      noinline contentConsumer: @Composable (R, ViewModelStoreOwner) -> Unit,
  ): ScreenFactory<R> {
      return LambdaScreenFactory(
          routeClass = R::class,
          routeSerializer = serializer<R>(),
          presentation = presentation,
          resultType = ResultType.of<O>(),
          contentConsumer = contentConsumer,
      )
  }
  ```

  `ContainerBuilder.kt` — первая функция (вторая, `containerWithResult`, — из задачи 2, без изменений):
  ```kotlin
  /**
   * Фабрика контейнера: [tabsFunction] — вкладки от маршрута контейнера, первая — стартовая;
   * `container<Tabs>(tabsFunction = { _ -> listOf(Feed, Profile) }) { _, scope -> TabsShell(scope) }`. Оболочку
   * вокруг экрана вкладки рисует хост, `scope.Content()` — экран активной вкладки. Контейнер с результатом —
   * `container<R, O>`. Контейнер — всегда полный экран.
   */
  public inline fun <reified R : Route> container(
      noinline tabsFunction: (R) -> List<Route>,
      noinline contentConsumer: @Composable (R, ContainerScope) -> Unit,
  ): ScreenFactory<R> {
      return LambdaContainerFactory(
          routeClass = R::class,
          routeSerializer = serializer<R>(),
          resultType = null,
          tabsFunction = tabsFunction,
          contentConsumer = contentConsumer,
      )
  }
  ```

  `ResultType.kt` — KDoc класса:
  ```kotlin
  /**
   * Тип результата экрана: регистрация строит его из маршрута `ResultRoute<T>` — `screen<PickerRoute, PickerResult>`;
   * несколько результатов — `sealed`-родитель. Сериализатор отсюда сохраняет незабранный результат на случай
   * убийства процесса.
   */
  ```

  `Screens.kt:11`:
  ```kotlin
  private const val UNDECLARED_RESULT = "Результат не объявлен на маршруте экрана — ResultRoute<…> и screen<R, O>: "
  ```

  `NavigationResult.kt` — KDoc:
  ```kotlin
  /**
   * Результат экрана для экрана под ним — `Pop(result = …)`. Класс результата — `@Serializable`, его тип
   * объявляется на маршруте экрана: `ResultRoute<T>`, регистрация — `screen<R, T>`.
   */
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*ScreenBuilderSpec*' --tests '*ContainerBuilderSpec*' --tests '*ScreensSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Обновить дамп ABI: `./gradlew :strata-navigation:updateLegacyAbi` — `BUILD SUCCESSFUL`, параметра `ResultType` у `screen` и `container` в дампах нет
- [x] 5. Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] 6. Коммит: «Регистрация без параметра result: тип результата — только на маршруте»

### Задача 7: README навигации — результат на маршруте
- Изменить: `strata-navigation/README.md:25-28,36-42,49-62,159-160`

Тест: не применим — текст документации.
- [x] 1. Правки.

  Маршрут `ColorPicker` в примере `AppRoute`:
  ```kotlin
      @Serializable
      @SerialName("color_picker")
      data object ColorPicker : AppRoute, ResultRoute<ColorResult>
  ```

  Регистрация `ColorPicker` в примере `Screens`:
  ```kotlin
          screen<AppRoute.ColorPicker, ColorResult>(presentation = DialogPresentation()) { _ -> ColorPickerScreen() },
  ```
  и строка после блока:
  ```markdown
  Экран с результатом — маршрут `ResultRoute<O>` и `screen<R, O>`: другой тип результата не компилируется. Без `O`
  (`screen<R>`) результат не объявлен — `Pop(result = …)` падает при выполнении. Экрану с зависимостями — наследник
  `ScreenFactory<R>`; через DI — множество фабрик в `Screens`.
  ```

  Раздел «Контейнер» — предложение про `result`:
  ```markdown
  вкладки и первый шаг мастера получают поля его маршрута; первая вкладка — стартовая. Контейнер с результатом для
  `Pop(result = …)`, снимающего контейнер, — маршрут `ResultRoute<O>` и `container<R, O>`:
  ```
  пример мастера:
  ```kotlin
  container<AppRoute.EditFlow, EditResult>(
      tabsFunction = { route -> listOf(AppRoute.EditStep(id = route.itemId)) },
  ) { _, scope -> scope.Content() }
  ```

  Раздел «Результат» — первое предложение:
  ```markdown
  Экран объявляет тип результата на маршруте (`data object ColorPicker : AppRoute, ResultRoute<ColorResult>`;
  несколько — `sealed` родитель), регистрируется `screen<R, O>` и закрывается `Pop(result = ColorResult.Picked(color))`.
  ```
- [x] 2. Проверить: `git grep -n "ResultType.of\|result = ResultType" -- strata-navigation/README.md` — пусто
- [x] 3. Коммит: «README навигации: тип результата — на маршруте»

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `git grep -n "result = ResultType" -- '*.kt' '*.md' ':!plans'` — пусто
- [x] Крайние случаи обработаны: результат мастера-контейнера (`WizardScreensSpec`), диалога (`DemoAppSpec`, `StrataNavHostSpec`), сохранение незабранного результата (`NavigationStateCodecSpec`)
- [x] Документация: README навигации — задача 7

## PR 3: Экран другого модуля открывается через контракт
**Объём:** базы контрактов, фейк контракта, README, дампы ABI; ≈ 11 файлов

### Задача 8: `ScreenContract` и `ResultScreenContract`
- Создать: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/contract/ScreenContract.kt`
- Создать: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/contract/ResultScreenContract.kt`
- Создать: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/contract/ScreenContractSpec.kt`
- Изменить: `strata-navigation/api/android/strata-navigation.api`, `strata-navigation/api/desktop/strata-navigation.api` — порождённые

- [x] 1. Тест: экран без входа — `createRoute()` отдаёт маршрут контракта. У `ResultScreenContract` логики нет — его гарантия (тип результата маршрута) проверена компиляцией (опыт в «Контексте») и используется в задаче 9.
  ```kotlin
  package io.github.nakulov.strata.navigation.contract

  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.strata.navigation.TestRoute
  import io.kotest.core.spec.style.BehaviorSpec

  class ScreenContractSpec : BehaviorSpec({
      val contract = ScreenContract<Unit> { _ -> TestRoute.Home }

      shouldReturnTest(expected = TestRoute.Home) {
          contract.createRoute()
      }
  })
  ```
- [x] 2. Минимальный код.

  `ScreenContract.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.contract

  import io.github.nakulov.strata.navigation.Route

  /**
   * Открытие экрана другого модуля: по входу [I] создаёт маршрут, класс которого вызывающий не видит — маршрут
   * `internal` в модуле экрана, реализация контракта там же. Контракт и вход объявляются в api-модуле экрана:
   * `fun interface ItemContract : ScreenContract<ItemInput>`; экран без входа — `ScreenContract<Unit>`. Вызывающий
   * получает контракт параметром и открывает экран командой `Push(route = contract.createRoute(input))`.
   */
  public fun interface ScreenContract<I> {

      public fun createRoute(input: I): Route
  }

  /** Маршрут экрана без входа: `aboutContract.createRoute()`. */
  public fun ScreenContract<Unit>.createRoute(): Route {
      return createRoute(Unit)
  }
  ```

  `ResultScreenContract.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.contract

  import io.github.nakulov.strata.navigation.NavigationResult
  import io.github.nakulov.strata.navigation.ResultRoute

  /**
   * Контракт экрана с результатом [O]: маршрут несёт тип результата, реализация с маршрутом другого результата не
   * компилируется — `fun interface PickerContract : ResultScreenContract<PickerInput, PickerResult>`. Результат
   * приходит в `Router.onResult` экрана, который открыл.
   */
  public fun interface ResultScreenContract<I, O : NavigationResult> : ScreenContract<I> {

      override fun createRoute(input: I): ResultRoute<O>
  }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*ScreenContractSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Обновить дамп ABI: `./gradlew :strata-navigation:updateLegacyAbi` — `BUILD SUCCESSFUL`, в дампах — `ScreenContract`, `ResultScreenContract`
- [x] 5. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест и код вместе: «Контракт экрана: ScreenContract и ResultScreenContract»

### Задача 9: `FakeContractRoute`
- Создать: `strata-navigation-test/src/commonMain/kotlin/io/github/nakulov/strata/navigation/test/FakeContractRoute.kt`
- Создать: `strata-navigation-test/src/commonTest/kotlin/io/github/nakulov/strata/navigation/test/FakeContractRouteSpec.kt`, `FakeContractRouteSpecData.kt`
- Изменить: `strata-navigation-test/api/android/strata-navigation-test.api`, `strata-navigation-test/api/desktop/strata-navigation-test.api` — порождённые

- [x] 1. Тест: фейк — лямбда контракта с результатом; маршрут несёт вход.

  `FakeContractRouteSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.test

  const val FAKE_CONTRACT_INPUT = 7L

  fun makeFakeContractRoute(): FakeContractRoute<Long> {
      return FakeContractRoute(input = FAKE_CONTRACT_INPUT)
  }
  ```

  `FakeContractRouteSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.test

  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.strata.navigation.NavigationResult
  import io.github.nakulov.strata.navigation.contract.ResultScreenContract
  import io.kotest.core.spec.style.BehaviorSpec

  class FakeContractRouteSpec : BehaviorSpec({
      // Фейк подходит и контракту с результатом: ResultRoute<Nothing> — подтип ResultRoute<O>.
      val contract = ResultScreenContract<Long, NavigationResult> { input -> FakeContractRoute(input) }

      shouldReturnTest(expected = makeFakeContractRoute()) {
          contract.createRoute(FAKE_CONTRACT_INPUT)
      }
      shouldReturnTest(expected = FAKE_CONTRACT_INPUT) {
          makeFakeContractRoute().input
      }
  })
  ```
- [x] 2. Минимальный код: `FakeContractRoute.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.test

  import io.github.nakulov.strata.navigation.ResultRoute

  /**
   * Маршрут фейкового контракта для теста Router: `ItemContract { input -> FakeContractRoute(input) }`; тест
   * сравнивает `Push(route = FakeContractRoute(ItemInput(…)))` — проверяет и экран, и вход. Подходит и контракту с
   * результатом. Не `@Serializable`: для Router с `RecordingNavigator`, в `Screens` не регистрируется.
   */
  public data class FakeContractRoute<I>(
      public val input: I,
  ) : ResultRoute<Nothing>
  ```
- [x] 3. Запустить `./gradlew :strata-navigation-test:desktopTest --tests '*FakeContractRouteSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Обновить дамп ABI: `./gradlew :strata-navigation-test:updateLegacyAbi` — `BUILD SUCCESSFUL`, в дампах — `FakeContractRoute`
- [x] 5. Запустить `./gradlew :strata-navigation-test:check` — `BUILD SUCCESSFUL` (порог покрытия 100)
- [x] 6. Коммит — тест и код вместе: «Фейк контракта для тестов Router: FakeContractRoute»

### Задача 10: README навигации — контракт экрана
- Изменить: `strata-navigation/README.md` — раздел «Контракт экрана» после «Результат», строка в «Тесты»

Тест: не применим — текст документации.
- [x] 1. Раздел после «Результат» (перед «Лог»):
  ````markdown
  ## Контракт экрана

  Экран другого модуля открывается через контракт: вызывающий не видит маршрут экрана и типы его аргументов. Контракт,
  вход и результат — в api-модуле экрана; маршрут — `internal` в модуле экрана, реализация контракта там же:

  ```kotlin
  // :color-picker-api
  fun interface ColorPickerContract : ResultScreenContract<ColorPickerInput, ColorResult>

  data class ColorPickerInput(
      val selected: String? = null,
  )

  // :color-picker
  @Serializable
  @SerialName("color_picker")
  internal data class ColorPickerRoute(
      @SerialName("selected")
      val selected: String? = null,
  ) : ResultRoute<ColorResult>

  fun createColorPickerScreens(): Set<ScreenFactory<*>> {
      return setOf(screen<ColorPickerRoute, ColorResult> { route -> ColorPickerScreen(route.selected) })
  }

  fun createColorPickerContract(): ColorPickerContract {
      return ColorPickerContract { input -> ColorPickerRoute(selected = input.selected) }
  }
  ```

  Экран без входа — `ScreenContract<Unit>` и `contract.createRoute()`; появился вход — меняется только `Unit`. Вход не
  обязан быть `@Serializable`: сохраняется маршрут. Тип результата контракта и маршрута не совпадает — ошибка
  компиляции.

  Модуль вызывающего получает контракт параметром (`createListScreens(picker: ColorPickerContract)`) и открывает экран
  из Router: `navigator.execute(Push(route = picker.createRoute(ColorPickerInput(selected))))`. Приложение кладёт в
  `Screens` фабрики обоих модулей и передаёт контракт вызывающему. Контракт без `create…Screens()` в `Screens` —
  ошибка при первом открытии.

  Результат приходит в `Router.onResult` вызывающего: `when` по типу, решает вызывающий — свой контекст он знает.
  Разный контекст — свой экран со своим `sealed`-результатом. Общий экран (например, ошибка сети: текст и кнопки во
  входе) отдаёт результат с действием из своего api — `ErrorResult(action = Retry | Close)`; действие уходит в
  ViewModel вызывающего, что повторять — решает он.
  ````
- [x] 2. Раздел «Тесты» — строка в список `strata-navigation-test`:
  ```markdown
  - `FakeContractRoute(input)` — маршрут фейкового контракта для теста Router: `ColorPickerContract { input ->
    FakeContractRoute(input) }`, проверка — `Push(route = FakeContractRoute(ColorPickerInput(…)))`;
  ```
- [x] 3. Коммит: «README навигации: контракт экрана»

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: контракт создаёт маршрут (`ScreenContractSpec`), фейк подходит контракту с результатом (`FakeContractRouteSpec`)
- [x] Крайние случаи обработаны: экран без входа (`createRoute()`), контракт с результатом и фейк `ResultRoute<Nothing>`
- [x] Документация: README навигации — задача 10

## PR 4: Пример экрана, открываемого через контракт
**Объём:** модули `sample:picker-api` и `sample:picker`; ≈ 19 файлов

### Задача 11: модуль `sample:picker-api`
- Изменить: `settings.gradle.kts:73` — `include(":sample:picker-api")` перед `include(":sample:tabs")`
- Создать: `sample/picker-api/build.gradle.kts`
- Создать: `sample/picker-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/api/PickerContract.kt`, `PickerInput.kt`, `PickerResult.kt`
- Создать: `sample/picker-api/src/desktopTest/kotlin/io/github/nakulov/strata/sample/picker/api/PickerResultSpec.kt`, `PickerResultSpecData.kt`, `PickerInputSpec.kt`
- Создать: `sample/picker-api/src/desktopTest/resources/picker/picked.json`, `cleared.json`

- [x] 1. Тест: формат результата в сохранённом дереве; вход по умолчанию — без цвета.

  `PickerResultSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.picker.api

  const val PICKED_COLOR = "зелёный"
  const val PICKED_RESOURCE = "picker/picked.json"
  const val CLEARED_RESOURCE = "picker/cleared.json"
  ```

  `PickerResultSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.picker.api

  import io.github.nakulov.kotestkit.serialization.withJson
  import io.kotest.core.spec.style.BehaviorSpec

  class PickerResultSpec : BehaviorSpec({
      // Незабранный результат попадает в сохранённое дерево: образец ловит смену формата.
      withJson {
          shouldDecodeTest(resource = PICKED_RESOURCE, expected = PickerResult.Picked(color = PICKED_COLOR))
          shouldEncodeTest(value = PickerResult.Picked(color = PICKED_COLOR), resource = PICKED_RESOURCE)
          shouldDecodeTest(resource = CLEARED_RESOURCE, expected = PickerResult.Cleared)
          shouldEncodeTest(value = PickerResult.Cleared, resource = CLEARED_RESOURCE)
      }
  })
  ```

  `picker/picked.json`:
  ```json
  {
    "color": "зелёный"
  }
  ```
  `picker/cleared.json`:
  ```json
  {}
  ```

  `PickerInputSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.picker.api

  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.kotest.core.spec.style.BehaviorSpec

  class PickerInputSpec : BehaviorSpec({
      shouldReturnTest(expected = null, options = TestOptions(name = "вход без выбранного цвета")) {
          PickerInput().selected
      }
  })
  ```
- [x] 2. Минимальный код.

  `settings.gradle.kts` — перед `include(":sample:tabs")`:
  ```kotlin
  include(":sample:picker-api")
  ```

  `sample/picker-api/build.gradle.kts`:
  ```kotlin
  plugins {
      alias(libs.plugins.strata.sample.library)
      alias(libs.plugins.strata.serialization)
  }

  kotlin {
      sourceSets {
          commonMain.dependencies {
              // Контракт, вход и результат наследуют базы навигации: вызывающий видит их через api этого модуля.
              api(projects.strataNavigation)
          }
          getByName(/* name = */ "desktopTest").dependencies {
              implementation(libs.kotestkit.serialization)
              implementation(libs.kotlinx.serialization.json)
          }
      }
  }

  // Порог — замер: сериализатор sealed-родителя вызывает только Screens приложения (KT-TEST-7).
  standards {
      coverageMinBound = 71
  }
  ```

  `PickerContract.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.picker.api

  import io.github.nakulov.strata.navigation.contract.ResultScreenContract

  /**
   * Открытие экрана выбора цвета из другого модуля: маршрут — `internal` в `sample:picker`, реализацию даёт
   * `createPickerContract()`. Результат — [PickerResult] в `Router.onResult` открывшего экрана.
   */
  fun interface PickerContract : ResultScreenContract<PickerInput, PickerResult>
  ```

  `PickerInput.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.picker.api

  /** Вход выбора цвета: [selected] — текущий цвет вызывающего, `null` — не выбран. */
  data class PickerInput(
      val selected: String? = null,
  )
  ```

  `PickerResult.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.picker.api

  import io.github.nakulov.strata.navigation.NavigationResult
  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  // @Serializable у родителя: Screens регистрирует sealed-результат целиком (ResultType.registerIn).
  /** Результат выбора цвета экрану, который его открыл: цвет выбран или сброшен. */
  @Serializable
  sealed interface PickerResult : NavigationResult {

      @Serializable
      @SerialName("picker_picked")
      data class Picked(
          @SerialName("color")
          val color: String,
      ) : PickerResult

      @Serializable
      @SerialName("picker_cleared")
      data object Cleared : PickerResult
  }
  ```
- [x] 3. Запустить `./gradlew :sample:picker-api:desktopTest --tests '*PickerResultSpec*' --tests '*PickerInputSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:picker-api:check` — `BUILD SUCCESSFUL`. Падает `koverVerify` с замером N < 100 (сгенерированный сериализатор `sealed`-родителя) — порог = N с округлением вниз, комментарий «Порог — замер: сериализатор sealed-родителя вызывает только Screens приложения», ⚠️ в «Прогресс» и сообщить пользователю.
- [x] 5. Коммит — тест и код вместе: «Пример: api-модуль выбора цвета с контрактом»

### Задача 12: модуль `sample:picker`
- Изменить: `settings.gradle.kts` — `include(":sample:picker")`
- Создать: `sample/picker/build.gradle.kts`
- Создать: `sample/picker/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/PickerRoute.kt`, `PickerScreen.kt`, `PickerScreens.kt`, `CreatePickerContract.kt`
- Создать: `sample/picker/src/desktopTest/kotlin/io/github/nakulov/strata/sample/picker/PickerScreensSpec.kt`, `PickerScreensSpecData.kt`, `PickerHostTestRoute.kt`, `PickerHostTestScreen.kt`

- [x] 1. Тест: экран под выбором открывает его через контракт с текущим цветом и забирает результат.

  `PickerScreensSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.picker

  const val OPEN_PICKER_TEXT = "Открыть выбор"
  const val TAKE_RESULT_TEXT = "Забрать результат"
  const val SELECTED_COLOR = "красный"
  const val SELECTED_TITLE_TEXT = "Выбор цвета · сейчас: красный"
  const val PICK_GREEN_TEXT = "Выбрать: зелёный"
  const val CLEAR_TEXT = "Сбросить"
  const val PICKED_RESULT_TEXT = "Результат: Picked(color=зелёный)"
  const val CLEARED_RESULT_TEXT = "Результат: Cleared"
  ```

  `PickerHostTestRoute.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.picker

  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  // Маршрут экрана под выбором в UI-тесте: выбор отдаёт ему результат.
  @Serializable
  @SerialName("picker_test_host")
  internal data object PickerHostTestRoute : Route
  ```

  `PickerHostTestScreen.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.picker

  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.getValue
  import androidx.compose.runtime.mutableStateOf
  import androidx.compose.runtime.remember
  import androidx.compose.runtime.setValue
  import androidx.compose.ui.Modifier
  import io.github.nakulov.strata.navigation.NavigationResult
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.navigation.host.LocalNavigator
  import io.github.nakulov.strata.navigation.host.LocalResultReceiver
  import io.github.nakulov.strata.sample.picker.api.PickerContract
  import io.github.nakulov.strata.sample.picker.api.PickerInput

  private const val RESULT_PREFIX = "Результат: "

  // Фикстура UI-теста: экран под выбором — открывает его через контракт с текущим цветом и по клику показывает
  // забранный результат. Надписи — константы спеки: тест жмёт их же.
  @Composable
  internal fun PickerHostTestScreen() {
      val navigator = LocalNavigator.current
      val receiver = LocalResultReceiver.current
      val contract = remember { createPickerContract() }
      var result by remember { mutableStateOf<NavigationResult?>(value = null) }
      Column {
          BasicText(text = OPEN_PICKER_TEXT, modifier = Modifier.clickable { openPicker(navigator, contract) })
          BasicText(text = TAKE_RESULT_TEXT, modifier = Modifier.clickable { result = receiver.takeResult() })
          BasicText(text = RESULT_PREFIX + result)
      }
  }

  private fun openPicker(navigator: Navigator, contract: PickerContract) {
      navigator.execute(NavigationCommand.Push(route = contract.createRoute(PickerInput(selected = SELECTED_COLOR))))
  }
  ```

  `PickerScreensSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.picker

  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.onNodeWithText
  import androidx.compose.ui.test.performClick
  import androidx.compose.ui.test.runComposeUiTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.host.StrataNavHost
  import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.screen.screen
  import io.github.nakulov.strata.navigation.test.testNavigationHolder
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.mockk

  @OptIn(ExperimentalTestApi::class)
  class PickerScreensSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // Мок без заглушек: предупреждение держателя роняет тест.
      val logger = mockk<StrataNavigationLogger>()
      val holder = testNavigationHolder(
          Screens(createPickerScreens() + screen<PickerHostTestRoute> { _ -> PickerHostTestScreen() }),
          PickerHostTestRoute,
          logger,
      )

      given(name = "выбор открыт через контракт с текущим цветом") {
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder) }
                  onNodeWithText(OPEN_PICKER_TEXT).performClick()
                  waitForIdle()
                  then {
                      onNodeWithText(SELECTED_TITLE_TEXT).assertExists()
                  }
              }
          }
      }

      given(name = "выбран цвет") {
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder) }
                  onNodeWithText(OPEN_PICKER_TEXT).performClick()
                  onNodeWithText(PICK_GREEN_TEXT).performClick()
                  onNodeWithText(TAKE_RESULT_TEXT).performClick()
                  waitForIdle()
                  then {
                      onNodeWithText(PICKED_RESULT_TEXT).assertExists()
                  }
              }
          }
      }

      given(name = "цвет сброшен") {
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder) }
                  onNodeWithText(OPEN_PICKER_TEXT).performClick()
                  onNodeWithText(CLEAR_TEXT).performClick()
                  onNodeWithText(TAKE_RESULT_TEXT).performClick()
                  waitForIdle()
                  then {
                      onNodeWithText(CLEARED_RESULT_TEXT).assertExists()
                  }
              }
          }
      }
  })
  ```
- [x] 2. Минимальный код.

  `settings.gradle.kts` — перед `include(":sample:picker-api")` (задача 11):
  ```kotlin
  include(":sample:picker")
  ```

  `sample/picker/build.gradle.kts`:
  ```kotlin
  plugins {
      alias(libs.plugins.strata.sample.library)
      alias(libs.plugins.strata.serialization)
  }

  kotlin {
      sourceSets {
          commonMain.dependencies {
              // PickerContract — в сигнатуре createPickerContract, ScreenFactory — в createPickerScreens: приложению
              // нужен api выбора, а с ним и навигация.
              api(projects.sample.pickerApi)
              implementation(libs.compose.foundation)
          }
          // UI-тесты Compose — только на десктопе: Android host-тестам нужен Robolectric.
          getByName(/* name = */ "desktopTest").dependencies {
              implementation(projects.strataNavigationTest)
              implementation(libs.compose.ui.test)
              implementation(compose.desktop.currentOs)
          }
      }
  }

  // Порог — замер (KT-TEST-7): поднимается, не снижается.
  standards {
      coverageMinBound = 100
  }
  ```

  `PickerRoute.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.picker

  import io.github.nakulov.strata.navigation.ResultRoute
  import io.github.nakulov.strata.sample.picker.api.PickerResult
  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  // internal: вызывающий открывает экран через PickerContract и не зависит от полей маршрута. Имя — с префиксом
  // модуля: Screens приложения держит маршруты всех примеров.
  @Serializable
  @SerialName("color_picker")
  internal data class PickerRoute(
      @SerialName("selected")
      val selected: String? = null,
  ) : ResultRoute<PickerResult>
  ```

  `CreatePickerContract.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.picker

  import io.github.nakulov.strata.sample.picker.api.PickerContract

  /** Контракт выбора цвета: приложение передаёт его модулю, который открывает выбор. */
  fun createPickerContract(): PickerContract {
      return PickerContract { input -> PickerRoute(selected = input.selected) }
  }
  ```

  `PickerScreens.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.picker

  import io.github.nakulov.strata.navigation.screen.DialogPresentation
  import io.github.nakulov.strata.navigation.screen.ScreenFactory
  import io.github.nakulov.strata.navigation.screen.screen
  import io.github.nakulov.strata.sample.picker.api.PickerResult

  /**
   * Экраны выбора цвета для `Screens` приложения: выбор — диалог, открывается через `createPickerContract()`. Без
   * этих фабрик в `Screens` маршрут контракта — ошибка при первом открытии.
   */
  fun createPickerScreens(): Set<ScreenFactory<*>> {
      return setOf(
          screen<PickerRoute, PickerResult>(presentation = DialogPresentation()) { route ->
              PickerScreen(route.selected)
          },
      )
  }
  ```

  `PickerScreen.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.picker

  import androidx.compose.foundation.background
  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.layout.padding
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.graphics.Color
  import androidx.compose.ui.unit.dp
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.navigation.host.LocalNavigator
  import io.github.nakulov.strata.sample.picker.api.PickerResult

  private const val SCREEN_PADDING = 16
  private const val TITLE_PREFIX = "Выбор цвета · сейчас: "
  private const val NOTHING_SELECTED = "нет"
  private const val PICK_PREFIX = "Выбрать: "
  private const val CLEAR = "Сбросить"

  private val COLORS = listOf("красный", "зелёный")

  // Экран выбора цвета: закрывается результатом экрану под ним — выбранный цвет или сброс.
  @Composable
  internal fun PickerScreen(selected: String?) {
      val navigator = LocalNavigator.current
      Column(
          modifier = Modifier.background(Color.White)
              .padding(all = SCREEN_PADDING.dp),
      ) {
          BasicText(text = TITLE_PREFIX + (selected ?: NOTHING_SELECTED))
          COLORS.forEach { color ->
              BasicText(
                  text = PICK_PREFIX + color,
                  modifier = Modifier.clickable { close(navigator, PickerResult.Picked(color = color)) },
              )
          }
          BasicText(text = CLEAR, modifier = Modifier.clickable { close(navigator, PickerResult.Cleared) })
      }
  }

  private fun close(navigator: Navigator, result: PickerResult) {
      navigator.execute(NavigationCommand.Pop(result = result))
  }
  ```
- [x] 3. Запустить `./gradlew :sample:picker:desktopTest --tests '*PickerScreensSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:picker:check` — `BUILD SUCCESSFUL`. Падает `koverVerify` с замером N < 100 — как в задаче 11: порог = N, комментарий-причина, ⚠️ и сообщить пользователю.
- [x] 5. Коммит — тест и код вместе: «Пример: экран выбора цвета с internal маршрутом и контрактом»

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: экран выбора открывается только через контракт, маршрут `internal` (`PickerScreensSpec`)
- [x] Крайние случаи обработаны: вход без цвета (`PickerInputSpec`), сброс — `Cleared`, формат результата в сохранённом дереве (`PickerResultSpec`)

## PR 5: Пример экрана, открывающего чужой экран через контракт
**Объём:** модуль `sample:palette`; ≈ 19 файлов

### Задача 13: Router палитры
- Изменить: `settings.gradle.kts` — `include(":sample:palette")`
- Создать: `sample/palette/build.gradle.kts`
- Создать: `sample/palette/src/commonMain/kotlin/io/github/nakulov/strata/sample/palette/PaletteNavigation.kt`, `PaletteActions.kt`, `PaletteRouter.kt`
- Создать: `sample/palette/src/desktopTest/kotlin/io/github/nakulov/strata/sample/palette/PaletteRouterSpec.kt`, `PaletteRouterSpecData.kt`, `PaletteForeignResult.kt`

Образец `sample/wizard/.../WizardRouter.kt:12-15` нарушает KT-FUN-9 (`logger = logger` — имя повторяет переменную), пишем по банку: имя только у `navigationClass`, где оно объясняет аргумент.

- [x] 1. Тест: Router открывает выбор через контракт с текущим цветом, переводит результат выбора в действия, чужой — в лог.

  `PaletteRouterSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.palette

  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.test.FakeContractRoute
  import io.github.nakulov.strata.sample.picker.api.PickerInput

  const val PALETTE_RED = "красный"
  const val PALETTE_GREEN = "зелёный"
  const val PALETTE_UNHANDLED_MESSAGE = "PaletteRouter: результат не обработан — PaletteForeignResult"

  fun makeOpenPickerCommand(): NavigationCommand {
      return NavigationCommand.Push(route = FakeContractRoute(input = PickerInput(selected = PALETTE_RED)))
  }
  ```

  `PaletteForeignResult.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.palette

  import io.github.nakulov.strata.navigation.NavigationResult

  // Результат чужого экрана: Router палитры его не разбирает и пишет предупреждение.
  internal data object PaletteForeignResult : NavigationResult
  ```

  `PaletteRouterSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.palette

  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.test.FakeContractRoute
  import io.github.nakulov.strata.navigation.test.RecordingNavigator
  import io.github.nakulov.strata.sample.picker.api.PickerContract
  import io.github.nakulov.strata.sample.picker.api.PickerResult
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.shouldBe
  import io.mockk.confirmVerified
  import io.mockk.mockk
  import io.mockk.verifySequence

  class PaletteRouterSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val logger = mockk<StrataScreenLogger>(relaxUnitFun = true)
      val actions = mockk<PaletteActions>(relaxUnitFun = true)
      val navigator = RecordingNavigator()
      val router = PaletteRouter(
          navigator,
          logger,
          PickerContract { input -> FakeContractRoute(input) },
      )

      given(name = "открыт выбор с текущим цветом") {
          `when` {
              router.onNavigation(PaletteNavigation.OpenPicker(selected = PALETTE_RED))
              then {
                  navigator.commands shouldBe listOf(makeOpenPickerCommand())
              }
          }
      }

      given(name = "выбран цвет") {
          `when` {
              router.onResult(PickerResult.Picked(color = PALETTE_GREEN), actions)
              then {
                  verifySequence { actions.select(PALETTE_GREEN) }
              }
          }
      }

      given(name = "цвет сброшен") {
          `when` {
              router.onResult(PickerResult.Cleared, actions)
              then {
                  verifySequence { actions.clear() }
              }
          }
      }

      given(name = "результат чужого экрана") {
          `when` {
              router.onResult(PaletteForeignResult, actions)
              then {
                  verifySequence { logger.warn(message = PALETTE_UNHANDLED_MESSAGE) }
                  confirmVerified(actions)
              }
          }
      }
  })
  ```
- [x] 2. Минимальный код.

  `settings.gradle.kts` — перед `include(":sample:picker")`:
  ```kotlin
  include(":sample:palette")
  ```

  `sample/palette/build.gradle.kts`:
  ```kotlin
  plugins {
      alias(libs.plugins.strata.sample.library)
      alias(libs.plugins.strata.serialization)
  }

  kotlin {
      sourceSets {
          commonMain.dependencies {
              // ScreenFactory и Route — в API модуля: приложение кладёт фабрики в свой Screens; PickerContract — в
              // сигнатуре createPaletteScreens. Модуль выбора (sample:picker) палитре не виден — только его api.
              api(projects.strataNavigation)
              api(projects.sample.pickerApi)
              implementation(projects.strataCore)
              implementation(projects.strataScreen)
              implementation(libs.compose.foundation)
          }
          // UI-тесты Compose — только на десктопе: Android host-тестам нужен Robolectric.
          getByName(/* name = */ "desktopTest").dependencies {
              // Реализация выбора — только в UI-тесте: приложение собирает её с палитрой так же.
              implementation(projects.sample.picker)
              implementation(projects.strataNavigationTest)
              implementation(libs.kotlinx.coroutines.test)
              implementation(libs.compose.ui.test)
              implementation(compose.desktop.currentOs)
          }
      }
  }

  // Порог — замер (KT-TEST-7): поднимается, не снижается.
  standards {
      coverageMinBound = 100
  }
  ```

  `PaletteNavigation.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.palette

  import io.github.nakulov.strata.screen.news.NavigationNews

  internal sealed interface PaletteNavigation : NavigationNews {

      data class OpenPicker(
          val selected: String? = null,
      ) : PaletteNavigation
  }
  ```

  `PaletteActions.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.palette

  // Действия палитры: View открывает выбор, Router передаёт в них результат выбора.
  internal interface PaletteActions {

      fun openPicker()

      fun select(color: String)

      fun clear()
  }
  ```

  `PaletteRouter.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.palette

  import io.github.nakulov.strata.navigation.NavigationResult
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.sample.picker.api.PickerContract
  import io.github.nakulov.strata.sample.picker.api.PickerInput
  import io.github.nakulov.strata.sample.picker.api.PickerResult
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.Router

  // Router палитры: выбор цвета — экран другого модуля, открывается через контракт; его результат — в действия.
  internal class PaletteRouter(
      private val navigator: Navigator,
      logger: StrataScreenLogger,
      private val picker: PickerContract,
  ) : Router<PaletteNavigation, PaletteActions>(navigationClass = PaletteNavigation::class, logger) {

      override fun onNavigation(news: PaletteNavigation) {
          when (news) {
              is PaletteNavigation.OpenPicker -> openPicker(news.selected)
          }
      }

      override fun onResult(result: NavigationResult, actions: PaletteActions) {
          when (result) {
              is PickerResult.Picked -> actions.select(result.color)
              is PickerResult.Cleared -> actions.clear()
              else -> super.onResult(result, actions)
          }
      }

      private fun openPicker(selected: String?) {
          navigator.execute(NavigationCommand.Push(route = picker.createRoute(PickerInput(selected = selected))))
      }
  }
  ```
- [x] 3. Запустить `./gradlew :sample:palette:desktopTest --tests '*PaletteRouterSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:palette:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе: «Пример: Router палитры открывает выбор цвета через контракт»

### Задача 14: экран палитры
- Создать: `sample/palette/src/commonMain/kotlin/io/github/nakulov/strata/sample/palette/PaletteRoute.kt`, `PaletteState.kt`, `PaletteAction.kt`, `PaletteActor.kt`, `PaletteFeature.kt`, `PaletteViewModel.kt`, `PaletteView.kt`, `PaletteScreen.kt`, `PaletteScreens.kt`
- Создать: `sample/palette/src/desktopTest/kotlin/io/github/nakulov/strata/sample/palette/PaletteScreensSpec.kt`, `PaletteScreensSpecData.kt`

- [x] 1. Тест: выбор цвета в экране другого модуля возвращает цвет палитре; сброс; повторный выбор открывается с текущим цветом.

  `PaletteScreensSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.palette

  const val OPEN_PICKER_TEXT = "Выбрать цвет"
  const val PICK_GREEN_TEXT = "Выбрать: зелёный"
  const val CLEAR_TEXT = "Сбросить"
  const val GREEN_SELECTED_TEXT = "Выбран цвет: зелёный"
  const val NOTHING_SELECTED_TEXT = "Выбран цвет: нет"
  const val PICKER_GREEN_TITLE_TEXT = "Выбор цвета · сейчас: зелёный"
  ```

  `PaletteScreensSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.palette

  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.onNodeWithText
  import androidx.compose.ui.test.performClick
  import androidx.compose.ui.test.runComposeUiTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.host.StrataNavHost
  import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.test.testNavigationHolder
  import io.github.nakulov.strata.sample.picker.createPickerContract
  import io.github.nakulov.strata.sample.picker.createPickerScreens
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.mockk
  import kotlinx.coroutines.Dispatchers
  import kotlinx.coroutines.ExperimentalCoroutinesApi
  import kotlinx.coroutines.test.UnconfinedTestDispatcher
  import kotlinx.coroutines.test.resetMain
  import kotlinx.coroutines.test.setMain

  @OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
  class PaletteScreensSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // Main нужен StrataView палитры и viewModelScope; на десктопе его нет — подмена до теста, как в WizardScreensSpec.
      Dispatchers.setMain(UnconfinedTestDispatcher())
      afterSpec { Dispatchers.resetMain() }

      // Мок без заглушек: предупреждение держателя роняет тест.
      val logger = mockk<StrataNavigationLogger>()
      val holder = testNavigationHolder(
          Screens(createPaletteScreens(createPickerContract()) + createPickerScreens()),
          PaletteRoute,
          logger,
      )

      given(name = "цвет выбран в экране другого модуля") {
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder) }
                  onNodeWithText(OPEN_PICKER_TEXT).performClick()
                  onNodeWithText(PICK_GREEN_TEXT).performClick()
                  waitForIdle()
                  then {
                      onNodeWithText(GREEN_SELECTED_TEXT).assertExists()
                  }
              }
          }
      }

      given(name = "выбор открыт снова с текущим цветом") {
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder) }
                  onNodeWithText(OPEN_PICKER_TEXT).performClick()
                  onNodeWithText(PICK_GREEN_TEXT).performClick()
                  onNodeWithText(OPEN_PICKER_TEXT).performClick()
                  waitForIdle()
                  then {
                      onNodeWithText(PICKER_GREEN_TITLE_TEXT).assertExists()
                  }
              }
          }
      }

      given(name = "цвет сброшен") {
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder) }
                  onNodeWithText(OPEN_PICKER_TEXT).performClick()
                  onNodeWithText(PICK_GREEN_TEXT).performClick()
                  onNodeWithText(OPEN_PICKER_TEXT).performClick()
                  onNodeWithText(CLEAR_TEXT).performClick()
                  waitForIdle()
                  then {
                      onNodeWithText(NOTHING_SELECTED_TEXT).assertExists()
                  }
              }
          }
      }
  })
  ```
- [x] 2. Минимальный код.

  `PaletteRoute.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.palette

  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  /** Маршрут примера «между модулями»: палитра выбирает цвет в экране модуля `sample:picker` через контракт. */
  @Serializable
  @SerialName("palette")
  data object PaletteRoute : Route
  ```

  `PaletteState.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.palette

  // Выбранный цвет; null — не выбран. Не сохраняется: пример показывает связь модулей, сохранение — пример мастера.
  internal data class PaletteState(
      val color: String? = null,
  )
  ```

  `PaletteAction.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.palette

  import io.github.nakulov.strata.core.action.Action
  import io.github.nakulov.strata.core.action.Wish

  internal sealed interface PaletteAction : Action {

      data object OpenPicker : PaletteAction, Wish

      data class Select(
          val color: String,
      ) : PaletteAction,
          Wish

      data object Clear : PaletteAction, Wish
  }
  ```

  `PaletteActor.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.palette

  import io.github.nakulov.strata.core.actor.Actor
  import io.github.nakulov.strata.core.actor.Strategy
  import kotlinx.coroutines.flow.flowOf

  // Пример без загрузки: Effect — само действие.
  internal class PaletteActor : Actor<PaletteAction, PaletteState, PaletteAction>() {

      init {
          passThrough<PaletteAction.OpenPicker>()
          passThrough<PaletteAction.Select>()
          passThrough<PaletteAction.Clear>()
      }

      private inline fun <reified A : PaletteAction> passThrough() {
          on<A>(
              strategy = Strategy.Sequential,
              errorFunction = { _ -> null },
          ) { action, _ -> flowOf(action) }
      }
  }
  ```

  `PaletteFeature.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.palette

  import io.github.nakulov.strata.core.Feature
  import io.github.nakulov.strata.core.processor.Reaction

  // Фича палитры: выбранный цвет; открытие выбора — News в Router с текущим цветом.
  internal class PaletteFeature :
      Feature<PaletteAction, PaletteState, PaletteAction, PaletteNavigation>(
          initialState = PaletteState(),
          actor = PaletteActor(),
          reducer = { state, effect ->
              when (effect) {
                  is PaletteAction.Select -> state.copy(color = effect.color)
                  is PaletteAction.Clear -> state.copy(color = null)
                  is PaletteAction.OpenPicker -> state
              }
          },
          postProcessor = { state, effect ->
              when (effect) {
                  is PaletteAction.OpenPicker -> listOf(
                      Reaction.Out(news = PaletteNavigation.OpenPicker(selected = state.color)),
                  )

                  is PaletteAction.Select,
                  is PaletteAction.Clear,
                  -> emptyList()
              }
          },
      )
  ```

  `PaletteViewModel.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.palette

  import io.github.nakulov.strata.core.accept
  import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
  import io.github.nakulov.strata.screen.viewmodel.viewStateOf
  import kotlinx.coroutines.flow.StateFlow

  internal class PaletteViewModel(
      private val feature: PaletteFeature,
  ) : StrataViewModel<PaletteState, Nothing, PaletteActions, PaletteRouter>(
      features = listOf(feature),
      eventClass = Nothing::class,
  ),
      PaletteActions {

      override val viewState: StateFlow<PaletteState> = viewStateOf(feature) { state -> state }

      override val actions: PaletteActions
          get() = this

      override fun openPicker() {
          feature.accept(PaletteAction.OpenPicker)
      }

      override fun select(color: String) {
          feature.accept(PaletteAction.Select(color = color))
      }

      override fun clear() {
          feature.accept(PaletteAction.Clear)
      }
  }
  ```

  `PaletteView.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.palette

  import androidx.compose.foundation.background
  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.layout.padding
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.graphics.Color
  import androidx.compose.ui.unit.dp
  import io.github.nakulov.strata.screen.view.StrataView

  private const val SCREEN_PADDING = 16
  private const val COLOR_PREFIX = "Выбран цвет: "
  private const val NOTHING_SELECTED = "нет"
  private const val OPEN_PICKER = "Выбрать цвет"

  // Палитра: выбранный цвет и открытие выбора — экрана другого модуля.
  internal class PaletteView : StrataView<PaletteState, Nothing, PaletteActions>() {

      @Composable
      override fun Content(state: PaletteState, actions: PaletteActions) {
          Column(
              modifier = Modifier.background(Color.White)
                  .padding(all = SCREEN_PADDING.dp),
          ) {
              BasicText(text = COLOR_PREFIX + (state.color ?: NOTHING_SELECTED))
              BasicText(text = OPEN_PICKER, modifier = Modifier.clickable { actions.openPicker() })
          }
      }
  }
  ```

  `PaletteScreen.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.palette

  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.sample.picker.api.PickerContract
  import io.github.nakulov.strata.screen.host.StrataScreen
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.view.StrataView

  // Экран палитры: контракт выбора приходит параметром — модуль знает только api выбора.
  internal class PaletteScreen(
      private val picker: PickerContract,
  ) : StrataScreen<PaletteState, Nothing, PaletteActions, PaletteRouter, PaletteViewModel>(
      viewModelClass = PaletteViewModel::class,
  ) {

      override val view: StrataView<PaletteState, Nothing, PaletteActions> = PaletteView()

      override fun createViewModel(): PaletteViewModel {
          return PaletteViewModel(PaletteFeature())
      }

      override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): PaletteRouter {
          return PaletteRouter(
              navigator,
              logger,
              picker,
          )
      }
  }
  ```

  `PaletteScreens.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.palette

  import androidx.compose.runtime.remember
  import io.github.nakulov.strata.navigation.screen.ScreenFactory
  import io.github.nakulov.strata.navigation.screen.screen
  import io.github.nakulov.strata.sample.picker.api.PickerContract

  /**
   * Экраны примера «между модулями» для `Screens` приложения: пример открывается маршрутом [PaletteRoute], выбор
   * цвета — через [picker]; реализацию контракта и экраны выбора даёт приложение из `sample:picker`.
   */
  fun createPaletteScreens(picker: PickerContract): Set<ScreenFactory<*>> {
      return setOf(
          screen<PaletteRoute> { _ ->
              val paletteScreen = remember(picker) { PaletteScreen(picker) }
              paletteScreen.Content()
          },
      )
  }
  ```
- [x] 3. Запустить `./gradlew :sample:palette:desktopTest --tests '*PaletteScreensSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:palette:check`. Ожидаемо падает `koverVerify` с замером ≈ 97, как у `sample:wizard` на той же схеме: лямбду `errorFunction = { _ -> null }` в `PaletteActor` тест не вызывает. Порог — замер N с округлением вниз (KT-TEST-7), над `standards` комментарий: «Порог — замер (KT-TEST-7): errorFunction актора не вызывается — у примера нет ошибок; поднимается, не снижается». Повторный `./gradlew :sample:palette:check` — `BUILD SUCCESSFUL`. Замер ниже 95 — ⚠️ в «Прогресс» и сообщить пользователю: значит, непокрыт не только `errorFunction`.
- [x] 5. Коммит — тест и код вместе: «Пример: палитра выбирает цвет в экране другого модуля»

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `sample/palette/build.gradle.kts` в `commonMain` зависит от `sample:picker-api`, не от `sample:picker`; Router — с `FakeContractRoute` (`PaletteRouterSpec`), связка модулей — `PaletteScreensSpec`
- [x] Крайние случаи обработаны: сброс цвета, повторное открытие с текущим цветом, результат чужого экрана — в лог

## PR 6: Пункт «Пример: между модулями» в демо
**Объём:** демо десктопа и Android; ≈ 6 файлов

### Задача 15: пункт в демо десктопа
- Изменить: `sample/app-desktop/build.gradle.kts` — зависимости `sample:picker`, `sample:palette`
- Изменить: `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/navigation/DemoScreens.kt` — фабрики и пункт
- Изменить: `sample/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/app/desktop/DemoAppSpec.kt`, `DemoAppSpecData.kt`

`Dispatchers.setMain` в `DemoAppSpec` не нужен, в отличие от спек модулей: у `sample:app-desktop` в зависимостях `kotlinx-coroutines-swing` (`sample/app-desktop/build.gradle.kts`) — он даёт `Dispatchers.Main`, на нём уже работает случай «Пример: мастер» со `StrataScreen` оболочки.

- [x] 1. Тест: пункт «Пример: между модулями» — выбор цвета возвращает цвет палитре.

  `DemoAppSpecData.kt` — добавить:
  ```kotlin
  const val OPEN_MODULES_SAMPLE = "Пример: между модулями"
  const val OPEN_COLOR_PICKER = "Выбрать цвет"
  const val PICK_GREEN = "Выбрать: зелёный"
  const val GREEN_SELECTED = "Выбран цвет: зелёный"
  ```

  `DemoAppSpec.kt` — после `given(name = "пункт «Пример: мастер»")`:
  ```kotlin
      given(name = "пункт «Пример: между модулями»") {
          `when` {
              runComposeUiTest {
                  setContent { DemoApp() }
                  onNodeWithText(OPEN_MODULES_SAMPLE).performClick()
                  onNodeWithText(OPEN_COLOR_PICKER).performClick()
                  onNodeWithText(PICK_GREEN).performClick()
                  waitForIdle()
                  then {
                      onNodeWithText(GREEN_SELECTED).assertExists()
                  }
              }
          }
      }
  ```
- [x] 2. Запустить `./gradlew :sample:app-desktop:test --tests '*DemoAppSpec*'` — компилируется (константы в данных), падает случай «пункт «Пример: между модулями»»: `AssertionError … could not find any node that satisfies: (Text + EditableText contains 'Пример: между модулями'` — пункта ещё нет.
- [x] 3. Минимальный код.

  `sample/app-desktop/build.gradle.kts` — после `implementation(projects.sample.wizard)`:
  ```kotlin
      implementation(projects.sample.picker)
      implementation(projects.sample.palette)
  ```

  `DemoScreens.kt` — импорты:
  ```kotlin
  import io.github.nakulov.strata.sample.palette.PaletteRoute
  import io.github.nakulov.strata.sample.palette.createPaletteScreens
  import io.github.nakulov.strata.sample.picker.createPickerContract
  import io.github.nakulov.strata.sample.picker.createPickerScreens
  ```
  константа после `OPEN_WIZARD_SAMPLE`:
  ```kotlin
  private const val OPEN_MODULES_SAMPLE = "Пример: между модулями"
  ```
  `createDemoScreens`:
  ```kotlin
  fun createDemoScreens(): Screens {
      // Тип — явно: фабрики демо и примеров — одно множество ScreenFactory<*>.
      val demoScreens: Set<ScreenFactory<*>> = setOf(
          createHomeScreen(),
          createItemScreen(),
          createPickerScreen(),
      )
      // Контракт выбора приложение собирает само: палитра видит только api выбора.
      val moduleScreens = createPickerScreens() + createPaletteScreens(createPickerContract())
      return Screens(demoScreens + createTabsScreens() + createWizardScreens() + moduleScreens)
  }
  ```
  в `createHomeScreen` — пункт после `OPEN_WIZARD_SAMPLE`:
  ```kotlin
                  OPEN_MODULES_SAMPLE to NavigationCommand.Push(route = PaletteRoute),
  ```
- [x] 4. Запустить `./gradlew :sample:app-desktop:test --tests '*DemoAppSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :sample:app-desktop:check` — `BUILD SUCCESSFUL` (порог 100)
- [x] 6. Коммит — тест и код вместе: «Демо десктопа: пункт «Пример: между модулями»»

### Задача 16: пункт в демо Android
- Изменить: `sample/app-android/build.gradle.kts` — зависимости `sample:picker`, `sample:palette`
- Изменить: `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/navigation/DemoScreens.kt` — фабрики и пункт

Тест: не применим — у демо Android нет тестов (`sample/app-android/src` — только `main`); тот же сценарий — UI-тест десктопа (задача 15), на устройстве — «После завершения».
- [x] 1. Код.

  `sample/app-android/build.gradle.kts` — после `implementation(projects.sample.wizard)`:
  ```kotlin
      implementation(projects.sample.picker)
      implementation(projects.sample.palette)
  ```

  `DemoScreens.kt` — импорты, как в задаче 15; константа после `OPEN_WIZARD_SAMPLE`:
  ```kotlin
  private const val OPEN_MODULES_SAMPLE = "Пример: между модулями"
  ```
  `createDemoScreens`:
  ```kotlin
  fun createDemoScreens(): Screens {
      // Тип — явно: фабрики демо и примеров — одно множество ScreenFactory<*>.
      val demoScreens: Set<ScreenFactory<*>> = setOf(
          createHomeScreen(),
          createItemScreen(),
          createPickerScreen(),
          createCounterScreen(),
      )
      // Контракт выбора приложение собирает само: палитра видит только api выбора.
      val moduleScreens = createPickerScreens() + createPaletteScreens(createPickerContract())
      return Screens(demoScreens + createTabsScreens() + createWizardScreens() + moduleScreens)
  }
  ```
  в `createHomeScreen` — пункт после `OPEN_WIZARD_SAMPLE`:
  ```kotlin
                  OPEN_MODULES_SAMPLE to NavigationCommand.Push(route = PaletteRoute),
  ```
- [x] 2. Запустить `./gradlew :sample:app-android:check` — `BUILD SUCCESSFUL`
- [x] 3. Коммит: «Демо Android: пункт «Пример: между модулями»»

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: пункт в демо десктопа (`DemoAppSpec`) и Android (сборка)
- [x] Крайние случаи обработаны: маршруты примеров не пересекаются по `@SerialName` (`color_picker`, `palette` — `Screens` приложения создаётся в `DemoAppSpec` без ошибки повтора)
- [x] Последний блок: критерии цели из «Обзора» — по пунктам:
  - [x] экран из другого модуля открывается через контракт, route `internal` (`PickerRoute.kt`), `sample:palette` зависит только от `sample:picker-api`
  - [x] несовпадение типа результата контракта и route не компилируется (сигнатуры `ResultScreenContract`, `screen<R, O>`); `git grep -n "result = ResultType" -- '*.kt'` — пусто
  - [x] Router вызывающего тестируется с `FakeContractRoute` (`PaletteRouterSpec`)
  - [x] пункт «Пример: между модулями» в демо Android и десктопа; UI-тест десктопа (`DemoAppSpec`)
  - [x] `./gradlew build` — `BUILD SUCCESSFUL`

## Открыто
- нет

## После завершения
- Ручная проверка, десктоп: `./gradlew :sample:app-desktop:run` → «Пример: между модулями» → «Выбрать цвет» → диалог «Выбор цвета · сейчас: нет» → «Выбрать: зелёный» → «Выбран цвет: зелёный»; снова «Выбрать цвет» → «сейчас: зелёный» → «Сбросить» → «Выбран цвет: нет».
- Ручная проверка, Android: тот же сценарий; затем «Не сохранять действия» в настройках разработчика, открыть выбор, свернуть и вернуться — диалог выбора на месте (маршрут `PickerRoute` пережил пересоздание), выбор цвета доходит до палитры.
