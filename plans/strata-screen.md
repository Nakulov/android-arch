# Слой экрана strata-screen

**Цель:** модуль `strata-screen` — база ViewModel, View и экрана на MVI Strata: фичи, связка News, жизненный цикл с причиной, сохранение фич — и тестовый артефакт `strata-screen-test`.
**Архитектура:** `StrataViewModel` не знает Compose и записи стека: подключение, видимость и события ей передаёт хост экрана через служебные вызовы `@StrataScreenHostApi` — `StrataScreen` (композиция, lifecycle, `LocalNavigator`, `LocalResultReceiver`), позже `strata-activity` (#35) и сценарий `strata-screen-test`. Скрытие при работающем хосте навигации (`LocalNavHostLifecycleOwner` из `StrataNavHost`) — переход, `Navigation`; причину остановки хоста даёт платформенная абстракция `HideReasonSource`: Android — смена конфигурации и свой счёт запущенных Activity, десктоп — окно. Фичи сохраняются в `SavedStateHandle` записи по ключу «класс + номер».
**Стек:** Kotlin Multiplatform (Android, десктоп), Compose Multiplatform 1.13, lifecycle KMP 2.11 (ViewModel, SavedStateHandle, runtime-compose), savedstate 1.4 (kotlinx.serialization), androidx.startup 1.1.1, Kotest + KotestKit, mockk, kotlinx-coroutines-test.

---

## Ограничения
- Не трогать: `strata-core` — нужное API есть (`Feature.kt:64–87`: `start`, `saveState`, `restoreState`); правка — только по необходимости, с пометкой в плане (решение пользователя, этап 2).
- `strata-navigation` — только сигнал результата (блок 1): `NavigationResultReceiver`, `NavigationHolder.createResultReceiver`, README, дампы API (`groom-4.md:26`); и lifecycle владельца хоста (задача 14, решение пользователя 2026-12-14): `LocalNavHostLifecycleOwner`, `StrataNavHost`, `build.gradle.kts`, README, дампы API.
- Файлы — по пакетам, не плоско, и в коде, и в тестах (жёсткое, решение пользователя; для тестов — ревью плана, 2026-12-13): код — `viewmodel`, `saving`, `news`, `log`, `visibility`, `view`, `host`; фикстуры — `fixture/<зона>`; данные спеки — `<Имя>SpecData.kt` рядом со спекой.
- Порог покрытия — замер в каждом блоке, не снижается (KT-TEST-7); бейзлайн detekt не пополняется.
- Системные вызовы (`Log`, `System.err`) — только за обёртками; в тестах — мок обёртки.
- Примеры в README и KDoc — нейтральные (`Search`, `Counter`), без предметки jisho.
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: `StrataViewModel` (фичи, `viewStateOf`, связка News, `onCreate` / `onVisible(reason)` / `onHidden(reason)`, сохранение фич), `Router`, маркеры `NavigationNews` / `ViewNews`, `StrataView`, `StrataScreen`, лог экрана `LocalStrataScreenLogger`, `strata-screen-test`, сигнал результата в `strata-navigation`, демо в sample-android.
- Какую проблему решает: экран не пишет подписку на состояние, связку News с навигацией и View, обработку жизненного цикла; `onCreate` — один раз за жизнь ViewModel, а не при каждом входе в композицию.
- Как встраивается: экран регистрируется в `Screens` обычной фабрикой `screen<R> { _ -> … }`; `StrataScreen` берёт `LocalNavigator`, `LocalResultReceiver`, ViewModel и `SavedStateHandle` записи из `StrataNavHost`.
- Критерии цели:
  - экран на `StrataScreen` + `StrataViewModel` + `StrataView` в sample-android переживает поворот, уход в фон, диалог с результатом и убийство процесса;
  - `./gradlew check` зелёный;
  - сценарии ViewModel покрываются через `strata-screen-test`;
  - причины видимости — по правилам `groom-4.md:15` с правкой варианта А (свой счёт Activity).

## Контекст
- Задействованные файлы:
  - `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/Feature.kt:64–87` — запуск, сохранение, восстановление до старта;
  - `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/Saver.kt` — `serializer` модели;
  - `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/holder/NavigationResultReceiver.kt:9–11` — только `takeResult()`;
  - `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/holder/NavigationHolder.kt:68–85` — приёмник и забор результата;
  - `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/HostEntryFactory.kt:26` — `LocalNavigator`, `LocalResultReceiver` записи;
  - `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/StrataNavHost.kt:36–42` — `ViewModelStore` и `SavedStateHandle` на запись;
  - `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/command/NavigationCommand.kt:14–22` — `Push(route)`, `Pop(result)`;
  - `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/ScreenBuilder.kt:11` — `screen<R>(presentation, result) { route -> }`;
  - `strata-navigation-test/src/commonMain/kotlin/io/github/nakulov/strata/navigation/test/TestNavigationHolder.kt:15`, `RecordingNavigator.kt:11` — держатель и навигатор для тестов;
  - `strata-navigation/build.gradle.kts` — Compose runtime отдаётся `api`, UI-тесты — только `desktopTest`, порог «поднимается каждым блоком».
- Паттерны: тестовый артефакт с функцией-сценарием (`strata-core-test/.../FeatureTest.kt`); opt-in служебного API (`StrataTestApi`, `StrataNavigationTestApi`); обёртки лога (`AndroidLogger`, `StderrLogger` навигации). Образец `strata-navigation` держит данные спек логов в `private const` файла спеки — нарушает KT-TEST-2, пишем по банку (`<Имя>SpecData.kt`).
- `SavedStateHandle` в тестах — только `desktopTest`: на Android `SavedState` — `Bundle`, host-тестам нужен Robolectric.
- Зависимости (проверено по jar в кеше Gradle 2026-12-13): `collectAsStateWithLifecycle` есть в KMP `lifecycle-runtime-compose` 2.11.0 (desktop); `SavedStateHandle` desktop — `setSavedStateProvider`, `savedStateProvider`, `createHandle`, `keys`; savedstate 1.4.0 — `encodeToSavedState(serializer, value)`, `decodeFromSavedState(deserializer, state)`; `viewModel(modelClass, owner, key, factory, extras)`; `lifecycle-process` 2.11.0 тянет `startup-runtime` 1.1.1.

## Структура файлов
Корень пакета `io.github.nakulov.strata.screen` — `strata-screen/src/<набор>/kotlin/io/github/nakulov/strata/screen/` (ниже — `…/screen/`).

Сигнал результата (`strata-navigation`):
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/holder/NavigationResultReceiver.kt:9` — `fun interface` → `interface` с `hasPendingResult: Flow<Boolean>`
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/holder/NavigationHolder.kt:68` — приёмник с сигналом
- Изменить: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/holder/NavigationHolderSpec.kt` — случай сигнала
- Изменить: `strata-navigation/README.md:87` — раздел «Результат»
- Изменить: `strata-navigation/api/android/strata-navigation.api`, `api/desktop/strata-navigation.api` — дамп API

Lifecycle владельца хоста (`strata-navigation`):
- Создать: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/LocalNavHostLifecycleOwner.kt` — lifecycle владельца `StrataNavHost` для записей
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/StrataNavHost.kt:43` — отдаёт `LocalNavHostLifecycleOwner` записям
- Изменить: `strata-navigation/build.gradle.kts:16` — `api(libs.lifecycle.runtime.compose)`
- Изменить: `strata-navigation/README.md:64` — абзац о lifecycle владельца хоста
- Изменить: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/StrataNavHostSpec.kt`, `StrataNavHostSpecData.kt`, `HostEvents.kt` — случай lifecycle хоста
- Создать: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/HostLifecycleScreen.kt` — экран теста: какой lifecycle хоста видит запись
- Изменить: `strata-navigation/api/android/strata-navigation.api`, `api/desktop/strata-navigation.api` — дамп API

Сборка:
- Изменить: `settings.gradle.kts:68` — модули `strata-screen`, `strata-screen-test`
- Изменить: `gradle/libs.versions.toml` — `androidx-startup-runtime`, `lifecycle-runtime-compose`
- Создать: `strata-screen/build.gradle.kts` — модуль
- Создать: `strata-screen/api/android/strata-screen.api`, `strata-screen/api/desktop/strata-screen.api` — дамп API

Отвечает за ViewModel (`viewmodel`):
- Создать: `…/screen/viewmodel/StrataViewModel.kt` — база ViewModel; вход хоста: `connect(handle, router, logger)`, `dispatchVisible()`, `dispatchHidden(reason)`, `events`; `actions` — действия экрана (тип `ACTIONS`), объявляет ViewModel
- Создать: `…/screen/viewmodel/StrataScreenHostApi.kt` — opt-in служебных вызовов хоста экрана
- Создать: `…/screen/viewmodel/VisibilityReason.kt` — причина видимости
- Создать: `…/screen/viewmodel/ViewStateOf.kt` — `viewStateOf` на 1–8 фич
- Создать: `…/screen/viewmodel/StateSource.kt` — типизированное сочетание состояний фич; вход: `StateSource(feature)`, `map`, `combineWith`

Отвечает за сохранение фич (`saving`):
- Создать: `…/screen/saving/FeatureStorage.kt` — ключи, восстановление, провайдеры `SavedStateHandle`; вход: `restore(features)`, `register(features)`

Отвечает за News (`news`):
- Создать: `…/screen/news/NavigationNews.kt`, `ViewNews.kt` — маркеры
- Создать: `…/screen/news/Router.kt` — навигация экрана; вход: `dispatch(news)`, `onResult(result, actions)`

Отвечает за лог (`log`):
- Создать: `…/screen/log/StrataScreenLogger.kt` — интерфейс лога
- Создать: `…/screen/log/LocalStrataScreenLogger.kt` — лог экранов, задаёт приложение
- Создать: `…/screen/log/PlatformLogger.kt` (common, `expect`), `androidMain/…/log/PlatformLogger.android.kt`, `androidMain/…/log/AndroidLogger.kt`, `desktopMain/…/log/PlatformLogger.desktop.kt`, `desktopMain/…/log/StderrLogger.kt` — лог платформы за обёрткой

Отвечает за видимость (`visibility`):
- Создать: `…/screen/visibility/VisibilityTracker.kt` — «в композиции и lifecycle ≥ STARTED» → переходы; остановка при работающем хосте — `Navigation`
- Создать: `…/screen/visibility/HideReasonSource.kt` — причина остановки хоста на платформе
- Создать: `…/screen/visibility/VisibilityEffect.kt` — композиция + lifecycle записи и хоста (`LocalNavHostLifecycleOwner`) → трекер
- Создать: `…/screen/visibility/RememberHideReasonSource.kt` (`expect`), `androidMain/…/visibility/RememberHideReasonSource.android.kt`, `desktopMain/…/visibility/RememberHideReasonSource.desktop.kt`
- Создать: `androidMain/…/visibility/ActivityHideReasonSource.kt` — причина на Android
- Создать: `androidMain/…/visibility/StartedActivities.kt` — счёт запущенных Activity
- Создать: `androidMain/…/visibility/StartedActivitiesInitializer.kt` — регистрация счёта при запуске процесса
- Создать: `strata-screen/src/androidMain/AndroidManifest.xml` — `Initializer` в `androidx.startup`
- Создать: `desktopMain/…/visibility/WindowHideReasonSource.kt` — причина на десктопе

Отвечает за View (`view`) и экран (`host`):
- Создать: `…/screen/view/StrataView.kt` — каркас View
- Создать: `…/screen/host/StrataScreen.kt` — база экрана
- Создать: `…/screen/host/SavedStateHolder.kt` — `SavedStateHandle` записи
- Создать: `…/screen/host/ResultEffect.kt` — забор результата, пока экран виден

Фикстуры `strata-screen` (`commonTest`, пакет `…/screen/fixture/<зона>/`):
- `fixture/feature/`: `ScreenTestAction.kt`, `ScreenTestActor.kt`, `ScreenTestFeature.kt`, `ScreenTestSaved.kt`, `ScreenTestSaver.kt`, `ScreenTestNews.kt`, `ScreenTestNavigation.kt` — тестовая фича
- `fixture/viewmodel/`: `ScreenTestEvents.kt`, `ScreenTestActions.kt`, `TestViewModel.kt` — тестовая ViewModel
- `fixture/news/`: `TestRouter.kt`, `ScreenTestResult.kt` — тестовый Router и результат
- `fixture/view/`: `TestView.kt`, `TestViewTexts.kt`, `ScreenTestRoute.kt`, `TestScreen.kt` — тестовые View, экран, маршруты

Спеки `strata-screen` (рядом с проверяемым пакетом; `commonTest` — без `SavedState` и Compose, `desktopTest` — с ними, `androidHostTest` — Android-обёртки):
- `commonTest/…/screen/news/RouterSpec.kt`, `RouterSpecData.kt`; `commonTest/…/screen/visibility/VisibilityTrackerSpec.kt`
- `desktopTest/…/screen/saving/FeatureStorageSpec.kt`, `FeatureStorageSpecData.kt`
- `desktopTest/…/screen/viewmodel/StrataViewModelSpec.kt`, `StrataViewModelSpecData.kt`, `ViewStateOfSpec.kt`, `ViewStateOfSpecData.kt`, `ArityViewModel.kt`
- `desktopTest/…/screen/log/StderrLoggerSpec.kt`, `StderrLoggerSpecData.kt`, `PlatformLoggerSpec.kt`, `LocalStrataScreenLoggerSpec.kt`, `LocalStrataScreenLoggerSpecData.kt`, `LoggerName.kt`
- `desktopTest/…/screen/visibility/WindowHideReasonSourceSpec.kt`, `VisibilityEffectSpec.kt`, `VisibilityHost.kt`
- `desktopTest/…/screen/view/StrataViewSpec.kt`, `StrataViewSpecData.kt`
- `desktopTest/…/screen/host/StrataScreenSpec.kt`, `StrataScreenSpecData.kt`, `TestHost.kt`
- `androidHostTest/…/screen/log/AndroidLoggerSpec.kt`, `AndroidLoggerSpecData.kt`, `PlatformLoggerSpec.kt`
- `androidHostTest/…/screen/visibility/ActivityHideReasonSourceSpec.kt`, `StartedActivitiesSpec.kt`, `StartedActivitiesInitializerSpec.kt`

Тестовый артефакт `strata-screen-test` (пакет `io.github.nakulov.strata.screen.test`):
- Создать: `strata-screen-test/build.gradle.kts`, `api/android/strata-screen-test.api`, `api/desktop/strata-screen-test.api`
- Создать: `strata-screen-test/src/commonMain/kotlin/io/github/nakulov/strata/screen/test/RunScreenTest.kt` — сценарий ViewModel; вход: `runScreenTest(router, logger, viewModelSupplier) { … }`
- Создать: `strata-screen-test/src/commonMain/kotlin/io/github/nakulov/strata/screen/test/ScreenTestScope.kt` — шаги сценария
- Создать: `strata-screen-test/src/commonMain/kotlin/io/github/nakulov/strata/screen/test/ScreenSnapshot.kt` — что видит View в конце сценария
- Создать: `strata-screen-test/src/desktopTest/kotlin/io/github/nakulov/strata/screen/test/ScreenTestSpec.kt`, `ScreenTestSpecData.kt`
- Создать: `strata-screen-test/src/desktopTest/kotlin/io/github/nakulov/strata/screen/test/fixture/feature/`: `SampleAction.kt`, `SampleActor.kt`, `SampleFeature.kt`, `SampleNews.kt`, `SampleNavigation.kt`, `SampleSaved.kt`, `SampleSaver.kt`
- Создать: `strata-screen-test/src/desktopTest/kotlin/io/github/nakulov/strata/screen/test/fixture/viewmodel/`: `SampleEvents.kt`, `SampleViewModel.kt`, `SampleRouter.kt`

Документация и демо:
- Создать: `strata-screen/README.md` — модуль и соглашения
- Изменить: `sample/app-android/build.gradle.kts` — зависимость `strata-screen`
- Изменить: `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/DemoRoute.kt`, `DemoResult.kt`, `DemoScreens.kt` — экран-счётчик
- Создать: `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/counter/`: `CounterState.kt`, `CounterAction.kt`, `CounterActor.kt`, `CounterReducer.kt`, `CounterFeature.kt`, `CounterNews.kt`, `CounterNavigation.kt`, `CounterSaved.kt`, `CounterSaver.kt`, `CounterActions.kt`, `CounterViewModel.kt`, `CounterView.kt`, `CounterRouter.kt`, `CounterScreen.kt`

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — `groom-4.md`, пункты 1–7 и дополнение 2026-12-13.
- Подход и архитектура: ViewModel получает всё внешнее через служебные вызовы хоста — `connect` (хранилище, Router, лог), `dispatchVisible` / `dispatchHidden`, `events` (`groom-4.md:9`); `StrataScreen` — единственный Compose-клей; `strata-activity` (#35) подключит ту же ViewModel своим источником.
- Решения:
  - **Причина `AppForeground` на Android — свой счёт запущенных Activity** (`ActivityLifecycleCallbacks`, регистрация через `androidx.startup`), а не `ProcessLifecycleOwner` — изменено при плане (решение пользователя 2026-12-13, вариант А): `ProcessLifecycleOwner` шлёт `ON_STOP` процесса с задержкой 700 мс, и на «Домой» экран получил бы `Navigation`. `lifecycle-process` не подключается.
  - **На `ON_STOP` экрана своя Activity ещё в счёте** (`ON_STOP` lifecycle приходит до `onActivityStopped`) — проверяется «запущена ли другая Activity, кроме этой» (`hasStartedExcept`).
  - **`onVisible(reason)` — причина предыдущего скрытия**, ViewModel помнит её и после поворота; первый показ — `Navigation` (уточнение при плане, 2026-12-13).
  - **Служебные вызовы — `@StrataScreenHostApi`**, а не `@StrataScreenTestApi` (`groom-4.md`, пункт 6/7) — изменено при плане (ревью, В8, решение пользователя 2026-12-13): `connect`, видимость и `events` вызывает любой хост экрана — `StrataScreen`, `strata-activity` (#35), `strata-screen-test`; маркер «только для тестов» вводил бы #35 в заблуждение. Код экрана их не вызывает.
  - **`StrataScreen<STATE, EVENT, ACTIONS, ROUTER, VM>(viewModelClass)`** вместо `StrataScreen<VIEW, VM, ROUTER>` (`groom-1.md:43`) — изменено при плане: Kotlin не выводит аргументы типа из `VIEW`, без них связка View ↔ ViewModel ↔ Router — через приведения; `viewModelClass` — ключ ViewModel в хранилище записи (`viewModel(modelClass, factory)` не берёт `reified` в абстрактном классе).
  - **`Router` — абстрактный класс `Router<NAV, ACTIONS>(navigationClass, logger)`**, а не `interface Router<NAV, ACTIONS>` (`groom-4.md:10`) — изменено при плане (ревью, В7): `navigationClass` проверяет тип News навигации без слепого `as` (`dispatch`), `onResult` по умолчанию пишет предупреждение в лог — состояние и поведение по умолчанию, интерфейс их не держит.
  - **Router — фабрика `createRouter(navigator, logger)`**, а не свойство `router`: `Navigator` записи и лог есть только в композиции; Router получает лог конструктором (`groom-4.md:28` — «Router получает тот же лог»).
  - **Router не отключается**, а заменяется при каждом подключении: между поворотом и новым подключением News не теряются; Router держит только `Navigator` (держатель живёт в ViewModel Activity) — README: Router не хранит Activity.
  - **`StrataViewModel(features, eventClass)`** — тип событий View проверяется `eventClass.safeCast` без слепого `as` (как Router — `navigationClass`); без событий — `Nothing::class` (уточнение при плане).
  - **`StrataViewModel<STATE, EVENT, ACTIONS, ROUTER>` с `abstract val actions: ACTIONS`** — тип действий экрана объявляет ViewModel, а не `StrataScreen` второй границей `VM : ACTIONS` — изменено при реализации задачи 15 (решение пользователя 2026-12-14): Kotlin не допускает у параметра типа вторую границу, если первая — параметр типа (`BOUNDS_NOT_ALLOWED_IF_BOUNDED_BY_TYPE_PARAMETER`). `ROUTER : Router<*, ACTIONS>` связывает Router с действиями в самой ViewModel; `StrataScreen` передаёт `viewModel.actions` во View и в `Router.onResult` без приведений и лямбд. ViewModel обычно реализует действия сама — `override val actions get() = this`.
  - **Переход отличается от остановки хоста по lifecycle хоста** (`LocalNavHostLifecycleOwner` из `StrataNavHost`), а не порядком «уход из композиции раньше `ON_STOP`» — изменено при реализации задачи 15 (решение пользователя 2026-12-14, ➕ задача 14): Nav3 останавливает запись раньше её ухода из композиции («Технические детали», «Видимость»), и по прежнему правилу переход давал `AppForeground`. Правило «навигация или хост» общее, в `VisibilityTracker`; платформенные источники отвечают только «почему остановился хост» и не меняются; lifecycle владельца отдаёт `strata-navigation`: она сама подменяет `LocalLifecycleOwner` записей.
  - **В тестах ViewModel фичи настоящие**, с подменёнными зависимостями (репозиторий — мок), а не фейки `strata-core-test` (`groom-4.md`, пункт 7/7) — изменено при плане (ревью, В7): ViewModel запускает и сохраняет фичи — это API `Feature` (`start`, `saveState`, `restoreState`), а фейк — `FeatureHandle`; README модуля говорит это явно.
  - **`strata-screen-test` — `runScreenTest(router, logger, viewModelSupplier) { … }` со снимком `ScreenSnapshot`** вместо `viewModel.test(fakeRouter) { … }` (`groom-4.md`, пункт 6/7) — изменено при плане (ревью, К1 и М4, решение пользователя 2026-12-13): ViewModel с `viewStateOf` запускает сбор в `viewModelScope` уже в конструкторе — она должна создаваться после подмены `Dispatchers.Main`, поэтому сценарий получает фабрику; снимок в конце сценария даёт проверки в `then`. `saveAndRecreate()` создаёт следующую ViewModel той же фабрикой.
  - **`SavedStateHandle` — отдельная служебная ViewModel записи** (`SavedStateHolder`): ViewModel экрана создаёт пользователь, `createSavedStateHandle()` вызывается только внутри фабрики ViewModel.
  - **Модель фичи кодируется провайдером `setSavedStateProvider`** — в момент сохранения хранилища, а не при каждом изменении состояния.
  - **`viewStateOf` на 1–8 фич — через `StateSource`**: сочетания по две и по три (`combineWith`), типизировано, без `@Suppress("UNCHECKED_CAST")`; текущее значение даёт начальное состояние View без ожидания первого элемента.
  - **Проверки KMP из пункта 6/7** закрыты сверкой jar (`collectAsStateWithLifecycle`, `SavedStateHandle`, `encodeToSavedState`) и тестом ключа (`FeatureStorageSpec`: `qualifiedName` без `kotlin-reflect` на JVM); сворачивание окна десктопа — в «Открыто».
  - **Порог покрытия — замер в каждом блоке** (ревью, решение пользователя 2026-12-13; как `strata-navigation/build.gradle.kts`: «поднимается каждым блоком»): последний шаг блока — `koverLog`, порог — замер с округлением вниз, не ниже прежнего.
  - **UI-тесты экрана снимают его из композиции сами** (`TestHost`, `VisibilityHost` с `isShown`): уход экрана — часть проверяемой последовательности, а не побочный эффект закрытия теста (ревью, В1).
  - **9 блоков PR** вместо 7 (решения пользователя 2026-12-13 после ревью): лог экрана — свой блок (В3), `viewStateOf` — свой блок, чтобы блок ViewModel не вышел за ~20 файлов после раскладки тестов по пакетам.
- Как вписывается в систему: `strata-screen` зависит от `strata-core` и `strata-navigation`; навигация MVI не знает; `strata-screen-test` зависит от `strata-screen` и `strata-navigation-test`.
- Обратная совместимость: не нужна — `NavigationResultReceiver` из `fun interface` становится `interface` (библиотека не выпущена, SAM-реализаций вне `NavigationHolder` нет — `grep NavigationResultReceiver`).
- Запасной: сигнал результата — `LaunchedEffect` с опросом `takeResult()` по `holder.state` в `strata-screen` — переходим, если `Flow` в интерфейсе приёмника не проходит ревью API навигации.
- Отклонено:
  - `ProcessLifecycleOwner` для `AppForeground` — задержка 700 мс даёт `Navigation` на «Домой»;
  - ожидание `ON_STOP` процесса до решения о причине — `onHidden` опаздывает на ~0,7 с, зависит от чужой константы;
  - `@Suppress("UNCHECKED_CAST")` в `viewStateOf` через `combine(List)` — подавление там, где типы выражаются;
  - `SavedStateHandle` в фабрике ViewModel через отдельный `attachStorage` — второй служебный вызов в API ViewModel;
  - `viewModel.test(…)` с готовой ViewModel и описанием «`setMain` до создания» в KDoc — ошибка остаётся возможной (ревью, К1);
  - отдельный маркер `@StrataScreenTestApi` рядом с `@StrataScreenHostApi` — тестовому артефакту нужны те же вызовы, что и хосту;
  - `VM : ACTIONS` второй границей `StrataScreen` — не компилируется (`BOUNDS_NOT_ALLOWED_IF_BOUNDED_BY_TYPE_PARAMETER`); лямбда `actionsOf: (VM) -> ACTIONS` и приведение `viewModel as ACTIONS` — связь, которую тип должен держать сам;
  - каждый источник сам проверяет хост — Android: lifecycle Activity, десктоп: `LocalAwtWindow` свёрнуто или не показано (запасной из «Открыто»; В2, 2026-12-14) — правило «навигация или хост» дублируется по платформам; `LocalAwtWindow` — `@ExperimentalComposeUiApi`, в тестах `null`, сворачивание не проверить; lifecycle окна CMP уже даёт то же (`ComposeContainer.desktop.kt:577–585`);
  - отложить решение о причине до ухода из композиции или следующего кадра (В3, 2026-12-14) — опора на порядок внутри Compose; при `back()` запись в композиции всю анимацию выхода, `onHidden` опоздал бы на её длину.

## Технические детали
- Ключ фичи в `SavedStateHandle`: `strata.feature.<qualifiedName>#<номер среди фич этого класса>`, например `strata.feature.io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature#0`.
- Порядок первого подключения: `FeatureStorage.restore` → `Feature.start(viewModelScope)` + сбор `news` → `FeatureStorage.register` → `onCreate()`.
- Разводка News: `NavigationNews` → `Router.dispatch` (тип — `navigationClass`, иначе `IllegalStateException`), `ViewNews` → `Channel(UNLIMITED)` событий View (тип — `eventClass`, иначе `IllegalStateException`), прочее → `onNews(news)` (по умолчанию — предупреждение в лог).
- Видимость: виден = в композиции и lifecycle записи ≥ STARTED. Скрытие: `ON_STOP` записи при lifecycle хоста ≥ STARTED → `Navigation`; `ON_STOP` при остановленном хосте → `getStopReason()`; уход из композиции → `getLeaveReason()`. Lifecycle хоста — `LocalNavHostLifecycleOwner` (владелец `StrataNavHost`: Activity, окно); вне `StrataNavHost` — lifecycle самого экрана.
  - Порядок Nav3 (`navigation3-ui` 1.2.0, `lifecycle-runtime-compose` 2.11.0; эксперимент на десктопе 2026-12-14): запись получает `ON_STOP` раньше, чем уходит из композиции. `Push` и снятие хоста: `onDispose` владельца сцены (`RememberLifecycleOwner.kt:97–103`, `ON_DESTROY` вручную) доходит до записи через наблюдатель родителя (`:84–86`) в том же проходе `dispatchRememberObservers`, раньше `onDispose` эффектов записи; скрытие — в конце анимации, пока она идёт, сцена ограничена STARTED (`NavDisplay.kt:831–835`). `back()` / `Pop`: сразу, в начале анимации — запись вне стека ограничена `CREATED` (`BackStackAwareLifecycleNavEntryDecorator.kt:44–46`, `RememberLifecycleOwner.kt:108–109`). Под `StrataNavHost` `getLeaveReason()` не вызывается.
  - Остановка хоста видна уже на `ON_STOP` записи: `LifecycleRegistry.moveToState` меняет состояние до рассылки событий (`LifecycleRegistry.kt:172`, `:180`); цепочка — Activity или окно → сцена → запись.
  - Android, stop при остановленном хосте: `isChangingConfigurations` → `ConfigurationChange`; другая Activity запущена → `Navigation`; иначе → `AppForeground`. Leave: `isChangingConfigurations` → `ConfigurationChange`, иначе → `Navigation`.
  - Десктоп: stop при остановленном хосте → `AppForeground` (lifecycle окна CMP свёрнутого или отсоединённого окна — `CREATED`, `ComposeContainer.desktop.kt:577–585`), leave → `Navigation`.
- Результат: пока экран виден, `ResultEffect` собирает `receiver.hasPendingResult`, на `true` — `takeResult()` → `router.onResult(result, viewModel.actions)` на Main.
- События View: `StrataView.Render` читает `events` в `repeatOnLifecycle(STARTED)` на `Dispatchers.Main.immediate`, `onEvent` — `suspend`, по одному. На десктопе `Dispatchers.Main` нет (`kotlinx-coroutines-swing` не подключаем): спеки, которые рисуют `StrataView` (`StrataViewSpec`, `StrataScreenSpec`), подменяют Main в теле спеки — `Dispatchers.setMain(UnconfinedTestDispatcher())` и `afterSpec { Dispatchers.resetMain() }`, как `ViewStateOfSpec`.
- Сценарий `runScreenTest`: внутри `runTest` — `Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))`, затем фабрика ViewModel, сценарий, снимок, отмена `viewModelScope`, `resetMain`; `runTest` на JVM (Android, десктоп) завершается до возврата — снимок готов.
- Команды проверки (README кодстайла, «Проверка»; задачи KMP-модуля — по `./gradlew :strata-navigation:tasks`): одна спека — `./gradlew :<модуль>:desktopTest --tests '*<Имя>Spec*'` или `./gradlew :<модуль>:testAndroidHostTest --tests '*<Имя>Spec*'`; модуль — `./gradlew :<модуль>:check`; дамп API — `./gradlew :<модуль>:updateLegacyAbi`; замер покрытия — `./gradlew :<модуль>:koverLog`.
- Шаг «Порог» (последний шаг блока, меняющего модуль): `./gradlew :<модуль>:koverLog` — строка покрытия; `coverageMinBound` в `<модуль>/build.gradle.kts` = замер с округлением вниз, не ниже прежнего; замер ниже прежнего — ⚠️ не хватает тестов, остановиться и сообщить; затем `./gradlew :<модуль>:check` — `BUILD SUCCESSFUL`.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: экран узнаёт о результате, пока виден
  - [x] Задача 1: сигнал результата в `NavigationResultReceiver`
  - [x] Приёмка
- PR 2: ViewModel экрана запускает, сохраняет фичи и знает свою видимость
  - [x] Задача 2: модуль `strata-screen` и сохранение фич
  - [x] Задача 3: `StrataViewModel` — подключение и видимость
  - [x] Приёмка
- PR 3: News фич доходят до Router и View
  - [x] Задача 4: маркеры News, лог экрана и `Router`
  - [x] Задача 5: разводка News в `StrataViewModel`
  - [x] Приёмка
- PR 4: состояние View собирается из фич
  - [x] Задача 6: `viewStateOf`
  - [x] Приёмка
- PR 5: лог экрана задаёт приложение
  - [x] Задача 7: лог платформы
  - [x] Задача 8: `LocalStrataScreenLogger`
  - [x] Приёмка
- PR 6: платформа сообщает видимость экрана с причиной
  - [x] Задача 9: `VisibilityTracker`
  - [x] Задача 10: причина скрытия на Android
  - [x] Задача 11: причина скрытия на десктопе
  - [x] Задача 12: `VisibilityEffect`
  - [x] Приёмка
- PR 7: экран на Compose собирает ViewModel, View и Router
  - [x] Задача 13: `StrataView`
  - [x] Задача 14: `LocalNavHostLifecycleOwner` — переход отличается от остановки хоста ➕
  - [x] Задача 15: `StrataScreen`
  - [x] Приёмка
- PR 8: ViewModel экрана тестируется без Compose
  - [x] Задача 16: `strata-screen-test`
  - [x] Задача 17: README модуля
  - [x] Приёмка
- PR 9: демо экрана Strata в sample-android
  - [x] Задача 18: экран-счётчик
  - [x] Приёмка

**После завершения** (внешнее, без чекбоксов):
- ручная проверка демо на устройстве Android (поворот, фон, Activity поверх, диалог, убийство процесса);
- задача #4 — «Решено в работе» по PR блоков; #35 — `strata-activity` подключает ту же ViewModel через `@StrataScreenHostApi`.

## PR 1: экран узнаёт о результате, пока виден
**Объём:** `strata-navigation` — сигнал результата; ≈ 6 файлов

### Задача 1: сигнал результата в `NavigationResultReceiver`
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/holder/NavigationResultReceiver.kt:9` — `interface` с `hasPendingResult`
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/holder/NavigationHolder.kt:68` — приёмник с сигналом
- Изменить: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/holder/NavigationHolderSpec.kt` — случай сигнала
- Изменить: `strata-navigation/README.md:87` — «Результат»
- Изменить: `strata-navigation/api/android/strata-navigation.api`, `strata-navigation/api/desktop/strata-navigation.api` — дамп

- [x] 1. Тест: в `NavigationHolderSpec.kt` — импорт `kotlinx.coroutines.flow.first` и случай перед `shouldReturnTest(expected = HOLDER_ENCODED)`:
  ```kotlin
      given(name = "результат ждёт, пока его не заберут") {
          val resultHolder = NavigationHolder(
              screens = screens,
              initialState = makeHolderResultState(),
              commandReducer = commandReducer,
              backReducer = backReducer,
              codec = codec,
              logger = logger,
          )
          val receiver = resultHolder.createResultReceiver(HOLDER_HOME_ID)
          `when` {
              val isPendingBefore = receiver.hasPendingResult
                  .first()
              receiver.takeResult()
              val isPendingAfter = receiver.hasPendingResult
                  .first()
              then {
                  isPendingBefore shouldBe true
                  isPendingAfter shouldBe false
              }
          }
      }
  ```
- [x] 2. Минимальный код: `NavigationResultReceiver.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.navigation.holder

  import io.github.nakulov.strata.navigation.NavigationResult
  import kotlinx.coroutines.flow.Flow

  /**
   * Результат, который запись получила от снятого над ней экрана (`Pop(result)`): [takeResult] отдаёт его один раз
   * и очищает, [hasPendingResult] сообщает, что результат ждёт. Экран под диалогом виден и `onVisible` не получает —
   * `strata-screen` забирает результат по этому сигналу, пока экран виден.
   */
  public interface NavigationResultReceiver {

      public val hasPendingResult: Flow<Boolean>

      public fun takeResult(): NavigationResult?
  }
  ```
  `NavigationHolder.kt:68–70` — заменить `createResultReceiver`; импорты `kotlinx.coroutines.flow.Flow`, `kotlinx.coroutines.flow.distinctUntilChanged`, `kotlinx.coroutines.flow.map`:
  ```kotlin
      internal fun createResultReceiver(entryId: String): NavigationResultReceiver {
          return object : NavigationResultReceiver {

              override val hasPendingResult: Flow<Boolean> = state.map { current ->
                  current.findEntry(entryId)
                      ?.result != null
              }
                  .distinctUntilChanged()

              override fun takeResult(): NavigationResult? {
                  return this@NavigationHolder.takeResult(entryId)
              }
          }
      }
  ```
  `README.md:91` — после «`LocalResultReceiver.current.takeResult()`.» добавить предложение: «Пока результат не забран, `hasPendingResult` отдаёт `true`: экран под диалогом виден и забирает результат по этому сигналу (`strata-screen`).»
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*NavigationHolderSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:updateLegacyAbi` — в дампах `getHasPendingResult`; затем `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест, код, README и дамп вместе

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `hasPendingResult` true до забора, false после
- [x] Крайние случаи обработаны: запись без результата — `false`; повтор значения не шлётся (`distinctUntilChanged`)

## PR 2: ViewModel экрана запускает, сохраняет фичи и знает свою видимость
**Объём:** `settings.gradle.kts`, модуль `strata-screen` (`viewmodel`, `saving`), фикстуры `fixture/feature`, `fixture/viewmodel`, спеки; ≈ 19 файлов

### Задача 2: модуль `strata-screen` и сохранение фич
- Изменить: `settings.gradle.kts:68` — `include(":strata-screen")`
- Создать: `strata-screen/build.gradle.kts`
- Создать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/saving/FeatureStorage.kt`
- Создать: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture/feature/`: `ScreenTestAction.kt`, `ScreenTestActor.kt`, `ScreenTestFeature.kt`, `ScreenTestSaved.kt`, `ScreenTestSaver.kt`
- Создать: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/saving/FeatureStorageSpec.kt`, `FeatureStorageSpecData.kt`
- Создать: `strata-screen/api/android/strata-screen.api`, `strata-screen/api/desktop/strata-screen.api` — дамп API (публичного API ещё нет)

- [x] 1. Тест и фикстуры. `settings.gradle.kts` — после `include(":strata-navigation-test")`:
  ```kotlin
  include(":strata-screen")
  ```
  `strata-screen/build.gradle.kts`:
  ```kotlin
  plugins {
      alias(libs.plugins.strata.library)
      // Тесты сохраняют @Serializable-модель фичи.
      alias(libs.plugins.strata.serialization)
  }

  kotlin {
      sourceSets {
          commonMain.dependencies {
              api(projects.strataCore)
              api(projects.strataNavigation)
              api(libs.lifecycle.viewmodel.savedstate)
              api(libs.savedstate)
          }
          commonTest.dependencies {
              implementation(libs.kotlinx.coroutines.test)
          }
      }
  }

  // Порог — замер (KT-TEST-7): поднимается каждым блоком, не снижается.
  standards {
      coverageMinBound = 100
  }

  // Временно, до первого спека commonTest (задача 4): у host-тестов Android есть фикстуры, но нет тестов.
  tasks.withType<Test>()
      .matching { it.name == "testAndroidHostTest" }
      .configureEach {
          failOnNoDiscoveredTests = false
      }
  ```
  `fixture/feature/ScreenTestAction.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.fixture.feature

  import io.github.nakulov.strata.core.Action
  import io.github.nakulov.strata.core.Wish

  sealed interface ScreenTestAction : Action {

      data class Count(
          val value: Int,
      ) : ScreenTestAction, Wish
  }
  ```
  `fixture/feature/ScreenTestActor.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.fixture.feature

  import io.github.nakulov.strata.core.Actor
  import io.github.nakulov.strata.core.Strategy
  import kotlinx.coroutines.flow.flowOf

  // Effect фикстуры — само действие: проверяется связка экрана, а не логика фичи.
  class ScreenTestActor : Actor<ScreenTestAction, Int, ScreenTestAction>() {

      init {
          on<ScreenTestAction.Count>(
              strategy = Strategy.Sequential,
              errorFunction = { _ -> null },
          ) { action, _ -> flowOf(action) }
      }
  }
  ```
  `fixture/feature/ScreenTestFeature.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.fixture.feature

  import io.github.nakulov.strata.core.Feature
  import io.github.nakulov.strata.core.Saver

  class ScreenTestFeature(
      initialCount: Int,
      saver: Saver<Int, *>? = null,
  ) : Feature<ScreenTestAction, Int, ScreenTestAction, Nothing>(
      initialState = initialCount,
      actor = ScreenTestActor(),
      reducer = { _, effect ->
          when (effect) {
              is ScreenTestAction.Count -> effect.value
          }
      },
      saver = saver,
  )
  ```
  `fixture/feature/ScreenTestSaved.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.fixture.feature

  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  @Serializable
  data class ScreenTestSaved(
      @SerialName("count")
      val count: Int,
  )
  ```
  `fixture/feature/ScreenTestSaver.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.fixture.feature

  import io.github.nakulov.strata.core.Saver
  import kotlinx.serialization.serializer

  class ScreenTestSaver : Saver<Int, ScreenTestSaved>(serializer<ScreenTestSaved>()) {

      override fun save(state: Int): ScreenTestSaved {
          return ScreenTestSaved(count = state)
      }

      override fun restore(initial: Int, saved: ScreenTestSaved): Int {
          return saved.count
      }
  }
  ```
  `saving/FeatureStorageSpecData.kt` (`desktopTest`):
  ```kotlin
  package io.github.nakulov.strata.screen.saving

  import io.github.nakulov.strata.core.Feature
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestAction
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestActor

  const val STORAGE_INITIAL_COUNT = 4
  const val STORAGE_SAVED_COUNT = 7
  const val STORAGE_SECOND_COUNT = 9
  const val STORAGE_FEATURE_KEY = "strata.feature.io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature#0"
  const val STORAGE_SECOND_FEATURE_KEY =
      "strata.feature.io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature#1"

  // Анонимная фича — без имени класса: сохранить её нельзя. Тип News — Nothing, от изменений фикстуры не зависит.
  fun makeAnonymousFeature(): Feature<ScreenTestAction, Int, ScreenTestAction, Nothing> {
      return object : Feature<ScreenTestAction, Int, ScreenTestAction, Nothing>(
          initialState = STORAGE_INITIAL_COUNT,
          actor = ScreenTestActor(),
          reducer = { state, _ -> state },
      ) {}
  }
  ```
  `saving/FeatureStorageSpec.kt` (`desktopTest`):
  ```kotlin
  package io.github.nakulov.strata.screen.saving

  import androidx.lifecycle.SavedStateHandle
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.shouldThrowExactlyTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestSaver
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.shouldBe

  class FeatureStorageSpec : BehaviorSpec({
      given(name = "две фичи одного класса и фича без Saver") {
          val sourceHandle = SavedStateHandle()
          FeatureStorage(sourceHandle).register(
              listOf(
                  ScreenTestFeature(initialCount = STORAGE_SAVED_COUNT, saver = ScreenTestSaver()),
                  ScreenTestFeature(initialCount = STORAGE_SECOND_COUNT, saver = ScreenTestSaver()),
                  ScreenTestFeature(initialCount = STORAGE_SAVED_COUNT),
              ),
          )
          val first = ScreenTestFeature(initialCount = STORAGE_INITIAL_COUNT, saver = ScreenTestSaver())
          val second = ScreenTestFeature(initialCount = STORAGE_INITIAL_COUNT, saver = ScreenTestSaver())
          val plain = ScreenTestFeature(initialCount = STORAGE_INITIAL_COUNT)
          `when` {
              val restoredHandle = SavedStateHandle.createHandle(
                  restoredState = sourceHandle.savedStateProvider()
                      .saveState(),
                  defaultState = null,
              )
              FeatureStorage(restoredHandle).restore(
                  listOf(
                      first,
                      second,
                      plain,
                  ),
              )
              then {
                  first.state
                      .value shouldBe STORAGE_SAVED_COUNT
                  second.state
                      .value shouldBe STORAGE_SECOND_COUNT
                  plain.state
                      .value shouldBe STORAGE_INITIAL_COUNT
              }
          }
      }
      given(name = "сохранённого нет") {
          val feature = ScreenTestFeature(initialCount = STORAGE_INITIAL_COUNT, saver = ScreenTestSaver())
          `when` {
              FeatureStorage(SavedStateHandle()).restore(listOf(feature))
              then {
                  feature.state
                      .value shouldBe STORAGE_INITIAL_COUNT
              }
          }
      }
      given(name = "ключи фич одного класса") {
          val handle = SavedStateHandle()
          FeatureStorage(handle).register(
              listOf(
                  ScreenTestFeature(initialCount = STORAGE_SAVED_COUNT, saver = ScreenTestSaver()),
                  ScreenTestFeature(initialCount = STORAGE_SECOND_COUNT, saver = ScreenTestSaver()),
              ),
          )
          // qualifiedName без kotlin-reflect на JVM — проверка пункта 6/7 груминга.
          shouldReturnTest(expected = setOf(STORAGE_FEATURE_KEY, STORAGE_SECOND_FEATURE_KEY)) {
              SavedStateHandle.createHandle(
                  restoredState = handle.savedStateProvider()
                      .saveState(),
                  defaultState = null,
              )
                  .keys()
          }
      }
      shouldThrowExactlyTest<IllegalStateException> {
          FeatureStorage(SavedStateHandle()).register(listOf(makeAnonymousFeature()))
      }
  })
  ```
- [x] 2. Минимальный код: `saving/FeatureStorage.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.saving

  import androidx.lifecycle.SavedStateHandle
  import androidx.savedstate.SavedState
  import androidx.savedstate.SavedStateRegistry
  import androidx.savedstate.savedState
  import androidx.savedstate.serialization.decodeFromSavedState
  import androidx.savedstate.serialization.encodeToSavedState
  import io.github.nakulov.strata.core.Feature
  import io.github.nakulov.strata.core.StateDecoder
  import io.github.nakulov.strata.core.StateEncoder
  import kotlinx.serialization.DeserializationStrategy
  import kotlinx.serialization.SerializationStrategy

  private const val KEY_PREFIX = "strata.feature."
  private const val INDEX_SEPARATOR = "#"

  // Ключ — полное имя класса и номер среди фич этого класса: перестановка фич разных классов ключи не меняет,
  // сохранённая модель не попадает в фичу другого класса, ключ читается в отладке.
  internal class FeatureStorage(
      private val handle: SavedStateHandle,
  ) {

      private val encoder = object : StateEncoder<SavedState> {

          override fun <T> encode(serializer: SerializationStrategy<T>, value: T): SavedState {
              return encodeToSavedState(serializer, value)
          }
      }

      fun restore(features: List<Feature<*, *, *, *>>) {
          createKeys(features)
              .forEach { (key, feature) -> feature.restoreState(createDecoder(handle.get<SavedState>(key))) }
      }

      // Модель кодируется, когда хранилище сохраняется, а не при каждом изменении состояния.
      fun register(features: List<Feature<*, *, *, *>>) {
          createKeys(features)
              .forEach { (key, feature) -> handle.setSavedStateProvider(key, createProvider(feature)) }
      }

      private fun createKeys(features: List<Feature<*, *, *, *>>): List<Pair<String, Feature<*, *, *, *>>> {
          val classCounts = mutableMapOf<String, Int>()
          return features.map { feature ->
              val className = checkNotNull(feature::class.qualifiedName) {
                  "Фича без имени класса не сохраняется: $feature"
              }
              val index = classCounts.getOrElse(className) { 0 }
              classCounts[className] = index + 1
              val key = KEY_PREFIX + className + INDEX_SEPARATOR + index
              Pair(key, feature)
          }
      }

      private fun createProvider(feature: Feature<*, *, *, *>): SavedStateRegistry.SavedStateProvider {
          return SavedStateRegistry.SavedStateProvider { feature.saveState(encoder) ?: savedState() }
      }

      private fun createDecoder(saved: SavedState?): StateDecoder {
          return object : StateDecoder {

              override fun <T : Any> decode(deserializer: DeserializationStrategy<T>): T? {
                  return saved?.let { state -> decodeFromSavedState(deserializer, state) }
              }
          }
      }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-screen:desktopTest --tests '*FeatureStorageSpec*'` — `BUILD SUCCESSFUL`; упал случай ключей — ⚠️ `qualifiedName` без `kotlin-reflect` не работает: запасной из груминга — имя `saver.serializer.descriptor.serialName` (нужен `Feature.saverName` в ядре — правка ядра, остановиться и спросить)
- [x] 4. Запустить `./gradlew :strata-screen:updateLegacyAbi`, затем `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест, код и дамп вместе

### Задача 3: `StrataViewModel` — подключение и видимость
- Создать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/viewmodel/StrataScreenHostApi.kt`
- Создать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/viewmodel/VisibilityReason.kt`
- Создать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/viewmodel/StrataViewModel.kt`
- Создать: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture/viewmodel/ScreenTestEvents.kt`, `TestViewModel.kt`
- Создать: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/viewmodel/StrataViewModelSpec.kt`, `StrataViewModelSpecData.kt`
- Изменить: `strata-screen/api/android/strata-screen.api`, `strata-screen/api/desktop/strata-screen.api`

- [x] 1. Тест. `fixture/viewmodel/ScreenTestEvents.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.fixture.viewmodel

  import io.github.nakulov.strata.screen.viewmodel.VisibilityReason

  interface ScreenTestEvents {

      fun onCreate(count: Int)

      fun onVisible(reason: VisibilityReason)

      fun onHidden(reason: VisibilityReason)
  }
  ```
  `fixture/viewmodel/TestViewModel.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.fixture.viewmodel

  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature
  import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
  import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
  import kotlinx.coroutines.flow.StateFlow

  class TestViewModel(
      feature: ScreenTestFeature,
      private val events: ScreenTestEvents,
  ) : StrataViewModel<Int>(features = listOf(feature)) {

      override val viewState: StateFlow<Int> = feature.state

      override fun onCreate() {
          events.onCreate(count = viewState.value)
      }

      override fun onVisible(reason: VisibilityReason) {
          events.onVisible(reason)
      }

      override fun onHidden(reason: VisibilityReason) {
          events.onHidden(reason)
      }
  }
  ```
  `viewmodel/StrataViewModelSpecData.kt` (`desktopTest`):
  ```kotlin
  package io.github.nakulov.strata.screen.viewmodel

  const val VIEW_MODEL_INITIAL_COUNT = 4
  const val VIEW_MODEL_SAVED_COUNT = 7
  ```
  `viewmodel/StrataViewModelSpec.kt` (`desktopTest`):
  ```kotlin
  package io.github.nakulov.strata.screen.viewmodel

  import androidx.lifecycle.SavedStateHandle
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.core.accept
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestAction
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestSaver
  import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestEvents
  import io.github.nakulov.strata.screen.fixture.viewmodel.TestViewModel
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.shouldBe
  import io.mockk.mockk
  import io.mockk.verifySequence
  import kotlinx.coroutines.Dispatchers
  import kotlinx.coroutines.ExperimentalCoroutinesApi
  import kotlinx.coroutines.test.UnconfinedTestDispatcher
  import kotlinx.coroutines.test.resetMain
  import kotlinx.coroutines.test.setMain

  @OptIn(ExperimentalCoroutinesApi::class, StrataScreenHostApi::class)
  class StrataViewModelSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // viewModelScope работает на Dispatchers.Main: подмена — до создания ViewModel в теле спеки.
      Dispatchers.setMain(UnconfinedTestDispatcher())
      afterSpec { Dispatchers.resetMain() }

      val events = mockk<ScreenTestEvents>(relaxUnitFun = true)
      val feature = ScreenTestFeature(initialCount = VIEW_MODEL_INITIAL_COUNT, saver = ScreenTestSaver())
      val viewModel = TestViewModel(feature, events)

      given(name = "подключение после убийства процесса") {
          val sourceHandle = SavedStateHandle()
          val sourceEvents = mockk<ScreenTestEvents>(relaxUnitFun = true)
          val source = TestViewModel(
              ScreenTestFeature(initialCount = VIEW_MODEL_SAVED_COUNT, saver = ScreenTestSaver()),
              sourceEvents,
          )
          source.connect(handle = sourceHandle)
          `when` {
              val restoredHandle = SavedStateHandle.createHandle(
                  restoredState = sourceHandle.savedStateProvider()
                      .saveState(),
                  defaultState = null,
              )
              viewModel.connect(handle = restoredHandle)
              then {
                  verifySequence { events.onCreate(count = VIEW_MODEL_SAVED_COUNT) }
              }
          }
      }
      given(name = "повторное подключение") {
          `when` {
              viewModel.connect(handle = SavedStateHandle())
              viewModel.connect(handle = SavedStateHandle())
              then {
                  verifySequence { events.onCreate(count = VIEW_MODEL_INITIAL_COUNT) }
              }
          }
      }
      given(name = "фича запущена при подключении") {
          `when` {
              viewModel.connect(handle = SavedStateHandle())
              feature.accept(ScreenTestAction.Count(value = VIEW_MODEL_SAVED_COUNT))
              then {
                  feature.state
                      .value shouldBe VIEW_MODEL_SAVED_COUNT
              }
          }
      }
      given(name = "показ, скрытие, повторы и снова показ") {
          `when` {
              viewModel.dispatchVisible()
              viewModel.dispatchHidden(VisibilityReason.AppForeground)
              viewModel.dispatchHidden(VisibilityReason.Navigation)
              viewModel.dispatchVisible()
              viewModel.dispatchVisible()
              then {
                  verifySequence {
                      events.onVisible(VisibilityReason.Navigation)
                      events.onHidden(VisibilityReason.AppForeground)
                      events.onVisible(VisibilityReason.AppForeground)
                  }
              }
          }
      }
  })
  ```
- [x] 2. Минимальный код. `viewmodel/StrataScreenHostApi.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.viewmodel

  /**
   * Согласие на служебные вызовы хоста экрана: подключение ViewModel, видимость, события View. Их вызывает хост —
   * `StrataScreen`, `strata-activity`, сценарий `strata-screen-test`; код экрана их не вызывает.
   */
  @RequiresOptIn(
      message = "Служебный вызов хоста экрана: StrataScreen, strata-activity, strata-screen-test",
      level = RequiresOptIn.Level.ERROR,
  )
  @Retention(AnnotationRetention.BINARY)
  @Target(AnnotationTarget.FUNCTION, AnnotationTarget.PROPERTY)
  public annotation class StrataScreenHostApi
  ```
  `viewmodel/VisibilityReason.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.viewmodel

  /**
   * Почему экран стал виден или скрылся; реагировать ли — решает ViewModel экрана.
   */
  public enum class VisibilityReason {
      /** Переход по стеку: экран открыли, закрыли или перекрыли другим. */
      Navigation,

      /** Приложение ушло в фон или вернулось; на десктопе — окно свернули или развернули. */
      AppForeground,

      /** Смена конфигурации на Android — поворот, тема, язык, размер окна; ViewModel та же. */
      ConfigurationChange,
  }
  ```
  `viewmodel/StrataViewModel.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.viewmodel

  import androidx.lifecycle.SavedStateHandle
  import androidx.lifecycle.ViewModel
  import androidx.lifecycle.viewModelScope
  import io.github.nakulov.strata.core.Feature
  import io.github.nakulov.strata.screen.saving.FeatureStorage
  import kotlinx.coroutines.flow.StateFlow

  /**
   * База ViewModel экрана: фичи из [features] восстанавливает, запускает и сохраняет библиотека. При первом
   * подключении к экрану — восстановление фич, запуск в `viewModelScope`, [onCreate]; дальше — [onVisible] и
   * [onHidden] при каждом показе и скрытии экрана. Методы жизненного цикла вызывает только хост экрана.
   */
  public abstract class StrataViewModel<STATE>(
      private val features: List<Feature<*, *, *, *>>,
  ) : ViewModel() {

      /** Состояние View — `viewStateOf(feature) { state -> … }`. */
      public abstract val viewState: StateFlow<STATE>

      private var isConnected = false
      private var isVisible = false
      private var hiddenReason = VisibilityReason.Navigation

      /** Первое подключение экрана; повторное ничего не делает. */
      @StrataScreenHostApi
      public fun connect(handle: SavedStateHandle) {
          if (isConnected) return
          isConnected = true
          val storage = FeatureStorage(handle)
          storage.restore(features)
          features.forEach { feature -> feature.start(viewModelScope) }
          storage.register(features)
          onCreate()
      }

      /** Экран стал виден; причина — та, с которой он скрылся; первый показ — [VisibilityReason.Navigation]. */
      @StrataScreenHostApi
      public fun dispatchVisible() {
          if (isVisible) return
          isVisible = true
          onVisible(hiddenReason)
      }

      /** Экран скрылся по [reason]. */
      @StrataScreenHostApi
      public fun dispatchHidden(reason: VisibilityReason) {
          if (!isVisible) return
          isVisible = false
          hiddenReason = reason
          onHidden(reason)
      }

      /** Один раз за жизнь ViewModel, после запуска фич: одноразовая загрузка. */
      protected open fun onCreate() {
          // Экрану без одноразовой загрузки делать нечего.
      }

      /** Экран стал виден: обновление данных; при [VisibilityReason.ConfigurationChange] обычно ничего. */
      protected open fun onVisible(reason: VisibilityReason) {
          // Экрану без обновления при показе делать нечего.
      }

      /** Экран скрылся: остановка того, что нужно только видимому экрану. */
      protected open fun onHidden(reason: VisibilityReason) {
          // Экрану без реакции на скрытие делать нечего.
      }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-screen:desktopTest --tests '*StrataViewModelSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-screen:updateLegacyAbi`, затем `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [x] 5. Порог `strata-screen` — шаг «Порог» из «Технических деталей» (первый замер модуля)
- [x] 6. Коммит — тест, код, дамп и порог вместе

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: восстановление до `onCreate`, `onCreate` один раз, причина показа — причина скрытия
- [x] Крайние случаи обработаны: фича без `Saver`, сохранённого нет, две фичи одного класса, анонимная фича

## PR 3: News фич доходят до Router и View
**Объём:** `strata-screen` (`news`, `log`, `viewmodel`), фикстуры `fixture/feature`, `fixture/viewmodel`, `fixture/news`, спеки; ≈ 20 файлов

### Задача 4: маркеры News, лог экрана и `Router`
- Создать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/news/NavigationNews.kt`, `ViewNews.kt`, `Router.kt`
- Создать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/log/StrataScreenLogger.kt`
- Создать: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture/feature/ScreenTestNavigation.kt`, `ScreenTestNews.kt`
- Создать: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture/viewmodel/ScreenTestActions.kt`
- Создать: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture/news/TestRouter.kt`, `ScreenTestResult.kt`
- Создать: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/news/RouterSpec.kt`, `RouterSpecData.kt`
- Изменить: дамп API `strata-screen`
- Изменить: `strata-screen/build.gradle.kts` — убрать временный блок `failOnNoDiscoveredTests` из задачи 2 (появился `RouterSpec` в `commonTest`)

- [x] 1. Тест. `strata-screen/build.gradle.kts` — убрать блок `tasks.withType<Test>()…failOnNoDiscoveredTests = false` с комментарием «Временно…». `fixture/feature/ScreenTestNavigation.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.fixture.feature

  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.screen.news.NavigationNews

  interface ScreenTestNavigation : NavigationNews {

      val command: NavigationCommand
  }
  ```
  `fixture/feature/ScreenTestNews.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.fixture.feature

  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.screen.news.NavigationNews
  import io.github.nakulov.strata.screen.news.ViewNews

  sealed interface ScreenTestNews {

      data class Shown(
          val count: Int,
      ) : ScreenTestNews, ViewNews

      data class Opened(
          override val command: NavigationCommand,
      ) : ScreenTestNews, ScreenTestNavigation

      data class Counted(
          val count: Int,
      ) : ScreenTestNews

      // ViewNews не того типа, что ждёт View экрана.
      data class Foreign(
          val count: Int,
      ) : ScreenTestNews, ViewNews

      // NavigationNews не того типа, что ждёт Router экрана.
      data class Stray(
          val count: Int,
      ) : ScreenTestNews, NavigationNews
  }
  ```
  `fixture/viewmodel/ScreenTestActions.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.fixture.viewmodel

  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews

  interface ScreenTestActions {

      fun emit(news: ScreenTestNews)
  }
  ```
  `fixture/news/ScreenTestResult.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.fixture.news

  import io.github.nakulov.strata.navigation.NavigationResult
  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  @Serializable
  @SerialName("screen_result")
  data class ScreenTestResult(
      @SerialName("count")
      val count: Int,
  ) : NavigationResult
  ```
  `fixture/news/TestRouter.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.fixture.news

  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNavigation
  import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestActions
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.Router

  // onResult не переопределён: предупреждение по умолчанию показывает, что результат дошёл до Router.
  class TestRouter(
      private val navigator: Navigator,
      logger: StrataScreenLogger,
  ) : Router<ScreenTestNavigation, ScreenTestActions>(
      navigationClass = ScreenTestNavigation::class,
      logger = logger,
  ) {

      override fun onNavigation(news: ScreenTestNavigation) {
          navigator.execute(news.command)
      }
  }
  ```
  `news/RouterSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.news

  const val ROUTER_RESULT_COUNT = 3
  const val ROUTER_STRAY_COUNT = 2
  const val ROUTER_UNHANDLED_RESULT = "TestRouter: результат не обработан — ScreenTestResult(count=3)"
  const val ROUTER_STRAY_NAVIGATION = "TestRouter принимает ScreenTestNavigation, пришла Stray(count=2)"
  ```
  `news/RouterSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.news

  import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.command.CommandResult
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
  import io.github.nakulov.strata.screen.fixture.news.ScreenTestResult
  import io.github.nakulov.strata.screen.fixture.news.TestRouter
  import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestActions
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.confirmVerified
  import io.mockk.every
  import io.mockk.mockk
  import io.mockk.verifySequence

  class RouterSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val navigator = mockk<Navigator> {
          every { execute(NavigationCommand.Pop()) } returns CommandResult.Executed
      }
      val logger = mockk<StrataScreenLogger>(relaxUnitFun = true)
      val actions = mockk<ScreenTestActions>()
      val router = TestRouter(navigator, logger)

      given(name = "News навигации экрана") {
          `when` {
              router.dispatch(ScreenTestNews.Opened(command = NavigationCommand.Pop()))
              then {
                  verifySequence { navigator.execute(NavigationCommand.Pop()) }
              }
          }
      }
      shouldThrowWithMessageTest<IllegalStateException>(message = ROUTER_STRAY_NAVIGATION) {
          router.dispatch(ScreenTestNews.Stray(count = ROUTER_STRAY_COUNT))
      }
      given(name = "Router не обработал результат") {
          `when` {
              router.onResult(ScreenTestResult(count = ROUTER_RESULT_COUNT), actions)
              then {
                  verifySequence { logger.warn(ROUTER_UNHANDLED_RESULT) }
                  confirmVerified(actions)
              }
          }
      }
  })
  ```
- [x] 2. Минимальный код. `news/NavigationNews.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.news

  /**
   * Маркер News фичи для навигации: `StrataViewModel` передаёт её Router экрана. Тип навигации экрана — наследник:
   * `sealed interface SearchNavigation : NavigationNews`.
   */
  public interface NavigationNews
  ```
  `news/ViewNews.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.news

  /**
   * Маркер News фичи для View: одноразовое событие — снекбар, тост — показывается один раз, когда экран виден.
   * Событие, которое должно пережить убийство процесса или устареть, — поле состояния, а не News.
   */
  public interface ViewNews
  ```
  `log/StrataScreenLogger.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.log

  /**
   * Лог экрана: предупреждения, которые не ошибки, — News без получателя, результат, который Router не обработал.
   * Приложение задаёт его в корне композиции через `LocalStrataScreenLogger`.
   */
  public fun interface StrataScreenLogger {

      public fun warn(message: String)
  }
  ```
  `news/Router.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.news

  import io.github.nakulov.strata.navigation.NavigationResult
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import kotlin.reflect.KClass
  import kotlin.reflect.safeCast

  /**
   * Навигация экрана: News фичи типа [NAV] переводит в команды `Navigator` ([onNavigation]), результат экрана сверху —
   * в действия экрана [ACTIONS] ([onResult]). Создаёт его `StrataScreen` с `Navigator` записи и логом экрана:
   * `class SearchRouter(navigator, logger) : Router<SearchNavigation, SearchActions>(SearchNavigation::class, logger)`.
   * Router не хранит Activity и `actions`: после поворота экран создаёт новый.
   */
  public abstract class Router<NAV : NavigationNews, in ACTIONS>(
      private val navigationClass: KClass<NAV>,
      private val logger: StrataScreenLogger,
  ) {

      public abstract fun onNavigation(news: NAV)

      /**
       * Результат экрана, снятого над этим (`Pop(result = …)`): переводится в вызов [actions]. По умолчанию
       * не обработан — предупреждение в лог экрана.
       */
      public open fun onResult(result: NavigationResult, actions: ACTIONS) {
          logger.warn(message = "${this::class.simpleName}: результат не обработан — $result")
      }

      internal fun dispatch(news: NavigationNews) {
          val navigation = checkNotNull(navigationClass.safeCast(news)) {
              "${this::class.simpleName} принимает ${navigationClass.simpleName}, пришла $news"
          }
          onNavigation(navigation)
      }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-screen:desktopTest --tests '*RouterSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-screen:updateLegacyAbi`, затем `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест, код и дамп вместе

### Задача 5: разводка News в `StrataViewModel`
- Изменить: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/viewmodel/StrataViewModel.kt` — типы `EVENT`, `ROUTER`, `connect(handle, router, logger)`, `events`, `onNews`
- Изменить: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture/feature/ScreenTestAction.kt`, `ScreenTestActor.kt`, `ScreenTestFeature.kt`
- Изменить: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture/viewmodel/TestViewModel.kt`
- Изменить: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/viewmodel/StrataViewModelSpec.kt`, `StrataViewModelSpecData.kt`
- Изменить: дамп API `strata-screen`

Сигнатура `connect` меняется — шаги нового кода: тест под новую сигнатуру с прежними проверками и случаями разводки, затем код.

- [x] 1. Тест. Фикстуры — News фичи по действию `Emit`. `fixture/feature/ScreenTestAction.kt` — добавить в `sealed interface`:
  ```kotlin
      data class Emit(
          val news: ScreenTestNews,
      ) : ScreenTestAction, Wish
  ```
  `fixture/feature/ScreenTestActor.kt` — в `init` после `on<ScreenTestAction.Count>`:
  ```kotlin
          on<ScreenTestAction.Emit>(
              strategy = Strategy.Sequential,
              errorFunction = { _ -> null },
          ) { action, _ -> flowOf(action) }
  ```
  `fixture/feature/ScreenTestFeature.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.screen.fixture.feature

  import io.github.nakulov.strata.core.Feature
  import io.github.nakulov.strata.core.Reaction
  import io.github.nakulov.strata.core.Saver

  class ScreenTestFeature(
      initialCount: Int,
      saver: Saver<Int, *>? = null,
  ) : Feature<ScreenTestAction, Int, ScreenTestAction, ScreenTestNews>(
      initialState = initialCount,
      actor = ScreenTestActor(),
      reducer = { state, effect ->
          when (effect) {
              is ScreenTestAction.Count -> effect.value
              is ScreenTestAction.Emit -> state
          }
      },
      postProcessor = { _, effect ->
          when (effect) {
              is ScreenTestAction.Count -> emptyList()
              is ScreenTestAction.Emit -> listOf(Reaction.Out(effect.news))
          }
      },
      saver = saver,
  )
  ```
  `fixture/viewmodel/TestViewModel.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.screen.fixture.viewmodel

  import io.github.nakulov.strata.core.accept
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestAction
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
  import io.github.nakulov.strata.screen.fixture.news.TestRouter
  import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
  import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
  import kotlinx.coroutines.flow.StateFlow

  class TestViewModel(
      private val feature: ScreenTestFeature,
      private val screenEvents: ScreenTestEvents,
  ) : StrataViewModel<Int, ScreenTestNews.Shown, TestRouter>(
      features = listOf(feature),
      eventClass = ScreenTestNews.Shown::class,
  ),
      ScreenTestActions {

      override val viewState: StateFlow<Int> = feature.state

      override fun emit(news: ScreenTestNews) {
          feature.accept(ScreenTestAction.Emit(news))
      }

      override fun onCreate() {
          screenEvents.onCreate(count = viewState.value)
      }

      override fun onVisible(reason: VisibilityReason) {
          screenEvents.onVisible(reason)
      }

      override fun onHidden(reason: VisibilityReason) {
          screenEvents.onHidden(reason)
      }
  }
  ```
  `viewmodel/StrataViewModelSpecData.kt` — добавить:
  ```kotlin
  const val VIEW_MODEL_COUNTED_COUNT = 2
  const val VIEW_MODEL_FOREIGN_COUNT = 5
  const val VIEW_MODEL_UNHANDLED_NEWS = "TestViewModel: News без получателя — Counted(count=2)"
  const val VIEW_MODEL_FOREIGN_EVENT = "TestViewModel: событие Foreign(count=5) не типа Shown"
  ```
  `viewmodel/StrataViewModelSpec.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.screen.viewmodel

  import androidx.lifecycle.SavedStateHandle
  import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.core.accept
  import io.github.nakulov.strata.navigation.command.CommandResult
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestAction
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestSaver
  import io.github.nakulov.strata.screen.fixture.news.TestRouter
  import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestEvents
  import io.github.nakulov.strata.screen.fixture.viewmodel.TestViewModel
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.shouldBe
  import io.mockk.confirmVerified
  import io.mockk.every
  import io.mockk.mockk
  import io.mockk.verifySequence
  import kotlinx.coroutines.Dispatchers
  import kotlinx.coroutines.ExperimentalCoroutinesApi
  import kotlinx.coroutines.flow.first
  import kotlinx.coroutines.runBlocking
  import kotlinx.coroutines.test.UnconfinedTestDispatcher
  import kotlinx.coroutines.test.resetMain
  import kotlinx.coroutines.test.runTest
  import kotlinx.coroutines.test.setMain

  @OptIn(ExperimentalCoroutinesApi::class, StrataScreenHostApi::class)
  class StrataViewModelSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // viewModelScope работает на Dispatchers.Main: подмена — до создания ViewModel в теле спеки.
      Dispatchers.setMain(UnconfinedTestDispatcher())
      afterSpec { Dispatchers.resetMain() }

      val events = mockk<ScreenTestEvents>(relaxUnitFun = true)
      val logger = mockk<StrataScreenLogger>(relaxUnitFun = true)
      val navigator = mockk<Navigator> {
          every { execute(NavigationCommand.Pop()) } returns CommandResult.Executed
      }
      val router = TestRouter(navigator, logger)
      val feature = ScreenTestFeature(initialCount = VIEW_MODEL_INITIAL_COUNT, saver = ScreenTestSaver())
      val viewModel = TestViewModel(feature, events)

      given(name = "подключение после убийства процесса") {
          val sourceHandle = SavedStateHandle()
          val sourceEvents = mockk<ScreenTestEvents>(relaxUnitFun = true)
          val source = TestViewModel(
              ScreenTestFeature(initialCount = VIEW_MODEL_SAVED_COUNT, saver = ScreenTestSaver()),
              sourceEvents,
          )
          source.connect(
              handle = sourceHandle,
              router = router,
              logger = logger,
          )
          `when` {
              val restoredHandle = SavedStateHandle.createHandle(
                  restoredState = sourceHandle.savedStateProvider()
                      .saveState(),
                  defaultState = null,
              )
              viewModel.connect(
                  handle = restoredHandle,
                  router = router,
                  logger = logger,
              )
              then {
                  verifySequence { events.onCreate(count = VIEW_MODEL_SAVED_COUNT) }
              }
          }
      }
      given(name = "повторное подключение") {
          `when` {
              viewModel.connect(
                  handle = SavedStateHandle(),
                  router = router,
                  logger = logger,
              )
              viewModel.connect(
                  handle = SavedStateHandle(),
                  router = router,
                  logger = logger,
              )
              then {
                  verifySequence { events.onCreate(count = VIEW_MODEL_INITIAL_COUNT) }
              }
          }
      }
      given(name = "фича запущена при подключении") {
          `when` {
              viewModel.connect(
                  handle = SavedStateHandle(),
                  router = router,
                  logger = logger,
              )
              feature.accept(ScreenTestAction.Count(value = VIEW_MODEL_SAVED_COUNT))
              then {
                  feature.state
                      .value shouldBe VIEW_MODEL_SAVED_COUNT
              }
          }
      }
      given(name = "показ, скрытие, повторы и снова показ") {
          `when` {
              viewModel.dispatchVisible()
              viewModel.dispatchHidden(VisibilityReason.AppForeground)
              viewModel.dispatchHidden(VisibilityReason.Navigation)
              viewModel.dispatchVisible()
              viewModel.dispatchVisible()
              then {
                  verifySequence {
                      events.onVisible(VisibilityReason.Navigation)
                      events.onHidden(VisibilityReason.AppForeground)
                      events.onVisible(VisibilityReason.AppForeground)
                  }
              }
          }
      }
      given(name = "News фичи разводятся по получателям") {
          `when` {
              viewModel.connect(
                  handle = SavedStateHandle(),
                  router = router,
                  logger = logger,
              )
              viewModel.emit(ScreenTestNews.Opened(command = NavigationCommand.Pop()))
              viewModel.emit(ScreenTestNews.Counted(count = VIEW_MODEL_COUNTED_COUNT))
              viewModel.emit(ScreenTestNews.Shown(count = VIEW_MODEL_SAVED_COUNT))
              val event = runBlocking {
                  viewModel.events
                      .first()
              }
              then {
                  verifySequence { navigator.execute(NavigationCommand.Pop()) }
                  verifySequence { logger.warn(VIEW_MODEL_UNHANDLED_NEWS) }
                  event shouldBe ScreenTestNews.Shown(count = VIEW_MODEL_SAVED_COUNT)
              }
          }
      }
      given(name = "повторное подключение заменяет Router") {
          val nextNavigator = mockk<Navigator> {
              every { execute(NavigationCommand.Pop()) } returns CommandResult.Executed
          }
          `when` {
              viewModel.connect(
                  handle = SavedStateHandle(),
                  router = router,
                  logger = logger,
              )
              viewModel.connect(
                  handle = SavedStateHandle(),
                  router = TestRouter(nextNavigator, logger),
                  logger = logger,
              )
              viewModel.emit(ScreenTestNews.Opened(command = NavigationCommand.Pop()))
              then {
                  verifySequence { nextNavigator.execute(NavigationCommand.Pop()) }
                  confirmVerified(navigator)
              }
          }
      }
      // Ошибка в корутине viewModelScope приходит в runTest через обработчик kotlinx-coroutines-test.
      shouldThrowWithMessageTest<IllegalStateException>(message = VIEW_MODEL_FOREIGN_EVENT) {
          runTest {
              viewModel.connect(
                  handle = SavedStateHandle(),
                  router = router,
                  logger = logger,
              )
              viewModel.emit(ScreenTestNews.Foreign(count = VIEW_MODEL_FOREIGN_COUNT))
          }
      }
  })
  ```
- [x] 2. Минимальный код. `viewmodel/StrataViewModel.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.screen.viewmodel

  import androidx.lifecycle.SavedStateHandle
  import androidx.lifecycle.ViewModel
  import androidx.lifecycle.viewModelScope
  import io.github.nakulov.strata.core.Feature
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.NavigationNews
  import io.github.nakulov.strata.screen.news.Router
  import io.github.nakulov.strata.screen.news.ViewNews
  import io.github.nakulov.strata.screen.saving.FeatureStorage
  import kotlinx.coroutines.channels.Channel
  import kotlinx.coroutines.flow.Flow
  import kotlinx.coroutines.flow.StateFlow
  import kotlinx.coroutines.flow.launchIn
  import kotlinx.coroutines.flow.onEach
  import kotlinx.coroutines.flow.receiveAsFlow
  import kotlin.reflect.KClass
  import kotlin.reflect.safeCast

  /**
   * База ViewModel экрана: фичи из [features] восстанавливает, запускает и сохраняет библиотека, их News разводит
   * сама — [NavigationNews] в Router экрана, [ViewNews] во View, остальные — в [onNews]. При первом подключении к
   * экрану — восстановление фич, запуск в `viewModelScope`, [onCreate]; дальше — [onVisible] и [onHidden] при
   * каждом показе и скрытии экрана. [eventClass] — тип событий View: `SearchEvent::class`, без событий —
   * `Nothing::class`. Методы жизненного цикла вызывает только хост экрана.
   */
  @OptIn(StrataScreenHostApi::class)
  public abstract class StrataViewModel<STATE, EVENT : ViewNews, ROUTER : Router<*, *>>(
      private val features: List<Feature<*, *, *, *>>,
      private val eventClass: KClass<EVENT>,
  ) : ViewModel() {

      /** Состояние View — `viewStateOf(feature) { state -> … }`. */
      public abstract val viewState: StateFlow<STATE>

      /** События View по одному разу, по порядку; ждут, пока View их не прочитает. */
      @StrataScreenHostApi
      public val events: Flow<EVENT>

      private val eventQueue = Channel<EVENT>(Channel.UNLIMITED)

      private var router: ROUTER? = null
      private var isConnected = false
      private var isVisible = false
      private var hiddenReason = VisibilityReason.Navigation
      private lateinit var logger: StrataScreenLogger

      // events объявлен выше приватного поля (KT-CLASS-5), а строится из него — присваивается после инициализации.
      init {
          events = eventQueue.receiveAsFlow()
      }

      /**
       * Подключение экрана: Router — при каждом (после поворота экран создаёт новый), хранилище и лог — при первом:
       * восстановление фич, запуск, [onCreate].
       */
      @StrataScreenHostApi
      public fun connect(
          handle: SavedStateHandle,
          router: ROUTER,
          logger: StrataScreenLogger,
      ) {
          this.router = router
          if (isConnected) return
          isConnected = true
          this.logger = logger
          val storage = FeatureStorage(handle)
          storage.restore(features)
          features.forEach { feature -> start(feature) }
          storage.register(features)
          onCreate()
      }

      /** Экран стал виден; причина — та, с которой он скрылся; первый показ — [VisibilityReason.Navigation]. */
      @StrataScreenHostApi
      public fun dispatchVisible() {
          if (isVisible) return
          isVisible = true
          onVisible(hiddenReason)
      }

      /** Экран скрылся по [reason]. */
      @StrataScreenHostApi
      public fun dispatchHidden(reason: VisibilityReason) {
          if (!isVisible) return
          isVisible = false
          hiddenReason = reason
          onHidden(reason)
      }

      /** Один раз за жизнь ViewModel, после запуска фич: одноразовая загрузка. */
      protected open fun onCreate() {
          // Экрану без одноразовой загрузки делать нечего.
      }

      /** Экран стал виден: обновление данных; при [VisibilityReason.ConfigurationChange] обычно ничего. */
      protected open fun onVisible(reason: VisibilityReason) {
          // Экрану без обновления при показе делать нечего.
      }

      /** Экран скрылся: остановка того, что нужно только видимому экрану. */
      protected open fun onHidden(reason: VisibilityReason) {
          // Экрану без реакции на скрытие делать нечего.
      }

      /** News без маркера: связь между фичами — `stats.accept(…)`. По умолчанию — предупреждение в лог экрана. */
      protected open fun onNews(news: Any) {
          logger.warn(message = "${this::class.simpleName}: News без получателя — $news")
      }

      private fun start(feature: Feature<*, *, *, *>) {
          feature.start(viewModelScope)
          feature.news
              .onEach { news -> deliver(news) }
              .launchIn(viewModelScope)
      }

      private fun deliver(news: Any) {
          when (news) {
              is NavigationNews -> dispatchNavigation(news)
              is ViewNews -> eventQueue.trySend(requireEvent(news))
              else -> onNews(news)
          }
      }

      private fun dispatchNavigation(news: NavigationNews) {
          val currentRouter = checkNotNull(router) { "${this::class.simpleName}: Router не подключён" }
          currentRouter.dispatch(news)
      }

      private fun requireEvent(news: ViewNews): EVENT {
          return checkNotNull(eventClass.safeCast(news)) {
              "${this::class.simpleName}: событие $news не типа ${eventClass.simpleName}"
          }
      }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-screen:desktopTest --tests '*StrataViewModelSpec*'` — `BUILD SUCCESSFUL`; случай `Foreign` не бросил — ⚠️ ошибка корутины не дошла до `runTest`: остановиться и спросить (вариант — `Thread.setDefaultUncaughtExceptionHandler` в тесте — логика в тесте, нужно согласие)
- [x] 4. Запустить `./gradlew :strata-screen:updateLegacyAbi`, затем `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [x] 5. Порог `strata-screen` — шаг «Порог» из «Технических деталей»
- [x] 6. Коммит — тест, код, дамп и порог вместе

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `NavigationNews` → Router, `ViewNews` → `events`, прочее → `onNews`
- [x] Крайние случаи обработаны: News навигации не типа Router и событие не типа View — исключение с понятным текстом; Router заменяется при повторном подключении; результат без обработки — предупреждение

## PR 4: состояние View собирается из фич
**Объём:** `strata-screen/…/viewmodel` (`StateSource`, `ViewStateOf`, `StrataViewModel`), спека; ≈ 8 файлов

### Задача 6: `viewStateOf`
- Создать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/viewmodel/StateSource.kt`
- Создать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/viewmodel/ViewStateOf.kt`
- Изменить: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/viewmodel/StrataViewModel.kt` — `createViewState`, `requireFeatures`
- Создать: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/viewmodel/ArityViewModel.kt`, `ViewStateOfSpec.kt`, `ViewStateOfSpecData.kt`
- Изменить: дамп API `strata-screen`

- [x] 1. Тест. `viewmodel/ViewStateOfSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.viewmodel

  const val ARITY_VALUE_1 = 1
  const val ARITY_VALUE_2 = 2
  const val ARITY_VALUE_3 = 3
  const val ARITY_VALUE_4 = 4
  const val ARITY_VALUE_5 = 5
  const val ARITY_VALUE_6 = 6
  const val ARITY_VALUE_7 = 7
  const val ARITY_VALUE_8 = 8
  const val ARITY_CHANGED_VALUE = 80
  const val ARITY_STATE_1 = "1"
  const val ARITY_STATE_2 = "12"
  const val ARITY_STATE_3 = "123"
  const val ARITY_STATE_4 = "1234"
  const val ARITY_STATE_5 = "12345"
  const val ARITY_STATE_6 = "123456"
  const val ARITY_STATE_7 = "1234567"
  const val ARITY_STATE_8 = "12345678"
  const val ARITY_CHANGED_STATE = "123456780"
  ```
  `viewmodel/ArityViewModel.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.viewmodel

  import io.github.nakulov.strata.core.Feature
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
  import io.github.nakulov.strata.screen.fixture.news.TestRouter
  import kotlinx.coroutines.flow.StateFlow

  // Все перегрузки viewStateOf; состояние View — строка из значений фич по порядку: проверяет и значения, и их места.
  // registered — фичи ViewModel, чтобы проверить фичу не из features.
  // Подавление согласовано в плане: по параметру на каждую фичу и вызовы viewStateOf с их перечислением.
  @Suppress("LongParameterList", "NamedArguments")
  class ArityViewModel(
      registered: List<Feature<*, *, *, *>>,
      feature1: ScreenTestFeature,
      feature2: ScreenTestFeature,
      feature3: ScreenTestFeature,
      feature4: ScreenTestFeature,
      feature5: ScreenTestFeature,
      feature6: ScreenTestFeature,
      feature7: ScreenTestFeature,
      feature8: ScreenTestFeature,
  ) : StrataViewModel<String, ScreenTestNews.Shown, TestRouter>(
      features = registered,
      eventClass = ScreenTestNews.Shown::class,
  ) {

      override val viewState: StateFlow<String> = viewStateOf(feature1) { value1 -> "$value1" }
      val two: StateFlow<String> = viewStateOf(feature1, feature2) { value1, value2 -> "$value1$value2" }
      val three: StateFlow<String> = viewStateOf(
          feature1,
          feature2,
          feature3,
      ) { value1, value2, value3 -> "$value1$value2$value3" }
      val four: StateFlow<String> = viewStateOf(
          feature1,
          feature2,
          feature3,
          feature4,
      ) { value1, value2, value3, value4 -> "$value1$value2$value3$value4" }
      val five: StateFlow<String> = viewStateOf(
          feature1,
          feature2,
          feature3,
          feature4,
          feature5,
      ) { value1, value2, value3, value4, value5 -> "$value1$value2$value3$value4$value5" }
      val six: StateFlow<String> = viewStateOf(
          feature1,
          feature2,
          feature3,
          feature4,
          feature5,
          feature6,
      ) { value1, value2, value3, value4, value5, value6 -> "$value1$value2$value3$value4$value5$value6" }
      val seven: StateFlow<String> = viewStateOf(
          feature1,
          feature2,
          feature3,
          feature4,
          feature5,
          feature6,
          feature7,
      ) { value1, value2, value3, value4, value5, value6, value7 ->
          "$value1$value2$value3$value4$value5$value6$value7"
      }
      val eight: StateFlow<String> = viewStateOf(
          feature1,
          feature2,
          feature3,
          feature4,
          feature5,
          feature6,
          feature7,
          feature8,
      ) { value1, value2, value3, value4, value5, value6, value7, value8 ->
          "$value1$value2$value3$value4$value5$value6$value7$value8"
      }
  }
  ```
  `viewmodel/ViewStateOfSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.viewmodel

  import androidx.lifecycle.SavedStateHandle
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.shouldThrowExactlyTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.strata.core.accept
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestAction
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature
  import io.github.nakulov.strata.screen.fixture.news.TestRouter
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.shouldBe
  import io.mockk.mockk
  import kotlinx.coroutines.Dispatchers
  import kotlinx.coroutines.ExperimentalCoroutinesApi
  import kotlinx.coroutines.test.UnconfinedTestDispatcher
  import kotlinx.coroutines.test.resetMain
  import kotlinx.coroutines.test.setMain

  @OptIn(ExperimentalCoroutinesApi::class, StrataScreenHostApi::class)
  class ViewStateOfSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // viewStateOf запускает сбор в viewModelScope в конструкторе: подмена Main — до создания ViewModel.
      Dispatchers.setMain(UnconfinedTestDispatcher())
      afterSpec { Dispatchers.resetMain() }

      val logger = mockk<StrataScreenLogger>(relaxUnitFun = true)
      val router = TestRouter(mockk(), logger)
      val feature1 = ScreenTestFeature(initialCount = ARITY_VALUE_1)
      val feature2 = ScreenTestFeature(initialCount = ARITY_VALUE_2)
      val feature3 = ScreenTestFeature(initialCount = ARITY_VALUE_3)
      val feature4 = ScreenTestFeature(initialCount = ARITY_VALUE_4)
      val feature5 = ScreenTestFeature(initialCount = ARITY_VALUE_5)
      val feature6 = ScreenTestFeature(initialCount = ARITY_VALUE_6)
      val feature7 = ScreenTestFeature(initialCount = ARITY_VALUE_7)
      val feature8 = ScreenTestFeature(initialCount = ARITY_VALUE_8)
      val viewModel = ArityViewModel(
          registered = listOf(
              feature1,
              feature2,
              feature3,
              feature4,
              feature5,
              feature6,
              feature7,
              feature8,
          ),
          feature1 = feature1,
          feature2 = feature2,
          feature3 = feature3,
          feature4 = feature4,
          feature5 = feature5,
          feature6 = feature6,
          feature7 = feature7,
          feature8 = feature8,
      )

      withGivens(
          nameFn = { case -> "состояние ${case.arg1}" },
          case(arg1 = ARITY_STATE_1, arg2 = viewModel.viewState),
          case(arg1 = ARITY_STATE_2, arg2 = viewModel.two),
          case(arg1 = ARITY_STATE_3, arg2 = viewModel.three),
          case(arg1 = ARITY_STATE_4, arg2 = viewModel.four),
          case(arg1 = ARITY_STATE_5, arg2 = viewModel.five),
          case(arg1 = ARITY_STATE_6, arg2 = viewModel.six),
          case(arg1 = ARITY_STATE_7, arg2 = viewModel.seven),
          case(arg1 = ARITY_STATE_8, arg2 = viewModel.eight),
      ) { expected, viewState ->
          shouldReturnTest(expected) {
              viewState.value
          }
      }
      given(name = "изменилось состояние последней фичи") {
          `when` {
              viewModel.connect(
                  handle = SavedStateHandle(),
                  router = router,
                  logger = logger,
              )
              feature8.accept(ScreenTestAction.Count(value = ARITY_CHANGED_VALUE))
              then {
                  viewModel.eight
                      .value shouldBe ARITY_CHANGED_STATE
              }
          }
      }
      shouldThrowExactlyTest<IllegalArgumentException> {
          ArityViewModel(
              registered = listOf(
                  feature1,
                  feature2,
                  feature3,
                  feature4,
                  feature5,
                  feature6,
                  feature7,
              ),
              feature1 = feature1,
              feature2 = feature2,
              feature3 = feature3,
              feature4 = feature4,
              feature5 = feature5,
              feature6 = feature6,
              feature7 = feature7,
              feature8 = feature8,
          )
      }
  })
  ```
- [x] 2. Минимальный код. `viewmodel/StateSource.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.viewmodel

  import io.github.nakulov.strata.core.Feature
  import kotlinx.coroutines.flow.Flow
  import kotlinx.coroutines.flow.combine
  import kotlinx.coroutines.flow.map

  // Состояние фич для viewStateOf: поток, текущее значение и фичи-источники. Текущее значение — начальное состояние
  // View без ожидания первого элемента; фичи — для проверки, что они из features ViewModel. Сочетания по две и по три
  // дают любое число фич до восьми — типизированно, без приведений.
  internal class StateSource<T>(
      val features: List<Feature<*, *, *, *>>,
      val flow: Flow<T>,
      private val valueSupplier: () -> T,
  ) {

      constructor(feature: Feature<*, T, *, *>) : this(
          features = listOf(feature),
          flow = feature.state,
          valueSupplier = {
              feature.state
                  .value
          },
      )

      fun getValue(): T {
          return valueSupplier()
      }

      fun <R> map(transformFunction: (T) -> R): StateSource<R> {
          return StateSource(
              features = features,
              flow = flow.map { value -> transformFunction(value) },
              valueSupplier = { transformFunction(getValue()) },
          )
      }

      fun <B, R> combineWith(second: StateSource<B>, transformFunction: (T, B) -> R): StateSource<R> {
          return StateSource(
              features = features + second.features,
              flow = combine(flow, second.flow) { value, secondValue -> transformFunction(value, secondValue) },
              valueSupplier = { transformFunction(getValue(), second.getValue()) },
          )
      }

      fun <B, C, R> combineWith(
          second: StateSource<B>,
          third: StateSource<C>,
          transformFunction: (T, B, C) -> R,
      ): StateSource<R> {
          return StateSource(
              features = features + second.features + third.features,
              flow = combine(
                  flow,
                  second.flow,
                  third.flow,
              ) { value, secondValue, thirdValue -> transformFunction(value, secondValue, thirdValue) },
              valueSupplier = {
                  transformFunction(
                      getValue(),
                      second.getValue(),
                      third.getValue(),
                  )
              },
          )
      }
  }
  ```
  `viewmodel/StrataViewModel.kt` — после `dispatchHidden` добавить, импорты `kotlinx.coroutines.flow.SharingStarted`, `kotlinx.coroutines.flow.stateIn`:
  ```kotlin
      internal fun <VS> createViewState(source: StateSource<VS>): StateFlow<VS> {
          requireFeatures(source.features)
          return source.flow
              .stateIn(
                  viewModelScope,
                  SharingStarted.Eagerly,
                  source.getValue(),
              )
      }
  ```
  над объявлением класса, после KDoc:
  ```kotlin
  // Подавление согласовано в плане: у базы ViewModel одна ответственность, функции — её жизненный цикл и состояние.
  @Suppress("TooManyFunctions")
  ```
  и в конец приватных методов:
  ```kotlin
      private fun requireFeatures(used: List<Feature<*, *, *, *>>) {
          val missing = used.filterNot { feature -> feature in features }
          require(missing.isEmpty()) { "${this::class.simpleName}: фичи не в features — $missing" }
      }
  ```
  `viewmodel/ViewStateOf.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.viewmodel

  import io.github.nakulov.strata.core.Feature
  import kotlinx.coroutines.flow.StateFlow

  /**
   * Состояние View из состояния фичи: `override val viewState = viewStateOf(search) { state -> mapper.map(state) }`.
   * Начальное значение — из текущего состояния, дальше — при каждом изменении. Фича не из `features` ViewModel —
   * [IllegalArgumentException] при создании.
   */
  public fun <S1, VS> StrataViewModel<*, *, *>.viewStateOf(
      feature1: Feature<*, S1, *, *>,
      mapFunction: (S1) -> VS,
  ): StateFlow<VS> {
      val source = StateSource(feature1)
          .map(mapFunction)
      return createViewState(source)
  }

  /** Состояние View из состояний двух фич; см. `viewStateOf` для одной. */
  public fun <S1, S2, VS> StrataViewModel<*, *, *>.viewStateOf(
      feature1: Feature<*, S1, *, *>,
      feature2: Feature<*, S2, *, *>,
      mapFunction: (S1, S2) -> VS,
  ): StateFlow<VS> {
      val source = StateSource(feature1)
          .combineWith(StateSource(feature2), mapFunction)
      return createViewState(source)
  }

  /** Состояние View из состояний трёх фич; см. `viewStateOf` для одной. */
  public fun <S1, S2, S3, VS> StrataViewModel<*, *, *>.viewStateOf(
      feature1: Feature<*, S1, *, *>,
      feature2: Feature<*, S2, *, *>,
      feature3: Feature<*, S3, *, *>,
      mapFunction: (S1, S2, S3) -> VS,
  ): StateFlow<VS> {
      val source = StateSource(feature1)
          .combineWith(
              StateSource(feature2),
              StateSource(feature3),
              mapFunction,
          )
      return createViewState(source)
  }

  /** Состояние View из состояний четырёх фич; см. `viewStateOf` для одной. */
  public fun <S1, S2, S3, S4, VS> StrataViewModel<*, *, *>.viewStateOf(
      feature1: Feature<*, S1, *, *>,
      feature2: Feature<*, S2, *, *>,
      feature3: Feature<*, S3, *, *>,
      feature4: Feature<*, S4, *, *>,
      mapFunction: (S1, S2, S3, S4) -> VS,
  ): StateFlow<VS> {
      val first = StateSource(feature1)
          .combineWith(StateSource(feature2)) { value1, value2 -> Pair(value1, value2) }
      val second = StateSource(feature3)
          .combineWith(StateSource(feature4)) { value3, value4 -> Pair(value3, value4) }
      val source = first.combineWith(second) { left, right ->
          mapFunction(
              left.first,
              left.second,
              right.first,
              right.second,
          )
      }
      return createViewState(source)
  }

  /** Состояние View из состояний пяти фич; см. `viewStateOf` для одной. */
  // Подавление согласовано в плане: параметров столько, сколько фич плюс функция сборки.
  @Suppress("LongParameterList")
  public fun <S1, S2, S3, S4, S5, VS> StrataViewModel<*, *, *>.viewStateOf(
      feature1: Feature<*, S1, *, *>,
      feature2: Feature<*, S2, *, *>,
      feature3: Feature<*, S3, *, *>,
      feature4: Feature<*, S4, *, *>,
      feature5: Feature<*, S5, *, *>,
      mapFunction: (S1, S2, S3, S4, S5) -> VS,
  ): StateFlow<VS> {
      val first = StateSource(feature1)
          .combineWith(
              StateSource(feature2),
              StateSource(feature3),
          ) { value1, value2, value3 -> Triple(value1, value2, value3) }
      val second = StateSource(feature4)
          .combineWith(StateSource(feature5)) { value4, value5 -> Pair(value4, value5) }
      val source = first.combineWith(second) { left, right ->
          mapFunction(
              left.first,
              left.second,
              left.third,
              right.first,
              right.second,
          )
      }
      return createViewState(source)
  }

  /** Состояние View из состояний шести фич; см. `viewStateOf` для одной. */
  // Подавление согласовано в плане: параметров столько, сколько фич плюс функция сборки.
  @Suppress("LongParameterList")
  public fun <S1, S2, S3, S4, S5, S6, VS> StrataViewModel<*, *, *>.viewStateOf(
      feature1: Feature<*, S1, *, *>,
      feature2: Feature<*, S2, *, *>,
      feature3: Feature<*, S3, *, *>,
      feature4: Feature<*, S4, *, *>,
      feature5: Feature<*, S5, *, *>,
      feature6: Feature<*, S6, *, *>,
      mapFunction: (S1, S2, S3, S4, S5, S6) -> VS,
  ): StateFlow<VS> {
      val first = StateSource(feature1)
          .combineWith(
              StateSource(feature2),
              StateSource(feature3),
          ) { value1, value2, value3 -> Triple(value1, value2, value3) }
      val second = StateSource(feature4)
          .combineWith(
              StateSource(feature5),
              StateSource(feature6),
          ) { value4, value5, value6 -> Triple(value4, value5, value6) }
      val source = first.combineWith(second) { left, right ->
          mapFunction(
              left.first,
              left.second,
              left.third,
              right.first,
              right.second,
              right.third,
          )
      }
      return createViewState(source)
  }

  /** Состояние View из состояний семи фич; см. `viewStateOf` для одной. */
  // Подавление согласовано в плане: параметров столько, сколько фич плюс функция сборки.
  @Suppress("LongParameterList")
  public fun <S1, S2, S3, S4, S5, S6, S7, VS> StrataViewModel<*, *, *>.viewStateOf(
      feature1: Feature<*, S1, *, *>,
      feature2: Feature<*, S2, *, *>,
      feature3: Feature<*, S3, *, *>,
      feature4: Feature<*, S4, *, *>,
      feature5: Feature<*, S5, *, *>,
      feature6: Feature<*, S6, *, *>,
      feature7: Feature<*, S7, *, *>,
      mapFunction: (S1, S2, S3, S4, S5, S6, S7) -> VS,
  ): StateFlow<VS> {
      val first = StateSource(feature1)
          .combineWith(
              StateSource(feature2),
              StateSource(feature3),
          ) { value1, value2, value3 -> Triple(value1, value2, value3) }
      val second = StateSource(feature4)
          .combineWith(
              StateSource(feature5),
              StateSource(feature6),
          ) { value4, value5, value6 -> Triple(value4, value5, value6) }
      val source = first.combineWith(
          second,
          StateSource(feature7),
      ) { left, middle, value7 ->
          mapFunction(
              left.first,
              left.second,
              left.third,
              middle.first,
              middle.second,
              middle.third,
              value7,
          )
      }
      return createViewState(source)
  }

  /** Состояние View из состояний восьми фич; см. `viewStateOf` для одной. */
  // Подавление согласовано в плане: параметров столько, сколько фич плюс функция сборки.
  @Suppress("LongParameterList")
  public fun <S1, S2, S3, S4, S5, S6, S7, S8, VS> StrataViewModel<*, *, *>.viewStateOf(
      feature1: Feature<*, S1, *, *>,
      feature2: Feature<*, S2, *, *>,
      feature3: Feature<*, S3, *, *>,
      feature4: Feature<*, S4, *, *>,
      feature5: Feature<*, S5, *, *>,
      feature6: Feature<*, S6, *, *>,
      feature7: Feature<*, S7, *, *>,
      feature8: Feature<*, S8, *, *>,
      mapFunction: (S1, S2, S3, S4, S5, S6, S7, S8) -> VS,
  ): StateFlow<VS> {
      val first = StateSource(feature1)
          .combineWith(
              StateSource(feature2),
              StateSource(feature3),
          ) { value1, value2, value3 -> Triple(value1, value2, value3) }
      val second = StateSource(feature4)
          .combineWith(
              StateSource(feature5),
              StateSource(feature6),
          ) { value4, value5, value6 -> Triple(value4, value5, value6) }
      val third = StateSource(feature7)
          .combineWith(StateSource(feature8)) { value7, value8 -> Pair(value7, value8) }
      val source = first.combineWith(
          second,
          third,
      ) { left, middle, right ->
          mapFunction(
              left.first,
              left.second,
              left.third,
              middle.first,
              middle.second,
              middle.third,
              right.first,
              right.second,
          )
      }
      return createViewState(source)
  }
  ```
- [x] 3. Запустить `./gradlew :strata-screen:desktopTest --tests '*ViewStateOfSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-screen:updateLegacyAbi`, затем `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [x] 5. Порог `strata-screen` — шаг «Порог» из «Технических деталей»
- [x] 6. Коммит — тест, код, дамп и порог вместе

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `viewStateOf` на 1–8 фич — начальное значение и изменение
- [x] Крайние случаи обработаны: фича не из `features` — `IllegalArgumentException`; значения стоят на своих местах

