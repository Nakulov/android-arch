# Процессор называет только те Effect, на которые реагирует

**Цель:** процессор фичи перечисляет только Effect с реакцией, без веток `-> emptyList()`.
**Архитектура:** в `strata-core` появляется `ReactionProcessor` с регистрацией `on<Effect>` и короткая форма `createReactions { }`. `Feature`, `Reaction` и цикл доставки не меняются: `process` по-прежнему возвращает список. Процессоры примеров переводятся на `createReactions { }`.
**Стек:** Kotlin Multiplatform (Android, desktop), Kotest + KotestKit, detekt, Kover, снимок публичного API.

---

## Ограничения
- Не трогать: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/Feature.kt`, `…/core/processor/Reaction.kt` — цикл доставки и реакции прежние
- Не трогать: `…/core/Reducer.kt` и Reducer фич — `when` ловит забытый Effect при сборке (груминг)
- Не трогать: `strata-core/src/commonTest/kotlin/io/github/nakulov/strata/core/FeatureSpec.kt` — процессоры там подменены моками
- Не трогать: `strata-core-test/src/commonTest/kotlin/io/github/nakulov/strata/core/test/StepFeature.kt` — Effect там число, реакция не зависит от типа
- Порог покрытия `strata-core` — 100 %, не снижается; подавлений detekt нет
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: `createReactions { on<SearchEffect.Failed> { _, _ -> out(SearchNews.ShowError) } }` в конструкторе фичи и базовый класс `ReactionProcessor` для процессора в своём файле.
- Какую проблему решает: сейчас каждый процессор пишет `emptyList()` для Effect без реакции; на ревью #303 такую ветку приняли за показ пустого списка товаров.
- Как встраивается: `ReactionProcessor` реализует и `PreProcessor`, и `PostProcessor`, поэтому передаётся в те же параметры `Feature`.
- Критерии цели:
  - Effect без `on` не даёт реакций, ветка для него не нужна
  - `out` и `next` добавляют реакции в порядке вызова
  - две реакции на один класс Effect — `IllegalArgumentException` при создании
  - в процессорах примеров нет `emptyList()`, все они на `createReactions { }`
  - `./gradlew build` зелёный

## Контекст
- Задействованные файлы:
  - `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/processor/` — `PreProcessor`, `PostProcessor`, `Reaction`
  - `strata-core/api/{android,desktop}/strata-core.api` — снимки публичного API
  - `sample/*` — 24 процессора в 23 файлах, `emptyList()` в 12 файлах
- Паттерны: `Actor.on` (`strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/actor/Actor.kt:81`) — регистрация по классу через `inline reified` и `@PublishedApi internal register`.
- Зависимости: #281 влита в `dev`. Правило банка о `ProductsPostProcessor` меняет Nakulov/engineering-standards#460, не этот план.
- Код `strata-core` из этого плана, `ProductFeature`, `HomeFeature` и `WindowsFeature` собраны и проверены (`check`) на копии проекта. Остальные процессоры переписаны по тому же образцу и на копии не собирались.

## Структура файлов
Реакции процессора:
- Создать: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/processor/ReactionScope.kt` — команды реакции; вход: `out(news)`, `next(action)`
- Создать: `…/core/processor/ReactionProcessor.kt` — процессор с регистрацией реакций; вход: `on<E> { effect, state -> }`
- Создать: `…/core/processor/ReactionBuilder.kt` — регистрация внутри блока; вход: `on<E> { effect, state -> }`
- Создать: `…/core/processor/CreateReactions.kt` — короткая форма; вход: `createReactions { }: ReactionProcessor`
- Изменить: `…/core/processor/PreProcessor.kt:13-41`, `PostProcessor.kt:13-43` — параметр `state`, KDoc с новым примером
- Создать: `strata-core/src/commonTest/kotlin/io/github/nakulov/strata/core/processor/ReactionProcessorSpec.kt`, `ReactionProcessorSpecData.kt` — случаи `ReactionProcessor`
- Создать: `…/core/processor/CreateReactionsSpec.kt`, `CreateReactionsSpecData.kt` — случаи `createReactions`
- Создать: `strata-core/src/commonTest/kotlin/io/github/nakulov/strata/core/fixture/TestEffect.kt` — Effect обеих спек
- Изменить: `strata-core/api/android/strata-core.api`, `strata-core/api/desktop/strata-core.api` — порождает `updateLegacyAbi`
- Изменить: `strata-core/README.md:13,51,54,69,103` — новая запись

Тестовые фичи:
- Изменить: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture/feature/ScreenTestFeature.kt:20`
- Изменить: `strata-screen-test/src/desktopTest/kotlin/io/github/nakulov/strata/screen/test/fixture/feature/SampleFeature.kt:18`

Примеры с контейнерами (`S` = `src/commonMain/kotlin/io/github/nakulov/strata/sample`):
- Изменить: `sample/tabs/S/tabs/` — `note/feature/note/NoteFeature.kt:17`, `page/feature/page/PageFeature.kt:22`, `shell/feature/tabs/TabsFeature.kt:17`
- Изменить: `sample/list-detail/S/list/detail/` — `settings/feature/settings/ItemSettingsFeature.kt:17`, `shell/feature/shell/ListDetailShellFeature.kt:17`, `detail/feature/detail/ItemDetailFeature.kt:17`, `list/feature/list/ItemListFeature.kt:25`, `filter/feature/filter/ItemFilterFeature.kt:16`
- Изменить: `sample/wizard/S/wizard/shell/feature/wizard/WizardFeature.kt:24`

Остальные примеры:
- Изменить: `sample/home/S/home/main/feature/home/HomeFeature.kt:17`
- Изменить: `sample/picker/S/picker/main/feature/picker/PickerFeature.kt:18`
- Изменить: `sample/payment/S/payment/main/feature/payment/PaymentFeature.kt:15`
- Изменить: `sample/counter/S/counter/` — `picker/feature/picker/CounterPickerFeature.kt:17`, `main/feature/counter/CounterFeature.kt:17`
- Изменить: `sample/windows/S/windows/` — `page/feature/page/PageFeature.kt:16`, `dialog/feature/dialog/DialogFeature.kt:17`, `main/feature/windows/WindowsFeature.kt:19`
- Изменить: `sample/sheet/S/sheet/` — `home/feature/home/SheetHomeFeature.kt:21`, `counter/feature/sheet/SheetFeature.kt:20`
- Изменить: `sample/palette/S/palette/main/feature/palette/PaletteFeature.kt:21`
- Изменить: `sample/session/S/session/main/feature/session/SessionFeature.kt:16`
- Изменить: `sample/dagger/catalog/S/dagger/catalog/` — `product/feature/product/ProductFeature.kt:29`, `main/feature/catalog/CatalogFeature.kt:24`

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — А, `on<Effect>` с командами `out` и `next`.
- Решения:
  - `createReactions`, а не `reactions` — изменено при плане: `KT-NAME-9` требует, чтобы имя функции с результатом говорило, что она возвращает значение
  - `ReactionProcessor` — `open`, а не `abstract`: на `abstract` падает detekt `AbstractClassCanBeConcreteClass`, а подавлять по `KT-DOC-7` можно только неисправимое
  - параметр `state` в `PreProcessor.process` и `PostProcessor.process` вместо `stateBefore` и `stateAfter` — изменено при плане: иначе `ReactionProcessor` даёт предупреждения компилятора о разных именах
  - случай «условие внутри `on` не выполнено» проверяет реакция без команд — изменено при плане: `if` в тестовых данных запрещает `KT-TEST-6`
  - `on` ловит класс и его наследников; подошли несколько — выполняются все, по порядку регистрации
  - `next` — расширение `ReactionScope`: Kotlin не допускает у параметра типа границу-параметр вместе с другой границей
- Обратная совместимость: бинарная сохраняется, снимок API только дополняется. Исходный код, который вызывает `process` с именованным `stateBefore` или `stateAfter`, не соберётся; в репозитории таких вызовов нет.
- Запасной: процессор со списком (`Reaction.Out`, `Reaction.Next`) остаётся рабочим — применяем, если реакция не зависит от типа Effect.
- Отклонено: `on`, который возвращает `Reaction?`, — при условии снова придумываешь, что вернуть
- Отклонено: `null` вместо пустого списка — ветка `else -> null` остаётся
- Отклонено: два базовых класса, для `PreProcessor` и `PostProcessor` отдельно, — почти целиком повторяли бы друг друга
- Принятый минус: процессор можно по ошибке передать не в тот параметр, компилятор это пропустит

## Технические детали
- Реакции хранятся в `mutableMapOf<KClass<out EFFECT>, …>` — порядок регистрации сохраняется.
- `process`: для каждой зарегистрированной реакции Effect приводится через `as? E`; не подошёл — реакция пропускается. `out` и `next` кладут реакции в один список.
- `updateLegacyAbi` и `check` одним запуском Gradle не проходят (неявная зависимость задач) — только двумя командами подряд.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: Процессор может назвать только нужные ему Effect
  - [x] Задача 1: Одно имя параметра состояния в интерфейсах процессоров
  - [x] Задача 2: `ReactionProcessor` с командами `out` и `next`
  - [x] Задача 3: Короткая форма `createReactions { }`
  - [x] Задача 4: README ядра показывает новую запись
  - [x] Задача 5: Тестовые фичи на `createReactions { }`
  - [x] Приёмка
- PR 2: Примеры с контейнерами показывают новую запись
  - [x] Задача 6: Вкладки
  - [x] Задача 7: Список и элемент
  - [x] Задача 8: Мастер
  - [x] Приёмка
- PR 3: Остальные примеры показывают новую запись
  - [x] Задача 9: Главный экран, выбор, оплата
  - [x] Задача 10: Счётчик
  - [x] Задача 11: Окна
  - [x] Задача 12: Sheet
  - [x] Задача 13: Палитра и сессия
  - [ ] Задача 14: Магазин на Dagger
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- Nakulov/engineering-standards#460 — раскладка экрана в банке: процессор отдельным классом наследует `ReactionProcessor`

## PR 1: Процессор может назвать только нужные ему Effect
**Объём:** `strata-core` — новые классы, спеки, KDoc, README, снимки API; две тестовые фичи; ≈ 16 файлов

### Задача 1: Одно имя параметра состояния в интерфейсах процессоров
- Изменить: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/processor/PreProcessor.kt:20,21,37,41`
- Изменить: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/processor/PostProcessor.kt:20,39,43`

Тест: новый не нужен — меняется только имя параметра, поведение проверяет прежняя `FeatureSpec`.

- [x] 1. `PreProcessor.kt`: в примере KDoc `stateBefore` → `state` (строки 20 и 21), тег и сигнатура:
  ```kotlin
     * @param state состояние до изменения
     * @param effect что произошло
     * @return реакции по порядку отправки; пустой список — реакции нет
     */
    public fun process(state: STATE, effect: EFFECT): List<Reaction<ACTION, NEWS>>
  ```
- [x] 2. `PostProcessor.kt`: в примере KDoc `stateAfter` → `state` (строка 20), тег и сигнатура:
  ```kotlin
     * @param state состояние после изменения
     * @param effect что произошло
     * @return реакции по порядку отправки; пустой список — реакции нет
     */
    public fun process(state: STATE, effect: EFFECT): List<Reaction<ACTION, NEWS>>
  ```
- [x] 3. Запустить `./gradlew :strata-core:check` — `BUILD SUCCESSFUL`, снимок API не изменился
- [x] 4. Коммит

### Задача 2: `ReactionProcessor` с командами `out` и `next`
- Создать: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/processor/ReactionScope.kt` — команды реакции
- Создать: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/processor/ReactionProcessor.kt` — процессор с регистрацией реакций
- Создать: `strata-core/src/commonTest/kotlin/io/github/nakulov/strata/core/fixture/TestEffect.kt` — Effect спек процессора
- Создать: `strata-core/src/commonTest/kotlin/io/github/nakulov/strata/core/processor/ReactionProcessorSpecData.kt` — процессоры спеки
- Создать: `strata-core/src/commonTest/kotlin/io/github/nakulov/strata/core/processor/ReactionProcessorSpec.kt` — случаи `ReactionProcessor`
- Изменить: `strata-core/api/android/strata-core.api`, `strata-core/api/desktop/strata-core.api` — порождённые

- [x] 1. Тест: `out` и `next` по порядку, реакция получает состояние; реакция без команд; Effect без реакции; общий тип вместе с наследником; повтор типа

  `TestEffect.kt`:
  ```kotlin
  package io.github.nakulov.strata.core.fixture

  sealed interface TestEffect {

      data class Loaded(
          val id: Int,
      ) : TestEffect

      data object Ignored : TestEffect

      data object Skipped : TestEffect

      sealed interface Failed : TestEffect {

          data object Network : Failed
      }
  }
  ```
  `ReactionProcessorSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.core.processor

  import io.github.nakulov.strata.core.fixture.FIRST_ID
  import io.github.nakulov.strata.core.fixture.SECOND_ID
  import io.github.nakulov.strata.core.fixture.TestAction
  import io.github.nakulov.strata.core.fixture.TestEffect
  import io.github.nakulov.strata.core.fixture.TestNews

  fun makeProcessor(): ReactionProcessor<Int, TestEffect, TestAction, TestNews> {
      return object : ReactionProcessor<Int, TestEffect, TestAction, TestNews>() {

          init {
              on<TestEffect.Loaded> { loaded, state ->
                  out(TestNews(id = loaded.id))
                  out(TestNews(id = state))
                  next(TestAction.Reload)
              }
              on<TestEffect.Ignored> { _, _ ->
                  // Ни одной команды: так выглядит реакция, условие которой не выполнено.
              }
              on<TestEffect.Failed> { _, _ -> out(TestNews(id = FIRST_ID)) }
              on<TestEffect.Failed.Network> { _, _ -> out(TestNews(id = SECOND_ID)) }
          }
      }
  }

  fun makeDuplicateProcessor(): ReactionProcessor<Int, TestEffect, TestAction, TestNews> {
      return object : ReactionProcessor<Int, TestEffect, TestAction, TestNews>() {

          init {
              on<TestEffect.Failed> { _, _ -> out(TestNews(id = FIRST_ID)) }
              on<TestEffect.Failed> { _, _ -> out(TestNews(id = SECOND_ID)) }
          }
      }
  }
  ```
  `ReactionProcessorSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.core.processor

  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.strata.core.fixture.FIRST_ID
  import io.github.nakulov.strata.core.fixture.INITIAL_STATE
  import io.github.nakulov.strata.core.fixture.SECOND_ID
  import io.github.nakulov.strata.core.fixture.TestAction
  import io.github.nakulov.strata.core.fixture.TestEffect
  import io.github.nakulov.strata.core.fixture.TestNews
  import io.kotest.core.spec.style.BehaviorSpec

  class ReactionProcessorSpec : BehaviorSpec({
      withGivens(
          nameFn = { case -> "${case.arg1}, состояние ${case.arg2}" },
          case(
              arg1 = TestEffect.Loaded(id = FIRST_ID),
              arg2 = INITIAL_STATE,
              arg3 = listOf(
                  Reaction.Out(news = TestNews(id = FIRST_ID)),
                  Reaction.Out(news = TestNews(id = INITIAL_STATE)),
                  Reaction.Next(action = TestAction.Reload),
              ),
          ),
          case(
              arg1 = TestEffect.Ignored,
              arg2 = INITIAL_STATE,
              arg3 = emptyList(),
          ),
          case(
              arg1 = TestEffect.Skipped,
              arg2 = INITIAL_STATE,
              arg3 = emptyList(),
          ),
          case(
              arg1 = TestEffect.Failed.Network,
              arg2 = INITIAL_STATE,
              arg3 = listOf(Reaction.Out(news = TestNews(id = FIRST_ID)), Reaction.Out(news = TestNews(id = SECOND_ID))),
          ),
      ) { effect, state, expected ->
          shouldReturnTest(expected) {
              makeProcessor().process(state, effect)
          }
      }
      shouldThrowWithMessageTest<IllegalArgumentException>(message = "Вторая реакция для Failed") {
          makeDuplicateProcessor()
      }
  })
  ```
- [x] 2. Минимальный код: команды и процессор

  `ReactionScope.kt`:
  ```kotlin
  package io.github.nakulov.strata.core.processor

  import io.github.nakulov.strata.core.action.Action
  import io.github.nakulov.strata.core.action.Internal
  import io.github.nakulov.strata.core.news.News

  /**
   * Команды реакции на Effect: [out] отправляет News наружу, [next] — следующее действие фиче.
   *
   * ### Как работает
   * Каждый вызов добавляет одну реакцию, порядок вызовов сохраняется. Ни одного вызова — реакции нет. Команды вызываются
   * внутри `on`: реакция, добавленная после его завершения, теряется.
   *
   * @param ACTION тип действий фичи
   * @param NEWS тип News фичи; наследник [News]
   * @param reactionConsumer получает каждую добавленную реакцию
   */
  public class ReactionScope<in ACTION : Action, in NEWS : News> internal constructor(
      private val reactionConsumer: (Reaction<ACTION, NEWS>) -> Unit,
  ) {

      /**
       * Отправляет News наружу: владелец фичи получает её из `Feature.news`.
       *
       * @param news сообщение
       */
      public fun out(news: NEWS) {
          add(Reaction.Out(news = news))
      }

      internal fun add(reaction: Reaction<ACTION, NEWS>) {
          reactionConsumer(reaction)
      }
  }

  /**
   * Отправляет фиче следующее действие. Оно встаёт в конец очереди, после уже принятых.
   *
   * [io.github.nakulov.strata.core.action.Wish] здесь не компилируется: его отправляют только снаружи.
   *
   * @param ACTION тип действия
   * @param action действие
   * @throws IllegalArgumentException если действие помечено и [Internal], и
   * [io.github.nakulov.strata.core.action.Wish]
   */
  public fun <ACTION : Internal> ReactionScope<ACTION, *>.next(action: ACTION) {
      add(Reaction.Next(action = action))
  }
  ```
  `ReactionProcessor.kt`:
  ````kotlin
  package io.github.nakulov.strata.core.processor

  import io.github.nakulov.strata.core.action.Action
  import io.github.nakulov.strata.core.news.News
  import kotlin.reflect.KClass

  /**
   * Базовый класс процессора, который называет только те Effect, на которые реагирует.
   *
   * ### Когда
   * Процессору нужен свой файл, зависимости или приватные методы.
   *
   * ### Как работает
   * Реакции регистрируются в `init` наследника через [on]. Effect без реакции пропускается. Подошли несколько реакций —
   * выполняются все, в порядке регистрации.
   *
   * Класс подходит и как [PreProcessor], и как [PostProcessor]. Состояние он получает то, которое даёт выбранный
   * параметр фичи: до или после [io.github.nakulov.strata.core.Reducer].
   *
   * Исключение внутри реакции не перехватывается и роняет приложение.
   *
   * ### Пример
   * ```
   * object SearchPostProcessor : ReactionProcessor<SearchState, SearchEffect, SearchAction, SearchNews>() {
   *
   *     init {
   *         on<SearchEffect.Found> { found, _ ->
   *             if (found.results.isEmpty()) {
   *                 out(SearchNews.ShowNothingFound)
   *             }
   *         }
   *         on<SearchEffect.Failed> { _, _ -> out(SearchNews.ShowError) }
   *     }
   * }
   * ```
   *
   * @param STATE тип состояния фичи
   * @param EFFECT тип Effect фичи
   * @param ACTION тип действий фичи
   * @param NEWS тип News фичи; наследник [News]
   */
  public open class ReactionProcessor<STATE, EFFECT : Any, ACTION : Action, NEWS : News> :
      PreProcessor<STATE, EFFECT, ACTION, NEWS>,
      PostProcessor<STATE, EFFECT, ACTION, NEWS> {

      private val reactionConsumers =
          mutableMapOf<KClass<out EFFECT>, ReactionScope<ACTION, NEWS>.(EFFECT, STATE) -> Unit>()

      final override fun process(state: STATE, effect: EFFECT): List<Reaction<ACTION, NEWS>> {
          val reactions = mutableListOf<Reaction<ACTION, NEWS>>()
          val scope = ReactionScope<ACTION, NEWS> { reaction -> reactions += reaction }
          for (reactionConsumer in reactionConsumers.values) {
              scope.reactionConsumer(effect, state)
          }
          return reactions
      }

      /**
       * Регистрирует реакцию на Effect [E].
       *
       * ### Пример
       * ```
       * on<SearchEffect.Failed> { _, _ -> out(SearchNews.ShowError) }
       * ```
       *
       * @param E класс Effect; его наследники сюда попадают
       * @param reactionConsumer по Effect и состоянию вызывает команды [ReactionScope]; ни одной — реакции нет
       * @throws IllegalArgumentException если реакция для [E] уже есть
       */
      protected inline fun <reified E : EFFECT> on(
          noinline reactionConsumer: ReactionScope<ACTION, NEWS>.(E, STATE) -> Unit,
      ) {
          register(E::class, reactionConsumer) { effect -> effect as? E }
      }

      @PublishedApi
      internal fun <E : EFFECT> register(
          effectClass: KClass<E>,
          reactionConsumer: ReactionScope<ACTION, NEWS>.(E, STATE) -> Unit,
          castFunction: (EFFECT) -> E?,
      ) {
          require(effectClass !in reactionConsumers) { "Вторая реакция для ${effectClass.simpleName}" }
          reactionConsumers[effectClass] = { effect, state ->
              castFunction(effect)?.let { matchedEffect -> reactionConsumer(matchedEffect, state) }
          }
      }
  }
  ````
- [x] 3. Запустить `./gradlew :strata-core:desktopTest --tests '*ReactionProcessorSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-core:updateLegacyAbi` — код выхода 0; в `strata-core/api/*/strata-core.api` добавились `ReactionProcessor`, `ReactionScope`, `ReactionScopeKt`
- [x] 5. Запустить `./gradlew :strata-core:check` — `BUILD SUCCESSFUL`, предупреждений о `ReactionProcessor.kt` нет
- [x] 6. Коммит — тест, код и снимки API вместе

