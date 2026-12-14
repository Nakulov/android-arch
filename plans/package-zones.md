# Пакеты по зонам ответственности

**Цель:** разложить плоские пакеты репозитория по зонам ответственности: ядро strata-core, лог strata-navigation, build-logic/convention, sample.
**Архитектура:** файлы переезжают целиком в подпакеты своей зоны, а меняются только `package` и `import`. Зоны ядра образуют слои без циклов: `action` ← `actor`, `processor`; `saving` и `log` независимы; корень `core` — сборка (`Feature`, `FeatureHandle`, `Reducer`, `StrataTestApi`). Перенос идёт фазами по зонам, и после каждой фазы проект собирается.
**Стек:** Kotlin Multiplatform, Gradle (included build `build-logic`), валидация ABI в KGP (`updateLegacyAbi`), Kotest, detekt.

---

## Ограничения
- Меняются только расположение файлов, строки `package` и `import`: сигнатуры, видимость и код не трогаем. Единственное исключение, согласованное при плане: ссылка KDoc `[Reaction.Next]` в `Action.kt` и `Internal.kt` переписывается полным именем (задача 4).
- Не трогать: `build-logic/convention/build.gradle.kts` — `implementationClass` пяти плагинов остаются как есть, плагины остаются в корне `buildlogic`.
- Не трогать, кроме импортов: `strata-core-test`, `strata-navigation-test`, `strata-screen-test` — это пакеты одной зоны.
- Не трогать: `sample/*/counter/`, а также `Route`, `NavigationResult`, `UuidSupplier`, `StrataNavigationTestApi` в корне `navigation` — они остаются на месте по решению груминга.
- Дампы `strata-core/api/*`, `strata-navigation/api/*`, `strata-navigation-test/api/*` — набор классов, членов и сигнатур тот же, меняются только пути пакетов. Дамп отсортирован по имени класса, поэтому блоки переставляются; проверка — `git diff --color-moved=zebra`: перемещённые блоки окрашены как перемещение, а обычные `+`/`-` остаются только в строках со сменой пути пакета.
- Образец тестов нарушает KT-TEST-2: `FeatureSpec` берёт данные `ENCODED_STATE` и `makeIdentitySaver` из `SaverSpecData.kt` чужой спеки, а `CoreSpecData.kt` — общий файл данных без своей спеки. Переносим как есть, без правки связей; исправление — отдельной задачей с согласия пользователя (см. «После завершения»).
- Один PR на ≈ 100 файлов — исключение из лимита в 10 файлов, согласованное с пользователем: в диффе только переносы, `package` и `import`.

## Обзор
- **Что реализуется:** файлы плоских пакетов, в которых смешаны две и более зоны, переезжают в подпакеты по зонам; импорты потребителей и тестов обновляются.
- **Какую проблему решает:** по пакету видно, к какой части относится файл, и части не перемешаны. Делаем до выпуска версии, пока все потребители пакетов живут в этом репозитории: смена пакетов — внутренняя правка импортов, а не ломающее изменение API.
- **Как встраивается:** структура повторяет `strata-screen` (`viewmodel`, `host`, `saving`, `log`, тестовые `fixture/`); тесты лежат в пакете своего кода (KT-TEST-1).
- **Критерии цели:**
  - сборка, тесты всех модулей и detekt зелёные (`./gradlew build`);
  - плоских пакетов по критерию груминга не осталось: пакет со смешанными зонами разложен, пакет одной зоны остаётся плоским;
  - `implementationClass` в `build-logic/convention/build.gradle.kts` не изменился;
  - в дампах API набор классов, членов и сигнатур тот же: изменились только пути пакетов, блоки классов переставлены по алфавиту.

## Контекст
- **Задействованные файлы:**
  - `strata-core/src/{commonMain,androidMain,desktopMain}/…/core/` — 20 файлов main в одном пакете;
  - `strata-core/src/{commonTest,desktopTest,androidHostTest}/…/core/` — 14 тестовых файлов;
  - `strata-navigation/src/*/…/navigation/` — лог (`StrataNavigationLogger`, `PlatformLogger` expect и actual, `AndroidLogger`, `StderrLogger`) и его спеки;
  - `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/` — 14 файлов в одном пакете;
  - `sample/app-desktop`, `sample/app-android` — `Demo*` вперемешку с точкой входа;
  - потребители ядра: `strata-screen`, `strata-screen-test`, `strata-core-test`, `sample/app-android/counter`.
- **Паттерны:** `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/` — подпакеты по зонам, `screen/log/` — лог модуля, `screen/fixture/` в тестах — общие фикстуры.
- **Зависимости:** expect и actual (`PlatformLogger.kt`, `PlatformLogger.android.kt`, `PlatformLogger.desktop.kt`) обязаны лежать в одном пакете, поэтому переезжают в одной задаче. Звёздочных импортов `strata.core.*` в проекте нет (KT-DOC-1). Строковых ссылок на пакеты в сборке нет, кроме `implementationClass` (корень, не меняется) и `mainClass`/kover `MainKt` в `sample/app-desktop/build.gradle.kts` (`Main.kt` остаётся в корне).
- **Видимость:** в Kotlin нет package-private: `internal` — это модуль, `private` верхнего уровня — файл. Файлы переезжают целиком, поэтому видимость не меняется.