## PR 5: лог экрана задаёт приложение
**Объём:** `strata-screen/build.gradle.kts`, `log` (платформы и `LocalStrataScreenLogger`), спеки; ≈ 18 файлов

### Задача 7: лог платформы
- Изменить: `strata-screen/build.gradle.kts` — Compose и зависимости UI-тестов
- Создать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/log/PlatformLogger.kt`
- Создать: `strata-screen/src/androidMain/kotlin/io/github/nakulov/strata/screen/log/PlatformLogger.android.kt`, `AndroidLogger.kt`
- Создать: `strata-screen/src/desktopMain/kotlin/io/github/nakulov/strata/screen/log/PlatformLogger.desktop.kt`, `StderrLogger.kt`
- Создать: `strata-screen/src/androidHostTest/kotlin/io/github/nakulov/strata/screen/log/AndroidLoggerSpec.kt`, `AndroidLoggerSpecData.kt`, `PlatformLoggerSpec.kt`
- Создать: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/log/StderrLoggerSpec.kt`, `StderrLoggerSpecData.kt`, `PlatformLoggerSpec.kt`

- [x] 1. Тест. `strata-screen/build.gradle.kts` — в `plugins` после `alias(libs.plugins.strata.library)`: `alias(libs.plugins.strata.compose)`; комментарий плагина сериализации — «Тесты сохраняют @Serializable-модель фичи и маршруты.»; в `sourceSets` после `commonTest.dependencies { … }`:
  ```kotlin
          // UI-тесты Compose — только на десктопе: Android host-тестам нужен Robolectric.
          getByName(/* name = */ "desktopTest").dependencies {
              implementation(libs.compose.foundation)
              implementation(libs.compose.ui.test)
              implementation(compose.desktop.currentOs)
          }
  ```
  `androidHostTest/…/log/AndroidLoggerSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.log

  const val ANDROID_LOG_TAG = "Strata"
  const val ANDROID_LOG_WARNING = "предупреждение"
  ```
  `androidHostTest/…/log/AndroidLoggerSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.log

  import android.util.Log
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.every
  import io.mockk.mockkStatic
  import io.mockk.verifySequence

  // Единственный тест с подменой android.util.Log: дальше код и тесты работают с StrataScreenLogger.
  class AndroidLoggerSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      given(name = "лог Android") {
          mockkStatic(Log::class) {
              every { Log.w(ANDROID_LOG_TAG, ANDROID_LOG_WARNING) } returns 0
              `when` {
                  AndroidLogger()
                      .warn(ANDROID_LOG_WARNING)
                  then {
                      verifySequence { Log.w(ANDROID_LOG_TAG, ANDROID_LOG_WARNING) }
                  }
              }
          }
      }
  })
  ```
  `androidHostTest/…/log/PlatformLoggerSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.log

  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.kotest.core.spec.style.BehaviorSpec

  class PlatformLoggerSpec : BehaviorSpec({
      shouldReturnTest(expected = AndroidLogger::class) {
          createPlatformLogger()::class
      }
  })
  ```
  `desktopTest/…/log/StderrLoggerSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.log

  const val STDERR_WARNING = "предупреждение"
  ```
  `desktopTest/…/log/StderrLoggerSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.log

  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.excludeRecords
  import io.mockk.mockk
  import io.mockk.verifySequence
  import java.io.PrintStream

  // Единственный тест с подменой System.err: дальше код и тесты работают с StrataScreenLogger.
  class StderrLoggerSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // Gradle сбрасывает System.err в начале теста — flush не запись лога.
      val stream = mockk<PrintStream>(relaxUnitFun = true) {
          excludeRecords { this@mockk.flush() }
      }

      given(name = "лог в System.err") {
          val systemErr = System.err
          System.setErr(stream)
          `when` {
              StderrLogger()
                  .warn(STDERR_WARNING)
              System.setErr(systemErr)
              then {
                  verifySequence { stream.println(STDERR_WARNING) }
              }
          }
      }
  })
  ```
  `desktopTest/…/log/PlatformLoggerSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.log

  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.kotest.core.spec.style.BehaviorSpec

  class PlatformLoggerSpec : BehaviorSpec({
      shouldReturnTest(expected = StderrLogger::class) {
          createPlatformLogger()::class
      }
  })
  ```