### Задача 3: Короткая форма `createReactions { }`
- Создать: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/processor/ReactionBuilder.kt` — регистрация внутри блока
- Создать: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/processor/CreateReactions.kt` — создание процессора из блока
- Изменить: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/processor/ReactionProcessor.kt` — KDoc «Когда»
- Изменить: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/processor/PreProcessor.kt:13-25`, `PostProcessor.kt:13-27` — KDoc
- Создать: `strata-core/src/commonTest/kotlin/io/github/nakulov/strata/core/processor/CreateReactionsSpecData.kt` — процессоры спеки
- Создать: `strata-core/src/commonTest/kotlin/io/github/nakulov/strata/core/processor/CreateReactionsSpec.kt` — случаи `createReactions`
- Изменить: `strata-core/api/android/strata-core.api`, `strata-core/api/desktop/strata-core.api` — порождённые

- [x] 1. Тест: названный Effect, не названный Effect, повтор `on`

  `CreateReactionsSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.core.processor

  import io.github.nakulov.strata.core.fixture.FIRST_ID
  import io.github.nakulov.strata.core.fixture.SECOND_ID
  import io.github.nakulov.strata.core.fixture.TestAction
  import io.github.nakulov.strata.core.fixture.TestEffect
  import io.github.nakulov.strata.core.fixture.TestNews

  fun makeLoadedReactions(): ReactionProcessor<Int, TestEffect, TestAction, TestNews> {
      return createReactions {
          on<TestEffect.Loaded> { loaded, _ -> out(TestNews(id = loaded.id)) }
      }
  }

  fun makeDuplicateReactions(): ReactionProcessor<Int, TestEffect, TestAction, TestNews> {
      return createReactions {
          on<TestEffect.Loaded> { _, _ -> out(TestNews(id = FIRST_ID)) }
          on<TestEffect.Loaded> { _, _ -> out(TestNews(id = SECOND_ID)) }
      }
  }
  ```
  `CreateReactionsSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.core.processor

  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.strata.core.fixture.FIRST_ID
  import io.github.nakulov.strata.core.fixture.INITIAL_STATE
  import io.github.nakulov.strata.core.fixture.TestEffect
  import io.github.nakulov.strata.core.fixture.TestNews
  import io.kotest.core.spec.style.BehaviorSpec

  class CreateReactionsSpec : BehaviorSpec({
      withGivens(
          nameFn = { case -> "${case.arg1}" },
          case(arg1 = TestEffect.Loaded(id = FIRST_ID), arg2 = listOf(Reaction.Out(news = TestNews(id = FIRST_ID)))),
          case(arg1 = TestEffect.Skipped, arg2 = emptyList()),
      ) { effect, expected ->
          shouldReturnTest(expected) {
              makeLoadedReactions().process(INITIAL_STATE, effect)
          }
      }
      shouldThrowWithMessageTest<IllegalArgumentException>(message = "Вторая реакция для Loaded") {
          makeDuplicateReactions()
      }
  })
  ```
