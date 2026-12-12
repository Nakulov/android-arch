# Ядро MVI

**Цель:** ядро MVI `strata-core` на чистом Kotlin (coroutines и serialization-core) и тестовый артефакт `strata-core-test`.
**Архитектура:** фича — именованный наследник `Feature`: действия (`Wish` снаружи, `Internal` из Processor) идут в одну очередь `Channel(UNLIMITED)`, Actor запускает обработчик по стратегии, каждый Effect проходит PreProcessor → Reducer → PostProcessor в одной корутине на scope владельца. Маркеры проверяются при компиляции (контравариантный `FeatureHandle<in ACTION>` и `Next<out A : Internal>`), ошибки обработчика решает `onError`. `strata-core-test` даёт `FakeFeatureHandle` и `feature.test(scope)`.
**Стек:** Kotlin Multiplatform 2.5.0 (Android, desktop), kotlinx-coroutines 1.11.0, kotlinx-serialization-core 1.13.0; тесты — Kotest 6 через KotestKit 2.3.1, MockK 1.14.13, kotlinx-coroutines-test.

---

## Ограничения
- `explicitApi()` и `abiValidation()` (`build-logic/.../PublicApi.kt:15-16`): у публичного — явная видимость, дампы `api/android` и `api/desktop` коммитятся вместе с кодом, `check` зависит от `checkLegacyAbi`.
- detekt без бейзлайна, порог покрытия `coverageMinBound` у каждого `strata-*` — замер, не снижается (`plans/journal/groom-21.md:28`, KT-TEST-7).
- Kover считает `androidMain` в пороге (опыт в копии `origin/dev`: Android-`actual` без тестов — `lines covered percentage is 50.000000`; с host-тестами Android — `100%`). До PR 6 тесты `commonTest` идут только на desktop (`build-logic/.../KotlinMultiplatform.kt:34`), кода в `androidMain` до PR 6 нет; PR 6 включает host-тесты Android.
- Зависимости ядра — только kotlinx-coroutines и kotlinx-serialization-core (`plans/journal/groom-3.md:28`).
- Перед `task start` локальная `dev` подтягивает `origin/dev` (коммит #22 с `standards.kotlin` и порогом покрытия).
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: маркеры `Action` / `Wish` / `Internal`, реакции `Out` / `Next`, `Actor` с `Handler` и `Strategy` (Latest / Sequential / Merge), `Reducer`, `PreProcessor` / `PostProcessor`, `FeatureHandle` с `accept`, `Feature` с циклом доставки, `Saver` с `StateEncoder` / `StateDecoder`, лог `StrataCoreLogger`; модуль `strata-core-test` — `FakeFeatureHandle` и `feature.test(scope)`; README ядра.
- Какую проблему решает, что даёт: нет ядра MVI без Android и DI; в jisho события терялись (`DROP_OLDEST`, catch без emit), роли смешивались, базовые классы трудно тестировать. Ядро доставляет без потерь, маркеры проверяет компилятор, ошибку обработчика нельзя проглотить молча.
- Как встраивается: `strata-screen` (#4) запускает фичи в `viewModelScope`, сохраняет их через `saveState` / `restoreState`; шаги мастера получают `FeatureHandle`.
- Критерии цели:
  - `./gradlew check` — `BUILD SUCCESSFUL`, порог покрытия `strata-core` и `strata-core-test` — 100;
  - тесты: порядок и отсутствие потерь (до старта и до подписки на News), `Next` — после уже отправленных;
  - тесты: `Latest` / `Sequential` / `Merge`;
  - тесты: `onError` → Effect, `null` → исключение пробрасывается, отмена не попадает в `onError`;
  - тесты: `accept` до старта ждёт в очереди, после отмены scope — игнорируется с записью в лог;
  - тесты: действие с двумя маркерами — `IllegalArgumentException` в `accept` и `Next`;
  - тесты: повторный `start` — `IllegalStateException`; Wish без обработчика и второй обработчик на тип — ошибка;
  - тесты: `saveState` / `restoreState`, восстановление после `start` — `IllegalStateException`;
  - тесты: лог платформы на Android (`Log.w`) и десктопе (`System.err`);
  - тесты `strata-core-test`: `FakeFeatureHandle` записывает Wish снимком и отдаёт заданное состояние; `feature.test` записывает News;
  - вручную: `Next(Wish)` и `accept(Internal)` не компилируются (приёмка PR 1 и PR 3);
  - README `strata-core`: соглашение «наследник только передаёт части», поток для I/O двумя способами, ошибки, News, сохранение, лог, тесты.

## Контекст
- Задействованные файлы:
  - `strata-core/build.gradle.kts` — сейчас `strata.library`, `detekt { config.from(detekt-project.yml) }` (исключение `ClassSignature` для тестов KMP, PR #24) и `coverageMinBound = 100`;
  - `gradle/libs.versions.toml` — нет coroutines, serialization, mockk;
  - `settings.gradle.kts:65` — `include(":strata-core")`, сюда же `:strata-core-test`;
  - `strata-core/api/android/strata-core.api`, `strata-core/api/desktop/strata-core.api` — пустые дампы;
  - `build-logic/.../KotlinMultiplatform.kt:20-28` — настройка Android-цели, `:34` — комментарий «Android host-тесты выключены»;
  - `build-logic/.../Namespace.kt:10` — `:strata-core-test` → пакет `io.github.nakulov.strata.core.test`;
  - `build-logic/.../KotlinMultiplatform.kt:29-32` — `kotestkit` в `commonTest` каждого `strata-*`.
- Паттерны: исходников Strata ещё нет — стиль, имена и тесты по банку (BANK-1, BANK-2). KotestKit 2.3.1 (`io.github.nakulov.kotestkit`): `` `when` ``, `then`, `shouldReturnTest`, `shouldThrowWithMessageTest`, `withGivens` (тело — контейнер `given`), `case`, `TestOptions`; его POM — Kotest 6.2.6 без MockK и coroutines-test, их подключаем сами.
- Зависимости: решения груминга #3 (`plans/journal/groom-3.md`) и ядра из #1 (`plans/journal/groom-1.md:13-31`).
- Проверено опытом: AGP 9.5.3 — `withHostTest { isReturnDefaultValues }` у Android-цели KMP, задача `testAndroidHostTest`, у Kover — вариант `Android`; Kotlin 2.5.0 — `@SubclassOptInRequired` без `@OptIn(ExperimentalSubclassOptIn::class)` и без предупреждений.

## Структура файлов
Пути исходников: `strata-core/src/<набор>/kotlin/io/github/nakulov/strata/core/`, `strata-core-test/src/<набор>/kotlin/io/github/nakulov/strata/core/test/` — ниже сокращены до `core/<набор>/` и `core-test/<набор>/`.

Действия и реакции:
- Создать: `core/commonMain/Action.kt` — маркер действия фичи; вход: `internal fun Action.requireSingleMarker()`
- Создать: `core/commonMain/Wish.kt` — маркер действия снаружи
- Создать: `core/commonMain/Internal.kt` — маркер внутреннего действия
- Создать: `core/commonMain/Reaction.kt` — реакция Processor: `Out(news)` / `Next(action)`
- Создать: `core/commonTest/TestAction.kt` — общие тестовые действия ядра
- Создать: `core/commonTest/CoreSpecData.kt` — общие тестовые значения ядра
- Создать: `core/commonTest/ReactionSpec.kt` — `Out`, `Next`, два маркера

Actor:
- Создать: `core/commonMain/Strategy.kt` — стратегия параллельности
- Создать: `core/commonMain/Handler.kt` — обработчик-класс
- Создать: `core/commonMain/Actor.kt` — регистрация обработчиков и маршрутизация; вход: `internal fun createActionConsumer(scope, effectConsumer): (ACTION, STATE) -> Unit`
- Создать: `core/commonMain/HandlerRunner.kt` — выполнение одного обработчика по стратегии с `onError`
- Создать: `core/commonTest/ActorSpec.kt`, `ActorSpecData.kt` — стратегии, ошибки, маршрутизация

FeatureHandle:
- Создать: `core/commonMain/StrataTestApi.kt` — маркер согласия на наследование `FeatureHandle`
- Создать: `core/commonMain/FeatureHandle.kt` — состояние и приём Wish; вход: `fun <W : Wish> FeatureHandle<W, *>.accept(wish: W)`
- Создать: `core/commonTest/RecordingFeatureHandle.kt` — двойник для спеки `accept`
- Создать: `core/commonTest/FeatureHandleSpec.kt` — `accept`

Saver:
- Создать: `core/commonMain/Saver.kt` — что фича сохраняет; вход: `internal fun encode(state, encoder)`, `internal fun decode(initial, decoder)`
- Создать: `core/commonMain/StateEncoder.kt` — кодирование в хранилище владельца
- Создать: `core/commonMain/StateDecoder.kt` — чтение из хранилища владельца
- Создать: `core/commonTest/SaverSpec.kt`, `SaverSpecData.kt` — кодирование и восстановление

Feature:
- Создать: `core/commonMain/Reducer.kt`, `PreProcessor.kt`, `PostProcessor.kt` — чистые части фичи
- Создать: `core/commonMain/Feature.kt` — цикл доставки, запуск, сохранение; лог `accept` после отмены (PR 7)
- Создать: `core/commonTest/TestFeature.kt` — тестовая фича
- Создать: `core/commonTest/FeatureSpec.kt`, `FeatureSpecData.kt` — порядок, Next, запуск, отмена, сохранение; лог (PR 7)

Лог:
- Изменить: `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/KotlinMultiplatform.kt:27`, `:34` — host-тесты Android
- Создать: `core/commonMain/StrataCoreLogger.kt` — интерфейс лога
- Создать: `core/commonMain/StrataCore.kt` — заменяемый лог ядра
- Создать: `core/commonMain/PlatformLogger.kt` — `expect` лог платформы
- Создать: `core/androidMain/PlatformLogger.android.kt` — `Log.w`
- Создать: `core/desktopMain/PlatformLogger.desktop.kt` — `System.err`; вход: `internal fun createStreamLogger(stream: PrintStream)`
- Создать: `core/androidHostTest/PlatformLoggerSpec.kt` — `Log.w` с тегом `Strata`
- Создать: `core/desktopTest/PlatformLoggerSpec.kt` — запись в поток

strata-core-test:
- Изменить: `settings.gradle.kts:65` — `include(":strata-core-test")`
- Создать: `strata-core-test/build.gradle.kts` — модуль, зависимость от ядра, порог
- Создать: `core-test/commonMain/FakeFeatureHandle.kt` — двойник `FeatureHandle`
- Создать: `core-test/commonTest/StepAction.kt`, `FakeFeatureHandleSpec.kt` — запись Wish и состояние
- Создать: `core-test/commonMain/FeatureTest.kt` — `feature.test(scope)`
- Создать: `core-test/commonTest/StepFeature.kt`, `FeatureTestSpec.kt`, `FeatureTestSpecData.kt` — запуск и запись News

Сборка и документация:
- Изменить: `gradle/libs.versions.toml` — coroutines, coroutines-test, mockk (PR 2), serialization-core (PR 4)
- Изменить: `strata-core/build.gradle.kts` — зависимости (PR 2, PR 4)
- Изменить: `strata-core/api/android/strata-core.api`, `strata-core/api/desktop/strata-core.api` — дампы API, порождаются `updateLegacyAbi`
- Создать: `strata-core-test/api/android/strata-core-test.api`, `strata-core-test/api/desktop/strata-core-test.api` — дампы API
- Создать: `strata-core/README.md` — как писать фичу

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подход и архитектура: из груминга #3 — пункты 1–7 (`plans/journal/groom-3.md:9-37`); открытые вопросы груминга решены здесь.
- Решения:
  - Восстановление до `start` — `Feature.saveState(encoder: StateEncoder<R>): R?` и `Feature.restoreState(decoder: StateDecoder)`; `Saver` сам связывает `SAVED` с сериализатором (`internal encode` / `decode`) — экран #4 пишет без generic-параметров и приведений; выбор пользователя (вариант А).
  - `FakeFeatureHandle` — `FeatureHandle` с публичным конструктором под `@SubclassOptInRequired(StrataTestApi::class)`, `internal fun send` проверяет маркеры и вызывает `protected abstract fun receive`; запись синхронная, без scope; выбор пользователя (вариант А). Изменено при плане: груминг записал `internal constructor` (`groom-3.md:30`).
  - `Reaction.Next` — публичный конструктор с проверкой маркеров в `init`, а не `internal constructor` из прототипа (`groom-3.md:18`): с `internal` Processor пользователя не создаст `Next`; запрет `Next(Wish)` даёт граница `out A : Internal`. Изменено при плане, согласовано пользователем.
  - `Feature.state` и `Feature.receive` — `final override`: наследник не обойдёт цикл доставки (`groom-3.md:13`).
  - Отмена в `onError` не попадает: после перехвата `currentCoroutineContext().ensureActive()` пробрасывает отмену корутины мимо `onError`; `CancellationException` без отмены (`withTimeout` внутри обработчика) — ошибка и идёт в `onError`, а не молча завершает обработчик. Уточнено при плане.
  - Параметр лямбды `onError` → `errorFunction` (KT-NAME-11: функциональный тип с суффиксом); метод класса `Handler.onError` — без изменений. Изменено при плане.
  - Обработчик получает снимок состояния на момент запуска: `(action, state) -> Flow<Effect>` (`groom-3.md:33`); актуальное состояние — через новое действие (`Next`).
  - Маршрут обработчика — по точному классу действия; приведение `action as A` — проверяемое (reified `A` в `on` / `handle`), без `@Suppress("UNCHECKED_CAST")`.
  - Очередь фичи — `Channel<() -> Unit>(UNLIMITED)`: `accept`, `Next` и Effect ставят задачу, одна корутина выполняет их по порядку.
  - Host-тесты Android включаются для всех `strata-*` (PR 6): `commonTest` идёт и на Android JVM, код `androidMain` выполняется в тестах и входит в порог; `isReturnDefaultValues = false` — неподменённый вызов Android API в тесте падает. Меняет решение #20 «Android host-тесты выключены»; выбор пользователя.
  - Отклонение от KT-KIT-3 согласовано пользователем: `RecordingFeatureHandle` — ручной двойник, MockK подменил бы и `final send`, проверка маркеров не выполнилась бы.
  - Подавления detekt — согласуются этим планом (KT-DOC-7): `TooGenericExceptionCaught` на параметре `catch` в `HandlerRunner.execute` — граница обработчика, любое исключение решает фича в `onError`; `AbstractClassCanBeConcreteClass` на `Actor` и `Feature`, если detekt его выдаст, — `abstract` нужен, чтобы у каждой фичи и Actor был свой именованный тип (`groom-3.md:13`).
  - Строка, которая встречается в тесте один раз, остаётся литералом (KT-CLASS-3 требует константу только для повтора); константа одной спеки — `private const` в её файле (KT-CLASS-1); общие значения нескольких спек — `CoreSpecData.kt`.
  - Порядок блоков: Saver (PR 4) до Feature (PR 5) — `Feature` сразу пишется с `saveState` / `restoreState`; лог (PR 6) отдельно от записи `accept` после отмены (PR 7) — оба блока укладываются в лимит.
- Как вписывается в систему: `strata-screen` (#4) — `start(viewModelScope)`, `news`, `saveState` / `restoreState` через `SavedState`; навигация от ядра не зависит.
- Обратная совместимость: не нужна — у ядра ещё нет пользователей.
- Запасной: проверка маркеров в рантайме вместо компиляции — переходим, если `Next(Wish)` или `accept(Internal)` компилируются (ручная проверка в приёмке PR 1 и PR 3).
- Отклонено: см. «Отклонено» груминга #3 (`groom-3.md:12-37`); здесь — вариант Б восстановления (экран сам работает с `Saver` — связь типов уезжает в #4, риск `ClassCastException`); вариант Б фейка (`Feature` с записывающим Actor — асинхронная запись, нужен scope, логика в `init` наследника); `internal constructor` у `Next` (Processor не создаст реакцию); 4 блока PR (не укладываются в лимит 10 файлов); лог Android через `System.err` общим JVM-кодом (меняет решение груминга `Log.w` с тегом `Strata`); исключение `PlatformLogger.android.kt` из Kover (KT-TEST-7 разрешает исключать только точку входа).

## Технические детали
- Структуры данных и изменения:
  - `Feature<ACTION : Action, STATE, EFFECT : Any, NEWS : Any>` наследует `FeatureHandle<ACTION, STATE>`; `state: StateFlow<STATE>`, `news: Flow<NEWS>` (один получатель), `start(scope)`, `saveState`, `restoreState`;
  - `FeatureHandle<in ACTION : Action, out STATE>` — `state`, `internal send`, `protected abstract receive`; расширение `accept` только для `W : Wish`;
  - `Reaction<out ACTION : Action, out NEWS : Any>` — `Out<NEWS>(news) : Reaction<Nothing, NEWS>`, `Next<A : Internal>(action) : Reaction<A, Nothing>`;
  - `Actor<ACTION, STATE, EFFECT>` — `protected inline on<A>(strategy, errorFunction, handleFunction)`, `protected inline handle<A>(handler)`;
  - `Handler<A, STATE, EFFECT>(strategy)` — `handle(action, state): Flow<EFFECT>`, `onError(action, error): EFFECT?`;
  - `Saver<STATE, SAVED : Any>(serializer: KSerializer<SAVED>)` — `save`, `restore`.
- Параметры и форматы: ошибки — `IllegalArgumentException` (два маркера, второй обработчик на тип), `IllegalStateException` (Wish без обработчика, повторный `start`, `restoreState` после `start`); тексты сообщений — в коде задач.
- Поток обработки: `accept(wish)` → `send` (проверка маркеров) → `receive` → задача в очередь → цикл: Actor по точному классу → `HandlerRunner` по стратегии → `launch` в scope владельца → Effect → задача в очередь → PreProcessor(`stateBefore`) → реакции → Reducer → `state` → PostProcessor(`stateAfter`) → реакции: `Out` → очередь News, `Next` → `send` в конец очереди.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: Действия с маркерами и реакции Processor
  - [x] Задача 1: Маркеры действий и реакции `Out` / `Next`
  - [x] Приёмка
- PR 2: Actor запускает обработчики по стратегиям
  - [x] Задача 2: Зависимости coroutines и MockK
  - [x] Задача 3: Actor, Handler и стратегии
  - [x] Приёмка
- PR 3: `FeatureHandle` принимает только Wish
  - [x] Задача 4: `FeatureHandle` и `accept`
  - [x] Приёмка
- PR 4: Saver переводит состояние через кодировщик владельца
  - [x] Задача 5: Зависимость serialization-core
  - [x] Задача 6: `Saver`, `StateEncoder`, `StateDecoder`
  - [x] Приёмка
- PR 5: Feature доставляет действия по порядку без потерь
  - [x] Задача 7: Feature с Reducer и Processor
  - [x] Приёмка
- PR 6: Лог ядра на Android и десктопе
  - [x] Задача 8: Host-тесты Android
  - [x] Задача 9: `StrataCoreLogger` и лог платформы
  - [x] Приёмка
- PR 7: `accept` после отмены scope пишется в лог
  - [x] Задача 10: Запись `accept` после отмены
  - [ ] Приёмка
- PR 8: `FakeFeatureHandle` для тестов шагов
  - [ ] Задача 11: Модуль `strata-core-test` и `FakeFeatureHandle`
  - [ ] Приёмка
- PR 9: `feature.test(scope)` и README ядра
  - [ ] Задача 12: `feature.test(scope)`
  - [ ] Задача 13: README `strata-core`
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- Тело задачи #3: «Решено в работе» — PR блоков.

## PR 1: Действия с маркерами и реакции Processor
**Объём:** `Action.kt`, `Wish.kt`, `Internal.kt`, `Reaction.kt`, `TestAction.kt`, `CoreSpecData.kt`, `ReactionSpec.kt`, 2 дампа API; ≈ 9 файлов

### Задача 1: Маркеры действий и реакции `Out` / `Next`
- Создать: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/Action.kt` — маркер и проверка двух маркеров
- Создать: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/Wish.kt` — маркер Wish
- Создать: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/Internal.kt` — маркер Internal
- Создать: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/Reaction.kt` — `Out` / `Next`
- Создать: `strata-core/src/commonTest/kotlin/io/github/nakulov/strata/core/TestAction.kt` — тестовые действия всех спек ядра (сразу все: PR 2 упирается в лимит файлов)
- Создать: `strata-core/src/commonTest/kotlin/io/github/nakulov/strata/core/CoreSpecData.kt` — общие значения спек ядра
- Создать: `strata-core/src/commonTest/kotlin/io/github/nakulov/strata/core/ReactionSpec.kt` — `Out`, `Next`, два маркера
- Изменить: `strata-core/api/android/strata-core.api`, `strata-core/api/desktop/strata-core.api` — порождаются

- [x] 1. Тест: `Out` отдаёт News, `Next` отдаёт действие, `Next` с двумя маркерами — `IllegalArgumentException`

  `TestAction.kt`:
  ```kotlin
  package io.github.nakulov.strata.core

  sealed interface TestAction : Action {

      data class Load(
          val id: Int,
      ) : TestAction, Wish

      data object Fail : TestAction, Wish

      data object Reload : TestAction, Internal

      data object Ambiguous : TestAction, Wish, Internal
  }
  ```

  `CoreSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.core

  const val INITIAL_STATE = 0
  const val FIRST_ID = 1
  const val SECOND_ID = 2
  const val AMBIGUOUS_MESSAGE = "Действие помечено и Wish, и Internal: Ambiguous"
  ```

  `ReactionSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.core

  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
  import io.kotest.core.spec.style.BehaviorSpec

  private const val NEWS_TEXT = "новость"

  class ReactionSpec : BehaviorSpec({
      shouldReturnTest(expected = NEWS_TEXT) {
          Reaction.Out(news = NEWS_TEXT)
              .news
      }
      shouldReturnTest(expected = TestAction.Reload) {
          Reaction.Next(action = TestAction.Reload)
              .action
      }
      shouldThrowWithMessageTest<IllegalArgumentException>(message = AMBIGUOUS_MESSAGE) {
          Reaction.Next(action = TestAction.Ambiguous)
      }
  })
  ```
- [x] 2. Минимальный код: маркеры и реакции

  `Action.kt`:
  ```kotlin
  package io.github.nakulov.strata.core

  /**
   * Действие фичи. Тип действий фичи — `sealed interface`, наследник [Action]; каждое действие помечено ровно одним
   * маркером: [Wish] приходит снаружи через `accept`, [Internal] порождает Processor через [Reaction.Next].
   */
  public interface Action

  // Действие с двумя маркерами компилятор пропускает — проверка при отправке, всегда, не только в debug.
  internal fun Action.requireSingleMarker() {
      require(!(this is Wish && this is Internal)) {
          "Действие помечено и Wish, и Internal: $this"
      }
  }
  ```

  `Wish.kt`:
  ```kotlin
  package io.github.nakulov.strata.core

  /**
   * Маркер действия, которое приходит в фичу снаружи — от ViewModel через `accept`.
   */
  public interface Wish : Action
  ```

  `Internal.kt`:
  ```kotlin
  package io.github.nakulov.strata.core

  /**
   * Маркер внутреннего действия: его порождает только Processor через [Reaction.Next], снаружи его не отправить.
   */
  public interface Internal : Action
  ```

  `Reaction.kt`:
  ```kotlin
  package io.github.nakulov.strata.core

  /**
   * Реакция Processor на Effect: [Out] — News за границу фичи, [Next] — внутреннее действие обратно в её Actor.
   */
  public sealed interface Reaction<out ACTION : Action, out NEWS : Any> {

      /**
       * News за границу фичи: навигация, View, другие фичи.
       */
      public data class Out<out NEWS : Any>(
          public val news: NEWS,
      ) : Reaction<Nothing, NEWS>

      /**
       * Внутреннее действие: встаёт в конец очереди фичи после уже отправленных. Wish не компилируется — граница
       * [Internal]; действие с двумя маркерами — [IllegalArgumentException].
       */
      public data class Next<out ACTION : Internal>(
          public val action: ACTION,
      ) : Reaction<ACTION, Nothing> {

          init {
              action.requireSingleMarker()
          }
      }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-core:desktopTest --tests '*ReactionSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Обновить дампы `./gradlew :strata-core:updateLegacyAbi` — `BUILD SUCCESSFUL`, в дампах `Action`, `Wish`, `Internal`, `Reaction$Out`, `Reaction$Next`; затем `./gradlew :strata-core:check` — `BUILD SUCCESSFUL` (падение: имя правила detekt или порог покрытия — непокрытая строка: новый случай теста по KT-TEST-7; строку не покрыть — остановиться и спросить)
- [x] 5. Коммит — тест, код и дампы вместе

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: маркеры и реакции есть в дампах API
- [x] Крайние случаи обработаны: `Next` с двумя маркерами — исключение
- [x] Вручную: временно дописать в `ReactionSpec` строку `Reaction.Next(action = TestAction.Load(id = FIRST_ID))` — `./gradlew :strata-core:compileTestKotlinDesktop` падает с `actual type is 'TestAction.Load'` (или `'Load'`), но `'Internal' was expected`; строку убрать. Компилируется — запасной путь (проверка в рантайме): остановиться и спросить

## PR 2: Actor запускает обработчики по стратегиям
**Объём:** `libs.versions.toml`, `strata-core/build.gradle.kts`, `Strategy.kt`, `Handler.kt`, `Actor.kt`, `HandlerRunner.kt`, `ActorSpec.kt`, `ActorSpecData.kt`, 2 дампа API; ≈ 10 файлов

### Задача 2: Зависимости coroutines и MockK
- Изменить: `gradle/libs.versions.toml` — версии и библиотеки
- Изменить: `strata-core/build.gradle.kts` — зависимости ядра и тестов

Тест: не применим — сборка без логики; проверка — сборка модуля.

- [x] 1. `gradle/libs.versions.toml` — в `[versions]` после `standards`:
  ```toml
  kotlinx-coroutines = "1.11.0"
  mockk = "1.14.13"
  ```
  В `[libraries]` перед `# Sample`:
  ```toml
  # Strata
  kotlinx-coroutines-core = { module = "org.jetbrains.kotlinx:kotlinx-coroutines-core", version.ref = "kotlinx-coroutines" }

  ```
  В `# Tests` после `kotestkit`:
  ```toml
  kotlinx-coroutines-test = { module = "org.jetbrains.kotlinx:kotlinx-coroutines-test", version.ref = "kotlinx-coroutines" }
  mockk = { module = "io.mockk:mockk", version.ref = "mockk" }
  ```
- [x] 2. `strata-core/build.gradle.kts` целиком:
  ```kotlin
  plugins {
      alias(libs.plugins.strata.library)
  }

  kotlin {
      sourceSets {
          commonMain.dependencies {
              api(libs.kotlinx.coroutines.core)
          }
          commonTest.dependencies {
              implementation(libs.kotlinx.coroutines.test)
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
- [x] 3. Запустить `./gradlew :strata-core:check` — `BUILD SUCCESSFUL`
- [x] 4. Коммит

### Задача 3: Actor, Handler и стратегии
- Создать: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/Strategy.kt`
- Создать: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/Handler.kt`
- Создать: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/Actor.kt`
- Создать: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/HandlerRunner.kt`
- Создать: `strata-core/src/commonTest/kotlin/io/github/nakulov/strata/core/ActorSpec.kt`, `ActorSpecData.kt`
- Изменить: `strata-core/api/android/strata-core.api`, `strata-core/api/desktop/strata-core.api` — порождаются

- [x] 1. Тест: стратегии, `onError` → Effect, `onError` → `null`, отмена без `onError`, нет обработчика, второй обработчик

  `ActorSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.core

  import kotlinx.coroutines.delay
  import kotlinx.coroutines.flow.Flow
  import kotlinx.coroutines.flow.flow

  const val ERROR_EFFECT = -1
  const val SHORT_DELAY = 100L
  const val LONG_DELAY = 200L
  const val TOTAL_DELAY = 300L
  const val FAIL_MESSAGE = "сбой обработчика"

  fun makeActor(
      loadStrategy: Strategy,
      loadFunction: (TestAction.Load) -> Flow<Int>,
      loadErrorFunction: (Throwable) -> Int?,
      failHandler: Handler<TestAction.Fail, Int, Int>,
  ): Actor<TestAction, Int, Int> {
      return object : Actor<TestAction, Int, Int>() {

          init {
              on<TestAction.Load>(loadStrategy, loadErrorFunction) { load, _ -> loadFunction(load) }
              handle(failHandler)
          }
      }
  }

  fun makeDelayedFlow(effect: Int, delayMillis: Long): Flow<Int> {
      return flow {
          delay(delayMillis)
          emit(effect)
      }
  }

  fun makeFailingFlow(error: Throwable): Flow<Int> {
      return flow { throw error }
  }
  ```

  `ActorSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.core

  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.kotestkit.withGivens
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.confirmVerified
  import io.mockk.every
  import io.mockk.justRun
  import io.mockk.mockk
  import io.mockk.verifySequence
  import kotlinx.coroutines.ExperimentalCoroutinesApi
  import kotlinx.coroutines.flow.Flow
  import kotlinx.coroutines.test.TestScope
  import kotlinx.coroutines.test.advanceTimeBy
  import kotlinx.coroutines.test.runCurrent
  import kotlinx.coroutines.test.runTest

  @OptIn(ExperimentalCoroutinesApi::class)
  class ActorSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val loadFunction = mockk<(TestAction.Load) -> Flow<Int>>()
      val loadErrorFunction = mockk<(Throwable) -> Int?>()
      val failHandler = mockk<Handler<TestAction.Fail, Int, Int>> {
          every { strategy } returns Strategy.Merge
      }
      val effectConsumer = mockk<(Int) -> Unit> {
          justRun { this@mockk(any()) }
      }
      val castFunction = mockk<(TestAction) -> TestAction.Fail>()
      val mergeActor = makeActor(
          loadStrategy = Strategy.Merge,
          loadFunction = loadFunction,
          loadErrorFunction = loadErrorFunction,
          failHandler = failHandler,
      )

      given(name = "Latest: второй Load, пока первый выполняется") {
          every { loadFunction(TestAction.Load(id = FIRST_ID)) } returns makeDelayedFlow(FIRST_ID, SHORT_DELAY)
          every { loadFunction(TestAction.Load(id = SECOND_ID)) } returns makeDelayedFlow(SECOND_ID, SHORT_DELAY)
          val actor = makeActor(
              loadStrategy = Strategy.Latest,
              loadFunction = loadFunction,
              loadErrorFunction = loadErrorFunction,
              failHandler = failHandler,
          )
          `when` {
              runTest {
                  val actionConsumer = actor.createActionConsumer(backgroundScope, effectConsumer)
                  actionConsumer(TestAction.Load(id = FIRST_ID), INITIAL_STATE)
                  runCurrent()
                  actionConsumer(TestAction.Load(id = SECOND_ID), INITIAL_STATE)
                  advanceTimeBy(SHORT_DELAY)
                  runCurrent()
              }
              then {
                  verifySequence { effectConsumer(SECOND_ID) }
                  confirmVerified(loadErrorFunction)
              }
          }
      }
      withGivens(
          nameFn = { case -> "${case.arg1}: второй Load короче первого" },
          case(
              arg1 = Strategy.Sequential,
              arg2 = FIRST_ID,
              arg3 = SECOND_ID,
          ),
          case(
              arg1 = Strategy.Merge,
              arg2 = SECOND_ID,
              arg3 = FIRST_ID,
          ),
      ) { strategy, firstEffect, secondEffect ->
          every { loadFunction(TestAction.Load(id = FIRST_ID)) } returns makeDelayedFlow(FIRST_ID, LONG_DELAY)
          every { loadFunction(TestAction.Load(id = SECOND_ID)) } returns makeDelayedFlow(SECOND_ID, SHORT_DELAY)
          val actor = makeActor(
              loadStrategy = strategy,
              loadFunction = loadFunction,
              loadErrorFunction = loadErrorFunction,
              failHandler = failHandler,
          )
          `when` {
              runTest {
                  val actionConsumer = actor.createActionConsumer(backgroundScope, effectConsumer)
                  actionConsumer(TestAction.Load(id = FIRST_ID), INITIAL_STATE)
                  actionConsumer(TestAction.Load(id = SECOND_ID), INITIAL_STATE)
                  advanceTimeBy(TOTAL_DELAY)
                  runCurrent()
              }
              then {
                  verifySequence {
                      effectConsumer(firstEffect)
                      effectConsumer(secondEffect)
                  }
              }
          }
      }
      given(name = "обработчик-лямбда упал, onError вернул Effect") {
          val error = IllegalStateException(FAIL_MESSAGE)
          every { loadFunction(TestAction.Load(id = FIRST_ID)) } returns makeFailingFlow(error)
          every { loadErrorFunction(error) } returns ERROR_EFFECT
          `when` {
              runTest {
                  val actionConsumer = mergeActor.createActionConsumer(backgroundScope, effectConsumer)
                  actionConsumer(TestAction.Load(id = FIRST_ID), INITIAL_STATE)
                  runCurrent()
              }
              then {
                  verifySequence { effectConsumer(ERROR_EFFECT) }
              }
          }
      }
      given(name = "обработчик-класс упал, onError вернул null") {
          val error = IllegalStateException(FAIL_MESSAGE)
          every { failHandler.handle(TestAction.Fail, INITIAL_STATE) } returns makeFailingFlow(error)
          every { failHandler.onError(TestAction.Fail, error) } returns null
          shouldThrowWithMessageTest<IllegalStateException>(message = FAIL_MESSAGE) {
              runTest {
                  val actionConsumer = mergeActor.createActionConsumer(backgroundScope, effectConsumer)
                  actionConsumer(TestAction.Fail, INITIAL_STATE)
                  runCurrent()
              }
          }
      }
      shouldThrowWithMessageTest<IllegalStateException>(message = "Нет обработчика для Ambiguous") {
          val actionConsumer = mergeActor.createActionConsumer(TestScope(), effectConsumer)
          actionConsumer(TestAction.Ambiguous, INITIAL_STATE)
      }
      shouldThrowWithMessageTest<IllegalArgumentException>(message = "Второй обработчик для Fail") {
          mergeActor.register(
              TestAction.Fail::class,
              failHandler,
              castFunction,
          )
      }
  })
  ```
- [x] 2. Минимальный код: стратегия, обработчик, Actor, выполнение

  `Strategy.kt`:
  ```kotlin
  package io.github.nakulov.strata.core

  /**
   * Как обработчик принимает действие своего типа, пока предыдущее ещё выполняется.
   */
  public enum class Strategy {
      /** Новое действие отменяет выполняемое — например, поиск по последнему запросу. */
      Latest,

      /** Действия выполняются по очереди: следующее — после завершения предыдущего. */
      Sequential,

      /** Действия выполняются параллельно. */
      Merge,
  }
  ```

  `Handler.kt`:
  ```kotlin
  package io.github.nakulov.strata.core

  import kotlinx.coroutines.flow.Flow

  /**
   * Обработчик действия типа [A] — класс для тяжёлой логики; простую пишут лямбдой `on<A>(…)` в [Actor].
   * Ошибку потока решает [onError]: Effect идёт в очередь фичи, `null` — исключение пробрасывается, приложение
   * падает. Отмена корутины в [onError] не попадает.
   */
  public abstract class Handler<A : Action, in STATE, out EFFECT : Any>(
      public val strategy: Strategy,
  ) {

      public abstract fun handle(action: A, state: STATE): Flow<EFFECT>

      public abstract fun onError(action: A, error: Throwable): EFFECT?
  }
  ```

  `Actor.kt`:
  ```kotlin
  package io.github.nakulov.strata.core

  import kotlinx.coroutines.CoroutineScope
  import kotlinx.coroutines.flow.Flow
  import kotlin.reflect.KClass

  private typealias HandlerRunnerFunction<ACTION, STATE, EFFECT> =
      (CoroutineScope, (EFFECT) -> Unit) -> HandlerRunner<ACTION, *, STATE, EFFECT>

  /**
   * Actor фичи: по действию запускает его обработчик и отдаёт поток Effect. Обработчики регистрируются в `init`
   * наследника — лямбдой [on] или классом [Handler] через [handle]; маршрут — по точному классу действия.
   * Второй обработчик на тот же тип — [IllegalArgumentException] при создании, действие без обработчика —
   * [IllegalStateException] при получении.
   */
  public abstract class Actor<ACTION : Action, STATE, EFFECT : Any> {

      private val runnerFunctions = mutableMapOf<KClass<out ACTION>, HandlerRunnerFunction<ACTION, STATE, EFFECT>>()

      protected inline fun <reified A : ACTION> on(
          strategy: Strategy,
          noinline errorFunction: (Throwable) -> EFFECT?,
          noinline handleFunction: (A, STATE) -> Flow<EFFECT>,
      ) {
          val handler = createLambdaHandler(
              strategy,
              errorFunction,
              handleFunction,
          )
          register(A::class, handler) { action -> action as A }
      }

      protected inline fun <reified A : ACTION> handle(handler: Handler<A, STATE, EFFECT>) {
          register(A::class, handler) { action -> action as A }
      }

      @PublishedApi
      internal fun <A : ACTION> register(
          actionClass: KClass<A>,
          handler: Handler<A, STATE, EFFECT>,
          castFunction: (ACTION) -> A,
      ) {
          require(actionClass !in runnerFunctions) { "Второй обработчик для ${actionClass.simpleName}" }
          runnerFunctions[actionClass] = { scope, effectConsumer ->
              HandlerRunner(
                  handler = handler,
                  castFunction = castFunction,
                  scope = scope,
                  effectConsumer = effectConsumer,
              )
          }
      }

      @PublishedApi
      internal fun <A : ACTION> createLambdaHandler(
          strategy: Strategy,
          errorFunction: (Throwable) -> EFFECT?,
          handleFunction: (A, STATE) -> Flow<EFFECT>,
      ): Handler<A, STATE, EFFECT> {
          return object : Handler<A, STATE, EFFECT>(strategy) {

              override fun handle(action: A, state: STATE): Flow<EFFECT> {
                  return handleFunction(action, state)
              }

              override fun onError(action: A, error: Throwable): EFFECT? {
                  return errorFunction(error)
              }
          }
      }

      internal fun createActionConsumer(
          scope: CoroutineScope,
          effectConsumer: (EFFECT) -> Unit,
      ): (ACTION, STATE) -> Unit {
          val runners = runnerFunctions.mapValues { (_, runnerFunction) -> runnerFunction(scope, effectConsumer) }
          return { action, state ->
              val runner = checkNotNull(runners[action::class]) { "Нет обработчика для ${action::class.simpleName}" }
              runner.run(action, state)
          }
      }
  }
  ```

  `HandlerRunner.kt`:
  ```kotlin
  package io.github.nakulov.strata.core

  import kotlinx.coroutines.CoroutineScope
  import kotlinx.coroutines.Job
  import kotlinx.coroutines.channels.Channel
  import kotlinx.coroutines.currentCoroutineContext
  import kotlinx.coroutines.ensureActive
  import kotlinx.coroutines.launch

  internal class HandlerRunner<ACTION : Action, A : ACTION, STATE, EFFECT : Any>(
      private val handler: Handler<A, STATE, EFFECT>,
      private val castFunction: (ACTION) -> A,
      private val scope: CoroutineScope,
      private val effectConsumer: (EFFECT) -> Unit,
  ) {

      private val sequentialQueue = Channel<Pair<A, STATE>>(Channel.UNLIMITED)

      private var latestJob: Job? = null

      init {
          if (handler.strategy == Strategy.Sequential) {
              scope.launch { runSequentially() }
          }
      }

      fun run(action: ACTION, state: STATE) {
          val handlerAction = castFunction(action)
          when (handler.strategy) {
              Strategy.Latest -> runLatest(handlerAction, state)
              Strategy.Sequential -> sequentialQueue.trySend(handlerAction to state)
              Strategy.Merge -> scope.launch { execute(handlerAction, state) }
          }
      }

      private fun runLatest(action: A, state: STATE) {
          latestJob?.cancel()
          latestJob = scope.launch { execute(action, state) }
      }

      private suspend fun runSequentially() {
          for ((action, state) in sequentialQueue) {
              execute(action, state)
          }
      }

      private suspend fun execute(action: A, state: STATE) {
          try {
              handler.handle(action, state)
                  .collect { effect -> effectConsumer(effect) }
          } catch (@Suppress("TooGenericExceptionCaught") error: Throwable) {
              // Граница обработчика: любую ошибку решает фича в onError, null — неосознанная ошибка, приложение падает.
              // Отмена корутины — не ошибка: ensureActive пробрасывает её мимо onError.
              currentCoroutineContext().ensureActive()
              val effect = handler.onError(action, error) ?: throw error
              effectConsumer(effect)
          }
      }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-core:desktopTest --tests '*ActorSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Обновить дампы `./gradlew :strata-core:updateLegacyAbi` — в дампах `Strategy`, `Handler`, `Actor` (`on`, `handle` и `@PublishedApi` `register`, `createLambdaHandler`); затем `./gradlew :strata-core:check` — `BUILD SUCCESSFUL`. detekt выдал `AbstractClassCanBeConcreteClass` на `Actor` — согласованное подавление (Обзор решения) строкой над классом:
  ```kotlin
  // abstract — чтобы у каждого Actor был свой именованный тип: DI и debug-сообщения различают Actor фич.
  @Suppress("AbstractClassCanBeConcreteClass")
  ```
- [x] 5. Коммит — тест, код и дампы вместе

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: три стратегии и обе формы обработчика в `ActorSpec`
- [x] Крайние случаи обработаны: отмена `Latest` не вызывает `onError`; `onError` → `null` пробрасывает исключение; нет обработчика; второй обработчик

## PR 3: `FeatureHandle` принимает только Wish
**Объём:** `StrataTestApi.kt`, `FeatureHandle.kt`, `RecordingFeatureHandle.kt`, `FeatureHandleSpec.kt`, 2 дампа API; ≈ 6 файлов

### Задача 4: `FeatureHandle` и `accept`
- Создать: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/StrataTestApi.kt`
- Создать: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/FeatureHandle.kt`
- Создать: `strata-core/src/commonTest/kotlin/io/github/nakulov/strata/core/RecordingFeatureHandle.kt` — ручной двойник: MockK мокает и `final send`, проверка маркеров при моке не выполнится (отклонение от KT-KIT-3 согласовано пользователем)
- Создать: `strata-core/src/commonTest/kotlin/io/github/nakulov/strata/core/FeatureHandleSpec.kt`
- Изменить: `strata-core/api/android/strata-core.api`, `strata-core/api/desktop/strata-core.api` — порождаются

- [x] 1. Тест: `accept(Wish)` доходит до `receive`, два маркера — `IllegalArgumentException`

  `RecordingFeatureHandle.kt`:
  ```kotlin
  package io.github.nakulov.strata.core

  import kotlinx.coroutines.flow.MutableStateFlow
  import kotlinx.coroutines.flow.StateFlow

  @OptIn(StrataTestApi::class)
  class RecordingFeatureHandle : FeatureHandle<TestAction, Int>() {

      override val state: StateFlow<Int> = MutableStateFlow(value = INITIAL_STATE)
      val actions = mutableListOf<TestAction>()

      override fun receive(action: TestAction) {
          actions += action
      }
  }
  ```

  `FeatureHandleSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.core

  import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.shouldBe

  class FeatureHandleSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val handle = RecordingFeatureHandle()

      given(name = "Wish") {
          `when` {
              handle.accept(TestAction.Load(id = FIRST_ID))
              then {
                  handle.actions shouldBe listOf(TestAction.Load(id = FIRST_ID))
              }
          }
      }
      shouldThrowWithMessageTest<IllegalArgumentException>(message = AMBIGUOUS_MESSAGE) {
          handle.accept(TestAction.Ambiguous)
      }
  })
  ```
- [x] 2. Минимальный код: маркер согласия и `FeatureHandle`

  `StrataTestApi.kt`:
  ```kotlin
  package io.github.nakulov.strata.core

  /**
   * Согласие наследовать [FeatureHandle] — только для тестовых двойников `strata-core-test`: наследник в обход
   * `Feature` обходит цикл доставки.
   */
  @RequiresOptIn(
      message = "FeatureHandle наследует только тестовый двойник: в обход Feature действия не проходят цикл доставки",
      level = RequiresOptIn.Level.ERROR,
  )
  @Retention(AnnotationRetention.BINARY)
  @Target(AnnotationTarget.CLASS)
  public annotation class StrataTestApi
  ```

  `FeatureHandle.kt` (`@SubclassOptInRequired` на Kotlin 2.5.0 — без `@OptIn(ExperimentalSubclassOptIn::class)`, проверено компиляцией):
  ```kotlin
  package io.github.nakulov.strata.core

  import kotlinx.coroutines.flow.StateFlow

  /**
   * Фича, как её видит шаг: состояние и приём Wish через [accept] — без запуска, News и сохранения.
   * Наследует `Feature`; тестовый двойник — `FakeFeatureHandle` из `strata-core-test`.
   */
  @SubclassOptInRequired(StrataTestApi::class)
  public abstract class FeatureHandle<in ACTION : Action, out STATE> {

      public abstract val state: StateFlow<STATE>

      protected abstract fun receive(action: ACTION)

      internal fun send(action: ACTION) {
          action.requireSingleMarker()
          receive(action)
      }
  }

  /**
   * Отправляет Wish в фичу. Internal-действие не компилируется: [W] — одновременно [Wish] и действие фичи;
   * действие с двумя маркерами — [IllegalArgumentException].
   */
  public fun <W : Wish> FeatureHandle<W, *>.accept(wish: W) {
      send(wish)
  }
  ```
- [x] 3. Запустить `./gradlew :strata-core:desktopTest --tests '*FeatureHandleSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Обновить дампы `./gradlew :strata-core:updateLegacyAbi` — в дампах `StrataTestApi`, `FeatureHandle`, `FeatureHandleKt.accept`; затем `./gradlew :strata-core:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест, код и дампы вместе

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `accept` доставляет Wish, два маркера — исключение
- [x] Крайние случаи обработаны: двойник без согласия `@OptIn(StrataTestApi::class)` не компилируется (сообщение `requires opt-in to be implemented: FeatureHandle наследует только тестовый двойник…`)
- [x] Вручную: временно дописать в `FeatureHandleSpec` строку `handle.accept(TestAction.Reload)` — `./gradlew :strata-core:compileTestKotlinDesktop` падает с `actual type is 'TestAction.Reload'` (или `'Reload'`); строку убрать. Компилируется — запасной путь (проверка в рантайме): остановиться и спросить

## PR 4: Saver переводит состояние через кодировщик владельца
**Объём:** `libs.versions.toml`, `strata-core/build.gradle.kts`, `Saver.kt`, `StateEncoder.kt`, `StateDecoder.kt`, `SaverSpec.kt`, `SaverSpecData.kt`, 2 дампа API; ≈ 9 файлов

### Задача 5: Зависимость serialization-core
- Изменить: `gradle/libs.versions.toml`, `strata-core/build.gradle.kts`

Тест: не применим — сборка без логики; проверка — сборка модуля.

- [x] 1. `gradle/libs.versions.toml` — в `[versions]` после `kotlinx-coroutines`: `kotlinx-serialization = "1.13.0"`; в `# Strata` после `kotlinx-coroutines-core`:
  ```toml
  kotlinx-serialization-core = { module = "org.jetbrains.kotlinx:kotlinx-serialization-core", version.ref = "kotlinx-serialization" }
  ```
- [x] 2. `strata-core/build.gradle.kts` — в `commonMain.dependencies` после `api(libs.kotlinx.coroutines.core)`:
  ```kotlin
              api(libs.kotlinx.serialization.core)
  ```
- [x] 3. Запустить `./gradlew :strata-core:check` — `BUILD SUCCESSFUL`
- [x] 4. Коммит

### Задача 6: `Saver`, `StateEncoder`, `StateDecoder`
- Создать: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/Saver.kt`, `StateEncoder.kt`, `StateDecoder.kt`
- Создать: `strata-core/src/commonTest/kotlin/io/github/nakulov/strata/core/SaverSpec.kt`, `SaverSpecData.kt`
- Изменить: `strata-core/api/android/strata-core.api`, `strata-core/api/desktop/strata-core.api` — порождаются

- [x] 1. Тест: кодирование сохраняемого, восстановление из сохранённого, сохранённого нет — начальное

  `SaverSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.core

  import kotlinx.serialization.serializer

  const val ENCODED_STATE = "закодировано"

  fun makeIdentitySaver(): Saver<Int, Int> {
      return object : Saver<Int, Int>(serializer<Int>()) {

          override fun save(state: Int): Int {
              return state
          }

          override fun restore(initial: Int, saved: Int): Int {
              return saved
          }
      }
  }
  ```

  `SaverSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.core

  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.withGivens
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.every
  import io.mockk.mockk
  import kotlinx.serialization.serializer

  class SaverSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val saver = makeIdentitySaver()
      val encoder = mockk<StateEncoder<String>> {
          every { encode(serializer<Int>(), FIRST_ID) } returns ENCODED_STATE
      }
      val decoder = mockk<StateDecoder>()

      shouldReturnTest(expected = ENCODED_STATE) {
          saver.encode(FIRST_ID, encoder)
      }
      withGivens(
          nameFn = { case -> "сохранено: ${case.arg1}" },
          case(arg1 = FIRST_ID, arg2 = FIRST_ID),
          case(arg1 = null, arg2 = INITIAL_STATE),
      ) { saved, expected ->
          every { decoder.decode(serializer<Int>()) } returns saved
          shouldReturnTest(expected) {
              saver.decode(INITIAL_STATE, decoder)
          }
      }
  })
  ```
- [x] 2. Минимальный код

  `StateEncoder.kt`:
  ```kotlin
  package io.github.nakulov.strata.core

  import kotlinx.serialization.SerializationStrategy

  /**
   * Кодирует сохраняемую модель фичи в формат хранилища владельца — например `SavedState` в `strata-screen`.
   * Ядро знает сериализатор, но не хранилище.
   */
  public interface StateEncoder<out R : Any> {

      public fun <T> encode(serializer: SerializationStrategy<T>, value: T): R
  }
  ```

  `StateDecoder.kt`:
  ```kotlin
  package io.github.nakulov.strata.core

  import kotlinx.serialization.DeserializationStrategy

  /**
   * Читает сохранённую модель фичи из хранилища владельца; `null` — сохранённого нет.
   */
  public interface StateDecoder {

      public fun <T : Any> decode(deserializer: DeserializationStrategy<T>): T?
  }
  ```

  `Saver.kt`:
  ```kotlin
  package io.github.nakulov.strata.core

  import kotlinx.serialization.KSerializer

  /**
   * Что фича сохраняет на случай убийства процесса: [save] выбирает из состояния нужное, [restore] собирает
   * состояние из начального и сохранённого. [SAVED] — `@Serializable`-модель, [serializer] — её сериализатор
   * (`serializer<SearchSaved>()`): типы состояния, модели и сериализатора совпадают при компиляции.
   */
  public abstract class Saver<STATE, SAVED : Any>(
      public val serializer: KSerializer<SAVED>,
  ) {

      public abstract fun save(state: STATE): SAVED

      public abstract fun restore(initial: STATE, saved: SAVED): STATE

      internal fun <R : Any> encode(state: STATE, encoder: StateEncoder<R>): R {
          return encoder.encode(serializer, save(state))
      }

      internal fun decode(initial: STATE, decoder: StateDecoder): STATE {
          val saved = decoder.decode(serializer) ?: return initial
          return restore(initial, saved)
      }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-core:desktopTest --tests '*SaverSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Обновить дампы `./gradlew :strata-core:updateLegacyAbi` — в дампах `Saver`, `StateEncoder`, `StateDecoder`; затем `./gradlew :strata-core:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест, код и дампы вместе

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `Saver` кодирует и восстанавливает через интерфейсы владельца
- [x] Крайние случаи обработаны: сохранённого нет — начальное состояние

## PR 5: Feature доставляет действия по порядку без потерь
**Объём:** `Reducer.kt`, `PreProcessor.kt`, `PostProcessor.kt`, `Feature.kt`, `TestFeature.kt`, `FeatureSpec.kt`, `FeatureSpecData.kt`, 2 дампа API; ≈ 9 файлов

### Задача 7: Feature с Reducer и Processor
- Создать: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/Reducer.kt`, `PreProcessor.kt`, `PostProcessor.kt`, `Feature.kt`
- Создать: `strata-core/src/commonTest/kotlin/io/github/nakulov/strata/core/TestFeature.kt`, `FeatureSpec.kt`, `FeatureSpecData.kt`
- Изменить: `strata-core/api/android/strata-core.api`, `strata-core/api/desktop/strata-core.api` — порождаются

- [x] 1. Тест: порядок и News без потерь до старта и до подписки, `Next` из PreProcessor — со `stateBefore` и после уже отправленного Effect, повторный `start`, `accept` после отмены, `saveState` / `restoreState`

  `TestFeature.kt`:
  ```kotlin
  package io.github.nakulov.strata.core

  class TestFeature(
      actor: Actor<TestAction, Int, Int>,
      preProcessor: PreProcessor<Int, Int, TestAction, Int>? = null,
      postProcessor: PostProcessor<Int, Int, TestAction, Int>? = null,
      saver: Saver<Int, *>? = null,
  ) : Feature<TestAction, Int, Int, Int>(
      initialState = INITIAL_STATE,
      actor = actor,
      reducer = { _, effect -> effect },
      preProcessor = preProcessor,
      postProcessor = postProcessor,
      saver = saver,
  )
  ```

  `FeatureSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.core

  import kotlinx.coroutines.flow.Flow

  const val RELOADED_EFFECT = 10

  fun makeFeatureActor(
      loadFunction: (TestAction.Load) -> Flow<Int>,
      reloadFunction: (Int) -> Flow<Int>,
  ): Actor<TestAction, Int, Int> {
      return object : Actor<TestAction, Int, Int>() {

          init {
              on<TestAction.Load>(Strategy.Merge, errorFunction = { null }) { load, _ -> loadFunction(load) }
              on<TestAction.Reload>(Strategy.Merge, errorFunction = { null }) { _, state -> reloadFunction(state) }
          }
      }
  }
  ```

  `FeatureSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.core

  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.shouldBe
  import io.mockk.confirmVerified
  import io.mockk.every
  import io.mockk.justRun
  import io.mockk.mockk
  import io.mockk.verifySequence
  import kotlinx.coroutines.ExperimentalCoroutinesApi
  import kotlinx.coroutines.cancel
  import kotlinx.coroutines.flow.Flow
  import kotlinx.coroutines.flow.flowOf
  import kotlinx.coroutines.launch
  import kotlinx.coroutines.test.TestScope
  import kotlinx.coroutines.test.advanceUntilIdle
  import kotlinx.coroutines.test.runCurrent
  import kotlinx.coroutines.test.runTest
  import kotlinx.serialization.serializer

  @OptIn(ExperimentalCoroutinesApi::class)
  class FeatureSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val loadFunction = mockk<(TestAction.Load) -> Flow<Int>>()
      val reloadFunction = mockk<(Int) -> Flow<Int>>()
      val preProcessor = mockk<PreProcessor<Int, Int, TestAction, Int>>()
      val postProcessor = mockk<PostProcessor<Int, Int, TestAction, Int>>()
      val newsConsumer = mockk<(Int) -> Unit> {
          justRun { this@mockk(any()) }
      }
      val encoder = mockk<StateEncoder<String>>()
      val decoder = mockk<StateDecoder>()
      val actor = makeFeatureActor(loadFunction, reloadFunction)

      given(name = "два Load до старта и до подписки на News") {
          every { loadFunction(TestAction.Load(id = FIRST_ID)) } returns flowOf(FIRST_ID)
          every { loadFunction(TestAction.Load(id = SECOND_ID)) } returns flowOf(SECOND_ID)
          every { postProcessor.process(FIRST_ID, FIRST_ID) } returns listOf(Reaction.Out(news = FIRST_ID))
          every { postProcessor.process(SECOND_ID, SECOND_ID) } returns listOf(Reaction.Out(news = SECOND_ID))
          val feature = TestFeature(actor, postProcessor = postProcessor)
          `when` {
              feature.accept(TestAction.Load(id = FIRST_ID))
              feature.accept(TestAction.Load(id = SECOND_ID))
              runTest {
                  feature.start(backgroundScope)
                  runCurrent()
                  backgroundScope.launch {
                      feature.news
                          .collect { news -> newsConsumer(news) }
                  }
                  runCurrent()
              }
              then {
                  verifySequence {
                      newsConsumer(FIRST_ID)
                      newsConsumer(SECOND_ID)
                  }
                  feature.state
                      .value shouldBe SECOND_ID
              }
          }
      }
      given(name = "PreProcessor вернул Next, второй Effect уже в очереди") {
          every { loadFunction(TestAction.Load(id = FIRST_ID)) } returns flowOf(FIRST_ID)
          every { loadFunction(TestAction.Load(id = SECOND_ID)) } returns flowOf(SECOND_ID)
          every { reloadFunction(SECOND_ID) } returns flowOf(RELOADED_EFFECT)
          every { preProcessor.process(INITIAL_STATE, FIRST_ID) } returns listOf(
              Reaction.Next(action = TestAction.Reload),
          )
          every { preProcessor.process(FIRST_ID, SECOND_ID) } returns emptyList()
          every { preProcessor.process(SECOND_ID, RELOADED_EFFECT) } returns emptyList()
          val feature = TestFeature(actor, preProcessor = preProcessor)
          `when` {
              feature.accept(TestAction.Load(id = FIRST_ID))
              feature.accept(TestAction.Load(id = SECOND_ID))
              runTest {
                  feature.start(backgroundScope)
                  runCurrent()
              }
              then {
                  verifySequence {
                      preProcessor.process(INITIAL_STATE, FIRST_ID)
                      preProcessor.process(FIRST_ID, SECOND_ID)
                      preProcessor.process(SECOND_ID, RELOADED_EFFECT)
                  }
                  feature.state
                      .value shouldBe RELOADED_EFFECT
              }
          }
      }
      shouldThrowWithMessageTest<IllegalStateException>(message = "Фича уже запущена: TestFeature") {
          val feature = TestFeature(actor)
          val scope = TestScope()
          feature.start(scope)
          feature.start(scope)
      }
      given(name = "accept после отмены scope") {
          val feature = TestFeature(actor)
          val scope = TestScope()
          feature.start(scope)
          scope.cancel()
          scope.advanceUntilIdle()
          `when` {
              feature.accept(TestAction.Load(id = FIRST_ID))
              scope.advanceUntilIdle()
              then {
                  feature.state
                      .value shouldBe INITIAL_STATE
                  confirmVerified(loadFunction)
              }
          }
      }
      shouldReturnTest(expected = null, options = TestOptions(name = "saveState без Saver")) {
          TestFeature(actor).saveState(encoder)
      }
      given(name = "saveState с Saver") {
          every { encoder.encode(serializer<Int>(), INITIAL_STATE) } returns ENCODED_STATE
          shouldReturnTest(expected = ENCODED_STATE) {
              TestFeature(actor, saver = makeIdentitySaver()).saveState(encoder)
          }
      }
      given(name = "restoreState: сохранено FIRST_ID") {
          every { decoder.decode(serializer<Int>()) } returns FIRST_ID
          val feature = TestFeature(actor, saver = makeIdentitySaver())
          `when` {
              feature.restoreState(decoder)
              then {
                  feature.state
                      .value shouldBe FIRST_ID
              }
          }
      }
      given(name = "restoreState без Saver") {
          val feature = TestFeature(actor)
          `when` {
              feature.restoreState(decoder)
              then {
                  feature.state
                      .value shouldBe INITIAL_STATE
                  confirmVerified(decoder)
              }
          }
      }
      shouldThrowWithMessageTest<IllegalStateException>(message = "Восстановление после запуска: TestFeature") {
          val feature = TestFeature(actor, saver = makeIdentitySaver())
          feature.start(TestScope())
          feature.restoreState(decoder)
      }
  })
  ```
- [x] 2. Минимальный код

  `Reducer.kt`:
  ```kotlin
  package io.github.nakulov.strata.core

  /**
   * Чистая функция `(State, Effect) -> State`: без `CoroutineScope` и побочных эффектов; исключение здесь — баг,
   * не перехватывается.
   */
  public fun interface Reducer<STATE, in EFFECT : Any> {

      public fun reduce(state: STATE, effect: EFFECT): STATE
  }
  ```

  `PreProcessor.kt`:
  ```kotlin
  package io.github.nakulov.strata.core

  /**
   * Чистая реакция на Effect до Reducer — по состоянию до изменения: список [Reaction] — News наружу
   * и внутренние действия.
   */
  public fun interface PreProcessor<in STATE, in EFFECT : Any, out ACTION : Action, out NEWS : Any> {

      public fun process(stateBefore: STATE, effect: EFFECT): List<Reaction<ACTION, NEWS>>
  }
  ```

  `PostProcessor.kt`:
  ```kotlin
  package io.github.nakulov.strata.core

  /**
   * Чистая реакция на Effect после Reducer — по новому состоянию: список [Reaction] — News наружу
   * и внутренние действия.
   */
  public fun interface PostProcessor<in STATE, in EFFECT : Any, out ACTION : Action, out NEWS : Any> {

      public fun process(stateAfter: STATE, effect: EFFECT): List<Reaction<ACTION, NEWS>>
  }
  ```

  `Feature.kt`:
  ```kotlin
  package io.github.nakulov.strata.core

  import kotlinx.coroutines.CoroutineScope
  import kotlinx.coroutines.channels.Channel
  import kotlinx.coroutines.flow.Flow
  import kotlinx.coroutines.flow.MutableStateFlow
  import kotlinx.coroutines.flow.StateFlow
  import kotlinx.coroutines.flow.asStateFlow
  import kotlinx.coroutines.flow.receiveAsFlow
  import kotlinx.coroutines.launch

  /**
   * База фичи. Наследник только передаёт части в конструктор: `class SearchFeature(actor: SearchActor) :
   * Feature<…>(initialState = …, actor = actor, reducer = SearchReducer)` — все члены базы `final`.
   * Действия принимаются с любого потока, по порядку и без потерь; обработчики [Actor] запускаются в scope владельца;
   * каждый Effect проходит [PreProcessor] → [Reducer] → [PostProcessor] в одной корутине. Жизнь фичи — scope
   * владельца: [start] запускает, отмена scope завершает, после неё действия игнорируются.
   */
  // abstract — чтобы у каждой фичи был свой именованный тип: DI, конструктор ViewModel, debug-сообщения.
  @Suppress("AbstractClassCanBeConcreteClass")
  @OptIn(StrataTestApi::class)
  public abstract class Feature<ACTION : Action, STATE, EFFECT : Any, NEWS : Any>(
      initialState: STATE,
      private val actor: Actor<ACTION, STATE, EFFECT>,
      private val reducer: Reducer<STATE, EFFECT>,
      private val preProcessor: PreProcessor<STATE, EFFECT, ACTION, NEWS>? = null,
      private val postProcessor: PostProcessor<STATE, EFFECT, ACTION, NEWS>? = null,
      private val saver: Saver<STATE, *>? = null,
  ) : FeatureHandle<ACTION, STATE>() {

      final override val state: StateFlow<STATE>

      /**
       * News фичи — для одного получателя; News до подписки ждут в очереди.
       */
      public val news: Flow<NEWS>

      private val mutableState = MutableStateFlow(initialState)
      private val tasks = Channel<() -> Unit>(Channel.UNLIMITED)
      private val newsQueue = Channel<NEWS>(Channel.UNLIMITED)

      private var isStarted = false
      private lateinit var actionConsumer: (ACTION, STATE) -> Unit

      // state и news объявлены выше приватных полей (KT-CLASS-5), а строятся из них — присваиваются после
      // инициализации полей; один экземпляр на фичу, чтобы подписчики Compose не перезапускались.
      init {
          state = mutableState.asStateFlow()
          news = newsQueue.receiveAsFlow()
      }

      final override fun receive(action: ACTION) {
          tasks.trySend { actionConsumer(action, mutableState.value) }
      }

      /**
       * Запускает фичу в scope владельца: экран — `viewModelScope`, тест — `backgroundScope`. Действия, принятые до
       * запуска, ждут в очереди. Повторный запуск — [IllegalStateException].
       */
      public fun start(scope: CoroutineScope) {
          check(!isStarted) { "Фича уже запущена: ${this::class.simpleName}" }
          isStarted = true
          actionConsumer = actor.createActionConsumer(scope, ::sendEffect)
          scope.launch { runTasks() }
              .invokeOnCompletion { tasks.close() }
      }

      /**
       * Кодирует состояние для сохранения владельцем; `null` — у фичи нет [Saver], сохранять нечего.
       */
      public fun <R : Any> saveState(encoder: StateEncoder<R>): R? {
          return saver?.encode(mutableState.value, encoder)
      }

      /**
       * Восстанавливает состояние до [start]; сохранённого нет или нет [Saver] — состояние не меняется.
       * После запуска — [IllegalStateException].
       */
      public fun restoreState(decoder: StateDecoder) {
          check(!isStarted) { "Восстановление после запуска: ${this::class.simpleName}" }
          val stateSaver = saver ?: return
          mutableState.value = stateSaver.decode(mutableState.value, decoder)
      }

      private fun sendEffect(effect: EFFECT) {
          tasks.trySend { applyEffect(effect) }
      }

      private suspend fun runTasks() {
          for (task in tasks) {
              task()
          }
      }

      private fun applyEffect(effect: EFFECT) {
          val stateBefore = mutableState.value
          val preReactions = preProcessor?.process(stateBefore, effect)
              .orEmpty()
          deliver(preReactions)
          val stateAfter = reducer.reduce(stateBefore, effect)
          mutableState.value = stateAfter
          val postReactions = postProcessor?.process(stateAfter, effect)
              .orEmpty()
          deliver(postReactions)
      }

      private fun deliver(reactions: List<Reaction<ACTION, NEWS>>) {
          for (reaction in reactions) {
              when (reaction) {
                  is Reaction.Out -> newsQueue.trySend(reaction.news)
                  is Reaction.Next -> send(reaction.action)
              }
          }
      }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-core:desktopTest --tests '*FeatureSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Обновить дампы `./gradlew :strata-core:updateLegacyAbi` — в дампах `Reducer`, `PreProcessor`, `PostProcessor`, `Feature` (`state`, `receive` — `final`); затем `./gradlew :strata-core:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест, код и дампы вместе

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: порядок и News без потерь, `Next` после уже отправленного Effect, `stateBefore` в PreProcessor
- [x] Крайние случаи обработаны: повторный `start`; `accept` после отмены; `restoreState` после `start`; фича без `Saver`

## PR 6: Лог ядра на Android и десктопе
**Объём:** `build-logic/.../KotlinMultiplatform.kt`, `StrataCoreLogger.kt`, `StrataCore.kt`, `PlatformLogger.kt`, `PlatformLogger.android.kt`, `PlatformLogger.desktop.kt`, 2 × `PlatformLoggerSpec.kt` (androidHostTest, desktopTest), 2 дампа API; ≈ 10 файлов

### Задача 8: Host-тесты Android
- Изменить: `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/KotlinMultiplatform.kt:27` — включить host-тесты, `:34` — комментарий

Тест: не применим — сборка без логики; проверка — задача `testAndroidHostTest` в сборке.

- [x] 1. `KotlinMultiplatform.kt` — после `minSdk = StrataBuild.ANDROID_MIN_SDK`:
  ```kotlin
              // commonTest идёт и на Android JVM: код androidMain выполняется в тестах и входит в порог покрытия.
              withHostTest {
                  // Неподменённый вызов Android API в тесте падает: заглушка — только явная (mockkStatic).
                  isReturnDefaultValues = false
              }
  ```
  Комментарий над `tasks.withType<Test>()` (строка 34) — заменить на:
  ```kotlin
      // Kotest — на JUnit Platform: и тесты desktop, и host-тесты Android.
  ```
- [x] 2. Запустить `./gradlew :strata-core:testAndroidHostTest` — `BUILD SUCCESSFUL` (спеки PR 1–5 прошли на Android JVM)
- [x] 3. Запустить `./gradlew :strata-core:check` — `BUILD SUCCESSFUL`
- [x] 4. Коммит

### Задача 9: `StrataCoreLogger` и лог платформы
- Создать: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/StrataCoreLogger.kt`, `StrataCore.kt`, `PlatformLogger.kt`
- Создать: `strata-core/src/androidMain/kotlin/io/github/nakulov/strata/core/PlatformLogger.android.kt`
- Создать: `strata-core/src/desktopMain/kotlin/io/github/nakulov/strata/core/PlatformLogger.desktop.kt`
- Создать: `strata-core/src/androidHostTest/kotlin/io/github/nakulov/strata/core/PlatformLoggerSpec.kt`
- Создать: `strata-core/src/desktopTest/kotlin/io/github/nakulov/strata/core/PlatformLoggerSpec.kt`
- Изменить: `strata-core/api/android/strata-core.api`, `strata-core/api/desktop/strata-core.api` — порождаются

- [x] 1. Тест: лог Android пишет `Log.w` с тегом `Strata`, лог десктопа пишет сообщение в поток

  `androidHostTest/.../PlatformLoggerSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.core

  import android.util.Log
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.every
  import io.mockk.mockkStatic
  import io.mockk.verifySequence

  private const val TAG = "Strata"
  private const val WARNING = "предупреждение"

  class PlatformLoggerSpec : BehaviorSpec({
      given(name = "лог Android") {
          mockkStatic(Log::class) {
              every { Log.w(TAG, WARNING) } returns 0
              `when` {
                  StrataCore.logger
                      .warn(WARNING)
                  then {
                      verifySequence { Log.w(TAG, WARNING) }
                  }
              }
          }
      }
  })
  ```

  `desktopTest/.../PlatformLoggerSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.core

  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.excludeRecords
  import io.mockk.mockk
  import io.mockk.verifySequence
  import java.io.PrintStream

  private const val WARNING = "предупреждение"

  class PlatformLoggerSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // Gradle сбрасывает System.err в начале теста — flush не запись лога.
      val stream = mockk<PrintStream>(relaxUnitFun = true) {
          excludeRecords { this@mockk.flush() }
      }

      given(name = "лог потока") {
          `when` {
              createStreamLogger(stream).warn(WARNING)
              then {
                  verifySequence { stream.println(WARNING) }
              }
          }
      }
      given(name = "лог платформы") {
          val systemErr = System.err
          System.setErr(stream)
          `when` {
              createPlatformLogger().warn(WARNING)
              System.setErr(systemErr)
              then {
                  verifySequence { stream.println(WARNING) }
              }
          }
      }
  })
  ```
- [x] 2. Минимальный код

  `StrataCoreLogger.kt`:
  ```kotlin
  package io.github.nakulov.strata.core

  /**
   * Лог ядра: предупреждения, которые не ошибки, — например `accept` после отмены scope фичи (сигнал утечки).
   * Приложение перенаправляет его одной строкой: `StrataCore.logger = StrataCoreLogger { message -> Timber.w(message) }`.
   */
  public fun interface StrataCoreLogger {

      public fun warn(message: String)
  }
  ```

  `StrataCore.kt`:
  ```kotlin
  package io.github.nakulov.strata.core

  import kotlin.concurrent.Volatile

  /**
   * Настройки ядра Strata.
   */
  public object StrataCore {

      /**
       * Куда ядро пишет предупреждения; по умолчанию — лог платформы: Android `Log.w` с тегом `Strata`,
       * десктоп `System.err`.
       */
      @Volatile
      public var logger: StrataCoreLogger = createPlatformLogger()
  }
  ```

  `PlatformLogger.kt`:
  ```kotlin
  package io.github.nakulov.strata.core

  internal expect fun createPlatformLogger(): StrataCoreLogger
  ```

  `PlatformLogger.android.kt`:
  ```kotlin
  package io.github.nakulov.strata.core

  import android.util.Log

  private const val LOG_TAG = "Strata"

  internal actual fun createPlatformLogger(): StrataCoreLogger {
      return StrataCoreLogger { message -> Log.w(LOG_TAG, message) }
  }
  ```

  `PlatformLogger.desktop.kt`:
  ```kotlin
  package io.github.nakulov.strata.core

  import java.io.PrintStream

  internal actual fun createPlatformLogger(): StrataCoreLogger {
      return createStreamLogger(System.err)
  }

  internal fun createStreamLogger(stream: PrintStream): StrataCoreLogger {
      return StrataCoreLogger { message -> stream.println(message) }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-core:testAndroidHostTest --tests '*PlatformLoggerSpec*'` — `BUILD SUCCESSFUL`; `./gradlew :strata-core:desktopTest --tests '*PlatformLoggerSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Обновить дампы `./gradlew :strata-core:updateLegacyAbi` — в дампах `StrataCoreLogger`, `StrataCore`; затем `./gradlew :strata-core:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тесты, код и дампы вместе

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: лог платформы на Android и десктопе, заменяется одной строкой
- [x] Крайние случаи обработаны: код `androidMain` покрыт host-тестом, порог 100 без исключений

## PR 7: `accept` после отмены scope пишется в лог
**Объём:** `Feature.kt`, `FeatureSpec.kt`; ≈ 2 файла

### Задача 10: Запись `accept` после отмены
- Изменить: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/Feature.kt` — `receive`, KDoc класса
- Изменить: `strata-core/src/commonTest/kotlin/io/github/nakulov/strata/core/FeatureSpec.kt` — случай «accept после отмены scope»

- [x] 1. Падающий тест: в `FeatureSpec` импорт `io.mockk.mockkObject`, на уровне спеки после `val decoder`:
  ```kotlin
      val logger = mockk<StrataCoreLogger>(relaxUnitFun = true)
  ```
  Случай «accept после отмены scope» целиком (`mockkObject` с блоком — подмена не утекает в другие спеки, KT-KIT-5):
  ```kotlin
      given(name = "accept после отмены scope") {
          val feature = TestFeature(actor)
          val scope = TestScope()
          feature.start(scope)
          scope.cancel()
          scope.advanceUntilIdle()
          mockkObject(StrataCore) {
              every { StrataCore.logger } returns logger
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
      }
  ```
- [x] 2. Запустить `./gradlew :strata-core:desktopTest --tests '*FeatureSpec*'` — падает на проверке `verifySequence` случая «accept после отмены scope»: `Verification failed` — вызов `warn` не записан (падение на компиляции — разобраться до кода)
- [x] 3. Минимальный код: `Feature.receive`
  ```kotlin
      final override fun receive(action: ACTION) {
          val result = tasks.trySend { actionConsumer(action, mutableState.value) }
          if (result.isClosed) {
              StrataCore.logger
                  .warn(message = "${this::class.simpleName}: accept после отмены scope — $action")
          }
      }
  ```
  KDoc класса `Feature`, последнее предложение: «…отмена scope завершает, после неё действия игнорируются с предупреждением в [StrataCore.logger].»
- [x] 4. Запустить `./gradlew :strata-core:desktopTest --tests '*FeatureSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-core:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест и код вместе

### Приёмка
- [ ] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: `accept` после отмены пишет предупреждение
- [ ] Крайние случаи обработаны: `accept` до старта в лог не пишет (очередь не закрыта — случай «два Load до старта»)

## PR 8: `FakeFeatureHandle` для тестов шагов
**Объём:** `settings.gradle.kts`, `strata-core-test/build.gradle.kts`, `FakeFeatureHandle.kt`, `StepAction.kt`, `FakeFeatureHandleSpec.kt`, 2 дампа API; ≈ 7 файлов

### Задача 11: Модуль `strata-core-test` и `FakeFeatureHandle`
- Изменить: `settings.gradle.kts:65` — подключить модуль
- Создать: `strata-core-test/build.gradle.kts`
- Создать: `strata-core-test/src/commonMain/kotlin/io/github/nakulov/strata/core/test/FakeFeatureHandle.kt`
- Создать: `strata-core-test/src/commonTest/kotlin/io/github/nakulov/strata/core/test/StepAction.kt`, `FakeFeatureHandleSpec.kt`
- Создать: `strata-core-test/api/android/strata-core-test.api`, `strata-core-test/api/desktop/strata-core-test.api` — порождаются

- [ ] 1. Модуль: `settings.gradle.kts` — после `include(":strata-core")`:
  ```kotlin
  include(":strata-core-test")
  ```
  `strata-core-test/build.gradle.kts`:
  ```kotlin
  plugins {
      alias(libs.plugins.strata.library)
  }

  kotlin {
      sourceSets {
          commonMain.dependencies {
              api(projects.strataCore)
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
- [ ] 2. Тест: принятый Wish записан, `wishes` — снимок, заданное состояние отдаётся

  `StepAction.kt`:
  ```kotlin
  package io.github.nakulov.strata.core.test

  import io.github.nakulov.strata.core.Action
  import io.github.nakulov.strata.core.Wish

  sealed interface StepAction : Action {

      data object Continue : StepAction, Wish
  }
  ```

  `FakeFeatureHandleSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.core.test

  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.core.accept
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.shouldBe

  private const val STEP_STATE = 3

  class FakeFeatureHandleSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val handle = FakeFeatureHandle<StepAction, Int>(initial = 0)

      given(name = "шаг отправил Continue") {
          `when` {
              handle.accept(StepAction.Continue)
              then {
                  handle.wishes shouldBe listOf(StepAction.Continue)
              }
          }
      }
      given(name = "снимок wishes до accept") {
          val wishes = handle.wishes
          `when` {
              handle.accept(StepAction.Continue)
              then {
                  wishes shouldBe emptyList()
              }
          }
      }
      given(name = "тест задал состояние") {
          `when` {
              handle.setState(STEP_STATE)
              then {
                  handle.state
                      .value shouldBe STEP_STATE
              }
          }
      }
  })
  ```
- [ ] 3. Минимальный код: `FakeFeatureHandle.kt`
  ```kotlin
  package io.github.nakulov.strata.core.test

  import io.github.nakulov.strata.core.Action
  import io.github.nakulov.strata.core.FeatureHandle
  import io.github.nakulov.strata.core.StrataTestApi
  import kotlinx.coroutines.flow.MutableStateFlow
  import kotlinx.coroutines.flow.StateFlow
  import kotlinx.coroutines.flow.asStateFlow

  /**
   * Тестовый двойник [FeatureHandle] для шага, которому владелец отдал общую фичу: записывает принятые Wish
   * в [wishes] (снимок на момент чтения) и отдаёт состояние, заданное [setState]. Без очереди и scope — запись
   * сразу при `accept`.
   */
  @OptIn(StrataTestApi::class)
  public class FakeFeatureHandle<ACTION : Action, STATE>(
      initial: STATE,
  ) : FeatureHandle<ACTION, STATE>() {

      override val state: StateFlow<STATE>
      public val wishes: List<ACTION>
          get() = receivedWishes.toList()

      private val mutableState = MutableStateFlow(initial)
      private val receivedWishes = mutableListOf<ACTION>()

      // state объявлен выше приватных полей (KT-CLASS-5), а строится из них — присваивается после их инициализации.
      init {
          state = mutableState.asStateFlow()
      }

      override fun receive(action: ACTION) {
          receivedWishes += action
      }

      public fun setState(state: STATE) {
          mutableState.value = state
      }
  }
  ```
- [ ] 4. Запустить `./gradlew :strata-core-test:desktopTest --tests '*FakeFeatureHandleSpec*'` — `BUILD SUCCESSFUL`
- [ ] 5. Дампы `./gradlew :strata-core-test:updateLegacyAbi` — созданы оба файла с `FakeFeatureHandle`; затем `./gradlew :strata-core-test:check` — `BUILD SUCCESSFUL`
- [ ] 6. Коммит — модуль, тест, код и дампы вместе

### Приёмка
- [ ] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: шаг тестируется без общей фичи
- [ ] Крайние случаи обработаны: `wishes` — снимок (случай «снимок wishes до accept»)

## PR 9: `feature.test(scope)` и README ядра
**Объём:** `strata-core-test/build.gradle.kts`, `FeatureTest.kt`, `StepFeature.kt`, `FeatureTestSpec.kt`, `FeatureTestSpecData.kt`, 2 дампа API, `strata-core/README.md`; ≈ 8 файлов

### Задача 12: `feature.test(scope)`
- Изменить: `strata-core-test/build.gradle.kts` — `kotlinx-coroutines-test` в API модуля, MockK в тестах
- Создать: `strata-core-test/src/commonMain/kotlin/io/github/nakulov/strata/core/test/FeatureTest.kt`
- Создать: `strata-core-test/src/commonTest/kotlin/io/github/nakulov/strata/core/test/StepFeature.kt`, `FeatureTestSpec.kt`, `FeatureTestSpecData.kt`
- Изменить: `strata-core-test/api/android/strata-core-test.api`, `strata-core-test/api/desktop/strata-core-test.api` — порождаются

- [ ] 1. Зависимости: в `strata-core-test/build.gradle.kts` блок `kotlin` целиком:
  ```kotlin
  kotlin {
      sourceSets {
          commonMain.dependencies {
              api(projects.strataCore)
              api(libs.kotlinx.coroutines.test)
          }
          commonTest.dependencies {
              implementation(libs.mockk)
          }
      }
  }
  ```
- [ ] 2. Тест: сценарий отправил Wish — News записаны, состояние обновлено

  `StepFeature.kt`:
  ```kotlin
  package io.github.nakulov.strata.core.test

  import io.github.nakulov.strata.core.Actor
  import io.github.nakulov.strata.core.Feature
  import io.github.nakulov.strata.core.Reaction

  class StepFeature(
      actor: Actor<StepAction, Int, Int>,
  ) : Feature<StepAction, Int, Int, Int>(
      initialState = 0,
      actor = actor,
      reducer = { _, effect -> effect },
      postProcessor = { _, effect -> listOf(Reaction.Out(news = effect)) },
  )
  ```

  `FeatureTestSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.core.test

  import io.github.nakulov.strata.core.Actor
  import io.github.nakulov.strata.core.Strategy
  import kotlinx.coroutines.flow.flowOf

  const val STEP_EFFECT = 3

  fun makeStepActor(): Actor<StepAction, Int, Int> {
      return object : Actor<StepAction, Int, Int>() {

          init {
              on<StepAction.Continue>(Strategy.Merge, errorFunction = { null }) { _, _ -> flowOf(STEP_EFFECT) }
          }
      }
  }
  ```

  `FeatureTestSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.core.test

  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.core.accept
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.shouldBe
  import io.mockk.justRun
  import io.mockk.mockk
  import io.mockk.verifySequence
  import kotlinx.coroutines.ExperimentalCoroutinesApi
  import kotlinx.coroutines.test.advanceUntilIdle
  import kotlinx.coroutines.test.runTest

  @OptIn(ExperimentalCoroutinesApi::class)
  class FeatureTestSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val newsConsumer = mockk<(List<Int>) -> Unit> {
          justRun { this@mockk(any()) }
      }
      val feature = StepFeature(makeStepActor())

      given(name = "сценарий отправил Continue") {
          `when` {
              runTest {
                  feature.test(this) { news ->
                      accept(StepAction.Continue)
                      advanceUntilIdle()
                      newsConsumer(news)
                  }
              }
              then {
                  verifySequence { newsConsumer(listOf(STEP_EFFECT)) }
                  feature.state
                      .value shouldBe STEP_EFFECT
              }
          }
      }
  })
  ```
- [ ] 3. Минимальный код: `FeatureTest.kt`
  ```kotlin
  package io.github.nakulov.strata.core.test

  import io.github.nakulov.strata.core.Action
  import io.github.nakulov.strata.core.Feature
  import kotlinx.coroutines.CoroutineScope
  import kotlinx.coroutines.ExperimentalCoroutinesApi
  import kotlinx.coroutines.Job
  import kotlinx.coroutines.job
  import kotlinx.coroutines.launch
  import kotlinx.coroutines.test.TestScope
  import kotlinx.coroutines.test.UnconfinedTestDispatcher

  /**
   * Запускает фичу в дочернем scope теста, записывает её News и выполняет сценарий: фича — получатель сценария
   * (`accept`, `state`), [TestScope] — снаружи (`advanceUntilIdle`), записанные News — параметр. Задачи фичи не
   * фоновые: `advanceUntilIdle` выполняет их вместе с задержками обработчиков. После сценария scope фичи отменяется.
   *
   * ```
   * runTest {
   *     feature.test(this) { news ->
   *         accept(SearchAction.Query(text = "kotlin"))
   *         advanceUntilIdle()
   *         news shouldBe listOf(SearchNews.Found)
   *     }
   * }
   * ```
   */
  @OptIn(ExperimentalCoroutinesApi::class)
  public fun <ACTION : Action, STATE, EFFECT : Any, NEWS : Any> Feature<ACTION, STATE, EFFECT, NEWS>.test(
      scope: TestScope,
      scenarioConsumer: Feature<ACTION, STATE, EFFECT, NEWS>.(news: List<NEWS>) -> Unit,
  ) {
      val recordedNews = mutableListOf<NEWS>()
      val featureJob = Job(parent = scope.coroutineContext.job)
      val featureScope = CoroutineScope(scope.coroutineContext + featureJob)
      try {
          start(featureScope)
          featureScope
              .launch(UnconfinedTestDispatcher(scope.testScheduler)) { news.collect { item -> recordedNews += item } }
          scenarioConsumer(recordedNews)
      } finally {
          featureJob.cancel()
      }
  }
  ```
- [ ] 4. Запустить `./gradlew :strata-core-test:desktopTest --tests '*FeatureTestSpec*'` — `BUILD SUCCESSFUL`
- [ ] 5. Дампы `./gradlew :strata-core-test:updateLegacyAbi` — в дампах `FeatureTestKt.test`; затем `./gradlew :strata-core-test:check` — `BUILD SUCCESSFUL`
- [ ] 6. Коммит — тест, код и дампы вместе

### Задача 13: README `strata-core`
- Создать: `strata-core/README.md` — как писать фичу

Тест: не применим — документация без логики.

- [ ] 1. `strata-core/README.md`:
  ````markdown
  # strata-core

  Ядро MVI Strata на чистом Kotlin: зависит только от kotlinx-coroutines и kotlinx-serialization-core, не знает
  Android, Compose и DI.

  ## Части фичи

  | Часть | Что делает |
  |-------|------------|
  | `Action` | Тип действий фичи — `sealed interface`; каждое действие — `Wish` (снаружи) или `Internal` (из Processor) |
  | `Actor` | По действию запускает обработчик и отдаёт поток Effect |
  | `Reducer` | `(State, Effect) -> State`, чистый |
  | `PreProcessor` / `PostProcessor` | Реакции на Effect до и после Reducer: `Out(news)` наружу, `Next(internal)` обратно в Actor |
  | `Saver` | Что сохранить на случай убийства процесса, необязательный |

  ```kotlin
  sealed interface SearchAction : Action {

      data class Query(
          val text: String,
      ) : SearchAction, Wish

      data object Retry : SearchAction, Internal
  }

  class SearchActor(
      private val repository: SearchRepository,
  ) : Actor<SearchAction, SearchState, SearchEffect>() {

      init {
          on<SearchAction.Query>(Strategy.Latest, errorFunction = { error -> SearchEffect.Failed(error) }) { query, _ ->
              repository.search(query.text)
                  .map { results -> SearchEffect.Found(results) }
          }
          handle(RetryHandler(repository))
      }
  }

  class SearchFeature(
      actor: SearchActor,
  ) : Feature<SearchAction, SearchState, SearchEffect, SearchNews>(
      initialState = SearchState(),
      actor = actor,
      reducer = SearchReducer,
      postProcessor = SearchPostProcessor,
      saver = SearchSaver,
  )
  ```

  ## Соглашение: наследник только передаёт части

  Все члены `Feature` — `final`: наследник передаёт части в конструктор и больше ничего не пишет — ни полей, ни
  методов, ни `init`. Свой тип нужен для DI, конструктора ViewModel и debug-сообщений; цикл доставки и его гарантии
  наследник не меняет.

  ## Доставка

  - `feature.accept(wish)` — с любого потока; принимает только `Wish`: `Internal` не компилируется.
  - Действия идут по порядку и без потерь; до `start` ждут в очереди.
  - Каждый Effect проходит PreProcessor → Reducer → PostProcessor в одной корутине; `Next` встаёт в конец очереди.
  - Стратегия на обработчик: `Latest` отменяет выполняемое, `Sequential` — по очереди, `Merge` — параллельно.
  - `news` — для одного получателя; News до подписки ждут.

  ## Жизнь фичи

  Фича не создаёт свой scope: владелец вызывает `start(scope)` — экран `viewModelScope`, тест `backgroundScope`.
  Отмена scope завершает фичу, `accept` после неё игнорируется с предупреждением в лог (ссылка на фичу живёт дольше
  владельца). Повторный `start` — `IllegalStateException`.

  ## Поток для I/O

  Цикл фичи и сбор обработчиков идут на диспетчере scope владельца, ядро поток не переключает. Поток для I/O выбирает
  код пользователя — в обработчике:

  ```kotlin
  on<SearchAction.Query>(Strategy.Latest, errorFunction = { error -> SearchEffect.Failed(error) }) { query, _ ->
      repository.search(query.text)
          .map { results -> SearchEffect.Found(results) }
          .flowOn(Dispatchers.IO)
  }
  ```

  или в слое данных — `withContext(Dispatchers.IO)` внутри `SearchRepository`.

  ## Ошибки

  - Ошибку обработчика решает фича: `errorFunction` лямбды или `onError` класса `Handler` возвращают Effect — он идёт
    в очередь фичи после уже отправленных.
  - `null` — ошибка неосознанная: исключение пробрасывается, приложение падает. Классификацию ошибок библиотека не
    делает.
  - Отмена корутины в `onError` не попадает; таймаут `withTimeout` внутри обработчика — ошибка, попадает.
  - Reducer и Processor не перехватываются: исключение там — баг чистого кода.
  - Общий сценарий «что-то пошло не так» — обычная News: PostProcessor отдаёт `Out(ShowError(error))`.

  ## Сохранение

  ```kotlin
  @Serializable
  data class SearchSaved(
      @SerialName("query")
      val query: String,
  )

  object SearchSaver : Saver<SearchState, SearchSaved>(serializer<SearchSaved>()) {

      override fun save(state: SearchState): SearchSaved {
          return SearchSaved(query = state.query)
      }

      override fun restore(initial: SearchState, saved: SearchSaved): SearchState {
          return initial.copy(query = saved.query)
      }
  }
  ```

  Владелец сохраняет `feature.saveState(encoder)` и восстанавливает `feature.restoreState(decoder)` до `start`; ядро
  знает сериализатор, хранилище — владелец.

  ## Лог

  Ядро пишет предупреждения в `StrataCore.logger`; по умолчанию — `Log.w` с тегом `Strata` на Android,
  `System.err` на десктопе. Перенаправление — одной строкой:

  ```kotlin
  StrataCore.logger = StrataCoreLogger { message -> Timber.w(message) }
  ```

  ## Тесты

  Reducer и Processor — чистые функции, обработчик — `(action, state) -> Flow<Effect>`. Утилиты — артефакт
  `strata-core-test`:

  - `feature.test(this)` внутри `runTest` запускает фичу и записывает News:

    ```kotlin
    runTest {
        feature.test(this) { news ->
            accept(SearchAction.Query(text = "kotlin"))
            advanceUntilIdle()
            news shouldBe listOf(SearchNews.Found)
        }
    }
    ```

  - `FakeFeatureHandle<ACTION, STATE>(initial)` — шаг, которому владелец отдал общую фичу: `wishes` — принятые Wish,
    `setState` — состояние.
  ````
- [ ] 2. Проверка формата: имена в README совпадают с кодом — `grep -n "fun start\|saveState(\|fun restoreState\|errorFunction\|var logger\|fun setState\|val wishes" strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/*.kt strata-core-test/src/commonMain/kotlin/io/github/nakulov/strata/core/test/*.kt` — каждое имя найдено
- [ ] 3. Коммит

### Приёмка
- [ ] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: фича тестируется без ручного запуска и сбора News
- [ ] Крайние случаи обработаны: News до подписки записываются (сбор начат до сценария)
- [ ] Последний блок: критерии цели из «Обзора» — по пунктам
- [ ] Документация: `strata-core/README.md` создан

## Открыто
- —
<!-- Дошёл до этого места — остановись и спроси. -->

## После завершения
- Ручная проверка: компиляционные запреты `Next(Wish)` и `accept(Internal)` — проверены в приёмке PR 1 и PR 3; после слияния последнего PR — в sample или временной спеке `accept` Internal-действия реальной фичи не компилируется.
