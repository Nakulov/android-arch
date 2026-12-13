# Навигация strata-navigation

**Цель:** модуль `strata-navigation` на Navigation 3 — дерево навигации, команды-данные, держатель дерева у владельца ViewModelStore и `StrataNavHost`; тестовый артефакт `strata-navigation-test`; демо в sample.
**Архитектура:** команды — данные, чистая функция `(дерево, источник, команда) -> Reduction` применяет их на копии дерева, держатель присваивает результат одним `MutableStateFlow.update`. Реестр `Screens` — у держателя: из него проверки переходов и сериализация дерева. `StrataNavHost` сводит активный путь дерева в плоский список `NavEntry` для `NavDisplay` с декораторами ViewModel и `rememberSaveable` по id записи.
**Стек:** Kotlin 2.5 KMP (Android + desktop), Compose Multiplatform 1.13, Navigation 3 KMP `org.jetbrains.androidx.navigation3:navigation3-ui:1.2.0`, lifecycle KMP 2.11.0 (`viewmodel-compose`, `viewmodel-savedstate`, `viewmodel-navigation3`), kotlinx.serialization 1.13 (json), Kotest + KotestKit, mockk, Compose UI test (desktop).

---

## Ограничения
- Не трогать: `strata-core/**` — навигация не зависит от MVI (`groom-1.md:61-89`, пункт 5/9 #1); зависимости `strata-navigation` на `strata-core` нет. Исключение — только `strata-core/build.gradle.kts` в PR 11 (решение пользователя по ревью PR #48, П4: общая сборка в convention-плагинах).
- Material3 не подключается: bottom sheet и две панели — `strata-navigation-material3` (#9).
- Тип Navigation 3 в публичном API — только `SceneStrategy` в параметре `StrataNavHost` (для автора своей стратегии); остальной API — свои типы.
- debug-флага нет: `OnParent` в корне — исключение всегда (`groom-3.md:50`).
- Android-цель — `com.android.kotlin.multiplatform.library`, один вариант (`groom-2.md`, пункт 3/8).
- Порог покрытия — замер с округлением вниз, поднимается каждым блоком, не снижается (KT-TEST-7).
- PR — до 15 файлов, считая тесты, данные и `.api` (решение пользователя 2026-12-13).
- Контейнер со вкладками (`container<…>(tabs = …)`, оболочка, мастер) — #6: в #5 дерево и команды контейнера есть, регистрации контейнера нет (`ScreenFactory.tabs` — `internal`, в #5 всегда `null`).
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: `strata-navigation` — `Route`, `NavigationResult`, команды (`Push`, `Pop`, `Replace`, `PopTo`, `NewStack`, `Sequence`, `OnParent`, `OnRoot`, `SelectTab`), дерево `NavigationState`, реестр `Screens` и сборщик `screen<R>`, `NavigationHolder` с `Navigator` на запись и `takeResult`, `navigationHolder`/`rememberNavigationHolder`, `StrataNavHost` с диалогами и переходами, лог модуля; `strata-navigation-test` — `RecordingNavigator`, `testNavigationHolder`; README; демо в sample.
- Какую проблему решает, что даёт: навигация без `Activity` на Android и десктопе; составные переходы атомарны (`Sequence` на всём дереве); аргументы — поля route, результат — в записи стека, оба переживают убийство процесса; диалоги — обычные записи стека со своей ViewModel.
- Как встраивается: приложение регистрирует экраны в `Screens`, создаёт держатель у Activity или окна и рисует `StrataNavHost(holder)`; экран получает `Navigator` и `NavigationResultReceiver` своей записи через `LocalNavigator`/`LocalResultReceiver` — их забирает `strata-screen` (#4).
- Критерии цели:
  - `./gradlew :strata-navigation:check :strata-navigation-test:check :sample:app-desktop:check` — `BUILD SUCCESSFUL`;
  - в sample на Android и десктопе работают push, pop, результат, диалог и «назад».

## Контекст
Сокращения путей в плане:
- `M/` = `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/`
- `T/` = `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/`
- `DT/` = `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/`
- `AM/`, `DM/` = `strata-navigation/src/androidMain/…/navigation/`, `strata-navigation/src/desktopMain/…/navigation/`
- `AHT/` = `strata-navigation/src/androidHostTest/kotlin/io/github/nakulov/strata/navigation/`
- `NT/` = `strata-navigation-test/src/commonMain/kotlin/io/github/nakulov/strata/navigation/test/`, `NTT/` — его `commonTest`

- Задействованные файлы:
  - `settings.gradle.kts:65-68` — модули проекта, `strata-navigation*` нет;
  - `gradle/libs.versions.toml` — нет Nav3, lifecycle, ui-test, плагина serialization;
  - `build.gradle.kts:3-11` — плагины корня `apply false`;
  - `build-logic/.../StrataLibraryPlugin.kt:18-25` — KMP, ABI (`explicitApi`, `checkLegacyAbi`), публикация; Compose не подключает;
  - `strata-core/src/commonMain/.../StrataCore.kt`, `StrataCoreLogger.kt`, `PlatformLogger*.kt` — образец лога модуля;
  - `strata-core/.../StrataTestApi.kt`, `strata-core-test/.../FakeFeatureHandle.kt` — образец opt-in и тестового артефакта;
  - `strata-core/build.gradle.kts` — образец модуля (detekt-project.yml, порог);
  - `sample/app-android/.../MainActivity.kt`, `sample/app-desktop/.../Main.kt` — точки входа sample.
- Паттерны: публичное API с `public` (explicit API), `.api` — `./gradlew :<модуль>:updateLegacyAbi`; лог — `fun interface`, который передаётся держателю параметром (глобального `object` нет), платформа — `expect`/`actual`, системные вызовы — только за классами-обёртками; тесты KMP — `commonTest` (desktop и Android host), UI-тесты Compose — только `desktopTest`; `isReturnDefaultValues = false` в Android host-тестах — Android API в `commonTest` не вызывается.
- Зависимости: версии проверены по Maven Central 2026-12-13 — `navigation3-ui:1.2.0` (Compose ≥ 1.10, совместим с CMP 1.13), `lifecycle-*:2.11.0`, `savedstate:1.4.0`.
- Банк знаний: BANK-1 (кодстайл Kotlin), BANK-2 (тесты Kotlin) — код плана написан по ним.

## Структура файлов
Ответственность по пакетам `io.github.nakulov.strata.navigation`:
- корень — общий API модуля: маршрут, результат, лог, opt-in тестов;
- `.tree` — модель дерева и его обход, сериализация;
- `.screen` — регистрация экранов;
- `.command` — команды и их чистое применение, «назад»;
- `.holder` — держатель дерева, `Navigator` и приём результата записи, держатель у владельца;
- `.host` — Compose: `StrataNavHost` и его части.

Блок 1 — сборка и прототип:
- Изменить: `settings.gradle.kts:66` — `include(":strata-navigation")`
- Изменить: `gradle/libs.versions.toml` — версии и библиотеки Nav3, lifecycle, savedstate, Compose, ui-test, serialization-json; плагин `kotlin-serialization`
- Изменить: `build.gradle.kts:10` — `alias(libs.plugins.kotlin.serialization) apply false`
- Создать: `strata-navigation/build.gradle.kts` — модуль: библиотека Strata + Compose + serialization
- Создать: `DT/host/Nav3ContractSpec.kt`, `Nav3ContractSpecData.kt` — контракт Nav3, на который опирается хост
- Создать: `DT/host/ContractHost.kt`, `ContractScreen.kt`, `ContractKey.kt`, `ContractEvents.kt`, `ContractViewModel.kt` — обвязка прототипа (исключение KT-TEST-6)
- Создать: `strata-navigation/api/desktop/strata-navigation.api`, `api/android/strata-navigation.api` — порождённые

Блок 2 — модель дерева:
- Создать: `M/Route.kt` — маркер маршрута
- Создать: `M/NavigationResult.kt` — маркер результата
- Создать: `M/tree/StackEntry.kt` — запись стека; вход: `StackEntry(id, route, container?, result?)`
- Создать: `M/tree/EntryContainer.kt` — вкладки записи-контейнера
- Создать: `M/tree/TabStack.kt` — стек одной вкладки
- Создать: `M/tree/NavigationState.kt` — дерево и его обход; вход: `findLocation(entryId): EntryLocation?`, `getStack(address)`, `withStack(address, entries)`, `findActivePath()`, `getVisibleEntries()`
- Создать: `M/tree/StackAddress.kt` — адрес стека в дереве
- Создать: `M/tree/EntryLocation.kt` — где запись и на вершине ли она
- Создать: `M/tree/StackTarget.kt` — стек, к которому применяется команда
- Создать: `T/TestRoute.kt` — маршруты тестов
- Создать: `T/tree/NavigationStateSpec.kt`, `NavigationStateSpecData.kt` — обход и правка дерева
- Изменить: `strata-navigation/api/*/strata-navigation.api` — порождённые

Блок 3 — регистрация:
- Создать: `M/screen/Presentation.kt` — вид показа
- Создать: `M/screen/FullScreenPresentation.kt` — полный экран
- Создать: `M/screen/ResultType.kt` — объявленный тип результата; вход: `ResultType.of<T>()`
- Создать: `M/screen/ScreenFactory.kt` — экран в реестре
- Создать: `M/screen/LambdaScreenFactory.kt` — фабрика из лямбды
- Создать: `M/screen/ScreenBuilder.kt` — сборщик `screen<R>(presentation, result) { route -> … }`
- Создать: `M/screen/Screens.kt` — реестр; вход: `requireFactory(route)`, `findTabs(route)`, `requireDeclaredResult(route, result)`, `serializersModule`
- Создать: `T/TestResult.kt`, `T/ForeignResult.kt` — результаты тестов
- Создать: `T/screen/ScreensSpec.kt`, `ScreensSpecData.kt` — реестр, регистрация `sealed`-результата (проверка 11 прототипа)
- Создать: `T/screen/ScreenBuilderSpec.kt` — сборщик
- Изменить: `strata-navigation/api/*` — порождённые

Блок 4 — команды и свой стек:
- Создать: `M/command/NavigationCommand.kt` — команды-данные
- Создать: `M/command/IfExists.kt` — политика `Push` для равного маршрута
- Создать: `M/command/EntryFactory.kt` — новая запись (с вкладками контейнера); вход: `createEntry(route): StackEntry`
- Создать: `M/command/Reduction.kt` — итог применения команды
- Создать: `M/command/PushReducer.kt` — `Push`, `Replace`, `NewStack`
- Создать: `M/command/PopReducer.kt` — `Pop`, `PopTo` и доставка результата в запись
- Создать: `T/command/EntryFactorySpec.kt`, `EntryFactorySpecData.kt`, `PushReducerSpec.kt`, `PushReducerSpecData.kt`, `PopReducerSpec.kt`, `PopReducerSpecData.kt`
- Изменить: `strata-navigation/api/*` — порождённые

Блок 5 — команды по дереву, «назад», сериализация:
- Создать: `M/command/TabReducer.kt` — `SelectTab`
- Создать: `M/command/CommandReducer.kt` — источник команды, адресация, `Sequence`, `OnParent`, `OnRoot`; вход: `reduceFrom(state, entryId, command)`, `reduceAt(target, command)`
- Создать: `M/command/BackReducer.kt` — «назад» по активному пути; вход: `back(state)`
- Создать: `M/tree/NavigationStateCodec.kt` — дерево в строку и обратно
- Создать: `T/command/TabReducerSpec.kt`, `TabReducerSpecData.kt`, `CommandReducerSpec.kt`, `CommandReducerSpecData.kt`, `BackReducerSpec.kt`, `BackReducerSpecData.kt`
- Создать: `T/tree/NavigationStateCodecSpec.kt`, `NavigationStateCodecSpecData.kt`

Блок 6 — держатель и лог:
- Создать: `M/command/CommandResult.kt` — выполнена ли команда
- Создать: `M/holder/Navigator.kt` — команды экрана
- Создать: `M/holder/NavigationResultReceiver.kt` — результат записи
- Создать: `M/holder/NavigationHolder.kt` — держатель дерева; вход: `state`, `execute(command)`, `back()`, `createNavigator(entryId)`, `createResultReceiver(entryId)`, `encodeState(state)`
- Создать: `M/holder/CreateNavigationHolder.kt` — `internal fun createNavigationHolder(screens, start, savedText, logger, idSupplier)`: сборка графа (`EntryFactory`, решатели, кодек, начальное дерево из сохранённой строки) — отдельная ответственность, не фабрика класса (правка по ревью PR #43)
- Создать: `M/StrataNavigationLogger.kt`, `M/PlatformLogger.kt`, `M/UuidSupplier.kt`, `AM/AndroidLogger.kt`, `AM/PlatformLogger.android.kt`, `DM/StderrLogger.kt`, `DM/PlatformLogger.desktop.kt` — лог модуля и обёртки над системными вызовами (`Log.w`, `System.err`, `Uuid.random()`)
- Создать: `T/holder/NavigationHolderSpec.kt`, `NavigationHolderSpecData.kt`, `T/UuidSupplierSpec.kt`, `UuidSupplierSpecData.kt`, `AHT/AndroidLoggerSpec.kt`, `AHT/PlatformLoggerSpec.kt`, `DT/StderrLoggerSpec.kt`, `DT/PlatformLoggerSpec.kt`
- Изменить: `strata-navigation/api/*` — порождённые

Блок 7 — держатель у владельца:
- Создать: `M/holder/NavigationHolderViewModel.kt` — служебная ViewModel, дерево в `SavedStateHandle`
- Создать: `M/holder/NavigationHolderProvider.kt` — `navigationHolder(owner, screens, start, logger)`
- Создать: `M/holder/DetachedNavigationHolder.kt` — держатель без владельца для тестов
- Создать: `M/StrataNavigationTestApi.kt` — opt-in
- Создать: `M/host/RememberNavigationHolder.kt` — `rememberNavigationHolder(screens, start, logger)`
- Создать: `DT/holder/NavigationHolderViewModelSpec.kt`, `NavigationHolderViewModelSpecData.kt`, `T/holder/DetachedNavigationHolderSpec.kt`, `DT/host/RememberNavigationHolderSpec.kt`, `RememberNavigationHolderSpecData.kt`, `DT/host/HostEvents.kt`
- Изменить: `strata-navigation/api/*` — порождённые

Блок 8 — хост:
- Создать: `M/screen/DialogPresentation.kt` — диалог
- Создать: `M/host/LocalNavigator.kt`, `M/host/LocalResultReceiver.kt` — `Navigator` и приём результата записи в композиции
- Создать: `M/host/StrataTransitions.kt` — переходы хоста
- Создать: `M/host/CreateSceneStrategy.kt` — порядок стратегий показа; вход: `createSceneStrategy(strategies)`
- Создать: `M/host/HostEntryFactory.kt` — запись дерева → `NavEntry`; вход: `createNavEntry(entry)`
- Создать: `M/host/StrataNavHost.kt` — хост; вход: `StrataNavHost(holder, modifier, sceneStrategies, transitions)`
- Создать: `DT/host/StrataNavHostSpec.kt`, `StrataNavHostSpecData.kt`, `RouteTestScreen.kt`, `PassSceneStrategy.kt`, `DT/screen/DialogPresentationSpec.kt`
- Изменить: `DT/host/HostEvents.kt` — события экрана и стратегии
- Изменить: `strata-navigation/api/*` — порождённые

Блок 9 — тестовый артефакт и README:
- Изменить: `settings.gradle.kts` — `include(":strata-navigation-test")`
- Создать: `strata-navigation-test/build.gradle.kts`
- Создать: `NT/RecordingNavigator.kt` — фейк `Navigator`, записывает команды
- Создать: `NT/TestNavigationHolder.kt` — `testNavigationHolder(screens, start, logger)`
- Создать: `NTT/RecordingNavigatorSpec.kt`, `NTT/RecordingNavigatorSpecData.kt`, `NTT/TestNavigationHolderSpec.kt`, `NTT/SampleRoute.kt`
- Создать: `strata-navigation-test/api/*/strata-navigation-test.api` — порождённые
- Создать: `strata-navigation/README.md` — как пользоваться

Блок 10 — демо в sample (`SD/`, `SDT/`, `SA/` — в задачах 20, 21):
- Изменить: `sample/app-desktop/build.gradle.kts`, `SD/Main.kt`
- Создать: `SD/DemoRoute.kt`, `DemoResult.kt`, `DemoScreen.kt`, `DemoScreens.kt`, `DemoApp.kt` — маршруты, результат, экраны демо
- Создать: `SDT/DemoAppSpec.kt` — путь по демо
- Изменить: `sample/app-android/build.gradle.kts`, `SA/MainActivity.kt`
- Создать: `SA/DemoRoute.kt`, `DemoResult.kt`, `DemoScreen.kt`, `DemoScreens.kt` — как на десктопе

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.
- Код блоков 1 и 8 написан по API Navigation 3 1.0 (`NavEntry(key, contentKey, metadata)`, `rememberDecoratedNavEntries(entries, entryDecorators)`, `NavDisplay(entries, …, sceneStrategy, transitionSpec, popTransitionSpec, predictivePopTransitionSpec, onBack)`, `DialogSceneStrategy.dialog(properties)`, `SceneStrategy.then`, `SceneStrategyScope<T>.calculateScene(entries)`): сигнатуры 1.2.0 сверяет компиляция блока 1. Расходится — правь вызов по фактической сигнатуре, проверку не меняй; отметь ⚠️ здесь и поправь тот же вызов в блоке 8.
- ⚠️ Nav3 1.2.0: `NavDisplay(entries, …)` принимает `sceneStrategies: List<SceneStrategy<T>>`, а не `sceneStrategy`; вызов поправлен в блоках 1 и 8 (`sceneStrategies = listOf(…)`).
- ⚠️ Задача 17, шаг 3: `StrataNavHostSpec` — 2 из 5 сценариев красные: «Esc над полноэкранной записью» (`StrataNavHostSpec.kt:89`) и «диалог закрыт по Esc» (`:123`); остальные три зелёные. Причина: `runComposeUiTest` не передаёт Esc в диспетчер «назад». Решение пользователя — другой способ Esc: тест отправляет «назад» напрямую через `HostBackInput` (`NavigationEventInput`, добавленный в диспетчер композиции); сценарии те же и зелёные.
- ⚠️ Задача 20, шаг 5: `:sample:app-desktop:check` — `koverVerify` падает, строки 96.4286% при пороге 100. Не покрыто 2 строки: `DemoRoute.kt:7` (`DemoRoute$Companion.<init>` — сгенерированный сериализатор sealed-интерфейса) и `DemoResult.kt:11` (`getId`). Тест `DemoAppSpec` не сериализует дерево и не читает `DemoResult.id`. Решение пользователя: дописать тест — `DemoAppSpec` читает `DemoResult.id` и гоняет `DemoRoute` по кругу кодирование → декодирование; порог не снижен, исключений Kover нет; `check` зелёный, покрытие 100%. Закрыто.
- Итог прототипа (блок 1): все шесть проверок `Nav3ContractSpec` зелёные, запасной путь не понадобился; в проверке «переход вперёд» выход верхней записи при снятии композиции учтён в `verifySequence` (маркер `TRANSITION_SETTLED`).

## Обзор решения
- Подход и архитектура: из груминга — дерево состояния целиком в #5, UI контейнера — #6 (`groom-5.md`, пункт 1/9). Команда → `CommandReducer` (чистый, без логгера) → `Reduction.Applied(state, warnings)` или `Reduction.Rejected(warning)` → держатель пишет предупреждения в свой `logger` (параметр создания, по умолчанию — лог платформы), присваивает дерево `MutableStateFlow.update` и возвращает `CommandResult`.
- Решения:
  - адресация — `StackAddress` (`Root` или `Tab(containerId, tab)`) определяется от записи-источника один раз в начале команды; `Sequence` применяет шаги к этому адресу — после `PopTo` источник может уйти из стека, адрес остаётся (`Sequence(PopTo(Item::class), Push(Picker))` работает);
  - источник команды проверяется «на вершине» по всему пути: запись — вершина своего стека, и каждый контейнер над ней — вершина своего; фоновая вкладка проходит, экран под диалогом корня — нет (`groom-5.md`, пункт 2/9: «экран под диалогом — `NotExecuted`»);
  - `OnParent(c)` — `c` на стеке, где лежит контейнер текущего адреса; `OnRoot(c)` — на корне; `SelectTab(tab)` — у контейнера на вершине текущего адреса (панель контейнера — своя запись, вкладка — `OnParent(SelectTab)`); повторный выбор активной вкладки снимает её стек до корня;
  - «назад» — от самого глубокого стека активного пути вверх: стек больше одной записи — `Pop`; корень нестартовой вкладки — стартовая вкладка; иначе уровнем выше; на корне — `NotExecuted`;
  - решатели зависят от `Screens` напрямую (класс, в тестах — мок `mockk`), отдельного интерфейса каталога нет — один источник правды о маршруте;
  - тип результата — `screen<Picker>(result = ResultType.of<PickerResult>())` — **изменено при плане** (груминг: `result = PickerResult::class`): из `KClass` без рефлексии сериализатор не получить, `ResultType.of<T>()` берёт его `serializer<T>()` (KT-CLASS-12);
  - вид показа — `FullScreenPresentation`, `DialogPresentation(...)` — **изменено при плане** (груминг: `Presentation.Dialog`): `Presentation` — открытый интерфейс, вложенные классы разрешены только у `sealed` (KT-CLASS-9);
  - «назад» — встроенный обработчик `NavDisplay` (`onBack = { holder.back() }`, predictive back через navigationevent) — **изменено при плане** (груминг: `BackHandler` CMP в `StrataNavHost`): `NavDisplay` уже регистрирует обработчик «назад», второй конфликтовал бы; обработчик включён, когда в списке хоста больше одной записи, на корне «назад» уходит системе;
  - `StrataTransitions.default` — **изменено при плане** (груминг: `.Default`): свойство объекта — `camelCase` (KT-NAME-6);
  - фейк `RecordingNavigator(resultFunction = …)` — **изменено при плане** (груминг: `result = …`): параметр функционального типа — суффикс `Function` (KT-NAME-11);
  - ключ записи Nav3 — `Route`, `contentKey` — id записи: равные `Item(7)` — разные записи со своими ViewModel (`groom-1.md`, ViewModel в бэкстеке);
  - дерево сохраняется строкой JSON в `SavedStateHandle` служебной ViewModel; запись — сбор `holder.state` в `viewModelScope` (последнее значение `StateFlow` всегда пишется последним);
  - сохранённое дерево, которое не читается (маршрута нет в `Screens` после обновления, повреждённая строка), не роняет создание держателя: `createNavigationHolder` пишет предупреждение в `logger` и начинает со стартового экрана (правка по ревью PR #48, В1);
  - `ScreenFactory.tabs` — заготовка под контейнер (#6): `internal open`, в #5 всегда `null`, переопределяется регистрацией контейнера; ветка контейнера (`Screens.findTabs`, `EntryFactory`, `TabReducer`, `BackReducer`) в #5 достижима только из тестов (правка по ревью PR #48, СМ2);
  - Compose в модуле — плагины в `strata-navigation/build.gradle.kts` (`kotlin-compose`, `compose-multiplatform`), `StrataLibraryPlugin` не меняется — Compose нужен одному модулю из двух; **изменено правкой по ревью PR #48 (П4, PR 11)**: Compose и serialization — отдельные плагины-фичи `strata.compose`, `strata.serialization`, подключаются модулем по необходимости; `strata.library` по-прежнему без Compose и serialization;
  - общая сборка в convention-плагинах (правка по ревью PR #48, П4, PR 11): повторы из `build.gradle.kts` модулей уходят в `build-logic/convention`; разбивка — по ответственности плагина:
    - `strata.library` (общее для всех библиотек): конфиг detekt проекта (`detekt-project.yml`) и `mockk` в `commonTest` — как уже там `kotestkit`; `strata-core`, `strata-core-test`, `strata-navigation`, `strata-navigation-test` используют `mockk` во всех четырёх;
    - `strata.compose` и `strata.serialization` — отдельные плагины-фичи, а не расширение `strata.library`: `strata-core` не использует Compose, общий плагин втянул бы Compose во все библиотеки (независимость частей); модуль подключает нужные одной строкой `alias(libs.plugins.strata.compose)`;
    - `strata.sample.desktop`: конфиг detekt, `useJUnitPlatform`, `kotestkit` в `testImplementation` — плагин уже ведёт тесты и порог покрытия приложения; `strata.sample.android` — без тестов и без detekt (нет плагина стандарта), не меняется;
    - остаётся в модуле то, что зависит от модуля: зависимости `implementation`/`api`, `compose.desktop`, `kover` с исключениями, порог `standards { coverageMinBound }`;
  - спека прототипа `Nav3ContractSpec` проверяет поведение Navigation 3, файла кода у неё нет — отклонение от KT-TEST-1 с причиной: это контракт, на который опирается хост, и сигнал при обновлении Nav3; проверка 11 (`sealed`-результат) — в `ScreensSpec`, у кода, который на неё опирается;
  - демо в двух sample повторяет один код (маршруты, экраны) — общего модуля примеров нет, каталог примеров — задача #11;
  - id новой записи — параметр `idSupplier: () -> String` у `EntryFactory` и `createNavigationHolder` (по умолчанию `UuidSupplier()` — класс-обёртка над `Uuid.random()`, стабилен с Kotlin 2.4 — сверено по исходникам stdlib 2.5): отдельный интерфейс ради одной лямбды не нужен (ревью плана, П1); системные вызовы (`Uuid.random()`, `Log.w`, `System.err`) — только за своими обёртками, обёртка тестируется один раз, остальной код и тесты берут её мок (правка по ревью PR #43);
  - лог — параметр держателя `logger: StrataNavigationLogger` (у `createNavigationHolder`, `navigationHolder`, `rememberNavigationHolder`, `testNavigationHolder`), по умолчанию лог платформы; глобального `StrataNavigation.logger` нет — изменяемое глобальное состояние и `@Volatile` не нужны (правка по ревью PR #43);
  - имена `@Composable` с заглавной — исключение `FunctionNaming.ignoreAnnotated: ['Composable']` в `detekt-project.yml`, а не подавления в коде (решение пользователя 2026-12-13);
  - приведение `route as R` в `ScreenFactory.RouteContent` — `@Suppress("UNCHECKED_CAST")` на выражении с комментарием (KT-DOC-7: согласуется утверждением плана): фабрика выбрана реестром по `routeClass`, другого способа вызвать `Content(route: R)` у `ScreenFactory<*>` в common нет.
- Как вписывается в систему: модуль без зависимости на `strata-core`; `strata-screen` (#4) берёт `LocalNavigator`, `LocalResultReceiver`; `strata-navigation-test` нужен `strata-screen-test`.
- Обратная совместимость: не нужна — модуль новый.
- Запасной: проверки прототипа — по `groom-5.md`, пункт 6/9: 2) ViewModel очищается до конца анимации выхода — свой декоратор по id; 3) `createSavedStateHandle` в записи не работает — свой `SavedStateRegistryOwner` на запись; 5) равные ключи делят ViewModel — возврат в груминг; 6) `B` входит после выхода `A` — вопрос в #4; 8) `rememberSaveable` записи не сохраняется — свой `SaveableStateHolder` по id; 10) экран под диалогом выходит из композиции — своя стратегия оверлеев. Проверка 11 (`subclassesOfSealed`) закрыта при плане по исходникам kotlinx.serialization 1.13. Переходим, если проверка прототипа красная.
- Отклонено:
  - `BackHandler` CMP поверх `NavDisplay` — два обработчика «назад»;
  - отдельный интерфейс каталога маршрутов между решателями и `Screens` — второй тип и адаптер ради моков, `Screens` мокается `mockk`;
  - ключ записи Nav3 — сама `StackEntry`: результат в записи меняет ключ — Nav3 видит новую запись и анимирует переход;
  - сохранение через `setSavedStateProvider` — `SavedState` на Android — `Bundle`, в host-тестах не создать (`isReturnDefaultValues = false`).

## Технические детали
- Структуры данных: `NavigationState(root: List<StackEntry>)`, `StackEntry(id, route, container: EntryContainer? = null, result: NavigationResult? = null)`, `EntryContainer(tabs: List<TabStack>, activeTab: Route)`, `TabStack(tab: Route, entries: List<StackEntry>)`. Верх стека — последняя запись. Все `@Serializable`, поля с `@SerialName`; `Route` и `NavigationResult` — интерфейсы, сериализуются полиморфно по `SerializersModule` из `Screens`.
- Формат сохранения: JSON по умолчанию (`Json { serializersModule = … }`), дискриминатор — `type`: `{"root":[{"id":"home","route":{"type":"home"}}]}`. Ключ в `SavedStateHandle` — `io.github.nakulov.strata.navigation.state`.
- Поток обработки: `Navigator.execute(cmd)` записи `id` → `NavigationHolder.update { CommandReducer.reduceFrom(state, id, cmd) }` → `findLocation(id)` (нет — `Rejected`, не на вершине — `Rejected`) → `reduceAt(StackTarget(state, address), cmd)` → `Applied`/`Rejected` → `MutableStateFlow.update` (гонка — повтор с новым деревом) → лог → `CommandResult`.
- Предупреждения (`logger.warn` держателя) и `NotExecuted`: источник ушёл из дерева; источник не на вершине; `Pop` в стеке из одной записи; `PopTo` без цели; `PopTo(isInclusive)` снял бы весь стек; «назад» на корне. Только предупреждение: новый результат заменил незабранный; `PopTo` с результатом к цели, которая уже на вершине, — снимать нечего, результат не доставлен. Исключение: `OnParent` в корне; `Push` незарегистрированного экрана; `Pop` с необъявленным результатом; повтор маршрута в `Screens`; `SelectTab` не у контейнера или неизвестная вкладка.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: сборка модуля и прототип Navigation 3
  - [x] Задача 1: модуль `strata-navigation` в сборке
  - [x] Задача 2: прототип — контракт Navigation 3 на десктопе
  - [x] Приёмка
- PR 2: модель дерева навигации
  - [x] Задача 3: маршрут, результат и дерево
  - [x] Приёмка
- PR 3: регистрация экранов
  - [x] Задача 4: реестр `Screens` и сборщик `screen<R>`
  - [x] Приёмка
- PR 4: команды своего стека
  - [x] Задача 5: команды и новая запись
  - [x] Задача 6: `Push`, `Replace`, `NewStack`
  - [x] Задача 7: `Pop`, `PopTo` и результат
  - [x] Приёмка
- PR 5: команды по дереву и «назад»
  - [x] Задача 8: `SelectTab`
  - [x] Задача 9: источник, адресация и `Sequence`
  - [x] Задача 10: «назад» по активному пути
  - [x] Задача 11: сериализация дерева
  - [x] Приёмка
- PR 6: держатель дерева
  - [x] Задача 12: лог модуля
  - [x] Задача 13: `NavigationHolder`, `Navigator`, приём результата
  - [x] Приёмка
- PR 7: держатель у владельца
  - [x] Задача 14: служебная ViewModel
  - [x] Задача 15: `navigationHolder`, `rememberNavigationHolder`, держатель для тестов
  - [x] Приёмка
- PR 8: хост навигации
  - [x] Задача 16: диалог
  - [x] Задача 17: `StrataNavHost`
  - [x] Приёмка
- PR 9: тестовый артефакт и README
  - [x] Задача 18: `strata-navigation-test`
  - [x] Задача 19: README модуля
  - [x] Приёмка
- PR 10: демо навигации в sample
  - [x] Задача 20: демо на десктопе
  - [x] Задача 21: демо на Android
  - [x] Приёмка
- PR 11: общая сборка библиотек и sample в convention-плагинах
  - [ ] Задача 22: плагины `strata.compose` и `strata.serialization`, общее — в `strata.library` и `strata.sample.desktop`
  - [ ] Задача 23: модули и sample берут общее из плагинов
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- ручная проверка sample на Android-устройстве и десктопе — раздел «После завершения»;
- «касается» #6: обработчик «назад» `NavDisplay` включён по размеру плоского списка — у контейнера на корне с нестартовой вкладкой список из одной записи, «назад» уйдёт системе мимо `back()`; ViewModel фоновой вкладки очищает декоратор Nav3, когда вкладка уходит из списка, — #6 решает своим декоратором или списком.

## PR 1: сборка модуля и прототип Navigation 3
**Объём:** `settings.gradle.kts`, `gradle/libs.versions.toml`, `build.gradle.kts`, `detekt-project.yml`, `strata-navigation/build.gradle.kts`, прототип в `DT/host/` (7 файлов), `.api` (2); ≈ 14 файлов

### Задача 1: модуль `strata-navigation` в сборке
- Изменить: `detekt-project.yml` — имена `@Composable` с заглавной (решение пользователя 2026-12-13)
- Изменить: `gradle/libs.versions.toml` — версии, библиотеки, плагин
- Изменить: `build.gradle.kts:10` — плагин serialization на classpath корня
- Изменить: `settings.gradle.kts:66` — модуль
- Создать: `strata-navigation/build.gradle.kts`
- Создать: `strata-navigation/api/desktop/strata-navigation.api`, `strata-navigation/api/android/strata-navigation.api` — порождённые

Тест: не применим — без логики; проверка — сборка и `check` модуля.

- [x] 1. `detekt-project.yml` — в конец файла:
  ```yaml
  naming:
    FunctionNaming: # KT-NAME-1; функции @Composable — с заглавной по соглашению Compose (StrataNavHost, ContractScreen)
      ignoreAnnotated: ['Composable']
  ```
  `TopLevelPropertyNaming` не меняется: его шаблон по умолчанию `[A-Za-z][_A-Za-z0-9]*` принимает `LocalNavigator`, стандарт правило не переопределяет (`gradle-plugin/conventions/src/main/resources/standards/detekt.yml` плагина).
- [x] 2. `gradle/libs.versions.toml` — в `[versions]` после `mockk = "1.14.13"`:
  ```toml
  navigation3 = "1.2.0"
  jetbrains-lifecycle = "2.11.0"
  jetbrains-savedstate = "1.4.0"
  ```
  в `[libraries]` в группу `# Strata` после `kotlinx-serialization-core`:
  ```toml
  kotlinx-serialization-json = { module = "org.jetbrains.kotlinx:kotlinx-serialization-json", version.ref = "kotlinx-serialization" }
  compose-runtime = { module = "org.jetbrains.compose.runtime:runtime", version.ref = "compose-multiplatform" }
  compose-ui = { module = "org.jetbrains.compose.ui:ui", version.ref = "compose-multiplatform" }
  compose-animation = { module = "org.jetbrains.compose.animation:animation", version.ref = "compose-multiplatform" }
  navigation3-ui = { module = "org.jetbrains.androidx.navigation3:navigation3-ui", version.ref = "navigation3" }
  lifecycle-viewmodel-compose = { module = "org.jetbrains.androidx.lifecycle:lifecycle-viewmodel-compose", version.ref = "jetbrains-lifecycle" }
  lifecycle-viewmodel-savedstate = { module = "org.jetbrains.androidx.lifecycle:lifecycle-viewmodel-savedstate", version.ref = "jetbrains-lifecycle" }
  lifecycle-viewmodel-navigation3 = { module = "org.jetbrains.androidx.lifecycle:lifecycle-viewmodel-navigation3", version.ref = "jetbrains-lifecycle" }
  savedstate = { module = "org.jetbrains.androidx.savedstate:savedstate", version.ref = "jetbrains-savedstate" }
  ```
  в группу `# Tests` после `mockk`:
  ```toml
  compose-ui-test = { module = "org.jetbrains.compose.ui:ui-test", version.ref = "compose-multiplatform" }
  ```
  в `[plugins]` после `kotlin-compose`:
  ```toml
  kotlin-serialization = { id = "org.jetbrains.kotlin.plugin.serialization", version.ref = "kotlin" }
  ```
- [x] 3. `build.gradle.kts` — после `alias(libs.plugins.kotlin.compose) apply false`:
  ```kotlin
      alias(libs.plugins.kotlin.serialization) apply false
  ```
- [x] 4. `settings.gradle.kts` — после `include(":strata-core-test")`:
  ```kotlin
  include(":strata-navigation")
  ```
- [x] 5. `strata-navigation/build.gradle.kts`:
  ```kotlin
  plugins {
      alias(libs.plugins.strata.library)
      alias(libs.plugins.kotlin.compose)
      alias(libs.plugins.compose.multiplatform)
      alias(libs.plugins.kotlin.serialization)
  }

  kotlin {
      sourceSets {
          commonMain.dependencies {
              api(libs.kotlinx.coroutines.core)
              api(libs.kotlinx.serialization.core)
              api(libs.compose.runtime)
              api(libs.compose.ui)
              api(libs.compose.animation)
              api(libs.navigation3.ui)
              api(libs.lifecycle.viewmodel.compose)
              implementation(libs.kotlinx.serialization.json)
              implementation(libs.lifecycle.viewmodel.savedstate)
              implementation(libs.lifecycle.viewmodel.navigation3)
              implementation(libs.savedstate)
          }
          commonTest.dependencies {
              implementation(libs.mockk)
          }
          // UI-тесты Compose — только на десктопе: Android host-тестам нужен Robolectric.
          getByName(/* name = */ "desktopTest").dependencies {
              implementation(libs.compose.ui.test)
              implementation(libs.kotlinx.coroutines.test)
              implementation(compose.desktop.currentOs)
          }
      }
  }

  // Тестовые source set'ы KMP (`commonTest`, `desktopTest`) не попадают под маску `**/test/**` стандарта.
  detekt {
      config.from(rootProject.file("detekt-project.yml"))
  }

  // Порог — замер (KT-TEST-7): поднимается каждым блоком, не снижается; в блоке 1 кода модуля нет.
  standards {
      coverageMinBound = 0
  }
  ```
- [x] 6. Запустить `./gradlew :strata-navigation:updateLegacyAbi` — `BUILD SUCCESSFUL`, появились `strata-navigation/api/desktop/strata-navigation.api` и `api/android/strata-navigation.api`
- [x] 7. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`; падение `Could not resolve org.jetbrains.androidx.navigation3:navigation3-ui:1.2.0` — проверка 1 прототипа красная: стоп, возврат в груминг
- [x] 8. Коммит

### Задача 2: прототип — контракт Navigation 3 на десктопе
Проверки 2, 3, 5, 6, 8, 9, 10 из `groom-5.md`, пункт 6/9 и 7/9; хост прототипа собран как будущий `StrataNavHost`: ключ записи — имя (как `Route`), `contentKey` — id.
- Создать: `DT/host/ContractKey.kt`, `ContractEvents.kt`, `ContractViewModel.kt`, `ContractScreen.kt`, `ContractHost.kt` — обвязка
- Создать: `DT/host/Nav3ContractSpec.kt`, `Nav3ContractSpecData.kt` — проверки

- [x] 1. Тест: `DT/host/Nav3ContractSpecData.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.navigation3.scene.DialogSceneStrategy

  const val FIRST_NAME = "Первый"
  const val SECOND_NAME = "Второй"
  const val ITEM_NAME = "Элемент"
  const val DIALOG_NAME = "Диалог"
  const val FIRST_ITEM_ID = "item-1"
  const val SECOND_ITEM_ID = "item-2"
  const val FIRST_DIALOG_ID = "dialog-1"
  const val SECOND_DIALOG_ID = "dialog-2"
  const val ANIMATION_STARTED = "анимация выхода идёт"
  const val TRANSITION_SETTLED = "переход завершён"
  const val FIRST_INITIAL = "Первый:0"
  const val FIRST_COUNTED = "Первый:1"
  const val DIALOG_INITIAL = "Диалог:0"

  fun makeFirstKey(): ContractKey {
      return ContractKey(id = "first", name = FIRST_NAME)
  }

  fun makeSecondKey(): ContractKey {
      return ContractKey(id = "second", name = SECOND_NAME)
  }

  fun makeItemKey(id: String): ContractKey {
      return ContractKey(id = id, name = ITEM_NAME)
  }

  fun makeDialogKey(id: String): ContractKey {
      return ContractKey(
          id = id,
          name = DIALOG_NAME,
          metadata = DialogSceneStrategy.dialog(),
      )
  }
  ```
  `DT/host/Nav3ContractSpec.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.runtime.mutableStateListOf
  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.assertCountEquals
  import androidx.compose.ui.test.onAllNodesWithText
  import androidx.compose.ui.test.onNodeWithText
  import androidx.compose.ui.test.performClick
  import androidx.compose.ui.test.runComposeUiTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.excludeRecords
  import io.mockk.mockk
  import io.mockk.verifySequence

  // Контракт Navigation 3, на который опирается StrataNavHost: файла кода у спеки нет — она ловит смену поведения
  // библиотеки при обновлении (отклонение от KT-TEST-1, план #5).
  @OptIn(ExperimentalTestApi::class)
  class Nav3ContractSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // Compose сравнивает параметр `events` через equals, мок записывает этот вызов — его исключаем в каждой проверке.
      val events = mockk<ContractEvents>(relaxUnitFun = true)

      given(name = "ViewModel снятой записи очищается после анимации выхода") {
          excludeRecords {
              events.equals(any())
              events.onCreated(any())
              events.onEntered(any())
              events.onExited(any())
          }
          `when` {
              runComposeUiTest {
                  val backStack = mutableStateListOf(makeFirstKey(), makeSecondKey())
                  setContent { ContractHost(backStack, events) }
                  mainClock.autoAdvance = false
                  backStack.removeLast()
                  mainClock.advanceTimeByFrame()
                  events.onMarker(ANIMATION_STARTED)
                  mainClock.autoAdvance = true
                  waitForIdle()
              }
              then {
                  verifySequence {
                      events.onMarker(ANIMATION_STARTED)
                      events.onCleared(SECOND_NAME)
                  }
              }
          }
      }
      given(name = "две записи с равным ключом и разным contentKey") {
          excludeRecords {
              events.equals(any())
              events.onEntered(any())
              events.onExited(any())
              events.onCleared(any())
          }
          `when` {
              runComposeUiTest {
                  val backStack = mutableStateListOf(makeItemKey(id = FIRST_ITEM_ID))
                  setContent { ContractHost(backStack, events) }
                  backStack.add(makeItemKey(id = SECOND_ITEM_ID))
                  waitForIdle()
              }
              then {
                  verifySequence {
                      events.onCreated(ITEM_NAME)
                      events.onCreated(ITEM_NAME)
                  }
              }
          }
      }
      given(name = "переход вперёд: новая запись входит до выхода старой") {
          excludeRecords {
              events.equals(any())
              events.onCreated(any())
              events.onCleared(any())
          }
          `when` {
              runComposeUiTest {
                  val backStack = mutableStateListOf(makeFirstKey())
                  setContent { ContractHost(backStack, events) }
                  backStack.add(makeSecondKey())
                  waitForIdle()
                  events.onMarker(TRANSITION_SETTLED)
              }
              then {
                  verifySequence {
                      events.onEntered(FIRST_NAME)
                      events.onEntered(SECOND_NAME)
                      events.onExited(FIRST_NAME)
                      events.onMarker(TRANSITION_SETTLED)
                      // Снятие композиции в конце runComposeUiTest выводит верхнюю запись.
                      events.onExited(SECOND_NAME)
                  }
              }
          }
      }
      given(name = "rememberSaveable записи под верхней") {
          `when` {
              runComposeUiTest {
                  val backStack = mutableStateListOf(makeFirstKey())
                  setContent { ContractHost(backStack, events) }
                  onNodeWithText(FIRST_INITIAL).performClick()
                  backStack.add(makeSecondKey())
                  waitForIdle()
                  backStack.removeLast()
                  waitForIdle()
                  then {
                      onNodeWithText(FIRST_COUNTED).assertExists()
                  }
              }
          }
      }
      given(name = "диалог поверх диалога над экраном") {
          `when` {
              runComposeUiTest {
                  val backStack = mutableStateListOf(
                      makeFirstKey(),
                      makeDialogKey(id = FIRST_DIALOG_ID),
                      makeDialogKey(id = SECOND_DIALOG_ID),
                  )
                  setContent { ContractHost(backStack, events) }
                  waitForIdle()
                  then {
                      onNodeWithText(FIRST_INITIAL).assertExists()
                      onAllNodesWithText(DIALOG_INITIAL).assertCountEquals(expectedSize = 2)
                  }
              }
          }
      }
      given(name = "диалог снят со стека") {
          `when` {
              runComposeUiTest {
                  val backStack = mutableStateListOf(makeFirstKey(), makeDialogKey(id = FIRST_DIALOG_ID))
                  setContent { ContractHost(backStack, events) }
                  backStack.removeLast()
                  waitForIdle()
                  then {
                      onNodeWithText(DIALOG_INITIAL).assertDoesNotExist()
                  }
              }
          }
      }
  })
  ```
- [x] 2. Минимальный код обвязки: `DT/host/ContractKey.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  data class ContractKey(
      val id: String,
      val name: String,
      val metadata: Map<String, Any> = emptyMap(),
  )
  ```
  `DT/host/ContractEvents.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  interface ContractEvents {

      fun onCreated(name: String)

      fun onCleared(name: String)

      fun onEntered(name: String)

      fun onExited(name: String)

      fun onMarker(marker: String)

      fun onBack()
  }
  ```
  `DT/host/ContractViewModel.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.lifecycle.SavedStateHandle
  import androidx.lifecycle.ViewModel

  // handle — проверка 3 прототипа: createSavedStateHandle работает в ViewModel записи на десктопе.
  class ContractViewModel(
      private val name: String,
      private val events: ContractEvents,
      val handle: SavedStateHandle,
  ) : ViewModel() {

      init {
          events.onCreated(name)
      }

      override fun onCleared() {
          events.onCleared(name)
      }
  }
  ```
  `DT/host/ContractScreen.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.DisposableEffect
  import androidx.compose.runtime.getValue
  import androidx.compose.runtime.mutableIntStateOf
  import androidx.compose.runtime.saveable.rememberSaveable
  import androidx.compose.runtime.setValue
  import androidx.compose.ui.Modifier
  import androidx.lifecycle.createSavedStateHandle
  import androidx.lifecycle.viewmodel.compose.viewModel

  // Исключение KT-TEST-6: экран прототипа записывает вход, выход и создание ViewModel — по ним проверяется контракт
  // Navigation 3; счётчик rememberSaveable показывает, сохранилось ли состояние записи.
  @Composable
  fun ContractScreen(key: ContractKey, events: ContractEvents) {
      viewModel {
          ContractViewModel(
              key.name,
              events,
              createSavedStateHandle(),
          )
      }
      var counter by rememberSaveable { mutableIntStateOf(value = 0) }
      DisposableEffect(key.id) {
          events.onEntered(key.name)
          onDispose { events.onExited(key.name) }
      }
      BasicText(
          text = "${key.name}:$counter",
          modifier = Modifier.clickable { counter += 1 },
      )
  }
  ```
  `DT/host/ContractHost.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.runtime.Composable
  import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
  import androidx.navigation3.runtime.NavEntry
  import androidx.navigation3.runtime.rememberDecoratedNavEntries
  import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
  import androidx.navigation3.scene.DialogSceneStrategy
  import androidx.navigation3.ui.NavDisplay

  // Исключение KT-TEST-6: хост прототипа собирает Navigation 3 так же, как StrataNavHost, — ключ записи — имя,
  // contentKey — id; без этой обвязки поведение библиотеки не проверить.
  @Composable
  fun ContractHost(backStack: List<ContractKey>, events: ContractEvents) {
      val entries = rememberDecoratedNavEntries(
          entries = backStack.map { key ->
              NavEntry(
                  key = key.name,
                  contentKey = key.id,
                  metadata = key.metadata,
              ) { _ -> ContractScreen(key, events) }
          },
          entryDecorators = listOf(
              rememberSaveableStateHolderNavEntryDecorator(),
              rememberViewModelStoreNavEntryDecorator(),
          ),
      )
      NavDisplay(
          entries,
          sceneStrategies = listOf(DialogSceneStrategy()),
          onBack = { events.onBack() },
      )
  }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*Nav3ContractSpec*'` — `BUILD SUCCESSFUL`. Компиляция не сходится с API Nav3 1.2.0 — правь вызов по фактической сигнатуре (раздел «Прогресс»). Красная проверка — по «Запасной» в «Обзоре решения»: у проверок 5 и 9 запасного пути нет — стоп, возврат в груминг; у остальных — ⚠️ в «Прогресс», план блока 8 обновляется до продолжения, с согласия пользователя
- [x] 4. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и обвязка вместе

### Приёмка
- [x] Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — модуль собирается на Android и десктопе, контракт Nav3 зелёный — проверено
- [x] Крайние случаи обработаны: равные ключи, диалог поверх диалога, анимация выхода
- [x] Итог прототипа — строкой в «Прогресс»: какие проверки зелёные, какие ушли в запасной путь

## PR 2: модель дерева навигации
**Объём:** `M/Route.kt`, `M/NavigationResult.kt`, `M/tree/` (7), `T/TestRoute.kt`, `T/tree/` (2), `.api` (2); ≈ 14 файлов

### Задача 3: маршрут, результат и дерево
- Создать: `M/Route.kt`, `M/NavigationResult.kt`
- Создать: `M/tree/StackEntry.kt`, `EntryContainer.kt`, `TabStack.kt`, `NavigationState.kt`, `StackAddress.kt`, `EntryLocation.kt`, `StackTarget.kt`
- Создать: `T/TestRoute.kt`, `T/tree/NavigationStateSpec.kt`, `NavigationStateSpecData.kt`

- [x] 1. Тест: `T/TestRoute.kt`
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
      data object Picker : TestRoute

      @Serializable
      @SerialName("tabs")
      data object Tabs : TestRoute

      @Serializable
      @SerialName("feed")
      data object Feed : TestRoute

      @Serializable
      @SerialName("profile")
      data object Profile : TestRoute
  }
  ```
  `T/tree/NavigationStateSpecData.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.tree

  import io.github.nakulov.strata.navigation.TestRoute

  const val HOME_ID = "home"
  const val TABS_ID = "tabs"
  const val FEED_ID = "feed"
  const val ITEM_ID = "item"
  const val PROFILE_ID = "profile"
  const val MISSING_ID = "missing"
  const val ITEM_KEY = 7L
  const val EMPTY_ROOT_MESSAGE = "Корневой стек пуст: в дереве всегда есть экран"

  fun makeHomeEntry(): StackEntry {
      return StackEntry(id = HOME_ID, route = TestRoute.Home)
  }

  fun makeFeedEntry(): StackEntry {
      return StackEntry(id = FEED_ID, route = TestRoute.Feed)
  }

  fun makeItemEntry(): StackEntry {
      return StackEntry(id = ITEM_ID, route = TestRoute.Item(id = ITEM_KEY))
  }

  fun makeProfileEntry(): StackEntry {
      return StackEntry(id = PROFILE_ID, route = TestRoute.Profile)
  }

  fun makeTabsEntry(feedEntries: List<StackEntry>): StackEntry {
      return StackEntry(
          id = TABS_ID,
          route = TestRoute.Tabs,
          container = EntryContainer(
              tabs = listOf(
                  TabStack(tab = TestRoute.Feed, entries = feedEntries),
                  TabStack(tab = TestRoute.Profile, entries = listOf(makeProfileEntry())),
              ),
              activeTab = TestRoute.Feed,
          ),
      )
  }

  fun makeTreeState(): NavigationState {
      return NavigationState(root = listOf(makeHomeEntry(), makeTabsEntry(listOf(makeFeedEntry(), makeItemEntry()))))
  }

  fun makeFeedRootState(): NavigationState {
      return NavigationState(root = listOf(makeHomeEntry(), makeTabsEntry(listOf(makeFeedEntry()))))
  }

  fun makeHomeOnlyState(): NavigationState {
      return NavigationState(root = listOf(makeHomeEntry()))
  }

  internal fun makeFeedAddress(): StackAddress {
      return StackAddress.Tab(containerId = TABS_ID, tab = TestRoute.Feed)
  }

  internal fun makeProfileAddress(): StackAddress {
      return StackAddress.Tab(containerId = TABS_ID, tab = TestRoute.Profile)
  }

  internal fun makeRootLocation(isTopmost: Boolean): EntryLocation {
      return EntryLocation(address = StackAddress.Root, isTopmost = isTopmost)
  }

  internal fun makeFeedLocation(isTopmost: Boolean): EntryLocation {
      return EntryLocation(address = makeFeedAddress(), isTopmost = isTopmost)
  }

  internal fun makeProfileLocation(): EntryLocation {
      return EntryLocation(address = makeProfileAddress(), isTopmost = true)
  }

  internal fun makeFeedTarget(): StackTarget {
      return StackTarget(state = makeTreeState(), address = makeFeedAddress())
  }
  ```
  `T/tree/NavigationStateSpec.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.tree

  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.shouldThrowExactlyTest
  import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.strata.navigation.TestRoute
  import io.kotest.core.spec.style.BehaviorSpec

  class NavigationStateSpec : BehaviorSpec({
      val state = makeTreeState()

      withGivens(
          nameFn = { case -> "запись: ${case.arg1}" },
          case(arg1 = ITEM_ID, arg2 = makeItemEntry()),
          case(arg1 = MISSING_ID, arg2 = null),
      ) { entryId, expected ->
          shouldReturnTest(expected) {
              state.findEntry(entryId)
          }
      }
      withGivens(
          nameFn = { case -> "место записи: ${case.arg1}" },
          case(arg1 = HOME_ID, arg2 = makeRootLocation(isTopmost = false)),
          case(arg1 = TABS_ID, arg2 = makeRootLocation(isTopmost = true)),
          case(arg1 = FEED_ID, arg2 = makeFeedLocation(isTopmost = false)),
          case(arg1 = ITEM_ID, arg2 = makeFeedLocation(isTopmost = true)),
          case(arg1 = PROFILE_ID, arg2 = makeProfileLocation()),
          case(arg1 = MISSING_ID, arg2 = null),
      ) { entryId, expected ->
          shouldReturnTest(expected) {
              state.findLocation(entryId)
          }
      }
      withGivens(
          nameFn = { case -> "уровень выше: ${case.arg1}" },
          case(arg1 = StackAddress.Root, arg2 = null),
          case(arg1 = makeFeedAddress(), arg2 = StackAddress.Root),
      ) { address, expected ->
          shouldReturnTest(expected) {
              state.findParentAddress(address)
          }
      }
      shouldReturnTest(expected = listOf(makeProfileEntry())) {
          state.getStack(makeProfileAddress())
      }
      shouldReturnTest(expected = makeFeedRootState()) {
          state.withStack(makeFeedAddress(), listOf(makeFeedEntry()))
      }
      shouldReturnTest(expected = makeHomeOnlyState()) {
          state.withStack(StackAddress.Root, listOf(makeHomeEntry()))
      }
      shouldReturnTest(expected = listOf(StackAddress.Root, makeFeedAddress())) {
          state.findActivePath()
      }
      shouldReturnTest(expected = listOf(makeHomeEntry(), makeFeedEntry(), makeItemEntry())) {
          state.getVisibleEntries()
      }
      shouldReturnTest(expected = listOf(makeFeedEntry(), makeItemEntry())) {
          makeFeedTarget().entries
      }
      shouldReturnTest(expected = makeFeedRootState()) {
          makeFeedTarget().withEntries(listOf(makeFeedEntry()))
      }
      shouldThrowWithMessageTest<IllegalArgumentException>(message = EMPTY_ROOT_MESSAGE) {
          NavigationState(root = emptyList())
      }
      shouldThrowExactlyTest<IllegalStateException> {
          state.getStack(StackAddress.Tab(containerId = MISSING_ID, tab = TestRoute.Feed))
      }
      shouldThrowExactlyTest<IllegalArgumentException> {
          state.getStack(StackAddress.Tab(containerId = TABS_ID, tab = TestRoute.Home))
      }
  })
  ```
- [x] 2. Минимальный код: `M/Route.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation

  /**
   * Маршрут экрана: аргументы экрана — поля маршрута. Класс маршрута — `@Serializable`, в полях — только ключи
   * контента (id), не большие объекты: дерево навигации сохраняется на случай убийства процесса.
   */
  public interface Route
  ```
  `M/NavigationResult.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation

  /**
   * Результат экрана для экрана под ним — `Pop(result = …)`. Класс результата — `@Serializable`, его тип
   * объявляется при регистрации экрана: `screen<R>(result = ResultType.of<T>())`.
   */
  public interface NavigationResult
  ```
  `M/tree/StackEntry.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.tree

  import io.github.nakulov.strata.navigation.NavigationResult
  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  /**
   * Запись стека: [id] — ключ её ViewModel и сохранённого состояния, [route] — экран с аргументами; у записи-контейнера
   * — [container] со стеками вкладок; [result] — результат экрана, снятого над записью, пока экран его не забрал.
   */
  @Serializable
  public data class StackEntry(
      @SerialName("id")
      public val id: String,
      @SerialName("route")
      public val route: Route,
      @SerialName("container")
      public val container: EntryContainer? = null,
      @SerialName("result")
      public val result: NavigationResult? = null,
  )
  ```
  `M/tree/TabStack.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.tree

  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  /** Стек вкладки [tab] записи-контейнера; первая запись — корень вкладки. */
  @Serializable
  public data class TabStack(
      @SerialName("tab")
      public val tab: Route,
      @SerialName("entries")
      public val entries: List<StackEntry>,
  )
  ```
  `M/tree/EntryContainer.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.tree

  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  private const val UNKNOWN_TAB = "Вкладки нет в контейнере: "

  /** Стеки вкладок записи-контейнера: первая вкладка — стартовая, [activeTab] — показана. */
  @Serializable
  public data class EntryContainer(
      @SerialName("tabs")
      public val tabs: List<TabStack>,
      @SerialName("active_tab")
      public val activeTab: Route,
  ) {

      internal fun requireTab(tab: Route): TabStack {
          return requireNotNull(tabs.firstOrNull { stack -> stack.tab == tab }) { UNKNOWN_TAB + tab }
      }

      internal fun getActiveEntries(): List<StackEntry> {
          return requireTab(activeTab)
              .entries
      }

      internal fun withTabEntries(tab: Route, entries: List<StackEntry>): EntryContainer {
          requireTab(tab)
          return copy(
              tabs = tabs.map { stack ->
                  if (stack.tab == tab) {
                      stack.copy(entries = entries)
                  } else {
                      stack
                  }
              },
          )
      }
  }
  ```
  `M/tree/StackAddress.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.tree

  import io.github.nakulov.strata.navigation.Route

  // Адрес, а не ссылка на список: дерево неизменяемое, стек по адресу берётся из того дерева, к которому применяется
  // шаг команды.
  internal sealed interface StackAddress {

      data object Root : StackAddress

      data class Tab(
          val containerId: String,
          val tab: Route,
      ) : StackAddress
  }
  ```
  `M/tree/EntryLocation.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.tree

  // isTopmost — запись на вершине своего стека и каждый контейнер над ней — на вершине своего: фоновая вкладка
  // принимает команды, экран под диалогом — нет.
  internal data class EntryLocation(
      val address: StackAddress,
      val isTopmost: Boolean,
  )
  ```
  `M/tree/StackTarget.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.tree

  // Дерево и адрес — вместе: решатели читают и правят стек одной парой аргументов.
  internal data class StackTarget(
      val state: NavigationState,
      val address: StackAddress,
  ) {

      val entries: List<StackEntry>
          get() = state.getStack(address)

      fun withEntries(entries: List<StackEntry>): NavigationState {
          return state.withStack(address, entries)
      }
  }
  ```
  `M/tree/NavigationState.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.tree

  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  private const val EMPTY_ROOT = "Корневой стек пуст: в дереве всегда есть экран"
  private const val STACK_GONE = "Стека команды нет в дереве: контейнер снят раньше в той же Sequence"

  /**
   * Дерево навигации: корневой стек [root], у записи-контейнера — стеки вкладок. Верх стека — последняя запись.
   * Дерево меняет только держатель — командами.
   */
  @Serializable
  public data class NavigationState(
      @SerialName("root")
      public val root: List<StackEntry>,
  ) {

      init {
          require(root.isNotEmpty()) { EMPTY_ROOT }
      }

      internal fun findEntry(entryId: String): StackEntry? {
          return findEntryIn(root, entryId)
      }

      internal fun findLocation(entryId: String): EntryLocation? {
          return findLocationIn(
              entries = root,
              address = StackAddress.Root,
              isStackTopmost = true,
              entryId = entryId,
          )
      }

      internal fun findParentAddress(address: StackAddress): StackAddress? {
          return when (address) {
              is StackAddress.Root -> null

              is StackAddress.Tab -> findLocation(address.containerId)
                  ?.address
          }
      }

      internal fun getStack(address: StackAddress): List<StackEntry> {
          return when (address) {
              is StackAddress.Root -> root

              is StackAddress.Tab -> requireContainer(address.containerId)
                  .requireTab(address.tab)
                  .entries
          }
      }

      internal fun withStack(address: StackAddress, entries: List<StackEntry>): NavigationState {
          return when (address) {
              is StackAddress.Root -> copy(root = entries)

              is StackAddress.Tab -> {
                  val container = requireContainer(address.containerId)
                      .withTabEntries(address.tab, entries)
                  withEntry(address.containerId) { entry -> entry.copy(container = container) }
              }
          }
      }

      internal fun withEntry(entryId: String, transformFunction: (StackEntry) -> StackEntry): NavigationState {
          return copy(root = transformIn(root, entryId, transformFunction))
      }

      internal fun findActivePath(): List<StackAddress> {
          return listOf(StackAddress.Root) + findActiveTabs(root.last())
      }

      internal fun getVisibleEntries(): List<StackEntry> {
          return flattenVisible(root)
      }

      private fun requireContainer(entryId: String): EntryContainer {
          val container = findEntry(entryId)
              ?.container
          return checkNotNull(container) { STACK_GONE }
      }
  }

  private fun findEntryIn(entries: List<StackEntry>, entryId: String): StackEntry? {
      return entries.firstNotNullOfOrNull { entry ->
          if (entry.id == entryId) {
              entry
          } else {
              findEntryInContainer(entry.container, entryId)
          }
      }
  }

  private fun findEntryInContainer(container: EntryContainer?, entryId: String): StackEntry? {
      return container?.tabs
          ?.firstNotNullOfOrNull { tab -> findEntryIn(tab.entries, entryId) }
  }

  private fun findLocationIn(
      entries: List<StackEntry>,
      address: StackAddress,
      isStackTopmost: Boolean,
      entryId: String,
  ): EntryLocation? {
      val topId = entries.last()
          .id
      return entries.firstNotNullOfOrNull { entry ->
          val isTopmost = isStackTopmost && entry.id == topId
          if (entry.id == entryId) {
              EntryLocation(address = address, isTopmost = isTopmost)
          } else {
              findLocationInContainer(entry, isTopmost, entryId)
          }
      }
  }

  private fun findLocationInContainer(
      entry: StackEntry,
      isEntryTopmost: Boolean,
      entryId: String,
  ): EntryLocation? {
      val container = entry.container ?: return null
      val tabs = container.tabs
      return tabs.firstNotNullOfOrNull { tab ->
          findLocationIn(
              entries = tab.entries,
              address = StackAddress.Tab(containerId = entry.id, tab = tab.tab),
              isStackTopmost = isEntryTopmost,
              entryId = entryId,
          )
      }
  }

  private fun transformIn(
      entries: List<StackEntry>,
      entryId: String,
      transformFunction: (StackEntry) -> StackEntry,
  ): List<StackEntry> {
      return entries.map { entry ->
          if (entry.id == entryId) {
              transformFunction(entry)
          } else {
              val container = entry.container
                  ?.let { value ->
                      transformInContainer(
                          value,
                          entryId,
                          transformFunction,
                      )
                  }
              entry.copy(container = container)
          }
      }
  }

  private fun transformInContainer(
      container: EntryContainer,
      entryId: String,
      transformFunction: (StackEntry) -> StackEntry,
  ): EntryContainer {
      val tabs = container.tabs
      return container.copy(
          tabs = tabs.map { tab ->
              tab.copy(
                  entries = transformIn(
                      tab.entries,
                      entryId,
                      transformFunction,
                  ),
              )
          },
      )
  }

  private fun findActiveTabs(top: StackEntry): List<StackAddress> {
      val container = top.container ?: return emptyList()
      val tab = StackAddress.Tab(containerId = top.id, tab = container.activeTab)
      val activeEntries = container.getActiveEntries()
      return listOf(tab) + findActiveTabs(activeEntries.last())
  }

  private fun flattenVisible(entries: List<StackEntry>): List<StackEntry> {
      return entries.flatMap { entry ->
          val container = entry.container
          container?.let { value -> flattenVisible(value.getActiveEntries()) } ?: listOf(entry)
      }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*NavigationStateSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:updateLegacyAbi`, затем `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] Покрытие: отчёт `strata-navigation/build/reports/kover/html` — порог `coverageMinBound` поднят до замера с округлением вниз (KT-TEST-7)
- [x] Что даёт этот PR — дерево с вкладками: поиск записи, вершина по пути, правка стека по адресу, активный путь, плоский список — проверено
- [x] Крайние случаи обработаны: пустой корень, фоновая вкладка, исчезнувший контейнер, неизвестная вкладка

## PR 3: регистрация экранов
**Объём:** `M/screen/` (7), `T/TestResult.kt`, `T/ForeignResult.kt`, `T/screen/` (3), `.api` (2); ≈ 14 файлов

### Задача 4: реестр `Screens` и сборщик `screen<R>`
Проверка 11 прототипа (перенесена сюда — нужна там, где используется): `sealed`-результат регистрируется в полиморфизме через `subclassesOfSealed`. API сверено при плане по исходникам kotlinx.serialization 1.13 (`modules/PolymorphicModuleBuilder.kt`): `fun <T : Base> subclassesOfSealed(serializer: KSerializer<T>)`, `@ExperimentalSerializationApi`; принимает только стандартный сериализатор `sealed`-типа (`@Serializable sealed interface`), иначе `IllegalArgumentException` при регистрации. `ScreensSpec` проверяет, что лист `TestResult.Picked` найден по базе `NavigationResult`.
- Создать: `M/screen/Presentation.kt`, `FullScreenPresentation.kt`, `ResultType.kt`, `ScreenFactory.kt`, `LambdaScreenFactory.kt`, `ScreenBuilder.kt`, `Screens.kt`
- Создать: `T/TestResult.kt`, `T/ForeignResult.kt`
- Создать: `T/screen/ScreensSpec.kt`, `ScreensSpecData.kt`, `ScreenBuilderSpec.kt`

- [x] 1. Тест: `T/TestResult.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation

  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  @Serializable
  sealed interface TestResult : NavigationResult {

      @Serializable
      @SerialName("picked")
      data class Picked(
          @SerialName("id")
          val id: Long,
      ) : TestResult
  }
  ```
  `T/ForeignResult.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation

  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  @Serializable
  @SerialName("foreign")
  data object ForeignResult : NavigationResult
  ```
  `T/screen/ScreensSpecData.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.screen

  import io.github.nakulov.strata.navigation.TestResult
  import io.github.nakulov.strata.navigation.TestRoute
  import kotlinx.serialization.KSerializer
  import kotlinx.serialization.serializer

  const val SCREENS_ITEM_KEY = 7L
  const val DUPLICATE_HOME_MESSAGE = "Маршрут зарегистрирован в Screens дважды: Home"
  const val UNREGISTERED_ITEM_MESSAGE = "Экран не зарегистрирован в Screens: Item"

  fun makeHomeScreen(): ScreenFactory<TestRoute.Home> {
      return screen<TestRoute.Home> { _ -> }
  }

  fun makePickerScreen(): ScreenFactory<TestRoute.Picker> {
      return screen<TestRoute.Picker>(result = ResultType.of<TestResult>()) { _ -> }
  }

  fun makeRegisteredScreens(): Screens {
      return Screens(setOf(makeHomeScreen(), makePickerScreen()))
  }

  fun makeScreensPickedResult(): TestResult {
      return TestResult.Picked(id = SCREENS_ITEM_KEY)
  }

  fun makeScreensItemRoute(): TestRoute {
      return TestRoute.Item(id = SCREENS_ITEM_KEY)
  }

  fun makePickerRouteSerializer(): KSerializer<TestRoute.Picker> {
      return serializer<TestRoute.Picker>()
  }

  fun makePickedResultSerializer(): KSerializer<TestResult.Picked> {
      return serializer<TestResult.Picked>()
  }
  ```
  `T/screen/ScreensSpec.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.screen

  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.shouldThrowExactlyTest
  import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.strata.navigation.ForeignResult
  import io.github.nakulov.strata.navigation.NavigationResult
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.TestRoute
  import io.kotest.core.spec.style.BehaviorSpec
  import kotlinx.serialization.ExperimentalSerializationApi

  @OptIn(ExperimentalSerializationApi::class)
  class ScreensSpec : BehaviorSpec({
      val screens = makeRegisteredScreens()

      shouldThrowWithMessageTest<IllegalArgumentException>(message = DUPLICATE_HOME_MESSAGE) {
          Screens(setOf(makeHomeScreen(), makeHomeScreen()))
      }
      shouldThrowWithMessageTest<IllegalStateException>(message = UNREGISTERED_ITEM_MESSAGE) {
          screens.requireFactory(makeScreensItemRoute())
      }
      shouldReturnTest(expected = null) {
          screens.findTabs(TestRoute.Home)
      }
      shouldReturnTest(expected = Unit) {
          screens.requireDeclaredResult(TestRoute.Picker, makeScreensPickedResult())
      }
      withGivens(
          nameFn = { case -> "необъявленный результат: ${case.arg1}" },
          case(arg1 = TestRoute.Home, arg2 = makeScreensPickedResult()),
          case(arg1 = TestRoute.Picker, arg2 = ForeignResult),
      ) { route, result ->
          shouldThrowExactlyTest<IllegalStateException> {
              screens.requireDeclaredResult(route, result)
          }
      }
      shouldReturnTest(expected = makePickerRouteSerializer()) {
          screens.serializersModule
              .getPolymorphic(baseClass = Route::class, value = TestRoute.Picker)
      }
      shouldReturnTest(expected = makePickedResultSerializer()) {
          screens.serializersModule
              .getPolymorphic(baseClass = NavigationResult::class, value = makeScreensPickedResult())
      }
  })
  ```
  `T/screen/ScreenBuilderSpec.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.screen

  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.strata.navigation.TestResult
  import io.github.nakulov.strata.navigation.TestRoute
  import io.kotest.core.spec.style.BehaviorSpec

  // Данные — из ScreensSpecData: сборщик проверяется на тех же фабриках, что регистрирует реестр.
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
      shouldReturnTest(expected = TestResult::class) {
          factory.resultType
              ?.resultClass
      }
  })
  ```
- [x] 2. Минимальный код: `M/screen/Presentation.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.screen

  /**
   * Как показывается экран: [FullScreenPresentation], `DialogPresentation` или свой вид — реализация с метаданными,
   * которые читает своя `SceneStrategy` из `StrataNavHost(sceneStrategies = …)`.
   */
  public interface Presentation {

      /** Метаданные записи Navigation 3: по ним `SceneStrategy` решает, как показать запись. */
      public val metadata: Map<String, Any>
  }
  ```
  `M/screen/FullScreenPresentation.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.screen

  /** Экран на всё окно — вид по умолчанию. */
  public data object FullScreenPresentation : Presentation {

      override val metadata: Map<String, Any> = emptyMap()
  }
  ```
  `M/screen/ResultType.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.screen

  import io.github.nakulov.strata.navigation.NavigationResult
  import kotlinx.serialization.ExperimentalSerializationApi
  import kotlinx.serialization.KSerializer
  import kotlinx.serialization.descriptors.PolymorphicKind
  import kotlinx.serialization.modules.PolymorphicModuleBuilder
  import kotlinx.serialization.serializer
  import kotlin.reflect.KClass

  /**
   * Тип результата экрана: `screen<Picker>(result = ResultType.of<PickerResult>())`; несколько результатов —
   * `sealed`-родитель. Сериализатор отсюда сохраняет незабранный результат на случай убийства процесса.
   */
  public class ResultType<T : NavigationResult>(
      public val resultClass: KClass<T>,
      public val serializer: KSerializer<T>,
  ) {

      public companion object {

          public inline fun <reified T : NavigationResult> of(): ResultType<T> {
              return ResultType(resultClass = T::class, serializer = serializer<T>())
          }
      }

      @OptIn(ExperimentalSerializationApi::class)
      internal fun registerIn(builder: PolymorphicModuleBuilder<NavigationResult>) {
          if (serializer.descriptor.kind == PolymorphicKind.SEALED) {
              builder.subclassesOfSealed(serializer)
          } else {
              builder.subclass(resultClass, serializer)
          }
      }
  }
  ```
  `M/screen/ScreenFactory.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.screen

  import androidx.compose.runtime.Composable
  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.KSerializer
  import kotlinx.serialization.modules.PolymorphicModuleBuilder
  import kotlin.reflect.KClass

  /**
   * Экран в реестре [Screens]: класс маршрута и его сериализатор (дерево переживает убийство процесса), вид показа и
   * объявленный результат. Простой экран — сборщик `screen<R> { route -> … }`; наследник — когда фабрике нужны
   * зависимости в конструкторе.
   */
  public abstract class ScreenFactory<R : Route>(
      public val routeClass: KClass<R>,
      public val routeSerializer: KSerializer<R>,
      public val presentation: Presentation = FullScreenPresentation,
      public val resultType: ResultType<*>? = null,
  ) {

      // Вкладки задаёт регистрация контейнера (#6); обычный экран — не контейнер.
      internal open val tabs: List<Route>?
          get() = null

      @Composable
      public abstract fun Content(route: R)

      @Composable
      internal fun RouteContent(route: Route) {
          // Хост берёт фабрику по классу маршрута (Screens.requireFactory) — приведение к R проверено реестром;
          // подавление согласовано планом #5 (KT-DOC-7).
          @Suppress("UNCHECKED_CAST")
          Content(route as R)
      }

      internal fun registerRoute(builder: PolymorphicModuleBuilder<Route>) {
          builder.subclass(routeClass, routeSerializer)
      }
  }
  ```
  `M/screen/LambdaScreenFactory.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.screen

  import androidx.compose.runtime.Composable
  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.KSerializer
  import kotlin.reflect.KClass

  // @PublishedApi — её создаёт inline-сборщик screen<R> { … } в коде приложения.
  @PublishedApi
  internal class LambdaScreenFactory<R : Route>(
      routeClass: KClass<R>,
      routeSerializer: KSerializer<R>,
      presentation: Presentation,
      resultType: ResultType<*>?,
      private val contentConsumer: @Composable (R) -> Unit,
  ) : ScreenFactory<R>(
      routeClass = routeClass,
      routeSerializer = routeSerializer,
      presentation = presentation,
      resultType = resultType,
  ) {

      @Composable
      override fun Content(route: R) {
          contentConsumer(route)
      }
  }
  ```
  `M/screen/ScreenBuilder.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.screen

  import androidx.compose.runtime.Composable
  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.serializer

  /**
   * Фабрика экрана без зависимостей: `screen<Item> { route -> ItemScreen(route.id) }`. [presentation] — вид показа,
   * [result] — тип результата экрана для `Pop(result = …)`.
   */
  public inline fun <reified R : Route> screen(
      presentation: Presentation = FullScreenPresentation,
      result: ResultType<*>? = null,
      noinline contentConsumer: @Composable (R) -> Unit,
  ): ScreenFactory<R> {
      return LambdaScreenFactory(
          routeClass = R::class,
          routeSerializer = serializer<R>(),
          presentation = presentation,
          resultType = result,
          contentConsumer = contentConsumer,
      )
  }
  ```
  `M/screen/Screens.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.screen

  import io.github.nakulov.strata.navigation.NavigationResult
  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.modules.SerializersModule
  import kotlinx.serialization.modules.polymorphic
  import kotlin.reflect.KClass

  private const val DUPLICATE_ROUTES = "Маршрут зарегистрирован в Screens дважды: "
  private const val UNREGISTERED_ROUTE = "Экран не зарегистрирован в Screens: "
  private const val UNDECLARED_RESULT = "Результат не объявлен у экрана — screen<…>(result = ResultType.of<…>()): "

  /**
   * Реестр экранов: по нему держатель проверяет переходы и сохраняет дерево, хост рисует записи. Руками —
   * `Screens(setOf(screen<Home> { … }, …))`, через DI — множество фабрик. Повтор класса маршрута — ошибка при
   * создании.
   */
  public class Screens(
      factories: Set<ScreenFactory<*>>,
  ) {

      internal val serializersModule: SerializersModule

      private val factoryByRoute: Map<KClass<out Route>, ScreenFactory<*>>

      // Поля объявлены выше init (KT-CLASS-5), а строятся из параметра после проверки повторов.
      init {
          val duplicates = factories.groupBy { factory -> factory.routeClass }
              .filterValues { sameRoute -> sameRoute.size > 1 }
              .keys
          require(duplicates.isEmpty()) {
              DUPLICATE_ROUTES + duplicates.joinToString { routeClass -> routeClass.simpleName.orEmpty() }
          }
          factoryByRoute = factories.associateBy { factory -> factory.routeClass }
          serializersModule = createSerializersModule(factories)
      }

      internal fun requireFactory(route: Route): ScreenFactory<*> {
          return checkNotNull(factoryByRoute[route::class]) { UNREGISTERED_ROUTE + route::class.simpleName }
      }

      internal fun findTabs(route: Route): List<Route>? {
          return requireFactory(route).tabs
      }

      internal fun requireDeclaredResult(route: Route, result: NavigationResult) {
          val resultClass = requireFactory(route).resultType
              ?.resultClass
          check(resultClass != null && resultClass.isInstance(result)) { UNDECLARED_RESULT + route::class.simpleName }
      }

      private fun createSerializersModule(factories: Set<ScreenFactory<*>>): SerializersModule {
          return SerializersModule {
              polymorphic(Route::class) {
                  factories.forEach { factory -> factory.registerRoute(this) }
              }
              polymorphic(NavigationResult::class) {
                  factories.mapNotNull { factory -> factory.resultType }
                      .distinctBy { resultType -> resultType.resultClass }
                      .forEach { resultType -> resultType.registerIn(this) }
              }
          }
      }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*ScreensSpec*' --tests '*ScreenBuilderSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:updateLegacyAbi`, затем `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] Покрытие: порог `coverageMinBound` поднят до замера с округлением вниз; `Content` и `RouteContent` покрывает хост в блоке 8
- [x] Что даёт этот PR — реестр ловит повтор, незарегистрированный экран и необъявленный результат, собирает полиморфизм маршрутов и результатов — проверено
- [x] Крайние случаи обработаны: два экрана с одним типом результата регистрируют его один раз (`distinctBy`)

## PR 4: команды своего стека
**Объём:** `M/command/` (6), `T/command/` (6), `.api` (2); ≈ 14 файлов

### Задача 5: команды и новая запись
- Создать: `M/command/NavigationCommand.kt`, `IfExists.kt`, `EntryFactory.kt`, `Reduction.kt`
- Создать: `T/command/EntryFactorySpec.kt`, `EntryFactorySpecData.kt`

- [x] 1. Тест: `T/command/EntryFactorySpecData.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.command

  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.tree.EntryContainer
  import io.github.nakulov.strata.navigation.tree.StackEntry
  import io.github.nakulov.strata.navigation.tree.TabStack

  const val FACTORY_FIRST_ID = "first"
  const val FACTORY_SECOND_ID = "second"
  const val FACTORY_THIRD_ID = "third"

  fun makeFactoryIds(): List<String> {
      return listOf(
          FACTORY_FIRST_ID,
          FACTORY_SECOND_ID,
          FACTORY_THIRD_ID,
      )
  }

  fun makeFactoryTabs(): List<TestRoute> {
      return listOf(TestRoute.Feed, TestRoute.Profile)
  }

  fun makeFactoryHomeEntry(): StackEntry {
      return StackEntry(id = FACTORY_FIRST_ID, route = TestRoute.Home)
  }

  fun makeFactoryTabsEntry(): StackEntry {
      return StackEntry(
          id = FACTORY_FIRST_ID,
          route = TestRoute.Tabs,
          container = EntryContainer(
              tabs = listOf(
                  TabStack(
                      tab = TestRoute.Feed,
                      entries = listOf(StackEntry(id = FACTORY_SECOND_ID, route = TestRoute.Feed)),
                  ),
                  TabStack(
                      tab = TestRoute.Profile,
                      entries = listOf(StackEntry(id = FACTORY_THIRD_ID, route = TestRoute.Profile)),
                  ),
              ),
              activeTab = TestRoute.Feed,
          ),
      )
  }
  ```
  `T/command/EntryFactorySpec.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.command

  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.every
  import io.mockk.mockk

  class EntryFactorySpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val tabs = makeFactoryTabs()
      val ids = makeFactoryIds()
      val screens = mockk<Screens> {
          every { findTabs(TestRoute.Home) } returns null
          every { findTabs(TestRoute.Feed) } returns null
          every { findTabs(TestRoute.Profile) } returns null
          every { findTabs(TestRoute.Tabs) } returns tabs
      }
      val idSupplier = mockk<() -> String>()
      every { idSupplier() } returnsMany ids
      val factory = EntryFactory(screens, idSupplier)

      shouldReturnTest(expected = makeFactoryHomeEntry()) {
          factory.createEntry(TestRoute.Home)
      }
      shouldReturnTest(expected = makeFactoryTabsEntry()) {
          factory.createEntry(TestRoute.Tabs)
      }
  })
  ```
- [x] 2. Минимальный код: `M/command/NavigationCommand.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.command

  import io.github.nakulov.strata.navigation.NavigationResult
  import io.github.nakulov.strata.navigation.Route
  import kotlin.reflect.KClass

  /**
   * Команда навигации — данные без логики: Router отдаёт её `Navigator.execute`, тест Router сравнивает команды через
   * `equals`. Применяется к стеку записи, от которой пришла; [OnParent] и [OnRoot] — к стеку выше и к корню.
   */
  public sealed interface NavigationCommand {

      /** Открывает [route]; [ifExists] — что делать, если равный маршрут уже в стеке (ближайший сверху). */
      public data class Push(
          public val route: Route,
          public val ifExists: IfExists = IfExists.Add,
      ) : NavigationCommand

      /** Снимает верхнюю запись; [result] получает запись, ставшая верхней. В стеке одна запись — не выполнено. */
      public data class Pop(
          public val result: NavigationResult? = null,
      ) : NavigationCommand

      /** Заменяет верхнюю запись новой — со своим id и ViewModel. */
      public data class Replace(
          public val route: Route,
      ) : NavigationCommand

      /**
       * Снимает записи над ближайшей сверху записью класса [routeClass], [isInclusive] — и её; [result] получает
       * запись, ставшая верхней. Записи этого класса нет — не выполнено.
       */
      public data class PopTo(
          public val routeClass: KClass<out Route>,
          public val isInclusive: Boolean = false,
          public val result: NavigationResult? = null,
      ) : NavigationCommand

      /** Заменяет весь стек записями [routes], не пустой. */
      public data class NewStack(
          public val routes: List<Route>,
      ) : NavigationCommand

      /** Применяет [commands] по очереди как одну: шаг не выполнен — дерево не меняется. */
      public data class Sequence(
          public val commands: List<NavigationCommand>,
      ) : NavigationCommand

      /** [command] — стеку, где лежит контейнер этого стека; в корне — ошибка. */
      public data class OnParent(
          public val command: NavigationCommand,
      ) : NavigationCommand

      /** [command] — корневому стеку. */
      public data class OnRoot(
          public val command: NavigationCommand,
      ) : NavigationCommand

      /** Показывает вкладку [tab] контейнера на вершине стека; повтор активной — снимает её стек до корня. */
      public data class SelectTab(
          public val tab: Route,
      ) : NavigationCommand
  }
  ```
  `M/command/IfExists.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.command

  /** Что делает `Push`, если равный маршрут (`equals`) уже в стеке. */
  public enum class IfExists {
      /** Открыть ещё одну запись — по умолчанию. */
      Add,

      /** Снять записи над существующей. */
      PopTo,

      /** Перенести существующую запись наверх вместе с её ViewModel. */
      MoveToTop,
  }
  ```
  `M/command/EntryFactory.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.command

  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.tree.EntryContainer
  import io.github.nakulov.strata.navigation.tree.StackEntry
  import io.github.nakulov.strata.navigation.tree.TabStack

  // У контейнера сразу создаются стеки всех вкладок с корнем каждой: вкладка не пустеет, стартовая — первая.
  // idSupplier — id новой записи: в работе случайный UUID, в тестах заданный.
  internal class EntryFactory(
      private val screens: Screens,
      private val idSupplier: () -> String,
  ) {

      fun createEntry(route: Route): StackEntry {
          val tabs = screens.findTabs(route)
          return StackEntry(
              id = idSupplier(),
              route = route,
              container = tabs?.let { tabRoutes -> createContainer(tabRoutes) },
          )
      }

      private fun createContainer(tabs: List<Route>): EntryContainer {
          return EntryContainer(
              tabs = tabs.map { tab -> TabStack(tab = tab, entries = listOf(createEntry(tab))) },
              activeTab = tabs.first(),
          )
      }
  }
  ```
  `M/command/Reduction.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.command

  import io.github.nakulov.strata.navigation.tree.NavigationState

  // Решатели чистые и без лога: предупреждения и отказ несут причину, в лог их пишет держатель.
  internal sealed interface Reduction {

      data class Applied(
          val state: NavigationState,
          val warnings: List<String> = emptyList(),
      ) : Reduction {

          fun then(next: Reduction): Reduction {
              return when (next) {
                  is Applied -> next.copy(warnings = warnings + next.warnings)
                  is Rejected -> next
              }
          }
      }

      data class Rejected(
          val warning: String,
      ) : Reduction
  }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*EntryFactorySpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:updateLegacyAbi`, затем `./gradlew :strata-navigation:check -x koverVerify` — `BUILD SUCCESSFUL`; порог покрытия проверяют задача 7 и «Приёмка»
- [x] 5. Коммит — тест и код вместе

### Задача 6: `Push`, `Replace`, `NewStack`
- Создать: `M/command/PushReducer.kt`
- Создать: `T/command/PushReducerSpec.kt`, `PushReducerSpecData.kt`

- [x] 1. Тест: `T/command/PushReducerSpecData.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.command

  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.tree.NavigationState
  import io.github.nakulov.strata.navigation.tree.StackAddress
  import io.github.nakulov.strata.navigation.tree.StackEntry
  import io.github.nakulov.strata.navigation.tree.StackTarget

  const val PUSH_ITEM_KEY = 7L
  const val EMPTY_NEW_STACK_MESSAGE = "NewStack без маршрутов: стек не бывает пустым"

  fun makePushItemRoute(): TestRoute {
      return TestRoute.Item(id = PUSH_ITEM_KEY)
  }

  fun makePushHomeEntry(): StackEntry {
      return StackEntry(id = "home", route = TestRoute.Home)
  }

  fun makePushItemEntry(): StackEntry {
      return StackEntry(id = "item", route = makePushItemRoute())
  }

  fun makePushSecondItemEntry(): StackEntry {
      return StackEntry(id = "item-2", route = makePushItemRoute())
  }

  fun makePushPickerEntry(): StackEntry {
      return StackEntry(id = "picker", route = TestRoute.Picker)
  }

  fun makeHomeItemStack(): List<StackEntry> {
      return listOf(makePushHomeEntry(), makePushItemEntry())
  }

  fun makeHomePickerStack(): List<StackEntry> {
      return listOf(makePushHomeEntry(), makePushPickerEntry())
  }

  fun makeHomeItemPickerStack(): List<StackEntry> {
      return listOf(
          makePushHomeEntry(),
          makePushItemEntry(),
          makePushPickerEntry(),
      )
  }

  fun makeHomeItemSecondItemStack(): List<StackEntry> {
      return listOf(
          makePushHomeEntry(),
          makePushItemEntry(),
          makePushSecondItemEntry(),
      )
  }

  fun makeHomePickerItemStack(): List<StackEntry> {
      return listOf(
          makePushHomeEntry(),
          makePushPickerEntry(),
          makePushItemEntry(),
      )
  }

  internal fun makePushTarget(entries: List<StackEntry>): StackTarget {
      return StackTarget(state = NavigationState(root = entries), address = StackAddress.Root)
  }

  internal fun makePushApplied(entries: List<StackEntry>): Reduction {
      return Reduction.Applied(state = NavigationState(root = entries))
  }

  fun makeHomePickerNewStack(): NavigationCommand.NewStack {
      return NavigationCommand.NewStack(routes = listOf(TestRoute.Home, TestRoute.Picker))
  }

  fun makeEmptyNewStack(): NavigationCommand.NewStack {
      return NavigationCommand.NewStack(routes = emptyList())
  }
  ```
  `T/command/PushReducerSpec.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.command

  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.strata.navigation.TestRoute
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.every
  import io.mockk.mockk

  class PushReducerSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val homeEntry = makePushHomeEntry()
      val pickerEntry = makePushPickerEntry()
      val secondItemEntry = makePushSecondItemEntry()
      val entryFactory = mockk<EntryFactory> {
          every { createEntry(TestRoute.Home) } returns homeEntry
          every { createEntry(TestRoute.Picker) } returns pickerEntry
          every { createEntry(makePushItemRoute()) } returns secondItemEntry
      }
      val reducer = PushReducer(entryFactory)

      withGivens(
          nameFn = { case -> "${case.arg1}" },
          case(
              arg1 = NavigationCommand.Push(route = TestRoute.Picker),
              arg2 = makeHomeItemStack(),
              arg3 = makeHomeItemPickerStack(),
          ),
          case(
              arg1 = NavigationCommand.Push(route = makePushItemRoute()),
              arg2 = makeHomeItemStack(),
              arg3 = makeHomeItemSecondItemStack(),
          ),
          case(
              arg1 = NavigationCommand.Push(route = makePushItemRoute(), ifExists = IfExists.PopTo),
              arg2 = makeHomeItemPickerStack(),
              arg3 = makeHomeItemStack(),
          ),
          case(
              arg1 = NavigationCommand.Push(route = makePushItemRoute(), ifExists = IfExists.MoveToTop),
              arg2 = makeHomeItemPickerStack(),
              arg3 = makeHomePickerItemStack(),
          ),
      ) { command, entries, expected ->
          shouldReturnTest(expected = makePushApplied(expected)) {
              reducer.push(makePushTarget(entries), command)
          }
      }
      shouldReturnTest(expected = makePushApplied(makeHomePickerStack())) {
          reducer.replace(makePushTarget(makeHomeItemStack()), NavigationCommand.Replace(route = TestRoute.Picker))
      }
      shouldReturnTest(expected = makePushApplied(makeHomePickerStack())) {
          reducer.newStack(makePushTarget(makeHomeItemStack()), makeHomePickerNewStack())
      }
      shouldThrowWithMessageTest<IllegalArgumentException>(message = EMPTY_NEW_STACK_MESSAGE) {
          reducer.newStack(makePushTarget(makeHomeItemStack()), makeEmptyNewStack())
      }
  })
  ```
- [x] 2. Минимальный код: `M/command/PushReducer.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.command

  import io.github.nakulov.strata.navigation.tree.StackEntry
  import io.github.nakulov.strata.navigation.tree.StackTarget

  private const val NOT_FOUND = -1
  private const val EMPTY_NEW_STACK = "NewStack без маршрутов: стек не бывает пустым"

  // Команды, которые кладут записи; новая запись — всегда из EntryFactory, со своим id и ViewModel.
  internal class PushReducer(
      private val entryFactory: EntryFactory,
  ) {

      fun push(target: StackTarget, command: NavigationCommand.Push): Reduction {
          val entries = target.entries
          val index = entries.indexOfLast { entry -> entry.route == command.route }
          val pushed = if (index == NOT_FOUND) {
              entries + entryFactory.createEntry(command.route)
          } else {
              pushExisting(
                  entries,
                  index,
                  command,
              )
          }
          return Reduction.Applied(state = target.withEntries(pushed))
      }

      fun replace(target: StackTarget, command: NavigationCommand.Replace): Reduction {
          val entries = target.entries
          val replaced = entries.dropLast(n = 1) + entryFactory.createEntry(command.route)
          return Reduction.Applied(state = target.withEntries(replaced))
      }

      fun newStack(target: StackTarget, command: NavigationCommand.NewStack): Reduction {
          require(command.routes.isNotEmpty()) { EMPTY_NEW_STACK }
          val entries = command.routes.map { route -> entryFactory.createEntry(route) }
          return Reduction.Applied(state = target.withEntries(entries))
      }

      private fun pushExisting(
          entries: List<StackEntry>,
          index: Int,
          command: NavigationCommand.Push,
      ): List<StackEntry> {
          return when (command.ifExists) {
              IfExists.Add -> entries + entryFactory.createEntry(command.route)
              IfExists.PopTo -> entries.take(index + 1)
              IfExists.MoveToTop -> entries.filterIndexed { position, _ -> position != index } + entries[index]
          }
      }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*PushReducerSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:check -x koverVerify` — `BUILD SUCCESSFUL`; порог покрытия проверяют задача 7 и «Приёмка»
- [x] 5. Коммит — тест и код вместе

### Задача 7: `Pop`, `PopTo` и результат
- Создать: `M/command/PopReducer.kt`
- Создать: `T/command/PopReducerSpec.kt`, `PopReducerSpecData.kt`

- [x] 1. Тест: `T/command/PopReducerSpecData.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.command

  import io.github.nakulov.strata.navigation.TestResult
  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.tree.NavigationState
  import io.github.nakulov.strata.navigation.tree.StackAddress
  import io.github.nakulov.strata.navigation.tree.StackEntry
  import io.github.nakulov.strata.navigation.tree.StackTarget

  const val POP_ITEM_KEY = 7L
  const val POP_WITHOUT_TARGET_MESSAGE = "Pop без цели: в стеке одна запись — решает Router по CommandResult.NotExecuted"
  const val POP_TO_WITHOUT_TARGET_MESSAGE = "PopTo без цели: записи этого класса в стеке нет"
  const val POP_TO_EMPTY_STACK_MESSAGE = "PopTo с isInclusive снял бы весь стек"
  const val RESULT_REPLACED_MESSAGE = "Новый результат заменил незабранный: экран под ним не получил прошлый"
  const val POP_UNDECLARED_MESSAGE = "результат не объявлен"
  const val RESULT_DROPPED_MESSAGE = "PopTo с результатом: цель уже на вершине — снимать нечего, результат не доставлен"
  const val POP_HOME_ID = "home"

  fun makePopPickedResult(): TestResult {
      return TestResult.Picked(id = POP_ITEM_KEY)
  }

  fun makePopHomeEntry(): StackEntry {
      return StackEntry(id = POP_HOME_ID, route = TestRoute.Home)
  }

  fun makePopHomeWithResultEntry(): StackEntry {
      return StackEntry(
          id = POP_HOME_ID,
          route = TestRoute.Home,
          result = makePopPickedResult(),
      )
  }

  fun makePopItemEntry(): StackEntry {
      return StackEntry(id = "item", route = TestRoute.Item(id = POP_ITEM_KEY))
  }

  fun makePopPickerEntry(): StackEntry {
      return StackEntry(id = "picker", route = TestRoute.Picker)
  }

  fun makePopHomeItemPickerStack(): List<StackEntry> {
      return listOf(
          makePopHomeEntry(),
          makePopItemEntry(),
          makePopPickerEntry(),
      )
  }

  fun makePopHomeStack(): List<StackEntry> {
      return listOf(makePopHomeEntry())
  }

  fun makePopHomeWithResultStack(): List<StackEntry> {
      return listOf(makePopHomeWithResultEntry())
  }

  fun makePopHomeItemStack(): List<StackEntry> {
      return listOf(makePopHomeEntry(), makePopItemEntry())
  }

  fun makePopHomePickerStack(): List<StackEntry> {
      return listOf(makePopHomeEntry(), makePopPickerEntry())
  }

  fun makePopHomeWithResultPickerStack(): List<StackEntry> {
      return listOf(makePopHomeWithResultEntry(), makePopPickerEntry())
  }

  fun makePopPickerHomeStack(): List<StackEntry> {
      return listOf(makePopPickerEntry(), makePopHomeEntry())
  }

  internal fun makePopTarget(entries: List<StackEntry>): StackTarget {
      return StackTarget(state = NavigationState(root = entries), address = StackAddress.Root)
  }

  internal fun makePopApplied(entries: List<StackEntry>): Reduction {
      return Reduction.Applied(state = NavigationState(root = entries))
  }

  internal fun makePopReplacedApplied(): Reduction {
      return Reduction.Applied(
          state = NavigationState(root = makePopHomeWithResultStack()),
          warnings = listOf(RESULT_REPLACED_MESSAGE),
      )
  }

  internal fun makePopDroppedApplied(): Reduction {
      return Reduction.Applied(
          state = NavigationState(root = makePopHomeItemPickerStack()),
          warnings = listOf(RESULT_DROPPED_MESSAGE),
      )
  }

  fun makePopToPickerWithResult(): NavigationCommand.PopTo {
      return NavigationCommand.PopTo(routeClass = TestRoute.Picker::class, result = makePopPickedResult())
  }

  internal fun makePopRejected(warning: String): Reduction {
      return Reduction.Rejected(warning = warning)
  }
  ```
  `T/command/PopReducerSpec.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.command

  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.every
  import io.mockk.justRun
  import io.mockk.mockk

  class PopReducerSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val picked = makePopPickedResult()
      val screens = mockk<Screens> {
          justRun { requireDeclaredResult(TestRoute.Picker, picked) }
          every { requireDeclaredResult(TestRoute.Home, picked) } throws IllegalStateException(POP_UNDECLARED_MESSAGE)
      }
      val reducer = PopReducer(screens)

      shouldReturnTest(expected = makePopRejected(POP_WITHOUT_TARGET_MESSAGE)) {
          reducer.pop(makePopTarget(makePopHomeStack()), result = null)
      }
      withGivens(
          nameFn = { case -> "Pop с результатом: ${case.arg1}" },
          case(arg1 = null, arg2 = makePopApplied(makePopHomeStack())),
          case(arg1 = makePopPickedResult(), arg2 = makePopApplied(makePopHomeWithResultStack())),
      ) { result, expected ->
          shouldReturnTest(expected) {
              reducer.pop(makePopTarget(makePopHomePickerStack()), result)
          }
      }
      withGivens(
          nameFn = { case -> "Pop над незабранным результатом: ${case.arg1}" },
          case(arg1 = null, arg2 = makePopApplied(makePopHomeWithResultStack())),
          case(arg1 = makePopPickedResult(), arg2 = makePopReplacedApplied()),
      ) { result, expected ->
          shouldReturnTest(expected) {
              reducer.pop(makePopTarget(makePopHomeWithResultPickerStack()), result)
          }
      }
      shouldThrowWithMessageTest<IllegalStateException>(message = POP_UNDECLARED_MESSAGE) {
          reducer.pop(makePopTarget(makePopPickerHomeStack()), makePopPickedResult())
      }
      withGivens(
          nameFn = { case -> "${case.arg1}" },
          case(
              arg1 = NavigationCommand.PopTo(routeClass = TestRoute.Item::class),
              arg2 = makePopApplied(makePopHomeItemStack()),
          ),
          case(
              arg1 = NavigationCommand.PopTo(routeClass = TestRoute.Item::class, isInclusive = true),
              arg2 = makePopApplied(makePopHomeStack()),
          ),
          case(
              arg1 = NavigationCommand.PopTo(routeClass = TestRoute.Picker::class),
              arg2 = makePopApplied(makePopHomeItemPickerStack()),
          ),
          case(
              arg1 = makePopToPickerWithResult(),
              arg2 = makePopDroppedApplied(),
          ),
          case(
              arg1 = NavigationCommand.PopTo(routeClass = TestRoute.Profile::class),
              arg2 = makePopRejected(POP_TO_WITHOUT_TARGET_MESSAGE),
          ),
          case(
              arg1 = NavigationCommand.PopTo(routeClass = TestRoute.Home::class, isInclusive = true),
              arg2 = makePopRejected(POP_TO_EMPTY_STACK_MESSAGE),
          ),
      ) { command, expected ->
          shouldReturnTest(expected) {
              reducer.popTo(makePopTarget(makePopHomeItemPickerStack()), command)
          }
      }
  })
  ```
- [x] 2. Минимальный код: `M/command/PopReducer.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.command

  import io.github.nakulov.strata.navigation.NavigationResult
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.tree.StackTarget

  private const val NOT_FOUND = -1
  private const val POP_WITHOUT_TARGET = "Pop без цели: в стеке одна запись — решает Router по CommandResult.NotExecuted"
  private const val POP_TO_WITHOUT_TARGET = "PopTo без цели: записи этого класса в стеке нет"
  private const val POP_TO_EMPTY_STACK = "PopTo с isInclusive снял бы весь стек"
  private const val RESULT_REPLACED = "Новый результат заменил незабранный: экран под ним не получил прошлый"
  private const val RESULT_DROPPED = "PopTo с результатом: цель уже на вершине — снимать нечего, результат не доставлен"

  // Команды, которые снимают записи; результат получает запись, ставшая верхней, — он переживает убийство процесса
  // вместе с деревом.
  internal class PopReducer(
      private val screens: Screens,
  ) {

      fun pop(target: StackTarget, result: NavigationResult?): Reduction {
          val entries = target.entries
          if (entries.size == 1) {
              return Reduction.Rejected(warning = POP_WITHOUT_TARGET)
          }
          val keptCount = entries.size - 1
          return dropAbove(
              target,
              keptCount,
              result,
          )
      }

      fun popTo(target: StackTarget, command: NavigationCommand.PopTo): Reduction {
          val entries = target.entries
          val index = entries.indexOfLast { entry -> command.routeClass.isInstance(entry.route) }
          val keptCount = if (command.isInclusive) index else index + 1
          return when {
              index == NOT_FOUND -> Reduction.Rejected(warning = POP_TO_WITHOUT_TARGET)
              keptCount == 0 -> Reduction.Rejected(warning = POP_TO_EMPTY_STACK)
              else -> dropAbove(
                  target,
                  keptCount,
                  command.result,
              )
          }
      }

      private fun dropAbove(
          target: StackTarget,
          keptCount: Int,
          result: NavigationResult?,
      ): Reduction {
          val entries = target.entries
          if (keptCount == entries.size) {
              val warnings = if (result != null) listOf(RESULT_DROPPED) else emptyList()
              return Reduction.Applied(state = target.state, warnings = warnings)
          }
          val top = entries.last()
          result?.let { value -> screens.requireDeclaredResult(top.route, value) }
          val receiver = entries[keptCount - 1]
          val warnings = if (result != null && receiver.result != null) listOf(RESULT_REPLACED) else emptyList()
          val kept = entries.take(keptCount - 1) + receiver.copy(result = result ?: receiver.result)
          return Reduction.Applied(state = target.withEntries(kept), warnings = warnings)
      }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*PopReducerSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] Покрытие: порог `coverageMinBound` поднят до замера с округлением вниз (замер 88,03% — порог 88 уже равен замеру)
- [x] Что даёт этот PR — команды своего стека: `Push` с тремя политиками, `Replace`, `NewStack`, `Pop`/`PopTo` с результатом — проверено
- [x] Крайние случаи обработаны: `Pop` в стеке из одной записи, `PopTo` без цели и до пустого стека, `PopTo` с результатом к цели на вершине, необъявленный результат, замена незабранного результата, пустой `NewStack`

## PR 5: команды по дереву и «назад»
**Объём:** `M/command/TabReducer.kt`, `CommandReducer.kt`, `BackReducer.kt`, `M/tree/NavigationStateCodec.kt`, тесты (8); ≈ 12 файлов (API не меняется — всё `internal`)

### Задача 8: `SelectTab`
- Создать: `M/command/TabReducer.kt`
- Создать: `T/command/TabReducerSpec.kt`, `TabReducerSpecData.kt`

- [x] 1. Тест: `T/command/TabReducerSpecData.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.command

  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.tree.EntryContainer
  import io.github.nakulov.strata.navigation.tree.NavigationState
  import io.github.nakulov.strata.navigation.tree.StackAddress
  import io.github.nakulov.strata.navigation.tree.StackEntry
  import io.github.nakulov.strata.navigation.tree.StackTarget
  import io.github.nakulov.strata.navigation.tree.TabStack

  const val TAB_HOME_ID = "home"
  const val TAB_FEED_ID = "feed"
  const val TAB_ITEM_KEY = 7L
  const val NOT_CONTAINER_MESSAGE =
      "SelectTab: на вершине стека не контейнер — вкладку выбирает контейнер или OnParent(SelectTab) из вкладки"

  fun makeTabHomeEntry(): StackEntry {
      return StackEntry(id = TAB_HOME_ID, route = TestRoute.Home)
  }

  fun makeTabFeedEntries(): List<StackEntry> {
      return listOf(
          StackEntry(id = TAB_FEED_ID, route = TestRoute.Feed),
          StackEntry(id = "item", route = TestRoute.Item(id = TAB_ITEM_KEY)),
      )
  }

  fun makeTabFeedRootEntries(): List<StackEntry> {
      return listOf(StackEntry(id = TAB_FEED_ID, route = TestRoute.Feed))
  }

  fun makeTabState(feedEntries: List<StackEntry>, activeTab: TestRoute): NavigationState {
      val tabs = StackEntry(
          id = "tabs",
          route = TestRoute.Tabs,
          container = EntryContainer(
              tabs = listOf(
                  TabStack(tab = TestRoute.Feed, entries = feedEntries),
                  TabStack(
                      tab = TestRoute.Profile,
                      entries = listOf(StackEntry(id = "profile", route = TestRoute.Profile)),
                  ),
              ),
              activeTab = activeTab,
          ),
      )
      return NavigationState(root = listOf(makeTabHomeEntry(), tabs))
  }

  internal fun makeTabRootTarget(): StackTarget {
      return StackTarget(state = makeTabState(makeTabFeedEntries(), TestRoute.Feed), address = StackAddress.Root)
  }

  internal fun makeTabApplied(feedEntries: List<StackEntry>, activeTab: TestRoute): Reduction {
      return Reduction.Applied(state = makeTabState(feedEntries, activeTab))
  }

  internal fun makeHomeOnlyTabTarget(): StackTarget {
      return StackTarget(state = NavigationState(root = listOf(makeTabHomeEntry())), address = StackAddress.Root)
  }
  ```
  `T/command/TabReducerSpec.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.command

  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.shouldThrowExactlyTest
  import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.strata.navigation.TestRoute
  import io.kotest.core.spec.style.BehaviorSpec

  class TabReducerSpec : BehaviorSpec({
      val reducer = TabReducer()

      withGivens(
          nameFn = { case -> "вкладка: ${case.arg1}" },
          case(arg1 = TestRoute.Profile, arg2 = makeTabApplied(makeTabFeedEntries(), TestRoute.Profile)),
          case(arg1 = TestRoute.Feed, arg2 = makeTabApplied(makeTabFeedRootEntries(), TestRoute.Feed)),
      ) { tab, expected ->
          shouldReturnTest(expected) {
              reducer.selectTab(makeTabRootTarget(), tab)
          }
      }
      shouldThrowWithMessageTest<IllegalStateException>(message = NOT_CONTAINER_MESSAGE) {
          reducer.selectTab(makeHomeOnlyTabTarget(), TestRoute.Feed)
      }
      shouldThrowExactlyTest<IllegalArgumentException> {
          reducer.selectTab(makeTabRootTarget(), TestRoute.Home)
      }
  })
  ```
- [x] 2. Минимальный код: `M/command/TabReducer.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.command

  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.tree.StackTarget

  private const val NOT_CONTAINER =
      "SelectTab: на вершине стека не контейнер — вкладку выбирает контейнер или OnParent(SelectTab) из вкладки"

  // Повтор активной вкладки снимает её стек до корня — как повторный тап по вкладке в нижней панели.
  internal class TabReducer {

      fun selectTab(target: StackTarget, tab: Route): Reduction {
          val entries = target.entries
          val top = entries.last()
          val container = checkNotNull(top.container) { NOT_CONTAINER }
          val tabEntries = container.requireTab(tab)
              .entries
          val selected = if (container.activeTab == tab) {
              container.withTabEntries(tab, tabEntries.take(n = 1))
          } else {
              container.copy(activeTab = tab)
          }
          val current = target.state
          return Reduction.Applied(state = current.withEntry(top.id) { entry -> entry.copy(container = selected) })
      }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*TabReducerSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 9: источник, адресация и `Sequence`
- Создать: `M/command/CommandReducer.kt`
- Создать: `T/command/CommandReducerSpec.kt`, `CommandReducerSpecData.kt`

- [x] 1. Тест: `T/command/CommandReducerSpecData.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.command

  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.tree.EntryContainer
  import io.github.nakulov.strata.navigation.tree.NavigationState
  import io.github.nakulov.strata.navigation.tree.StackAddress
  import io.github.nakulov.strata.navigation.tree.StackEntry
  import io.github.nakulov.strata.navigation.tree.StackTarget
  import io.github.nakulov.strata.navigation.tree.TabStack

  const val COMMAND_HOME_ID = "home"
  const val COMMAND_TABS_ID = "tabs"
  const val COMMAND_ITEM_ID = "item"
  const val COMMAND_MISSING_ID = "missing"
  const val COMMAND_ITEM_KEY = 7L
  const val FIRST_WARNING = "первое"
  const val SECOND_WARNING = "второе"
  const val REJECTED_WARNING = "отказ"
  const val SOURCE_GONE_MESSAGE =
      "Команда от записи, которой нет в дереве: экран ушёл из стека (двойной тап, запоздалая загрузка)"
  const val SOURCE_NOT_ON_TOP_MESSAGE =
      "Команда от записи не на вершине своего стека: над экраном открыт другой (диалог, экран)"
  const val ON_PARENT_AT_ROOT_MESSAGE = "OnParent в корневом стеке: у корня нет уровня выше"

  fun makeCommandTreeState(): NavigationState {
      val tabs = StackEntry(
          id = COMMAND_TABS_ID,
          route = TestRoute.Tabs,
          container = EntryContainer(
              tabs = listOf(
                  TabStack(
                      tab = TestRoute.Feed,
                      entries = listOf(
                          StackEntry(id = "feed", route = TestRoute.Feed),
                          StackEntry(id = COMMAND_ITEM_ID, route = TestRoute.Item(id = COMMAND_ITEM_KEY)),
                      ),
                  ),
              ),
              activeTab = TestRoute.Feed,
          ),
      )
      return NavigationState(root = listOf(StackEntry(id = COMMAND_HOME_ID, route = TestRoute.Home), tabs))
  }

  internal fun makeCommandRootTarget(): StackTarget {
      return StackTarget(state = makeCommandTreeState(), address = StackAddress.Root)
  }

  internal fun makeCommandFeedTarget(): StackTarget {
      return StackTarget(
          state = makeCommandTreeState(),
          address = StackAddress.Tab(containerId = COMMAND_TABS_ID, tab = TestRoute.Feed),
      )
  }

  fun makeHomeOnlyCommandState(): NavigationState {
      return NavigationState(root = listOf(StackEntry(id = COMMAND_HOME_ID, route = TestRoute.Home)))
  }

  internal fun makeHomeOnlyRootTarget(): StackTarget {
      return StackTarget(state = makeHomeOnlyCommandState(), address = StackAddress.Root)
  }

  fun makePickerOnlyCommandState(): NavigationState {
      return NavigationState(root = listOf(StackEntry(id = "picker", route = TestRoute.Picker)))
  }

  internal fun makeFirstApplied(): Reduction {
      return Reduction.Applied(state = makeHomeOnlyCommandState(), warnings = listOf(FIRST_WARNING))
  }

  internal fun makeSecondApplied(): Reduction {
      return Reduction.Applied(state = makePickerOnlyCommandState(), warnings = listOf(SECOND_WARNING))
  }

  internal fun makeSequenceApplied(): Reduction {
      return Reduction.Applied(state = makePickerOnlyCommandState(), warnings = listOf(FIRST_WARNING, SECOND_WARNING))
  }

  internal fun makeCommandRejected(): Reduction {
      return Reduction.Rejected(warning = REJECTED_WARNING)
  }

  internal fun makeSourceRejected(warning: String): Reduction {
      return Reduction.Rejected(warning = warning)
  }

  fun makeTwoPopsSequence(): NavigationCommand {
      return NavigationCommand.Sequence(commands = listOf(NavigationCommand.Pop(), NavigationCommand.Pop()))
  }
  ```
  `T/command/CommandReducerSpec.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.command

  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.strata.navigation.TestRoute
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.every
  import io.mockk.mockk

  class CommandReducerSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val pushReducer = mockk<PushReducer>()
      val popReducer = mockk<PopReducer>()
      val tabReducer = mockk<TabReducer>()
      val reducer = CommandReducer(
          pushReducer,
          popReducer,
          tabReducer,
      )
      val state = makeCommandTreeState()
      val pop = NavigationCommand.Pop()

      withGivens(
          nameFn = { case -> "источник: ${case.arg1}" },
          case(arg1 = COMMAND_MISSING_ID, arg2 = makeSourceRejected(SOURCE_GONE_MESSAGE)),
          case(arg1 = COMMAND_HOME_ID, arg2 = makeSourceRejected(SOURCE_NOT_ON_TOP_MESSAGE)),
      ) { entryId, expected ->
          shouldReturnTest(expected) {
              reducer.reduceFrom(
                  state,
                  entryId,
                  pop,
              )
          }
      }
      shouldReturnTest(expected = makeFirstApplied(), options = TestOptions(name = "источник во вкладке — её стек")) {
          every { popReducer.pop(makeCommandFeedTarget(), result = null) } returns makeFirstApplied()
          reducer.reduceFrom(
              state,
              COMMAND_ITEM_ID,
              pop,
          )
      }
      shouldReturnTest(expected = makeFirstApplied(), options = TestOptions(name = "Push")) {
          val command = NavigationCommand.Push(route = TestRoute.Picker)
          every { pushReducer.push(makeCommandRootTarget(), command) } returns makeFirstApplied()
          reducer.reduceAt(makeCommandRootTarget(), command)
      }
      shouldReturnTest(expected = makeFirstApplied(), options = TestOptions(name = "Replace")) {
          val command = NavigationCommand.Replace(route = TestRoute.Picker)
          every { pushReducer.replace(makeCommandRootTarget(), command) } returns makeFirstApplied()
          reducer.reduceAt(makeCommandRootTarget(), command)
      }
      shouldReturnTest(expected = makeFirstApplied(), options = TestOptions(name = "NewStack")) {
          val command = NavigationCommand.NewStack(routes = listOf(TestRoute.Picker))
          every { pushReducer.newStack(makeCommandRootTarget(), command) } returns makeFirstApplied()
          reducer.reduceAt(makeCommandRootTarget(), command)
      }
      shouldReturnTest(expected = makeFirstApplied(), options = TestOptions(name = "PopTo")) {
          val command = NavigationCommand.PopTo(routeClass = TestRoute.Home::class)
          every { popReducer.popTo(makeCommandRootTarget(), command) } returns makeFirstApplied()
          reducer.reduceAt(makeCommandRootTarget(), command)
      }
      shouldReturnTest(expected = makeFirstApplied(), options = TestOptions(name = "SelectTab")) {
          every { tabReducer.selectTab(makeCommandRootTarget(), TestRoute.Feed) } returns makeFirstApplied()
          reducer.reduceAt(makeCommandRootTarget(), NavigationCommand.SelectTab(tab = TestRoute.Feed))
      }
      withGivens(
          nameFn = { case -> "${case.arg1} из вкладки" },
          case(arg1 = NavigationCommand.OnParent(command = NavigationCommand.Pop())),
          case(arg1 = NavigationCommand.OnRoot(command = NavigationCommand.Pop())),
      ) { command ->
          every { popReducer.pop(makeCommandRootTarget(), result = null) } returns makeFirstApplied()
          shouldReturnTest(expected = makeFirstApplied()) {
              reducer.reduceAt(makeCommandFeedTarget(), command)
          }
      }
      shouldThrowWithMessageTest<IllegalStateException>(message = ON_PARENT_AT_ROOT_MESSAGE) {
          reducer.reduceAt(makeCommandRootTarget(), NavigationCommand.OnParent(command = NavigationCommand.Pop()))
      }
      shouldReturnTest(expected = makeSequenceApplied(), options = TestOptions(name = "Sequence: шаги по очереди")) {
          every { popReducer.pop(makeCommandRootTarget(), result = null) } returns makeFirstApplied()
          every { popReducer.pop(makeHomeOnlyRootTarget(), result = null) } returns makeSecondApplied()
          reducer.reduceAt(makeCommandRootTarget(), makeTwoPopsSequence())
      }
      withGivens(
          nameFn = { case -> "Sequence: отказ на шаге ${case.arg1}" },
          case(arg1 = 1, arg2 = makeCommandRejected(), arg3 = makeSecondApplied()),
          case(arg1 = 2, arg2 = makeFirstApplied(), arg3 = makeCommandRejected()),
      ) { _, first, second ->
          every { popReducer.pop(makeCommandRootTarget(), result = null) } returns first
          every { popReducer.pop(makeHomeOnlyRootTarget(), result = null) } returns second
          shouldReturnTest(expected = makeCommandRejected()) {
              reducer.reduceAt(makeCommandRootTarget(), makeTwoPopsSequence())
          }
      }
  })
  ```
- [x] 2. Минимальный код: `M/command/CommandReducer.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.command

  import io.github.nakulov.strata.navigation.tree.NavigationState
  import io.github.nakulov.strata.navigation.tree.StackAddress
  import io.github.nakulov.strata.navigation.tree.StackTarget

  private const val SOURCE_GONE =
      "Команда от записи, которой нет в дереве: экран ушёл из стека (двойной тап, запоздалая загрузка)"
  private const val SOURCE_NOT_ON_TOP =
      "Команда от записи не на вершине своего стека: над экраном открыт другой (диалог, экран)"
  private const val ON_PARENT_AT_ROOT = "OnParent в корневом стеке: у корня нет уровня выше"

  // Адрес определяется от источника один раз: шаги Sequence идут к нему, даже если PopTo снял сам источник.
  // Отказ шага — отказ всей Sequence, дерево не меняется.
  internal class CommandReducer(
      private val pushReducer: PushReducer,
      private val popReducer: PopReducer,
      private val tabReducer: TabReducer,
  ) {

      fun reduceFrom(
          state: NavigationState,
          entryId: String,
          command: NavigationCommand,
      ): Reduction {
          val location = state.findLocation(entryId)
          return when {
              location == null -> Reduction.Rejected(warning = SOURCE_GONE)
              !location.isTopmost -> Reduction.Rejected(warning = SOURCE_NOT_ON_TOP)
              else -> reduceAt(StackTarget(state = state, address = location.address), command)
          }
      }

      fun reduceAt(target: StackTarget, command: NavigationCommand): Reduction {
          return when (command) {
              is NavigationCommand.Push -> pushReducer.push(target, command)
              is NavigationCommand.Replace -> pushReducer.replace(target, command)
              is NavigationCommand.NewStack -> pushReducer.newStack(target, command)
              is NavigationCommand.Pop -> popReducer.pop(target, command.result)
              is NavigationCommand.PopTo -> popReducer.popTo(target, command)
              is NavigationCommand.SelectTab -> tabReducer.selectTab(target, command.tab)
              is NavigationCommand.Sequence -> reduceSequence(target, command)
              is NavigationCommand.OnParent -> reduceAt(findParent(target), command.command)
              is NavigationCommand.OnRoot -> reduceAt(target.copy(address = StackAddress.Root), command.command)
          }
      }

      private fun reduceSequence(target: StackTarget, sequence: NavigationCommand.Sequence): Reduction {
          val initial: Reduction = Reduction.Applied(state = target.state)
          return sequence.commands.fold(initial) { reduction, step ->
              when (reduction) {
                  is Reduction.Applied -> reduction.then(reduceAt(target.copy(state = reduction.state), step))
                  is Reduction.Rejected -> reduction
              }
          }
      }

      private fun findParent(target: StackTarget): StackTarget {
          val state = target.state
          val parent = checkNotNull(state.findParentAddress(target.address)) { ON_PARENT_AT_ROOT }
          return target.copy(address = parent)
      }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*CommandReducerSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 10: «назад» по активному пути
- Создать: `M/command/BackReducer.kt`
- Создать: `T/command/BackReducerSpec.kt`, `BackReducerSpecData.kt`

- [x] 1. Тест: `T/command/BackReducerSpecData.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.command

  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.tree.EntryContainer
  import io.github.nakulov.strata.navigation.tree.NavigationState
  import io.github.nakulov.strata.navigation.tree.StackAddress
  import io.github.nakulov.strata.navigation.tree.StackEntry
  import io.github.nakulov.strata.navigation.tree.StackTarget
  import io.github.nakulov.strata.navigation.tree.TabStack

  const val BACK_TABS_ID = "tabs"
  const val BACK_FEED_ID = "feed"
  const val BACK_ITEM_KEY = 7L
  const val BACK_AT_ROOT_MESSAGE = "«Назад» на корне: снимать нечего — решает платформа"

  fun makeBackHomeEntry(): StackEntry {
      return StackEntry(id = "home", route = TestRoute.Home)
  }

  fun makeBackFeedRootEntries(): List<StackEntry> {
      return listOf(StackEntry(id = BACK_FEED_ID, route = TestRoute.Feed))
  }

  fun makeBackFeedDeepEntries(): List<StackEntry> {
      return listOf(
          StackEntry(id = BACK_FEED_ID, route = TestRoute.Feed),
          StackEntry(id = "item", route = TestRoute.Item(id = BACK_ITEM_KEY)),
      )
  }

  fun makeBackState(feedEntries: List<StackEntry>, activeTab: TestRoute): NavigationState {
      val tabs = StackEntry(
          id = BACK_TABS_ID,
          route = TestRoute.Tabs,
          container = EntryContainer(
              tabs = listOf(
                  TabStack(tab = TestRoute.Feed, entries = feedEntries),
                  TabStack(
                      tab = TestRoute.Profile,
                      entries = listOf(StackEntry(id = "profile", route = TestRoute.Profile)),
                  ),
              ),
              activeTab = activeTab,
          ),
      )
      return NavigationState(root = listOf(makeBackHomeEntry(), tabs))
  }

  fun makeBackDeepFeedState(): NavigationState {
      return makeBackState(makeBackFeedDeepEntries(), TestRoute.Feed)
  }

  fun makeBackProfileState(): NavigationState {
      return makeBackState(makeBackFeedRootEntries(), TestRoute.Profile)
  }

  fun makeBackFeedRootState(): NavigationState {
      return makeBackState(makeBackFeedRootEntries(), TestRoute.Feed)
  }

  fun makeBackHomeOnlyState(): NavigationState {
      return NavigationState(root = listOf(makeBackHomeEntry()))
  }

  internal fun makeBackFeedTarget(): StackTarget {
      return StackTarget(
          state = makeBackDeepFeedState(),
          address = StackAddress.Tab(containerId = BACK_TABS_ID, tab = TestRoute.Feed),
      )
  }

  internal fun makeBackRootTarget(): StackTarget {
      return StackTarget(state = makeBackFeedRootState(), address = StackAddress.Root)
  }

  internal fun makeBackPopped(): Reduction {
      return Reduction.Applied(state = makeBackHomeOnlyState())
  }

  internal fun makeBackStartTabApplied(): Reduction {
      return Reduction.Applied(state = makeBackFeedRootState())
  }

  internal fun makeBackAtRootRejected(): Reduction {
      return Reduction.Rejected(warning = BACK_AT_ROOT_MESSAGE)
  }
  ```
  `T/command/BackReducerSpec.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.command

  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.every
  import io.mockk.mockk

  class BackReducerSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val popReducer = mockk<PopReducer>()
      val reducer = BackReducer(popReducer)

      shouldReturnTest(
          expected = makeBackPopped(),
          options = TestOptions(name = "глубокий стек вкладки — Pop в нём"),
      ) {
          every { popReducer.pop(makeBackFeedTarget(), result = null) } returns makeBackPopped()
          reducer.back(makeBackDeepFeedState())
      }
      shouldReturnTest(
          expected = makeBackStartTabApplied(),
          options = TestOptions(name = "корень нестартовой вкладки"),
      ) {
          reducer.back(makeBackProfileState())
      }
      shouldReturnTest(
          expected = makeBackPopped(),
          options = TestOptions(name = "корень стартовой вкладки — уровень выше"),
      ) {
          every { popReducer.pop(makeBackRootTarget(), result = null) } returns makeBackPopped()
          reducer.back(makeBackFeedRootState())
      }
      shouldReturnTest(expected = makeBackAtRootRejected()) {
          reducer.back(makeBackHomeOnlyState())
      }
  })
  ```
- [x] 2. Минимальный код: `M/command/BackReducer.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.command

  import io.github.nakulov.strata.navigation.tree.NavigationState
  import io.github.nakulov.strata.navigation.tree.StackAddress
  import io.github.nakulov.strata.navigation.tree.StackTarget

  private const val BACK_AT_ROOT = "«Назад» на корне: снимать нечего — решает платформа"
  private const val CONTAINER_GONE = "Контейнера активного пути нет в дереве"

  // От самого глубокого стека активного пути вверх: снять верхнюю запись, с корня нестартовой вкладки — на стартовую,
  // иначе — уровнем выше; на корне — отказ, «назад» решает платформа.
  internal class BackReducer(
      private val popReducer: PopReducer,
  ) {

      fun back(state: NavigationState): Reduction {
          val reduction = state.findActivePath()
              .asReversed()
              .firstNotNullOfOrNull { address -> reduceBackAt(StackTarget(state = state, address = address)) }
          return reduction ?: Reduction.Rejected(warning = BACK_AT_ROOT)
      }

      private fun reduceBackAt(target: StackTarget): Reduction? {
          val entries = target.entries
          val address = target.address
          return when {
              entries.size > 1 -> popReducer.pop(target, result = null)
              address is StackAddress.Tab -> selectStartTab(target.state, address)
              else -> null
          }
      }

      private fun selectStartTab(state: NavigationState, address: StackAddress.Tab): Reduction? {
          val entry = checkNotNull(state.findEntry(address.containerId)) { CONTAINER_GONE }
          val container = checkNotNull(entry.container) { CONTAINER_GONE }
          val startTab = container.tabs
              .first()
              .tab
          if (address.tab == startTab) return null
          val selected = container.copy(activeTab = startTab)
          return Reduction.Applied(state = state.withEntry(entry.id) { current -> current.copy(container = selected) })
      }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*BackReducerSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 11: сериализация дерева
- Создать: `M/tree/NavigationStateCodec.kt`
- Создать: `T/tree/NavigationStateCodecSpec.kt`, `NavigationStateCodecSpecData.kt`

- [x] 1. Тест: `T/tree/NavigationStateCodecSpecData.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.tree

  import io.github.nakulov.strata.navigation.TestResult
  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.screen.ResultType
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.screen.screen

  const val CODEC_ITEM_KEY = 7L
  const val CODEC_JSON =
      """{"root":[{"id":"home","route":{"type":"home"},"result":{"type":"picked","id":7}},""" +
          """{"id":"picker","route":{"type":"picker"}}]}"""

  fun makeCodecScreens(): Screens {
      return Screens(
          setOf(
              screen<TestRoute.Home> { _ -> },
              screen<TestRoute.Picker>(result = ResultType.of<TestResult>()) { _ -> },
          ),
      )
  }

  fun makeCodecState(): NavigationState {
      return NavigationState(
          root = listOf(
              StackEntry(
                  id = "home",
                  route = TestRoute.Home,
                  result = TestResult.Picked(id = CODEC_ITEM_KEY),
              ),
              StackEntry(id = "picker", route = TestRoute.Picker),
          ),
      )
  }
  ```
  `T/tree/NavigationStateCodecSpec.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.tree

  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.kotest.core.spec.style.BehaviorSpec

  class NavigationStateCodecSpec : BehaviorSpec({
      val codec = NavigationStateCodec(makeCodecScreens().serializersModule)

      shouldReturnTest(expected = CODEC_JSON) {
          codec.encode(makeCodecState())
      }
      shouldReturnTest(expected = makeCodecState()) {
          codec.decode(CODEC_JSON)
      }
  })
  ```
- [x] 2. Минимальный код: `M/tree/NavigationStateCodec.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.tree

  import kotlinx.serialization.json.Json
  import kotlinx.serialization.modules.SerializersModule
  import kotlinx.serialization.serializer

  private val STATE_SERIALIZER = serializer<NavigationState>()

  // Строка, а не Bundle: SavedStateHandle хранит её на всех платформах, а тесты не зависят от Android.
  internal class NavigationStateCodec(
      serializersModule: SerializersModule,
  ) {

      private val json = Json { this.serializersModule = serializersModule }

      fun encode(state: NavigationState): String {
          return json.encodeToString(STATE_SERIALIZER, state)
      }

      fun decode(text: String): NavigationState {
          return json.decodeFromString(STATE_SERIALIZER, text)
      }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*NavigationStateCodecSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] Покрытие: порог `coverageMinBound` поднят до замера с округлением вниз
- [x] Что даёт этот PR — команда от записи проверяется и адресуется по дереву, `Sequence` атомарна, «назад» идёт по активному пути, дерево с результатом сериализуется — проверено
- [x] Крайние случаи обработаны: источник ушёл, источник под диалогом, `OnParent` в корне, отказ первого и второго шага `Sequence`, повтор активной вкладки, «назад» на корне

## PR 6: держатель дерева
**Объём:** лог модуля (5), `M/command/CommandResult.kt`, `M/holder/` (3), тесты (4), `.api` (2); ≈ 15 файлов

### Задача 12: лог модуля
- Создать: `M/StrataNavigationLogger.kt`, `M/PlatformLogger.kt`, `M/UuidSupplier.kt`, `AM/AndroidLogger.kt`, `AM/PlatformLogger.android.kt`, `DM/StderrLogger.kt`, `DM/PlatformLogger.desktop.kt`
- Создать: `T/UuidSupplierSpec.kt`, `UuidSupplierSpecData.kt`, `AHT/AndroidLoggerSpec.kt`, `AHT/PlatformLoggerSpec.kt`, `DT/StderrLoggerSpec.kt`, `DT/PlatformLoggerSpec.kt`
- Системный вызов (`Log.w`, `System.err`, `Uuid.random()`) — только в своей обёртке; подмена системного вызова (`mockkStatic`, `System.setErr`) — только в тесте самой обёртки.

- [x] 1. Тест: `AHT/AndroidLoggerSpec.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation

  import android.util.Log
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.every
  import io.mockk.mockkStatic
  import io.mockk.verifySequence

  private const val TAG = "Strata"
  private const val WARNING = "предупреждение"

  // Единственный тест с подменой android.util.Log: дальше код и тесты работают с StrataNavigationLogger.
  class AndroidLoggerSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      given(name = "лог Android") {
          mockkStatic(Log::class) {
              every { Log.w(TAG, WARNING) } returns 0
              `when` {
                  AndroidLogger()
                      .warn(WARNING)
                  then {
                      verifySequence { Log.w(TAG, WARNING) }
                  }
              }
          }
      }
  })
  ```
  `AHT/PlatformLoggerSpec.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation

  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.kotest.core.spec.style.BehaviorSpec

  class PlatformLoggerSpec : BehaviorSpec({
      shouldReturnTest(expected = AndroidLogger::class) {
          createPlatformLogger()::class
      }
  })
  ```
  `DT/StderrLoggerSpec.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation

  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.excludeRecords
  import io.mockk.mockk
  import io.mockk.verifySequence
  import java.io.PrintStream

  private const val WARNING = "предупреждение"

  // Единственный тест с подменой System.err: дальше код и тесты работают с StrataNavigationLogger.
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
                  .warn(WARNING)
              System.setErr(systemErr)
              then {
                  verifySequence { stream.println(WARNING) }
              }
          }
      }
  })
  ```
  `DT/PlatformLoggerSpec.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation

  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.kotest.core.spec.style.BehaviorSpec

  class PlatformLoggerSpec : BehaviorSpec({
      shouldReturnTest(expected = StderrLogger::class) {
          createPlatformLogger()::class
      }
  })
  ```
  `T/UuidSupplierSpec.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation

  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.string.shouldHaveLength

  // Единственный тест с Uuid.random(): дальше код и тесты работают с idSupplier.
  class UuidSupplierSpec : BehaviorSpec({
      given(name = "новый id") {
          `when` {
              val id = UuidSupplier()()
              then {
                  id shouldHaveLength UUID_LENGTH
              }
          }
      }
  })
  ```
  `T/UuidSupplierSpecData.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation

  const val UUID_LENGTH = 36
  ```
- [x] 2. Минимальный код: `M/StrataNavigationLogger.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation

  /**
   * Лог навигации: предупреждения, которые не ошибки, — команда не выполнена, незабранный результат заменён.
   * Держателю лог передаётся при создании, по умолчанию — лог платформы: Android `Log.w` с тегом `Strata`,
   * десктоп `System.err`. Приложение направляет его в свой лог одной строкой:
   * `StrataNavigationLogger { message -> appLog.warn(message) }`.
   */
  public fun interface StrataNavigationLogger {

      public fun warn(message: String)
  }
  ```
  `M/PlatformLogger.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation

  internal expect fun createPlatformLogger(): StrataNavigationLogger
  ```
  `M/UuidSupplier.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation

  import kotlin.uuid.Uuid

  // Обёртка над Uuid.random(): системный вызов — только здесь.
  internal class UuidSupplier : () -> String {

      override fun invoke(): String {
          return Uuid.random()
              .toString()
      }
  }
  ```
  `AM/AndroidLogger.kt` (`strata-navigation/src/androidMain/kotlin/io/github/nakulov/strata/navigation/`)
  ```kotlin
  package io.github.nakulov.strata.navigation

  import android.util.Log

  private const val LOG_TAG = "Strata"

  // Обёртка над android.util.Log: системный вызов — только здесь.
  internal class AndroidLogger : StrataNavigationLogger {

      override fun warn(message: String) {
          Log.w(LOG_TAG, message)
      }
  }
  ```
  `AM/PlatformLogger.android.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation

  internal actual fun createPlatformLogger(): StrataNavigationLogger {
      return AndroidLogger()
  }
  ```
  `DM/StderrLogger.kt` (`strata-navigation/src/desktopMain/kotlin/io/github/nakulov/strata/navigation/`)
  ```kotlin
  package io.github.nakulov.strata.navigation

  // Обёртка над System.err: системный вызов — только здесь.
  internal class StderrLogger : StrataNavigationLogger {

      override fun warn(message: String) {
          System.err.println(message)
      }
  }
  ```
  `DM/PlatformLogger.desktop.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation

  internal actual fun createPlatformLogger(): StrataNavigationLogger {
      return StderrLogger()
  }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*LoggerSpec*' --tests '*UuidSupplierSpec*'` и `./gradlew :strata-navigation:testAndroidHostTest --tests '*LoggerSpec*'` — `BUILD SUCCESSFUL` (имя Android-задачи — по `./gradlew :strata-navigation:tasks --group verification`, если отличается)
- [x] 4. Запустить `./gradlew :strata-navigation:updateLegacyAbi`, затем `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 13: `NavigationHolder`, `Navigator`, приём результата
- Создать: `M/command/CommandResult.kt`, `M/holder/Navigator.kt`, `M/holder/NavigationResultReceiver.kt`, `M/holder/NavigationHolder.kt`, `M/holder/CreateNavigationHolder.kt`
- Создать: `T/holder/NavigationHolderSpec.kt`, `NavigationHolderSpecData.kt`, `CreateNavigationHolderSpec.kt`, `CreateNavigationHolderSpecData.kt`

- [x] 1. Тест: `T/holder/NavigationHolderSpecData.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.holder

  import io.github.nakulov.strata.navigation.TestResult
  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.command.Reduction
  import io.github.nakulov.strata.navigation.tree.NavigationState
  import io.github.nakulov.strata.navigation.tree.StackAddress
  import io.github.nakulov.strata.navigation.tree.StackEntry
  import io.github.nakulov.strata.navigation.tree.StackTarget

  const val HOLDER_HOME_ID = "home"
  const val HOLDER_TOP_ID = "item"
  const val HOLDER_ITEM_KEY = 7L
  const val HOLDER_WARNING = "предупреждение"
  const val HOLDER_REJECTED = "отказ"
  const val HOLDER_ENCODED = "закодировано"

  fun makeHolderStartState(): NavigationState {
      return NavigationState(
          root = listOf(
              StackEntry(id = HOLDER_HOME_ID, route = TestRoute.Home),
              StackEntry(id = HOLDER_TOP_ID, route = TestRoute.Item(id = HOLDER_ITEM_KEY)),
          ),
      )
  }

  fun makeHolderNextState(): NavigationState {
      return NavigationState(root = listOf(StackEntry(id = HOLDER_HOME_ID, route = TestRoute.Home)))
  }

  fun makeHolderPickedResult(): TestResult {
      return TestResult.Picked(id = HOLDER_ITEM_KEY)
  }

  fun makeHolderResultState(): NavigationState {
      return NavigationState(
          root = listOf(
              StackEntry(
                  id = HOLDER_HOME_ID,
                  route = TestRoute.Home,
                  result = makeHolderPickedResult(),
              ),
          ),
      )
  }

  fun makeHolderCommand(): NavigationCommand {
      return NavigationCommand.Push(route = TestRoute.Picker)
  }

  internal fun makeHolderRootTarget(): StackTarget {
      return StackTarget(state = makeHolderStartState(), address = StackAddress.Root)
  }

  internal fun makeHolderApplied(): Reduction {
      return Reduction.Applied(state = makeHolderNextState(), warnings = listOf(HOLDER_WARNING))
  }

  internal fun makeHolderRejected(): Reduction {
      return Reduction.Rejected(warning = HOLDER_REJECTED)
  }

  internal fun makeHolderBackApplied(): Reduction {
      return Reduction.Applied(state = makeHolderNextState())
  }
  ```
  `T/holder/NavigationHolderSpec.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.holder

  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.command.BackReducer
  import io.github.nakulov.strata.navigation.command.CommandReducer
  import io.github.nakulov.strata.navigation.command.CommandResult
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.tree.NavigationStateCodec
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.shouldBe
  import io.mockk.confirmVerified
  import io.mockk.every
  import io.mockk.mockk
  import io.mockk.verifySequence

  class NavigationHolderSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val logger = mockk<StrataNavigationLogger>(relaxUnitFun = true)
      val commandReducer = mockk<CommandReducer>()
      val backReducer = mockk<BackReducer>()
      val nextState = makeHolderNextState()
      val codec = mockk<NavigationStateCodec> {
          every { encode(nextState) } returns HOLDER_ENCODED
      }
      val screens = mockk<Screens>()
      val holder = NavigationHolder(
          screens = screens,
          initialState = makeHolderStartState(),
          commandReducer = commandReducer,
          backReducer = backReducer,
          codec = codec,
          logger = logger,
      )

      given(name = "команда приложения применена") {
          every { commandReducer.reduceAt(makeHolderRootTarget(), makeHolderCommand()) } returns makeHolderApplied()
          `when` {
              val result = holder.execute(makeHolderCommand())
              then {
                  result shouldBe CommandResult.Executed
                  holder.state
                      .value shouldBe makeHolderNextState()
                  verifySequence { logger.warn(HOLDER_WARNING) }
              }
          }
      }
      given(name = "команда приложения отклонена") {
          every { commandReducer.reduceAt(makeHolderRootTarget(), makeHolderCommand()) } returns makeHolderRejected()
          `when` {
              val result = holder.execute(makeHolderCommand())
              then {
                  result shouldBe CommandResult.NotExecuted
                  holder.state
                      .value shouldBe makeHolderStartState()
                  verifySequence { logger.warn(HOLDER_REJECTED) }
              }
          }
      }
      given(name = "«назад»") {
          every { backReducer.back(makeHolderStartState()) } returns makeHolderBackApplied()
          `when` {
              val result = holder.back()
              then {
                  result shouldBe CommandResult.Executed
                  holder.state
                      .value shouldBe makeHolderNextState()
                  confirmVerified(logger)
              }
          }
      }
      given(name = "команда от записи") {
          every {
              commandReducer.reduceFrom(
                  makeHolderStartState(),
                  HOLDER_TOP_ID,
                  makeHolderCommand(),
              )
          } returns makeHolderBackApplied()
          `when` {
              val result = holder.createNavigator(HOLDER_TOP_ID)
                  .execute(makeHolderCommand())
              then {
                  result shouldBe CommandResult.Executed
                  holder.state
                      .value shouldBe makeHolderNextState()
              }
          }
      }
      given(name = "результат записи забирают дважды") {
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
              val first = receiver.takeResult()
              val second = receiver.takeResult()
              then {
                  first shouldBe makeHolderPickedResult()
                  second shouldBe null
                  resultHolder.state
                      .value shouldBe makeHolderNextState()
              }
          }
      }
      shouldReturnTest(expected = HOLDER_ENCODED) {
          holder.encodeState(nextState)
      }
  })
  ```
  `T/holder/CreateNavigationHolderSpecData.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.holder

  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.screen.screen
  import io.github.nakulov.strata.navigation.tree.NavigationState
  import io.github.nakulov.strata.navigation.tree.StackEntry

  const val CREATE_HOLDER_CREATED_ID = "created"
  const val CREATE_HOLDER_SAVED_ID = "saved"
  const val CREATE_HOLDER_SAVED_JSON = """{"root":[{"id":"$CREATE_HOLDER_SAVED_ID","route":{"type":"home"}}]}"""

  fun makeCreateHolderScreens(): Screens {
      return Screens(setOf(screen<TestRoute.Home> { _ -> }))
  }

  fun makeCreateHolderCreatedState(): NavigationState {
      return NavigationState(root = listOf(StackEntry(id = CREATE_HOLDER_CREATED_ID, route = TestRoute.Home)))
  }

  fun makeCreateHolderSavedState(): NavigationState {
      return NavigationState(root = listOf(StackEntry(id = CREATE_HOLDER_SAVED_ID, route = TestRoute.Home)))
  }
  ```
  `T/holder/CreateNavigationHolderSpec.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.holder

  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.strata.navigation.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.TestRoute
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.every
  import io.mockk.mockk

  class CreateNavigationHolderSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val logger = mockk<StrataNavigationLogger>(relaxUnitFun = true)
      val idSupplier = mockk<() -> String> {
          every { this@mockk() } returns CREATE_HOLDER_CREATED_ID
      }

      shouldReturnTest(expected = makeCreateHolderCreatedState()) {
          createNavigationHolder(
              screens = makeCreateHolderScreens(),
              start = TestRoute.Home,
              savedText = null,
              logger = logger,
              idSupplier = idSupplier,
          )
              .state
              .value
      }
      shouldReturnTest(expected = makeCreateHolderSavedState()) {
          createNavigationHolder(
              screens = makeCreateHolderScreens(),
              start = TestRoute.Home,
              savedText = CREATE_HOLDER_SAVED_JSON,
              logger = logger,
          )
              .state
              .value
      }
  })
  ```
- [x] 2. Минимальный код: `M/command/CommandResult.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.command

  /** Выполнена ли команда навигации. */
  public enum class CommandResult {
      /** Команда применена к дереву. */
      Executed,

      /**
       * Дерево не изменилось: в стеке одна запись, цели `PopTo` нет, экран ушёл из стека или над ним открыт другой;
       * причина — в логе держателя (`StrataNavigationLogger`). Выход из приложения на `Pop` корня Router решает сам.
       */
      NotExecuted,
  }
  ```
  `M/holder/Navigator.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.holder

  import io.github.nakulov.strata.navigation.command.CommandResult
  import io.github.nakulov.strata.navigation.command.NavigationCommand

  /**
   * Навигация экрана: команды применяются к стеку его записи и принимаются, пока запись на вершине своего стека
   * (фоновая вкладка — тоже); под диалогом — [CommandResult.NotExecuted].
   */
  public fun interface Navigator {

      public fun execute(command: NavigationCommand): CommandResult
  }
  ```
  `M/holder/NavigationResultReceiver.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.holder

  import io.github.nakulov.strata.navigation.NavigationResult

  /**
   * Результат, который запись получила от снятого над ней экрана (`Pop(result)`): [takeResult] отдаёт его один раз
   * и очищает. Вызывает `strata-screen` при показе экрана.
   */
  public fun interface NavigationResultReceiver {

      public fun takeResult(): NavigationResult?
  }
  ```
  `M/holder/NavigationHolder.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.holder

  import io.github.nakulov.strata.navigation.NavigationResult
  import io.github.nakulov.strata.navigation.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.command.BackReducer
  import io.github.nakulov.strata.navigation.command.CommandReducer
  import io.github.nakulov.strata.navigation.command.CommandResult
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.command.Reduction
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.tree.NavigationState
  import io.github.nakulov.strata.navigation.tree.NavigationStateCodec
  import io.github.nakulov.strata.navigation.tree.StackAddress
  import io.github.nakulov.strata.navigation.tree.StackTarget
  import kotlinx.coroutines.flow.MutableStateFlow
  import kotlinx.coroutines.flow.StateFlow
  import kotlinx.coroutines.flow.asStateFlow
  import kotlinx.coroutines.flow.update

  /**
   * Держатель дерева навигации Activity или окна: [state] — дерево только на чтение, [execute] — команда приложения
   * корневому стеку (ссылка, уведомление), [back] — «назад» по активному пути. Создаётся `navigationHolder(owner, …)`
   * или `rememberNavigationHolder(…)`, рисует его `StrataNavHost`; экран получает `Navigator` своей записи.
   */
  public class NavigationHolder internal constructor(
      internal val screens: Screens,
      initialState: NavigationState,
      private val commandReducer: CommandReducer,
      private val backReducer: BackReducer,
      private val codec: NavigationStateCodec,
      private val logger: StrataNavigationLogger,
  ) {

      /** Дерево навигации; меняется только командами. */
      public val state: StateFlow<NavigationState>

      private val mutableState = MutableStateFlow(initialState)

      // state объявлен выше приватного поля (KT-CLASS-5), а строится из него — присваивается после инициализации.
      init {
          state = mutableState.asStateFlow()
      }

      /** Команда приложения корневому стеку: ссылка, уведомление, сброс стека после выхода из аккаунта. */
      public fun execute(command: NavigationCommand): CommandResult {
          return update { current ->
              commandReducer.reduceAt(StackTarget(state = current, address = StackAddress.Root), command)
          }
      }

      /** «Назад» по активному пути: снимает верхнюю запись или возвращает на стартовую вкладку. */
      public fun back(): CommandResult {
          return update { current -> backReducer.back(current) }
      }

      internal fun createNavigator(entryId: String): Navigator {
          return Navigator { command ->
              update { current ->
                  commandReducer.reduceFrom(
                      current,
                      entryId,
                      command,
                  )
              }
          }
      }

      internal fun createResultReceiver(entryId: String): NavigationResultReceiver {
          return NavigationResultReceiver { takeResult(entryId) }
      }

      internal fun encodeState(state: NavigationState): String {
          return codec.encode(state)
      }

      private fun takeResult(entryId: String): NavigationResult? {
          var result: NavigationResult? = null
          mutableState.update { current ->
              val taken = current.findEntry(entryId)
                  ?.result
              result = taken
              if (taken == null) current else clearResult(current, entryId)
          }
          return result
      }

      private fun clearResult(state: NavigationState, entryId: String): NavigationState {
          return state.withEntry(entryId) { entry -> entry.copy(result = null) }
      }

      // Чистая функция допускает повтор: при гонке update применяет команду заново к новому дереву.
      private fun update(reductionFunction: (NavigationState) -> Reduction): CommandResult {
          lateinit var reduction: Reduction
          mutableState.update { current ->
              val reduced = reductionFunction(current)
              reduction = reduced
              when (reduced) {
                  is Reduction.Applied -> reduced.state
                  is Reduction.Rejected -> current
              }
          }
          return publish(reduction)
      }

      private fun publish(reduction: Reduction): CommandResult {
          return when (reduction) {
              is Reduction.Applied -> {
                  reduction.warnings.forEach { warning -> logger.warn(warning) }
                  CommandResult.Executed
              }

              is Reduction.Rejected -> {
                  logger.warn(reduction.warning)
                  CommandResult.NotExecuted
              }
          }
      }
  }
  ```
  `M/holder/CreateNavigationHolder.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.holder

  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.UuidSupplier
  import io.github.nakulov.strata.navigation.command.BackReducer
  import io.github.nakulov.strata.navigation.command.CommandReducer
  import io.github.nakulov.strata.navigation.command.EntryFactory
  import io.github.nakulov.strata.navigation.command.PopReducer
  import io.github.nakulov.strata.navigation.command.PushReducer
  import io.github.nakulov.strata.navigation.command.TabReducer
  import io.github.nakulov.strata.navigation.createPlatformLogger
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.tree.NavigationState
  import io.github.nakulov.strata.navigation.tree.NavigationStateCodec

  internal fun createNavigationHolder(
      screens: Screens,
      start: Route,
      savedText: String?,
      logger: StrataNavigationLogger = createPlatformLogger(),
      idSupplier: () -> String = UuidSupplier(),
  ): NavigationHolder {
      val entryFactory = EntryFactory(screens, idSupplier)
      val popReducer = PopReducer(screens)
      val codec = NavigationStateCodec(screens.serializersModule)
      val initialState = savedText?.let { text -> codec.decode(text) }
          ?: NavigationState(root = listOf(entryFactory.createEntry(start)))
      return NavigationHolder(
          screens = screens,
          initialState = initialState,
          commandReducer = CommandReducer(
              pushReducer = PushReducer(entryFactory),
              popReducer = popReducer,
              tabReducer = TabReducer(),
          ),
          backReducer = BackReducer(popReducer),
          codec = codec,
          logger = logger,
      )
  }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*NavigationHolderSpec*' --tests '*CreateNavigationHolderSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:updateLegacyAbi`, затем `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] Покрытие: порог `coverageMinBound` поднят до замера с округлением вниз (замер строк 94,2% — порог 94)