- [x] 2. Минимальный код: регистрация в блоке и создание процессора

  `ReactionBuilder.kt`:
  ````kotlin
  package io.github.nakulov.strata.core.processor

  import io.github.nakulov.strata.core.action.Action
  import io.github.nakulov.strata.core.news.News

  /**
   * Регистрирует реакции внутри блока [createReactions].
   *
   * @param STATE тип состояния фичи
   * @param EFFECT тип Effect фичи
   * @param ACTION тип действий фичи
   * @param NEWS тип News фичи; наследник [News]
   * @property processor процессор, в который попадают реакции
   */
  public class ReactionBuilder<STATE, EFFECT : Any, ACTION : Action, NEWS : News> internal constructor(
      @PublishedApi
      internal val processor: ReactionProcessor<STATE, EFFECT, ACTION, NEWS>,
  ) {

      /**
       * Регистрирует реакцию на Effect [E].
       *
       * ### Пример
       * ```
       * on<SearchEffect.Failed> { _, _ -> out(SearchNews.ShowError) }
       * ```
       *
       * @param E класс Effect; его наследники сюда попадают
       * @param reactionConsumer по Effect и состоянию вызывает команды [ReactionScope]; ни одной — реакции нет
       * @throws IllegalArgumentException если реакция для [E] уже есть
       */
      public inline fun <reified E : EFFECT> on(
          noinline reactionConsumer: ReactionScope<ACTION, NEWS>.(E, STATE) -> Unit,
      ) {
          processor.register(E::class, reactionConsumer) { effect -> effect as? E }
      }
  }
  ````
  `CreateReactions.kt`:
  ````kotlin
  package io.github.nakulov.strata.core.processor

  import io.github.nakulov.strata.core.action.Action
  import io.github.nakulov.strata.core.news.News

  /**
   * Создаёт процессор, который называет только те Effect, на которые реагирует.
   *
   * ### Когда
   * Реакции умещаются в несколько строк в конструкторе фичи. Для процессора в своём файле есть [ReactionProcessor].
   *
   * ### Пример
   * ```
   * class SearchFeature(
   *     actor: SearchActor,
   * ) : Feature<SearchAction, SearchState, SearchEffect, SearchNews>(
   *     initialState = SearchState(),
   *     actor = actor,
   *     reducer = SearchReducer,
   *     postProcessor = createReactions {
   *         on<SearchEffect.Failed> { _, _ -> out(SearchNews.ShowError) }
   *     },
   * )
   * ```
   *
   * @param STATE тип состояния фичи
   * @param EFFECT тип Effect фичи
   * @param ACTION тип действий фичи
   * @param NEWS тип News фичи; наследник [News]
   * @param builderConsumer регистрирует реакции через [ReactionBuilder.on]
   * @return процессор для любого из двух параметров фичи: `preProcessor` или `postProcessor`
   * @throws IllegalArgumentException если на один класс Effect зарегистрированы две реакции
   */
  public fun <STATE, EFFECT : Any, ACTION : Action, NEWS : News> createReactions(
      builderConsumer: ReactionBuilder<STATE, EFFECT, ACTION, NEWS>.() -> Unit,
  ): ReactionProcessor<STATE, EFFECT, ACTION, NEWS> {
      val processor = ReactionProcessor<STATE, EFFECT, ACTION, NEWS>()
      ReactionBuilder(processor).builderConsumer()
      return processor
  }
  ````