## Структура файлов
Ядро — части MVI по зонам:
- Изменить (перенос): `strata-core/src/commonMain/…/core/{Action,Wish,Internal}.kt` → `core/action/` — маркеры действий
- Изменить (перенос): `strata-core/src/commonMain/…/core/{Actor,Handler,HandlerRunner,Strategy}.kt` → `core/actor/` — обработка действий
- Изменить (перенос): `strata-core/src/commonMain/…/core/{PreProcessor,PostProcessor,Reaction}.kt` → `core/processor/` — реакции на Effect
- Изменить (перенос): `strata-core/src/commonMain/…/core/{Saver,StateEncoder,StateDecoder}.kt` → `core/saving/` — сохранение состояния
- Изменить (перенос): `strata-core/src/{commonMain,androidMain,desktopMain}/…/core/{StrataCore,StrataCoreLogger,PlatformLogger*}.kt` → `core/log/` — лог ядра
- Изменить (импорты): `strata-core/src/commonMain/…/core/{Feature,FeatureHandle}.kt` — сборка в корне
- Изменить: `strata-core/api/android/strata-core.api`, `strata-core/api/desktop/strata-core.api` — дамп с новыми пакетами

Тесты ядра — повторяют пакеты main:
- Изменить (перенос): `…/commonTest/…/core/{TestAction,TestFeature,RecordingFeatureHandle,CoreSpecData}.kt` → `core/fixture/` — общие фикстуры
- Изменить (перенос): `ActorSpec(Data)` → `core/actor/`, `ReactionSpec` → `core/processor/`, `SaverSpec(Data)` → `core/saving/`, `PlatformLoggerSpec` (desktopTest, androidHostTest) → `core/log/`
- Изменить (импорты): `FeatureSpec`, `FeatureSpecData`, `FeatureHandleSpec` — остаются в корне

Потребители ядра — только импорты:
- `strata-screen`: `saving/FeatureStorage.kt`, `fixture/feature/ScreenTest{Action,Actor,Feature,Saver}.kt`
- `strata-screen-test`: `fixture/feature/Sample{Action,Actor,Feature,Saver}.kt`
- `strata-core-test`: `FakeFeatureHandle.kt`, `FeatureTest.kt`, `StepAction.kt`, `StepFeature.kt`, `FeatureTestSpecData.kt`
- `sample/app-android/counter`: `Counter{Action,Actor,Feature,Saver}.kt`

Лог навигации:
- Изменить (перенос): `strata-navigation/src/*/…/navigation/{StrataNavigationLogger,PlatformLogger*,AndroidLogger,StderrLogger}.kt` и спеки `{AndroidLogger,PlatformLogger,StderrLogger}Spec.kt` → `navigation/log/`
- Изменить (импорты): `holder/*`, `host/RememberNavigationHolder.kt`, их спеки; `strata-navigation-test` (`TestNavigationHolder`, его спека); `strata-screen` (`StrataScreenSpec`, `StrataScreenSpecData`)
- Изменить: `strata-navigation/api/{android,desktop}/strata-navigation.api`, `strata-navigation-test/api/{android,desktop}/strata-navigation-test.api` (сигнатура `testNavigationHolder` содержит `StrataNavigationLogger`)

build-logic — зоны хелперов, плагины в корне:
- Изменить (перенос): `{StrataBuild,Libs,Namespace}.kt` → `buildlogic/config/`; `{KotlinMultiplatform,ComposeCompiler}.kt` → `buildlogic/kotlin/`; `{Detekt,PublicApi}.kt` → `buildlogic/quality/`; `{Publishing,ArtifactSubstitution}.kt` → `buildlogic/publishing/`
- Изменить (импорты): `Strata{Library,Compose,SampleAndroid,SampleDesktop}Plugin.kt`

sample — навигация демо отдельно от точки входа:
- Изменить (перенос): `sample/app-desktop/…/desktop/{DemoRoute,DemoResult,DemoScreens,DemoScreen}.kt` → `desktop/navigation/`; то же для `sample/app-android/…/android/` → `android/navigation/`
- Изменить (импорты): `DemoApp.kt`, `MainActivity.kt`, `counter/CounterRouter.kt`, `DemoAppSpec.kt`, `DemoAppSpecData.kt`

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- **Подход и архитектура:** подходы взяты из груминга — вариант А для ядра (слои без циклов, в корне только сборка), А для build-logic (плагины в корне, хелперы по зонам), А для sample (`navigation/`).
- **Решения:**
  - Перенос идёт фазами по зонам, каждая фаза — отдельный коммит, который собирается сам: ревью PR можно читать по коммитам.
  - Фикстуры переносятся первыми: тогда спеки зон, переезжая, сразу импортируют `core.fixture`, и правок туда-обратно меньше.
  - Ссылка KDoc `[Reaction.Next]` в `action` пишется полным именем. Импорт ради KDoc дал бы зависимость `action → processor`, то есть цикл.
  - Файлы двигаются через `git mv`: git видит переименование, и дифф показывает только правку строк.