- [x] Что даёт этот PR — держатель применяет команды приложения и записи, «назад», пишет предупреждения в лог модуля, отдаёт результат записи один раз, создаётся со стартом или из сохранённого дерева — проверено
- [x] Крайние случаи обработаны: отказ команды не меняет дерево, повторный `takeResult` — `null`

## PR 7: держатель у владельца
**Объём:** `M/holder/` (3), `M/StrataNavigationTestApi.kt`, `M/host/RememberNavigationHolder.kt`, тесты (6), `.api` (2); ≈ 13 файлов

### Задача 14: служебная ViewModel
- Создать: `M/holder/NavigationHolderViewModel.kt`
- Создать: `DT/holder/NavigationHolderViewModelSpec.kt`, `NavigationHolderViewModelSpecData.kt` — на десктопе: `SavedStateHandle` на Android работает через `Bundle`, а в host-тестах Android API не подменён

- [x] 1. Тест: `DT/holder/NavigationHolderViewModelSpecData.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.holder

  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.screen.screen
  import io.github.nakulov.strata.navigation.tree.NavigationState
  import io.github.nakulov.strata.navigation.tree.StackEntry

  const val VIEW_MODEL_STATE_KEY = "io.github.nakulov.strata.navigation.state"
  const val VIEW_MODEL_ITEM_KEY = 7L
  const val VIEW_MODEL_HOME_ID = "home"
  const val VIEW_MODEL_ITEM_ID = "item"
  const val VIEW_MODEL_TWO_ENTRIES =
      """{"root":[{"id":"$VIEW_MODEL_HOME_ID","route":{"type":"home"}},""" +
          """{"id":"$VIEW_MODEL_ITEM_ID","route":{"type":"item","id":7}}]}"""
  const val VIEW_MODEL_ONE_ENTRY = """{"root":[{"id":"$VIEW_MODEL_HOME_ID","route":{"type":"home"}}]}"""

  fun makeViewModelScreens(): Screens {
      return Screens(setOf(screen<TestRoute.Home> { _ -> }, screen<TestRoute.Item> { _ -> }))
  }

  fun makeViewModelTwoEntriesState(): NavigationState {
      return NavigationState(
          root = listOf(
              StackEntry(id = VIEW_MODEL_HOME_ID, route = TestRoute.Home),
              StackEntry(id = VIEW_MODEL_ITEM_ID, route = TestRoute.Item(id = VIEW_MODEL_ITEM_KEY)),
          ),
      )
  }
  ```
  `DT/holder/NavigationHolderViewModelSpec.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.holder

  import androidx.lifecycle.SavedStateHandle
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.kotest.assertions.json.shouldEqualJson
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.nulls.shouldNotBeNull
  import io.mockk.mockk
  import kotlinx.coroutines.Dispatchers
  import kotlinx.coroutines.test.UnconfinedTestDispatcher
  import kotlinx.coroutines.test.resetMain
  import kotlinx.coroutines.test.setMain

  class NavigationHolderViewModelSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // viewModelScope работает на Dispatchers.Main — в тесте главного потока нет.
      Dispatchers.setMain(UnconfinedTestDispatcher())
      afterSpec { Dispatchers.resetMain() }

      val handle = SavedStateHandle(mapOf(VIEW_MODEL_STATE_KEY to VIEW_MODEL_TWO_ENTRIES))
      val viewModel = NavigationHolderViewModel(
          handle = handle,
          screens = makeViewModelScreens(),
          start = TestRoute.Home,
          logger = mockk<StrataNavigationLogger>(relaxUnitFun = true),
      )

      shouldReturnTest(expected = makeViewModelTwoEntriesState()) {
          viewModel.holder
              .state
              .value
      }
      given(name = "команда после восстановления") {
          `when` {
              viewModel.holder
                  .execute(NavigationCommand.Pop())
              then {
                  handle.get<String>(VIEW_MODEL_STATE_KEY)
                      .shouldNotBeNull() shouldEqualJson VIEW_MODEL_ONE_ENTRY
              }
          }
      }
  })
  ```