- [x] 3. KDoc

  `ReactionProcessor.kt`, раздел «Когда»:
  ```kotlin
   * ### Когда
   * Процессору нужен свой файл, зависимости или приватные методы. Для короткого процессора прямо в конструкторе фичи есть
   * [createReactions].
  ```
  `PreProcessor.kt`, разделы «Как работает» и «Пример» целиком:
  ````kotlin
   * ### Как работает
   * Функция чистая. Исключение не перехватывается и роняет приложение.
   *
   * Процессор создаёт [createReactions], а в своём файле он наследует [ReactionProcessor]. Реализация интерфейса
   * напрямую нужна, когда реакция не зависит от типа Effect.
   *
   * ### Пример
   * ```
   * preProcessor = createReactions {
   *     on<SearchEffect.Found> { _, state ->
   *         if (!state.hasResults) {
   *             out(SearchNews.FirstFound)
   *         }
   *     }
   * }
   * ```
  ````
  `PostProcessor.kt`, те же разделы целиком:
  ````kotlin
   * ### Как работает
   * Функция чистая. Исключение не перехватывается и роняет приложение.
   *
   * Процессор создаёт [createReactions], а в своём файле он наследует [ReactionProcessor]. Реализация интерфейса
   * напрямую нужна, когда реакция не зависит от типа Effect.
   *
   * ### Пример
   * ```
   * postProcessor = createReactions {
   *     on<SearchEffect.Failed> { _, _ -> out(SearchNews.ShowError) }
   * }
   * ```
  ````