- [x] 2. Минимальный код. `log/PlatformLogger.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.log

  internal expect fun createPlatformLogger(): StrataScreenLogger
  ```
  `androidMain/…/log/PlatformLogger.android.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.log

  internal actual fun createPlatformLogger(): StrataScreenLogger {
      return AndroidLogger()
  }
  ```
  `androidMain/…/log/AndroidLogger.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.log

  import android.util.Log

  private const val LOG_TAG = "Strata"

  // Обёртка над android.util.Log: системный вызов — только здесь.
  internal class AndroidLogger : StrataScreenLogger {

      override fun warn(message: String) {
          Log.w(LOG_TAG, message)
      }
  }
  ```
  `desktopMain/…/log/PlatformLogger.desktop.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.log

  internal actual fun createPlatformLogger(): StrataScreenLogger {
      return StderrLogger()
  }
  ```
  `desktopMain/…/log/StderrLogger.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.log

  // Обёртка над System.err: системный вызов — только здесь.
  internal class StderrLogger : StrataScreenLogger {

      override fun warn(message: String) {
          System.err.println(message)
      }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-screen:desktopTest --tests '*LoggerSpec*'` и `./gradlew :strata-screen:testAndroidHostTest --tests '*LoggerSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 8: `LocalStrataScreenLogger`
- Создать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/log/LocalStrataScreenLogger.kt`
- Создать: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/log/LoggerName.kt`, `LocalStrataScreenLoggerSpec.kt`, `LocalStrataScreenLoggerSpecData.kt`
- Изменить: дамп API `strata-screen`

- [x] 1. Тест. `desktopTest/…/log/LoggerName.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.log

  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable

  // Имя класса лога композиции — текстом: UI-тест видит, какой лог действует по умолчанию.
  @Composable
  fun LoggerName() {
      val logger = LocalStrataScreenLogger.current
      val loggerName = logger::class.simpleName
      BasicText(text = loggerName.orEmpty())
  }
  ```
  `desktopTest/…/log/LocalStrataScreenLoggerSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.log

  const val STDERR_LOGGER_NAME = "StderrLogger"
  ```
  `desktopTest/…/log/LocalStrataScreenLoggerSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.log

  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.onNodeWithText
  import androidx.compose.ui.test.runComposeUiTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.kotest.core.spec.style.BehaviorSpec

  @OptIn(ExperimentalTestApi::class)
  class LocalStrataScreenLoggerSpec : BehaviorSpec({
      given(name = "приложение не задало лог") {
          `when` {
              then {
                  runComposeUiTest {
                      setContent { LoggerName() }
                      onNodeWithText(STDERR_LOGGER_NAME).assertExists()
                  }
              }
          }
      }
  })
  ```
- [x] 2. Минимальный код. `log/LocalStrataScreenLogger.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.log

  import androidx.compose.runtime.ProvidableCompositionLocal
  import androidx.compose.runtime.staticCompositionLocalOf

  /**
   * Лог экранов приложения — в корне композиции рядом со `StrataNavHost`: `CompositionLocalProvider(
   * LocalStrataScreenLogger provides StrataScreenLogger { message -> appLog.warn(message) })`. `StrataScreen` читает
   * его при подключении ViewModel и передаёт ей и Router. По умолчанию — лог платформы: Android `Log.w` с тегом
   * `Strata`, десктоп `System.err`.
   */
  public val LocalStrataScreenLogger: ProvidableCompositionLocal<StrataScreenLogger> =
      staticCompositionLocalOf { createPlatformLogger() }
  ```
- [x] 3. Запустить `./gradlew :strata-screen:desktopTest --tests '*LocalStrataScreenLoggerSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-screen:updateLegacyAbi`, затем `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [x] 5. Порог `strata-screen` — шаг «Порог» из «Технических деталей»
- [x] 6. Коммит — тест, код, дамп и порог вместе

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: лог по умолчанию — платформы; Android — `Log.w` с тегом `Strata`, десктоп — `System.err`
- [x] Крайние случаи обработаны: приложение не задало лог — действует лог платформы