- [x] 2. Минимальный код: `M/holder/NavigationHolderViewModel.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.holder

  import androidx.lifecycle.SavedStateHandle
  import androidx.lifecycle.ViewModel
  import androidx.lifecycle.viewModelScope
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.screen.Screens
  import kotlinx.coroutines.flow.launchIn
  import kotlinx.coroutines.flow.onEach

  private const val STATE_KEY = "io.github.nakulov.strata.navigation.state"

  // ViewModel у владельца (Activity, окно) — держатель переживает поворот; дерево — строкой в SavedStateHandle на случай
  // убийства процесса.
  internal class NavigationHolderViewModel(
      handle: SavedStateHandle,
      screens: Screens,
      start: Route,
      logger: StrataNavigationLogger,
  ) : ViewModel() {

      val holder: NavigationHolder = createNavigationHolder(
          screens = screens,
          start = start,
          savedText = handle.get<String>(STATE_KEY),
          logger = logger,
      )

      // Сбор StateFlow пишет последнее дерево последним — в handle всегда текущее, даже при гонке команд.
      init {
          holder.state
              .onEach { state -> handle[STATE_KEY] = holder.encodeState(state) }
              .launchIn(viewModelScope)
      }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*NavigationHolderViewModelSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 15: `navigationHolder`, `rememberNavigationHolder`, держатель для тестов
Проверка 7 прототипа: `LocalViewModelStoreOwner` с `SavedStateRegistry` есть в композиции десктопа (`runComposeUiTest`); окно `Window` — ручная проверка sample. Красная — запасной путь из груминга: владелец окна создаётся в `navigationHolder`, ⚠️ в «Прогресс», вопрос пользователю.
- Создать: `M/holder/NavigationHolderProvider.kt`, `M/holder/DetachedNavigationHolder.kt`, `M/StrataNavigationTestApi.kt`, `M/host/RememberNavigationHolder.kt`
- Создать: `T/holder/DetachedNavigationHolderSpec.kt`, `DT/host/HostEvents.kt`, `DT/host/RememberNavigationHolderSpec.kt`, `RememberNavigationHolderSpecData.kt`

- [x] 1. Тест: `T/holder/DetachedNavigationHolderSpec.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.holder

  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.strata.navigation.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.StrataNavigationTestApi
  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.command.CommandResult
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.screen.screen
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.mockk

  @OptIn(StrataNavigationTestApi::class)
  class DetachedNavigationHolderSpec : BehaviorSpec({
      val screens = Screens(setOf(screen<TestRoute.Home> { _ -> }, screen<TestRoute.Picker> { _ -> }))
      val logger = mockk<StrataNavigationLogger>(relaxUnitFun = true)

      shouldReturnTest(expected = CommandResult.Executed) {
          createDetachedNavigationHolder(
              screens,
              TestRoute.Home,
              logger,
          )
              .execute(NavigationCommand.Push(route = TestRoute.Picker))
      }
  })
  ```
  `DT/host/HostEvents.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import io.github.nakulov.strata.navigation.command.CommandResult

  interface HostEvents {

      fun onBack(result: CommandResult)
  }
  ```
  `DT/host/RememberNavigationHolderSpecData.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.screen.screen

  fun makeRememberScreens(): Screens {
      return Screens(setOf(screen<TestRoute.Home> { _ -> }))
  }
  ```
  `DT/host/RememberNavigationHolderSpec.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.runtime.LaunchedEffect
  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.runComposeUiTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.command.CommandResult
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.mockk
  import io.mockk.verifySequence

  @OptIn(ExperimentalTestApi::class)
  class RememberNavigationHolderSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val events = mockk<HostEvents>(relaxUnitFun = true)
      val logger = mockk<StrataNavigationLogger>(relaxUnitFun = true)

      given(name = "держатель владельца композиции") {
          `when` {
              runComposeUiTest {
                  setContent {
                      val holder = rememberNavigationHolder(
                          makeRememberScreens(),
                          TestRoute.Home,
                          logger,
                      )
                      LaunchedEffect(holder) { events.onBack(holder.back()) }
                  }
                  waitForIdle()
              }
              then {
                  verifySequence { events.onBack(CommandResult.NotExecuted) }
              }
          }
      }
  })
  ```
- [x] 2. Минимальный код: `M/StrataNavigationTestApi.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation

  /**
   * Согласие на держатель без владельца — только для тестов (`strata-navigation-test`): он не переживает поворот
   * и убийство процесса.
   */
  @RequiresOptIn(
      message = "Держатель без владельца — только для тестов: не переживает поворот и убийство процесса",
      level = RequiresOptIn.Level.ERROR,
  )
  @Retention(AnnotationRetention.BINARY)
  @Target(AnnotationTarget.FUNCTION)
  public annotation class StrataNavigationTestApi
  ```
  `M/holder/DetachedNavigationHolder.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.holder

  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.StrataNavigationTestApi
  import io.github.nakulov.strata.navigation.screen.Screens

  /**
   * Держатель без владельца — для тестов: команды, «назад», результат — как у рабочего, без сохранения дерева;
   * [logger] — мок в тесте.
   */
  @StrataNavigationTestApi
  public fun createDetachedNavigationHolder(
      screens: Screens,
      start: Route,
      logger: StrataNavigationLogger,
  ): NavigationHolder {
      return createNavigationHolder(
          screens = screens,
          start = start,
          savedText = null,
          logger = logger,
      )
  }
  ```
  `M/holder/NavigationHolderProvider.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.holder

  import androidx.lifecycle.ViewModelProvider
  import androidx.lifecycle.ViewModelStoreOwner
  import androidx.lifecycle.createSavedStateHandle
  import androidx.lifecycle.viewmodel.initializer
  import androidx.lifecycle.viewmodel.viewModelFactory
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.createPlatformLogger
  import io.github.nakulov.strata.navigation.screen.Screens

  /**
   * Держатель дерева навигации владельца [owner] — Activity или окна: переживает поворот, дерево — убийство процесса.
   * Владелец даёт и `SavedStateRegistry` (`HasDefaultViewModelProviderFactory` с `SavedStateRegistryOwner`), иначе
   * `createSavedStateHandle` бросит исключение — голый `ViewModelStoreOwner` не подходит. [screens] нужны всегда —
   * по ним проверяются переходы и читается сохранённое дерево; [start] — только при первом создании, при
   * восстановлении берётся сохранённое дерево; [logger] — куда держатель пишет предупреждения, по умолчанию —
   * лог платформы. Вне композиции — для ссылок в `onNewIntent` и уведомлений; в композиции — `rememberNavigationHolder`.
   */
  public fun navigationHolder(
      owner: ViewModelStoreOwner,
      screens: Screens,
      start: Route,
      logger: StrataNavigationLogger = createPlatformLogger(),
  ): NavigationHolder {
      val factory = viewModelFactory {
          initializer {
              NavigationHolderViewModel(
                  handle = createSavedStateHandle(),
                  screens = screens,
                  start = start,
                  logger = logger,
              )
          }
      }
      return ViewModelProvider.create(owner, factory)
          .get(NavigationHolderViewModel::class)
          .holder
  }
  ```
  `M/host/RememberNavigationHolder.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.remember
  import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.createPlatformLogger
  import io.github.nakulov.strata.navigation.holder.NavigationHolder
  import io.github.nakulov.strata.navigation.holder.navigationHolder
  import io.github.nakulov.strata.navigation.screen.Screens

  private const val NO_OWNER = "Нет LocalViewModelStoreOwner: держатель навигации создаётся в Activity или окне"

  /** Держатель дерева навигации владельца композиции — Activity или окна; см. [navigationHolder]. */
  @Composable
  public fun rememberNavigationHolder(
      screens: Screens,
      start: Route,
      logger: StrataNavigationLogger = createPlatformLogger(),
  ): NavigationHolder {
      val owner = checkNotNull(LocalViewModelStoreOwner.current) { NO_OWNER }
      return remember(owner) {
          navigationHolder(
              owner = owner,
              screens = screens,
              start = start,
              logger = logger,
          )
      }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*DetachedNavigationHolderSpec*' --tests '*RememberNavigationHolderSpec*'` — `BUILD SUCCESSFUL`; `Нет LocalViewModelStoreOwner` — проверка 7 красная, см. описание задачи
- [x] 4. Запустить `./gradlew :strata-navigation:updateLegacyAbi`, затем `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] Покрытие: порог `coverageMinBound` поднят до замера с округлением вниз (замер строк 94,8% — порог 94 уже равен замеру)
- [x] Что даёт этот PR — держатель живёт у владельца и восстанавливает дерево из `SavedStateHandle`, создаётся вне и внутри композиции, для тестов — без владельца за opt-in — проверено
- [x] Крайние случаи обработаны: восстановление из сохранённой строки, запись дерева после команды

## PR 8: хост навигации
**Объём:** `M/screen/DialogPresentation.kt`, `M/host/` (6), тесты (6, из них `HostEvents.kt` — изменить), `.api` (2); ≈ 15 файлов

### Задача 16: диалог
- Создать: `M/screen/DialogPresentation.kt`
- Создать: `DT/screen/DialogPresentationSpec.kt` — на десктопе: `DialogProperties` Android в host-тестах не создать без Robolectric

- [x] 1. Тест: `DT/screen/DialogPresentationSpec.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.screen

  import androidx.compose.ui.window.DialogProperties
  import androidx.navigation3.scene.DialogSceneStrategy
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.kotest.core.spec.style.BehaviorSpec

  class DialogPresentationSpec : BehaviorSpec({
      shouldReturnTest(
          expected = DialogSceneStrategy.dialog(
              DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
          ),
      ) {
          DialogPresentation(isDismissibleOnBack = false, isDismissibleOnClickOutside = false)
              .metadata
      }
  })
  ```
- [x] 2. Минимальный код: `M/screen/DialogPresentation.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.screen

  import androidx.compose.ui.window.DialogProperties
  import androidx.navigation3.scene.DialogSceneStrategy

  /**
   * Экран-диалог поверх предыдущего экрана: [isDismissibleOnBack] — закрывается «назад», [isDismissibleOnClickOutside] —
   * касанием вне диалога. Закрытие снимает запись диалога без результата.
   */
  public data class DialogPresentation(
      public val isDismissibleOnBack: Boolean = true,
      public val isDismissibleOnClickOutside: Boolean = true,
  ) : Presentation {

      override val metadata: Map<String, Any>
          get() = DialogSceneStrategy.dialog(
              DialogProperties(
                  dismissOnBackPress = isDismissibleOnBack,
                  dismissOnClickOutside = isDismissibleOnClickOutside,
              ),
          )
  }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*DialogPresentationSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:updateLegacyAbi`, затем `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 17: `StrataNavHost`
- Создать: `M/host/LocalNavigator.kt`, `M/host/LocalResultReceiver.kt`, `M/host/StrataTransitions.kt`, `M/host/CreateSceneStrategy.kt`, `M/host/HostEntryFactory.kt`, `M/host/StrataNavHost.kt`
- Создать: `DT/host/StrataNavHostSpec.kt`, `StrataNavHostSpecData.kt`, `RouteTestScreen.kt`, `PassSceneStrategy.kt`, `HostBackInput.kt`, `HostBackInputEffect.kt`
- Изменить: `DT/host/HostEvents.kt` — события экрана и стратегии

- [x] 1. Тест: `DT/host/HostEvents.kt` — целиком
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import io.github.nakulov.strata.navigation.NavigationResult
  import io.github.nakulov.strata.navigation.command.CommandResult

  interface HostEvents {

      fun onBack(result: CommandResult)

      fun onResult(result: NavigationResult?)

      fun onExecuted(result: CommandResult)

      fun onShown(label: String, count: Int)

      fun onViewModelCleared(label: String)
  }
  ```
  `DT/host/RouteTestScreen.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.LaunchedEffect
  import androidx.compose.runtime.getValue
  import androidx.compose.runtime.mutableIntStateOf
  import androidx.compose.runtime.saveable.rememberSaveable
  import androidx.compose.runtime.setValue
  import androidx.compose.ui.Modifier
  import androidx.lifecycle.ViewModel
  import androidx.lifecycle.viewmodel.compose.viewModel
  import io.github.nakulov.strata.navigation.command.NavigationCommand

  // Исключение KT-TEST-6: экран теста хоста. По клику забирает результат записи и выполняет команду своим Navigator;
  // при входе в композицию отмечает, в который раз показан (счётчик — rememberSaveable записи); ViewModel записи
  // отмечает очистку. По событиям проверяется, что хост дал экрану его запись и её декораторы.
  @Composable
  fun RouteTestScreen(
      label: String,
      command: NavigationCommand,
      events: HostEvents,
  ) {
      val navigator = LocalNavigator.current
      val receiver = LocalResultReceiver.current
      var shownCount by rememberSaveable { mutableIntStateOf(value = 0) }
      viewModel<ViewModel> {
          object : ViewModel() {
              override fun onCleared() {
                  events.onViewModelCleared(label)
              }
          }
      }
      LaunchedEffect(Unit) {
          shownCount += 1
          events.onShown(label, shownCount)
      }
      BasicText(
          text = label,
          modifier = Modifier.clickable {
              events.onResult(receiver.takeResult())
              events.onExecuted(navigator.execute(command))
          },
      )
  }
  ```
  `DT/host/PassSceneStrategy.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.navigation3.runtime.NavEntry
  import androidx.navigation3.scene.Scene
  import androidx.navigation3.scene.SceneStrategy
  import androidx.navigation3.scene.SceneStrategyScope
  import io.github.nakulov.strata.navigation.Route

  // Исключение KT-KIT-3, согласовано с пользователем 2026-12-13: ручной фейк вместо mockk — число вызовов стратегии
  // зависит от перекомпозиций, поэтому mockk с verifySequence (KT-KIT-4) неприменим.
  // Исключение KT-TEST-6: стратегия запоминает, о скольких записях хост её спросил, и отдаёт решение следующей.
  // Множество, а не счётчик вызовов: хост спрашивает стратегию при каждой перекомпозиции.
  class PassSceneStrategy : SceneStrategy<Route> {

      val requestedSizes: Set<Int>
          get() = receivedSizes.toSet()

      private val receivedSizes = mutableSetOf<Int>()

      override fun SceneStrategyScope<Route>.calculateScene(entries: List<NavEntry<Route>>): Scene<Route>? {
          receivedSizes += entries.size
          return null
      }
  }
  ```
  `DT/host/StrataNavHostSpecData.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import io.github.nakulov.strata.navigation.TestResult
  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.screen.DialogPresentation
  import io.github.nakulov.strata.navigation.screen.ResultType
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.screen.screen

  const val HOST_HOME_LABEL = "Главный"
  const val HOST_ITEM_LABEL = "Элемент"
  const val HOST_PICKER_LABEL = "Выбор"
  const val HOST_ITEM_KEY = 7L
  const val HOST_FIRST_SHOW = 1
  const val HOST_SECOND_SHOW = 2
  const val HOST_ONE_ENTRY = 1

  fun makeHostPickedResult(): TestResult {
      return TestResult.Picked(id = HOST_ITEM_KEY)
  }

  fun makeOpenPickerCommand(): NavigationCommand {
      return NavigationCommand.Push(route = TestRoute.Picker)
  }

  fun makeOpenItemCommand(): NavigationCommand {
      return NavigationCommand.Push(route = TestRoute.Item(id = HOST_ITEM_KEY))
  }

  fun makeOneEntryRequests(): Set<Int> {
      return setOf(HOST_ONE_ENTRY)
  }

  // homeCommand — что открывает главный экран: диалог выбора или полноэкранный элемент.
  fun makeHostScreens(events: HostEvents, homeCommand: NavigationCommand): Screens {
      return Screens(
          setOf(
              screen<TestRoute.Home> { _ ->
                  RouteTestScreen(
                      HOST_HOME_LABEL,
                      homeCommand,
                      events,
                  )
              },
              screen<TestRoute.Item> { _ ->
                  RouteTestScreen(
                      HOST_ITEM_LABEL,
                      NavigationCommand.Pop(),
                      events,
                  )
              },
              screen<TestRoute.Picker>(
                  presentation = DialogPresentation(),
                  result = ResultType.of<TestResult>(),
              ) { _ ->
                  RouteTestScreen(
                      HOST_PICKER_LABEL,
                      NavigationCommand.Pop(result = makeHostPickedResult()),
                      events,
                  )
              },
          ),
      )
  }
  ```
  `DT/host/StrataNavHostSpec.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.ui.geometry.Offset
  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.click
  import androidx.compose.ui.test.isRoot
  import androidx.compose.ui.test.onFirst
  import androidx.compose.ui.test.onNodeWithText
  import androidx.compose.ui.test.performClick
  import androidx.compose.ui.test.performTouchInput
  import androidx.compose.ui.test.runComposeUiTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.StrataNavigationTestApi
  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.command.CommandResult
  import io.github.nakulov.strata.navigation.holder.createDetachedNavigationHolder
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.shouldBe
  import io.mockk.excludeRecords
  import io.mockk.mockk
  import io.mockk.verifySequence

  @OptIn(ExperimentalTestApi::class, StrataNavigationTestApi::class)
  class StrataNavHostSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val events = mockk<HostEvents>(relaxUnitFun = true)
      val pickerScreens = makeHostScreens(events, makeOpenPickerCommand())
      val itemScreens = makeHostScreens(events, makeOpenItemCommand())
      val logger = mockk<StrataNavigationLogger>(relaxUnitFun = true)
      val pickerHolder = createDetachedNavigationHolder(
          pickerScreens,
          TestRoute.Home,
          logger,
      )
      val itemHolder = createDetachedNavigationHolder(
          itemScreens,
          TestRoute.Home,
          logger,
      )
      val backInput = HostBackInput()

      given(name = "экран открывает диалог и забирает его результат") {
          excludeRecords {
              events.equals(any())
              events.onShown(any(), any())
              events.onViewModelCleared(any())
          }
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(pickerHolder) }
                  onNodeWithText(HOST_HOME_LABEL).performClick()
                  onNodeWithText(HOST_PICKER_LABEL).performClick()
                  onNodeWithText(HOST_HOME_LABEL).performClick()
              }
              then {
                  verifySequence {
                      events.onResult(result = null)
                      events.onExecuted(CommandResult.Executed)
                      events.onResult(result = null)
                      events.onExecuted(CommandResult.Executed)
                      events.onResult(makeHostPickedResult())
                      events.onExecuted(CommandResult.Executed)
                  }
              }
          }
      }
      given(name = "Esc над полноэкранной записью — «назад» NavDisplay") {
          excludeRecords {
              events.equals(any())
              events.onResult(any())
              events.onExecuted(any())
          }
          `when` {
              runComposeUiTest {
                  setContent {
                      HostBackInputEffect(backInput)
                      StrataNavHost(itemHolder)
                  }
                  onNodeWithText(HOST_HOME_LABEL).performClick()
                  waitForIdle()
                  backInput.back()
                  waitForIdle()
              }
              then {
                  verifySequence {
                      events.onShown(label = HOST_HOME_LABEL, count = HOST_FIRST_SHOW)
                      events.onShown(label = HOST_ITEM_LABEL, count = HOST_FIRST_SHOW)
                      events.onShown(label = HOST_HOME_LABEL, count = HOST_SECOND_SHOW)
                      events.onViewModelCleared(HOST_ITEM_LABEL)
                  }
              }
          }
      }
      given(name = "диалог закрыт касанием вне него") {
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(pickerHolder) }
                  onNodeWithText(HOST_HOME_LABEL).performClick()
                  waitForIdle()
                  onAllNodes(isRoot())
                      .onFirst()
                      .performTouchInput { click(position = Offset.Zero) }
                  waitForIdle()
                  then {
                      onNodeWithText(HOST_PICKER_LABEL).assertDoesNotExist()
                  }
              }
          }
      }
      given(name = "диалог закрыт по Esc") {
          `when` {
              runComposeUiTest {
                  setContent {
                      HostBackInputEffect(backInput)
                      StrataNavHost(pickerHolder)
                  }
                  onNodeWithText(HOST_HOME_LABEL).performClick()
                  waitForIdle()
                  backInput.back()
                  waitForIdle()
                  then {
                      onNodeWithText(HOST_PICKER_LABEL).assertDoesNotExist()
                  }
              }
          }
      }
      given(name = "своя стратегия показа") {
          val strategy = PassSceneStrategy()
          `when` {
              runComposeUiTest {
                  setContent {
                      StrataNavHost(
                          holder = pickerHolder,
                          sceneStrategies = listOf(strategy),
                      )
                  }
                  waitForIdle()
              }
              then {
                  strategy.requestedSizes shouldBe makeOneEntryRequests()
              }
          }
      }
  })
  ```
  `DT/host/HostBackInput.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.navigationevent.NavigationEventInput

  /** «Назад» платформы для теста: `runComposeUiTest` не передаёт Esc в диспетчер, вход отправляет «назад» напрямую. */
  class HostBackInput : NavigationEventInput() {

      fun back() {
          dispatchOnBackCompleted()
      }
  }
  ```
  `DT/host/HostBackInputEffect.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.DisposableEffect
  import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner

  /** Подключает [input] к диспетчеру «назад» композиции на время её жизни. */
  @Composable
  fun HostBackInputEffect(input: HostBackInput) {
      val owner = checkNotNull(LocalNavigationEventDispatcherOwner.current) { "Нет владельца диспетчера «назад»" }
      val dispatcher = owner.navigationEventDispatcher
      DisposableEffect(dispatcher, input) {
          dispatcher.addInput(input)
          onDispose { dispatcher.removeInput(input) }
      }
  }
  ```
  Esc на десктопе — «назад» платформы: `ComposeScene` отдаёт его в `NavigationEventDispatcher`, его слушают `NavDisplay` и `Dialog` (`Dialog.skiko.kt` CMP 1.13: `OnBackClickEventHandler` → `onDismissRequest`). `runComposeUiTest` не передаёт клавишу в диспетчер, поэтому тест шлёт «назад» напрямую: `HostBackInput` (`NavigationEventInput`) добавляется в диспетчер композиции `HostBackInputEffect`, `backInput.back()` вызывает `dispatchOnBackCompleted()`. Порядок `onShown(Главный, 2)` раньше `onViewModelCleared(Элемент)` — из проверки 2 прототипа: ViewModel очищается после анимации выхода.
- [x] 2. Минимальный код: `M/host/LocalNavigator.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.runtime.ProvidableCompositionLocal
  import androidx.compose.runtime.staticCompositionLocalOf
  import io.github.nakulov.strata.navigation.holder.Navigator

  private const val NO_NAVIGATOR = "Нет LocalNavigator: Navigator записи даёт StrataNavHost — экран вызван вне хоста"

  /**
   * `Navigator` записи, которую рисует `StrataNavHost`: экран берёт его `LocalNavigator.current`; тест экрана
   * подставляет `RecordingNavigator` из `strata-navigation-test`.
   */
  public val LocalNavigator: ProvidableCompositionLocal<Navigator> = staticCompositionLocalOf { error(NO_NAVIGATOR) }
  ```
  `M/host/LocalResultReceiver.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.runtime.ProvidableCompositionLocal
  import androidx.compose.runtime.staticCompositionLocalOf
  import io.github.nakulov.strata.navigation.holder.NavigationResultReceiver

  private const val NO_RECEIVER =
      "Нет LocalResultReceiver: приём результата записи даёт StrataNavHost — экран вызван вне хоста"

  /** Приём результата записи, которую рисует `StrataNavHost`: `LocalResultReceiver.current.takeResult()`. */
  public val LocalResultReceiver: ProvidableCompositionLocal<NavigationResultReceiver> =
      staticCompositionLocalOf { error(NO_RECEIVER) }
  ```
  `M/host/StrataTransitions.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.animation.AnimatedContentTransitionScope
  import androidx.compose.animation.ContentTransform
  import androidx.compose.animation.core.tween
  import androidx.compose.animation.fadeIn
  import androidx.compose.animation.fadeOut
  import androidx.compose.animation.togetherWith

  private const val FADE_MILLIS = 300

  /**
   * Переходы `StrataNavHost`: [forwardFunction] — вперёд, [backwardFunction] — назад, [predictiveBackFunction] — жест
   * predictive back (вход — край экрана, с которого начат жест). По умолчанию — [default], растворение.
   */
  public class StrataTransitions(
      public val forwardFunction: AnimatedContentTransitionScope<*>.() -> ContentTransform,
      public val backwardFunction: AnimatedContentTransitionScope<*>.() -> ContentTransform,
      public val predictiveBackFunction: AnimatedContentTransitionScope<*>.(swipeEdge: Int) -> ContentTransform,
  ) {

      public companion object {

          /** Растворение старого экрана в новом во все стороны. */
          public val default: StrataTransitions = StrataTransitions(
              forwardFunction = { createFade() },
              backwardFunction = { createFade() },
              predictiveBackFunction = { _ -> createFade() },
          )

          private fun createFade(): ContentTransform {
              val enter = fadeIn(animationSpec = tween(durationMillis = FADE_MILLIS))
              val exit = fadeOut(animationSpec = tween(durationMillis = FADE_MILLIS))
              return enter togetherWith exit
          }
      }
  }
  ```
  `M/host/CreateSceneStrategy.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.navigation3.scene.DialogSceneStrategy
  import androidx.navigation3.scene.SceneStrategy
  import io.github.nakulov.strata.navigation.Route

  // Диалог — первым: запись с метаданными диалога показывается поверх при любых своих стратегиях; остальное —
  // стратегии приложения по порядку, затем экран целиком (стратегия NavDisplay по умолчанию).
  internal fun createSceneStrategy(strategies: List<SceneStrategy<Route>>): SceneStrategy<Route> {
      val dialogStrategy: SceneStrategy<Route> = DialogSceneStrategy()
      return strategies.fold(dialogStrategy) { combined, strategy -> combined then strategy }
  }
  ```
  `M/host/HostEntryFactory.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.runtime.CompositionLocalProvider
  import androidx.navigation3.runtime.NavEntry
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.holder.NavigationHolder
  import io.github.nakulov.strata.navigation.tree.StackEntry

  // Ключ Nav3 — маршрут, contentKey — id записи: равные маршруты — разные записи со своими ViewModel и
  // rememberSaveable. Результат в ключ не входит — его появление не выглядит для Nav3 новой записью.
  internal class HostEntryFactory(
      private val holder: NavigationHolder,
  ) {

      fun createNavEntry(entry: StackEntry): NavEntry<Route> {
          val screens = holder.screens
          val factory = screens.requireFactory(entry.route)
          val presentation = factory.presentation
          val navigator = holder.createNavigator(entry.id)
          val receiver = holder.createResultReceiver(entry.id)
          return NavEntry(
              key = entry.route,
              contentKey = entry.id,
              metadata = presentation.metadata,
          ) { route ->
              CompositionLocalProvider(
                  LocalNavigator provides navigator,
                  LocalResultReceiver provides receiver,
              ) {
                  factory.RouteContent(route)
              }
          }
      }
  }
  ```
  `M/host/StrataNavHost.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.collectAsState
  import androidx.compose.runtime.getValue
  import androidx.compose.runtime.remember
  import androidx.compose.ui.Modifier
  import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
  import androidx.navigation3.runtime.rememberDecoratedNavEntries
  import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
  import androidx.navigation3.scene.SceneStrategy
  import androidx.navigation3.ui.NavDisplay
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.holder.NavigationHolder

  /**
   * Рисует дерево навигации [holder]: видимые записи — через Navigation 3, у каждой — свои ViewModel и
   * `rememberSaveable`. «Назад» и predictive back — `holder.back()`; на корне «назад» уходит платформе.
   * [sceneStrategies] — свои стратегии показа после диалога, [transitions] — переходы.
   */
  @Composable
  public fun StrataNavHost(
      holder: NavigationHolder,
      modifier: Modifier = Modifier,
      sceneStrategies: List<SceneStrategy<Route>> = emptyList(),
      transitions: StrataTransitions = StrataTransitions.default,
  ) {
      val state by holder.state
          .collectAsState()
      val entryFactory = remember(holder) { HostEntryFactory(holder) }
      val visibleEntries = state.getVisibleEntries()
      val navEntries = remember(visibleEntries) {
          visibleEntries.map { entry -> entryFactory.createNavEntry(entry) }
      }
      val sceneStrategy = remember(sceneStrategies) { createSceneStrategy(sceneStrategies) }
      val decoratedEntries = rememberDecoratedNavEntries(
          entries = navEntries,
          entryDecorators = listOf(
              rememberSaveableStateHolderNavEntryDecorator(),
              rememberViewModelStoreNavEntryDecorator(),
          ),
      )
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
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*StrataNavHostSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:updateLegacyAbi`, затем `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] Покрытие: порог `coverageMinBound` поднят до замера с округлением вниз
- [x] Что даёт этот PR — `StrataNavHost` рисует дерево держателя: экран получает `Navigator` и результат своей записи, диалог — поверх экрана, свои стратегии показа подключаются — проверено
- [x] Крайние случаи обработаны: «назад» платформы (Esc) через `NavDisplay`, закрытие диалога касанием вне и по Esc, `rememberSaveable` экрана под снятой записью, очистка ViewModel снятой записи, результат после закрытия диалога, повторный приём — `null`