- [x] 4. Запустить `./gradlew :strata-core:desktopTest --tests '*CreateReactionsSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-core:updateLegacyAbi` — код выхода 0, добавились `CreateReactionsKt` и `ReactionBuilder`; затем отдельно `./gradlew :strata-core:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест, код и снимки API вместе

### Задача 4: README ядра показывает новую запись
- Изменить: `strata-core/README.md:13,51,54,69,103`

Тест и проверки языка: не применимы — текст без логики.

- [x] 1. Строка 13 таблицы:
  ```markdown
  | `PreProcessor` / `PostProcessor` | Реакции на Effect до и после Reducer: `out(news)` наружу, `next(internal)` обратно в Actor |
  ```
- [x] 2. Строка 51 в примере `SearchFeature`, вместо `postProcessor = SearchPostProcessor,`:
  ```kotlin
      postProcessor = createReactions {
          on<SearchEffect.Found> { _, _ -> out(SearchNews.Found) }
      },
  ```
- [x] 3. Новый раздел перед «## Соглашение: наследник только передаёт части»:
  ````markdown
  ## Реакции

  Процессор называет только те Effect, на которые реагирует; остальные пропускаются. Короткий процессор пишется в
  конструкторе фичи через `createReactions { }`. Процессор со своим файлом, зависимостями или приватными методами —
  наследник `ReactionProcessor`:

  ```kotlin
  object SearchPostProcessor : ReactionProcessor<SearchState, SearchEffect, SearchAction, SearchNews>() {

      init {
          on<SearchEffect.Found> { found, _ ->
              if (found.results.isNotEmpty()) {
                  out(SearchNews.Found)
              }
          }
      }
  }
  ```

  `on` ловит класс Effect вместе с наследниками; подошли несколько — выполняются все, по порядку. Оба вида подходят и
  для `preProcessor`, и для `postProcessor`: разница только в состоянии, до или после Reducer. Нужный параметр
  проверьте сами, компилятор их не различает.
  ````
- [x] 4. Раздел «Доставка», пункт «Каждый Effect проходит PreProcessor → …»:
  ```markdown
  - Каждый Effect проходит PreProcessor → Reducer → PostProcessor в одной корутине; `next` встаёт в конец очереди.
  ```
- [x] 5. Раздел «Ошибки», пункт «Общий сценарий „что-то пошло не так“»:
  ```markdown
  - Общий сценарий «что-то пошло не так» — обычная News: PostProcessor вызывает `out(ShowError(error))`.
  ```
- [x] 6. Коммит

### Задача 5: Тестовые фичи на `createReactions { }`
- Изменить: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture/feature/ScreenTestFeature.kt:4,20-25`
- Изменить: `strata-screen-test/src/desktopTest/kotlin/io/github/nakulov/strata/screen/test/fixture/feature/SampleFeature.kt:4,18-23`