- **Как вписывается в систему:** структура ядра повторяет `strata-screen`; публичные имена типов те же, меняется только пакет.
- **Обратная совместимость:** не нужна — версия не выпущена, а все потребители пакетов в этом репозитории и правятся в этом же PR.
- **Запасной вариант:** нет — подход прямой перенос, альтернативы отклонены на груминге.
- **Отклонено:**
  - ядро, вариант Б (маркеры действий в корне) — цикл корень ↔ `actor`, части снова не отделены;
  - build-logic по плагину (`library/`, `sample/`) — хелперы общие для нескольких плагинов;
  - build-logic, вариант Б (плагины в `plugin/`, хелперы в корне) — корень остаётся смешанным, плюс правка пяти `implementationClass`;
  - sample по экранам (`home/`, `item/`, `picker/`) — пришлось бы резать файлы вместо смены пакета, получились бы пакеты по одному файлу;
  - разбивка на 4 PR — пользователь выбрал один PR: в диффе только переносы.

## Технические детали
- **Структура пакетов после переноса** (`io.github.nakulov.strata.` опущено):
  - `core` — `Feature`, `FeatureHandle` (+ `accept`), `Reducer`, `StrataTestApi`;
  - `core.action` — `Action` (+ `internal fun Action.requireSingleMarker()`), `Wish`, `Internal`;
  - `core.actor` — `Actor`, `Handler`, `HandlerRunner`, `Strategy`;
  - `core.processor` — `PreProcessor`, `PostProcessor`, `Reaction`;
  - `core.saving` — `Saver`, `StateEncoder`, `StateDecoder`;
  - `core.log` — `StrataCore`, `StrataCoreLogger`, `createPlatformLogger` (expect и actual);
  - `core.fixture` (тесты) — `TestAction`, `TestFeature`, `RecordingFeatureHandle`, `CoreSpecData`;
  - `navigation.log` — `StrataNavigationLogger`, `createPlatformLogger`, `AndroidLogger`, `StderrLogger`;
  - `buildlogic.config` / `buildlogic.kotlin` / `buildlogic.quality` / `buildlogic.publishing`;
  - `sample.app.{desktop,android}.navigation` — `DemoRoute`, `DemoResult`, `DemoScreens`, `DemoScreen`.
- **Правила правки файла:**
  - Перенос — две команды, по одной на вызов: `mkdir -p <новая папка>`, затем `git -C /Users/nakulov/projects/android-arch mv <старый путь> <новый путь>`.
  - Затем Edit строки `package`: старый пакет → новый.
  - Импорты: `+` — добавить, `-` — удалить. Блок импортов отсортирован по алфавиту (как Optimize Imports в IntelliJ): `io.github…` стоит перед `kotlin…`, `kotlinx…`, `org…`. У файла без импортов блок вставляется после строки `package` через пустую строку. Звёздочку не использовать (KT-DOC-1).
  - Списки `+`/`-` ниже посчитаны скриптом по ссылкам на имена в коде: комментарии, KDoc и строковые литералы исключены, поэтому имя только в строке (`given(name = "Wish")`) импорта не даёт. Если компиляция всё же сообщит `Unresolved reference: <Имя>`, добавь импорт `<новый пакет Имени>.<Имя>` по таблице структуры выше. Если detekt сообщит `UnusedImports`, удали этот импорт. Обе находки отметь в «Прогрессе» ⚠️.
- **Поток проверки:** после переноса публичных типов модуля дамп API пересобирается `./gradlew :<модуль>:updateLegacyAbi` (README проекта, строка 23). Затем идут проверки модуля и его потребителей.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: пакеты репозитория разложены по зонам ответственности
  - [x] Задача 1: фикстуры тестов ядра → `core.fixture`
  - [x] Задача 2: маркеры действий → `core.action`
  - [x] Задача 3: обработка действий → `core.actor`
  - [x] Задача 4: реакции на Effect → `core.processor`
  - [x] Задача 5: сохранение состояния → `core.saving`
  - [x] Задача 6: лог ядра → `core.log`
  - [ ] Задача 7: лог навигации → `navigation.log`
  - [ ] Задача 8: хелперы build-logic по зонам
  - [ ] Задача 9: навигация демо в sample → `navigation`
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- Ручная проверка структуры по `find` (раздел «После завершения»).

## PR 1: пакеты репозитория разложены по зонам ответственности
**Объём:** strata-core (main, тесты, дамп API), лог strata-navigation (main, тесты, дамп API), build-logic/convention, sample; импорты в strata-screen, strata-screen-test, strata-core-test, strata-navigation-test — ≈ 100 файлов (исключение из лимита, см. «Ограничения»).

Пути ниже — от корня репозитория. Сокращения:
- `CM` = `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core`
- `CT` = `strata-core/src/commonTest/kotlin/io/github/nakulov/strata/core`
- `P` = `io.github.nakulov.strata` в именах импортов и пакетов

Тест во всех задачах: поведения не меняются, новые тесты не пишутся. Тест — существующие спеки, они переезжают вместе с кодом в его пакет (KT-TEST-1), и их прогон проверяет перенос.

### Задача 1: фикстуры тестов ядра → `core.fixture`
- Изменить (перенос): `CT/{TestAction,TestFeature,RecordingFeatureHandle,CoreSpecData}.kt` → `CT/fixture/`
- Изменить (импорты): `CT/{ActorSpec,ActorSpecData,FeatureHandleSpec,FeatureSpec,FeatureSpecData,ReactionSpec,SaverSpec}.kt`