## PR 6: платформа сообщает видимость экрана с причиной
**Объём:** `gradle/libs.versions.toml`, `strata-screen/build.gradle.kts`, `visibility` (common, Android, десктоп), манифест, спеки; ≈ 20 файлов

### Задача 9: `VisibilityTracker`
- Создать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/visibility/HideReasonSource.kt`, `VisibilityTracker.kt`
- Создать: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/visibility/VisibilityTrackerSpec.kt`

- [x] 1. Тест. `visibility/VisibilityTrackerSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.visibility

  import androidx.lifecycle.Lifecycle
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.confirmVerified
  import io.mockk.every
  import io.mockk.mockk
  import io.mockk.verifySequence

  class VisibilityTrackerSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val reasonSource = mockk<HideReasonSource> {
          every { getStopReason() } returns VisibilityReason.AppForeground
          every { getLeaveReason() } returns VisibilityReason.Navigation
      }
      val visibleAction = mockk<() -> Unit>(relaxed = true)
      val hiddenConsumer = mockk<(VisibilityReason) -> Unit>(relaxed = true)
      val tracker = VisibilityTracker(
          reasonSource = reasonSource,
          visibleAction = visibleAction,
          hiddenConsumer = hiddenConsumer,
      )

      given(name = "в композиции, lifecycle ещё не запущен") {
          `when` {
              tracker.enterComposition()
              then {
                  confirmVerified(visibleAction, hiddenConsumer)
              }
          }
      }
      given(name = "в композиции, lifecycle запущен и остановлен") {
          `when` {
              tracker.enterComposition()
              tracker.onLifecycleEvent(Lifecycle.Event.ON_START)
              tracker.onLifecycleEvent(Lifecycle.Event.ON_RESUME)
              tracker.onLifecycleEvent(Lifecycle.Event.ON_STOP)
              then {
                  verifySequence {
                      visibleAction()
                      hiddenConsumer(VisibilityReason.AppForeground)
                  }
              }
          }
      }
      given(name = "уход из композиции видимого экрана") {
          `when` {
              tracker.onLifecycleEvent(Lifecycle.Event.ON_START)
              tracker.enterComposition()
              tracker.leaveComposition()
              then {
                  verifySequence {
                      visibleAction()
                      hiddenConsumer(VisibilityReason.Navigation)
                  }
              }
          }
      }
      given(name = "уход из композиции после остановки lifecycle") {
          `when` {
              tracker.enterComposition()
              tracker.onLifecycleEvent(Lifecycle.Event.ON_START)
              tracker.onLifecycleEvent(Lifecycle.Event.ON_STOP)
              tracker.leaveComposition()
              then {
                  verifySequence {
                      visibleAction()
                      hiddenConsumer(VisibilityReason.AppForeground)
                  }
              }
          }
      }
  })
  ```