Рефакторинг без изменения поведения: тест — прежние спеки обоих модулей, без правок. В обоих файлах импорт `io.github.nakulov.strata.core.processor.Reaction` → `io.github.nakulov.strata.core.processor.createReactions`.

- [x] 1. `ScreenTestFeature.kt`, параметр `postProcessor` целиком:
  ```kotlin
      postProcessor = createReactions {
          on<ScreenTestAction.Emit> { emit, _ -> out(emit.news) }
      },
  ```
- [x] 2. `SampleFeature.kt`, параметр `postProcessor` целиком:
  ```kotlin
      postProcessor = createReactions {
          on<SampleAction.Emit> { emit, _ -> out(emit.news) }
      },
  ```
- [x] 3. Запустить `./gradlew :strata-screen:check :strata-screen-test:check --parallel` — `BUILD SUCCESSFUL`
- [x] 4. Коммит

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `createReactions { }` и `ReactionProcessor` доступны, Effect без `on` не даёт реакций
- [x] Крайние случаи обработаны: реакция без команд, общий тип вместе с наследником, повтор типа
- [x] Документация: `strata-core/README.md` и KDoc описывают новую запись

## PR 2: Примеры с контейнерами показывают новую запись
**Объём:** `sample/tabs`, `sample/list-detail`, `sample/wizard` — процессоры; ≈ 9 файлов

Во всех задачах PR 2 и PR 3 — рефакторинг без изменения поведения: тест — прежние `*FeatureSpec` модуля, без правок. В каждом файле импорт `io.github.nakulov.strata.core.processor.Reaction` → `io.github.nakulov.strata.core.processor.createReactions`, а параметр процессора заменяется целиком на показанный.

### Задача 6: Вкладки
- Изменить: `sample/tabs/src/commonMain/kotlin/io/github/nakulov/strata/sample/tabs/note/feature/note/NoteFeature.kt:4,17-21`
- Изменить: `sample/tabs/src/commonMain/kotlin/io/github/nakulov/strata/sample/tabs/page/feature/page/PageFeature.kt:4,22-28`
- Изменить: `sample/tabs/src/commonMain/kotlin/io/github/nakulov/strata/sample/tabs/shell/feature/tabs/TabsFeature.kt:4,17-21`

- [x] 1. `NoteFeature.kt`:
  ```kotlin
          postProcessor = createReactions {
              on<NoteAction.Close> { _, _ -> out(NoteNavigation.Closed) }
          },
  ```
- [x] 2. `PageFeature.kt` (функция `createOpenDeeper` остаётся):
  ```kotlin
      postProcessor = createReactions {
          on<PageAction.OpenDeeper> { _, state -> out(createOpenDeeper(state)) }
          on<PageAction.OpenNote> { _, _ -> out(PageNavigation.OpenNote) }
      },
  ```
- [x] 3. `TabsFeature.kt`:
  ```kotlin
      postProcessor = createReactions {
          on<TabsAction.Select> { select, _ -> out(TabsNavigation.SelectTab(tab = select.tab)) }
      },
  ```