- [x] 1. Перенос: `mkdir -p strata-core/src/commonTest/kotlin/io/github/nakulov/strata/core/fixture`, затем `git mv` каждого из четырёх файлов в эту папку. В каждом `package P.core` → `package P.core.fixture`. Импорты:
  - `CT/fixture/TestAction.kt`: +`P.core.Action`, `P.core.Internal`, `P.core.Wish`
  - `CT/fixture/TestFeature.kt`: +`P.core.Actor`, `P.core.Feature`, `P.core.PostProcessor`, `P.core.PreProcessor`, `P.core.Saver`
  - `CT/fixture/RecordingFeatureHandle.kt`: +`P.core.FeatureHandle`, `P.core.StrataTestApi`
  - `CT/fixture/CoreSpecData.kt`: импортов нет — `Wish` и `Internal` упоминаются только в строке `AMBIGUOUS_MESSAGE`
- [x] 2. Импорты оставшихся спек:
  - `CT/ActorSpec.kt`: +`P.core.fixture.FIRST_ID`, `P.core.fixture.INITIAL_STATE`, `P.core.fixture.SECOND_ID`, `P.core.fixture.TestAction`
  - `CT/ActorSpecData.kt`: +`P.core.fixture.TestAction`
  - `CT/FeatureHandleSpec.kt`: +`P.core.fixture.AMBIGUOUS_MESSAGE`, `P.core.fixture.FIRST_ID`, `P.core.fixture.RecordingFeatureHandle`, `P.core.fixture.TestAction`
  - `CT/FeatureSpec.kt`: +`P.core.fixture.FIRST_ID`, `P.core.fixture.INITIAL_STATE`, `P.core.fixture.SECOND_ID`, `P.core.fixture.TestAction`, `P.core.fixture.TestFeature`
  - `CT/FeatureSpecData.kt`: +`P.core.fixture.TestAction`
  - `CT/ReactionSpec.kt`: +`P.core.fixture.AMBIGUOUS_MESSAGE`, `P.core.fixture.TestAction`
  - `CT/SaverSpec.kt`: +`P.core.fixture.FIRST_ID`, `P.core.fixture.INITIAL_STATE`
- [x] 3. Запустить `./gradlew :strata-core:check` — `BUILD SUCCESSFUL` (падение: `Unresolved reference: <имя>` — см. «Правила правки файла»)
- [x] 4. Проверки языка уже входят в `check` шага 3 (detekt, порог покрытия)
- [x] 5. Коммит «Фикстуры тестов ядра — в пакет core.fixture»

### Задача 2: маркеры действий → `core.action`
- Изменить (перенос): `CM/{Action,Wish,Internal}.kt` → `CM/action/`
- Изменить (импорты): файлы ядра, фикстуры, потребители (список в шаге 2)
- Изменить: `strata-core/api/{android,desktop}/strata-core.api`

- [x] 1. Перенос: `mkdir -p strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/action`, затем `git mv` трёх файлов. В каждом `package P.core` → `package P.core.action`. Импорты не нужны: `Action.kt` ссылается на `Wish` и `Internal`, а они в том же пакете.
- [x] 2. Импорты:
  - `CM/Actor.kt`, `CM/Handler.kt`, `CM/HandlerRunner.kt`, `CM/PostProcessor.kt`, `CM/PreProcessor.kt`, `CM/Feature.kt`: +`P.core.action.Action`
  - `CM/FeatureHandle.kt`: +`P.core.action.Action`, `P.core.action.Wish`, `P.core.action.requireSingleMarker`
  - `CM/Reaction.kt`: +`P.core.action.Action`, `P.core.action.Internal`, `P.core.action.requireSingleMarker`
  - `CT/fixture/TestAction.kt`: −`P.core.Action`, `P.core.Internal`, `P.core.Wish`; +`P.core.action.Action`, `P.core.action.Internal`, `P.core.action.Wish`
  - `strata-core-test/src/commonMain/kotlin/io/github/nakulov/strata/core/test/FakeFeatureHandle.kt`, `…/core/test/FeatureTest.kt`: −`P.core.Action`; +`P.core.action.Action`
  - `strata-core-test/src/commonTest/kotlin/io/github/nakulov/strata/core/test/StepAction.kt`: −`P.core.Action`, `P.core.Wish`; +`P.core.action.Action`, `P.core.action.Wish`
  - `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture/feature/ScreenTestAction.kt`: −`P.core.Action`, `P.core.Wish`; +`P.core.action.Action`, `P.core.action.Wish`
  - `strata-screen-test/src/desktopTest/kotlin/io/github/nakulov/strata/screen/test/fixture/feature/SampleAction.kt`: то же
  - `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/counter/CounterAction.kt`: то же
- [x] 3. Дамп API: `./gradlew :strata-core:updateLegacyAbi` — `BUILD SUCCESSFUL`. Проверить `git -C /Users/nakulov/projects/android-arch diff --color-moved=zebra -- strata-core/api`: блоки `Action`, `Wish`, `Internal` перемещены, обычные `+`/`-` — только строки, где `io/github/nakulov/strata/core/{Action,Wish,Internal}` стал `…/core/action/…`.
- [x] 4. Запустить `./gradlew :strata-core:check :strata-core-test:check :strata-screen:check :strata-screen-test:check :sample:app-android:check` — `BUILD SUCCESSFUL`
- [x] 5. Проверки языка — входят в `check` шага 4
- [x] 6. Коммит «Маркеры действий ядра — в пакет core.action»