## PR 9: тестовый артефакт и README
**Объём:** `settings.gradle.kts`, `strata-navigation-test/` (сборка, 2 файла кода, 4 теста, `.api` 2), `strata-navigation/README.md`; ≈ 11 файлов

### Задача 18: `strata-navigation-test`
Пути: `NT/` — `strata-navigation-test/src/commonMain/kotlin/io/github/nakulov/strata/navigation/test/`, `NTT/` — `strata-navigation-test/src/commonTest/kotlin/io/github/nakulov/strata/navigation/test/`.
- Изменить: `settings.gradle.kts` — `include(":strata-navigation-test")` после `include(":strata-navigation")`
- Создать: `strata-navigation-test/build.gradle.kts`
- Создать: `NT/RecordingNavigator.kt`, `NT/TestNavigationHolder.kt`
- Создать: `NTT/RecordingNavigatorSpec.kt`, `NTT/RecordingNavigatorSpecData.kt`, `NTT/TestNavigationHolderSpec.kt`, `NTT/SampleRoute.kt`
- Создать: `strata-navigation-test/api/desktop/strata-navigation-test.api`, `api/android/strata-navigation-test.api` — порождённые

- [x] 1. Сборка: `settings.gradle.kts` — после `include(":strata-navigation")`:
  ```kotlin
  include(":strata-navigation-test")
  ```
  `strata-navigation-test/build.gradle.kts`:
  ```kotlin
  plugins {
      alias(libs.plugins.strata.library)
      // Тесты объявляют экраны (@Composable-лямбды) и маршруты (@Serializable).
      alias(libs.plugins.kotlin.compose)
      alias(libs.plugins.kotlin.serialization)
  }

  kotlin {
      sourceSets {
          commonMain.dependencies {
              api(projects.strataNavigation)
          }
          commonTest.dependencies {
              implementation(libs.mockk)
          }
      }
  }

  // Тестовые source set'ы KMP (`commonTest`, `desktopTest`) не попадают под маску `**/test/**` стандарта.
  detekt {
      config.from(rootProject.file("detekt-project.yml"))
  }

  // Порог — замер (KT-TEST-7): поднимается, не снижается.
  standards {
      coverageMinBound = 100
  }
  ```
- [x] 2. Тест: `NTT/SampleRoute.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.test

  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  @Serializable
  sealed interface SampleRoute : Route {

      @Serializable
      @SerialName("first")
      data object First : SampleRoute

      @Serializable
      @SerialName("second")
      data object Second : SampleRoute
  }
  ```
  `NTT/RecordingNavigatorSpec.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.test

  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.command.CommandResult
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.shouldBe

  class RecordingNavigatorSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      given(name = "навигатор по умолчанию") {
          val navigator = RecordingNavigator()
          `when` {
              val result = navigator.execute(NavigationCommand.Pop())
              then {
                  result shouldBe CommandResult.Executed
                  navigator.commands shouldBe makeRecordedPops()
              }
          }
      }
      shouldReturnTest(expected = CommandResult.NotExecuted) {
          RecordingNavigator(resultFunction = { _ -> CommandResult.NotExecuted })
              .execute(NavigationCommand.Pop())
      }
  })
  ```
  `NTT/RecordingNavigatorSpecData.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.test

  import io.github.nakulov.strata.navigation.command.NavigationCommand

  fun makeRecordedPops(): List<NavigationCommand> {
      return listOf(NavigationCommand.Pop())
  }
  ```
  `NTT/TestNavigationHolderSpec.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.test

  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.strata.navigation.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.command.CommandResult
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.screen.screen
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.mockk

  class TestNavigationHolderSpec : BehaviorSpec({
      val screens = Screens(setOf(screen<SampleRoute.First> { _ -> }, screen<SampleRoute.Second> { _ -> }))
      val logger = mockk<StrataNavigationLogger>(relaxUnitFun = true)

      shouldReturnTest(expected = CommandResult.Executed) {
          testNavigationHolder(
              screens,
              SampleRoute.First,
              logger,
          )
              .execute(NavigationCommand.Push(route = SampleRoute.Second))
      }
  })
  ```
- [x] 3. Минимальный код: `NT/RecordingNavigator.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.test

  import io.github.nakulov.strata.navigation.command.CommandResult
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.holder.Navigator

  /**
   * Тестовый двойник [Navigator] для экрана: записывает команды в [commands] (снимок на момент чтения) и отвечает
   * [resultFunction] — по умолчанию `Executed`. Подставляется через `LocalNavigator provides RecordingNavigator()`.
   */
  public class RecordingNavigator(
      private val resultFunction: (NavigationCommand) -> CommandResult = { _ -> CommandResult.Executed },
  ) : Navigator {

      public val commands: List<NavigationCommand>
          get() = receivedCommands.toList()

      private val receivedCommands = mutableListOf<NavigationCommand>()

      override fun execute(command: NavigationCommand): CommandResult {
          receivedCommands += command
          return resultFunction(command)
      }
  }
  ```
  `NT/TestNavigationHolder.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.test

  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.StrataNavigationTestApi
  import io.github.nakulov.strata.navigation.holder.NavigationHolder
  import io.github.nakulov.strata.navigation.holder.createDetachedNavigationHolder
  import io.github.nakulov.strata.navigation.screen.Screens

  /**
   * Держатель для теста навигации без Activity и окна: команды, «назад», результат — как у рабочего; дерево не
   * сохраняется. Для `StrataNavHost` в UI-тесте и проверки переходов.
   */
  @OptIn(StrataNavigationTestApi::class)
  public fun testNavigationHolder(
      screens: Screens,
      start: Route,
      logger: StrataNavigationLogger,
  ): NavigationHolder {
      return createDetachedNavigationHolder(
          screens,
          start,
          logger,
      )
  }
  ```
- [x] 4. Запустить `./gradlew :strata-navigation-test:desktopTest` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-navigation-test:updateLegacyAbi`, затем `./gradlew :strata-navigation-test:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — сборка, тест и код вместе

### Задача 19: README модуля
- Создать: `strata-navigation/README.md`

Тест: не применим — документация без логики; проверка — код примеров совпадает с API задач 3–18.

- [x] 1. `strata-navigation/README.md`:
  ````markdown
  # strata-navigation

  Навигация Strata на Navigation 3: дерево навигации — данные, команды — данные, держатель дерева живёт у Activity
  или окна и переживает поворот и убийство процесса.

  ## Маршруты и экраны

  Маршрут — `@Serializable` класс, реализующий `Route`; `@SerialName` — у каждого:

  ```kotlin
  @Serializable
  sealed interface AppRoute : Route {

      @Serializable
      @SerialName("list")
      data object List : AppRoute

      @Serializable
      @SerialName("item")
      data class Item(
          @SerialName("id")
          val id: Long,
      ) : AppRoute

      @Serializable
      @SerialName("color_picker")
      data object ColorPicker : AppRoute
  }
  ```

  Экраны регистрируются в `Screens`; повтор маршрута — ошибка при создании:

  ```kotlin
  val screens = Screens(
      setOf(
          screen<AppRoute.List> { _ -> ListScreen() },
          screen<AppRoute.Item> { route -> ItemScreen(route.id) },
          screen<AppRoute.ColorPicker>(
              presentation = DialogPresentation(),
              result = ResultType.of<ColorResult>(),
          ) { _ -> ColorPickerScreen() },
      ),
  )
  ```

  Экрану с зависимостями — наследник `ScreenFactory<R>`; через DI — множество фабрик в `Screens`.

  ## Держатель и хост

  ```kotlin
  setContent {
      val holder = rememberNavigationHolder(screens, start = AppRoute.List)
      StrataNavHost(holder)
  }
  ```

  Вне композиции — `navigationHolder(owner = this, screens, start)`: ссылка в `onNewIntent`, уведомление —
  `holder.execute(NavigationCommand.Push(route = AppRoute.Item(id = 7)))`. Держатель один на Activity или окно.

  `start` используется только при первом создании: после поворота и убийства процесса берётся сохранённое дерево,
  другой `start` его не меняет. `screens` нужны всегда — по ним проверяются переходы и читается сохранённое дерево;
  маршрут из сохранённого дерева, которого нет в `screens`, — ошибка при восстановлении.

  `StrataNavHost(holder, modifier, sceneStrategies, transitions)`: свои `SceneStrategy` — после диалога,
  переходы — `StrataTransitions(forwardFunction, backwardFunction, predictiveBackFunction)`, по умолчанию —
  `StrataTransitions.default`.

  ## Команды

  Экран берёт `LocalNavigator.current` и выполняет команды на стеке своей записи:

  | Команда                                   | Что делает                                                       |
  |-------------------------------------------|------------------------------------------------------------------|
  | `Push(route, ifExists)`                   | новая запись; `IfExists` — что делать с равным маршрутом в стеке |
  | `Pop(result)`                             | снять верхнюю запись, результат — записи под ней                 |
  | `Replace(route)`                          | заменить верхнюю запись                                          |
  | `PopTo(routeClass, isInclusive, result)`  | снять записи до маршрута класса                                  |
  | `NewStack(routes)`                        | заменить стек                                                    |
  | `Sequence(commands)`                      | несколько команд как одна: отказ шага — отказ всей               |
  | `OnParent(command)`, `OnRoot(command)`    | команда стеку уровнем выше или корню                             |
  | `SelectTab(tab)`                          | вкладка контейнера                                               |

  `execute` возвращает `CommandResult`: `NotExecuted` — дерево не изменилось (в стеке одна запись, цели нет, экран
  ушёл из стека или над ним открыт другой); причина — в логе держателя (`StrataNavigationLogger`). Выход из
  приложения на `Pop` корня решает вызывающий.

  ## Результат

  Экран объявляет тип результата при регистрации (`result = ResultType.of<ColorResult>()`; несколько — `sealed`
  родитель) и закрывается `Pop(result = ColorResult.Picked(color))`. Экран под ним забирает результат один раз:
  `LocalResultReceiver.current.takeResult()`. Незабранный результат переживает убийство процесса; новый заменяет
  незабранный с предупреждением в лог.

  ## Лог

  Предупреждения — в лог держателя: параметр `logger` у `navigationHolder` и `rememberNavigationHolder`, по умолчанию —
  `Log.w` с тегом `Strata` на Android и `System.err` на десктопе. Свой лог — одной строкой:

  ```kotlin
  val holder = rememberNavigationHolder(
      screens,
      start = AppRoute.List,
      logger = StrataNavigationLogger { message -> appLog.warn(message) },
  )
  ```

  ## Тесты

  `strata-navigation-test`:
  - `RecordingNavigator(resultFunction = …)` — записывает команды экрана: `LocalNavigator provides navigator`;
  - `testNavigationHolder(screens, start, logger)` — держатель без Activity для `StrataNavHost` в UI-тесте; `logger` — мок `StrataNavigationLogger`.
  ````
- [x] 2. Сверить имена в примерах с кодом задач 3–18: `grep -rn "fun navigationHolder\|fun rememberNavigationHolder\|fun StrataNavHost\|fun testNavigationHolder\|class RecordingNavigator" strata-navigation strata-navigation-test` — по одной строке на имя
- [x] 3. Коммит

### Приёмка
- [x] Запустить `./gradlew :strata-navigation-test:check :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — тест экрана подставляет `RecordingNavigator`, UI-тест берёт `testNavigationHolder` без opt-in — проверено
- [x] Крайние случаи обработаны: `RecordingNavigator` отвечает заданным результатом
- [x] Документация: `strata-navigation/README.md`