- [x] 4. Запустить `./gradlew :sample:tabs:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит

### Задача 7: Список и элемент
- Изменить: `sample/list-detail/src/commonMain/kotlin/io/github/nakulov/strata/sample/list/detail/settings/feature/settings/ItemSettingsFeature.kt:4,17-21`
- Изменить: `sample/list-detail/src/commonMain/kotlin/io/github/nakulov/strata/sample/list/detail/shell/feature/shell/ListDetailShellFeature.kt:4,17-23`
- Изменить: `sample/list-detail/src/commonMain/kotlin/io/github/nakulov/strata/sample/list/detail/detail/feature/detail/ItemDetailFeature.kt:4,17-22`
- Изменить: `sample/list-detail/src/commonMain/kotlin/io/github/nakulov/strata/sample/list/detail/list/feature/list/ItemListFeature.kt:4,25-31`
- Изменить: `sample/list-detail/src/commonMain/kotlin/io/github/nakulov/strata/sample/list/detail/filter/feature/filter/ItemFilterFeature.kt:4,16-22`

- [x] 1. `ItemSettingsFeature.kt`:
  ```kotlin
          postProcessor = createReactions {
              on<ItemSettingsAction.Close> { _, _ -> out(ItemSettingsNavigation.Closed) }
          },
  ```
- [x] 2. `ListDetailShellFeature.kt`:
  ```kotlin
      postProcessor = createReactions {
          on<ListDetailShellAction.Select> { select, _ -> out(ListDetailShellNavigation.SelectTab(tab = select.tab)) }
      },
  ```
- [x] 3. `ItemDetailFeature.kt`:
  ```kotlin
      postProcessor = createReactions {
          on<ItemDetailAction.OpenSettings> { _, _ -> out(ItemDetailNavigation.OpenSettings) }
      },
  ```
- [x] 4. `ItemListFeature.kt`:
  ```kotlin
      postProcessor = createReactions {
          on<ItemListAction.OpenItem> { openItem, _ -> out(ItemListNavigation.OpenItem(id = openItem.id)) }
          on<ItemListAction.OpenFilter> { _, _ -> out(ItemListNavigation.OpenFilter) }
      },
  ```
- [x] 5. `ItemFilterFeature.kt`:
  ```kotlin
          postProcessor = createReactions {
              on<ItemFilterAction.Select> { select, _ -> out(ItemFilterNavigation.Selected(filter = select.filter)) }
          },
  ```
- [x] 6. Запустить `./gradlew :sample:list-detail:check` — `BUILD SUCCESSFUL`
- [x] 7. Коммит

### Задача 8: Мастер
- Изменить: `sample/wizard/src/commonMain/kotlin/io/github/nakulov/strata/sample/wizard/shell/feature/wizard/WizardFeature.kt:4,24-29`

- [x] 1. `WizardFeature.kt` (функция `createNextNavigation` остаётся):
  ```kotlin
      postProcessor = createReactions {
          on<WizardAction.Next> { nextAction, state -> out(createNextNavigation(state, nextAction.from)) }
      },
  ```
- [x] 2. Запустить `./gradlew :sample:wizard:check` — `BUILD SUCCESSFUL`
- [x] 3. Коммит

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Запустить `! grep -rqE "core\.processor\.Reaction$" sample/tabs/src sample/list-detail/src sample/wizard/src` — код выхода 0: процессоров со списком нет
- [x] Что даёт этот PR — проверено: примеры с контейнерами называют только Effect с реакцией
- [x] Крайние случаи обработаны: прежние `*FeatureSpec` зелёные без правок

## PR 3: Остальные примеры показывают новую запись
**Объём:** `sample/home`, `picker`, `payment`, `counter`, `windows`, `sheet`, `palette`, `session`, `dagger/catalog` — процессоры; ≈ 14 файлов

### Задача 9: Главный экран, выбор, оплата
- Изменить: `sample/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/home/main/feature/home/HomeFeature.kt:4,17-26`
- Изменить: `sample/picker/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/main/feature/picker/PickerFeature.kt:4,18-23`
- Изменить: `sample/payment/src/commonMain/kotlin/io/github/nakulov/strata/sample/payment/main/feature/payment/PaymentFeature.kt:4,15-20`

- [x] 1. `HomeFeature.kt`:
  ```kotlin
      postProcessor = createReactions {
          on<HomeAction.OpenItem> { openItem, state ->
              // first, а не find: id не из списка — ошибка в коде, молча она не проходит.
              val openedItem = state.items
                  .first { item -> item.id == openItem.id }
              out(HomeNavigation.OpenRoute(route = openedItem.route))
          }
      },
  ```
- [x] 2. `PickerFeature.kt`:
  ```kotlin
      postProcessor = createReactions {
          on<PickerAction.Pick> { pick, _ -> out(PickerNavigation.Picked(color = pick.color)) }
          on<PickerAction.Clear> { _, _ -> out(PickerNavigation.Cleared) }
      },
  ```
- [x] 3. `PaymentFeature.kt`:
  ```kotlin
      postProcessor = createReactions {
          on<PaymentAction.Pay> { _, state -> out(PaymentNavigation.Paid(orderId = state)) }
          on<PaymentAction.Cancel> { _, _ -> out(PaymentNavigation.Cancelled) }
      },
  ```
- [x] 4. Запустить `./gradlew :sample:home:check :sample:picker:check :sample:payment:check --parallel` — `BUILD SUCCESSFUL`
- [x] 5. Коммит

### Задача 10: Счётчик
- Изменить: `sample/counter/src/commonMain/kotlin/io/github/nakulov/strata/sample/counter/picker/feature/picker/CounterPickerFeature.kt:4,17-21`
- Изменить: `sample/counter/src/commonMain/kotlin/io/github/nakulov/strata/sample/counter/main/feature/counter/CounterFeature.kt:4,17-23`

- [x] 1. `CounterPickerFeature.kt`:
  ```kotlin
          postProcessor = createReactions {
              on<CounterPickerAction.Pick> { _, state -> out(CounterPickerNavigation.Picked(id = state.id)) }
          },
  ```
- [x] 2. `CounterFeature.kt`:
  ```kotlin
          postProcessor = createReactions {
              on<CounterAction.Save> { _, state -> out(CounterEvent.Saved(count = state.count)) }
              on<CounterAction.OpenPicker> { _, _ -> out(CounterNavigation.OpenPicker) }
          },
  ```
- [x] 3. Запустить `./gradlew :sample:counter:check` — `BUILD SUCCESSFUL`
- [x] 4. Коммит

### Задача 11: Окна
- Изменить: `sample/windows/src/commonMain/kotlin/io/github/nakulov/strata/sample/windows/page/feature/page/PageFeature.kt:4,16-20`
- Изменить: `sample/windows/src/commonMain/kotlin/io/github/nakulov/strata/sample/windows/dialog/feature/dialog/DialogFeature.kt:4,17-21`
- Изменить: `sample/windows/src/commonMain/kotlin/io/github/nakulov/strata/sample/windows/main/feature/windows/WindowsFeature.kt:4,19-31`

- [x] 1. `PageFeature.kt`:
  ```kotlin
      postProcessor = createReactions {
          on<PageAction.OpenNext> { _, state -> out(PageNavigation.OpenPage(number = state.number + 1)) }
      },
  ```
- [x] 2. `DialogFeature.kt`:
  ```kotlin
          postProcessor = createReactions {
              on<DialogAction.Close> { _, _ -> out(DialogNavigation.Closed) }
          },
  ```
- [x] 3. `WindowsFeature.kt`:
  ```kotlin
          postProcessor = createReactions {
              on<WindowsAction.ShowDialog> { _, _ -> out(WindowsNavigation.OpenDialog) }
              on<WindowsAction.OpenPage> { _, _ -> out(WindowsNavigation.OpenPage(number = FIRST_PAGE)) }
              on<WindowsAction.OpenWindow> { _, _ -> out(WindowsNavigation.OpenWindow(number = FIRST_PAGE)) }
          },
  ```
- [x] 4. Запустить `./gradlew :sample:windows:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит

### Задача 12: Sheet
- Изменить: `sample/sheet/src/commonMain/kotlin/io/github/nakulov/strata/sample/sheet/home/feature/home/SheetHomeFeature.kt:4,21-26`
- Изменить: `sample/sheet/src/commonMain/kotlin/io/github/nakulov/strata/sample/sheet/counter/feature/sheet/SheetFeature.kt:4,20-25`

- [x] 1. `SheetHomeFeature.kt`:
  ```kotlin
          postProcessor = createReactions {
              on<SheetHomeAction.OpenSheet> { _, _ -> out(SheetHomeNavigation.OpenSheet) }
          },
  ```
- [x] 2. `SheetFeature.kt`:
  ```kotlin
          postProcessor = createReactions {
              on<SheetAction.Finish> { _, state -> out(SheetNavigation.Finished(count = state.count)) }
          },
  ```
- [x] 3. Запустить `./gradlew :sample:sheet:check` — `BUILD SUCCESSFUL`
- [x] 4. Коммит

### Задача 13: Палитра и сессия
- Изменить: `sample/palette/src/commonMain/kotlin/io/github/nakulov/strata/sample/palette/main/feature/palette/PaletteFeature.kt:4,21-31`
- Изменить: `sample/session/src/commonMain/kotlin/io/github/nakulov/strata/sample/session/main/feature/session/SessionFeature.kt:4,16-23`

- [x] 1. `PaletteFeature.kt`:
  ```kotlin
          postProcessor = createReactions {
              on<PaletteAction.OpenPicker> { _, state -> out(PaletteNavigation.OpenPicker(selected = state.color)) }
          },
  ```
- [x] 2. `SessionFeature.kt`:
  ```kotlin
          postProcessor = createReactions {
              on<SessionAction.SignIn> { _, _ -> out(SessionNavigation.OpenHome) }
              on<SessionAction.SignOut> { _, _ -> out(SessionNavigation.OpenLogin) }
              on<SessionAction.Pay> { pay, _ -> out(SessionNavigation.OpenPayment(orderId = pay.orderId)) }
          },
  ```
- [x] 3. Запустить `./gradlew :sample:palette:check :sample:session:check --parallel` — `BUILD SUCCESSFUL`
- [x] 4. Коммит

### Задача 14: Магазин на Dagger
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/ProductFeature.kt:4,29-40`
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/feature/catalog/CatalogFeature.kt:4,24-30`

- [ ] 1. `ProductFeature.kt`, оба процессора:
  ```kotlin
      preProcessor = createReactions {
          on<ProductEffect.Closed> { _, _ -> out(ProductNavigation.Closed) }
      },
      postProcessor = createReactions {
          on<ProductEffect.Ordered> { _, _ -> out(ProductEvent.Ordered) }
      },
  ```
- [ ] 2. `CatalogFeature.kt` (`emptyList()` в `initialState` остаётся — это данные):
  ```kotlin
      preProcessor = createReactions {
          on<CatalogEffect.ProductOpened> { opened, _ -> out(CatalogNavigation.OpenProduct(id = opened.id)) }
          on<CatalogEffect.OrdersOpened> { _, _ -> out(CatalogNavigation.OpenOrders) }
      },
  ```
- [ ] 3. Запустить `./gradlew :sample:dagger:catalog:check` — `BUILD SUCCESSFUL`
- [ ] 4. Коммит

### Приёмка
- [ ] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [ ] Запустить `! grep -rqE "core\.processor\.Reaction$" sample --include="*.kt"` — код выхода 0: в примерах нет процессоров со списком
- [ ] Что даёт этот PR — проверено: все примеры называют только Effect с реакцией
- [ ] Крайние случаи обработаны: прежние `*FeatureSpec` зелёные без правок
- [ ] Критерии цели из «Обзора» — по пунктам

## Открыто
- Нет

## После завершения
- Ручная проверка: `./gradlew :sample:app-desktop:run` — открыть вкладки, мастер и sheet, пройти вперёд и назад; переходы работают как раньше
- Ручная проверка: `./gradlew :sample:dagger:app-desktop:run` — открыть товар, заказать, закрыть карточку; сообщение о заказе показано, карточка закрылась
- Nakulov/engineering-standards#460 — обновить раскладку экрана в банке