### Задача 3: обработка действий → `core.actor`
- Изменить (перенос): `CM/{Actor,Handler,HandlerRunner,Strategy}.kt` → `CM/actor/`; `CT/{ActorSpec,ActorSpecData}.kt` → `CT/actor/`
- Изменить (импорты): список в шаге 2
- Изменить: `strata-core/api/{android,desktop}/strata-core.api`

- [x] 1. Перенос: `mkdir -p` для `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/actor` и `strata-core/src/commonTest/kotlin/io/github/nakulov/strata/core/actor`, затем `git mv` шести файлов. В каждом `package P.core` → `package P.core.actor`. Импорт `P.core.action.Action` (задача 2) и импорты фикстур (задача 1) остаются.
- [x] 2. Импорты:
  - `CM/Feature.kt`: +`P.core.actor.Actor`
  - `CT/fixture/TestFeature.kt`: −`P.core.Actor`; +`P.core.actor.Actor`
  - `CT/FeatureSpecData.kt`: +`P.core.actor.Actor`, `P.core.actor.Strategy`
  - `strata-core-test/src/commonTest/kotlin/io/github/nakulov/strata/core/test/FeatureTestSpecData.kt`: −`P.core.Actor`, `P.core.Strategy`; +`P.core.actor.Actor`, `P.core.actor.Strategy`
  - `strata-core-test/src/commonTest/kotlin/io/github/nakulov/strata/core/test/StepFeature.kt`: −`P.core.Actor`; +`P.core.actor.Actor`
  - `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture/feature/ScreenTestActor.kt`: −`P.core.Actor`, `P.core.Strategy`; +`P.core.actor.Actor`, `P.core.actor.Strategy`
  - `strata-screen-test/src/desktopTest/kotlin/io/github/nakulov/strata/screen/test/fixture/feature/SampleActor.kt`: то же
  - `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/counter/CounterActor.kt`: то же
- [x] 3. Дамп API: `./gradlew :strata-core:updateLegacyAbi` — `BUILD SUCCESSFUL`; проверка как в задаче 2, шаг 3: обычные `+`/`-` — только смена пути `Actor`, `Handler`, `Strategy` на `…/core/actor/…`
- [x] 4. Запустить `./gradlew :strata-core:check :strata-core-test:check :strata-screen:check :strata-screen-test:check :sample:app-android:check` — `BUILD SUCCESSFUL`
- [x] 5. Проверки языка — входят в `check` шага 4
- [x] 6. Коммит «Обработка действий ядра — в пакет core.actor»

### Задача 4: реакции на Effect → `core.processor`
- Изменить (перенос): `CM/{PreProcessor,PostProcessor,Reaction}.kt` → `CM/processor/`; `CT/ReactionSpec.kt` → `CT/processor/`
- Изменить: `CM/action/Action.kt:5`, `CM/action/Internal.kt:4` — ссылка KDoc полным именем
- Изменить (импорты): список в шаге 3
- Изменить: `strata-core/api/{android,desktop}/strata-core.api`

- [x] 1. Перенос: `mkdir -p` для `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/processor` и `strata-core/src/commonTest/kotlin/io/github/nakulov/strata/core/processor`, затем `git mv` четырёх файлов. В каждом `package P.core` → `package P.core.processor`.
- [x] 2. KDoc в `CM/action/Action.kt`, строки 3–6 целиком:
  ```kotlin
  /**
   * Действие фичи. Тип действий фичи — `sealed interface`, наследник [Action]; каждое действие помечено ровно одним
   * маркером: [Wish] приходит снаружи через `accept`, [Internal] порождает Processor через
   * [io.github.nakulov.strata.core.processor.Reaction.Next].
   */
  ```
  KDoc в `CM/action/Internal.kt`, строки 3–5 целиком:
  ```kotlin
  /**
   * Маркер внутреннего действия: его порождает только Processor через
   * [io.github.nakulov.strata.core.processor.Reaction.Next], снаружи его не отправить.
   */
  ```
- [x] 3. Импорты:
  - `CM/Feature.kt`: +`P.core.processor.PostProcessor`, `P.core.processor.PreProcessor`, `P.core.processor.Reaction`
  - `CT/FeatureSpec.kt`: +`P.core.processor.PostProcessor`, `P.core.processor.PreProcessor`, `P.core.processor.Reaction`
  - `CT/fixture/TestFeature.kt`: −`P.core.PostProcessor`, `P.core.PreProcessor`; +`P.core.processor.PostProcessor`, `P.core.processor.PreProcessor`
  - `strata-core-test/src/commonTest/kotlin/io/github/nakulov/strata/core/test/StepFeature.kt`: −`P.core.Reaction`; +`P.core.processor.Reaction`
  - `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture/feature/ScreenTestFeature.kt`: то же
  - `strata-screen-test/src/desktopTest/kotlin/io/github/nakulov/strata/screen/test/fixture/feature/SampleFeature.kt`: то же
  - `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/counter/CounterFeature.kt`: то же