- [x] 2. Минимальный код. `visibility/HideReasonSource.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.visibility

  import io.github.nakulov.strata.screen.viewmodel.VisibilityReason

  // Причина скрытия зависит от платформы: Android — смена конфигурации и другие Activity, десктоп — окно.
  internal interface HideReasonSource {

      // lifecycle экрана опустился ниже STARTED.
      fun getStopReason(): VisibilityReason

      // View экрана ушла из композиции.
      fun getLeaveReason(): VisibilityReason
  }
  ```
  `visibility/VisibilityTracker.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.visibility

  import androidx.lifecycle.Lifecycle
  import io.github.nakulov.strata.screen.viewmodel.VisibilityReason

  // Экран виден, пока View в композиции и lifecycle ≥ STARTED; трекер сообщает только переходы.
  internal class VisibilityTracker(
      private val reasonSource: HideReasonSource,
      private val visibleAction: () -> Unit,
      private val hiddenConsumer: (VisibilityReason) -> Unit,
  ) {

      private var isInComposition = false
      private var isStarted = false

      fun enterComposition() {
          isInComposition = true
          showIfVisible()
      }

      fun leaveComposition() {
          if (isVisible()) {
              hiddenConsumer(reasonSource.getLeaveReason())
          }
          isInComposition = false
      }

      fun onLifecycleEvent(event: Lifecycle.Event) {
          when (event) {
              Lifecycle.Event.ON_START -> start()

              Lifecycle.Event.ON_STOP -> stop()

              else -> {
                  // Видимость меняют только ON_START и ON_STOP.
              }
          }
      }

      private fun start() {
          isStarted = true
          showIfVisible()
      }

      private fun stop() {
          if (isVisible()) {
              hiddenConsumer(reasonSource.getStopReason())
          }
          isStarted = false
      }

      private fun showIfVisible() {
          if (isVisible()) {
              visibleAction()
          }
      }

      private fun isVisible(): Boolean = isInComposition && isStarted
  }
  ```
- [x] 3. Запустить `./gradlew :strata-screen:desktopTest --tests '*VisibilityTrackerSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 10: причина скрытия на Android
- Изменить: `gradle/libs.versions.toml` — `androidx-startup`
- Изменить: `strata-screen/build.gradle.kts` — `androidMain`
- Создать: `strata-screen/src/androidMain/kotlin/io/github/nakulov/strata/screen/visibility/StartedActivities.kt`, `StartedActivitiesInitializer.kt`, `ActivityHideReasonSource.kt`
- Создать: `strata-screen/src/androidMain/AndroidManifest.xml`
- Создать: `strata-screen/src/androidHostTest/kotlin/io/github/nakulov/strata/screen/visibility/StartedActivitiesSpec.kt`, `StartedActivitiesInitializerSpec.kt`, `ActivityHideReasonSourceSpec.kt`

- [x] 1. Тест. `libs.versions.toml` — в `[versions]` после `androidx-activity`: `androidx-startup = "1.1.1"`; в `[libraries]` после `savedstate`: `androidx-startup-runtime = { module = "androidx.startup:startup-runtime", version.ref = "androidx-startup" }`. `build.gradle.kts` — в `sourceSets` после `commonMain.dependencies { … }`:
  ```kotlin
          androidMain.dependencies {
              implementation(libs.androidx.startup.runtime)
          }
  ```
  `StartedActivitiesSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.visibility

  import android.app.Activity
  import android.os.Bundle
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.mockk

  class StartedActivitiesSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val first = mockk<Activity>()
      val second = mockk<Activity>()
      val bundle = mockk<Bundle>()
      val activities = StartedActivities()

      given(name = "поверх запущена другая Activity") {
          activities.onActivityStarted(first)
          activities.onActivityStarted(second)
          shouldReturnTest(expected = true) {
              activities.hasStartedExcept(first)
          }
      }
      given(name = "запущена только эта Activity") {
          activities.onActivityStarted(first)
          shouldReturnTest(expected = false) {
              activities.hasStartedExcept(first)
          }
      }
      given(name = "другая Activity остановлена") {
          activities.onActivityStarted(first)
          activities.onActivityStarted(second)
          activities.onActivityStopped(second)
          shouldReturnTest(expected = false) {
              activities.hasStartedExcept(first)
          }
      }
      given(name = "создание, показ, пауза, сохранение и уничтожение не запускают Activity") {
          activities.onActivityStarted(first)
          activities.onActivityCreated(second, bundle)
          activities.onActivityResumed(second)
          activities.onActivityPaused(second)
          activities.onActivitySaveInstanceState(second, bundle)
          activities.onActivityDestroyed(second)
          shouldReturnTest(expected = false) {
              activities.hasStartedExcept(first)
          }
      }
  })
  ```
  `StartedActivitiesInitializerSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.visibility

  import android.app.Application
  import android.content.Context
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.every
  import io.mockk.justRun
  import io.mockk.mockk
  import io.mockk.verifySequence

  class StartedActivitiesInitializerSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val application = mockk<Application> {
          justRun { registerActivityLifecycleCallbacks(any()) }
      }
      val context = mockk<Context> {
          every { applicationContext } returns application
      }
      val initializer = StartedActivitiesInitializer()

      given(name = "запуск процесса") {
          `when` {
              val activities = initializer.create(context)
              then {
                  verifySequence { application.registerActivityLifecycleCallbacks(activities) }
              }
          }
      }
      shouldReturnTest(expected = emptyList()) {
          initializer.dependencies()
      }
  })
  ```
  `ActivityHideReasonSourceSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.visibility

  import android.app.Activity
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.every
  import io.mockk.mockk

  class ActivityHideReasonSourceSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val activity = mockk<Activity>()
      val startedActivities = mockk<StartedActivities>()
      val source = ActivityHideReasonSource(activity, startedActivities)

      withGivens(
          nameFn = { case -> "остановка: смена конфигурации ${case.arg1}, другая Activity ${case.arg2}" },
          case(
              arg1 = true,
              arg2 = true,
              arg3 = VisibilityReason.ConfigurationChange,
          ),
          case(
              arg1 = false,
              arg2 = true,
              arg3 = VisibilityReason.Navigation,
          ),
          case(
              arg1 = false,
              arg2 = false,
              arg3 = VisibilityReason.AppForeground,
          ),
      ) { isChangingConfigurations, hasOtherStarted, expected ->
          every { activity.isChangingConfigurations } returns isChangingConfigurations
          every { startedActivities.hasStartedExcept(activity) } returns hasOtherStarted
          shouldReturnTest(expected) {
              source.getStopReason()
          }
      }
      withGivens(
          nameFn = { case -> "уход из композиции: смена конфигурации ${case.arg1}" },
          case(arg1 = true, arg2 = VisibilityReason.ConfigurationChange),
          case(arg1 = false, arg2 = VisibilityReason.Navigation),
      ) { isChangingConfigurations, expected ->
          every { activity.isChangingConfigurations } returns isChangingConfigurations
          shouldReturnTest(expected) {
              source.getLeaveReason()
          }
      }
  })
  ```
- [x] 2. Минимальный код. `StartedActivities.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.visibility

  import android.app.Activity
  import android.app.Application
  import android.os.Bundle

  // Запущенные Activity процесса — сразу, без задержки ProcessLifecycleOwner (700 мс): экран отличает уход приложения
  // в фон от Activity поверх в момент своего ON_STOP.
  internal class StartedActivities : Application.ActivityLifecycleCallbacks {

      private val activities = mutableSetOf<Activity>()

      override fun onActivityStarted(activity: Activity) {
          activities += activity
      }

      override fun onActivityStopped(activity: Activity) {
          activities -= activity
      }

      override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
          // Создание Activity не запускает её.
      }

      override fun onActivityResumed(activity: Activity) {
          // Запуск считается по onActivityStarted.
      }

      override fun onActivityPaused(activity: Activity) {
          // Остановка считается по onActivityStopped.
      }

      override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {
          // Сохранение состояния запуск не меняет.
      }

      override fun onActivityDestroyed(activity: Activity) {
          // Уничтожению всегда предшествует onActivityStopped.
      }

      // ON_STOP lifecycle экрана приходит раньше onActivityStopped: своя Activity ещё в счёте.
      fun hasStartedExcept(activity: Activity): Boolean {
          return (activities - activity).isNotEmpty()
      }
  }
  ```
  `StartedActivitiesInitializer.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.visibility

  import android.app.Application
  import android.content.Context
  import androidx.startup.Initializer

  // androidx.startup создаёт его при запуске процесса (манифест модуля) — до первой Activity; экран берёт тот же
  // экземпляр через AppInitializer.
  internal class StartedActivitiesInitializer : Initializer<StartedActivities> {

      override fun create(context: Context): StartedActivities {
          val activities = StartedActivities()
          val application = context.applicationContext as Application
          application.registerActivityLifecycleCallbacks(activities)
          return activities
      }

      override fun dependencies(): List<Class<out Initializer<*>>> {
          return emptyList()
      }
  }
  ```
  `ActivityHideReasonSource.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.visibility

  import android.app.Activity
  import io.github.nakulov.strata.screen.viewmodel.VisibilityReason

  // Обёртка над Activity: смена конфигурации и другие запущенные Activity — только здесь.
  internal class ActivityHideReasonSource(
      private val activity: Activity,
      private val startedActivities: StartedActivities,
  ) : HideReasonSource {

      override fun getStopReason(): VisibilityReason {
          if (activity.isChangingConfigurations) return VisibilityReason.ConfigurationChange
          return if (startedActivities.hasStartedExcept(activity)) {
              VisibilityReason.Navigation
          } else {
              VisibilityReason.AppForeground
          }
      }

      override fun getLeaveReason(): VisibilityReason {
          return if (activity.isChangingConfigurations) {
              VisibilityReason.ConfigurationChange
          } else {
              VisibilityReason.Navigation
          }
      }
  }
  ```
  `AndroidManifest.xml`:
  ```xml
  <?xml version="1.0" encoding="utf-8"?>
  <manifest xmlns:android="http://schemas.android.com/apk/res/android"
      xmlns:tools="http://schemas.android.com/tools">

      <application>
          <!-- Счёт запущенных Activity с запуска процесса: причина скрытия экрана (strata-screen). -->
          <provider
              android:name="androidx.startup.InitializationProvider"
              android:authorities="${applicationId}.androidx-startup"
              android:exported="false"
              tools:node="merge">
              <meta-data
                  android:name="io.github.nakulov.strata.screen.visibility.StartedActivitiesInitializer"
                  android:value="androidx.startup" />
          </provider>
      </application>
  </manifest>
  ```
- [x] 3. Запустить `./gradlew :strata-screen:testAndroidHostTest --tests '*StartedActivities*'` и `./gradlew :strata-screen:testAndroidHostTest --tests '*ActivityHideReasonSourceSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-screen:processAndroidMainManifest`, затем `grep -r StartedActivitiesInitializer strata-screen/build/intermediates` — строка `meta-data` найдена; `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 11: причина скрытия на десктопе
- Создать: `strata-screen/src/desktopMain/kotlin/io/github/nakulov/strata/screen/visibility/WindowHideReasonSource.kt`
- Создать: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/visibility/WindowHideReasonSourceSpec.kt`

- [x] 1. Тест. `WindowHideReasonSourceSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.visibility

  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
  import io.kotest.core.spec.style.BehaviorSpec

  class WindowHideReasonSourceSpec : BehaviorSpec({
      shouldReturnTest(expected = VisibilityReason.AppForeground) {
          WindowHideReasonSource.getStopReason()
      }
      shouldReturnTest(expected = VisibilityReason.Navigation) {
          WindowHideReasonSource.getLeaveReason()
      }
  })
  ```
- [x] 2. Минимальный код. `WindowHideReasonSource.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.visibility

  import io.github.nakulov.strata.screen.viewmodel.VisibilityReason

  // Десктоп: lifecycle окна опускается ниже STARTED, только когда окно свёрнуто; смены конфигурации нет.
  internal object WindowHideReasonSource : HideReasonSource {

      override fun getStopReason(): VisibilityReason = VisibilityReason.AppForeground

      override fun getLeaveReason(): VisibilityReason = VisibilityReason.Navigation
  }
  ```
- [x] 3. Запустить `./gradlew :strata-screen:desktopTest --tests '*WindowHideReasonSourceSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 12: `VisibilityEffect`
- Изменить: `gradle/libs.versions.toml` — `lifecycle-runtime-compose`
- Изменить: `strata-screen/build.gradle.kts` — `lifecycle-runtime-compose`, `activity-compose`
- Создать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/visibility/VisibilityEffect.kt`, `RememberHideReasonSource.kt`
- Создать: `strata-screen/src/androidMain/kotlin/io/github/nakulov/strata/screen/visibility/RememberHideReasonSource.android.kt`
- Создать: `strata-screen/src/desktopMain/kotlin/io/github/nakulov/strata/screen/visibility/RememberHideReasonSource.desktop.kt`
- Создать: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/visibility/VisibilityHost.kt`, `VisibilityEffectSpec.kt`

- [x] 1. Тест. `libs.versions.toml` — в `[libraries]` после `lifecycle-viewmodel-navigation3`: `lifecycle-runtime-compose = { module = "org.jetbrains.androidx.lifecycle:lifecycle-runtime-compose", version.ref = "jetbrains-lifecycle" }`. `build.gradle.kts` — в `commonMain.dependencies` после `api(libs.lifecycle.viewmodel.savedstate)`: `api(libs.lifecycle.runtime.compose)`; в `androidMain.dependencies` после `implementation(libs.androidx.startup.runtime)`: `implementation(libs.androidx.activity.compose)`.
  `build.gradle.kts` — после блока `standards { … }`:
  ```kotlin
  kover {
      reports {
          filters {
              excludes {
                  // Склейка Android: @Composable берёт LocalActivity, в host-тестах без Activity его не вызвать;
                  // логику проверяет ActivityHideReasonSourceSpec.
                  classes(
                      "io.github.nakulov.strata.screen.visibility.RememberHideReasonSource_androidKt",
                      "io.github.nakulov.strata.screen.visibility.RememberHideReasonSource_androidKt\$*",
                  )
              }
          }
      }
  }
  ```
  `desktopTest/…/visibility/VisibilityHost.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.visibility

  import androidx.compose.runtime.Composable
  import io.github.nakulov.strata.screen.viewmodel.VisibilityReason

  // Экран для теста видимости: isShown = false снимает его из композиции до конца теста.
  @Composable
  fun VisibilityHost(
      isShown: Boolean,
      visibleAction: () -> Unit,
      hiddenConsumer: (VisibilityReason) -> Unit,
  ) {
      if (!isShown) return
      VisibilityEffect(visibleAction = visibleAction, hiddenConsumer = hiddenConsumer)
  }
  ```
  `desktopTest/…/visibility/VisibilityEffectSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.visibility

  import androidx.compose.runtime.mutableStateOf
  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.runComposeUiTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.excludeRecords
  import io.mockk.mockk
  import io.mockk.verifySequence

  @OptIn(ExperimentalTestApi::class)
  class VisibilityEffectSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val visibleAction = mockk<() -> Unit>(relaxed = true)
      val hiddenConsumer = mockk<(VisibilityReason) -> Unit>(relaxed = true)
      excludeRecords {
          visibleAction.equals(any())
          hiddenConsumer.equals(any())
      }
      val isShown = mutableStateOf(value = true)

      given(name = "экран показан и снят из композиции") {
          `when` {
              runComposeUiTest {
                  setContent {
                      VisibilityHost(
                          isShown = isShown.value,
                          visibleAction = visibleAction,
                          hiddenConsumer = hiddenConsumer,
                      )
                  }
                  waitForIdle()
                  isShown.value = false
                  waitForIdle()
              }
              then {
                  verifySequence {
                      visibleAction()
                      hiddenConsumer(VisibilityReason.Navigation)
                  }
              }
          }
      }
  })
  ```
- [x] 2. Минимальный код. `visibility/RememberHideReasonSource.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.visibility

  import androidx.compose.runtime.Composable

  @Composable
  internal expect fun rememberHideReasonSource(): HideReasonSource
  ```
  `androidMain/…/visibility/RememberHideReasonSource.android.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.visibility

  import androidx.activity.compose.LocalActivity
  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.remember
  import androidx.startup.AppInitializer

  private const val NO_ACTIVITY = "Нет LocalActivity: экран Strata на Android рисуется внутри Activity"

  // Счёт запущенных Activity — тот же экземпляр, что создал androidx.startup при запуске процесса.
  @Composable
  internal actual fun rememberHideReasonSource(): HideReasonSource {
      val activity = checkNotNull(LocalActivity.current) { NO_ACTIVITY }
      return remember(activity) {
          val startedActivities = AppInitializer.getInstance(activity)
              .initializeComponent(StartedActivitiesInitializer::class.java)
          ActivityHideReasonSource(activity, startedActivities)
      }
  }
  ```
  `desktopMain/…/visibility/RememberHideReasonSource.desktop.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.visibility

  import androidx.compose.runtime.Composable

  @Composable
  internal actual fun rememberHideReasonSource(): HideReasonSource {
      return WindowHideReasonSource
  }
  ```
  `visibility/VisibilityEffect.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.visibility

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.DisposableEffect
  import androidx.compose.runtime.getValue
  import androidx.compose.runtime.rememberUpdatedState
  import androidx.lifecycle.LifecycleEventObserver
  import androidx.lifecycle.compose.LocalLifecycleOwner
  import io.github.nakulov.strata.screen.viewmodel.VisibilityReason

  // Видимость экрана из композиции и lifecycle: вход и уход View, ON_START и ON_STOP — в VisibilityTracker.
  @Composable
  internal fun VisibilityEffect(visibleAction: () -> Unit, hiddenConsumer: (VisibilityReason) -> Unit) {
      val lifecycleOwner = LocalLifecycleOwner.current
      val lifecycle = lifecycleOwner.lifecycle
      val reasonSource = rememberHideReasonSource()
      val currentVisibleAction by rememberUpdatedState(visibleAction)
      val currentHiddenConsumer by rememberUpdatedState(hiddenConsumer)
      DisposableEffect(lifecycle, reasonSource) {
          val tracker = VisibilityTracker(
              reasonSource = reasonSource,
              visibleAction = { currentVisibleAction() },
              hiddenConsumer = { reason -> currentHiddenConsumer(reason) },
          )
          val observer = LifecycleEventObserver { _, event -> tracker.onLifecycleEvent(event) }
          tracker.enterComposition()
          lifecycle.addObserver(observer)
          onDispose {
              lifecycle.removeObserver(observer)
              tracker.leaveComposition()
          }
      }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-screen:desktopTest --tests '*VisibilityEffectSpec*'` — `BUILD SUCCESSFUL`; `visibleAction` не вызван — ⚠️ `runComposeUiTest` не даёт `LocalLifecycleOwner` в STARTED: остановиться, сообщить с выводом (вариант — `LocalLifecycleOwner provides` тестового владельца в `VisibilityHost`)