## PR 10: демо навигации в sample
**Объём:** `sample/app-desktop/` (сборка, 6 файлов кода, тест), `sample/app-android/` (сборка, 5 файлов кода); ≈ 14 файлов — у каждой платформы `Main`/`MainActivity` и `DemoRoute`, `DemoResult`, `DemoScreen`, `DemoScreens`, у десктопа ещё `DemoApp`

Демо в двух sample повторяет один код: общего модуля примеров нет — каталог примеров — задача #11. Экран демо забирает результат кнопкой «Забрать результат»: забор при показе — `strata-screen` (#4).

### Задача 20: демо на десктопе
Пути: `SD/` — `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/`, `SDT/` — `sample/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/app/desktop/`.
- Изменить: `sample/app-desktop/build.gradle.kts` — навигация, тесты Kotest и Compose UI
- Изменить: `SD/Main.kt` — окно рисует `DemoApp`
- Создать: `SD/DemoRoute.kt`, `SD/DemoResult.kt`, `SD/DemoScreen.kt`, `SD/DemoScreens.kt`, `SD/DemoApp.kt`
- Создать: `SDT/DemoAppSpec.kt`

- [x] 1. Сборка: `sample/app-desktop/build.gradle.kts` — `plugins` и `dependencies` целиком, после них — блок тестов:
  ```kotlin
  plugins {
      alias(libs.plugins.strata.sample.desktop)
      alias(libs.plugins.kotlin.serialization)
  }

  dependencies {
      implementation(projects.strataCore)
      implementation(projects.strataNavigation)
      implementation(compose.desktop.currentOs)
      implementation(libs.compose.foundation)
      testImplementation(libs.kotestkit)
      testImplementation(libs.kotlinx.serialization.json)
      testImplementation(libs.compose.ui.test)
  }

  tasks.withType<Test>().configureEach {
      useJUnitPlatform()
  }

  // Исключение для имён @Composable (DemoScreen, DemoApp) — общее для проекта, задача 1.
  detekt {
      config.from(rootProject.file("detekt-project.yml"))
  }
  ```
  блоки `compose.desktop`, `standards`, `kover` — без изменений; комментарий над `standards` — «Порог — замер (KT-TEST-7): поднимается, не снижается.»