- [x] 4. Дамп API: `./gradlew :strata-core:updateLegacyAbi` — `BUILD SUCCESSFUL`; проверка как в задаче 2, шаг 3: обычные `+`/`-` — только смена пути `PreProcessor`, `PostProcessor`, `Reaction*` на `…/core/processor/…`
- [x] 5. Запустить `./gradlew :strata-core:check :strata-core-test:check :strata-screen:check :strata-screen-test:check :sample:app-android:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит «Реакции на Effect — в пакет core.processor»

### Задача 5: сохранение состояния → `core.saving`
- Изменить (перенос): `CM/{Saver,StateEncoder,StateDecoder}.kt` → `CM/saving/`; `CT/{SaverSpec,SaverSpecData}.kt` → `CT/saving/`
- Изменить (импорты): список в шаге 2
- Изменить: `strata-core/api/{android,desktop}/strata-core.api`

- [x] 1. Перенос: `mkdir -p` для `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/saving` и `strata-core/src/commonTest/kotlin/io/github/nakulov/strata/core/saving`, затем `git mv` пяти файлов. В каждом `package P.core` → `package P.core.saving`.
- [x] 2. Импорты:
  - `CM/Feature.kt`: +`P.core.saving.Saver`, `P.core.saving.StateDecoder`, `P.core.saving.StateEncoder`
  - `CT/FeatureSpec.kt`: +`P.core.saving.ENCODED_STATE`, `P.core.saving.StateDecoder`, `P.core.saving.StateEncoder`, `P.core.saving.makeIdentitySaver` (`Saver` в спеке только в названиях случаев — импорт не нужен). Связь с данными `SaverSpecData` нарушает KT-TEST-2 и переносится как есть — см. «Ограничения».
  - `CT/fixture/TestFeature.kt`: −`P.core.Saver`; +`P.core.saving.Saver`
  - `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/saving/FeatureStorage.kt`: −`P.core.StateDecoder`, `P.core.StateEncoder`; +`P.core.saving.StateDecoder`, `P.core.saving.StateEncoder`
  - `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture/feature/ScreenTestFeature.kt`: −`P.core.Saver`; +`P.core.saving.Saver`
  - `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture/feature/ScreenTestSaver.kt`: то же
  - `strata-screen-test/src/desktopTest/kotlin/io/github/nakulov/strata/screen/test/fixture/feature/SampleSaver.kt`: то же
  - `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/counter/CounterSaver.kt`: то же
- [x] 3. Дамп API: `./gradlew :strata-core:updateLegacyAbi` — `BUILD SUCCESSFUL`; проверка как в задаче 2, шаг 3: обычные `+`/`-` — только смена пути `Saver`, `StateEncoder`, `StateDecoder` на `…/core/saving/…`
- [x] 4. Запустить `./gradlew :strata-core:check :strata-core-test:check :strata-screen:check :strata-screen-test:check :sample:app-android:check` — `BUILD SUCCESSFUL`
- [x] 5. Проверки языка — входят в `check` шага 4
- [x] 6. Коммит «Сохранение состояния ядра — в пакет core.saving»

### Задача 6: лог ядра → `core.log`
- Изменить (перенос):
  - `CM/{StrataCore,StrataCoreLogger,PlatformLogger}.kt` → `CM/log/`
  - `strata-core/src/androidMain/kotlin/io/github/nakulov/strata/core/PlatformLogger.android.kt` → `…/androidMain/…/core/log/`
  - `strata-core/src/desktopMain/kotlin/io/github/nakulov/strata/core/PlatformLogger.desktop.kt` → `…/desktopMain/…/core/log/`
  - `strata-core/src/desktopTest/kotlin/io/github/nakulov/strata/core/PlatformLoggerSpec.kt` → `…/desktopTest/…/core/log/`
  - `strata-core/src/androidHostTest/kotlin/io/github/nakulov/strata/core/PlatformLoggerSpec.kt` → `…/androidHostTest/…/core/log/`
- Изменить (импорты): `CM/Feature.kt`, `CT/FeatureSpec.kt`
- Изменить: `strata-core/api/{android,desktop}/strata-core.api`

- [x] 1. Перенос: `mkdir -p` пяти папок `log` (commonMain, androidMain, desktopMain, desktopTest, androidHostTest), затем `git mv` семи файлов. В каждом `package P.core` → `package P.core.log`. Expect и оба actual переезжают вместе: им нужен общий пакет.
- [x] 2. Импорты:
  - `CM/Feature.kt`: +`P.core.log.StrataCore`
  - `CT/FeatureSpec.kt`: +`P.core.log.StrataCore`, `P.core.log.StrataCoreLogger`
- [x] 3. Дамп API: `./gradlew :strata-core:updateLegacyAbi` — `BUILD SUCCESSFUL`; проверка как в задаче 2, шаг 3: обычные `+`/`-` — только смена пути `StrataCore`, `StrataCoreLogger` на `…/core/log/…`
- [x] 4. Запустить `./gradlew :strata-core:check` — `BUILD SUCCESSFUL` (в том числе обе `PlatformLoggerSpec`)
- [x] 5. Проверки языка — входят в `check` шага 4
- [x] 6. Коммит «Лог ядра — в пакет core.log»

### Задача 7: лог навигации → `navigation.log`
Сокращение `N` = `strata-navigation/src/<sourceSet>/kotlin/io/github/nakulov/strata/navigation`.
- Изменить (перенос):
  - commonMain: `StrataNavigationLogger.kt`, `PlatformLogger.kt`
  - androidMain: `AndroidLogger.kt`, `PlatformLogger.android.kt`
  - desktopMain: `StderrLogger.kt`, `PlatformLogger.desktop.kt`
  - androidHostTest: `AndroidLoggerSpec.kt`, `PlatformLoggerSpec.kt`
  - desktopTest: `StderrLoggerSpec.kt`, `PlatformLoggerSpec.kt`
  - все → `N/log/` своего source set
- Изменить (импорты): список в шаге 2
- Изменить: `strata-navigation/api/{android,desktop}/strata-navigation.api`, `strata-navigation-test/api/{android,desktop}/strata-navigation-test.api`

- [ ] 1. Перенос: `mkdir -p` папки `log` в commonMain, androidMain, desktopMain, androidHostTest, desktopTest модуля `strata-navigation`, затем `git mv` десяти файлов. В каждом `package P.navigation` → `package P.navigation.log`.
- [ ] 2. Импорты (у всех −`P.navigation.StrataNavigationLogger`, +`P.navigation.log.StrataNavigationLogger`):
  - `strata-navigation/src/commonMain/…/navigation/holder/{CreateNavigationHolder,NavigationHolderProvider}.kt` и `…/host/RememberNavigationHolder.kt` — ещё −`P.navigation.createPlatformLogger`, +`P.navigation.log.createPlatformLogger`
  - `strata-navigation/src/commonMain/…/navigation/holder/{DetachedNavigationHolder,NavigationHolder,NavigationHolderViewModel}.kt`
  - `strata-navigation/src/commonTest/…/navigation/holder/{CreateNavigationHolderSpec,DetachedNavigationHolderSpec,NavigationHolderSpec}.kt`
  - `strata-navigation/src/desktopTest/…/navigation/holder/NavigationHolderViewModelSpec.kt`, `…/host/{RememberNavigationHolderSpec,StrataNavHostSpec}.kt`
  - `strata-navigation-test/src/commonMain/kotlin/io/github/nakulov/strata/navigation/test/TestNavigationHolder.kt`, `strata-navigation-test/src/commonTest/kotlin/io/github/nakulov/strata/navigation/test/TestNavigationHolderSpec.kt`
  - `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/host/{StrataScreenSpec,StrataScreenSpecData}.kt`
- [ ] 3. Дамп API: `./gradlew :strata-navigation:updateLegacyAbi :strata-navigation-test:updateLegacyAbi` — `BUILD SUCCESSFUL`. Проверить `git -C /Users/nakulov/projects/android-arch diff --color-moved=zebra -- strata-navigation/api strata-navigation-test/api`: путь `io/github/nakulov/strata/navigation/StrataNavigationLogger` → `…/navigation/log/StrataNavigationLogger` меняется в блоке класса (`strata-navigation.api:7`, блок переставлен) и в сигнатурах `createDetachedNavigationHolder`, `navigationHolder`, `navigationHolder$default`, `rememberNavigationHolder` (`strata-navigation.api`) и `testNavigationHolder` (`strata-navigation-test.api:11`). `AndroidLogger`, `StderrLogger`, `createPlatformLogger` в дампе нет.
- [ ] 4. Запустить `./gradlew :strata-navigation:check :strata-navigation-test:check :strata-screen:check` — `BUILD SUCCESSFUL`
- [ ] 5. Проверки языка — входят в `check` шага 4
- [ ] 6. Коммит «Лог навигации — в пакет navigation.log»

### Задача 8: хелперы build-logic по зонам
Сокращение `BL` = `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic`.
- Изменить (перенос): `BL/{StrataBuild,Libs,Namespace}.kt` → `BL/config/`; `BL/{KotlinMultiplatform,ComposeCompiler}.kt` → `BL/kotlin/`; `BL/{Detekt,PublicApi}.kt` → `BL/quality/`; `BL/{Publishing,ArtifactSubstitution}.kt` → `BL/publishing/`
- Изменить (импорты): `BL/Strata{Library,Compose,SampleAndroid,SampleDesktop}Plugin.kt`; `StrataSerializationPlugin.kt` не меняется

- [ ] 1. Перенос: `mkdir -p` папок `BL/config`, `BL/kotlin`, `BL/quality`, `BL/publishing`, затем `git mv` девяти файлов. `package P.buildlogic` → `package P.buildlogic.<зона>`. Импорты перенесённых файлов:
  - `BL/publishing/ArtifactSubstitution.kt`, `BL/publishing/Publishing.kt`: +`P.buildlogic.config.StrataBuild`
  - `BL/kotlin/KotlinMultiplatform.kt`: +`P.buildlogic.config.StrataBuild`, `P.buildlogic.config.createNamespace`, `P.buildlogic.config.libs`
- [ ] 2. Импорты плагинов (корень `BL`):
  - `StrataComposePlugin.kt`: +`P.buildlogic.kotlin.applyComposeCompiler`, `P.buildlogic.kotlin.applyComposeMultiplatform`
  - `StrataLibraryPlugin.kt`: +`P.buildlogic.kotlin.configureKotlinMultiplatform`, `P.buildlogic.publishing.configurePublishing`, `P.buildlogic.quality.configureDetektProjectConfig`, `P.buildlogic.quality.configurePublicApi`
  - `StrataSampleAndroidPlugin.kt`: +`P.buildlogic.config.StrataBuild`, `P.buildlogic.config.createNamespace`, `P.buildlogic.kotlin.applyComposeCompiler`, `P.buildlogic.publishing.substituteStrataArtifacts`
  - `StrataSampleDesktopPlugin.kt`: +`P.buildlogic.config.StrataBuild`, `P.buildlogic.config.libs`, `P.buildlogic.kotlin.applyComposeCompiler`, `P.buildlogic.publishing.substituteStrataArtifacts`, `P.buildlogic.quality.configureDetektProjectConfig`
- [ ] 3. Запустить `./gradlew -p build-logic :convention:build` — `BUILD SUCCESSFUL` (падение: `Unresolved reference`)
- [ ] 4. Запустить `./gradlew build` — `BUILD SUCCESSFUL`: все пять плагинов применяются к модулям. Отдельного detekt и тестов у build-logic нет (`build-logic/convention/build.gradle.kts`).
- [ ] 5. Запустить `git -C /Users/nakulov/projects/android-arch diff --exit-code -- build-logic/convention/build.gradle.kts` — пустой вывод, код 0
- [ ] 6. Коммит «Хелперы build-logic — по пакетам config, kotlin, quality, publishing»

### Задача 9: навигация демо в sample → `navigation`
Сокращения:
- `SD` = `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop`
- `SDT` = `sample/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/app/desktop`
- `SA` = `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android`

- Изменить (перенос): `SD/{DemoRoute,DemoResult,DemoScreens,DemoScreen}.kt` → `SD/navigation/`; `SA/{DemoRoute,DemoResult,DemoScreens,DemoScreen}.kt` → `SA/navigation/`
- Изменить (импорты): `SD/DemoApp.kt`, `SDT/DemoAppSpec.kt`, `SA/MainActivity.kt`, `SA/counter/CounterRouter.kt`. `SDT/DemoAppSpecData.kt` не меняется: `DemoResult` там только в строке ожидаемого текста.

- [ ] 1. Перенос: `mkdir -p SD/navigation` и `SA/navigation`, затем `git mv` восьми файлов. `package P.sample.app.desktop` → `package P.sample.app.desktop.navigation`, `package P.sample.app.android` → `package P.sample.app.android.navigation`. Константы `DemoScreens`/`DemoScreen` — `private` в своих файлах и переезжают вместе с ними.
- [ ] 2. Импорты:
  - `SD/DemoApp.kt`: +`P.sample.app.desktop.navigation.DemoRoute`, `P.sample.app.desktop.navigation.createDemoScreens`
  - `SDT/DemoAppSpec.kt`: +`P.sample.app.desktop.navigation.DemoResult`, `P.sample.app.desktop.navigation.DemoRoute`
  - `SA/MainActivity.kt`: +`P.sample.app.android.navigation.DemoRoute`, `P.sample.app.android.navigation.createDemoScreens`
  - `SA/counter/CounterRouter.kt`: −`P.sample.app.android.DemoResult`, `P.sample.app.android.DemoRoute`; +`P.sample.app.android.navigation.DemoResult`, `P.sample.app.android.navigation.DemoRoute`
- [ ] 3. Запустить `./gradlew :sample:app-desktop:check :sample:app-android:check` — `BUILD SUCCESSFUL` (`DemoAppSpec` зелёная; kover-исключения `MainKt` в `sample/app-desktop/build.gradle.kts:34` по-прежнему указывают на `Main.kt` в корне)
- [ ] 4. Проверки языка — входят в `check` шага 3
- [ ] 5. Коммит «Навигация демо в sample — в пакет navigation»

### Приёмка
- [ ] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: `git -C /Users/nakulov/projects/android-arch diff --stat origin/dev` показывает переносы (`=>`), а не удаление и создание
- [ ] Крайние случаи:
  - `implementationClass` не изменился (задача 8, шаг 5);
  - дамп API — `git -C /Users/nakulov/projects/android-arch diff --color-moved=zebra origin/dev -- strata-core/api strata-navigation/api strata-navigation-test/api`: блоки классов перемещены, обычные `+`/`-` — только строки со сменой пути пакета; классов и членов не прибавилось и не убыло
- [ ] Критерии цели из «Обзора» — по пунктам: сборка, тесты и detekt (`./gradlew build`), плоских пакетов нет (`find` из «После завершения»), `implementationClass` и дампы API (пункт выше)

## Открыто
- Нет.

## После завершения
- Ручная проверка: `find strata-core strata-navigation build-logic/convention sample -path '*/build' -prune -o -name '*.kt' -path '*/src/*' -print`. Ожидаемо:
  - в корне `core` — только `Feature`, `FeatureHandle`, `Reducer`, `StrataTestApi` и спеки `Feature*`;
  - в корне `navigation` — `Route`, `NavigationResult`, `UuidSupplier`, `StrataNavigationTestApi` и их тестовые файлы;
  - в корне `buildlogic` — пять плагинов;
  - в корне sample — `Main`/`DemoApp` и `MainActivity`.
- Задача #34: заголовок и «Проблема» переписаны под структуру пакетов всего репозитория (решение груминга) — при сохранении плана через части тела задачи.
- Нарушение KT-TEST-2 в тестах ядра (`FeatureSpec` ← `SaverSpecData`, общий `CoreSpecData`) — предложить пользователю отдельную задачу после PR; заводится только с его согласия.