- [x] 4. Запустить `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [x] 5. Порог `strata-screen` — шаг «Порог» из «Технических деталей»
- [x] 6. Коммит — тест, код и порог вместе

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: причины по правилам «Технических деталей» на Android и десктопе; видимость из композиции и lifecycle
- [x] Крайние случаи обработаны: своя Activity ещё в счёте на `ON_STOP`; уход из композиции после остановки lifecycle — одно скрытие

## PR 7: экран на Compose собирает ViewModel, View и Router
**Объём:** `strata-navigation` — lifecycle владельца хоста (`host`, сборка, README, дампы, спека хоста); `strata-screen/build.gradle.kts`, `visibility`, `view`, `host`, фикстуры `fixture/view`, `fixture/viewmodel`, UI-спеки; ≈ 33 файла

### Задача 13: `StrataView`
- Изменить: `strata-screen/build.gradle.kts` — `commonTest` Compose, `desktopTest` держатель навигации
- Создать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/view/StrataView.kt`
- Создать: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture/view/TestView.kt`, `TestViewTexts.kt`, `ScreenTestRoute.kt`
- Изменить: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture/viewmodel/ScreenTestEvents.kt` — `onEvent`
- Создать: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/view/StrataViewSpec.kt`, `StrataViewSpecData.kt`
- Изменить: дамп API `strata-screen`

- [x] 1. Тест. `build.gradle.kts` — в `commonTest.dependencies` после `implementation(libs.kotlinx.coroutines.test)`: `implementation(libs.compose.foundation)`; в `desktopTest` первой строкой: `implementation(projects.strataNavigationTest)`.
  `fixture/viewmodel/ScreenTestEvents.kt` — добавить импорт `io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews` и метод:
  ```kotlin
      fun onEvent(event: ScreenTestNews.Shown)
  ```
  `fixture/view/ScreenTestRoute.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.fixture.view

  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  // Без @Serializable: родитель не корень сериализации — Screens сохраняет маршруты полиморфно по классам экранов.
  sealed interface ScreenTestRoute : Route {

      @Serializable
      @SerialName("home")
      data object Home : ScreenTestRoute

      @Serializable
      @SerialName("next")
      data object Next : ScreenTestRoute

      @Serializable
      @SerialName("picker")
      data object Picker : ScreenTestRoute
  }
  ```
  `fixture/view/TestViewTexts.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.fixture.view

  const val SCREEN_COUNT_PREFIX = "Счёт: "
  const val SCREEN_SHOW_LABEL = "Показать"
  const val SCREEN_OPEN_LABEL = "Открыть выбор"
  ```
  `fixture/view/TestView.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.fixture.view

  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Modifier
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
  import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestActions
  import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestEvents
  import io.github.nakulov.strata.screen.view.StrataView

  class TestView(
      private val events: ScreenTestEvents,
  ) : StrataView<Int, ScreenTestNews.Shown, ScreenTestActions>() {

      @Composable
      override fun Content(state: Int, actions: ScreenTestActions) {
          Column {
              BasicText(text = SCREEN_COUNT_PREFIX + state)
              BasicText(
                  text = SCREEN_SHOW_LABEL,
                  modifier = Modifier.clickable { actions.emit(ScreenTestNews.Shown(count = state)) },
              )
              BasicText(
                  text = SCREEN_OPEN_LABEL,
                  modifier = Modifier.clickable { actions.emit(createOpenPicker()) },
              )
          }
      }

      override suspend fun onEvent(event: ScreenTestNews.Shown) {
          events.onEvent(event)
      }

      private fun createOpenPicker(): ScreenTestNews {
          return ScreenTestNews.Opened(command = NavigationCommand.Push(route = ScreenTestRoute.Picker))
      }
  }
  ```
  `view/StrataViewSpecData.kt` (`desktopTest`):
  ```kotlin
  package io.github.nakulov.strata.screen.view

  const val VIEW_SHOWN_COUNT = 7
  const val VIEW_SHOWN_TEXT = "Счёт: 7"
  ```
  `view/StrataViewSpec.kt` (`desktopTest`):
  ```kotlin
  package io.github.nakulov.strata.screen.view

  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.onNodeWithText
  import androidx.compose.ui.test.performClick
  import androidx.compose.ui.test.runComposeUiTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
  import io.github.nakulov.strata.screen.fixture.view.SCREEN_SHOW_LABEL
  import io.github.nakulov.strata.screen.fixture.view.TestView
  import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestActions
  import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestEvents
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.mockk
  import io.mockk.verifySequence
  import kotlinx.coroutines.Dispatchers
  import kotlinx.coroutines.ExperimentalCoroutinesApi
  import kotlinx.coroutines.flow.MutableStateFlow
  import kotlinx.coroutines.flow.flowOf
  import kotlinx.coroutines.test.UnconfinedTestDispatcher
  import kotlinx.coroutines.test.resetMain
  import kotlinx.coroutines.test.setMain

  @OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
  class StrataViewSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // StrataView.collectEvents собирает на Dispatchers.Main.immediate: на десктопе Main нет, подмена — до теста.
      Dispatchers.setMain(UnconfinedTestDispatcher())
      afterSpec { Dispatchers.resetMain() }

      val events = mockk<ScreenTestEvents>(relaxUnitFun = true)
      val actions = mockk<ScreenTestActions>(relaxUnitFun = true)
      val view = TestView(events)

      given(name = "View рисует состояние, показывает событие и передаёт действие") {
          val viewState = MutableStateFlow(VIEW_SHOWN_COUNT)
          val viewEvents = flowOf(ScreenTestNews.Shown(count = VIEW_SHOWN_COUNT))
          `when` {
              runComposeUiTest {
                  setContent {
                      view.Render(
                          viewState = viewState,
                          events = viewEvents,
                          actions = actions,
                      )
                  }
                  onNodeWithText(VIEW_SHOWN_TEXT).assertExists()
                  onNodeWithText(SCREEN_SHOW_LABEL).performClick()
              }
              then {
                  verifySequence { events.onEvent(ScreenTestNews.Shown(count = VIEW_SHOWN_COUNT)) }
                  verifySequence { actions.emit(ScreenTestNews.Shown(count = VIEW_SHOWN_COUNT)) }
              }
          }
      }
  })
  ```
- [x] 2. Минимальный код. `view/StrataView.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.view

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.LaunchedEffect
  import androidx.compose.runtime.getValue
  import androidx.lifecycle.Lifecycle
  import androidx.lifecycle.LifecycleOwner
  import androidx.lifecycle.compose.LocalLifecycleOwner
  import androidx.lifecycle.compose.collectAsStateWithLifecycle
  import androidx.lifecycle.repeatOnLifecycle
  import io.github.nakulov.strata.screen.news.ViewNews
  import kotlinx.coroutines.Dispatchers
  import kotlinx.coroutines.flow.Flow
  import kotlinx.coroutines.flow.StateFlow
  import kotlinx.coroutines.withContext

  /**
   * Каркас View экрана: зависимости — в конструктор, ViewModel View не знает — видит только действия [ACTIONS].
   * [Render] подписывается на состояние с учётом lifecycle и показывает события по одному, пока экран виден;
   * [Content] рисует состояние и открыт для превью: `SearchView(previewDeps).Content(state, previewActions)`.
   * Строки и цвета из ресурсов приложения разрешаются здесь, а не во ViewModel: иначе при смене языка или темы они
   * не обновятся.
   */
  public abstract class StrataView<STATE, EVENT : ViewNews, ACTIONS> {

      @Composable
      public abstract fun Content(state: STATE, actions: ACTIONS)

      /**
       * Событие экрана — снекбар, тост; следующее ждёт завершения этого. Событие, пришедшее, пока экран скрыт,
       * показывается при возврате.
       */
      public open suspend fun onEvent(event: EVENT) {
          // Экрану без событий показывать нечего.
      }

      /** Состояние и события экрана; вызывает `StrataScreen`. */
      @Composable
      public fun Render(
          viewState: StateFlow<STATE>,
          events: Flow<EVENT>,
          actions: ACTIONS,
      ) {
          val state by viewState.collectAsStateWithLifecycle()
          val lifecycleOwner = LocalLifecycleOwner.current
          LaunchedEffect(events, lifecycleOwner) { showEvents(events, lifecycleOwner) }
          Content(state, actions)
      }

      private suspend fun showEvents(events: Flow<EVENT>, lifecycleOwner: LifecycleOwner) {
          lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { collectEvents(events) }
      }

      // Main.immediate: событие не теряется между получением из очереди и показом.
      private suspend fun collectEvents(events: Flow<EVENT>) {
          val mainDispatcher = Dispatchers.Main
          withContext(mainDispatcher.immediate) {
              events.collect { event -> onEvent(event) }
          }
      }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-screen:desktopTest --tests '*StrataViewSpec*'` — `BUILD SUCCESSFUL`; `IllegalStateException` про `Dispatchers.Main` — ⚠️ подмена Main в спеке не сработала: остановиться и сообщить; событие не показано — ⚠️ `LocalLifecycleOwner` в `runComposeUiTest` не в STARTED: остановиться и сообщить (как в задаче 12)
- [x] 4. Запустить `./gradlew :strata-screen:updateLegacyAbi`, затем `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 14: `LocalNavHostLifecycleOwner` — переход отличается от остановки хоста ➕
- Изменить: `strata-navigation/build.gradle.kts:16` — `api(libs.lifecycle.runtime.compose)`
- Создать: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/LocalNavHostLifecycleOwner.kt`
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/StrataNavHost.kt:43` — `LocalNavHostLifecycleOwner` записям
- Изменить: `strata-navigation/README.md:64` — абзац о lifecycle владельца хоста
- Изменить: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/HostEvents.kt`, `StrataNavHostSpec.kt`, `StrataNavHostSpecData.kt` — случай lifecycle хоста
- Создать: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/HostLifecycleScreen.kt`
- Изменить: `strata-navigation/api/android/strata-navigation.api`, `strata-navigation/api/desktop/strata-navigation.api` — дамп
- Изменить: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/visibility/VisibilityTracker.kt` — `hostLifecycle`, причина остановки
- Изменить: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/visibility/VisibilityEffect.kt` — lifecycle хоста из `LocalNavHostLifecycleOwner`
- Изменить: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/visibility/HideReasonSource.kt:8` — комментарий `getStopReason`
- Изменить: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/visibility/VisibilityTrackerSpec.kt`, `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/visibility/VisibilityEffectSpec.kt` — случаи хоста

- [x] 1. Тест. Задача добавлена при реализации задачи 15 (решение пользователя 2026-12-14, вариант В1): Nav3 останавливает lifecycle записи раньше её ухода из композиции, и переход давал `AppForeground` («Технические детали», «Видимость»). Правка слитых файлов задач 9 и 12 и `strata-navigation` (блок 6, PR #51).
  `strata-navigation/src/desktopTest/…/host/HostEvents.kt` — импорт `androidx.lifecycle.LifecycleOwner` первым; метод после `onViewModelCleared`:
  ```kotlin

      fun onHostLifecycleOwner(owner: LifecycleOwner?)
  ```
  `strata-navigation/src/desktopTest/…/host/HostLifecycleScreen.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.LaunchedEffect

  // Экран теста хоста: сообщает, чей lifecycle запись видит как lifecycle владельца хоста.
  @Composable
  fun HostLifecycleScreen(events: HostEvents) {
      val hostLifecycleOwner = LocalNavHostLifecycleOwner.current
      LaunchedEffect(hostLifecycleOwner) {
          events.onHostLifecycleOwner(hostLifecycleOwner)
      }
  }
  ```
  `strata-navigation/src/desktopTest/…/host/StrataNavHostSpecData.kt` — после `makeRepeatedItemScreens`:
  ```kotlin
  fun makeHostLifecycleScreens(events: HostEvents): Screens {
      return Screens(setOf(screen<TestRoute.Home> { _ -> HostLifecycleScreen(events) }))
  }
  ```
  `strata-navigation/src/desktopTest/…/host/StrataNavHostSpec.kt` — импорты `androidx.compose.runtime.CompositionLocalProvider` (перед `androidx.compose.ui.geometry.Offset`), `androidx.lifecycle.LifecycleOwner`, `androidx.lifecycle.compose.LocalLifecycleOwner` (после `androidx.compose.ui.test.runComposeUiTest`); случай последним в спеке:
  ```kotlin
      given(name = "запись видит lifecycle владельца хоста, а не свой") {
          val hostOwner = mockk<LifecycleOwner>(relaxed = true)
          val lifecycleHolder = createDetachedNavigationHolder(
              makeHostLifecycleScreens(events),
              TestRoute.Home,
              logger,
          )
          excludeRecords { events.equals(any()) }
          `when` {
              runComposeUiTest {
                  setContent {
                      CompositionLocalProvider(LocalLifecycleOwner provides hostOwner) {
                          StrataNavHost(lifecycleHolder)
                      }
                  }
                  waitForIdle()
              }
              then {
                  verifySequence { events.onHostLifecycleOwner(hostOwner) }
              }
          }
      }
  ```
  `strata-screen/src/commonTest/…/visibility/VisibilityTrackerSpec.kt` — целиком:
  ```kotlin
  package io.github.nakulov.strata.screen.visibility

  import androidx.lifecycle.Lifecycle
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.confirmVerified
  import io.mockk.every
  import io.mockk.mockk
  import io.mockk.verifySequence

  class VisibilityTrackerSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val reasonSource = mockk<HideReasonSource> {
          every { getStopReason() } returns VisibilityReason.AppForeground
          every { getLeaveReason() } returns VisibilityReason.Navigation
      }
      val hostLifecycle = mockk<Lifecycle>()
      val visibleAction = mockk<() -> Unit>(relaxed = true)
      val hiddenConsumer = mockk<(VisibilityReason) -> Unit>(relaxed = true)
      val tracker = VisibilityTracker(
          reasonSource = reasonSource,
          hostLifecycle = hostLifecycle,
          visibleAction = visibleAction,
          hiddenConsumer = hiddenConsumer,
      )

      given(name = "в композиции, lifecycle ещё не запущен") {
          `when` {
              tracker.enterComposition()
              then {
                  confirmVerified(visibleAction, hiddenConsumer)
              }
          }
      }
      given(name = "lifecycle экрана остановлен вместе с хостом") {
          every { hostLifecycle.currentState } returns Lifecycle.State.CREATED
          `when` {
              tracker.enterComposition()
              tracker.onLifecycleEvent(Lifecycle.Event.ON_START)
              tracker.onLifecycleEvent(Lifecycle.Event.ON_RESUME)
              tracker.onLifecycleEvent(Lifecycle.Event.ON_STOP)
              then {
                  verifySequence {
                      visibleAction()
                      hiddenConsumer(VisibilityReason.AppForeground)
                  }
              }
          }
      }
      given(name = "lifecycle экрана остановлен, хост работает") {
          every { hostLifecycle.currentState } returns Lifecycle.State.RESUMED
          `when` {
              tracker.enterComposition()
              tracker.onLifecycleEvent(Lifecycle.Event.ON_START)
              tracker.onLifecycleEvent(Lifecycle.Event.ON_STOP)
              then {
                  verifySequence {
                      visibleAction()
                      hiddenConsumer(VisibilityReason.Navigation)
                  }
              }
          }
      }
      given(name = "уход из композиции видимого экрана") {
          `when` {
              tracker.onLifecycleEvent(Lifecycle.Event.ON_START)
              tracker.enterComposition()
              tracker.leaveComposition()
              then {
                  verifySequence {
                      visibleAction()
                      hiddenConsumer(VisibilityReason.Navigation)
                  }
              }
          }
      }
      given(name = "уход из композиции после остановки lifecycle") {
          every { hostLifecycle.currentState } returns Lifecycle.State.CREATED
          `when` {
              tracker.enterComposition()
              tracker.onLifecycleEvent(Lifecycle.Event.ON_START)
              tracker.onLifecycleEvent(Lifecycle.Event.ON_STOP)
              tracker.leaveComposition()
              then {
                  verifySequence {
                      visibleAction()
                      hiddenConsumer(VisibilityReason.AppForeground)
                  }
              }
          }
      }
  })
  ```
  `strata-screen/src/desktopTest/…/visibility/VisibilityEffectSpec.kt` — целиком:
  ```kotlin
  package io.github.nakulov.strata.screen.visibility

  import androidx.compose.runtime.CompositionLocalProvider
  import androidx.compose.runtime.mutableStateOf
  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.runComposeUiTest
  import androidx.lifecycle.Lifecycle
  import androidx.lifecycle.LifecycleOwner
  import androidx.lifecycle.LifecycleRegistry
  import androidx.lifecycle.compose.LocalLifecycleOwner
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.host.LocalNavHostLifecycleOwner
  import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.every
  import io.mockk.excludeRecords
  import io.mockk.mockk
  import io.mockk.verifySequence

  @OptIn(ExperimentalTestApi::class)
  class VisibilityEffectSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val visibleAction = mockk<() -> Unit>(relaxed = true)
      val hiddenConsumer = mockk<(VisibilityReason) -> Unit>(relaxed = true)
      excludeRecords {
          visibleAction.equals(any())
          hiddenConsumer.equals(any())
      }
      val isShown = mutableStateOf(value = true)
      val hostLifecycle = mockk<Lifecycle> {
          every { currentState } returns Lifecycle.State.RESUMED
      }
      val hostOwner = mockk<LifecycleOwner> {
          every { lifecycle } returns hostLifecycle
      }
      val screenOwner = mockk<LifecycleOwner>()
      val screenLifecycle = LifecycleRegistry.createUnsafe(screenOwner)

      given(name = "экран показан и снят из композиции") {
          `when` {
              runComposeUiTest {
                  setContent {
                      VisibilityHost(
                          isShown = isShown.value,
                          visibleAction = visibleAction,
                          hiddenConsumer = hiddenConsumer,
                      )
                  }
                  waitForIdle()
                  isShown.value = false
                  waitForIdle()
              }
              then {
                  verifySequence {
                      visibleAction()
                      hiddenConsumer(VisibilityReason.Navigation)
                  }
              }
          }
      }
      given(name = "в хосте навигации lifecycle экрана остановлен, хост работает") {
          every { screenOwner.lifecycle } returns screenLifecycle
          screenLifecycle.currentState = Lifecycle.State.RESUMED
          `when` {
              runComposeUiTest {
                  setContent {
                      CompositionLocalProvider(
                          LocalNavHostLifecycleOwner provides hostOwner,
                          LocalLifecycleOwner provides screenOwner,
                      ) {
                          VisibilityHost(
                              isShown = isShown.value,
                              visibleAction = visibleAction,
                              hiddenConsumer = hiddenConsumer,
                          )
                      }
                  }
                  waitForIdle()
                  runOnIdle { screenLifecycle.currentState = Lifecycle.State.CREATED }
                  waitForIdle()
              }
              then {
                  verifySequence {
                      visibleAction()
                      hiddenConsumer(VisibilityReason.Navigation)
                  }
              }
          }
      }
      given(name = "вне хоста навигации lifecycle экрана остановлен") {
          every { screenOwner.lifecycle } returns screenLifecycle
          screenLifecycle.currentState = Lifecycle.State.RESUMED
          `when` {
              runComposeUiTest {
                  setContent {
                      CompositionLocalProvider(LocalLifecycleOwner provides screenOwner) {
                          VisibilityHost(
                              isShown = isShown.value,
                              visibleAction = visibleAction,
                              hiddenConsumer = hiddenConsumer,
                          )
                      }
                  }
                  waitForIdle()
                  runOnIdle { screenLifecycle.currentState = Lifecycle.State.CREATED }
                  waitForIdle()
              }
              then {
                  verifySequence {
                      visibleAction()
                      hiddenConsumer(VisibilityReason.AppForeground)
                  }
              }
          }
      }
  })
  ```
- [x] 2. Минимальный код. `strata-navigation/build.gradle.kts` — в `commonMain.dependencies` после `api(libs.lifecycle.viewmodel.compose)`: `api(libs.lifecycle.runtime.compose)` (`LocalLifecycleOwner` в коде, `LifecycleOwner` в публичном API; у `navigation3-ui` эта библиотека только во время выполнения).
  `strata-navigation/src/commonMain/…/host/LocalNavHostLifecycleOwner.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.runtime.ProvidableCompositionLocal
  import androidx.compose.runtime.staticCompositionLocalOf
  import androidx.lifecycle.LifecycleOwner

  /**
   * Lifecycle владельца `StrataNavHost` — Activity или окна. `LocalLifecycleOwner` записи Navigation 3 останавливает и
   * при переходах; этот останавливается, только когда остановлен сам владелец. Вне `StrataNavHost` — `null`.
   */
  public val LocalNavHostLifecycleOwner: ProvidableCompositionLocal<LifecycleOwner?> =
      staticCompositionLocalOf { null }
  ```
  `strata-navigation/src/commonMain/…/host/StrataNavHost.kt` — импорты `androidx.compose.runtime.CompositionLocalProvider` (после `androidx.compose.runtime.Composable`), `androidx.lifecycle.compose.LocalLifecycleOwner` (после `androidx.compose.ui.Modifier`); в KDoc `` [sceneStrategies] — свои стратегии показа после диалога, [transitions] — переходы. `` → `` [sceneStrategies] — свои стратегии показа после диалога, [transitions] — переходы. Записи видят lifecycle `` + новая строка KDoc `` * владельца хоста — [LocalNavHostLifecycleOwner]. ``; вызов `NavDisplay(…)` (`:43–51`) заменить:
  ```kotlin
      val hostLifecycleOwner = LocalLifecycleOwner.current
      CompositionLocalProvider(LocalNavHostLifecycleOwner provides hostLifecycleOwner) {
          NavDisplay(
              entries = decoratedEntries,
              modifier = modifier,
              sceneStrategies = listOf(sceneStrategy),
              transitionSpec = transitions.forwardFunction,
              popTransitionSpec = transitions.backwardFunction,
              predictivePopTransitionSpec = transitions.predictiveBackFunction,
              onBack = { holder.back() },
          )
      }
  ```
  `strata-navigation/README.md` — после абзаца `` `StrataNavHost(holder, modifier, sceneStrategies, transitions)` … `StrataTransitions.default`. `` (`:64–66`) пустая строка и абзац:
  ```markdown
  Запись видит lifecycle владельца хоста — Activity или окна — в `LocalNavHostLifecycleOwner`: свой `LocalLifecycleOwner`
  записи Navigation 3 останавливает и при переходе, раньше ухода записи из композиции; lifecycle владельца
  останавливается, только когда остановлен он сам. Так `strata-screen` отличает переход от ухода в фон.
  ```
  `strata-screen/src/commonMain/…/visibility/VisibilityTracker.kt` — целиком:
  ```kotlin
  package io.github.nakulov.strata.screen.visibility

  import androidx.lifecycle.Lifecycle
  import io.github.nakulov.strata.screen.viewmodel.VisibilityReason

  // Экран виден, пока View в композиции и lifecycle ≥ STARTED; трекер сообщает только переходы.
  // hostLifecycle — lifecycle владельца хоста (Activity, окно): Navigation 3 останавливает lifecycle записи и при
  // переходе, раньше ухода из композиции; хост при этом работает.
  internal class VisibilityTracker(
      private val reasonSource: HideReasonSource,
      private val hostLifecycle: Lifecycle,
      private val visibleAction: () -> Unit,
      private val hiddenConsumer: (VisibilityReason) -> Unit,
  ) {

      private var isInComposition = false
      private var isStarted = false

      fun enterComposition() {
          isInComposition = true
          showIfVisible()
      }

      fun leaveComposition() {
          if (isVisible()) {
              hiddenConsumer(reasonSource.getLeaveReason())
          }
          isInComposition = false
      }

      fun onLifecycleEvent(event: Lifecycle.Event) {
          when (event) {
              Lifecycle.Event.ON_START -> start()

              Lifecycle.Event.ON_STOP -> stop()

              else -> {
                  // Видимость меняют только ON_START и ON_STOP.
              }
          }
      }

      private fun start() {
          isStarted = true
          showIfVisible()
      }

      private fun stop() {
          if (isVisible()) {
              hiddenConsumer(getStopReason())
          }
          isStarted = false
      }

      // LifecycleRegistry хоста меняет состояние до рассылки событий: остановка хоста видна уже на ON_STOP записи.
      private fun getStopReason(): VisibilityReason {
          val isHostStarted = hostLifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
          return if (isHostStarted) VisibilityReason.Navigation else reasonSource.getStopReason()
      }

      private fun showIfVisible() {
          if (isVisible()) {
              visibleAction()
          }
      }

      private fun isVisible(): Boolean = isInComposition && isStarted
  }
  ```
  `strata-screen/src/commonMain/…/visibility/VisibilityEffect.kt` — целиком:
  ```kotlin
  package io.github.nakulov.strata.screen.visibility

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.DisposableEffect
  import androidx.compose.runtime.getValue
  import androidx.compose.runtime.rememberUpdatedState
  import androidx.lifecycle.LifecycleEventObserver
  import androidx.lifecycle.compose.LocalLifecycleOwner
  import io.github.nakulov.strata.navigation.host.LocalNavHostLifecycleOwner
  import io.github.nakulov.strata.screen.viewmodel.VisibilityReason

  // Видимость экрана из композиции и lifecycle: вход и уход View, ON_START и ON_STOP — в VisibilityTracker.
  // Вне StrataNavHost lifecycle экрана и есть lifecycle хоста.
  @Composable
  internal fun VisibilityEffect(visibleAction: () -> Unit, hiddenConsumer: (VisibilityReason) -> Unit) {
      val lifecycle = LocalLifecycleOwner.current.lifecycle
      val hostLifecycle = LocalNavHostLifecycleOwner.current?.lifecycle ?: lifecycle
      val reasonSource = rememberHideReasonSource()
      val currentVisibleAction by rememberUpdatedState(visibleAction)
      val currentHiddenConsumer by rememberUpdatedState(hiddenConsumer)
      DisposableEffect(lifecycle, hostLifecycle, reasonSource) {
          val tracker = VisibilityTracker(
              reasonSource = reasonSource,
              hostLifecycle = hostLifecycle,
              visibleAction = { currentVisibleAction() },
              hiddenConsumer = { reason -> currentHiddenConsumer(reason) },
          )
          val observer = LifecycleEventObserver { _, event -> tracker.onLifecycleEvent(event) }
          tracker.enterComposition()
          lifecycle.addObserver(observer)
          onDispose {
              lifecycle.removeObserver(observer)
              tracker.leaveComposition()
          }
      }
  }
  ```
  `strata-screen/src/commonMain/…/visibility/HideReasonSource.kt:8` — `// lifecycle экрана опустился ниже STARTED.` → `// Хост экрана — Activity или окно — остановлен, lifecycle экрана опустился ниже STARTED вместе с ним.`
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*StrataNavHostSpec*'` — `BUILD SUCCESSFUL`; `onHostLifecycleOwner(null)` — ⚠️ локал не дошёл до записи: остановиться, сообщить с выводом. Затем `./gradlew :strata-screen:desktopTest --tests '*VisibilityTrackerSpec*' --tests '*VisibilityEffectSpec*'` — `BUILD SUCCESSFUL`; `hidden(AppForeground)` в случае «в хосте навигации…» — ⚠️ `VisibilityEffect` не берёт lifecycle хоста из локала: остановиться и сообщить
- [x] 4. Запустить `./gradlew :strata-navigation:updateLegacyAbi` — в обоих дампах `LocalNavHostLifecycleOwnerKt.getLocalNavHostLifecycleOwner`; затем `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL` (строки detekt «There were 3 compiler errors found during analysis» в `detektMainDesktop` / `detektMainAndroid` были и до задачи — не ошибка); `./gradlew :strata-screen:check --continue` — падают только `StrataScreenSpec` и detekt `MaxLineLength` в её файле: это незакоммиченная задача 15 (её шаг 5), не ⚠️; любое другое падение — ⚠️ остановиться и сообщить. Дамп `strata-screen` не трогать: API модуля не меняется (`VisibilityEffect`, `VisibilityTracker` — `internal`), а `updateLegacyAbi` записал бы в дамп незакоммиченный API задачи 15
- [x] 5. Порог `strata-navigation` — шаг «Порог» из «Технических деталей»
- [x] 6. Коммит — тест, код, README, дамп и порог вместе; только файлы задачи 14: незакоммиченные файлы задачи 15 в коммит не входят

### Задача 15: `StrataScreen`
- Изменить: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/viewmodel/StrataViewModel.kt` — параметр типа `ACTIONS`, `abstract val actions`
- Изменить: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/viewmodel/ViewStateOf.kt` — приёмник `StrataViewModel<*, *, *, *>`
- Изменить: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/viewmodel/ArityViewModel.kt` — `ACTIONS`, `actions`
- Создать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/host/StrataScreen.kt`, `SavedStateHolder.kt`, `ResultEffect.kt`
- Создать: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture/view/TestScreen.kt`
- Изменить: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture/viewmodel/TestViewModel.kt` — `ACTIONS`, `actions`, `newsOnHidden`
- Создать: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/host/TestHost.kt`, `StrataScreenSpec.kt`, `StrataScreenSpecData.kt`
- Изменить: дамп API `strata-screen`

- [x] 1. Тип действий — у ViewModel (правка слитого `StrataViewModel`: у `StrataScreen` одна граница `VM`, вторая граница-параметр типа не компилируется). Отдельного теста нет: `actions` — абстрактное свойство без логики, его читают `StrataScreenSpec` (View вызывает действия, Router получает их в `onResult`) и `TestViewModel`. `viewmodel/StrataViewModel.kt` — в KDoc класса: `` `Nothing::class`. Методы жизненного цикла вызывает только хост экрана. `` → `` `Nothing::class`. Действия экрана — [actions]. Методы жизненного цикла вызывает только хост экрана. ``; объявление и свойство после `viewState`:
  ```kotlin
  public abstract class StrataViewModel<STATE, EVENT : ViewNews, ACTIONS, ROUTER : Router<*, ACTIONS>>(
      private val features: List<Feature<*, *, *, *>>,
      private val eventClass: KClass<EVENT>,
  ) : ViewModel() {

      /** Состояние View — `viewStateOf(feature) { state -> … }`. */
      public abstract val viewState: StateFlow<STATE>

      /**
       * Действия экрана: View вызывает их, Router передаёт в них результат экрана сверху. Обычно ViewModel
       * реализует [ACTIONS] сама — `override val actions: SearchActions get() = this`.
       */
      public abstract val actions: ACTIONS
  ```
  `viewmodel/ViewStateOf.kt` — во всех восьми перегрузках приёмник `StrataViewModel<*, *, *>.` → `StrataViewModel<*, *, *, *>.`. `fixture/viewmodel/TestViewModel.kt` — объявление и свойство после `viewState`:
  ```kotlin
  ) : StrataViewModel<Int, ScreenTestNews.Shown, ScreenTestActions, TestRouter>(
      features = listOf(feature),
      eventClass = ScreenTestNews.Shown::class,
  ),
      ScreenTestActions {

      override val viewState: StateFlow<Int> = feature.state

      override val actions: ScreenTestActions
          get() = this
  ```
  `desktopTest/…/viewmodel/ArityViewModel.kt` — импорт `io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestActions` после импорта `TestRouter`; объявление и свойство перед `viewState`:
  ```kotlin
  ) : StrataViewModel<String, ScreenTestNews.Shown, ScreenTestActions, TestRouter>(
      features = registered,
      eventClass = ScreenTestNews.Shown::class,
  ) {

      // Действия не проверяются: тест — про состояние View.
      override val actions: ScreenTestActions = object : ScreenTestActions {
          override fun emit(news: ScreenTestNews) = Unit
      }

      override val viewState: StateFlow<String> = viewStateOf(feature1) { value1 -> "$value1" }
  ```
- [x] 2. Запустить `./gradlew :strata-screen:compileTestKotlinDesktop`, затем `./gradlew :strata-screen:desktopTest --tests '*StrataViewModelSpec*'` и `--tests '*ViewStateOfSpec*'` — `BUILD SUCCESSFUL`
- [x] 3. Тест. `fixture/viewmodel/TestViewModel.kt` — параметр конструктора после `screenEvents`: `private val newsOnHidden: ScreenTestNews? = null,`; `onHidden` целиком:
  ```kotlin
      // newsOnHidden — News, которую фича выпускает, пока экран скрыт: событие View должно дождаться возврата.
      override fun onHidden(reason: VisibilityReason) {
          screenEvents.onHidden(reason)
          newsOnHidden?.let { news -> emit(news) }
      }
  ```
  `fixture/view/TestScreen.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.fixture.view

  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestSaver
  import io.github.nakulov.strata.screen.fixture.news.TestRouter
  import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestActions
  import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestEvents
  import io.github.nakulov.strata.screen.fixture.viewmodel.TestViewModel
  import io.github.nakulov.strata.screen.host.StrataScreen
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.view.StrataView

  class TestScreen(
      private val events: ScreenTestEvents,
      private val initialCount: Int,
      private val newsOnHidden: ScreenTestNews?,
  ) : StrataScreen<Int, ScreenTestNews.Shown, ScreenTestActions, TestRouter, TestViewModel>(
      viewModelClass = TestViewModel::class,
  ) {

      override val view: StrataView<Int, ScreenTestNews.Shown, ScreenTestActions> = TestView(events)

      override fun createViewModel(): TestViewModel {
          return TestViewModel(
              feature = ScreenTestFeature(initialCount = initialCount, saver = ScreenTestSaver()),
              screenEvents = events,
              newsOnHidden = newsOnHidden,
          )
      }

      override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): TestRouter {
          return TestRouter(navigator, logger)
      }
  }
  ```
  `host/TestHost.kt` (`desktopTest`):
  ```kotlin
  package io.github.nakulov.strata.screen.host

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.CompositionLocalProvider
  import io.github.nakulov.strata.navigation.holder.NavigationHolder
  import io.github.nakulov.strata.navigation.host.StrataNavHost
  import io.github.nakulov.strata.screen.log.LocalStrataScreenLogger
  import io.github.nakulov.strata.screen.log.StrataScreenLogger

  // Хост UI-тестов экрана: isShown = false снимает навигацию из композиции до конца теста — уход экрана входит в
  // проверяемую последовательность, а не случается после неё, при закрытии теста.
  @Composable
  fun TestHost(
      holder: NavigationHolder,
      logger: StrataScreenLogger,
      isShown: Boolean,
  ) {
      if (!isShown) return
      CompositionLocalProvider(LocalStrataScreenLogger provides logger) {
          StrataNavHost(holder)
      }
  }
  ```
  `host/StrataScreenSpecData.kt` (`desktopTest`):
  ```kotlin
  package io.github.nakulov.strata.screen.host

  import androidx.compose.foundation.text.BasicText
  import io.github.nakulov.strata.navigation.screen.DialogPresentation
  import io.github.nakulov.strata.navigation.screen.ResultType
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.screen.screen
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
  import io.github.nakulov.strata.screen.fixture.news.ScreenTestResult
  import io.github.nakulov.strata.screen.fixture.view.ScreenTestRoute
  import io.github.nakulov.strata.screen.fixture.view.TestScreen
  import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestEvents

  const val SCREEN_INITIAL_COUNT = 4
  const val SCREEN_RESULT_COUNT = 3
  const val SCREEN_UNHANDLED_RESULT = "TestRouter: результат не обработан — ScreenTestResult(count=3)"
  const val SCREEN_NEXT_TITLE = "Следующий"
  const val SCREEN_PICKER_TITLE = "Выбор"

  fun makeTestScreen(events: ScreenTestEvents): TestScreen {
      return TestScreen(
          events = events,
          initialCount = SCREEN_INITIAL_COUNT,
          newsOnHidden = null,
      )
  }

  fun makeHiddenNewsScreen(events: ScreenTestEvents): TestScreen {
      return TestScreen(
          events = events,
          initialCount = SCREEN_INITIAL_COUNT,
          newsOnHidden = ScreenTestNews.Shown(count = SCREEN_INITIAL_COUNT),
      )
  }

  // Next — полноэкранный экран с результатом, Picker — диалог с результатом: один механизм забора для обоих.
  fun makeScreenTestScreens(homeScreen: TestScreen): Screens {
      return Screens(
          setOf(
              screen<ScreenTestRoute.Home> { _ -> homeScreen.Content() },
              screen<ScreenTestRoute.Next>(result = ResultType.of<ScreenTestResult>()) { _ ->
                  BasicText(text = SCREEN_NEXT_TITLE)
              },
              screen<ScreenTestRoute.Picker>(
                  presentation = DialogPresentation(),
                  result = ResultType.of<ScreenTestResult>(),
              ) { _ -> BasicText(text = SCREEN_PICKER_TITLE) },
          ),
      )
  }
  ```
  `host/StrataScreenSpec.kt` (`desktopTest`):
  ```kotlin
  package io.github.nakulov.strata.screen.host

  import androidx.compose.runtime.mutableStateOf
  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.onNodeWithText
  import androidx.compose.ui.test.performClick
  import androidx.compose.ui.test.runComposeUiTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.test.testNavigationHolder
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
  import io.github.nakulov.strata.screen.fixture.news.ScreenTestResult
  import io.github.nakulov.strata.screen.fixture.view.SCREEN_OPEN_LABEL
  import io.github.nakulov.strata.screen.fixture.view.SCREEN_SHOW_LABEL
  import io.github.nakulov.strata.screen.fixture.view.ScreenTestRoute
  import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestEvents
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.confirmVerified
  import io.mockk.excludeRecords
  import io.mockk.mockk
  import io.mockk.verifySequence
  import kotlinx.coroutines.Dispatchers
  import kotlinx.coroutines.ExperimentalCoroutinesApi
  import kotlinx.coroutines.test.UnconfinedTestDispatcher
  import kotlinx.coroutines.test.resetMain
  import kotlinx.coroutines.test.setMain

  // Каждый сценарий заканчивается снятием хоста (isShown = false): последнее onHidden(Navigation) — уход экрана.
  @OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
  class StrataScreenSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // Main нужен StrataView (события на Dispatchers.Main.immediate) и viewModelScope; на десктопе его нет —
      // подмена до теста.
      Dispatchers.setMain(UnconfinedTestDispatcher())
      afterSpec { Dispatchers.resetMain() }

      val events = mockk<ScreenTestEvents>(relaxUnitFun = true)
      val logger = mockk<StrataScreenLogger>(relaxUnitFun = true)
      // Лог — ключ remember в StrataScreen: Compose сравнивает его equals, это не вызов лога.
      excludeRecords { logger.equals(any()) }
      val navigationLogger = mockk<StrataNavigationLogger>(relaxUnitFun = true)
      val isShown = mutableStateOf(value = true)

      given(name = "экран открыт и снят") {
          val holder = testNavigationHolder(
              makeScreenTestScreens(makeTestScreen(events)),
              ScreenTestRoute.Home,
              navigationLogger,
          )
          `when` {
              runComposeUiTest {
                  setContent {
                      TestHost(
                          holder = holder,
                          logger = logger,
                          isShown = isShown.value,
                      )
                  }
                  waitForIdle()
                  isShown.value = false
                  waitForIdle()
              }
              then {
                  verifySequence {
                      events.onCreate(count = SCREEN_INITIAL_COUNT)
                      events.onVisible(VisibilityReason.Navigation)
                      events.onHidden(VisibilityReason.Navigation)
                  }
              }
          }
      }
      given(name = "News навигации открывает диалог, его результат получает Router") {
          val holder = testNavigationHolder(
              makeScreenTestScreens(makeTestScreen(events)),
              ScreenTestRoute.Home,
              navigationLogger,
          )
          `when` {
              runComposeUiTest {
                  setContent {
                      TestHost(
                          holder = holder,
                          logger = logger,
                          isShown = isShown.value,
                      )
                  }
                  onNodeWithText(SCREEN_OPEN_LABEL).performClick()
                  waitForIdle()
                  holder.execute(NavigationCommand.Pop(result = ScreenTestResult(count = SCREEN_RESULT_COUNT)))
                  waitForIdle()
                  isShown.value = false
                  waitForIdle()
              }
              then {
                  // Экран под диалогом виден: onHidden — только при снятии хоста.
                  verifySequence {
                      events.onCreate(count = SCREEN_INITIAL_COUNT)
                      events.onVisible(VisibilityReason.Navigation)
                      events.onHidden(VisibilityReason.Navigation)
                  }
                  verifySequence { logger.warn(SCREEN_UNHANDLED_RESULT) }
              }
          }
      }
      given(name = "результат полноэкранного экрана при возврате") {
          val holder = testNavigationHolder(
              makeScreenTestScreens(makeTestScreen(events)),
              ScreenTestRoute.Home,
              navigationLogger,
          )
          `when` {
              runComposeUiTest {
                  setContent {
                      TestHost(
                          holder = holder,
                          logger = logger,
                          isShown = isShown.value,
                      )
                  }
                  holder.execute(NavigationCommand.Push(route = ScreenTestRoute.Next))
                  waitForIdle()
                  holder.execute(NavigationCommand.Pop(result = ScreenTestResult(count = SCREEN_RESULT_COUNT)))
                  waitForIdle()
                  isShown.value = false
                  waitForIdle()
              }
              then {
                  verifySequence {
                      events.onCreate(count = SCREEN_INITIAL_COUNT)
                      events.onVisible(VisibilityReason.Navigation)
                      events.onHidden(VisibilityReason.Navigation)
                      events.onVisible(VisibilityReason.Navigation)
                      events.onHidden(VisibilityReason.Navigation)
                  }
                  verifySequence { logger.warn(SCREEN_UNHANDLED_RESULT) }
              }
          }
      }
      given(name = "переход на другой экран и возврат назад") {
          val holder = testNavigationHolder(
              makeScreenTestScreens(makeTestScreen(events)),
              ScreenTestRoute.Home,
              navigationLogger,
          )
          `when` {
              runComposeUiTest {
                  setContent {
                      TestHost(
                          holder = holder,
                          logger = logger,
                          isShown = isShown.value,
                      )
                  }
                  holder.execute(NavigationCommand.Push(route = ScreenTestRoute.Next))
                  waitForIdle()
                  holder.back()
                  waitForIdle()
                  isShown.value = false
                  waitForIdle()
              }
              then {
                  verifySequence {
                      events.onCreate(count = SCREEN_INITIAL_COUNT)
                      events.onVisible(VisibilityReason.Navigation)
                      events.onHidden(VisibilityReason.Navigation)
                      events.onVisible(VisibilityReason.Navigation)
                      events.onHidden(VisibilityReason.Navigation)
                  }
                  confirmVerified(logger)
              }
          }
      }
      given(name = "событие View, пока экран виден") {
          val holder = testNavigationHolder(
              makeScreenTestScreens(makeTestScreen(events)),
              ScreenTestRoute.Home,
              navigationLogger,
          )
          `when` {
              runComposeUiTest {
                  setContent {
                      TestHost(
                          holder = holder,
                          logger = logger,
                          isShown = isShown.value,
                      )
                  }
                  onNodeWithText(SCREEN_SHOW_LABEL).performClick()
                  waitForIdle()
                  isShown.value = false
                  waitForIdle()
              }
              then {
                  verifySequence {
                      events.onCreate(count = SCREEN_INITIAL_COUNT)
                      events.onVisible(VisibilityReason.Navigation)
                      events.onEvent(ScreenTestNews.Shown(count = SCREEN_INITIAL_COUNT))
                      events.onHidden(VisibilityReason.Navigation)
                  }
              }
          }
      }
      given(name = "событие View, пришедшее при скрытом экране, показывается после возврата один раз") {
          val holder = testNavigationHolder(
              makeScreenTestScreens(makeHiddenNewsScreen(events)),
              ScreenTestRoute.Home,
              navigationLogger,
          )
          `when` {
              runComposeUiTest {
                  setContent {
                      TestHost(
                          holder = holder,
                          logger = logger,
                          isShown = isShown.value,
                      )
                  }
                  holder.execute(NavigationCommand.Push(route = ScreenTestRoute.Next))
                  waitForIdle()
                  holder.back()
                  waitForIdle()
                  isShown.value = false
                  waitForIdle()
              }
              then {
                  // Событие от второго скрытия (снятие хоста) View уже не видит: оно ждёт в очереди.
                  verifySequence {
                      events.onCreate(count = SCREEN_INITIAL_COUNT)
                      events.onVisible(VisibilityReason.Navigation)
                      events.onHidden(VisibilityReason.Navigation)
                      events.onVisible(VisibilityReason.Navigation)
                      events.onEvent(ScreenTestNews.Shown(count = SCREEN_INITIAL_COUNT))
                      events.onHidden(VisibilityReason.Navigation)
                  }
              }
          }
      }
  })
  ```
- [x] 4. Минимальный код. `host/SavedStateHolder.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.host

  import androidx.lifecycle.SavedStateHandle
  import androidx.lifecycle.ViewModel

  // SavedStateHandle записи для фич экрана: ViewModel экрана создаёт пользователь, а createSavedStateHandle работает
  // только в фабрике ViewModel — хранилище берётся отдельной ViewModel той же записи.
  internal class SavedStateHolder(
      val handle: SavedStateHandle,
  ) : ViewModel()
  ```
  `host/ResultEffect.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.host

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.LaunchedEffect
  import androidx.compose.runtime.getValue
  import androidx.compose.runtime.rememberUpdatedState
  import io.github.nakulov.strata.navigation.NavigationResult
  import io.github.nakulov.strata.navigation.holder.NavigationResultReceiver
  import kotlinx.coroutines.flow.filter
  import kotlinx.coroutines.flow.mapNotNull

  // Результат забирается, пока экран виден: при показе (сигнал уже поднят) и по сигналу — экран под диалогом виден и
  // onVisible не получает.
  @Composable
  internal fun ResultEffect(
      isVisible: Boolean,
      receiver: NavigationResultReceiver,
      resultConsumer: (NavigationResult) -> Unit,
  ) {
      val currentResultConsumer by rememberUpdatedState(resultConsumer)
      LaunchedEffect(isVisible, receiver) {
          if (!isVisible) return@LaunchedEffect
          receiver.hasPendingResult
              .filter { isPending -> isPending }
              .mapNotNull { _ -> receiver.takeResult() }
              .collect { result -> currentResultConsumer(result) }
      }
  }
  ```
  `host/StrataScreen.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.host

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.DisposableEffect
  import androidx.compose.runtime.getValue
  import androidx.compose.runtime.mutableStateOf
  import androidx.compose.runtime.remember
  import androidx.compose.runtime.setValue
  import androidx.lifecycle.ViewModelProvider
  import androidx.lifecycle.createSavedStateHandle
  import androidx.lifecycle.viewmodel.compose.viewModel
  import androidx.lifecycle.viewmodel.viewModelFactory
  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.navigation.host.LocalNavigator
  import io.github.nakulov.strata.navigation.host.LocalResultReceiver
  import io.github.nakulov.strata.screen.log.LocalStrataScreenLogger
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.Router
  import io.github.nakulov.strata.screen.news.ViewNews
  import io.github.nakulov.strata.screen.view.StrataView
  import io.github.nakulov.strata.screen.viewmodel.StrataScreenHostApi
  import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
  import io.github.nakulov.strata.screen.visibility.VisibilityEffect
  import kotlin.reflect.KClass

  /**
   * База экрана: создаёт ViewModel в хранилище записи стека, подключает к ней хранилище состояния, Router и лог экрана,
   * сообщает ей о видимости, передаёт Router результат экрана сверху и рисует [view]. Регистрация в навигации —
   * обычная фабрика, экран — в `remember`: `screen<SearchRoute> { _ -> remember { SearchScreen(deps) }.Content() }`.
   * [viewModelClass] — ключ ViewModel в хранилище записи: `SearchViewModel::class`.
   */
  public abstract class StrataScreen<
      STATE,
      EVENT : ViewNews,
      ACTIONS,
      ROUTER : Router<*, ACTIONS>,
      VM : StrataViewModel<STATE, EVENT, ACTIONS, ROUTER>,
      >(
      private val viewModelClass: KClass<VM>,
  ) {

      public abstract val view: StrataView<STATE, EVENT, ACTIONS>

      /** ViewModel экрана с фичами; вызывается один раз за жизнь записи стека. */
      public abstract fun createViewModel(): VM

      /** Router с `Navigator` записи и логом экрана; создаётся заново в каждой композиции — после поворота тоже. */
      public abstract fun createRouter(navigator: Navigator, logger: StrataScreenLogger): ROUTER

      /** Экран в записи стека: ViewModel, Router, видимость, результат и View. */
      @OptIn(StrataScreenHostApi::class)
      @Composable
      public fun Content() {
          val screenViewModel = rememberScreenViewModel()
          val router = rememberConnectedRouter(screenViewModel)
          var isVisible by remember { mutableStateOf(value = false) }
          VisibilityEffect(
              visibleAction = {
                  screenViewModel.dispatchVisible()
                  isVisible = true
              },
              hiddenConsumer = { reason ->
                  isVisible = false
                  screenViewModel.dispatchHidden(reason)
              },
          )
          ResultEffect(
              isVisible = isVisible,
              receiver = LocalResultReceiver.current,
              resultConsumer = { result -> router.onResult(result, screenViewModel.actions) },
          )
          view.Render(
              viewState = screenViewModel.viewState,
              events = screenViewModel.events,
              actions = screenViewModel.actions,
          )
      }

      @Composable
      private fun rememberScreenViewModel(): VM {
          val factory = remember { createViewModelFactory() }
          return viewModel(modelClass = viewModelClass, factory = factory)
      }

      private fun createViewModelFactory(): ViewModelProvider.Factory {
          return viewModelFactory { addInitializer(viewModelClass) { createViewModel() } }
      }

      // Подключение — эффектом до VisibilityEffect: эффекты применяются по порядку, onCreate раньше onVisible.
      @OptIn(StrataScreenHostApi::class)
      @Composable
      private fun rememberConnectedRouter(screenViewModel: VM): ROUTER {
          val logger = LocalStrataScreenLogger.current
          val navigator = LocalNavigator.current
          val storage = viewModel { SavedStateHolder(createSavedStateHandle()) }
          val router = remember(navigator, logger) { createRouter(navigator, logger) }
          DisposableEffect(screenViewModel, router) {
              screenViewModel.connect(
                  handle = storage.handle,
                  router = router,
                  logger = logger,
              )
              onDispose {
                  // Router не отключается: News до следующего подключения уходят в Navigator записи.
              }
          }
          return router
      }
  }
  ```
- [x] 5. `StrataScreenSpec.kt` в рабочей папке привести к коду шага 3 (дополнен 2026-12-14): `excludeRecords { logger.equals(any()) }` после `logger` — Compose сравнивает лог как ключ `remember(navigator, logger)` в `StrataScreen`, и без исключения `verifySequence { logger.warn }` и `confirmVerified(logger)` видят вызовы `equals`; комментарий о Main — в две строки (detekt `MaxLineLength`). Запустить `./gradlew :strata-screen:desktopTest --tests '*StrataScreenSpec*'` — `BUILD SUCCESSFUL`, все причины — `Navigation`: Nav3 останавливает запись раньше ухода из композиции, переход от остановки хоста отличает lifecycle хоста из задачи 14 («Технические детали», «Видимость»); `IllegalStateException` про `Dispatchers.Main` — ⚠️ подмена Main в спеке не сработала: остановиться и сообщить; `onHidden(AppForeground)` или `onVisible(AppForeground)` в случаях перехода — ⚠️ запись не видит lifecycle хоста (`LocalNavHostLifecycleOwner` задачи 14 не дошёл до `VisibilityEffect`): остановиться, сообщить с выводом
- [x] 6. Запустить `./gradlew :strata-screen:updateLegacyAbi`, затем `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [x] 7. Порог `strata-screen` — шаг «Порог» из «Технических деталей»
- [x] 8. Коммит — тест, код, дамп и порог вместе

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `onCreate` → `onVisible`, событие View, News навигации → команда, результат диалога и полноэкранного экрана → `Router.onResult`, уход и возврат
- [x] Крайние случаи обработаны: экран под диалогом без `onHidden`; событие при скрытом экране — после возврата один раз; результат забирается и без `onVisible`; переход по стеку — `Navigation`, хотя Nav3 останавливает запись раньше ухода из композиции; вне хоста навигации остановка экрана — причина платформы

