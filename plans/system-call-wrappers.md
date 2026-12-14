# Системные вызовы за обёртками

**Цель:** системные вызовы strata-core, strata-screen и strata-navigation — только за `internal`-обёртками, логгер ядра — параметром `Feature.start`; в тестах нет `setErr`, `mockkStatic`, `mockkObject`.
**Архитектура:** в каждом модуле своя пара `internal` `StderrLogger`/`AndroidLogger` за своим публичным интерфейсом логгера; обёртка — одна строка без логики, не тестируется и исключена из kover с комментарием-причиной. Глобальный `StrataCore.logger` удаляется: логгер приходит в `Feature.start(scope, logger)`, `StrataViewModel` передаёт адаптер лога экрана.
**Стек:** Kotlin Multiplatform (desktop + Android), Kotest/KotestKit, MockK, Kover, ABI-валидация KGP, Compose, AndroidX Lifecycle.

---

## Ограничения
- Не трогать: банк стандартов engineering-standards — решение груминга #44: правило об обёртках в банк — не этой задачей.
- Не трогать: `Dispatchers.setMain` в спеках — штатное исключение kotlinx-coroutines-test (груминг #44, 2026-12-13).
- Порог kover (`standards { coverageMinBound }`) не снижается; исключаются только обёртки — с комментарием-причиной.
- ABI strata-core меняется несовместимо (удалён `StrataCore`, у `start` второй параметр) — допустимо, совместимость не нужна (решение пользователя, этап 2); дамп обновляется `updateLegacyAbi`.
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: обёртки `StderrLogger`/`AndroidLogger` в strata-core; `Feature.start(scope, logger)` вместо глобального `StrataCore.logger`; `StrataViewModel` передаёт фичам лог экрана; спеки обёрток в screen и navigation и `UuidSupplierSpec` удаляются, обёртки исключаются из kover.
- Какую проблему решает, что даёт: тесты не подменяют глобальное состояние JVM и Android (`System.setErr`, `mockkStatic(Log)`, `mockkObject(StrataCore)`), не мешают друг другу при параллельном запуске; лог ядра не общий для всех фич.
- Как встраивается: публичные интерфейсы логгеров (`StrataCoreLogger`, `StrataScreenLogger`, `StrataNavigationLogger`) не меняются; `createPlatformLogger()` каждого модуля возвращает обёртку.
- Критерии цели:
  - в `strata-core/src`, `strata-screen/src`, `strata-navigation/src` нет `setErr`, `mockkStatic`, `mockkObject`;
  - `StrataCore` удалён, логгер ядра — параметр `Feature.start`, экран передаёт в фичи свой лог;
  - `./gradlew check` зелёный, пороги kover не снижены.

## Контекст
- Задействованные файлы:
  - `strata-core/src/commonMain/.../core/Feature.kt:5,26,64,73` — импорт и вызов `StrataCore.logger`, `start(scope)`
  - `strata-core/src/commonMain/.../core/log/StrataCore.kt` — глобальный `@Volatile var logger`
  - `strata-core/src/commonMain/.../core/log/StrataCoreLogger.kt:5` — KDoc со `StrataCore.logger = …`
  - `strata-core/src/{desktopMain,androidMain}/.../core/log/PlatformLogger.*.kt` — системный вызов внутри лямбды, `createStreamLogger` только для теста
  - `strata-core/src/{desktopTest,androidHostTest}/.../core/log/PlatformLoggerSpec.kt` — `System.setErr`, `mockkStatic(Log)`, `StrataCore.logger`
  - `strata-core/src/commonTest/.../core/FeatureSpec.kt:120-137` — `mockkObject(StrataCore)`
  - `strata-core/api/{android,desktop}/strata-core.api:9,60-` — дамп ABI
  - `strata-core/README.md:119-126` — раздел «Лог»
  - `strata-screen/src/commonMain/.../screen/viewmodel/StrataViewModel.kt:64-80,132-137` — `connect`, `start(feature)`
  - `strata-screen/src/desktopTest/.../screen/viewmodel/StrataViewModelSpec.kt`, `StrataViewModelSpecData.kt`
  - `strata-screen/src/{desktopTest,androidHostTest}/.../screen/log/{StderrLoggerSpec,StderrLoggerSpecData,AndroidLoggerSpec,AndroidLoggerSpecData}.kt` — тесты обёрток
  - `strata-navigation/src/{desktopTest,androidHostTest}/.../navigation/log/{StderrLoggerSpec,AndroidLoggerSpec}.kt`, `commonTest/.../navigation/{UuidSupplierSpec,UuidSupplierSpecData}.kt`
  - `strata-screen/build.gradle.kts:36-49`, `strata-navigation/build.gradle.kts`, `strata-core/build.gradle.kts` — пороги и исключения kover
  - `build-logic/convention/src/main/kotlin/strata.library.gradle.kts:31` — комментарий про `mockkStatic`
- Паттерны:
  - обёртка — `strata-screen/src/desktopMain/.../screen/log/StderrLogger.kt`, `strata-screen/src/androidMain/.../screen/log/AndroidLogger.kt`;
  - спека фабрики — `strata-screen/src/desktopTest/.../screen/log/PlatformLoggerSpec.kt` (`shouldReturnTest(expected = StderrLogger::class)`);
  - публичная функция с `internal` фабрикой по умолчанию — `strata-navigation/.../holder/CreateNavigationHolder.kt:21`;
  - исключение kover с причиной — `strata-screen/build.gradle.kts:39`, `sample/app-desktop/build.gradle.kts:28`.
- Зависимости: strata-screen → strata-core; `strata-core-test/.../FeatureTest.kt:37` вызывает `start(featureScope)` — с логгером по умолчанию, не меняется.
- Команды: банк называет `./gradlew :<модуль>:test --tests …`; в KMP-модулях задачи `test` нет — `desktopTest` (desktop и commonTest) и `testAndroidHostTest` (Android host); проверка — `:<модуль>:check` (`./gradlew :strata-core:tasks --all`).

## Структура файлов
Отвечает за системный вызов ядра (PR 1):
- Создать: `strata-core/src/desktopMain/kotlin/io/github/nakulov/strata/core/log/StderrLogger.kt` — обёртка над `System.err`
- Изменить: `strata-core/src/desktopMain/kotlin/io/github/nakulov/strata/core/log/PlatformLogger.desktop.kt` — возвращает `StderrLogger()`, `createStreamLogger` удаляется
- Изменить: `strata-core/src/desktopTest/kotlin/io/github/nakulov/strata/core/log/PlatformLoggerSpec.kt` — фабрика возвращает `StderrLogger`
- Создать: `strata-core/src/androidMain/kotlin/io/github/nakulov/strata/core/log/AndroidLogger.kt` — обёртка над `android.util.Log`
- Изменить: `strata-core/src/androidMain/kotlin/io/github/nakulov/strata/core/log/PlatformLogger.android.kt` — возвращает `AndroidLogger()`
- Изменить: `strata-core/src/androidHostTest/kotlin/io/github/nakulov/strata/core/log/PlatformLoggerSpec.kt` — фабрика возвращает `AndroidLogger`
- Изменить: `strata-core/build.gradle.kts` — исключение обёрток из kover
- Изменить: `build-logic/convention/src/main/kotlin/strata.library.gradle.kts:31` — комментарий: Android API — только за обёрткой

Отвечает за логгер ядра параметром (PR 2):
- Удалить: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/log/StrataCore.kt`
- Изменить: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/Feature.kt:5,26,64,73` — вход: `start(scope: CoroutineScope, logger: StrataCoreLogger = createPlatformLogger())`
- Изменить: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/log/StrataCoreLogger.kt:5` — KDoc
- Изменить: `strata-core/src/commonTest/kotlin/io/github/nakulov/strata/core/FeatureSpec.kt:13,29,120-137` — логгер в `start` вместо `mockkObject`
- Изменить: `strata-core/api/android/strata-core.api`, `strata-core/api/desktop/strata-core.api` — порождённые `updateLegacyAbi`
- Изменить: `strata-core/README.md:119-126` — раздел «Лог»
- Изменить: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/viewmodel/StrataViewModel.kt:64,133` — адаптер лога экрана в `start`
- Изменить: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/viewmodel/StrataViewModelSpec.kt`, `StrataViewModelSpecData.kt` — предупреждение ядра в лог экрана

Отвечает за обёртки screen и navigation без тестов (PR 3):
- Удалить: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/log/StderrLoggerSpec.kt`, `StderrLoggerSpecData.kt`
- Удалить: `strata-screen/src/androidHostTest/kotlin/io/github/nakulov/strata/screen/log/AndroidLoggerSpec.kt`, `AndroidLoggerSpecData.kt`
- Изменить: `strata-screen/build.gradle.kts:39` — исключение обёрток из kover
- Удалить: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/log/StderrLoggerSpec.kt`
- Удалить: `strata-navigation/src/androidHostTest/kotlin/io/github/nakulov/strata/navigation/log/AndroidLoggerSpec.kt`
- Удалить: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/UuidSupplierSpec.kt`, `UuidSupplierSpecData.kt`
- Изменить: `strata-navigation/build.gradle.kts` — блок kover с исключением обёрток

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подход и архитектура: из груминга (#44) — обёртка системного вызова не тестируется: одна строка без логики, тест проверял бы JDK/Android; код и тесты работают с интерфейсом логгера, в тестах — мок; обёртка исключена из kover в build-файле модуля с комментарием-причиной; появилась логика — право на исключение теряется.
- Решения:
  - исключение kover для обёрток расходится с KT-TEST-7 (исключается только точка входа) — решение груминга #44, причина — в комментарии у каждого исключения; ревью стандартов может это отметить;
  - в каждом модуле своя пара `internal` обёрток и свой публичный интерфейс логгера — потребители библиотеки не пользуются нашими обёртками, строго это даёт только `internal`;
  - логгер ядра — параметр `Feature.start` со значением по умолчанию `createPlatformLogger()`: предупреждение возможно только после `start`, логгер приходит ровно тогда; наследники `Feature` логгер не принимают и не пробрасывают;
  - `StrataViewModel` передаёт адаптер `StrataCoreLogger { message -> logger.warn(message) }` — приложение направляет лог экрана и фич одной строкой через `LocalStrataScreenLogger`;
  - `createPlatformLogger()` ядра покрыт спекой фабрики (`shouldReturnTest(expected = StderrLogger::class)`), как в screen и navigation: прежние `PlatformLoggerSpec` ядра переписываются, а не удаляются — изменено при плане (этап 2: «удаляем 2 PlatformLoggerSpec»), число файлов то же;
  - порядок блоков: обёртки ядра — до удаления `StrataCore`: Android-спека ядра ссылается на `StrataCore.logger` (`androidHostTest/.../PlatformLoggerSpec.kt:19`) и переписывается в PR 1 — изменено при плане (этап 2: PR 1 и PR 2 местами);
  - комментарий `strata.library.gradle.kts:31` — по грумингу; `isReturnDefaultValues = false` остаётся — ловит забытый прямой вызов Android API.
- Как вписывается в систему: публичные интерфейсы логгеров не меняются; меняется только `Feature.start` (новый параметр со значением по умолчанию — вызовы `start(scope)` компилируются без правок) и удаляется `StrataCore`.
- Обратная совместимость: не нужна — библиотека не выпускалась с `StrataCore` как стабильным API (решение пользователя, этап 2).
- Запасной: нет — подход из груминга, без запасного.
- Отклонено (груминг #44):
  - один тест на обёртку во всём проекте — `setErr`/`mockkStatic` остаются, глобальный поток при параллельных спеках, навязывает общий модуль;
  - тест обёртки в каждом модуле — это и есть проблема задачи;
  - общий логгер в strata-core — navigation начала бы зависеть от core;
  - модуль strata-log с общим `StrataLogger` — обёртка обязана быть public, ломает API;
  - strata-log с `@RequiresOptIn` — закрыто соглашением, обходится opt-in;
  - friend-модули (`-Xfriend-paths`) — непубличная опция, ненадёжна в KMP и публикации;
  - логгер в конструкторе `Feature` — каждый наследник принимал бы и пробрасывал логгер.

## Технические детали
- Структуры данных и изменения: `Feature` получает `private lateinit var logger: StrataCoreLogger`, присваивается в `start` до запуска корутины; `receive` пишет в него. `lateinit` безопасен: канал `tasks` закрывается только по завершении корутины, запущенной в `start`.
- Параметры и форматы: исключение kover — полное имя класса: `io.github.nakulov.strata.<модуль>.log.StderrLogger`, `….AndroidLogger`, `io.github.nakulov.strata.navigation.UuidSupplier`.
- Поток обработки: экран → `StrataViewModel.connect(…, logger)` → `start(feature)` → `feature.start(viewModelScope, StrataCoreLogger { message -> logger.warn(message) })` → после отмены `viewModelScope` `feature.accept(…)` → `logger.warn("<Фича>: accept после отмены scope — <действие>")`.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: системный вызов ядра за обёрткой
  - [x] Задача 1: обёртка `StderrLogger` ядра
  - [x] Задача 2: обёртка `AndroidLogger` ядра
  - [x] Задача 3: комментарий Android API в convention-плагине
  - [x] Приёмка
- PR 2: логгер ядра приходит параметром `start`
  - [x] Задача 4: `Feature.start` принимает логгер, `StrataCore` удалён
  - [ ] Задача 5: README ядра — раздел «Лог»
  - [ ] Задача 6: `StrataViewModel` передаёт фичам лог экрана
  - [ ] Приёмка
- PR 3: обёртки screen и navigation без тестов
  - [ ] Задача 7: обёртки strata-screen — вне покрытия
  - [ ] Задача 8: обёртки лога strata-navigation — вне покрытия
  - [ ] Задача 9: `UuidSupplier` — вне покрытия
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- Ручная проверка sample на десктопе — сценарий в «После завершения».

## PR 1: системный вызов ядра за обёрткой
**Объём:** обёртки и фабрики лога ядра, их спеки, исключение kover ядра, комментарий convention-плагина; ≈ 8 файлов

### Задача 1: обёртка `StderrLogger` ядра
- Создать: `strata-core/src/desktopMain/kotlin/io/github/nakulov/strata/core/log/StderrLogger.kt` — обёртка над `System.err`
- Изменить: `strata-core/src/desktopMain/kotlin/io/github/nakulov/strata/core/log/PlatformLogger.desktop.kt` — возвращает обёртку
- Изменить: `strata-core/src/desktopTest/kotlin/io/github/nakulov/strata/core/log/PlatformLoggerSpec.kt` — фабрика возвращает `StderrLogger`
- Изменить: `strata-core/build.gradle.kts` — исключение `StderrLogger` из kover

Рефакторинг без изменения поведения — как новый код: тест под новую форму не компилируется без `StderrLogger`.

- [x] 1. Тест: фабрика лога десктопа — `StderrLogger`; файл `strata-core/src/desktopTest/kotlin/io/github/nakulov/strata/core/log/PlatformLoggerSpec.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.core.log

  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.kotest.core.spec.style.BehaviorSpec

  class PlatformLoggerSpec : BehaviorSpec({
      shouldReturnTest(expected = StderrLogger::class) {
          createPlatformLogger()::class
      }
  })
  ```
- [x] 2. Минимальный код: обёртка, фабрика, исключение kover.
  `strata-core/src/desktopMain/kotlin/io/github/nakulov/strata/core/log/StderrLogger.kt`:
  ```kotlin
  package io.github.nakulov.strata.core.log

  // Обёртка над System.err: системный вызов — только здесь.
  internal class StderrLogger : StrataCoreLogger {

      override fun warn(message: String) {
          System.err.println(message)
      }
  }
  ```
  `strata-core/src/desktopMain/kotlin/io/github/nakulov/strata/core/log/PlatformLogger.desktop.kt` целиком (`createStreamLogger` и импорт `PrintStream` удаляются):
  ```kotlin
  package io.github.nakulov.strata.core.log

  internal actual fun createPlatformLogger(): StrataCoreLogger {
      return StderrLogger()
  }
  ```
  `strata-core/build.gradle.kts` — после блока `standards { … }` в конце файла:
  ```kotlin

  kover {
      reports {
          filters {
              excludes {
                  // Обёртка системного вызова без логики — тест проверял бы JDK/Android.
                  // Появилась логика — исключение снимается, нужен тест.
                  classes("io.github.nakulov.strata.core.log.StderrLogger")
              }
          }
      }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-core:desktopTest --tests '*PlatformLoggerSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-core:check` — `BUILD SUCCESSFUL` (Android-спека ядра ещё старая — меняется в задаче 2)
- [x] 5. Коммит — тест и код вместе

### Задача 2: обёртка `AndroidLogger` ядра
- Создать: `strata-core/src/androidMain/kotlin/io/github/nakulov/strata/core/log/AndroidLogger.kt` — обёртка над `android.util.Log`
- Изменить: `strata-core/src/androidMain/kotlin/io/github/nakulov/strata/core/log/PlatformLogger.android.kt` — возвращает обёртку
- Изменить: `strata-core/src/androidHostTest/kotlin/io/github/nakulov/strata/core/log/PlatformLoggerSpec.kt` — фабрика возвращает `AndroidLogger`, без `mockkStatic` и `StrataCore`
- Изменить: `strata-core/build.gradle.kts` — исключение `AndroidLogger` из kover

Рефакторинг без изменения поведения — как новый код.

- [x] 1. Тест: фабрика лога Android — `AndroidLogger`; файл `strata-core/src/androidHostTest/kotlin/io/github/nakulov/strata/core/log/PlatformLoggerSpec.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.core.log

  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.kotest.core.spec.style.BehaviorSpec

  class PlatformLoggerSpec : BehaviorSpec({
      shouldReturnTest(expected = AndroidLogger::class) {
          createPlatformLogger()::class
      }
  })
  ```
- [x] 2. Минимальный код.
  `strata-core/src/androidMain/kotlin/io/github/nakulov/strata/core/log/AndroidLogger.kt`:
  ```kotlin
  package io.github.nakulov.strata.core.log

  import android.util.Log

  private const val LOG_TAG = "Strata"

  // Обёртка над android.util.Log: системный вызов — только здесь.
  internal class AndroidLogger : StrataCoreLogger {

      override fun warn(message: String) {
          Log.w(LOG_TAG, message)
      }
  }
  ```
  `strata-core/src/androidMain/kotlin/io/github/nakulov/strata/core/log/PlatformLogger.android.kt` целиком (импорт `Log` и `LOG_TAG` переезжают в обёртку):
  ```kotlin
  package io.github.nakulov.strata.core.log

  internal actual fun createPlatformLogger(): StrataCoreLogger {
      return AndroidLogger()
  }
  ```
  `strata-core/build.gradle.kts` — в блоке `excludes` строка `classes("io.github.nakulov.strata.core.log.StderrLogger")` заменяется на:
  ```kotlin
                  classes(
                      "io.github.nakulov.strata.core.log.StderrLogger",
                      "io.github.nakulov.strata.core.log.AndroidLogger",
                  )
  ```
- [x] 3. Запустить `./gradlew :strata-core:testAndroidHostTest --tests '*PlatformLoggerSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-core:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 3: комментарий Android API в convention-плагине
- Изменить: `build-logic/convention/src/main/kotlin/strata.library.gradle.kts:31` — комментарий над `isReturnDefaultValues = false`

Тест: не применим — меняется только комментарий; проверки языка не применимы; проверка — convention-плагин собирается.

- [x] 1. Заменить строку 31 `// Неподменённый вызов Android API в тесте падает: заглушка — только явная (mockkStatic).` текстом из груминга; одной строкой он длиннее 120 (`max_line_length`), поэтому в две:
  ```kotlin
              // Неподменённый вызов Android API в тесте падает: Android API — только за internal-обёрткой,
              // тест мокает обёртку.
  ```
- [x] 2. Запустить `./gradlew :strata-core:check` — `BUILD SUCCESSFUL` (собирает convention-плагин)
- [x] 3. Коммит

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `grep -rnE 'setErr|mockkStatic|createStreamLogger' strata-core/src` — пусто
- [x] Крайние случаи обработаны: порог `strata-core` (`coverageMinBound = 100`) не снижен, исключены только две обёртки

## PR 2: логгер ядра приходит параметром `start`
**Объём:** `StrataCore` удалён, `Feature.start` с логгером, дамп ABI, README ядра, адаптер лога в `StrataViewModel` и его спека; ≈ 10 файлов

### Задача 4: `Feature.start` принимает логгер, `StrataCore` удалён
- Удалить: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/log/StrataCore.kt`
- Изменить: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/Feature.kt:5,26,52,61-67,69-79`
- Изменить: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/log/StrataCoreLogger.kt:3-6`
- Изменить: `strata-core/src/commonTest/kotlin/io/github/nakulov/strata/core/FeatureSpec.kt:13,29,120-137`
- Изменить: `strata-core/api/android/strata-core.api`, `strata-core/api/desktop/strata-core.api` — `updateLegacyAbi`

Рефакторинг под новую сигнатуру — как новый код: `start(scope, logger)` не компилируется на старом коде; проверки прежние.

- [x] 1. Тест: `FeatureSpec.kt` — случай «accept после отмены scope» получает логгер через `start`; строки 120-137 заменяются на:
  ```kotlin
      given(name = "accept после отмены scope") {
          val feature = TestFeature(actor)
          val scope = TestScope()
          feature.start(scope, logger)
          scope.cancel()
          scope.advanceUntilIdle()
          `when` {
              feature.accept(TestAction.Load(id = FIRST_ID))
              scope.advanceUntilIdle()
              then {
                  feature.state
                      .value shouldBe INITIAL_STATE
                  confirmVerified(loadFunction)
                  verifySequence { logger.warn(message = "TestFeature: accept после отмены scope — Load(id=1)") }
              }
          }
      }
  ```
  Импорты удаляются: `io.github.nakulov.strata.core.log.StrataCore` (строка 13), `io.mockk.mockkObject` (строка 29); `every` остаётся — нужен другим случаям.
- [x] 2. Минимальный код.
  Удалить `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/log/StrataCore.kt` (`git rm`).
  `Feature.kt`:
  - строка 5: `import io.github.nakulov.strata.core.log.StrataCore` → две строки (по алфавиту):
    ```kotlin
    import io.github.nakulov.strata.core.log.StrataCoreLogger
    import io.github.nakulov.strata.core.log.createPlatformLogger
    ```
  - строка 26 KDoc класса: `…после неё действия игнорируются с предупреждением в [StrataCore.logger].` → `…после неё действия игнорируются с предупреждением в лог из [start].`
  - после `private lateinit var actionConsumer: (ACTION, STATE) -> Unit` (строка 52):
    ```kotlin
        private lateinit var logger: StrataCoreLogger
    ```
  - `receive` (строки 61-67):
    ```kotlin
        final override fun receive(action: ACTION) {
            val result = tasks.trySend { actionConsumer(action, mutableState.value) }
            if (result.isClosed) {
                logger.warn(message = "${this::class.simpleName}: accept после отмены scope — $action")
            }
        }
    ```
  - `start` с KDoc (строки 69-79):
    ```kotlin
        /**
         * Запускает фичу в scope владельца: экран — `viewModelScope`, тест — `backgroundScope`. Действия, принятые до
         * запуска, ждут в очереди. Повторный запуск — [IllegalStateException]. [logger] получает предупреждения фичи;
         * по умолчанию — лог платформы: Android `Log.w` с тегом `Strata`, десктоп `System.err`.
         */
        public fun start(scope: CoroutineScope, logger: StrataCoreLogger = createPlatformLogger()) {
            check(!isStarted) { "Фича уже запущена: ${this::class.simpleName}" }
            isStarted = true
            this.logger = logger
            actionConsumer = actor.createActionConsumer(scope, ::sendEffect)
            scope.launch { runTasks() }
                .invokeOnCompletion { tasks.close() }
        }
    ```
  `StrataCoreLogger.kt` — KDoc (строки 3-6):
  ```kotlin
  /**
   * Лог ядра: предупреждения, которые не ошибки, — например `accept` после отмены scope фичи (сигнал утечки).
   * Владелец передаёт его в `Feature.start(scope, logger)`; экран Strata передаёт лог экрана сам.
   */
  ```
- [x] 3. Обновить дамп ABI: `./gradlew :strata-core:updateLegacyAbi` — `BUILD SUCCESSFUL`; в `git diff strata-core/api` — удалён класс `io/github/nakulov/strata/core/log/StrataCore`, вместо `start (Lkotlinx/coroutines/CoroutineScope;)V` — `start (Lkotlinx/coroutines/CoroutineScope;Lio/github/nakulov/strata/core/log/StrataCoreLogger;)V` и `start$default`
- [x] 4. Запустить `./gradlew :strata-core:desktopTest --tests '*FeatureSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-core:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест, код и дамп вместе

### Задача 5: README ядра — раздел «Лог»
- Изменить: `strata-core/README.md:119-126` — лог передаётся в `start`

Тест: не применим — документация.

- [ ] 1. Раздел «Лог» (строки 119-126) заменяется на:
  ````markdown
  ## Лог

  Фича пишет предупреждения в лог, который получила в `start`; по умолчанию — `Log.w` с тегом `Strata` на Android,
  `System.err` на десктопе. Экран Strata передаёт фичам лог экрана (`LocalStrataScreenLogger`). Фича вне экрана —
  лог вторым аргументом:

  ```kotlin
  feature.start(scope, StrataCoreLogger { message -> Timber.w(message) })
  ```
  ````
- [ ] 2. Проверить: `grep -rn 'StrataCore\.' strata-core/README.md` — пусто
- [ ] 3. Коммит

### Задача 6: `StrataViewModel` передаёт фичам лог экрана
- Изменить: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/viewmodel/StrataViewModel.kt:64-67,132-137` — KDoc `connect`, адаптер в `start`
- Изменить: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/viewmodel/StrataViewModelSpec.kt` — случай предупреждения ядра
- Изменить: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/viewmodel/StrataViewModelSpecData.kt` — ожидаемое сообщение

Изменение поведения: тест компилируется на старом коде (`start(scope)` с логгером по умолчанию).

- [ ] 1. Падающий тест.
  `StrataViewModelSpecData.kt` — после `VIEW_MODEL_FOREIGN_EVENT`:
  ```kotlin
  const val VIEW_MODEL_CANCELLED_ACCEPT = "ScreenTestFeature: accept после отмены scope — Count(value=7)"
  ```
  `StrataViewModelSpec.kt` — после случая «повторное подключение заменяет Router» (перед `// Ошибка в корутине viewModelScope…`):
  ```kotlin
      given(name = "accept после отмены viewModelScope") {
          viewModel.connect(
              handle = SavedStateHandle(),
              router = router,
              logger = logger,
          )
          viewModel.viewModelScope
              .cancel()
          `when` {
              feature.accept(ScreenTestAction.Count(value = VIEW_MODEL_SAVED_COUNT))
              then {
                  verifySequence { logger.warn(VIEW_MODEL_CANCELLED_ACCEPT) }
              }
          }
      }
  ```
  Импорты (по алфавиту): `androidx.lifecycle.viewModelScope`, `kotlinx.coroutines.cancel`.
- [ ] 2. Запустить `./gradlew :strata-screen:desktopTest --tests '*StrataViewModelSpec*'` — падает: `Verification failed` … `warn(eq(ScreenTestFeature: accept после отмены scope — Count(value=7)))` … `was not called` (предупреждение ушло в `System.err` по умолчанию)
- [ ] 3. Минимальный код: `StrataViewModel.kt`.
  - импорт (по алфавиту): `io.github.nakulov.strata.core.log.StrataCoreLogger`
  - KDoc `connect` (строки 64-67):
    ```kotlin
        /**
         * Подключение экрана: Router — при каждом (после поворота экран создаёт новый), хранилище и лог — при первом:
         * восстановление фич, запуск с логом экрана, [onCreate].
         */
    ```
  - `start` (строки 132-137):
    ```kotlin
        private fun start(feature: Feature<*, *, *, *>) {
            feature.start(viewModelScope, StrataCoreLogger { message -> logger.warn(message) })
            feature.news
                .onEach { news -> deliver(news) }
                .launchIn(viewModelScope)
        }
    ```
- [ ] 4. Запустить `./gradlew :strata-screen:desktopTest --tests '*StrataViewModelSpec*'` — `BUILD SUCCESSFUL`
- [ ] 5. Запустить `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [ ] 6. Коммит — тест и код вместе

### Приёмка
- [ ] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: `grep -rnE 'StrataCore\b|mockkObject' strata-core strata-screen --include=*.kt --include=*.md` — пусто
- [ ] Крайние случаи обработаны: `start(scope)` без логгера компилируется (`strata-core-test/.../FeatureTest.kt:37`), повторный `start` — прежний `IllegalStateException`
- [ ] Документация: `strata-core/README.md` — раздел «Лог» (задача 5)

## PR 3: обёртки screen и navigation без тестов
**Объём:** спеки обёрток strata-screen и strata-navigation удалены, обёртки исключены из kover; ≈ 10 файлов

### Задача 7: обёртки strata-screen — вне покрытия
- Удалить: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/log/StderrLoggerSpec.kt`, `StderrLoggerSpecData.kt`
- Удалить: `strata-screen/src/androidHostTest/kotlin/io/github/nakulov/strata/screen/log/AndroidLoggerSpec.kt`, `AndroidLoggerSpecData.kt`
- Изменить: `strata-screen/build.gradle.kts:39` — исключение обёрток

Тест: не применим — удаляются тесты обёрток; проверка — порог kover в `check`.

- [ ] 1. Удалить четыре файла: `git rm` с путями выше
- [ ] 2. `strata-screen/build.gradle.kts` — в блоке `excludes` после `classes(…RememberHideReasonSource_androidKt…)`:
  ```kotlin
                  // Обёртка системного вызова без логики — тест проверял бы JDK/Android.
                  // Появилась логика — исключение снимается, нужен тест.
                  classes(
                      "io.github.nakulov.strata.screen.log.StderrLogger",
                      "io.github.nakulov.strata.screen.log.AndroidLogger",
                  )
  ```
- [ ] 3. Запустить `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL` (порог `coverageMinBound = 99` не снижен)
- [ ] 4. Коммит

### Задача 8: обёртки лога strata-navigation — вне покрытия
- Удалить: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/log/StderrLoggerSpec.kt`
- Удалить: `strata-navigation/src/androidHostTest/kotlin/io/github/nakulov/strata/navigation/log/AndroidLoggerSpec.kt`
- Изменить: `strata-navigation/build.gradle.kts` — блок kover

Тест: не применим — удаляются тесты обёрток; проверка — порог kover в `check`.

- [ ] 1. Удалить два файла: `git rm` с путями выше
- [ ] 2. `strata-navigation/build.gradle.kts` — после блока `standards { … }` в конце файла:
  ```kotlin

  kover {
      reports {
          filters {
              excludes {
                  // Обёртка системного вызова без логики — тест проверял бы JDK/Android.
                  // Появилась логика — исключение снимается, нужен тест.
                  classes(
                      "io.github.nakulov.strata.navigation.log.StderrLogger",
                      "io.github.nakulov.strata.navigation.log.AndroidLogger",
                  )
              }
          }
      }
  }
  ```
- [ ] 3. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL` (порог `coverageMinBound = 96` не снижен)
- [ ] 4. Коммит

### Задача 9: `UuidSupplier` — вне покрытия
- Удалить: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/UuidSupplierSpec.kt`, `UuidSupplierSpecData.kt` — проверяют библиотеку, не наш код
- Изменить: `strata-navigation/build.gradle.kts` — `UuidSupplier` в исключениях

Тест: не применим — удаляется тест обёртки; проверка — порог kover в `check`.

- [ ] 1. Удалить два файла: `git rm` с путями выше
- [ ] 2. `strata-navigation/build.gradle.kts` — в `classes(…)` задачи 8 третьей строкой:
  ```kotlin
                      "io.github.nakulov.strata.navigation.UuidSupplier",
  ```
- [ ] 3. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [ ] 4. Коммит

### Приёмка
- [ ] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: у каждой обёртки (`StderrLogger`, `AndroidLogger` в core/screen/navigation, `UuidSupplier`) — исключение kover с комментарием-причиной
- [ ] Крайние случаи обработаны: пороги `strata-core = 100`, `strata-screen = 99`, `strata-navigation = 96` не снижены
- [ ] Последний блок: критерии цели из «Обзора» — по пунктам:
  - `grep -rnE 'setErr|mockkStatic|mockkObject' strata-core/src strata-screen/src strata-navigation/src` — пусто;
  - `StrataCore` удалён, логгер — параметр `Feature.start`, экран передаёт свой лог (PR 2);
  - `./gradlew check` зелёный.

## Открыто
- нет

## После завершения
- Ручная проверка: `./gradlew :sample:app-desktop:run` — окно sample открывается, счётчик и навигация работают как до задачи, в консоли нет новых предупреждений Strata.