- [x] 2. Тест: `SDT/DemoAppSpec.kt`
  ```kotlin
  package io.github.nakulov.strata.sample.app.desktop

  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.onNodeWithText
  import androidx.compose.ui.test.performClick
  import androidx.compose.ui.test.runComposeUiTest
  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.kotest.core.spec.style.BehaviorSpec
  import kotlinx.serialization.json.Json
  import kotlinx.serialization.serializer

  private const val OPEN_ITEM = "Открыть элемент 1"
  private const val ITEM_TITLE = "Элемент 1"
  private const val BACK = "Назад"
  private const val OPEN_PICKER = "Выбрать в диалоге"
  private const val PICK = "Выбрать 42"
  private const val TAKE_RESULT = "Забрать результат"
  private const val TAKEN_RESULT = "Результат: DemoResult(id=42)"
  private const val ITEM_ID = 1L
  private const val PICKED_ID = 42L

  @OptIn(ExperimentalTestApi::class)
  class DemoAppSpec : BehaviorSpec({
      given(name = "демо навигации") {
          `when` {
              runComposeUiTest {
                  setContent { DemoApp() }
                  onNodeWithText(OPEN_ITEM).performClick()
                  onNodeWithText(BACK).performClick()
                  onNodeWithText(OPEN_PICKER).performClick()
                  onNodeWithText(PICK).performClick()
                  onNodeWithText(TAKE_RESULT).performClick()
                  waitForIdle()
                  then {
                      onNodeWithText(ITEM_TITLE).assertDoesNotExist()
                      onNodeWithText(PICK).assertDoesNotExist()
                      onNodeWithText(TAKEN_RESULT).assertExists()
                  }
              }
          }
      }

      shouldReturnTest(expected = PICKED_ID, options = TestOptions(name = "результат хранит id")) {
          DemoResult(id = PICKED_ID).id
      }

      shouldReturnTest(
          expected = DemoRoute.Item(id = ITEM_ID),
          options = TestOptions(name = "маршрут — круг сериализации"),
      ) {
          val serializer = serializer<DemoRoute>()
          Json.decodeFromString(serializer, Json.encodeToString(serializer, DemoRoute.Item(id = ITEM_ID)))
      }
  })
  ```
  Два последних теста закрывают строки, которых не касается тест окна: `DemoResult.id` и сериализатор `DemoRoute` (решение пользователя по шагу 5).