## PR 8: ViewModel экрана тестируется без Compose
**Объём:** `settings.gradle.kts`, модуль `strata-screen-test`, `strata-screen/README.md`; ≈ 20 файлов

### Задача 16: `strata-screen-test`
- Изменить: `settings.gradle.kts` — `include(":strata-screen-test")`
- Создать: `strata-screen-test/build.gradle.kts`, `api/android/strata-screen-test.api`, `api/desktop/strata-screen-test.api`
- Создать: `strata-screen-test/src/commonMain/kotlin/io/github/nakulov/strata/screen/test/RunScreenTest.kt`, `ScreenTestScope.kt`, `ScreenSnapshot.kt`
- Создать: `strata-screen-test/src/desktopTest/kotlin/io/github/nakulov/strata/screen/test/ScreenTestSpec.kt`, `ScreenTestSpecData.kt`
- Создать: `strata-screen-test/src/desktopTest/kotlin/io/github/nakulov/strata/screen/test/fixture/feature/`: `SampleAction.kt`, `SampleActor.kt`, `SampleFeature.kt`, `SampleNews.kt`, `SampleNavigation.kt`, `SampleSaved.kt`, `SampleSaver.kt`
- Создать: `strata-screen-test/src/desktopTest/kotlin/io/github/nakulov/strata/screen/test/fixture/viewmodel/`: `SampleEvents.kt`, `SampleViewModel.kt`, `SampleRouter.kt`

- [x] 1. Тест. `settings.gradle.kts` — после `include(":strata-screen")`: `include(":strata-screen-test")`. `strata-screen-test/build.gradle.kts`:
  ```kotlin
  plugins {
      alias(libs.plugins.strata.library)
      // Тесты сохраняют @Serializable-модель фичи.
      alias(libs.plugins.strata.serialization)
  }

  kotlin {
      sourceSets {
          commonMain.dependencies {
              api(projects.strataScreen)
              api(projects.strataNavigationTest)
              api(libs.kotlinx.coroutines.test)
          }
      }
  }

  // Порог — замер (KT-TEST-7): поднимается каждым блоком, не снижается.
  standards {
      coverageMinBound = 100
  }
  ```
  `fixture/feature/SampleAction.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.test.fixture.feature

  import io.github.nakulov.strata.core.Action
  import io.github.nakulov.strata.core.Wish

  sealed interface SampleAction : Action {

      data class Count(
          val value: Int,
      ) : SampleAction, Wish

      data class Emit(
          val news: SampleNews,
      ) : SampleAction, Wish
  }
  ```
  `fixture/feature/SampleActor.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.test.fixture.feature

  import io.github.nakulov.strata.core.Actor
  import io.github.nakulov.strata.core.Strategy
  import kotlinx.coroutines.flow.flowOf

  // Effect фикстуры — само действие: проверяется сценарий экрана, а не логика фичи.
  class SampleActor : Actor<SampleAction, Int, SampleAction>() {

      init {
          on<SampleAction.Count>(
              strategy = Strategy.Sequential,
              errorFunction = { _ -> null },
          ) { action, _ -> flowOf(action) }
          on<SampleAction.Emit>(
              strategy = Strategy.Sequential,
              errorFunction = { _ -> null },
          ) { action, _ -> flowOf(action) }
      }
  }
  ```
  `fixture/feature/SampleNavigation.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.test.fixture.feature

  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.screen.news.NavigationNews

  interface SampleNavigation : NavigationNews {

      val command: NavigationCommand
  }
  ```
  `fixture/feature/SampleNews.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.test.fixture.feature

  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.screen.news.ViewNews

  sealed interface SampleNews {

      data class Shown(
          val count: Int,
      ) : SampleNews, ViewNews

      data class Opened(
          override val command: NavigationCommand,
      ) : SampleNews, SampleNavigation
  }
  ```
  `fixture/feature/SampleSaved.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.test.fixture.feature

  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  @Serializable
  data class SampleSaved(
      @SerialName("count")
      val count: Int,
  )
  ```
  `fixture/feature/SampleSaver.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.test.fixture.feature

  import io.github.nakulov.strata.core.Saver
  import kotlinx.serialization.serializer

  class SampleSaver : Saver<Int, SampleSaved>(serializer<SampleSaved>()) {

      override fun save(state: Int): SampleSaved {
          return SampleSaved(count = state)
      }

      override fun restore(initial: Int, saved: SampleSaved): Int {
          return saved.count
      }
  }
  ```
  `fixture/feature/SampleFeature.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.test.fixture.feature

  import io.github.nakulov.strata.core.Feature
  import io.github.nakulov.strata.core.Reaction

  class SampleFeature(
      initialCount: Int,
  ) : Feature<SampleAction, Int, SampleAction, SampleNews>(
      initialState = initialCount,
      actor = SampleActor(),
      reducer = { state, effect ->
          when (effect) {
              is SampleAction.Count -> effect.value
              is SampleAction.Emit -> state
          }
      },
      postProcessor = { _, effect ->
          when (effect) {
              is SampleAction.Count -> emptyList()
              is SampleAction.Emit -> listOf(Reaction.Out(effect.news))
          }
      },
      saver = SampleSaver(),
  )
  ```
  `fixture/viewmodel/SampleEvents.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.test.fixture.viewmodel

  import io.github.nakulov.strata.screen.viewmodel.VisibilityReason

  interface SampleEvents {

      fun onCreate(count: Int)

      fun onVisible(reason: VisibilityReason)

      fun onHidden(reason: VisibilityReason)
  }
  ```
  `fixture/viewmodel/SampleRouter.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.test.fixture.viewmodel

  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.Router
  import io.github.nakulov.strata.screen.test.fixture.feature.SampleNavigation

  class SampleRouter(
      private val navigator: Navigator,
      logger: StrataScreenLogger,
  ) : Router<SampleNavigation, SampleViewModel>(
      navigationClass = SampleNavigation::class,
      logger = logger,
  ) {

      override fun onNavigation(news: SampleNavigation) {
          navigator.execute(news.command)
      }
  }
  ```
  `fixture/viewmodel/SampleViewModel.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.test.fixture.viewmodel

  import io.github.nakulov.strata.core.accept
  import io.github.nakulov.strata.screen.test.fixture.feature.SampleAction
  import io.github.nakulov.strata.screen.test.fixture.feature.SampleFeature
  import io.github.nakulov.strata.screen.test.fixture.feature.SampleNews
  import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
  import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
  import io.github.nakulov.strata.screen.viewmodel.viewStateOf
  import kotlinx.coroutines.flow.StateFlow

  class SampleViewModel(
      private val feature: SampleFeature,
      private val screenEvents: SampleEvents,
  ) : StrataViewModel<Int, SampleNews.Shown, SampleViewModel, SampleRouter>(
      features = listOf(feature),
      eventClass = SampleNews.Shown::class,
  ) {

      override val actions: SampleViewModel
          get() = this

      override val viewState: StateFlow<Int> = viewStateOf(feature) { count -> count }

      fun count(value: Int) {
          feature.accept(SampleAction.Count(value))
      }

      fun emit(news: SampleNews) {
          feature.accept(SampleAction.Emit(news))
      }

      override fun onCreate() {
          screenEvents.onCreate(count = viewState.value)
      }

      override fun onVisible(reason: VisibilityReason) {
          screenEvents.onVisible(reason)
      }

      override fun onHidden(reason: VisibilityReason) {
          screenEvents.onHidden(reason)
      }
  }
  ```
  `ScreenTestSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.test

  import io.github.nakulov.strata.screen.test.fixture.feature.SampleNews

  const val SAMPLE_INITIAL_COUNT = 0
  const val SAMPLE_COUNT = 5

  fun makeShownSnapshot(): ScreenSnapshot<Int, SampleNews.Shown> {
      return ScreenSnapshot(
          viewState = SAMPLE_COUNT,
          events = listOf(SampleNews.Shown(count = SAMPLE_COUNT)),
      )
  }

  fun makeRestoredSnapshot(): ScreenSnapshot<Int, SampleNews.Shown> {
      return ScreenSnapshot(viewState = SAMPLE_COUNT, events = emptyList())
  }
  ```
  `ScreenTestSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.test

  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.test.RecordingNavigator
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.test.fixture.feature.SampleFeature
  import io.github.nakulov.strata.screen.test.fixture.feature.SampleNews
  import io.github.nakulov.strata.screen.test.fixture.viewmodel.SampleEvents
  import io.github.nakulov.strata.screen.test.fixture.viewmodel.SampleRouter
  import io.github.nakulov.strata.screen.test.fixture.viewmodel.SampleViewModel
  import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.shouldBe
  import io.mockk.mockk
  import io.mockk.verifySequence

  class ScreenTestSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val sampleEvents = mockk<SampleEvents>(relaxUnitFun = true)
      val logger = mockk<StrataScreenLogger>(relaxUnitFun = true)
      val navigator = RecordingNavigator()
      val router = SampleRouter(navigator, logger)

      given(name = "создание, видимость, состояние, событие и навигация") {
          `when` {
              val snapshot = runScreenTest(
                  router = router,
                  logger = logger,
                  viewModelSupplier = {
                      SampleViewModel(
                          SampleFeature(initialCount = SAMPLE_INITIAL_COUNT),
                          sampleEvents,
                      )
                  },
              ) {
                  create()
                  visible()
                  viewModel.count(value = SAMPLE_COUNT)
                  viewModel.emit(SampleNews.Shown(count = SAMPLE_COUNT))
                  viewModel.emit(SampleNews.Opened(command = NavigationCommand.Pop()))
                  hidden(VisibilityReason.AppForeground)
              }
              then {
                  snapshot shouldBe makeShownSnapshot()
                  verifySequence {
                      sampleEvents.onCreate(count = SAMPLE_INITIAL_COUNT)
                      sampleEvents.onVisible(VisibilityReason.Navigation)
                      sampleEvents.onHidden(VisibilityReason.AppForeground)
                  }
                  navigator.commands shouldBe listOf(NavigationCommand.Pop())
              }
          }
      }
      given(name = "убийство процесса") {
          `when` {
              val snapshot = runScreenTest(
                  router = router,
                  logger = logger,
                  viewModelSupplier = {
                      SampleViewModel(
                          SampleFeature(initialCount = SAMPLE_INITIAL_COUNT),
                          sampleEvents,
                      )
                  },
              ) {
                  create()
                  viewModel.count(value = SAMPLE_COUNT)
                  saveAndRecreate()
              }
              then {
                  snapshot shouldBe makeRestoredSnapshot()
                  verifySequence {
                      sampleEvents.onCreate(count = SAMPLE_INITIAL_COUNT)
                      sampleEvents.onCreate(count = SAMPLE_COUNT)
                  }
              }
          }
      }
  })
  ```