- [x] 3. Минимальный код: `SD/DemoRoute.kt`
  ```kotlin
  package io.github.nakulov.strata.sample.app.desktop

  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  @Serializable
  sealed interface DemoRoute : Route {

      @Serializable
      @SerialName("home")
      data object Home : DemoRoute

      @Serializable
      @SerialName("item")
      data class Item(
          @SerialName("id")
          val id: Long,
      ) : DemoRoute

      @Serializable
      @SerialName("picker")
      data object Picker : DemoRoute
  }
  ```
  `SD/DemoResult.kt`
  ```kotlin
  package io.github.nakulov.strata.sample.app.desktop

  import io.github.nakulov.strata.navigation.NavigationResult
  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  @Serializable
  @SerialName("picked")
  data class DemoResult(
      @SerialName("id")
      val id: Long,
  ) : NavigationResult
  ```
  `SD/DemoScreen.kt`
  ```kotlin
  package io.github.nakulov.strata.sample.app.desktop

  import androidx.compose.foundation.background
  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.layout.padding
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.getValue
  import androidx.compose.runtime.mutableStateOf
  import androidx.compose.runtime.remember
  import androidx.compose.runtime.setValue
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.graphics.Color
  import androidx.compose.ui.unit.dp
  import io.github.nakulov.strata.navigation.NavigationResult
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.host.LocalNavigator
  import io.github.nakulov.strata.navigation.host.LocalResultReceiver

  private const val SCREEN_PADDING = 16
  private const val TAKE_RESULT = "Забрать результат"
  private const val RESULT_PREFIX = "Результат: "
  private const val NO_RESULT = "нет"

  // Экран демо: заголовок, команды кнопками (надпись → команда, по порядку) и забор результата записи.
  @Composable
  fun DemoScreen(title: String, actions: Map<String, NavigationCommand>) {
      val navigator = LocalNavigator.current
      val receiver = LocalResultReceiver.current
      var result by remember { mutableStateOf<NavigationResult?>(value = null) }
      Column(
          modifier = Modifier
              .background(Color.White)
              .padding(all = SCREEN_PADDING.dp),
      ) {
          BasicText(text = title)
          actions.forEach { (label, command) ->
              BasicText(
                  text = label,
                  modifier = Modifier.clickable { navigator.execute(command) },
              )
          }
          BasicText(
              text = TAKE_RESULT,
              modifier = Modifier.clickable { result = receiver.takeResult() },
          )
          BasicText(text = RESULT_PREFIX + (result?.toString() ?: NO_RESULT))
      }
  }
  ```
  `SD/DemoScreens.kt`
  ```kotlin
  package io.github.nakulov.strata.sample.app.desktop

  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.screen.DialogPresentation
  import io.github.nakulov.strata.navigation.screen.ResultType
  import io.github.nakulov.strata.navigation.screen.ScreenFactory
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.screen.screen

  private const val ITEM_ID = 1L
  private const val PICKED_ID = 42L
  private const val HOME_TITLE = "Главный"
  private const val ITEM_TITLE = "Элемент "
  private const val PICKER_TITLE = "Выбор"
  private const val OPEN_ITEM = "Открыть элемент "
  private const val OPEN_PICKER = "Выбрать в диалоге"
  private const val BACK = "Назад"
  private const val PICK = "Выбрать "

  fun createDemoScreens(): Screens {
      return Screens(setOf(createHomeScreen(), createItemScreen(), createPickerScreen()))
  }

  private fun createHomeScreen(): ScreenFactory<DemoRoute.Home> {
      return screen<DemoRoute.Home> { _ ->
          DemoScreen(
              title = HOME_TITLE,
              actions = mapOf(
                  OPEN_ITEM + ITEM_ID to NavigationCommand.Push(route = DemoRoute.Item(id = ITEM_ID)),
                  OPEN_PICKER to NavigationCommand.Push(route = DemoRoute.Picker),
              ),
          )
      }
  }

  private fun createItemScreen(): ScreenFactory<DemoRoute.Item> {
      return screen<DemoRoute.Item> { route ->
          DemoScreen(
              title = ITEM_TITLE + route.id,
              actions = mapOf(BACK to NavigationCommand.Pop()),
          )
      }
  }

  private fun createPickerScreen(): ScreenFactory<DemoRoute.Picker> {
      return screen<DemoRoute.Picker>(
          presentation = DialogPresentation(),
          result = ResultType.of<DemoResult>(),
      ) { _ ->
          DemoScreen(
              title = PICKER_TITLE,
              actions = mapOf(PICK + PICKED_ID to NavigationCommand.Pop(result = DemoResult(id = PICKED_ID))),
          )
      }
  }
  ```
  `SD/DemoApp.kt`
  ```kotlin
  package io.github.nakulov.strata.sample.app.desktop

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.remember
  import io.github.nakulov.strata.navigation.host.StrataNavHost
  import io.github.nakulov.strata.navigation.host.rememberNavigationHolder

  // Демо навигации: держатель у владельца окна, хост рисует его дерево.
  @Composable
  fun DemoApp() {
      val screens = remember { createDemoScreens() }
      val holder = rememberNavigationHolder(screens, DemoRoute.Home)
      StrataNavHost(holder)
  }
  ```
  `SD/Main.kt` — целиком:
  ```kotlin
  package io.github.nakulov.strata.sample.app.desktop

  import androidx.compose.ui.window.Window
  import androidx.compose.ui.window.application

  private const val APP_TITLE = "Strata"

  fun main() {
      application {
          Window(onCloseRequest = { exitApplication() }, title = APP_TITLE) {
              // Каталог примеров — задача #11; пока окно показывает демо навигации.
              DemoApp()
          }
      }
  }
  ```
- [x] 4. Запустить `./gradlew :sample:app-desktop:test --tests '*DemoAppSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :sample:app-desktop:check` — `BUILD SUCCESSFUL`; покрытие ниже 100 — ⚠️ в «Прогресс», вопрос пользователю: порог не снижается (KT-TEST-7)
- [x] 6. Коммит — тест и код вместе

### Задача 21: демо на Android
Путь: `SA/` — `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/`.
- Изменить: `sample/app-android/build.gradle.kts` — навигация, сериализация
- Изменить: `SA/MainActivity.kt` — Activity рисует хост
- Создать: `SA/DemoRoute.kt`, `SA/DemoResult.kt`, `SA/DemoScreen.kt`, `SA/DemoScreens.kt` — как в задаче 20, пакет `io.github.nakulov.strata.sample.app.android`

Тест: не применим — у Android sample нет тестов и плагина стандарта (`sample/app-android/build.gradle.kts`); тот же код проверен на десктопе в задаче 20, на устройстве — «После завершения».

- [x] 1. `sample/app-android/build.gradle.kts` — целиком:
  ```kotlin
  plugins {
      alias(libs.plugins.strata.sample.android)
      alias(libs.plugins.kotlin.serialization)
  }

  dependencies {
      implementation(projects.strataCore)
      implementation(projects.strataNavigation)
      implementation(libs.androidx.activity.compose)
      implementation(libs.compose.foundation)
  }
  ```
- [x] 2. `SA/DemoRoute.kt`, `SA/DemoResult.kt`, `SA/DemoScreen.kt`, `SA/DemoScreens.kt` — код задачи 20 (`SD/` того же имени), первая строка — `package io.github.nakulov.strata.sample.app.android`
- [x] 3. `SA/MainActivity.kt` — целиком:
  ```kotlin
  package io.github.nakulov.strata.sample.app.android

  import android.os.Bundle
  import androidx.activity.ComponentActivity
  import androidx.activity.compose.setContent
  import androidx.compose.runtime.remember
  import io.github.nakulov.strata.navigation.host.StrataNavHost
  import io.github.nakulov.strata.navigation.host.rememberNavigationHolder

  class MainActivity : ComponentActivity() {

      override fun onCreate(savedInstanceState: Bundle?) {
          super.onCreate(savedInstanceState)
          // Каталог примеров — задача #11; пока Activity показывает демо навигации.
          setContent {
              val screens = remember { createDemoScreens() }
              val holder = rememberNavigationHolder(screens, DemoRoute.Home)
              StrataNavHost(holder)
          }
      }
  }
  ```
- [x] 4. Запустить `./gradlew :sample:app-android:assembleDebug` — `BUILD SUCCESSFUL`
- [x] 5. Коммит

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — демо навигации открывается на Android и десктопе: экран, диалог с результатом, «назад» — проверено на десктопе тестом, на устройстве — «После завершения»
- [x] Крайние случаи обработаны: результат забирается один раз, «Назад» экрана — `Pop`
- [x] Критерии цели из «Обзора» — по пунктам (последний блок)

## PR 11: общая сборка библиотек и sample в convention-плагинах
**Объём:** `build-logic/convention` (3 новых файла: `Detekt.kt` и два плагина; `StrataLibraryPlugin.kt`, `KotlinMultiplatform.kt`, `StrataSampleDesktopPlugin.kt`, `ComposeCompiler.kt`, `build.gradle.kts`), `gradle/libs.versions.toml`, шесть `build.gradle.kts` (`strata-core`, `strata-core-test`, `strata-navigation`, `strata-navigation-test`, `sample/app-desktop`, `sample/app-android`); 15 файлов — предел ограничения. Правка по ревью PR #48 (П4): «почему все билд-градлы засраны повторяющимися зависимостями».

Повторы, найденные в `build.gradle.kts` (проверено по файлам ветки):
- `detekt { config.from(rootProject.file("detekt-project.yml")) }` с одним комментарием — в `strata-core`, `strata-core-test`, `strata-navigation`, `strata-navigation-test`, `sample/app-desktop`;
- `commonTest.dependencies { implementation(libs.mockk) }` — во всех четырёх библиотеках;
- плагины Compose (`kotlin-compose`, `compose-multiplatform`) и `kotlin-serialization` — вручную в `strata-navigation`, `strata-navigation-test`, оба sample;
- `tasks.withType<Test> { useJUnitPlatform() }` и `testImplementation(libs.kotestkit)` — в `sample/app-desktop` (в библиотеках это уже в `strata.library`).

Поведение сборки не меняется: ни зависимости, ни пороги покрытия, ни публичное API. Порог `standards { coverageMinBound }`, `kover`, `compose.desktop` и зависимости `implementation`/`api` остаются в модулях — они зависят от модуля.

### Задача 22: плагины `strata.compose` и `strata.serialization`, общее — в `strata.library` и `strata.sample.desktop`
- Изменить: `gradle/libs.versions.toml` — версия detekt, библиотека плагина detekt, плагины `strata-compose`, `strata-serialization`
- Изменить: `build-logic/convention/build.gradle.kts` — `compileOnly` detekt, регистрация двух плагинов
- Создать: `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/Detekt.kt` — конфиг detekt проекта
- Создать: `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/StrataComposePlugin.kt`, `StrataSerializationPlugin.kt`
- Изменить: `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/ComposeCompiler.kt` — добавить подключение Compose Multiplatform
- Изменить: `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/StrataLibraryPlugin.kt`, `KotlinMultiplatform.kt`, `StrataSampleDesktopPlugin.kt`

Тест: не применим — сборочная логика без юнит-тестов в проекте; проверка — `check` всех модулей (задача 23).

- [ ] 1. `gradle/libs.versions.toml` — в `[versions]` после `jetbrains-savedstate = "1.4.0"`:
  ```toml
  # Версия detekt-gradle-plugin — как в зависимостях standards (сверить: `io.github.nakulov.standards:conventions:1.3.0` тянет `dev.detekt:detekt-gradle-plugin`).
  detekt = "2.0.0-alpha.6"
  ```
  в `[libraries]` в группу `# Build logic` после `kotlin-gradle-plugin`:
  ```toml
  detekt-gradle-plugin = { module = "dev.detekt:detekt-gradle-plugin", version.ref = "detekt" }
  ```
  в `[plugins]` в блок плагинов build-logic после `strata-library`:
  ```toml
  strata-compose = { id = "strata.compose" }
  strata-serialization = { id = "strata.serialization" }
  ```
  Версия detekt расходится с зависимостью `standards` — сборка падает с двумя версиями плагина на classpath: тогда `compileOnly` берёт ту, что тянет `standards` (`./gradlew :build-logic:convention:dependencies` — искать `detekt-gradle-plugin`), и версия в каталоге поправляется — отметить ⚠️ в «Прогресс».
- [ ] 2. `build-logic/convention/build.gradle.kts` — в `dependencies` после `compileOnly(libs.kotlin.gradle.plugin)`:
  ```kotlin
      compileOnly(libs.detekt.gradle.plugin)
  ```
  в `gradlePlugin.plugins` после `strataLibrary`:
  ```kotlin
          register(/* name = */ "strataCompose") {
              id = libs.plugins.strata.compose.get()
                  .pluginId
              implementationClass = "io.github.nakulov.strata.buildlogic.StrataComposePlugin"
          }
          register(/* name = */ "strataSerialization") {
              id = libs.plugins.strata.serialization.get()
                  .pluginId
              implementationClass = "io.github.nakulov.strata.buildlogic.StrataSerializationPlugin"
          }
  ```
- [ ] 3. `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/Detekt.kt`:
  ```kotlin
  package io.github.nakulov.strata.buildlogic

  import dev.detekt.gradle.extensions.DetektExtension
  import org.gradle.api.Project
  import org.gradle.kotlin.dsl.configure

  private const val PROJECT_CONFIG = "detekt-project.yml"

  // Правила проекта поверх стандарта: имена @Composable с заглавной и тестовые source set'ы KMP
  // (`commonTest`, `desktopTest`), которые не попадают под маску `**/test/**` стандарта. Плагин `standards.kotlin` уже применён.
  internal fun Project.configureDetektProjectConfig() {
      extensions.configure<DetektExtension> {
          config.from(rootProject.file(PROJECT_CONFIG))
      }
  }
  ```
  Тип расширения — `dev.detekt.gradle.extensions.DetektExtension` (detekt 2.x). Пакет другой — поправить `import` по классу из `detekt-gradle-plugin` (⚠️ в «Прогресс», если так).
- [ ] 4. `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/ComposeCompiler.kt` — целиком:
  ```kotlin
  package io.github.nakulov.strata.buildlogic

  import org.gradle.api.Project

  private const val COMPOSE_COMPILER_PLUGIN = "org.jetbrains.kotlin.plugin.compose"
  private const val COMPOSE_MULTIPLATFORM_PLUGIN = "org.jetbrains.compose"

  internal fun Project.applyComposeCompiler() {
      pluginManager.apply(COMPOSE_COMPILER_PLUGIN)
  }

  internal fun Project.applyComposeMultiplatform() {
      pluginManager.apply(COMPOSE_MULTIPLATFORM_PLUGIN)
  }
  ```
- [ ] 5. `StrataComposePlugin.kt` и `StrataSerializationPlugin.kt` в `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/`:
  ```kotlin
  package io.github.nakulov.strata.buildlogic

  import org.gradle.api.Plugin
  import org.gradle.api.Project

  /**
   * Compose в библиотечном модуле: компилятор Compose и Compose Multiplatform. Подключается модулем, которому нужен Compose, —
   * `strata.library` Compose не включает.
   */
  class StrataComposePlugin : Plugin<Project> {

      override fun apply(target: Project) {
          target.applyComposeCompiler()
          target.applyComposeMultiplatform()
      }
  }
  ```
  ```kotlin
  package io.github.nakulov.strata.buildlogic

  import org.gradle.api.Plugin
  import org.gradle.api.Project

  private const val SERIALIZATION_PLUGIN = "org.jetbrains.kotlin.plugin.serialization"

  /**
   * Плагин компилятора kotlinx.serialization (`@Serializable`). Зависимости библиотек сериализации модуль объявляет сам.
   */
  class StrataSerializationPlugin : Plugin<Project> {

      override fun apply(target: Project) {
          target.pluginManager
              .apply(SERIALIZATION_PLUGIN)
      }
  }
  ```
- [ ] 6. `StrataLibraryPlugin.kt` — в `apply` после `target.configureKotlinMultiplatform()`:
  ```kotlin
          target.configureDetektProjectConfig()
  ```
  в KDoc после «detekt и порог покрытия стандарта» — «, правила проекта из `detekt-project.yml`»; полный текст: «… контроль публичного API, публикация, detekt с правилами проекта (`detekt-project.yml`) и порог покрытия стандарта. Порог `standards { coverageMinBound }` задаёт модуль.»
- [ ] 7. `KotlinMultiplatform.kt` — константа после `KOTESTKIT`:
  ```kotlin
  private const val MOCKK = "mockk"
  ```
  в `configureKotlinMultiplatform` после `val kotestkit = …`:
  ```kotlin
      val mockk = libs.findLibrary(MOCKK)
          .get()
  ```
  в `sourceSets.getByName(COMMON_TEST).dependencies` после `implementation(kotestkit)`:
  ```kotlin
              implementation(mockk)
  ```
- [ ] 8. `StrataSampleDesktopPlugin.kt` — константы после `STANDARDS_PLUGIN`:
  ```kotlin
  private const val KOTESTKIT = "kotestkit"
  private const val TEST_IMPLEMENTATION = "testImplementation"
  ```
  импорты `org.gradle.api.tasks.testing.Test` и `org.gradle.kotlin.dsl.withType`; в `apply` после `target.applyComposeCompiler()`:
  ```kotlin
          target.configureDetektProjectConfig()
          target.dependencies
              .add(TEST_IMPLEMENTATION, target.libs.findLibrary(KOTESTKIT).get())
          target.tasks
              .withType<Test>()
              .configureEach {
                  useJUnitPlatform()
              }
  ```
  KDoc: «… Kotlin JVM, Compose Desktop, detekt с правилами проекта, тесты Kotest на JUnit Platform и порог покрытия стандарта; …».
- [ ] 9. Запустить `./gradlew :build-logic:convention:build` — `BUILD SUCCESSFUL`; `Unresolved reference: DetektExtension` — поправить пакет по шагу 3
- [ ] 10. Коммит

### Задача 23: модули и sample берут общее из плагинов
- Изменить: `strata-core/build.gradle.kts`, `strata-core-test/build.gradle.kts`, `strata-navigation/build.gradle.kts`, `strata-navigation-test/build.gradle.kts`, `sample/app-desktop/build.gradle.kts`, `sample/app-android/build.gradle.kts`

Тест: не применим — поведение сборки не меняется; проверка — `check` всех модулей и неизменные `.api`.

- [ ] 1. `strata-core/build.gradle.kts` — целиком:
  ```kotlin
  plugins {
      alias(libs.plugins.strata.library)
  }

  kotlin {
      sourceSets {
          commonMain.dependencies {
              api(libs.kotlinx.coroutines.core)
              api(libs.kotlinx.serialization.core)
          }
          commonTest.dependencies {
              implementation(libs.kotlinx.coroutines.test)
          }
      }
  }

  // Порог — замер (KT-TEST-7): поднимается, не снижается.
  standards {
      coverageMinBound = 100
  }
  ```
- [ ] 2. `strata-core-test/build.gradle.kts` — целиком:
  ```kotlin
  plugins {
      alias(libs.plugins.strata.library)
  }

  kotlin {
      sourceSets {
          commonMain.dependencies {
              api(projects.strataCore)
              api(libs.kotlinx.coroutines.test)
          }
      }
  }

  // Порог — замер (KT-TEST-7): поднимается, не снижается.
  standards {
      coverageMinBound = 100
  }
  ```
- [ ] 3. `strata-navigation/build.gradle.kts` — `plugins` целиком, из `commonTest.dependencies` убрать `implementation(libs.mockk)`, блок `detekt { … }` с комментарием удалить; остальное — без изменений:
  ```kotlin
  plugins {
      alias(libs.plugins.strata.library)
      alias(libs.plugins.strata.compose)
      alias(libs.plugins.strata.serialization)
  }
  ```
  `commonTest.dependencies` после правки:
  ```kotlin
          commonTest.dependencies {
              implementation(libs.kotestkit.serialization)
          }
  ```
- [ ] 4. `strata-navigation-test/build.gradle.kts` — целиком (порог — текущий в файле, не меняется):
  ```kotlin
  plugins {
      alias(libs.plugins.strata.library)
      // Тесты объявляют экраны (@Composable-лямбды) и маршруты (@Serializable).
      alias(libs.plugins.strata.compose)
      alias(libs.plugins.strata.serialization)
  }

  kotlin {
      sourceSets {
          commonMain.dependencies {
              api(projects.strataNavigation)
          }
      }
  }

  // Порог — замер (KT-TEST-7): поднимается, не снижается.
  standards {
      coverageMinBound = 100
  }
  ```
  Плагин Compose Multiplatform в этом модуле раньше не применялся — теперь применяется вместе с компилятором: код и зависимости модуля не меняются; если `check` покажет разницу (предупреждение, лишняя задача) — ⚠️ в «Прогресс», вопрос пользователю: отдельный плагин только для компилятора.
- [ ] 5. `sample/app-desktop/build.gradle.kts` — `plugins` и `dependencies` целиком, блок `tasks.withType<Test>` и `detekt { … }` с комментарием удалить; `compose.desktop`, `standards`, `kover` — без изменений:
  ```kotlin
  plugins {
      alias(libs.plugins.strata.sample.desktop)
      alias(libs.plugins.strata.serialization)
  }

  dependencies {
      implementation(projects.strataCore)
      implementation(projects.strataNavigation)
      implementation(compose.desktop.currentOs)
      implementation(libs.compose.foundation)
      testImplementation(libs.kotestkit.serialization)
      testImplementation(libs.kotlinx.serialization.json)
      testImplementation(libs.compose.ui.test)
  }
  ```
- [ ] 6. `sample/app-android/build.gradle.kts` — `plugins`:
  ```kotlin
  plugins {
      alias(libs.plugins.strata.sample.android)
      alias(libs.plugins.strata.serialization)
  }
  ```
- [ ] 7. Запустить `./gradlew check` — `BUILD SUCCESSFUL`; пороги покрытия те же, `git status` — изменённых `.api` нет
- [ ] 8. Коммит

### Приёмка
- [ ] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — в `build.gradle.kts` модулей нет повторов: detekt-конфиг, `mockk`, плагины Compose и serialization, `useJUnitPlatform`, `kotestkit` подключают convention-плагины — проверено `grep` по `build.gradle.kts`: `detekt {`, `libs.mockk`, `libs.plugins.kotlin.compose`, `libs.plugins.kotlin.serialization`, `useJUnitPlatform` не встречаются
- [ ] Крайние случаи обработаны: `strata-core` не получил Compose; пороги покрытия и `.api` не изменились
- [ ] Критерии цели из «Обзора» — `./gradlew :strata-navigation:check :strata-navigation-test:check :sample:app-desktop:check` — `BUILD SUCCESSFUL`

## Открыто
- Красная проверка прототипа с запасным путём (2, 3, 6, 7, 8, 10) — пользователь: принять запасной путь из «Обзора решения» — до продолжения блока; проверки 1, 5, 9 — возврат в груминг.

## После завершения
- Android, `sample/app-android` на устройстве или эмуляторе API 34+:
  - «Открыть элемент 1» → жест «назад» с края: видна анимация predictive back, отпускание — «Главный»;
  - «Открыть элемент 1» → поворот экрана: остаётся «Элемент 1», «Назад» — «Главный»;
  - «Выбрать в диалоге» → «Выбрать 42» → «Забрать результат»: «Результат: DemoResult(id=42)»;
  - «Выбрать в диалоге» → касание вне диалога: диалог закрыт; снова → системное «назад»: диалог закрыт;
  - убийство процесса: «Выбрать в диалоге» → «Выбрать 42» → свернуть → `adb shell am kill io.github.nakulov.strata.sample.app.android` → открыть из недавних → «Забрать результат»: «Результат: DemoResult(id=42)»;
  - «назад» на «Главный»: приложение закрывается.
- Десктоп, `./gradlew :sample:app-desktop:run`:
  - окно открывается без ошибки `LocalViewModelStoreOwner` (проверка 7 для `Window`);
  - «Выбрать в диалоге»: диалог поверх «Главный», Esc закрывает диалог;
  - «Открыть элемент 1» → «Назад» → «Главный».