- [x] 2. Минимальный код. `ScreenSnapshot.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.test

  /** Что видит View в конце сценария `runScreenTest`: состояние и события по порядку с начала сценария. */
  public data class ScreenSnapshot<STATE, EVENT>(
      public val viewState: STATE,
      public val events: List<EVENT>,
  )
  ```
  `ScreenTestScope.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.test

  import androidx.lifecycle.SavedStateHandle
  import androidx.lifecycle.viewModelScope
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.Router
  import io.github.nakulov.strata.screen.news.ViewNews
  import io.github.nakulov.strata.screen.viewmodel.StrataScreenHostApi
  import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
  import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
  import kotlinx.coroutines.ExperimentalCoroutinesApi
  import kotlinx.coroutines.cancel
  import kotlinx.coroutines.launch
  import kotlinx.coroutines.test.TestScope
  import kotlinx.coroutines.test.UnconfinedTestDispatcher

  /**
   * Шаги сценария ViewModel экрана: [create] — первое подключение, как у `StrataScreen`; [visible] и [hidden] —
   * видимость; [saveAndRecreate] — убийство процесса. [viewModel] — ViewModel сценария, после [saveAndRecreate] —
   * новая.
   */
  @OptIn(ExperimentalCoroutinesApi::class, StrataScreenHostApi::class)
  public class ScreenTestScope<
      STATE,
      EVENT : ViewNews,
      ACTIONS,
      ROUTER : Router<*, ACTIONS>,
      VM : StrataViewModel<STATE, EVENT, ACTIONS, ROUTER>,
      >
  internal constructor(
      private val router: ROUTER,
      private val logger: StrataScreenLogger,
      private val viewModelSupplier: () -> VM,
      private val scope: TestScope,
  ) {

      public var viewModel: VM = viewModelSupplier()
          private set

      private val recordedEvents = mutableListOf<EVENT>()

      private var handle = SavedStateHandle()

      init {
          record(viewModel)
      }

      /** Первое подключение: восстановление фич, запуск, `onCreate`. */
      public fun create() {
          viewModel.connect(
              handle = handle,
              router = router,
              logger = logger,
          )
      }

      /** Экран стал виден — `onVisible` с причиной последнего скрытия. */
      public fun visible() {
          viewModel.dispatchVisible()
      }

      /** Экран скрылся по [reason]. */
      public fun hidden(reason: VisibilityReason) {
          viewModel.dispatchHidden(reason)
      }

      /**
       * Убийство процесса: сохраняет хранилище экрана, отменяет scope ViewModel, создаёт следующую той же фабрикой и
       * подключает к восстановленному хранилищу — восстановление фич, запуск, `onCreate`.
       */
      public fun saveAndRecreate() {
          val saved = handle.savedStateProvider()
              .saveState()
          cancel()
          handle = SavedStateHandle.createHandle(restoredState = saved, defaultState = null)
          viewModel = viewModelSupplier()
          record(viewModel)
          create()
      }

      internal fun takeSnapshot(): ScreenSnapshot<STATE, EVENT> {
          val viewState = viewModel.viewState
              .value
          return ScreenSnapshot(viewState = viewState, events = recordedEvents.toList())
      }

      internal fun cancel() {
          viewModel.viewModelScope
              .cancel()
      }

      private fun record(screenViewModel: VM) {
          scope.backgroundScope
              .launch(UnconfinedTestDispatcher(scope.testScheduler)) {
                  screenViewModel.events
                      .collect { event -> recordedEvents += event }
              }
      }
  }
  ```
  `RunScreenTest.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.test

  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.Router
  import io.github.nakulov.strata.screen.news.ViewNews
  import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
  import kotlinx.coroutines.Dispatchers
  import kotlinx.coroutines.ExperimentalCoroutinesApi
  import kotlinx.coroutines.test.UnconfinedTestDispatcher
  import kotlinx.coroutines.test.resetMain
  import kotlinx.coroutines.test.runTest
  import kotlinx.coroutines.test.setMain

  private const val NO_SNAPSHOT = "Сценарий экрана не завершился: runTest вернулся без снимка"

  /**
   * Сценарий ViewModel экрана без Compose и записи стека: подключает фичи, [router] и [logger], как `StrataScreen`,
   * и возвращает снимок того, что видит View в конце. ViewModel создаёт [viewModelSupplier] — после подмены
   * `Dispatchers.Main`: `viewStateOf` запускает сбор в `viewModelScope` уже в конструкторе. Router — настоящий, с
   * `RecordingNavigator` из `strata-navigation-test`: навигация проверяется списком команд. `SavedStateHandle` на
   * Android — `Bundle`: `saveAndRecreate` — в тестах десктопа или с Robolectric.
   *
   * ```
   * val snapshot = runScreenTest(router, logger, viewModelSupplier = { SearchViewModel(search, mapper) }) {
   *     create()
   *     visible()
   *     viewModel.search(query = "kotlin")
   * }
   * snapshot.viewState shouldBe expectedState
   * ```
   */
  @OptIn(ExperimentalCoroutinesApi::class)
  public fun <
      STATE,
      EVENT : ViewNews,
      ACTIONS,
      ROUTER : Router<*, ACTIONS>,
      VM : StrataViewModel<STATE, EVENT, ACTIONS, ROUTER>,
      > runScreenTest(
      router: ROUTER,
      logger: StrataScreenLogger,
      viewModelSupplier: () -> VM,
      scenarioConsumer: ScreenTestScope<STATE, EVENT, ACTIONS, ROUTER, VM>.() -> Unit,
  ): ScreenSnapshot<STATE, EVENT> {
      var snapshot: ScreenSnapshot<STATE, EVENT>? = null
      // runTest на JVM (Android, десктоп) завершается до возврата: снимок готов к return.
      runTest {
          Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
          try {
              val screenScope = ScreenTestScope(
                  router = router,
                  logger = logger,
                  viewModelSupplier = viewModelSupplier,
                  scope = this,
              )
              screenScope.scenarioConsumer()
              snapshot = screenScope.takeSnapshot()
              screenScope.cancel()
          } finally {
              Dispatchers.resetMain()
          }
      }
      return checkNotNull(snapshot) { NO_SNAPSHOT }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-screen-test:desktopTest --tests '*ScreenTestSpec*'` — `BUILD SUCCESSFUL`; не выводятся типы `STATE`, `EVENT` из `viewModelSupplier` — ⚠️ остановиться и сообщить (вариант — явные аргументы типа в примере README)
- [x] 4. Запустить `./gradlew :strata-screen-test:updateLegacyAbi`, затем `./gradlew :strata-screen-test:check` — `BUILD SUCCESSFUL`
- [x] 5. Порог `strata-screen-test` — шаг «Порог» из «Технических деталей» (первый замер модуля)
- [x] 6. Коммит — тест, код, дамп и порог вместе

### Задача 17: README модуля
- Создать: `strata-screen/README.md`

Тест: не применим — документация.

- [x] 1. `strata-screen/README.md`:
  ````markdown
  # strata-screen

  Экран Strata: ViewModel с фичами, View на Compose и Router навигации. Экран не пишет подписку на состояние, связку
  News и обработку жизненного цикла — их делает библиотека.

  ## ViewModel

  ```kotlin
  class SearchViewModel(
      private val search: SearchFeature,
      private val mapper: SearchViewStateMapper,
  ) : StrataViewModel<SearchViewState, SearchEvent, SearchActions, SearchRouter>(
      features = listOf(search),
      eventClass = SearchEvent::class,
  ), SearchActions {

      override val viewState = viewStateOf(search) { state -> mapper.map(state) }

      override val actions: SearchActions
          get() = this

      override fun search(query: String) {
          search.accept(SearchAction.Query(query))
      }

      override fun onCreate() {
          search.accept(SearchAction.LoadRecent)
      }

      override fun onVisible(reason: VisibilityReason) {
          if (reason == VisibilityReason.ConfigurationChange) return
          search.accept(SearchAction.Refresh)
      }
  }
  ```

  - `features` — фичи экрана: библиотека восстанавливает их после убийства процесса, запускает в `viewModelScope` и
    сохраняет; фича не из `features` в `viewStateOf` — ошибка при создании.
  - `actions` — действия экрана, которые вызывает View и в которые Router передаёт результат экрана сверху; тип — `ACTIONS` ViewModel. Обычно ViewModel реализует их сама: `override val actions get() = this`.
  - `viewStateOf(f1, …, f8) { s1, …, s8 -> … }` — состояние View из состояний фич.
  - `onCreate()` — один раз за жизнь ViewModel: одноразовая загрузка. `onVisible(reason)` / `onHidden(reason)` —
    каждый показ и скрытие: обновление и остановка.
  - Причина `VisibilityReason`: `Navigation` — переход по стеку, `AppForeground` — фон (десктоп — свёрнутое окно),
    `ConfigurationChange` — поворот, тема, язык на Android. `onVisible` получает причину предыдущего скрытия; первый
    показ — `Navigation`.

  Видимость — View в композиции и lifecycle ≥ STARTED. При переходе вперёд `onVisible(B)` приходит раньше
  `onHidden(A)`: A скрывается после конца анимации; при возврате B скрывается сразу, в начале анимации, раньше
  `onVisible(A)`. Экран под диалогом виден — `onHidden` не получает.

  Служебные вызовы ViewModel (`connect`, `dispatchVisible`, `dispatchHidden`, `events`) помечены
  `@StrataScreenHostApi`: их вызывает хост экрана — `StrataScreen`, `strata-activity`, `strata-screen-test`; код
  экрана их не вызывает.

  ## News

  - `NavigationNews` — в Router экрана; тип навигации Router — `navigationClass`, другой — ошибка.
  - `ViewNews` — во View, один раз, когда экран виден; пока экран повёрнут, в фоне или скрыт переходом, событие ждёт.
    При возврате событие может быть давним: устаревающее событие — поле состояния, а не News. Событие, которое
    должно пережить убийство процесса, — поле состояния и Wish «показано».
  - Остальные — `onNews(news)` ViewModel: связь между фичами. Не переопределён — предупреждение в лог экрана.

  ## Router

  ```kotlin
  class SearchRouter(
      private val navigator: Navigator,
      logger: StrataScreenLogger,
  ) : Router<SearchNavigation, SearchActions>(SearchNavigation::class, logger) {

      override fun onNavigation(news: SearchNavigation) {
          when (news) {
              is SearchNews.OpenItem -> navigator.execute(NavigationCommand.Push(route = AppRoute.Item(news.id)))
          }
      }

      override fun onResult(result: NavigationResult, actions: SearchActions) {
          when (result) {
              is FilterResult -> actions.applyFilter(result.filter)
              else -> super.onResult(result, actions)
          }
      }
  }
  ```

  Результат экрана сверху (`Pop(result = …)`) Router получает один раз — при показе экрана и, пока экран виден, по
  сигналу записи (закрылся диалог над ним). Необработанный результат — предупреждение в лог. Router не хранит
  Activity и `actions`: после поворота экран создаёт новый.

  ## View

  ```kotlin
  class SearchView(
      private val snackbarHostState: SnackbarHostState,
  ) : StrataView<SearchViewState, SearchEvent, SearchActions>() {

      @Composable
      override fun Content(state: SearchViewState, actions: SearchActions) {
          // …
      }

      override suspend fun onEvent(event: SearchEvent) {
          snackbarHostState.showSnackbar(event.message)
      }
  }
  ```

  `onEvent` — `suspend`: следующее событие ждёт завершения предыдущего. Строки и цвета из ресурсов приложения
  разрешаются во View: иначе при смене языка или темы они не обновятся. Превью —
  `SearchView(previewSnackbar).Content(previewState, previewActions)`.

  ## Экран

  ```kotlin
  class SearchScreen(
      private val repository: SearchRepository,
      snackbarHostState: SnackbarHostState,
  ) : StrataScreen<SearchViewState, SearchEvent, SearchActions, SearchRouter, SearchViewModel>(SearchViewModel::class) {

      override val view = SearchView(snackbarHostState)

      override fun createViewModel(): SearchViewModel {
          return SearchViewModel(SearchFeature(repository), SearchViewStateMapper())
      }

      override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): SearchRouter {
          return SearchRouter(navigator, logger)
      }
  }

  val screens = Screens(
      setOf(
          screen<AppRoute.Search> { _ ->
              val searchScreen = remember { SearchScreen(repository, snackbarHostState) }
              searchScreen.Content()
          },
      ),
  )
  ```

  Экран — в `remember`: при перекомпоновке родителя View с её состоянием не создаётся заново.

  ## Сохранение

  Фича с `Saver` сохраняется в `SavedStateHandle` записи стека: ключ — `strata.feature.<класс>#<номер среди фич
  класса>`; после убийства процесса новая ViewModel восстанавливает фичи до запуска и получает `onCreate()`.

  ## Лог

  Предупреждения экрана — `LocalStrataScreenLogger`, по умолчанию `Log.w` с тегом `Strata` на Android и
  `System.err` на десктопе. Свой лог — в корне рядом со `StrataNavHost`:

  ```kotlin
  CompositionLocalProvider(LocalStrataScreenLogger provides StrataScreenLogger { message -> appLog.warn(message) }) {
      StrataNavHost(holder)
  }
  ```

  ## Тесты

  `strata-screen-test` — сценарий ViewModel без Compose. Фичи — настоящие, с подменёнными зависимостями
  (репозиторий — мок): ViewModel запускает и сохраняет фичи, фейк `FeatureHandle` из `strata-core-test` для этого
  не подходит.

  ```kotlin
  val snapshot = runScreenTest(
      router = SearchRouter(navigator, logger),
      logger = logger,
      viewModelSupplier = { SearchViewModel(SearchFeature(repository), SearchViewStateMapper()) },
  ) {
      create()
      visible()
      viewModel.search(query = "kotlin")
  }
  snapshot.viewState shouldBe expectedState
  snapshot.events shouldBe listOf(SearchEvent.NotFound)
  navigator.commands shouldBe listOf(NavigationCommand.Push(route = AppRoute.Item(id = 7)))
  ```

  `navigator` — `RecordingNavigator` из `strata-navigation-test`. ViewModel создаёт `viewModelSupplier`: сценарий
  подменяет `Dispatchers.Main` до её создания. `saveAndRecreate()` — убийство процесса: следующая ViewModel — той же
  фабрикой; на Android `SavedStateHandle` — `Bundle`: в тестах десктопа или с Robolectric. View —
  `Content(state, actions)`, скриншот- и UI-тесты без помощи библиотеки.

  На Android причина `AppForeground` считается по запущенным Activity: модуль регистрирует `Initializer`
  `androidx.startup` в своём манифесте.
  ````
- [x] 2. Коммит — README

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: сценарий ViewModel без Compose — создание, видимость, состояние, события, навигация, убийство процесса
- [x] Крайние случаи обработаны: ViewModel создаётся после подмены `Main`; после `saveAndRecreate` состояние — новой ViewModel; scope ViewModel отменён после сценария
- [x] Документация: `strata-screen/README.md`

## PR 9: демо экрана Strata в sample-android
**Объём:** `sample/app-android` — экран-счётчик; ≈ 18 файлов

### Задача 18: экран-счётчик
- Изменить: `sample/app-android/build.gradle.kts` — `strata-screen`
- Изменить: `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/DemoRoute.kt` — `Counter`
- Изменить: `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/DemoResult.kt` — `id` публичный
- Изменить: `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/DemoScreens.kt` — регистрация и кнопка
- Создать: `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/counter/*.kt` — 14 файлов

Тест: не применим — у `app-android` нет тестов, тестовой инфраструктуры и порога (`sample/app-android/build.gradle.kts`); логику демо (`CounterReducer`, `CounterSaver`, `CounterRouter.onResult`) проверяет ручной сценарий «После завершения» — решение при ревью плана (М2), согласовано пользователем 2026-12-13. Проверка — сборка и `check`.

- [x] 1. Сборка и маршрут. `build.gradle.kts` — в `dependencies` после `implementation(projects.strataNavigation)`: `implementation(projects.strataScreen)`. `DemoRoute.kt` — в `sealed interface`:
  ```kotlin
      @Serializable
      @SerialName("counter")
      data object Counter : DemoRoute
  ```
  `DemoResult.kt:11` — `private val id: Long` → `val id: Long` (Router экрана-счётчика читает выбранный id).
- [x] 2. Фича. `counter/CounterState.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.counter

  data class CounterState(
      val count: Int,
      val visibilityLog: List<String>,
  )
  ```
  `counter/CounterAction.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.counter

  import io.github.nakulov.strata.core.Action
  import io.github.nakulov.strata.core.Wish

  sealed interface CounterAction : Action {

      data object Increment : CounterAction, Wish

      data class Pick(
          val count: Int,
      ) : CounterAction, Wish

      data class Record(
          val entry: String,
      ) : CounterAction, Wish

      data object Save : CounterAction, Wish

      data object OpenPicker : CounterAction, Wish
  }
  ```
  `counter/CounterActor.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.counter

  import io.github.nakulov.strata.core.Actor
  import io.github.nakulov.strata.core.Strategy
  import kotlinx.coroutines.flow.flowOf

  // Демо без загрузки: Effect — само действие.
  class CounterActor : Actor<CounterAction, CounterState, CounterAction>() {

      init {
          on<CounterAction.Increment>(
              strategy = Strategy.Sequential,
              errorFunction = { _ -> null },
          ) { action, _ -> flowOf(action) }
          on<CounterAction.Pick>(
              strategy = Strategy.Sequential,
              errorFunction = { _ -> null },
          ) { action, _ -> flowOf(action) }
          on<CounterAction.Record>(
              strategy = Strategy.Sequential,
              errorFunction = { _ -> null },
          ) { action, _ -> flowOf(action) }
          on<CounterAction.Save>(
              strategy = Strategy.Sequential,
              errorFunction = { _ -> null },
          ) { action, _ -> flowOf(action) }
          on<CounterAction.OpenPicker>(
              strategy = Strategy.Sequential,
              errorFunction = { _ -> null },
          ) { action, _ -> flowOf(action) }
      }
  }
  ```
  `counter/CounterReducer.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.counter

  import io.github.nakulov.strata.core.Reducer

  object CounterReducer : Reducer<CounterState, CounterAction> {

      override fun reduce(state: CounterState, effect: CounterAction): CounterState {
          return when (effect) {
              is CounterAction.Increment -> state.copy(count = state.count + 1)
              is CounterAction.Pick -> state.copy(count = effect.count)
              is CounterAction.Record -> state.copy(visibilityLog = state.visibilityLog + effect.entry)
              is CounterAction.Save -> state
              is CounterAction.OpenPicker -> state
          }
      }
  }
  ```
  `counter/CounterNavigation.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.counter

  import io.github.nakulov.strata.screen.news.NavigationNews

  sealed interface CounterNavigation : NavigationNews
  ```
  `counter/CounterNews.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.counter

  import io.github.nakulov.strata.screen.news.ViewNews

  sealed interface CounterNews {

      data class Saved(
          val count: Int,
      ) : CounterNews, ViewNews

      data object OpenPicker : CounterNews, CounterNavigation
  }
  ```
  `counter/CounterSaved.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.counter

  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  @Serializable
  data class CounterSaved(
      @SerialName("count")
      val count: Int,
  )
  ```
  `counter/CounterSaver.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.counter

  import io.github.nakulov.strata.core.Saver
  import kotlinx.serialization.serializer

  // Журнал видимости не сохраняется: после убийства процесса виден только счёт.
  class CounterSaver : Saver<CounterState, CounterSaved>(serializer<CounterSaved>()) {

      override fun save(state: CounterState): CounterSaved {
          return CounterSaved(count = state.count)
      }

      override fun restore(initial: CounterState, saved: CounterSaved): CounterState {
          return initial.copy(count = saved.count)
      }
  }
  ```
  `counter/CounterFeature.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.counter

  import io.github.nakulov.strata.core.Feature
  import io.github.nakulov.strata.core.Reaction

  class CounterFeature : Feature<CounterAction, CounterState, CounterAction, CounterNews>(
      initialState = CounterState(count = 0, visibilityLog = emptyList()),
      actor = CounterActor(),
      reducer = CounterReducer,
      postProcessor = { state, effect ->
          when (effect) {
              is CounterAction.Save -> listOf(Reaction.Out(CounterNews.Saved(count = state.count)))
              is CounterAction.OpenPicker -> listOf(Reaction.Out(CounterNews.OpenPicker))
              else -> emptyList()
          }
      },
      saver = CounterSaver(),
  )
  ```
- [x] 3. Экран. `counter/CounterActions.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.counter

  interface CounterActions {

      fun increment()

      fun save()

      fun openPicker()

      fun applyPicked(id: Long)
  }
  ```
  `counter/CounterViewModel.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.counter

  import io.github.nakulov.strata.core.accept
  import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
  import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
  import io.github.nakulov.strata.screen.viewmodel.viewStateOf
  import kotlinx.coroutines.flow.StateFlow

  // Журнал видимости — для ручной проверки причин onCreate / onVisible / onHidden на устройстве.
  class CounterViewModel(
      private val feature: CounterFeature,
  ) : StrataViewModel<CounterState, CounterNews.Saved, CounterActions, CounterRouter>(
      features = listOf(feature),
      eventClass = CounterNews.Saved::class,
  ),
      CounterActions {

      override val viewState: StateFlow<CounterState> = viewStateOf(feature) { state -> state }

      override val actions: CounterActions
          get() = this

      override fun increment() {
          feature.accept(CounterAction.Increment)
      }

      override fun save() {
          feature.accept(CounterAction.Save)
      }

      override fun openPicker() {
          feature.accept(CounterAction.OpenPicker)
      }

      override fun applyPicked(id: Long) {
          feature.accept(CounterAction.Pick(count = id.toInt()))
      }

      override fun onCreate() {
          feature.accept(CounterAction.Record(entry = "onCreate"))
      }

      override fun onVisible(reason: VisibilityReason) {
          feature.accept(CounterAction.Record(entry = "onVisible($reason)"))
      }

      override fun onHidden(reason: VisibilityReason) {
          feature.accept(CounterAction.Record(entry = "onHidden($reason)"))
      }
  }
  ```
  `counter/CounterRouter.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.counter

  import io.github.nakulov.strata.navigation.NavigationResult
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.sample.app.android.DemoResult
  import io.github.nakulov.strata.sample.app.android.DemoRoute
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.Router

  class CounterRouter(
      private val navigator: Navigator,
      logger: StrataScreenLogger,
  ) : Router<CounterNavigation, CounterActions>(
      navigationClass = CounterNavigation::class,
      logger = logger,
  ) {

      override fun onNavigation(news: CounterNavigation) {
          when (news) {
              is CounterNews.OpenPicker -> navigator.execute(NavigationCommand.Push(route = DemoRoute.Picker))
          }
      }

      override fun onResult(result: NavigationResult, actions: CounterActions) {
          when (result) {
              is DemoResult -> actions.applyPicked(result.id)
              else -> super.onResult(result, actions)
          }
      }
  }
  ```
  `counter/CounterView.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.counter

  import android.content.Context
  import android.widget.Toast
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
  private const val COUNT_PREFIX = "Счёт: "
  private const val INCREMENT = "Плюс один"
  private const val SAVE = "Показать тост"
  private const val PICK = "Выбрать в диалоге"
  private const val SAVED_PREFIX = "Счёт сейчас: "

  // Тост — системный вызов демо: в библиотеке такие вызовы за обёртками, демо показывает событие View как есть.
  class CounterView(
      private val context: Context,
  ) : StrataView<CounterState, CounterNews.Saved, CounterActions>() {

      @Composable
      override fun Content(state: CounterState, actions: CounterActions) {
          val visibilityLog = state.visibilityLog
          Column(
              modifier = Modifier
                  .background(Color.White)
                  .padding(all = SCREEN_PADDING.dp),
          ) {
              BasicText(text = COUNT_PREFIX + state.count)
              BasicText(text = INCREMENT, modifier = Modifier.clickable { actions.increment() })
              BasicText(text = SAVE, modifier = Modifier.clickable { actions.save() })
              BasicText(text = PICK, modifier = Modifier.clickable { actions.openPicker() })
              visibilityLog.forEach { entry -> BasicText(text = entry) }
          }
      }

      override suspend fun onEvent(event: CounterNews.Saved) {
          Toast.makeText(
              context,
              SAVED_PREFIX + event.count,
              Toast.LENGTH_SHORT,
          )
              .show()
      }
  }
  ```
  `counter/CounterScreen.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.counter

  import android.content.Context
  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.screen.host.StrataScreen
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.view.StrataView

  class CounterScreen(
      context: Context,
  ) : StrataScreen<CounterState, CounterNews.Saved, CounterActions, CounterRouter, CounterViewModel>(
      viewModelClass = CounterViewModel::class,
  ) {

      override val view: StrataView<CounterState, CounterNews.Saved, CounterActions> = CounterView(context)

      override fun createViewModel(): CounterViewModel {
          return CounterViewModel(CounterFeature())
      }

      override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): CounterRouter {
          return CounterRouter(navigator, logger)
      }
  }
  ```
  `DemoScreens.kt` — константа `private const val OPEN_COUNTER = "Экран Strata: счётчик"`, в `createDemoScreens()` — `createCounterScreen()` в `setOf(…)` (аргументов 4 — каждый с новой строки), в `createHomeScreen()` в `mapOf(…)` — `OPEN_COUNTER to NavigationCommand.Push(route = DemoRoute.Counter)`, и функция:
  ```kotlin
  // Экран — в remember: при перекомпоновке родителя View не создаётся заново.
  private fun createCounterScreen(): ScreenFactory<DemoRoute.Counter> {
      return screen<DemoRoute.Counter> { _ ->
          val context = LocalContext.current
          val counterScreen = remember(context) { CounterScreen(context) }
          counterScreen.Content()
      }
  }
  ```
  с импортами `androidx.compose.runtime.remember`, `androidx.compose.ui.platform.LocalContext` и `io.github.nakulov.strata.sample.app.android.counter.CounterScreen`.
- [x] 4. Запустить `./gradlew :sample:app-android:assembleDebug` — `BUILD SUCCESSFUL`; затем `./gradlew :sample:app-android:processDebugMainManifest` и `grep -r StartedActivitiesInitializer sample/app-android/build/intermediates/merged_manifest` — строка `meta-data` есть в манифесте приложения
- [x] 5. Запустить `./gradlew :sample:app-android:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — демо

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: приложение собирается, `Initializer` в объединённом манифесте
- [x] Крайние случаи обработаны: результат не `DemoResult` — `super.onResult` (предупреждение)
- [x] Последний блок: критерии цели из «Обзора» — по пунктам (ручная проверка — «После завершения»)

## Открыто
- Сворачивание окна на десктопе → `onHidden(AppForeground)`: по исходникам закрыто частично — lifecycle окна CMP у свёрнутого и отсоединённого окна `CREATED` (`ComposeContainer.desktop.kt:577–585`), трекер (задача 14) при остановленном хосте берёт причину источника — `AppForeground`; на живом окне не проверено — проверка вручную на десктопном демо в задаче #11 (каталог примеров); не подтвердится — запасной из груминга: состояние окна в источнике видимости десктопа (`LocalAwtWindow`), отдельной задачей — пользователь — до #11
- Хост навигации во Fragment: lifecycle хоста — `viewLifecycleOwner` Fragment; Fragment остановлен при работающей Activity (замена Fragment) → источник Android: смены конфигурации нет, другой Activity нет → `AppForeground` вместо `Navigation` — предполагаю по коду `ActivityHideReasonSource`, не проверено — пользователь — до #35 (`strata-activity`) или до первого хоста во Fragment

## После завершения
- Ручная проверка на устройстве Android (sample-android, «Экран Strata: счётчик»), журнал видимости на экране:
  1. Открыть экран — `onCreate`, `onVisible(Navigation)`.
  2. Повернуть — `onHidden(ConfigurationChange)`, `onVisible(ConfigurationChange)`; счёт тот же, `onCreate` не повторился.
  3. «Домой» и вернуться — `onHidden(AppForeground)`, `onVisible(AppForeground)`.
  4. «Выбрать в диалоге» → «Выбрать 42» — счёт 42, `onHidden` под диалогом нет.
  5. «Показать тост», сразу «Домой», вернуться — тост показывается после возврата.
  6. «Плюс один» несколько раз, «Домой», `adb shell am kill io.github.nakulov.strata.sample.app.android`, вернуться — счёт восстановлен, журнал — `onCreate`, `onVisible(Navigation)`.
- Задача #4 — «Решено в работе» по PR блоков; #35 — `strata-activity` подключает `StrataViewModel` через `@StrataScreenHostApi` своим источником видимости.
