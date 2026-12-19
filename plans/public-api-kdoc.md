# Публичный API Strata описан KDoc в едином формате

**Цель:** у всего `public` и `protected` API модулей `strata-*` есть KDoc в едином формате, а detekt роняет сборку на объявлении без KDoc.
**Архитектура:** правило проекта `docs/project/kdoc.md` задаёт формат, готовые правила detekt проверяют наличие KDoc. KDoc пишутся заново по коду, модуль за модулем; готовый модуль попадает в список `includes` правил.
**Стек:** KDoc, detekt `2.0.0-alpha.6` (набор `comments`), Kotlin Multiplatform.

---

## Ограничения
- Не трогать: код `strata-*` — меняются только KDoc. `checkKotlinAbi` внутри `check` подтверждает, что публичный API прежний. Странное поведение или баг — отдельная задача.
- Не трогать: `sample/` — не библиотека.
- Не трогать: KDoc и комментарии существующих `internal`- и `private`-объявлений — задача про публичный API.
- Своё правило detekt не пишем: готовых достаточно для наличия KDoc, остальное проверяет ревью.
- `@Suppress` не добавляем (KT-DOC-7).
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: правило проекта о KDoc, его проверка в detekt, новые KDoc у 87 файлов публичного API, сверка README с кодом.
- Какую проблему решает, что даёт: по KDoc видно, зачем нужно объявление, что значит каждый параметр, что возвращается и какие исключения бросаются.
- Как встраивается: правила detekt идут в общий `detekt-project.yml`, который уже подключён ко всем модулям (`build-logic/convention/src/main/kotlin/strata.multiplatform.gradle.kts:49`).
- Критерии цели:
  - правила `UndocumentedPublicClass`, `UndocumentedPublicFunction`, `UndocumentedPublicProperty`, `OutdatedDocumentation` включены для всех 8 модулей `strata-*`;
  - `./gradlew check` зелёный, ABI не изменился;
  - `docs/project/kdoc.md` описывает формат, строка о нём есть в `docs/project/README.md`;
  - README модулей не противоречат коду и новым KDoc.

## Контекст
- Задействованные файлы: `detekt-project.yml` — правила проекта поверх стандарта; `docs/project/README.md` — таблица правил проекта; `strata-*/src/*Main/**` — публичный API.
- Паттерны: формат файла правил — `docs/project/screen-layout.md` (ID, «Почему», «Проверка»). Предметная область примеров — поиск, как в нынешних README.
- Зависимости: новых нет.
- Проверено опытом в копии проекта:
  - `UndocumentedPublic*` по умолчанию исключают `**/test/**`. Под маску попадает пакет `…/core/test/`, поэтому модули `strata-*-test` молча не проверялись бы. Нужен `excludes: []`.
  - `OutdatedDocumentation` ловит неполный набор тегов, но KDoc совсем без тегов пропускает.
  - Непубличный `private val` конструктора описывается через `@param`, остальные `val` — через `@property`; `@param` для публичного `val` — ошибка `OutdatedDocumentation`.

## Структура файлов
Правило и проверка:
- Создать: `docs/project/kdoc.md` — формат KDoc публичного API
- Изменить: `docs/project/README.md:7` — строка о правиле
- Изменить: `detekt-project.yml:6` — правила набора `comments` и список готовых модулей

Публичный API (только KDoc):
- Изменить: `strata-core-test/src/commonMain/**` — 2 файла
- Изменить: `strata-core/src/commonMain/**` — 17 файлов
- Изменить: `strata-navigation/src/commonMain/**` — 39 файлов
- Изменить: `strata-navigation-adaptive/src/commonMain/**` — 3 файла
- Изменить: `strata-navigation-material3/src/commonMain/**` — 2 файла
- Изменить: `strata-navigation-test/src/commonMain/**` — 3 файла
- Изменить: `strata-screen/src/commonMain/**`, `strata-screen/src/androidMain/**` — 18 файлов
- Изменить: `strata-screen-test/src/commonMain/**` — 3 файла

Сценарии:
- Изменить: `strata-navigation/README.md:128` — расхождение с кодом и перечисление параметров. Остальные README сверены с кодом при планировании, расхождений нет.

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — полный формат у публичного API, проверка готовыми правилами detekt, внедрение по модулям.
- Решения:
  - Модуль попадает в `includes`, когда готов целиком, — иначе сборка красная между PR. `strata-navigation` описывается в трёх PR, поэтому в PR 3 и PR 4 добавляются его готовые пакеты, а в PR 5 их заменяет одна строка на весь модуль.
  - Список модулей — один YAML-якорь на четыре правила: новый модуль добавляется одной строкой.
  - `ignoreDefaultCompanionObject: true` — KDoc безымянного `companion object` повторял бы KDoc класса.
- Как вписывается в систему: проверка идёт в том же `check`, что и остальные правила.
- Обратная совместимость: не затронута — сигнатуры прежние.
- Изменено при плане: 7 PR вместо 4 (лимит 20 файлов на PR); существующие `internal`-классы не правятся, правило для них действует в новом и изменяемом коде.
- Запасной: нет — наличие KDoc проверяют готовые правила, опыт это подтвердил.
- Отклонено: своё правило detekt для KDoc без тегов — отдельный модуль с тестами на альфа-версии API; заводится в Backlog.

## Технические детали
- Формат блоков в задачах: KDoc и строка кода, перед которой он стоит. Порядок блоков — как в файле. Если такая строка в файле не одна, под ней показаны следующие строки объявления — по ним видно, к какому из них относится KDoc.
- Как применять блок: у объявления есть KDoc — заменить целиком; нет — вставить перед указанной строкой с её отступом. Аннотации, комментарии `//` и код не меняются.
- Порядок тегов: `@param` параметров типа → `@param` / `@property` параметров в порядке объявления → `@return` → `@throws`. Другой порядок роняет `OutdatedDocumentation`.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: правило KDoc действует на первом модуле
  - [x] Задача 1: формат KDoc записан в правилах проекта
  - [x] Задача 2: `strata-core-test` описан и проверяется detekt
  - [x] Приёмка
- PR 2: `strata-core` описан по правилу
  - [x] Задача 3: фича и её приём действий
  - [x] Задача 4: обработка действий
  - [x] Задача 5: реакции, сохранение и лог; проверка модуля
  - [x] Приёмка
- PR 3: маршруты, команды и держатель навигации описаны по правилу
  - [x] Задача 6: маршруты и контракты
  - [x] Задача 7: команды
  - [x] Задача 8: дерево и держатель
  - [x] Приёмка
- PR 4: регистрация и вид показа экранов описаны по правилу
  - [x] Задача 9: фабрики и реестр экранов
  - [x] Задача 10: виды показа
  - [x] Задача 11: стратегии показа `-adaptive` и `-material3`; проверка модулей
  - [x] Приёмка
- PR 5: хост навигации описан по правилу
  - [x] Задача 12: хост и его значения
  - [x] Задача 13: `strata-navigation-test`; проверка модулей
  - [x] Задача 14: README навигации совпадает с кодом
  - [x] Приёмка
- PR 6: `strata-screen` описан по правилу
  - [x] Задача 15: ViewModel экрана
  - [x] Задача 16: News, View и лог
  - [ ] Задача 17: хосты экрана; проверка модуля
  - [ ] Приёмка
- PR 7: `strata-screen-test` описан, проверка действует на всех модулях
  - [ ] Задача 18: сценарий экрана; проверка модуля
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- завести в Backlog задачу о своём правиле detekt: KDoc без `@param` у объявления с параметрами

## PR 1: правило KDoc действует на первом модуле
**Объём:** `docs/project/kdoc.md`, `docs/project/README.md` — правило; `detekt-project.yml` — проверка; `strata-core-test` — первый модуль; ≈ 5 файлов

### Задача 1: формат KDoc записан в правилах проекта
- Создать: `docs/project/kdoc.md` — формат KDoc публичного API
- Изменить: `docs/project/README.md:7` — строка о правиле

Тест: не применим — документация.

- [x] 1. Создать `docs/project/kdoc.md`:

````markdown
# KDoc публичного API — KDOC

Отступление от `KT-DOC-2` банка (KDoc только у нетривиального): в `strata-*` KDoc есть у всего публичного API. Причина: это библиотека, её пользователь видит в IDE только сигнатуру и KDoc.

Примеры правил — поиск: одна нейтральная предметная область на все модули.

### KDOC-1. KDoc есть у всего `public` и `protected` в `strata-*`, включая `strata-*-test`
Почему: объявление без KDoc пользователь библиотеки понимает только по её исходникам.
Проверка: detekt `UndocumentedPublicClass`, `UndocumentedPublicFunction`, `UndocumentedPublicProperty`
- `internal`-класс с неочевидной ролью — короткий KDoc или комментарий «зачем нужен».
- `private` — без KDoc; «почему» — комментарием (`KT-DOC-5`).
- `override` — без своего KDoc, пока поведение не отличается от описанного у базы.
- Новый модуль `strata-*` добавляется в список `includes` правил `comments` в `detekt-project.yml`.

### KDOC-2. Порядок: первая фраза → разделы → теги
Почему: одинаковое место у одинаковых сведений — ответ находится без чтения всего текста.
Проверка: ревью; полнота и порядок уже начатых тегов — detekt `OutdatedDocumentation`
- Первая фраза — что делает объявление. Она есть всегда.
- Разделы — только `### Когда`, `### Как работает`, `### Пример`, в этом порядке. Раздел есть, когда в нём есть факт, которого не видно из первой фразы и тегов.
- `### Когда` и `### Как работает` обязательны у классов с поведением, от которых наследуются или которые создают: `Feature`, `Actor`, `StrataViewModel`. Моделям, маркерам, `fun interface` и видам показа раздел нужен, только если в нём есть факт.

### KDOC-3. Теги обязательны
Почему: из сигнатуры не видно, что значат `null`, значение по умолчанию и когда вызов упадёт.
Проверка: ревью (KDoc совсем без тегов detekt пропускает)
- `@property` — `val` и `var` конструктора, кроме `private`. `@param` — всё остальное: параметры функции, параметры типа, обычные и `private` параметры конструктора.
- `@return` — если результат не `Unit`. `@throws` — каждое исключение, которое бросает сама функция.
- Порядок — как в объявлении: параметры типа, параметры, `@return`, `@throws`.
- Описание не повторяет имя и тип. В нём смысл, допустимые значения, что значат `null` и значение по умолчанию.
- Свойство — что хранит и когда меняется. У `enum` и `sealed` KDoc есть у каждого варианта.

### KDOC-4. Пример — код прямо в KDoc, до 15 строк
Почему: пример виден в IDE сразу; ссылка `@sample` показывает в исходнике только имя функции.
Проверка: ревью
- Обязателен: у классов, от которых наследуются или которые создают; у точек входа; у функций, которые принимают лямбды.
- У остальных, включая `fun interface`, — только если из сигнатуры неясно, как вызывать или реализовать.
- Класс показывает картину целиком, метод — только свой вызов.
- У перегрузок, которые отличаются только числом параметров, хватает примера у первых двух.
- Код примера — по банку, как обычный код: типы результата явные, литералы с именами.

### KDOC-5. KDoc самодостаточен, README описывает сценарий
Почему: сведения в двух местах расходятся.
Проверка: ревью
- KDoc не отсылает в README. README не перечисляет параметры и исключения.
- Термины — из API своего модуля и его зависимостей; другое понятие объясняется при первом упоминании.
- Одна мысль — одно предложение, без цепочек через двоеточие и точку с запятой. Исключение — описания в тегах.

## Образцы

Функция с лямбдами:

```kotlin
/**
 * Регистрирует обработчик действия [A] лямбдой.
 *
 * ### Когда
 * Обработка умещается в несколько строк. Для большой логики есть [handle] с классом [Handler].
 *
 * ### Пример
 * ```
 * on<SearchAction.Query>(
 *     strategy = Strategy.Latest,
 *     errorFunction = { error -> SearchEffect.Failed(error) },
 * ) { query, _ ->
 *     repository.search(query.text)
 *         .map { results -> SearchEffect.Found(results) }
 * }
 * ```
 *
 * @param A точный класс действия; его наследники сюда не попадают
 * @param strategy что делать с новым действием, пока выполняется предыдущее
 * @param errorFunction переводит ошибку обработчика в Effect; `null` — ошибка не ожидалась, приложение падает
 * @param handleFunction по действию и состоянию возвращает поток Effect
 * @throws IllegalArgumentException если обработчик для [A] уже есть
 */
```

Функция, у которой всё видно из первой фразы и тегов:

```kotlin
/**
 * Вычисляет новое состояние по Effect.
 *
 * @param state состояние до Effect
 * @param effect что произошло
 * @return новое состояние; то же самое, если Effect его не меняет
 */
```
````

- [x] 2. В `docs/project/README.md` добавить строку таблицы после строки `screen-layout.md`:

```markdown
| пишешь или правишь публичный API модуля `strata-*` | [kdoc.md](kdoc.md) | `./gradlew :<модуль>:check` — до коммита |
```

- [x] 3. Коммит «Формат KDoc публичного API записан в правилах проекта»

### Задача 2: `strata-core-test` описан и проверяется detekt
- Изменить: `detekt-project.yml:6` — правила набора `comments`
- Изменить: `strata-core-test/src/commonMain/kotlin/io/github/nakulov/strata/core/test/FakeFeatureHandle.kt:11` — KDoc
- Изменить: `strata-core-test/src/commonMain/kotlin/io/github/nakulov/strata/core/test/FeatureTest.kt:13` — KDoc

Тест — сама проверка detekt: сначала красная, потом зелёная.

- [x] 1. В `detekt-project.yml` между разделами `ktlint` и `standards` добавить:

```yaml
comments:
  UndocumentedPublicClass: # KDOC-1; excludes пуст: маска `**/test/**` стандарта исключила бы пакеты модулей strata-*-test
    active: true
    includes: &documentedModules # KDOC-1; модуль добавляется, когда его публичный API описан целиком
      - '**/strata-core-test/src/*Main/**'
    excludes: []
    searchInProtectedClass: true
    ignoreDefaultCompanionObject: true
  UndocumentedPublicFunction: # KDOC-1
    active: true
    includes: *documentedModules
    excludes: []
    searchProtectedFunction: true
  UndocumentedPublicProperty: # KDOC-1
    active: true
    includes: *documentedModules
    excludes: []
    searchProtectedProperty: true
  OutdatedDocumentation: # KDOC-2, KDOC-3
    active: true
    includes: *documentedModules
```

- [x] 2. Запустить `./gradlew :strata-core-test:detektMainDesktop` — падает: `The function setState is missing documentation. [UndocumentedPublicFunction]`
- [x] 3. Применить KDoc (формат блоков: KDoc и строка кода, перед которой он стоит; прежний KDoc заменяется, остальное не меняется). В `FakeFeatureHandle.kt` перед KDoc свойства `wishes` добавить пустую строку, иначе упадёт `SpacingBetweenDeclarationsWithComments`:

`strata-core-test/src/commonMain/kotlin/io/github/nakulov/strata/core/test/FakeFeatureHandle.kt`
```kotlin
/**
 * Тестовый двойник [FeatureHandle]: записывает принятые Wish и отдаёт состояние, которое задал тест.
 *
 * ### Когда
 * Код под тестом получает чужую фичу как [FeatureHandle] и только читает её состояние или отправляет ей Wish.
 *
 * ### Как работает
 * Очереди и корутин нет: Wish попадает в [wishes] сразу при `accept`. Состояние само не меняется, его меняет
 * [setState].
 *
 * ### Пример
 * ```
 * val filter = FakeFeatureHandle<FilterAction, FilterState>(initial = FilterState())
 * val viewModel = SearchViewModel(filter)
 *
 * viewModel.resetFilter()
 *
 * filter.wishes shouldBe listOf(FilterAction.Reset)
 * ```
 *
 * @param ACTION тип действий фичи
 * @param STATE тип состояния фичи
 * @param initial состояние до первого [setState]
 */
@OptIn(StrataTestApi::class)

    /**
     * Принятые Wish по порядку. Каждое чтение возвращает новый список, прежний не меняется.
     */
    public val wishes: List<ACTION>

    /**
     * Задаёт состояние, которое видит код под тестом.
     *
     * @param state новое значение [FeatureHandle.state]
     */
    public fun setState(state: STATE) {
```

`strata-core-test/src/commonMain/kotlin/io/github/nakulov/strata/core/test/FeatureTest.kt`
```kotlin
/**
 * Запускает фичу в тесте, записывает её News и выполняет сценарий.
 *
 * ### Как работает
 * Фича работает в дочернем scope теста, после сценария он отменяется. `advanceUntilIdle` выполняет и задачи фичи,
 * и задержки её обработчиков. Исключение фичи роняет тест.
 *
 * ### Пример
 * ```
 * runTest {
 *     feature.test(this) { news ->
 *         accept(SearchAction.Query(text = "kotlin"))
 *         advanceUntilIdle()
 *         news shouldBe listOf(SearchNews.Found)
 *     }
 * }
 * ```
 *
 * @param ACTION тип действий фичи
 * @param STATE тип состояния фичи
 * @param EFFECT тип Effect фичи
 * @param NEWS тип News фичи
 * @param scope scope из `runTest`
 * @param scenarioConsumer шаги теста; получатель — сама фича, параметр — News, записанные к моменту чтения
 * @throws IllegalStateException если фича уже запущена
 */
@OptIn(ExperimentalCoroutinesApi::class)
```

- [x] 4. Запустить `./gradlew :strata-core-test:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит «KDoc strata-core-test описан по правилу, его наличие проверяет detekt»

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: удалённый KDoc у `FakeFeatureHandle.setState` роняет `detektMainDesktop` (вернуть после проверки)
- [x] Крайние случаи обработаны: модули вне списка `includes` не проверяются
- [x] Документация: `docs/project/README.md` — строка о `kdoc.md` есть

## PR 2: `strata-core` описан по правилу
**Объём:** 17 файлов `strata-core/src/commonMain` — KDoc; `detekt-project.yml` — модуль в списке; ≈ 18 файлов

### Задача 3: фича и её приём действий
- Изменить: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/` — `Feature.kt`, `FeatureHandle.kt`, `Reducer.kt`, `StrataTestApi.kt`, `action/Action.kt`, `action/Internal.kt`, `action/Wish.kt` — KDoc

Тест: не применим — меняются только KDoc.

- [x] 1. Применить KDoc (формат блоков: KDoc и строка кода, перед которой он стоит; прежний KDoc заменяется, остальное не меняется):

`strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/Feature.kt`
```kotlin
/**
 * Базовый класс фичи: хранит состояние, принимает действия и отдаёт News.
 *
 * ### Когда
 * Нужна часть логики со своим состоянием: поиск, корзина, вход. Наследник только передаёт части в конструктор.
 *
 * ### Как работает
 * Действия принимаются с любого потока и выполняются по порядку, без потерь. [Actor] запускает обработчик действия,
 * обработчик отдаёт поток Effect. Каждый Effect проходит [PreProcessor], затем [Reducer], затем [PostProcessor].
 *
 * Фича работает в scope, который передан в [start]. Отмена scope завершает фичу. Действия после отмены не
 * выполняются, о каждом пишется предупреждение в лог.
 *
 * Исключение в [Reducer] или процессоре не перехватывается и роняет приложение.
 *
 * ### Пример
 * ```
 * class SearchFeature(
 *     actor: SearchActor,
 * ) : Feature<SearchAction, SearchState, SearchEffect, SearchNews>(
 *     initialState = SearchState(),
 *     actor = actor,
 *     reducer = SearchReducer,
 *     postProcessor = SearchPostProcessor,
 * )
 * ```
 *
 * @param ACTION тип действий, `sealed interface` от [Action]
 * @param STATE тип состояния
 * @param EFFECT тип Effect: что произошло при обработке действия
 * @param NEWS тип News: одноразовые сообщения наружу
 * @param initialState состояние до первого Effect и до [restoreState]
 * @param actor обработчики действий
 * @param reducer вычисляет новое состояние по Effect
 * @param preProcessor реакции на Effect по состоянию до [reducer]; `null` — реакций нет
 * @param postProcessor реакции на Effect по состоянию после [reducer]; `null` — реакций нет
 * @param saver что сохранить на случай убийства процесса; `null` — состояние не сохраняется
 */
// abstract — чтобы у каждой фичи был свой именованный тип: DI, конструктор ViewModel, debug-сообщения.

    /**
     * News фичи для одного получателя. News, отправленные до подписки, ждут в очереди. Два получателя разделят News
     * между собой: каждую получит только один.
     */
    public val news: Flow<NEWS>

    /**
     * Запускает фичу. Действия, принятые до запуска, ждут в очереди и выполняются после него.
     *
     * @param scope где работают фича и её обработчики; его отмена завершает фичу
     * @param logger куда фича пишет предупреждения; по умолчанию — лог платформы: `Log.w` с тегом `Strata` на Android,
     * `System.err` на десктопе
     * @throws IllegalStateException если фича уже запущена
     */
    public fun start(scope: CoroutineScope, logger: StrataCoreLogger = createPlatformLogger()) {

    /**
     * Кодирует текущее состояние для хранилища.
     *
     * @param R формат хранилища
     * @param encoder переводит сохраняемую модель в формат хранилища
     * @return закодированная модель; `null` — у фичи нет [Saver]
     */
    public fun <R : Any> saveState(encoder: StateEncoder<R>): R? {

    /**
     * Восстанавливает состояние из хранилища. Вызывается до [start]. Состояние не меняется, если сохранённого нет или
     * у фичи нет [Saver].
     *
     * @param decoder читает сохранённую модель из хранилища
     * @throws IllegalStateException если фича уже запущена
     */
    public fun restoreState(decoder: StateDecoder) {
```

`strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/FeatureHandle.kt`
```kotlin
/**
 * Доступ к фиче без права управлять ею: можно читать [state] и отправлять Wish через [accept], нельзя запустить,
 * сохранить или прочитать News.
 *
 * ### Когда
 * Фичей владеет один объект, а пользуются ею и другие. Владелец передаёт им [FeatureHandle] вместо [Feature].
 *
 * ### Как работает
 * [Feature] наследует этот класс, поэтому владелец передаёт саму фичу. Наследовать его в обход [Feature] разрешено
 * только тестовым двойникам, см. [StrataTestApi].
 *
 * @param ACTION тип действий фичи
 * @param STATE тип состояния фичи
 */
@SubclassOptInRequired(StrataTestApi::class)

    /**
     * Текущее состояние фичи. Меняется после каждого Effect, который прошёл [Reducer].
     */
    public abstract val state: StateFlow<STATE>

    /**
     * Принимает проверенное действие. Реализуют [Feature] и тестовые двойники.
     *
     * @param action действие ровно с одним маркером: [Wish] или [io.github.nakulov.strata.core.action.Internal]
     */
    protected abstract fun receive(action: ACTION)

/**
 * Отправляет фиче действие снаружи. Действие ставится в очередь, вызов не ждёт его выполнения.
 *
 * [io.github.nakulov.strata.core.action.Internal] так не отправить: код не скомпилируется.
 *
 * @param W тип действия: одновременно [Wish] и действие этой фичи
 * @param wish действие
 * @throws IllegalArgumentException если действие помечено и [Wish], и [io.github.nakulov.strata.core.action.Internal]
 */
public fun <W : Wish> FeatureHandle<W, *>.accept(wish: W) {
```

`strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/Reducer.kt`
```kotlin
/**
 * Вычисляет состояние фичи: единственное место, где оно меняется.
 *
 * ### Как работает
 * Функция чистая: результат зависит только от параметров, побочных эффектов нет. Исключение не перехватывается и
 * роняет приложение.
 *
 * ### Пример
 * ```
 * object SearchReducer : Reducer<SearchState, SearchEffect> {
 *
 *     override fun reduce(state: SearchState, effect: SearchEffect): SearchState {
 *         return when (effect) {
 *             is SearchEffect.Found -> state.copy(results = effect.results)
 *             is SearchEffect.Failed -> state.copy(hasError = true)
 *         }
 *     }
 * }
 * ```
 *
 * @param STATE тип состояния фичи
 * @param EFFECT тип Effect фичи
 */
public fun interface Reducer<STATE, in EFFECT : Any> {

    /**
     * Вычисляет новое состояние по Effect.
     *
     * @param state состояние до Effect
     * @param effect что произошло
     * @return новое состояние; то же самое, если Effect его не меняет
     */
    public fun reduce(state: STATE, effect: EFFECT): STATE
```

`strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/StrataTestApi.kt`
```kotlin
/**
 * Разрешает наследовать [FeatureHandle] в обход [Feature]. Нужна только тестовым двойникам: у такого наследника
 * действия не попадают в очередь фичи и не обрабатываются.
 */
@RequiresOptIn(
```

`strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/action/Action.kt`
```kotlin
/**
 * Действие фичи: то, что она умеет выполнять.
 *
 * ### Как работает
 * Действия фичи — один `sealed interface` от [Action]. Каждое действие помечено ровно одним маркером. [Wish]
 * приходит снаружи, [Internal] фича отправляет себе сама.
 *
 * ### Пример
 * ```
 * sealed interface SearchAction : Action {
 *
 *     data class Query(
 *         val text: String,
 *     ) : SearchAction, Wish
 *
 *     data object Retry : SearchAction, Internal
 * }
 * ```
 */
public interface Action
```

`strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/action/Internal.kt`
```kotlin
/**
 * Маркер действия, которое фича отправляет себе сама: процессор возвращает его в
 * [io.github.nakulov.strata.core.processor.Reaction.Next]. Отправить его снаружи через `accept` нельзя, код не
 * скомпилируется.
 */
public interface Internal : Action
```

`strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/action/Wish.kt`
```kotlin
/**
 * Маркер действия, которое приходит в фичу снаружи через `accept`: нажатие, открытие экрана, просьба другой фичи.
 */
public interface Wish : Action
```

- [x] 2. Запустить `./gradlew :strata-core:check` — `BUILD SUCCESSFUL`
- [x] 3. Коммит «KDoc фичи и её действий описан по правилу»

### Задача 4: обработка действий
- Изменить: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/actor/` — `Actor.kt`, `Handler.kt`, `Strategy.kt` — KDoc

Тест: не применим — меняются только KDoc.

- [x] 1. Применить KDoc (формат блоков: KDoc и строка кода, перед которой он стоит; прежний KDoc заменяется, остальное не меняется):

`strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/actor/Actor.kt`
```kotlin
/**
 * Базовый класс обработки действий: по действию запускает его обработчик, обработчик отдаёт поток Effect.
 *
 * ### Когда
 * У каждой фичи свой Actor. Здесь живёт всё, что не чистая функция: запросы, таймеры, чтение базы.
 *
 * ### Как работает
 * Обработчики регистрируются в `init` наследника: лямбдой через [on] или классом через [handle]. Обработчик выбирается
 * по точному классу действия. Действие без обработчика — ошибка [IllegalStateException], она роняет приложение.
 *
 * Обработчики работают в scope фичи и не переключают поток. Поток для запросов выбирает сам обработчик, например через
 * `flowOn`.
 *
 * ### Пример
 * ```
 * class SearchActor(
 *     private val repository: SearchRepository,
 * ) : Actor<SearchAction, SearchState, SearchEffect>() {
 *
 *     init {
 *         on<SearchAction.Query>(Strategy.Latest, { error -> SearchEffect.Failed(error) }) { query, _ ->
 *             repository.search(query.text)
 *                 .map { results -> SearchEffect.Found(results) }
 *         }
 *         handle(RetryHandler(repository))
 *     }
 * }
 * ```
 *
 * @param ACTION тип действий фичи
 * @param STATE тип состояния фичи
 * @param EFFECT тип Effect фичи
 */
// abstract — чтобы у каждого Actor был свой именованный тип: DI и debug-сообщения различают Actor фич.

    /**
     * Регистрирует обработчик действия [A] лямбдой.
     *
     * ### Когда
     * Обработка умещается в несколько строк. Для большой логики есть [handle] с классом [Handler].
     *
     * ### Пример
     * ```
     * on<SearchAction.Query>(
     *     strategy = Strategy.Latest,
     *     errorFunction = { error -> SearchEffect.Failed(error) },
     * ) { query, _ ->
     *     repository.search(query.text)
     *         .map { results -> SearchEffect.Found(results) }
     * }
     * ```
     *
     * @param A точный класс действия; его наследники сюда не попадают
     * @param strategy что делать с новым действием, пока выполняется предыдущее
     * @param errorFunction переводит ошибку обработчика в Effect; `null` — ошибка не ожидалась, приложение падает.
     * Отмена корутины сюда не попадает
     * @param handleFunction по действию и состоянию возвращает поток Effect; состояние — на момент, когда фича взяла
     * действие из очереди
     * @throws IllegalArgumentException если обработчик для [A] уже есть
     */
    protected inline fun <reified A : ACTION> on(

    /**
     * Регистрирует обработчик действия [A] классом.
     *
     * @param A точный класс действия; его наследники сюда не попадают
     * @param handler обработчик со своей стратегией и обработкой ошибок
     * @throws IllegalArgumentException если обработчик для [A] уже есть
     */
    protected inline fun <reified A : ACTION> handle(handler: Handler<A, STATE, EFFECT>) {
```

`strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/actor/Handler.kt`
```kotlin
/**
 * Обработчик одного действия отдельным классом.
 *
 * ### Когда
 * Логика большая, у неё свои зависимости или её удобно проверять отдельно от [Actor]. Короткую логику проще
 * зарегистрировать лямбдой `on`.
 *
 * ### Как работает
 * [Actor] вызывает [handle] и отправляет фиче каждый Effect потока. Исключение из [handle] или из потока попадает в
 * [onError]. Отмена корутины ошибкой не считается.
 *
 * ### Пример
 * ```
 * class QueryHandler(
 *     private val repository: SearchRepository,
 * ) : Handler<SearchAction.Query, SearchState, SearchEffect>(Strategy.Latest) {
 *
 *     override fun handle(action: SearchAction.Query, state: SearchState): Flow<SearchEffect> {
 *         return repository.search(action.text)
 *             .map { results -> SearchEffect.Found(results) }
 *     }
 *
 *     override fun onError(action: SearchAction.Query, error: Throwable): SearchEffect = SearchEffect.Failed(error)
 * }
 * ```
 *
 * @param A тип действия
 * @param STATE тип состояния фичи
 * @param EFFECT тип Effect фичи
 * @property strategy что делать с новым действием, пока выполняется предыдущее
 */
public abstract class Handler<A : Action, in STATE, out EFFECT : Any>(

    /**
     * Обрабатывает действие.
     *
     * @param action действие
     * @param state состояние на момент, когда фича взяла действие из очереди; дальнейшие изменения сюда не приходят
     * @return поток Effect; пустой — действие ничего не меняет
     */
    public abstract fun handle(action: A, state: STATE): Flow<EFFECT>

    /**
     * Переводит ошибку обработки в Effect. Effect, отправленные до ошибки, остаются в силе.
     *
     * @param action действие, на котором произошла ошибка
     * @param error исключение из [handle] или из его потока; таймаут `withTimeout` — тоже ошибка
     * @return Effect об ошибке; `null` — ошибка не ожидалась, исключение пробрасывается и роняет приложение
     */
    public abstract fun onError(action: A, error: Throwable): EFFECT?
```

`strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/actor/Strategy.kt`
```kotlin
/**
 * Что делает обработчик с новым действием своего типа, пока выполняется предыдущее. Действия других типов друг на
 * друга не влияют.
 */
public enum class Strategy {

    /**
     * Отменить предыдущее и начать новое. Подходит поиску: нужен ответ только на последний запрос.
     */
    Latest,

    /**
     * Выполнять по очереди: следующее начинается после завершения предыдущего. Обработчик получает состояние на момент
     * приёма действия, а не на момент начала работы: изменения от предыдущих действий в него не попадают.
     */
    Sequential,

    /**
     * Выполнять одновременно. Порядок Effect разных действий не определён.
     */
    Merge,
```

- [x] 2. Запустить `./gradlew :strata-core:check` — `BUILD SUCCESSFUL`
- [x] 3. Коммит «KDoc обработчиков действий описан по правилу»

### Задача 5: реакции, сохранение и лог; проверка модуля
- Изменить: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/` — `processor/PreProcessor.kt`, `processor/PostProcessor.kt`, `processor/Reaction.kt`, `saving/Saver.kt`, `saving/StateDecoder.kt`, `saving/StateEncoder.kt`, `log/StrataCoreLogger.kt` — KDoc
- Изменить: `detekt-project.yml` — `strata-core` в списке `documentedModules`

Тест — проверка detekt для всего модуля.

- [x] 1. Применить KDoc (формат блоков: KDoc и строка кода, перед которой он стоит; прежний KDoc заменяется, остальное не меняется):

`strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/processor/PreProcessor.kt`
```kotlin
/**
 * Реагирует на Effect до того, как [io.github.nakulov.strata.core.Reducer] изменил состояние.
 *
 * ### Когда
 * Реакция зависит от прежнего состояния: например, News нужна, только если список был пуст. По новому состоянию
 * реагирует [PostProcessor].
 *
 * ### Как работает
 * Функция чистая. Исключение не перехватывается и роняет приложение.
 *
 * ### Пример
 * ```
 * object SearchPreProcessor : PreProcessor<SearchState, SearchEffect, SearchAction, SearchNews> {
 *
 *     override fun process(stateBefore: SearchState, effect: SearchEffect): List<Reaction<SearchAction, SearchNews>> {
 *         val isFirstFound = effect is SearchEffect.Found && !stateBefore.hasResults
 *         return if (isFirstFound) listOf(Reaction.Out(news = SearchNews.FirstFound)) else emptyList()
 *     }
 * }
 * ```
 *
 * @param STATE тип состояния фичи
 * @param EFFECT тип Effect фичи
 * @param ACTION тип действий фичи
 * @param NEWS тип News фичи
 */
public fun interface PreProcessor<in STATE, in EFFECT : Any, out ACTION : Action, out NEWS : Any> {

    /**
     * Возвращает реакции на Effect.
     *
     * @param stateBefore состояние до изменения
     * @param effect что произошло
     * @return реакции по порядку отправки; пустой список — реакции нет
     */
    public fun process(stateBefore: STATE, effect: EFFECT): List<Reaction<ACTION, NEWS>>
```

`strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/processor/PostProcessor.kt`
```kotlin
/**
 * Реагирует на Effect после того, как [io.github.nakulov.strata.core.Reducer] изменил состояние.
 *
 * ### Когда
 * После Effect нужно сообщить что-то наружу или продолжить работу другим действием. Если реакция зависит от прежнего
 * состояния, подходит [PreProcessor].
 *
 * ### Как работает
 * Функция чистая. Исключение не перехватывается и роняет приложение.
 *
 * ### Пример
 * ```
 * object SearchPostProcessor : PostProcessor<SearchState, SearchEffect, SearchAction, SearchNews> {
 *
 *     override fun process(stateAfter: SearchState, effect: SearchEffect): List<Reaction<SearchAction, SearchNews>> {
 *         return when (effect) {
 *             is SearchEffect.Found -> emptyList()
 *             is SearchEffect.Failed -> listOf(Reaction.Out(news = SearchNews.ShowError))
 *         }
 *     }
 * }
 * ```
 *
 * @param STATE тип состояния фичи
 * @param EFFECT тип Effect фичи
 * @param ACTION тип действий фичи
 * @param NEWS тип News фичи
 */
public fun interface PostProcessor<in STATE, in EFFECT : Any, out ACTION : Action, out NEWS : Any> {

    /**
     * Возвращает реакции на Effect.
     *
     * @param stateAfter состояние после изменения
     * @param effect что произошло
     * @return реакции по порядку отправки; пустой список — реакции нет
     */
    public fun process(stateAfter: STATE, effect: EFFECT): List<Reaction<ACTION, NEWS>>
```

`strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/processor/Reaction.kt`
```kotlin
/**
 * Реакция процессора на Effect: сообщение наружу [Out] или следующее действие фичи [Next].
 *
 * @param ACTION тип действий фичи
 * @param NEWS тип News фичи
 */
public sealed interface Reaction<out ACTION : Action, out NEWS : Any> {

    /**
     * Отправляет News наружу: владелец фичи получает её из `Feature.news`.
     *
     * @param NEWS тип News фичи
     * @property news сообщение
     */
    public data class Out<out NEWS : Any>(

    /**
     * Отправляет фиче следующее действие. Оно встаёт в конец очереди, после уже принятых.
     *
     * [io.github.nakulov.strata.core.action.Wish] здесь не компилируется: его отправляют только снаружи.
     *
     * @param ACTION тип действия
     * @property action действие
     * @throws IllegalArgumentException если действие помечено и [Internal], и
     * [io.github.nakulov.strata.core.action.Wish]
     */
    public data class Next<out ACTION : Internal>(
```

`strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/saving/Saver.kt`
```kotlin
/**
 * Описывает, что фича сохраняет на случай убийства процесса.
 *
 * ### Когда
 * Часть состояния нельзя получить заново: введённый текст, выбранный фильтр. Загруженные данные обычно не сохраняют.
 *
 * ### Как работает
 * [save] выбирает из состояния нужное, [restore] собирает состояние обратно. Где хранить модель, решает владелец фичи.
 *
 * ### Пример
 * ```
 * object SearchSaver : Saver<SearchState, SearchSaved>(serializer<SearchSaved>()) {
 *
 *     override fun save(state: SearchState): SearchSaved = SearchSaved(query = state.query)
 *
 *     override fun restore(initial: SearchState, saved: SearchSaved): SearchState {
 *         return initial.copy(query = saved.query)
 *     }
 * }
 * ```
 *
 * @param STATE тип состояния фичи
 * @param SAVED сохраняемая модель, класс с `@Serializable`
 * @property serializer сериализатор модели
 */
public abstract class Saver<STATE, SAVED : Any>(

    /**
     * Выбирает из состояния то, что нужно сохранить.
     *
     * @param state текущее состояние
     * @return модель для хранилища
     */
    public abstract fun save(state: STATE): SAVED

    /**
     * Собирает состояние после убийства процесса. Не вызывается, если сохранённой модели нет.
     *
     * @param initial начальное состояние фичи
     * @param saved модель, которую вернул [save]
     * @return состояние, с которым фича запустится
     */
    public abstract fun restore(initial: STATE, saved: SAVED): STATE
```

`strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/saving/StateDecoder.kt`
```kotlin
/**
 * Читает сохранённую модель фичи из хранилища.
 *
 * ### Когда
 * Нужно своё хранилище. На экране его уже даёт `strata-screen`.
 */
public interface StateDecoder {

    /**
     * Читает сохранённую модель.
     *
     * @param T тип модели
     * @param deserializer сериализатор модели из [Saver]
     * @return модель; `null` — сохранённого нет, фича останется с начальным состоянием
     */
    public fun <T : Any> decode(deserializer: DeserializationStrategy<T>): T?
```

`strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/saving/StateEncoder.kt`
```kotlin
/**
 * Переводит сохраняемую модель фичи в формат хранилища.
 *
 * ### Когда
 * Нужно своё хранилище. На экране его уже даёт `strata-screen`.
 *
 * @param R формат хранилища
 */
public interface StateEncoder<out R : Any> {

    /**
     * Кодирует модель.
     *
     * @param T тип модели
     * @param serializer сериализатор модели из [Saver]
     * @param value модель
     * @return модель в формате хранилища
     */
    public fun <T> encode(serializer: SerializationStrategy<T>, value: T): R
```

`strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/log/StrataCoreLogger.kt`
```kotlin
/**
 * Принимает предупреждения фичи: о том, что не роняет приложение, но похоже на ошибку в его коде. Пример —
 * действие, отправленное после отмены scope фичи. Передаётся в `Feature.start`.
 */
public fun interface StrataCoreLogger {

    /**
     * Принимает одно предупреждение. Вызывается с того потока, где оно возникло.
     *
     * @param message готовый текст для разработчика
     */
    public fun warn(message: String)
```

- [x] 2. В `detekt-project.yml` добавить модуль в список `documentedModules` после `strata-core-test`:

```yaml
      - '**/strata-core/src/*Main/**'
```

- [x] 3. Запустить `./gradlew :strata-core:check` — `BUILD SUCCESSFUL`
- [x] 4. Коммит «KDoc strata-core описан по правилу, его наличие проверяет detekt»

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `strata-core` в списке `documentedModules`, находок правил `comments` нет
- [x] Крайние случаи обработаны: у каждого `null`, значения по умолчанию и исключения публичного API модуля есть описание

## PR 3: маршруты, команды и держатель навигации описаны по правилу
**Объём:** 19 файлов `strata-navigation/src/commonMain` — KDoc; `detekt-project.yml` — готовые пакеты в списке; ≈ 20 файлов

### Задача 6: маршруты и контракты
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/` — `NavigationResult.kt`, `ResultRoute.kt`, `Route.kt`, `StrataNavigationTestApi.kt`, `contract/ScreenContract.kt`, `contract/ResultScreenContract.kt` — KDoc

Тест: не применим — меняются только KDoc.

- [x] 1. Применить KDoc (формат блоков: KDoc и строка кода, перед которой он стоит; прежний KDoc заменяется, остальное не меняется):

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/NavigationResult.kt`
```kotlin
/**
 * Результат, который экран отдаёт при закрытии командой `Pop(result = …)`.
 *
 * ### Как работает
 * Результат получает экран под закрытым. Если закрытый был открыт командой `OnTop`, результат получает тот, кто его
 * открыл. Класс результата помечен `@Serializable`: незабранный результат переживает убийство процесса. Тип
 * результата объявляет маршрут экрана, см. [ResultRoute].
 */
public interface NavigationResult
```

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/ResultRoute.kt`
```kotlin
/**
 * Маршрут экрана, который возвращает результат.
 *
 * ### Пример
 * ```
 * @Serializable
 * @SerialName("filter")
 * data object FilterRoute : ResultRoute<FilterResult>
 *
 * screen<FilterRoute, FilterResult> { _ -> FilterScreen() }
 * ```
 *
 * @param O тип результата; если результатов несколько — их общий `sealed`-родитель
 */
public interface ResultRoute<out O : NavigationResult> : Route
```

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/Route.kt`
```kotlin
/**
 * Маршрут экрана: какой экран открыть и с какими аргументами.
 *
 * ### Как работает
 * Аргументы экрана — поля маршрута. Класс помечен `@Serializable`, потому что стек экранов сохраняется на случай
 * убийства процесса. Поэтому в полях держат id, а не сами данные. Равенство маршрутов (`equals`) решает, открыт ли уже
 * такой экран.
 *
 * ### Пример
 * ```
 * @Serializable
 * @SerialName("found_item")
 * data class FoundItemRoute(
 *     @SerialName("id")
 *     val id: Long,
 * ) : Route
 * ```
 */
public interface Route
```

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/StrataNavigationTestApi.kt`
```kotlin
/**
 * Разрешает создать держатель навигации без Activity и окна. Нужна только тестам: такой держатель не переживает ни
 * поворот, ни убийство процесса.
 */
@RequiresOptIn(
```

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/contract/ScreenContract.kt`
```kotlin
/**
 * Открывает экран другого модуля, не показывая вызывающему его маршрут.
 *
 * ### Когда
 * Модули экранов не зависят друг от друга. Контракт и его вход лежат в отдельном api-модуле, а маршрут и реализация
 * контракта — в модуле экрана.
 *
 * ### Пример
 * ```
 * // api-модуль фильтра
 * fun interface FilterContract : ScreenContract<FilterInput>
 *
 * // модуль фильтра: FilterRoute — internal
 * fun createFilterContract(): FilterContract = FilterContract { input -> FilterRoute(input.category) }
 *
 * // модуль поиска получает контракт параметром
 * navigator.execute(NavigationCommand.Push(route = filter.createRoute(FilterInput(category))))
 * ```
 *
 * @param I вход экрана; экран без входа — `Unit`
 */
public fun interface ScreenContract<I> {

    /**
     * Создаёт маршрут экрана.
     *
     * @param input с чем открыть экран
     * @return маршрут для команды навигации
     */
    public fun createRoute(input: I): Route

/**
 * Создаёт маршрут экрана без входа: `history.createRoute()`.
 *
 * @return маршрут для команды навигации
 */
public fun ScreenContract<Unit>.createRoute(): Route {
```

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/contract/ResultScreenContract.kt`
```kotlin
/**
 * Открывает экран другого модуля, который возвращает результат.
 *
 * ### Как работает
 * Маршрут из контракта объявляет тип результата. Маршрут с другим результатом не компилируется.
 *
 * ### Пример
 * ```
 * fun interface FilterContract : ResultScreenContract<FilterInput, FilterResult>
 * ```
 *
 * @param I вход экрана; экран без входа — `Unit`
 * @param O тип результата
 */
public fun interface ResultScreenContract<I, O : NavigationResult> : ScreenContract<I> {
```

- [x] 2. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 3. Коммит «KDoc маршрутов и контрактов навигации описан по правилу»

### Задача 7: команды
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/command/` — `CommandResult.kt`, `IfExists.kt`, `NavigationCommand.kt`, `TargetStack.kt` — KDoc

Тест: не применим — меняются только KDoc.

- [x] 1. Применить KDoc (формат блоков: KDoc и строка кода, перед которой он стоит; прежний KDoc заменяется, остальное не меняется):

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/command/CommandResult.kt`
```kotlin
/**
 * Выполнена ли команда навигации.
 */
public enum class CommandResult {

    /**
     * Команда выполнена.
     */
    Executed,

    /**
     * Команда отклонена, стек не изменился. Причина пишется в лог навигации. Обычные причины: в стеке один экран,
     * экрана для `PopTo` нет, экран-источник уже закрыт или перекрыт другим.
     */
    NotExecuted,
```

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/command/IfExists.kt`
```kotlin
/**
 * Что делает [NavigationCommand.Push], если равный маршрут уже есть в стеке. Маршруты сравниваются через `equals`, из
 * нескольких равных берётся ближайший к вершине.
 */
public enum class IfExists {

    /**
     * Открыть ещё один такой же экран со своей ViewModel.
     */
    Add,

    /**
     * Вернуться к открытому экрану, закрыв всё над ним.
     */
    PopTo,

    /**
     * Перенести открытый экран на вершину вместе с его ViewModel. Экраны, которые были над ним, остаются.
     */
    MoveToTop,
```

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/command/NavigationCommand.kt`
```kotlin
/**
 * Команда навигации: описывает, как изменить стек экранов.
 *
 * ### Когда
 * Экран отправляет команду через `Navigator.execute`, приложение — через `NavigationHolder.execute`.
 *
 * ### Как работает
 * Команда экрана применяется к стеку, в котором он лежит. [OnParent], [OnChild] и [OnRoot] направляют её в другой стек.
 * Обычная команда принимается, только пока экран на вершине своего стека. [OnSelf] и [OnTop] принимаются и от экрана
 * под другими экранами.
 *
 * ### Пример
 * ```
 * navigator.execute(NavigationCommand.Push(route = FoundItemRoute(id = 7)))
 * navigator.execute(NavigationCommand.Pop(result = FilterResult(category)))
 * ```
 */
public sealed interface NavigationCommand {

    /**
     * Команда, которой нужен только стек, а не экран-источник. Только такие команды принимают обёртки, например
     * [OnRoot], и `NavigationHolder.execute`.
     */
    public sealed interface StackCommand : NavigationCommand

    /**
     * Открывает экран поверх текущего.
     *
     * @property route маршрут экрана
     * @property ifExists что делать, если равный маршрут уже в стеке; по умолчанию открывается ещё один экран
     */
    public data class Push(

    /**
     * Закрывает верхний экран. Не выполняется, если он в стеке один.
     *
     * Результат, который маршрут экрана не объявил, — ошибка [IllegalStateException].
     *
     * @property result результат для экрана под закрытым или для открывшего через [OnTop]; `null` — результата нет
     */
    public data class Pop(

    /**
     * Заменяет верхний экран новым. У нового своя ViewModel.
     *
     * @property route маршрут нового экрана
     */
    public data class Replace(

    /**
     * Возвращается к экрану нужного класса, закрывая всё над ним. Если таких экранов несколько, берётся ближайший к
     * вершине. Не выполняется, если такого экрана нет или закрылся бы весь стек.
     *
     * @property routeClass класс маршрута, к которому вернуться
     * @property isInclusive `true` — закрыть и сам найденный экран; по умолчанию он остаётся
     * @property result результат для экрана, который станет верхним; `null` — результата нет. Если закрывать нечего,
     * результат не доставляется, в лог пишется предупреждение
     */
    public data class PopTo(

    /**
     * Заменяет весь стек новыми экранами. Пустой список — ошибка [IllegalArgumentException] при выполнении.
     *
     * @property routes маршруты снизу вверх, хотя бы один
     */
    public data class NewStack(

    /**
     * Выполняет несколько команд как одну. Если один шаг отклонён, стек не меняется совсем.
     *
     * ### Как работает
     * Все шаги применяются к одному и тому же стеку, даже если один из них закрыл экран-источник.
     *
     * @property commands команды по порядку
     */
    public data class Sequence(

    /**
     * Применяет команду уровнем выше: к стеку, где лежит контейнер этого стека. В корневом стеке — ошибка
     * [IllegalStateException].
     *
     * @property command команда для стека уровнем выше
     */
    public data class OnParent(

    /**
     * Применяет команду к корневому стеку. Так открывают экран на всё окно поверх вкладок.
     *
     * @property command команда для корневого стека
     */
    public data class OnRoot(

    /**
     * Применяет команду к активной вкладке контейнера, который лежит на вершине стека. Если на вершине не контейнер —
     * ошибка [IllegalStateException].
     *
     * ### Пример
     * ```
     * NavigationCommand.Sequence(
     *     commands = listOf(
     *         NavigationCommand.SelectTab(tab = SearchRoute),
     *         NavigationCommand.OnChild(NavigationCommand.Push(route = FoundItemRoute(id = 7))),
     *     ),
     * )
     * ```
     *
     * @property command команда для стека активной вкладки
     */
    public data class OnChild(

    /**
     * Показывает вкладку контейнера, который лежит на вершине стека. Если вкладка уже показана, закрывает в ней всё до
     * первого экрана.
     *
     * На вершине не контейнер — ошибка [IllegalStateException]. Вкладки нет в контейнере — ошибка
     * [IllegalArgumentException].
     *
     * @property tab маршрут вкладки из списка, с которым контейнер зарегистрирован
     */
    public data class SelectTab(

    /**
     * Закрывает всё над экраном-источником и выполняет команду в его стеке.
     *
     * ### Когда
     * Список и открытый элемент стоят рядом, и нажатие в списке меняет элемент.
     *
     * ### Как работает
     * Внутри сразу [Push] с [IfExists.PopTo] или [IfExists.MoveToTop] — уже открытый равный экран остаётся со своей
     * ViewModel. Не выполняется, если источник уже закрыт, его стек закрыт экраном другого стека или отклонена
     * [command].
     *
     * ### Пример
     * ```
     * NavigationCommand.OnSelf(
     *     command = NavigationCommand.Push(route = FoundItemRoute(id = 8), ifExists = IfExists.PopTo),
     * )
     * ```
     *
     * @property command команда, которая выполнится в стеке источника
     */
    public data class OnSelf(

    /**
     * Открывает экран поверх всего, ничего не закрывая над экраном-источником.
     *
     * ### Когда
     * Список и открытый элемент стоят рядом, и список открывает фильтр, не закрывая элемент.
     *
     * ### Как работает
     * Результат открытого экрана получает источник, в каком бы стеке он ни лежал. Если источник к тому времени закрыт,
     * результат не доставляется, в лог пишется предупреждение. [IfExists] ищет равный экран только над источником.
     *
     * Не выполняется, если источник уже закрыт, его стек закрыт экраном другого стека или источник уже открыл так
     * другой экран и тот ещё не закрыт.
     *
     * ### Пример
     * ```
     * NavigationCommand.OnTop(push = NavigationCommand.Push(route = FilterRoute))
     * ```
     *
     * @property push какой экран открыть
     * @property stack в каком стеке открыть; по умолчанию — в стеке источника
     */
    public data class OnTop(
```

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/command/TargetStack.kt`
```kotlin
/**
 * Стек, в котором [NavigationCommand.OnTop] открывает экран. Отсчитывается от экрана-источника.
 */
public sealed interface TargetStack {

    /**
     * Стек, в котором лежит источник.
     */
    public data object Self : TargetStack

    /**
     * Стек уровнем выше: в нём лежит контейнер источника. Если источник в корневом стеке — ошибка
     * [IllegalStateException] при выполнении команды.
     */
    public data object Parent : TargetStack

    /**
     * Корневой стек: экран откроется на всё окно, поверх вкладок.
     */
    public data object Root : TargetStack
```

- [x] 2. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 3. Коммит «KDoc команд навигации описан по правилу»

### Задача 8: дерево и держатель
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/tree/` — `EntryContainer.kt`, `NavigationState.kt`, `StackEntry.kt`, `TabStack.kt` — KDoc
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/holder/` — `DetachedNavigationHolder.kt`, `NavigationHolder.kt`, `NavigationHolderProvider.kt`, `NavigationResultReceiver.kt`, `Navigator.kt` — KDoc
- Изменить: `detekt-project.yml` — пакеты PR 3 в списке `documentedModules`

Тест — проверка detekt для пакетов этого PR.

- [x] 1. Применить KDoc (формат блоков: KDoc и строка кода, перед которой он стоит; прежний KDoc заменяется, остальное не меняется):

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/tree/EntryContainer.kt`
```kotlin
/**
 * Вкладки контейнера: экрана, внутри которого открываются другие экраны. У каждой вкладки свой стек.
 *
 * @property tabs стеки вкладок по порядку; первая вкладка — стартовая
 * @property activeTab маршрут вкладки, которая показана
 */
@Serializable
```

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/tree/NavigationState.kt`
```kotlin
/**
 * Дерево навигации: все открытые экраны окна. У экрана-контейнера внутри есть свои стеки, поэтому это дерево, а не
 * список.
 *
 * ### Когда
 * Дерево читают, чтобы узнать, что открыто: для аналитики или отладки. Меняют его только команды.
 *
 * @property root корневой стек снизу вверх; последняя запись — верхний экран
 * @throws IllegalArgumentException если [root] пуст
 */
@Serializable
```

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/tree/StackEntry.kt`
```kotlin
/**
 * Запись стека: один открытый экран.
 *
 * @property id ключ записи: по нему живут её ViewModel и сохранённое состояние. У двух записей с равным маршрутом id
 * разные
 * @property route маршрут экрана с аргументами
 * @property container вкладки экрана-контейнера; `null` — обычный экран
 * @property result результат закрытого экрана, который этот экран ещё не забрал; `null` — результата нет
 * @property openerId id записи, которая открыла эту командой `OnTop` и получит её результат; `null` — экран открыт
 * обычной командой
 */
@Serializable
```

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/tree/TabStack.kt`
```kotlin
/**
 * Стек одной вкладки контейнера.
 *
 * @property tab маршрут вкладки
 * @property entries записи стека снизу вверх; первая — корневой экран вкладки
 */
@Serializable
```

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/holder/DetachedNavigationHolder.kt`
```kotlin
/**
 * Создаёт держатель навигации без Activity и окна. Только для тестов: команды, «назад» и результаты работают как
 * обычно, но стек нигде не сохраняется.
 *
 * @param screens экраны приложения
 * @param start маршрут первого экрана
 * @param logger куда держатель пишет предупреждения; в тесте — мок
 * @return новый держатель с одним экраном [start]
 */
@StrataNavigationTestApi
```

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/holder/NavigationHolder.kt`
```kotlin
/**
 * Хранит стек экранов Activity или окна и применяет к нему команды.
 *
 * ### Когда
 * Держатель один на Activity или окно. В композиции его создаёт `rememberNavigationHolder`, вне её —
 * [navigationHolder]. Рисует его `StrataNavHost`. Экран с держателем не работает, у него есть свой [Navigator].
 *
 * ### Как работает
 * Держатель переживает поворот, а стек — ещё и убийство процесса. Команды можно отправлять с любого потока.
 *
 * ### Пример
 * ```
 * val holder = navigationHolder(owner = activity, screens = screens, start = SearchRoute)
 * holder.execute(NavigationCommand.Push(route = FoundItemRoute(id = 7)))
 * ```
 */
public class NavigationHolder internal constructor(

    /**
     * Все открытые экраны. Меняется после каждой выполненной команды и когда экран забрал результат.
     */
    public val state: StateFlow<NavigationState>

    /**
     * Выполняет команду приложения в корневом стеке: открыть экран по ссылке или уведомлению, сбросить стек после
     * выхода из аккаунта.
     *
     * @param command команда; [NavigationCommand.OnSelf] и [NavigationCommand.OnTop] не подходят, им нужен
     * экран-источник
     * @return выполнена ли команда
     * @throws IllegalStateException если команде не подходит стек: например, `SelectTab`, когда на вершине не контейнер
     * @throws IllegalArgumentException если `NewStack` пуст или вкладки нет в контейнере
     */
    public fun execute(command: NavigationCommand.StackCommand): CommandResult {

    /**
     * Возвращается на шаг назад: закрывает верхний экран, а с первого экрана вкладки переходит на стартовую вкладку.
     *
     * ### Когда
     * «Назад» решило само приложение. Нажатие клавиши или кнопки мыши сюда не передают: вызов идёт мимо обработчиков
     * поверх экрана, например диалога Compose, и вместо диалога закроется экран. Нажатие отправляют в диспетчер
     * `navigationevent` своим `NavigationEventInput`.
     *
     * @return [CommandResult.NotExecuted], если возвращаться некуда
     */
    public fun back(): CommandResult {
```

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/holder/NavigationHolderProvider.kt`
```kotlin
/**
 * Возвращает держатель навигации Activity или окна. При первом вызове создаёт его, дальше отдаёт тот же.
 *
 * ### Когда
 * Держатель нужен вне композиции: открыть экран по ссылке в `onNewIntent` или по уведомлению. В композиции удобнее
 * `rememberNavigationHolder`.
 *
 * ### Как работает
 * После убийства процесса стек восстанавливается. Если его не удалось прочитать, например маршрута больше нет в
 * [screens], стек начинается со [start], а в лог пишется предупреждение.
 *
 * @param owner Activity или окно; кроме ViewModel он должен хранить и сохранённое состояние (`SavedStateRegistryOwner`)
 * @param screens экраны приложения
 * @param start маршрут первого экрана; не используется, если стек восстановлен
 * @param logger куда держатель пишет предупреждения; по умолчанию — лог платформы: `Log.w` с тегом `Strata` на Android,
 * `System.err` на десктопе
 * @return держатель, общий для всех вызовов с этим [owner]; остальные параметры повторного вызова не действуют
 */
public fun navigationHolder(
```

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/holder/NavigationResultReceiver.kt`
```kotlin
/**
 * Отдаёт экрану результат, который вернул закрытый экран.
 *
 * ### Когда
 * Экран не наследует `StrataScreen`, тот забирает результат сам. Приёмник своего экрана — `LocalResultReceiver`.
 */
public interface NavigationResultReceiver {

    /**
     * Ждёт ли экран незабранный результат. Становится `true`, когда результат пришёл, и `false`, когда его забрали.
     * По нему результат забирает и экран, который всё время был виден, например под диалогом.
     */
    public val hasPendingResult: Flow<Boolean>

    /**
     * Забирает результат. Отдаёт его один раз: следующий вызов вернёт `null`.
     *
     * @return результат; `null` — его нет или он уже забран
     */
    public fun takeResult(): NavigationResult?
```

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/holder/Navigator.kt`
```kotlin
/**
 * Навигация одного экрана: отправляет команды от его имени.
 *
 * ### Когда
 * Экран берёт свой [Navigator] из `LocalNavigator`. Команды от имени приложения отправляет [NavigationHolder].
 *
 * ### Как работает
 * Обычная команда принимается, пока экран на вершине своего стека. Фоновая вкладка команды принимает, экран под
 * диалогом — нет. [NavigationCommand.OnSelf] и [NavigationCommand.OnTop] принимаются и от экрана под другими.
 */
public fun interface Navigator {

    /**
     * Выполняет команду в стеке экрана.
     *
     * @param command команда
     * @return выполнена ли команда
     * @throws IllegalStateException если команде не подходит стек: например, `OnParent` в корневом стеке
     * @throws IllegalArgumentException если `NewStack` пуст или вкладки нет в контейнере
     */
    public fun execute(command: NavigationCommand): CommandResult
```

- [x] 2. В `detekt-project.yml` добавить готовые пакеты в список `documentedModules` после `strata-core`:

```yaml
      - '**/strata-navigation/src/*Main/**/strata/navigation/*.kt'
      - '**/strata-navigation/src/*Main/**/strata/navigation/command/**'
      - '**/strata-navigation/src/*Main/**/strata/navigation/contract/**'
      - '**/strata-navigation/src/*Main/**/strata/navigation/holder/**'
      - '**/strata-navigation/src/*Main/**/strata/navigation/tree/**'
```

- [x] 3. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 4. Коммит «KDoc дерева и держателя навигации описан по правилу, его наличие проверяет detekt»

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: пакеты `command`, `contract`, `holder`, `tree` и корень `navigation` в списке `documentedModules`, находок правил `comments` нет
- [x] Крайние случаи обработаны: у каждой команды описано, когда она не выполняется и когда бросает исключение

## PR 4: регистрация и вид показа экранов описаны по правилу
**Объём:** 9 файлов `strata-navigation/.../screen`, 3 файла `strata-navigation-adaptive`, 2 файла `strata-navigation-material3` — KDoc; `detekt-project.yml` — пакет `screen` и два модуля в списке; ≈ 15 файлов

### Задача 9: фабрики и реестр экранов
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/` — `ContainerBuilder.kt`, `ContainerScope.kt`, `ResultType.kt`, `ScreenBuilder.kt`, `ScreenFactory.kt`, `Screens.kt` — KDoc

Тест: не применим — меняются только KDoc.

- [x] 1. Применить KDoc (формат блоков: KDoc и строка кода, перед которой он стоит; прежний KDoc заменяется, остальное не меняется):

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/ContainerBuilder.kt`
```kotlin
/**
 * Описывает контейнер: экран со вкладками, у каждой из которых свой стек.
 *
 * ### Когда
 * Нужны вкладки с общей панелью или мастер из нескольких шагов. Мастер — контейнер с одной вкладкой.
 *
 * ### Как работает
 * Контейнер рисует только оболочку: панель вкладок, общий заголовок. Экран вкладки появляется там, где оболочка
 * вызвала `scope.Content()`. Контейнер всегда занимает всё окно.
 *
 * Пустой список вкладок или повтор в нём — ошибка [IllegalArgumentException] при открытии контейнера.
 *
 * ### Пример
 * ```
 * container<HomeRoute>(
 *     tabsFunction = { _ -> listOf(SearchRoute, FavoritesRoute) },
 * ) { _, scope -> HomeShell(scope) }
 * ```
 *
 * @param R маршрут контейнера
 * @param tabsFunction по маршруту контейнера возвращает маршруты вкладок; первая — стартовая
 * @param contentConsumer рисует оболочку; получает маршрут контейнера и область с вкладками
 * @return фабрика для [Screens]
 */
public inline fun <reified R : Route> container(

/**
 * Описывает контейнер, который возвращает результат при закрытии.
 *
 * ### Когда
 * Мастер из нескольких шагов отдаёт итог экрану, который его открыл. Контейнер без результата — `container<R>`.
 *
 * ### Пример
 * ```
 * container<FilterWizardRoute, FilterResult>(
 *     tabsFunction = { route -> listOf(CategoryStepRoute(route.category)) },
 * ) { _, scope -> scope.Content() }
 * ```
 *
 * @param R маршрут контейнера; он же объявляет тип результата
 * @param O тип результата; должен совпадать с типом в маршруте, иначе код не скомпилируется
 * @param tabsFunction по маршруту контейнера возвращает маршруты вкладок; первая — стартовая
 * @param contentConsumer рисует оболочку; получает маршрут контейнера и область с вкладками
 * @return фабрика для [Screens]
 */
@JvmName("containerWithResult")
```

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/ContainerScope.kt`
```kotlin
/**
 * Что знает оболочка контейнера о своих вкладках. Её создаёт `StrataNavHost` и передаёт в `container`.
 *
 * ### Как работает
 * Все значения взяты из дерева навигации, поэтому подсветка вкладки не отстаёт от показанного экрана. Во время
 * перехода оболочка рисуется дважды: у уходящей и у новой свои значения.
 *
 * ### Пример
 * ```
 * @Composable
 * fun HomeShell(scope: ContainerScope) {
 *     val navigator = LocalNavigator.current
 *     Column {
 *         Box(modifier = Modifier.weight(1f)) { scope.Content() }
 *         HomeTabs(
 *             tabs = scope.tabs,
 *             activeTab = scope.activeTab,
 *             tabConsumer = { tab -> navigator.execute(NavigationCommand.SelectTab(tab)) },
 *         )
 *     }
 * }
 * ```
 *
 * @property containerId id записи контейнера
 * @property tabs маршруты вкладок в порядке регистрации
 * @property activeTab маршрут показанной вкладки
 * @property shownRoutes маршруты стека контейнера, которые сейчас видны, снизу вверх; их несколько, когда экраны стоят
 * рядом. Вложенный контейнер представлен своим маршрутом, диалог сюда не входит
 * @param contentAction рисует экран активной вкладки
 */
public class ContainerScope

    /**
     * Рисует экран показанной вкладки. Оболочка вызывает его там, где должен быть экран.
     */
    @Composable
```

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/ResultType.kt`
```kotlin
/**
 * Тип результата экрана вместе с сериализатором.
 *
 * ### Когда
 * Экран с результатом описан своим наследником [ScreenFactory]. Функция `screen<R, O>` создаёт его сама.
 *
 * ### Как работает
 * Сериализатор нужен, чтобы незабранный результат пережил убийство процесса. Результаты `sealed`-родителя
 * сохраняются все.
 *
 * ### Пример
 * ```
 * ResultType.of<FilterResult>()
 * ```
 *
 * @param T тип результата
 * @property resultClass класс результата; другой результат при закрытии экрана — ошибка
 * @property serializer сериализатор результата
 */
public class ResultType<T : NavigationResult>(

        /**
         * Создаёт тип результата с его стандартным сериализатором.
         *
         * @param T тип результата, класс с `@Serializable`
         * @return тип результата для [ScreenFactory]
         */
        public inline fun <reified T : NavigationResult> of(): ResultType<T> {
```

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/ScreenBuilder.kt`
```kotlin
/**
 * Описывает экран: какой маршрут его открывает и что он рисует.
 *
 * ### Когда
 * Подходит большинству экранов. Если фабрике нужны зависимости из DI, наследуют [ScreenFactory].
 *
 * ### Пример
 * ```
 * screen<FoundItemRoute> { route -> FoundItemScreen(route.id) }
 * ```
 *
 * @param R маршрут экрана, класс с `@Serializable`
 * @param presentation как показать экран; по умолчанию — на всё окно
 * @param contentConsumer рисует экран по его маршруту
 * @return фабрика для [Screens]
 */
public inline fun <reified R : Route> screen(
    presentation: Presentation = FullScreenPresentation,
    noinline contentConsumer: @Composable (R) -> Unit,

/**
 * Описывает экран внутри контейнера, которому нужна ViewModel контейнера.
 *
 * ### Когда
 * Шаги мастера работают с общими данными: их держит ViewModel контейнера, шаг её только достаёт.
 *
 * ### Пример
 * ```
 * screen<CategoryStepRoute> { route, parent ->
 *     val wizard = remember(parent) { parent.requireViewModel<FilterWizardViewModel>() }
 *     CategoryStepScreen(route.category, wizard.handle)
 * }
 * ```
 *
 * @param R маршрут экрана, класс с `@Serializable`
 * @param presentation как показать экран; по умолчанию — на всё окно
 * @param contentConsumer рисует экран; получает маршрут и хранилище ViewModel ближайшего контейнера. Если экран не в
 * контейнере, обращение к хранилищу — ошибка [IllegalStateException]
 * @return фабрика для [Screens]
 */
public inline fun <reified R : Route> screen(
    presentation: Presentation = FullScreenPresentation,
    noinline contentConsumer: @Composable (R, ViewModelStoreOwner) -> Unit,

/**
 * Описывает экран, который возвращает результат при закрытии.
 *
 * ### Когда
 * Экран закрывается командой `Pop(result = …)`. Если описать его как `screen<R>`, результат не объявлен и такая команда
 * упадёт с [IllegalStateException].
 *
 * ### Пример
 * ```
 * screen<FilterRoute, FilterResult>(presentation = DialogPresentation()) { _ -> FilterScreen() }
 * ```
 *
 * @param R маршрут экрана; он же объявляет тип результата
 * @param O тип результата; должен совпадать с типом в маршруте, иначе код не скомпилируется
 * @param presentation как показать экран; по умолчанию — на всё окно
 * @param contentConsumer рисует экран по его маршруту
 * @return фабрика для [Screens]
 */
@JvmName("screenWithResult")
public inline fun <reified R : ResultRoute<O>, reified O : NavigationResult> screen(
    presentation: Presentation = FullScreenPresentation,
    noinline contentConsumer: @Composable (R) -> Unit,

/**
 * Описывает экран внутри контейнера, который возвращает результат и которому нужна ViewModel контейнера.
 *
 * ### Пример
 * ```
 * screen<CategoryStepRoute, CategoryResult> { route, parent ->
 *     val wizard = remember(parent) { parent.requireViewModel<FilterWizardViewModel>() }
 *     CategoryStepScreen(route.category, wizard.handle)
 * }
 * ```
 *
 * @param R маршрут экрана; он же объявляет тип результата
 * @param O тип результата; должен совпадать с типом в маршруте, иначе код не скомпилируется
 * @param presentation как показать экран; по умолчанию — на всё окно
 * @param contentConsumer рисует экран; получает маршрут и хранилище ViewModel ближайшего контейнера. Если экран не в
 * контейнере, обращение к хранилищу — ошибка [IllegalStateException]
 * @return фабрика для [Screens]
 */
@JvmName("screenWithResult")
public inline fun <reified R : ResultRoute<O>, reified O : NavigationResult> screen(
    presentation: Presentation = FullScreenPresentation,
    noinline contentConsumer: @Composable (R, ViewModelStoreOwner) -> Unit,
```

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/ScreenFactory.kt`
```kotlin
/**
 * Описание экрана для [Screens]: какой маршрут его открывает, как он показан и что рисует.
 *
 * ### Когда
 * Фабрику создаёт DI, и ей нужны зависимости в конструкторе. В остальных случаях короче функция `screen`.
 *
 * ### Как работает
 * Фабрика одна на все открытия экрана, поэтому данные одного открытия в ней не хранят.
 *
 * ### Пример
 * ```
 * class FoundItemScreenFactory(
 *     private val repository: SearchRepository,
 * ) : ScreenFactory<FoundItemRoute>(FoundItemRoute::class, serializer<FoundItemRoute>()) {
 *
 *     @Composable
 *     override fun Content(route: FoundItemRoute) {
 *         FoundItemScreen(route.id, repository)
 *     }
 * }
 * ```
 *
 * @param R маршрут экрана
 * @property routeClass класс маршрута; в [Screens] он не повторяется
 * @property routeSerializer сериализатор маршрута: с ним стек переживает убийство процесса
 * @property presentation как показать экран; по умолчанию — на всё окно
 * @property resultType тип результата экрана; `null` — экран закрывается без результата
 */
public abstract class ScreenFactory<R : Route>(

    /**
     * Рисует экран.
     *
     * @param route маршрут, которым экран открыт
     */
    @Composable
    public abstract fun Content(route: R)
```

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/Screens.kt`
```kotlin
/**
 * Все экраны приложения. По этому списку навигация находит экран маршрута и сохраняет стек.
 *
 * ### Когда
 * Создаётся один раз и передаётся держателю навигации. Открыть экран, которого здесь нет, нельзя — это ошибка
 * [IllegalStateException].
 *
 * ### Как работает
 * Экран находится по точному классу маршрута. Сериализаторы маршрутов и результатов берутся из описаний экранов: с ними
 * стек переживает убийство процесса.
 *
 * ### Пример
 * ```
 * val screens = Screens(
 *     setOf(
 *         screen<SearchRoute> { _ -> SearchScreen() },
 *         screen<FoundItemRoute> { route -> FoundItemScreen(route.id) },
 *     ),
 * )
 * ```
 *
 * @param factories описания экранов, по одному на класс маршрута
 * @throws IllegalArgumentException если класс маршрута повторяется
 */
public class Screens(
```

- [x] 2. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 3. Коммит «KDoc фабрик и реестра экранов описан по правилу»

### Задача 10: виды показа
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/` — `DialogPresentation.kt`, `FullScreenPresentation.kt`, `Presentation.kt` — KDoc
- Изменить: `detekt-project.yml` — пакет `screen` в списке `documentedModules`

Тест — проверка detekt для пакета `screen`.

- [x] 1. Применить KDoc (формат блоков: KDoc и строка кода, перед которой он стоит; прежний KDoc заменяется, остальное не меняется):

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/DialogPresentation.kt`
```kotlin
/**
 * Показывает экран диалогом поверх предыдущего.
 *
 * ### Как работает
 * Экран под диалогом остаётся виден. Если диалог закрыл пользователь, результата нет.
 *
 * @property isDismissibleOnBack закрывается ли диалог по «назад»; по умолчанию — да
 * @property isDismissibleOnClickOutside закрывается ли диалог касанием вне его; по умолчанию — да
 */
public data class DialogPresentation(
```

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/FullScreenPresentation.kt`
```kotlin
/**
 * Показывает экран на всё окно. Действует, если другой вид показа не задан.
 */
public data object FullScreenPresentation : Presentation {
```

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/Presentation.kt`
```kotlin
/**
 * Вид показа экрана: на всё окно, диалогом или по-своему.
 *
 * ### Когда
 * Готовые виды — [FullScreenPresentation] и [DialogPresentation]. Свой вид нужен вместе со своей `SceneStrategy` из
 * Navigation 3, которая его рисует.
 *
 * ### Как работает
 * Вид только помечает экран через [metadata]. Стратегия узнаёт по метке свой экран. Если для метки нет стратегии, экран
 * займёт всё окно.
 */
public interface Presentation {

    /**
     * Метаданные записи Navigation 3. По ним `SceneStrategy` решает, рисовать ли этот экран и как.
     */
    public val metadata: Map<String, Any>
```

- [x] 2. В `detekt-project.yml` добавить пакет в список `documentedModules` после пакета `tree`:

```yaml
      - '**/strata-navigation/src/*Main/**/strata/navigation/screen/**'
```

- [x] 3. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 4. Коммит «KDoc видов показа экрана описан по правилу, его наличие проверяет detekt»

### Задача 11: стратегии показа `-adaptive` и `-material3`; проверка модулей
- Изменить: `strata-navigation-adaptive/src/commonMain/kotlin/io/github/nakulov/strata/navigation/adaptive/` — `presentation/DetailPanePresentation.kt`, `presentation/ListPanePresentation.kt`, `scene/RememberListDetailStrategy.kt` — KDoc
- Изменить: `strata-navigation-material3/src/commonMain/kotlin/io/github/nakulov/strata/navigation/material3/` — `presentation/BottomSheetPresentation.kt`, `scene/RememberBottomSheetStrategy.kt` — KDoc
- Изменить: `detekt-project.yml` — оба модуля в списке `documentedModules`

Тест — проверка detekt для обоих модулей.

- [x] 1. Применить KDoc (формат блоков: KDoc и строка кода, перед которой он стоит; прежний KDoc заменяется, остальное не меняется):

`strata-navigation-adaptive/src/commonMain/kotlin/io/github/nakulov/strata/navigation/adaptive/presentation/DetailPanePresentation.kt`
```kotlin
/**
 * Помечает экран как деталь: на широком окне он стоит справа от списка.
 *
 * ### Как работает
 * Список — ближайший под деталью экран с [ListPanePresentation] в том же стеке. Между ними могут лежать только другие
 * детали. Если списка нет, деталь занимает всё окно. Рядом экраны ставит `rememberListDetailStrategy`.
 */
public data object DetailPanePresentation : Presentation {
```

`strata-navigation-adaptive/src/commonMain/kotlin/io/github/nakulov/strata/navigation/adaptive/presentation/ListPanePresentation.kt`
```kotlin
/**
 * Помечает экран как список: на широком окне он стоит слева, а справа — открытая деталь.
 *
 * ### Как работает
 * Деталь — экран с [DetailPanePresentation] над списком в том же стеке. Рядом экраны ставит
 * `rememberListDetailStrategy`. Без неё и на узком окне список занимает всё окно.
 *
 * ### Пример
 * ```
 * screen<SearchRoute>(presentation = ListPanePresentation { NothingSelected() }) { _ -> SearchScreen() }
 * ```
 *
 * @property placeholderAction рисует правую часть, пока деталь не открыта. Это только картинка: ViewModel и команд
 * навигации у неё нет
 */
public class ListPanePresentation(
```

`strata-navigation-adaptive/src/commonMain/kotlin/io/github/nakulov/strata/navigation/adaptive/scene/RememberListDetailStrategy.kt`
```kotlin
/**
 * Создаёт стратегию, которая на широком окне ставит список и деталь рядом.
 *
 * ### Как работает
 * Широкое окно — от 840 dp. На нём рядом стоят экран с `ListPanePresentation` и открытая над ним деталь с
 * `DetailPanePresentation`. На узком окне экраны открываются по одному. «Назад» в обоих случаях закрывает один экран.
 *
 * ### Пример
 * ```
 * StrataNavHost(holder, sceneStrategies = listOf(rememberListDetailStrategy()))
 * ```
 *
 * @return стратегия для `StrataNavHost`; меняется вместе с размером окна
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
```

`strata-navigation-material3/src/commonMain/kotlin/io/github/nakulov/strata/navigation/material3/presentation/BottomSheetPresentation.kt`
```kotlin
/**
 * Показывает экран в bottom sheet поверх предыдущего.
 *
 * ### Как работает
 * Рисует sheet стратегия `rememberBottomSheetStrategy`. Без неё экран займёт всё окно. Экран под sheet остаётся виден.
 * Если sheet закрыл пользователь, результата нет.
 *
 * Если запретить все три способа закрытия, sheet закроет только команда `Pop` самого экрана. Тогда экрану нужна своя
 * кнопка, иначе пользователь не выйдет.
 *
 * ### Пример
 * ```
 * screen<FilterRoute, FilterResult>(presentation = BottomSheetPresentation()) { _ -> FilterScreen() }
 * ```
 *
 * @property isDismissibleOnBack закрывается ли sheet по «назад»; по умолчанию — да
 * @property isDismissibleOnClickOutside закрывается ли sheet касанием вне его; по умолчанию — да
 * @property isDismissibleOnSwipe закрывается ли sheet свайпом вниз и касанием полоски; по умолчанию — да. `false` —
 * полоски тоже нет
 * @property hasPartialHeight открывается ли высокий sheet сначала до половины окна; по умолчанию — сразу целиком.
 * Развёрнутый свайпом sheet первое «назад» сворачивает до половины, следующее — закрывает
 * @throws IllegalArgumentException если [hasPartialHeight] включён, а [isDismissibleOnSwipe] выключен: развернуть sheet
 * было бы нечем
 */
public data class BottomSheetPresentation(
```

`strata-navigation-material3/src/commonMain/kotlin/io/github/nakulov/strata/navigation/material3/scene/RememberBottomSheetStrategy.kt`
```kotlin
/**
 * Создаёт стратегию, которая показывает экраны с `BottomSheetPresentation` в bottom sheet Material3.
 *
 * ### Как работает
 * Оформление одно на все sheet приложения. Если оно изменилось, меняется и открытый sheet. Значения по умолчанию
 * берутся из темы, поэтому функцию вызывают внутри `MaterialTheme`. Если под sheet нет другого экрана, он занимает
 * всё окно.
 *
 * ### Пример
 * ```
 * StrataNavHost(holder, sceneStrategies = listOf(rememberBottomSheetStrategy()))
 * ```
 *
 * @param shape форма sheet
 * @param containerColor цвет фона
 * @param maxWidth наибольшая ширина на широком окне
 * @param dragHandleAction рисует полоску сверху; `null` — без полоски
 * @return стратегия для `StrataNavHost`
 */
@OptIn(ExperimentalMaterial3Api::class)
```

- [x] 2. В `detekt-project.yml` добавить модули в список `documentedModules` после пакета `screen`:

```yaml
      - '**/strata-navigation-adaptive/src/*Main/**'
      - '**/strata-navigation-material3/src/*Main/**'
```

- [x] 3. Запустить `./gradlew :strata-navigation-adaptive:check :strata-navigation-material3:check` — `BUILD SUCCESSFUL`
- [x] 4. Коммит «KDoc стратегий показа описан по правилу, его наличие проверяет detekt»

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `strata-navigation-adaptive` и `strata-navigation-material3` в списке `documentedModules`, находок правил `comments` нет
- [x] Крайние случаи обработаны: у каждого вида показа описано, что будет без его стратегии

## PR 5: хост навигации описан по правилу
**Объём:** 10 файлов `strata-navigation/.../host` и `log/StrataNavigationLogger.kt`, 3 файла `strata-navigation-test` — KDoc; `detekt-project.yml` — два модуля в списке; `strata-navigation/README.md` — сверка; ≈ 16 файлов

### Задача 12: хост и его значения
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/` — `ContainerPanel.kt`, `LocalNavHostLifecycleOwner.kt`, `LocalNavigator.kt`, `LocalResultReceiver.kt`, `LocalRoutesAbove.kt`, `NavigatorKey.kt`, `RememberNavigationHolder.kt`, `StackKey.kt`, `StrataNavHost.kt`, `StrataTransitions.kt` — KDoc
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/log/StrataNavigationLogger.kt` — KDoc

Тест: не применим — меняются только KDoc.

- [x] 1. Применить KDoc (формат блоков: KDoc и строка кода, перед которой он стоит; прежний KDoc заменяется, остальное не меняется):

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/ContainerPanel.kt`
```kotlin
/**
 * Оставляет панель контейнера на месте, пока экран вкладки сменяется с анимацией.
 *
 * ### Когда
 * Панель вкладок или общий заголовок в оболочке контейнера. Работает только внутри `StrataNavHost`.
 *
 * ### Пример
 * ```
 * HomeTabs(modifier = Modifier.containerPanel(scope))
 * ```
 *
 * @param scope область контейнера, которую получила оболочка
 * @return модификатор для панели
 * @throws IllegalStateException если вызван вне `StrataNavHost`
 */
@Composable
```

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/LocalNavHostLifecycleOwner.kt`
```kotlin
/**
 * Lifecycle Activity или окна, в котором работает [StrataNavHost]. Вне хоста — `null`.
 *
 * ### Когда
 * Нужно отличить уход приложения в фон от перехода на другой экран. `LocalLifecycleOwner` экрана для этого не подходит:
 * он останавливается и при переходе.
 */
public val LocalNavHostLifecycleOwner: ProvidableCompositionLocal<LifecycleOwner?> =
```

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/LocalNavigator.kt`
```kotlin
/**
 * Навигация текущего экрана. Даёт её [StrataNavHost], чтение вне хоста — ошибка [IllegalStateException]. В тесте экрана
 * её заменяет `RecordingNavigator` из `strata-navigation-test`.
 *
 * ### Пример
 * ```
 * val navigator = LocalNavigator.current
 * Button(onClick = { navigator.execute(NavigationCommand.Push(route = FilterRoute)) }) { … }
 * ```
 */
public val LocalNavigator: ProvidableCompositionLocal<Navigator> = staticCompositionLocalOf { error(NO_NAVIGATOR) }
```

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/LocalResultReceiver.kt`
```kotlin
/**
 * Приёмник результата текущего экрана. Даёт его [StrataNavHost], чтение вне хоста — ошибка [IllegalStateException].
 * Экрану на `StrataScreen` он не нужен: тот забирает результат сам.
 */
public val LocalResultReceiver: ProvidableCompositionLocal<NavigationResultReceiver> =
```

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/LocalRoutesAbove.kt`
```kotlin
/**
 * Маршруты экранов, открытых над текущим в его стеке, снизу вверх. Вне [StrataNavHost] — пустой список.
 *
 * ### Когда
 * Список подсвечивает открытый элемент. Подсветка верна и после «назад», и после восстановления, потому что значение
 * берётся из дерева навигации.
 *
 * ### Как работает
 * Видны эти экраны или нет, не учитывается. Экраны других стеков сюда не входят.
 *
 * ### Пример
 * ```
 * val openItem = LocalRoutesAbove.current
 *     .filterIsInstance<FoundItemRoute>()
 *     .firstOrNull()
 * ```
 */
public val LocalRoutesAbove: ProvidableCompositionLocal<List<Route>> = compositionLocalOf { emptyList() }
```

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/NavigatorKey.kt`
```kotlin
/**
 * Ключ метаданных, по которому своя `SceneStrategy` получает [Navigator] записи.
 *
 * ### Когда
 * Стратегия сама закрывает экран, например после анимации. `Pop` этого [Navigator] закроет только свой экран: если он
 * уже закрыт или перекрыт другим, команда не выполнится. `onBack` из `SceneStrategyScope` закрыл бы любой верхний
 * экран.
 *
 * ### Пример
 * ```
 * entry.metadata[NavigatorKey]?.execute(NavigationCommand.Pop())
 * ```
 */
public object NavigatorKey : NavMetadataKey<Navigator>
```

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/RememberNavigationHolder.kt`
```kotlin
/**
 * Возвращает держатель навигации Activity или окна, в котором идёт композиция.
 *
 * ### Когда
 * Обычный способ создать держатель для [StrataNavHost]. Вне композиции есть `navigationHolder`.
 *
 * ### Как работает
 * Держатель создаётся один раз и переживает поворот, а стек — ещё и убийство процесса. Если стек не удалось прочитать,
 * он начинается со [start], а в лог пишется предупреждение.
 *
 * ### Пример
 * ```
 * val holder = rememberNavigationHolder(screens, start = SearchRoute)
 * StrataNavHost(holder)
 * ```
 *
 * @param screens экраны приложения
 * @param start маршрут первого экрана; не используется, если стек восстановлен
 * @param logger куда держатель пишет предупреждения; по умолчанию — лог платформы: `Log.w` с тегом `Strata` на Android,
 * `System.err` на десктопе
 * @return держатель, общий для всех вызовов в этой Activity или окне
 * @throws IllegalStateException если в композиции нет `LocalViewModelStoreOwner`
 */
@Composable
```

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/StackKey.kt`
```kotlin
/**
 * Ключ метаданных, по которому своя `SceneStrategy` узнаёт, в каком стеке лежит запись.
 *
 * ### Когда
 * Стратегия ставит экраны рядом. Делать это можно, только если значения ключа у них равны: «назад» и команда `OnSelf`
 * работают внутри одного стека.
 *
 * ### Как работает
 * Значение только сравнивают, его содержимое может измениться.
 *
 * ### Пример
 * ```
 * val isSameStack = list.metadata[StackKey] == detail.metadata[StackKey]
 * ```
 */
public object StackKey : NavMetadataKey<Any>
```

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/StrataNavHost.kt`
```kotlin
/**
 * Рисует экраны из держателя навигации.
 *
 * ### Когда
 * Один хост на Activity или окно, у каждого окна свой держатель.
 *
 * ### Как работает
 * Экран хранит ViewModel и `rememberSaveable`, пока он есть в дереве навигации, даже на фоновой вкладке. «Назад»
 * закрывает верхний экран, а с первого экрана вкладки ведёт на стартовую вкладку.
 *
 * Когда возвращаться некуда, «назад» получает приложение: через `NavigationBackHandler`, добавленный раньше хоста.
 * Добавленный позже обработчик перехватит «назад» у стека. Без своего обработчика Android закроет приложение, а на
 * десктопе ничего не произойдёт. Клавишу и кнопку мыши «назад», кроме Esc на десктопе, подключает само приложение.
 *
 * ### Пример
 * ```
 * setContent {
 *     val holder = rememberNavigationHolder(screens, start = SearchRoute)
 *     StrataNavHost(holder)
 * }
 * ```
 *
 * @param holder держатель навигации этого окна
 * @param modifier модификатор области, в которой рисуются экраны
 * @param sceneStrategies свои способы показа экранов по порядку проверки; диалог проверяется раньше них. По умолчанию
 * экраны открываются на всё окно
 * @param transitions анимации переходов; по умолчанию — растворение
 */
@Composable
```

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/StrataTransitions.kt`
```kotlin
/**
 * Анимации переходов между экранами в [StrataNavHost].
 *
 * ### Когда
 * Переход по умолчанию, растворение, не подходит. Настройка общая для всех экранов хоста.
 *
 * ### Как работает
 * Если верхний экран тот же, а изменилась только раскладка, например окно стало шире, перехода нет.
 *
 * ### Пример
 * ```
 * StrataTransitions(
 *     forwardFunction = { slideInHorizontally { width -> width } togetherWith fadeOut() },
 *     backwardFunction = { fadeIn() togetherWith slideOutHorizontally { width -> width } },
 *     predictiveBackFunction = { _ -> fadeIn() togetherWith fadeOut() },
 * )
 * ```
 *
 * @property forwardFunction переход при открытии экрана
 * @property backwardFunction переход при возврате
 * @property predictiveBackFunction переход, пока пользователь ведёт жест «назад»; получает край экрана, с которого
 * начат жест
 */
public class StrataTransitions(

        /**
         * Растворение: новый экран проступает на месте старого. Одинаково для всех направлений.
         */
        public val default: StrataTransitions = StrataTransitions(
```

`strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/log/StrataNavigationLogger.kt`
```kotlin
/**
 * Принимает предупреждения навигации: о том, что не роняет приложение, но похоже на ошибку в его коде. Примеры —
 * отклонённая команда или результат, который никто не забрал.
 *
 * ### Пример
 * ```
 * rememberNavigationHolder(
 *     screens,
 *     start = SearchRoute,
 *     logger = StrataNavigationLogger { message -> appLog.warn(message) },
 * )
 * ```
 */
public fun interface StrataNavigationLogger {

    /**
     * Принимает одно предупреждение. Вызывается с того потока, где оно возникло.
     *
     * @param message готовый текст для разработчика
     */
    public fun warn(message: String)
```

- [x] 2. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 3. Коммит «KDoc хоста навигации описан по правилу»

### Задача 13: `strata-navigation-test`; проверка модулей
- Изменить: `strata-navigation-test/src/commonMain/kotlin/io/github/nakulov/strata/navigation/test/` — `FakeContractRoute.kt`, `RecordingNavigator.kt`, `TestNavigationHolder.kt` — KDoc
- Изменить: `detekt-project.yml` — `strata-navigation` и `strata-navigation-test` в списке `documentedModules`

Тест — проверка detekt для обоих модулей.

- [x] 1. Применить KDoc (формат блоков: KDoc и строка кода, перед которой он стоит; прежний KDoc заменяется, остальное не меняется):

`strata-navigation-test/src/commonMain/kotlin/io/github/nakulov/strata/navigation/test/FakeContractRoute.kt`
```kotlin
/**
 * Маршрут, который в тесте возвращает фейковый контракт экрана.
 *
 * ### Когда
 * Тест проверяет, какой экран другого модуля открыли и с каким входом. Настоящий маршрут этому модулю не виден.
 *
 * ### Как работает
 * Подходит контракту с любым результатом. Не помечен `@Serializable`, поэтому в `Screens` его не регистрируют, а
 * команды проверяют через [RecordingNavigator].
 *
 * ### Пример
 * ```
 * val filter = FilterContract { input -> FakeContractRoute(input) }
 * // …
 * navigator.commands shouldBe listOf(
 *     NavigationCommand.Push(route = FakeContractRoute(FilterInput(category))),
 * )
 * ```
 *
 * @param I вход контракта
 * @property input вход, с которым открыли экран
 */
public data class FakeContractRoute<I>(
```

`strata-navigation-test/src/commonMain/kotlin/io/github/nakulov/strata/navigation/test/RecordingNavigator.kt`
```kotlin
/**
 * Тестовый двойник [Navigator]: записывает команды экрана, но ничего не открывает.
 *
 * ### Когда
 * Тест проверяет, какие команды отправил Router или экран. Экрану его передают через `LocalNavigator`.
 *
 * ### Как работает
 * Стека внутри нет: любая команда записывается в [commands], а ответ на неё задаёт тест.
 *
 * ### Пример
 * ```
 * val navigator = RecordingNavigator()
 * SearchRouter(navigator, logger).onNavigation(SearchNavigation.OpenFilter)
 *
 * navigator.commands shouldBe listOf(NavigationCommand.Push(route = FilterRoute))
 * ```
 *
 * @param resultFunction по команде возвращает ответ; по умолчанию каждая команда выполнена
 */
public class RecordingNavigator(

    /**
     * Отправленные команды по порядку. Каждое чтение возвращает новый список, прежний не меняется.
     */
    public val commands: List<NavigationCommand>
```

`strata-navigation-test/src/commonMain/kotlin/io/github/nakulov/strata/navigation/test/TestNavigationHolder.kt`
```kotlin
/**
 * Создаёт держатель навигации для теста, без Activity и окна.
 *
 * ### Когда
 * UI-тест рисует `StrataNavHost` или тест проверяет переходы между настоящими экранами.
 *
 * ### Как работает
 * Команды, «назад» и результаты работают как обычно. Стек нигде не сохраняется.
 *
 * ### Пример
 * ```
 * val holder = testNavigationHolder(screens, start = SearchRoute, logger = logger)
 * setContent { StrataNavHost(holder) }
 * ```
 *
 * @param screens экраны, которые нужны тесту
 * @param start маршрут первого экрана
 * @param logger куда держатель пишет предупреждения; обычно мок, по нему проверяют отклонённые команды
 * @return новый держатель с одним экраном [start]
 */
@OptIn(StrataNavigationTestApi::class)
```

- [x] 2. В `detekt-project.yml` заменить в списке `documentedModules` шесть строк с пакетами `strata-navigation` на строки модулей:

```yaml
      - '**/strata-navigation/src/*Main/**'
      - '**/strata-navigation-test/src/*Main/**'
```

- [x] 3. Запустить `./gradlew :strata-navigation:check :strata-navigation-test:check` — `BUILD SUCCESSFUL`
- [x] 4. Коммит «KDoc strata-navigation-test описан по правилу, навигацию проверяет detekt»

### Задача 14: README навигации совпадает с кодом
- Изменить: `strata-navigation/README.md:128` — восстановление стека и параметры хоста

Тест: не применим — документация. Основание: `CreateNavigationHolder.kt:47` — нечитаемое дерево даёт предупреждение и стартовый экран, а README обещает ошибку.

- [x] 1. Заменить абзац `strata-navigation/README.md:128-130`:

```markdown
`start` используется только при первом создании: после поворота и убийства процесса берётся сохранённое дерево,
другой `start` его не меняет. `screens` нужны всегда — по ним проверяются переходы и читается сохранённое дерево.
Если дерево не прочитать — например, после обновления маршрута больше нет в `screens`, — приложение начинает со
`start`, а в лог пишется предупреждение.
```

- [x] 2. Заменить абзац `strata-navigation/README.md:132-134` (перечисление параметров есть в KDoc `StrataNavHost`):

```markdown
Свои `SceneStrategy` проверяются после диалога, свои переходы задаёт `StrataTransitions`; по умолчанию экраны
растворяются друг в друге.
```

- [x] 3. Коммит «README навигации описывает восстановление стека как в коде»

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `strata-navigation` и `strata-navigation-test` в списке `documentedModules`, находок правил `comments` нет
- [x] Крайние случаи обработаны: у каждого `Local…` описано значение вне хоста
- [x] Документация: `strata-navigation/README.md` не противоречит `CreateNavigationHolder.kt`

## PR 6: `strata-screen` описан по правилу
**Объём:** 18 файлов `strata-screen/src/commonMain` и `androidMain` — KDoc; `detekt-project.yml` — модуль в списке; ≈ 19 файлов

### Задача 15: ViewModel экрана
- Изменить: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/viewmodel/` — `RequireViewModel.kt`, `StrataScreenHostApi.kt`, `StrataViewModel.kt`, `ViewStateOf.kt`, `VisibilityReason.kt` — KDoc

Тест: не применим — меняются только KDoc.

- [x] 1. Применить KDoc (формат блоков: KDoc и строка кода, перед которой он стоит; прежний KDoc заменяется, остальное не меняется):

`strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/viewmodel/RequireViewModel.kt`
```kotlin
/**
 * Достаёт ViewModel, которую уже создал владелец хранилища. Сама её не создаёт.
 *
 * ### Когда
 * Шаг мастера берёт общую ViewModel контейнера. Создаёт её оболочка контейнера, которая наследует `StrataScreen`.
 *
 * ### Пример
 * ```
 * screen<CategoryStepRoute> { route, parent ->
 *     val wizard = remember(parent) { parent.requireViewModel<FilterWizardViewModel>() }
 *     CategoryStepScreen(route.category, wizard.handle)
 * }
 * ```
 *
 * @param VM класс ViewModel, с которым её создал владелец
 * @return ViewModel владельца
 * @throws IllegalStateException если владелец её ещё не создал
 */
public inline fun <reified VM : ViewModel> ViewModelStoreOwner.requireViewModel(): VM {
```

`strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/viewmodel/StrataScreenHostApi.kt`
```kotlin
/**
 * Помечает служебные вызовы ViewModel: подключение, видимость, события View. Их делает хост экрана: `StrataScreen`,
 * `StrataActivity` или `runScreenTest`. Код экрана их не вызывает.
 */
@RequiresOptIn(
```

`strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/viewmodel/StrataViewModel.kt`
```kotlin
/**
 * Базовый класс ViewModel экрана: запускает фичи, собирает из них состояние View и разводит их News.
 *
 * ### Когда
 * У каждого экрана на `StrataScreen` или `StrataActivity` своя ViewModel.
 *
 * ### Как работает
 * При первом подключении экрана фичи восстанавливаются после убийства процесса, запускаются в `viewModelScope`, затем
 * вызывается [onCreate]. [NavigationNews] уходят в Router, [ViewNews] — во View, остальные — в [onNews].
 *
 * ### Пример
 * ```
 * class SearchViewModel(
 *     private val search: SearchFeature,
 * ) : StrataViewModel<SearchViewState, SearchEvent, SearchActions, SearchRouter>(
 *     features = listOf(search),
 *     eventClass = SearchEvent::class,
 * ), SearchActions {
 *
 *     override val viewState = viewStateOf(search) { state -> SearchViewState(state.results) }
 *     override val actions: SearchActions get() = this
 *
 *     override fun search(query: String) {
 *         search.accept(SearchAction.Query(query))
 *     }
 * }
 * ```
 *
 * @param STATE состояние View
 * @param EVENT события View; экран без событий — [io.github.nakulov.strata.screen.news.NoEvents]
 * @param ACTIONS действия экрана; экран без действий — [io.github.nakulov.strata.screen.view.NoActions]
 * @param ROUTER Router экрана
 * @param features все фичи экрана; библиотека запускает, сохраняет и слушает только их
 * @param eventClass класс [EVENT]; событие другого типа — ошибка [IllegalStateException]
 */
// Подавление согласовано в плане: у базы ViewModel одна ответственность, функции — её жизненный цикл и состояние.

    /**
     * Состояние View. Строится из состояний фич через `viewStateOf` и меняется вместе с ними.
     */
    public abstract val viewState: StateFlow<STATE>

    /**
     * Действия экрана. Их вызывает View, а Router передаёт в них результат закрытого экрана. Обычно ViewModel реализует
     * их сама и возвращает `this`.
     */
    public abstract val actions: ACTIONS

    /**
     * События View по порядку, каждое — один раз. Ждут в очереди, пока View их не прочитает.
     */
    @StrataScreenHostApi
    public val events: Flow<EVENT>

    /**
     * Подключает экран. Первый вызов восстанавливает и запускает фичи, затем вызывает [onCreate]. Повторный, например
     * после поворота, только заменяет Router.
     *
     * @param handle хранилище, из которого восстанавливаются и в которое сохраняются фичи
     * @param router Router, который теперь получает [NavigationNews]
     * @param logger лог экрана; действует лог первого подключения
     */
    @StrataScreenHostApi
    public fun connect(

    /**
     * Сообщает, что экран стал виден. Повторный вызов подряд ничего не делает.
     */
    @StrataScreenHostApi
    public fun dispatchVisible() {

    /**
     * Сообщает, что экран скрылся. Ничего не делает, если экран и так скрыт.
     *
     * @param reason почему экран скрылся; с этой же причиной он потом станет виден
     */
    @StrataScreenHostApi
    public fun dispatchHidden(reason: VisibilityReason) {

    /**
     * Вызывается один раз за жизнь ViewModel, когда фичи уже запущены. Место для первой загрузки.
     */
    protected open fun onCreate() {

    /**
     * Вызывается каждый раз, когда экран стал виден. Место для обновления данных.
     *
     * @param reason почему экран был скрыт; при первом показе — [VisibilityReason.Navigation]. При
     * [VisibilityReason.ConfigurationChange] обновлять обычно нечего
     */
    protected open fun onVisible(reason: VisibilityReason) {

    /**
     * Вызывается каждый раз, когда экран скрылся. Место, чтобы остановить нужное только видимому экрану. Экран под
     * диалогом не скрывается.
     *
     * @param reason почему экран скрылся
     */
    protected open fun onHidden(reason: VisibilityReason) {

    /**
     * Получает News, которые не предназначены ни Router, ни View. Здесь одну фичу связывают с другой. Реализация по
     * умолчанию пишет предупреждение в лог.
     *
     * @param news News одной из фич экрана
     */
    protected open fun onNews(news: Any) {
```

`strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/viewmodel/ViewStateOf.kt`
```kotlin
/**
 * Строит состояние View из состояния фичи.
 *
 * ### Как работает
 * Значение есть сразу, дальше оно пересчитывается при каждом изменении фичи. Есть варианты для числа фич от одной до
 * восьми.
 *
 * ### Пример
 * ```
 * override val viewState = viewStateOf(search) { state -> SearchViewState(results = state.results) }
 * ```
 *
 * @param S1 состояние фичи
 * @param VS состояние View
 * @param feature1 фича из `features` этой ViewModel
 * @param mapFunction по состоянию фичи собирает состояние View
 * @return состояние View для `viewState`
 * @throws IllegalArgumentException если фичи нет в `features`
 */
public fun <S1, VS : ViewState> StrataViewModel<*, *, *, *>.viewStateOf(

/**
 * Строит состояние View из состояний двух фич. Пересчитывает его при изменении любой из них.
 *
 * ### Пример
 * ```
 * override val viewState = viewStateOf(search, filter) { searchState, filterState ->
 *     SearchViewState(results = searchState.results, category = filterState.category)
 * }
 * ```
 *
 * @param S1 состояние первой фичи
 * @param S2 состояние второй фичи
 * @param VS состояние View
 * @param feature1 фича из `features` этой ViewModel
 * @param feature2 фича из `features` этой ViewModel
 * @param mapFunction по состояниям фич собирает состояние View
 * @return состояние View для `viewState`
 * @throws IllegalArgumentException если какой-то фичи нет в `features`
 */
public fun <S1, S2, VS : ViewState> StrataViewModel<*, *, *, *>.viewStateOf(

/**
 * Строит состояние View из состояний трёх фич. Пересчитывает его при изменении любой из них.
 *
 * @param S1 состояние первой фичи
 * @param S2 состояние второй фичи
 * @param S3 состояние третьей фичи
 * @param VS состояние View
 * @param feature1 фича из `features` этой ViewModel
 * @param feature2 фича из `features` этой ViewModel
 * @param feature3 фича из `features` этой ViewModel
 * @param mapFunction по состояниям фич собирает состояние View
 * @return состояние View для `viewState`
 * @throws IllegalArgumentException если какой-то фичи нет в `features`
 */
public fun <S1, S2, S3, VS : ViewState> StrataViewModel<*, *, *, *>.viewStateOf(

/**
 * Строит состояние View из состояний четырёх фич. Пересчитывает его при изменении любой из них.
 *
 * @param S1 состояние первой фичи
 * @param S2 состояние второй фичи
 * @param S3 состояние третьей фичи
 * @param S4 состояние четвёртой фичи
 * @param VS состояние View
 * @param feature1 фича из `features` этой ViewModel
 * @param feature2 фича из `features` этой ViewModel
 * @param feature3 фича из `features` этой ViewModel
 * @param feature4 фича из `features` этой ViewModel
 * @param mapFunction по состояниям фич собирает состояние View
 * @return состояние View для `viewState`
 * @throws IllegalArgumentException если какой-то фичи нет в `features`
 */
public fun <S1, S2, S3, S4, VS : ViewState> StrataViewModel<*, *, *, *>.viewStateOf(

/**
 * Строит состояние View из состояний пяти фич. Пересчитывает его при изменении любой из них.
 *
 * @param S1 состояние первой фичи
 * @param S2 состояние второй фичи
 * @param S3 состояние третьей фичи
 * @param S4 состояние четвёртой фичи
 * @param S5 состояние пятой фичи
 * @param VS состояние View
 * @param feature1 фича из `features` этой ViewModel
 * @param feature2 фича из `features` этой ViewModel
 * @param feature3 фича из `features` этой ViewModel
 * @param feature4 фича из `features` этой ViewModel
 * @param feature5 фича из `features` этой ViewModel
 * @param mapFunction по состояниям фич собирает состояние View
 * @return состояние View для `viewState`
 * @throws IllegalArgumentException если какой-то фичи нет в `features`
 */
// Подавление согласовано в плане: параметров столько, сколько фич плюс функция сборки.
@Suppress("LongParameterList")
public fun <S1, S2, S3, S4, S5, VS : ViewState> StrataViewModel<*, *, *, *>.viewStateOf(

/**
 * Строит состояние View из состояний шести фич. Пересчитывает его при изменении любой из них.
 *
 * @param S1 состояние первой фичи
 * @param S2 состояние второй фичи
 * @param S3 состояние третьей фичи
 * @param S4 состояние четвёртой фичи
 * @param S5 состояние пятой фичи
 * @param S6 состояние шестой фичи
 * @param VS состояние View
 * @param feature1 фича из `features` этой ViewModel
 * @param feature2 фича из `features` этой ViewModel
 * @param feature3 фича из `features` этой ViewModel
 * @param feature4 фича из `features` этой ViewModel
 * @param feature5 фича из `features` этой ViewModel
 * @param feature6 фича из `features` этой ViewModel
 * @param mapFunction по состояниям фич собирает состояние View
 * @return состояние View для `viewState`
 * @throws IllegalArgumentException если какой-то фичи нет в `features`
 */
// Подавление согласовано в плане: параметров столько, сколько фич плюс функция сборки.
@Suppress("LongParameterList")
public fun <S1, S2, S3, S4, S5, S6, VS : ViewState> StrataViewModel<*, *, *, *>.viewStateOf(

/**
 * Строит состояние View из состояний семи фич. Пересчитывает его при изменении любой из них.
 *
 * @param S1 состояние первой фичи
 * @param S2 состояние второй фичи
 * @param S3 состояние третьей фичи
 * @param S4 состояние четвёртой фичи
 * @param S5 состояние пятой фичи
 * @param S6 состояние шестой фичи
 * @param S7 состояние седьмой фичи
 * @param VS состояние View
 * @param feature1 фича из `features` этой ViewModel
 * @param feature2 фича из `features` этой ViewModel
 * @param feature3 фича из `features` этой ViewModel
 * @param feature4 фича из `features` этой ViewModel
 * @param feature5 фича из `features` этой ViewModel
 * @param feature6 фича из `features` этой ViewModel
 * @param feature7 фича из `features` этой ViewModel
 * @param mapFunction по состояниям фич собирает состояние View
 * @return состояние View для `viewState`
 * @throws IllegalArgumentException если какой-то фичи нет в `features`
 */
// Подавление согласовано в плане: параметров столько, сколько фич плюс функция сборки.
@Suppress("LongParameterList")
public fun <S1, S2, S3, S4, S5, S6, S7, VS : ViewState> StrataViewModel<*, *, *, *>.viewStateOf(

/**
 * Строит состояние View из состояний восьми фич. Пересчитывает его при изменении любой из них.
 *
 * @param S1 состояние первой фичи
 * @param S2 состояние второй фичи
 * @param S3 состояние третьей фичи
 * @param S4 состояние четвёртой фичи
 * @param S5 состояние пятой фичи
 * @param S6 состояние шестой фичи
 * @param S7 состояние седьмой фичи
 * @param S8 состояние восьмой фичи
 * @param VS состояние View
 * @param feature1 фича из `features` этой ViewModel
 * @param feature2 фича из `features` этой ViewModel
 * @param feature3 фича из `features` этой ViewModel
 * @param feature4 фича из `features` этой ViewModel
 * @param feature5 фича из `features` этой ViewModel
 * @param feature6 фича из `features` этой ViewModel
 * @param feature7 фича из `features` этой ViewModel
 * @param feature8 фича из `features` этой ViewModel
 * @param mapFunction по состояниям фич собирает состояние View
 * @return состояние View для `viewState`
 * @throws IllegalArgumentException если какой-то фичи нет в `features`
 */
// Подавление согласовано в плане: параметров столько, сколько фич плюс функция сборки.
@Suppress("LongParameterList")
public fun <S1, S2, S3, S4, S5, S6, S7, S8, VS : ViewState> StrataViewModel<*, *, *, *>.viewStateOf(
```

`strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/viewmodel/VisibilityReason.kt`
```kotlin
/**
 * Почему экран скрылся или снова стал виден.
 */
public enum class VisibilityReason {

    /**
     * Переход между экранами: экран открыли, закрыли или перекрыли другим. На Android сюда относится и другая Activity
     * приложения поверх этой.
     */
    Navigation,

    /**
     * Приложение ушло в фон или вернулось. На десктопе — окно свернули или развернули.
     */
    AppForeground,

    /**
     * Android пересоздал Activity: поворот, смена темы, языка или размера окна. ViewModel остаётся прежней. На десктопе
     * не бывает.
     */
    ConfigurationChange,
```

- [x] 2. Запустить `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [x] 3. Коммит «KDoc ViewModel экрана описан по правилу»

### Задача 16: News, View и лог
- Изменить: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/` — `news/NavigationNews.kt`, `news/NoEvents.kt`, `news/Router.kt`, `news/ViewNews.kt`, `view/NoActions.kt`, `view/StrataView.kt`, `view/ViewActions.kt`, `view/ViewState.kt`, `log/LocalStrataScreenLogger.kt`, `log/StrataScreenLogger.kt` — KDoc

Тест: не применим — меняются только KDoc.

- [x] 1. Применить KDoc (формат блоков: KDoc и строка кода, перед которой он стоит; прежний KDoc заменяется, остальное не меняется):

`strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/news/NavigationNews.kt`
```kotlin
/**
 * Маркер News, по которой экран куда-то переходит. Её получает [Router.onNavigation]. У экрана один общий тип таких
 * News, обычно `sealed interface`.
 */
public interface NavigationNews
```

`strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/news/NoEvents.kt`
```kotlin
/**
 * Тип событий для экрана, у которого их нет: в ViewModel передают `eventClass = NoEvents::class`. Значений у него нет.
 */
public sealed interface NoEvents : ViewNews
```

`strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/news/Router.kt`
```kotlin
/**
 * Базовый класс навигации экрана: переводит News фич в команды навигации, а результат закрытого экрана — в действия.
 *
 * ### Когда
 * У каждого экрана на `StrataScreen` или `StrataActivity` свой Router.
 *
 * ### Как работает
 * После поворота экран создаёт новый Router. Поэтому в нём не хранят состояние, а Activity и действия экрана не
 * сохраняют в полях.
 *
 * ### Пример
 * ```
 * class SearchRouter(
 *     private val navigator: Navigator,
 *     logger: StrataScreenLogger,
 * ) : Router<SearchNavigation, SearchActions>(SearchNavigation::class, logger) {
 *
 *     override fun onNavigation(news: SearchNavigation) {
 *         when (news) {
 *             is SearchNavigation.OpenItem -> navigator.execute(Push(route = FoundItemRoute(news.id)))
 *         }
 *     }
 * }
 * ```
 *
 * @param NAV тип News для навигации
 * @param ACTIONS действия экрана
 * @param navigationClass класс [NAV]; другая [NavigationNews] — ошибка [IllegalStateException]
 * @param logger лог экрана
 */
public abstract class Router<NAV : NavigationNews, in ACTIONS>(

    /**
     * Выполняет переход по News фичи.
     *
     * @param news News одной из фич экрана
     */
    public abstract fun onNavigation(news: NAV)

    /**
     * Получает результат закрытого экрана. Вызывается, когда этот экран виден, один раз на результат. Реализация по
     * умолчанию пишет предупреждение в лог: результат никто не обработал.
     *
     * @param result результат из команды `Pop(result = …)`
     * @param actions действия экрана, в которые результат передают дальше
     */
    public open fun onResult(result: NavigationResult, actions: ACTIONS) {
```

`strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/news/ViewNews.kt`
```kotlin
/**
 * Маркер News для View: разовое событие, например снекбар. Её получает `StrataView.onEvent`, когда экран виден.
 *
 * ### Когда
 * Событие показывают один раз, и его не страшно потерять при убийстве процесса. Если страшно или оно может устареть,
 * его хранят в состоянии.
 */
public interface ViewNews
```

`strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/view/NoActions.kt`
```kotlin
/**
 * Действия для экрана, у которого их нет. ViewModel возвращает этот объект из `actions`.
 */
public data object NoActions : ViewActions
```

`strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/view/StrataView.kt`
```kotlin
/**
 * Базовый класс View экрана: рисует состояние и показывает разовые события.
 *
 * ### Когда
 * У каждого экрана на `StrataScreen` или `StrataActivity` своя View. Зависимости, например состояние снекбара, она
 * получает в конструктор.
 *
 * ### Как работает
 * View не знает о ViewModel, она видит только состояние и действия. Поэтому [Content] можно показать в превью. Строки и
 * цвета из ресурсов берут здесь, а не во ViewModel: иначе они не обновятся при смене языка или темы.
 *
 * ### Пример
 * ```
 * class SearchView : StrataView<SearchViewState, SearchEvent, SearchActions>() {
 *
 *     @Composable
 *     override fun Content(state: SearchViewState, actions: SearchActions) {
 *         SearchField(onSearchConsumer = { query -> actions.search(query) })
 *         SearchResults(state.results)
 *     }
 * }
 * ```
 *
 * @param STATE состояние View
 * @param EVENT события View
 * @param ACTIONS действия экрана
 */
public abstract class StrataView<STATE : ViewState, EVENT : ViewNews, ACTIONS : ViewActions> {

    /**
     * Рисует экран.
     *
     * @param state текущее состояние
     * @param actions что вызвать по действиям пользователя
     */
    @Composable
    public abstract fun Content(state: STATE, actions: ACTIONS)

    /**
     * Показывает событие. Следующее ждёт, пока функция не завершится. Если событие пришло, пока экран скрыт, оно
     * показывается при возврате. Реализация по умолчанию ничего не делает.
     *
     * @param event событие одной из фич экрана
     */
    public open suspend fun onEvent(event: EVENT) {

    /**
     * Подключает View к состоянию и событиям. Вызывает её хост экрана. В превью вызывают [Content].
     *
     * @param viewState состояние из ViewModel
     * @param events события из ViewModel
     * @param actions действия экрана
     */
    @Composable
    public fun Render(
```

`strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/view/ViewActions.kt`
```kotlin
/**
 * Маркер действий экрана: интерфейса с методами, которые View вызывает по действиям пользователя, например
 * `search(query)`. Обычно его реализует ViewModel. Экран без действий берёт [NoActions].
 */
public interface ViewActions
```

`strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/view/ViewState.kt`
```kotlin
/**
 * Маркер состояния View: всего, что нужно, чтобы нарисовать экран. ViewModel строит его из состояний фич через
 * `viewStateOf`. Само состояние фичи сюда не передают.
 */
public interface ViewState
```

`strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/log/LocalStrataScreenLogger.kt`
```kotlin
/**
 * Лог, в который пишут экраны. По умолчанию — лог платформы: `Log.w` с тегом `Strata` на Android, `System.err` на
 * десктопе.
 *
 * ### Когда
 * Предупреждения нужны в логе приложения. Значение задают в корне композиции, вокруг `StrataNavHost`.
 *
 * ### Пример
 * ```
 * val logger = StrataScreenLogger { message -> appLog.warn(message) }
 * CompositionLocalProvider(LocalStrataScreenLogger provides logger) {
 *     StrataNavHost(holder)
 * }
 * ```
 */
public val LocalStrataScreenLogger: ProvidableCompositionLocal<StrataScreenLogger> =
```

`strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/log/StrataScreenLogger.kt`
```kotlin
/**
 * Принимает предупреждения экрана и его фич: о том, что не роняет приложение, но похоже на ошибку в его коде. Примеры
 * — News без получателя или результат, который Router не обработал. Задаётся через [LocalStrataScreenLogger].
 */
public fun interface StrataScreenLogger {

    /**
     * Принимает одно предупреждение. Вызывается с того потока, где оно возникло.
     *
     * @param message готовый текст для разработчика
     */
    public fun warn(message: String)
```

- [x] 2. Запустить `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [x] 3. Коммит «KDoc News, View и лога экрана описан по правилу»

### Задача 17: хосты экрана; проверка модуля
- Изменить: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/host/StrataScreen.kt` — KDoc
- Изменить: `strata-screen/src/androidMain/kotlin/io/github/nakulov/strata/screen/host/` — `ActivityCloser.kt`, `StrataActivity.kt` — KDoc
- Изменить: `detekt-project.yml` — `strata-screen` в списке `documentedModules`

Тест — проверка detekt для всего модуля.

- [ ] 1. Применить KDoc (формат блоков: KDoc и строка кода, перед которой он стоит; прежний KDoc заменяется, остальное не меняется):

`strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/host/StrataScreen.kt`
```kotlin
/**
 * Базовый класс экрана: создаёт и связывает ViewModel, Router и View.
 *
 * ### Когда
 * Экран открывается навигацией Strata. Для целой Activity есть `StrataActivity`.
 *
 * ### Как работает
 * ViewModel живёт, пока экран есть в стеке. Экран сообщает ей о видимости, а Router передаёт результат закрытого
 * экрана. При регистрации экран создают в `remember`, иначе при перерисовке родителя View потеряет своё состояние.
 *
 * ### Пример
 * ```
 * class SearchScreen(
 *     private val repository: SearchRepository,
 * ) : StrataScreen<SearchViewState, SearchEvent, SearchActions, SearchRouter, SearchViewModel>(
 *     viewModelClass = SearchViewModel::class,
 * ) {
 *
 *     override val view = SearchView()
 *     override fun createViewModel(): SearchViewModel = SearchViewModel(SearchFeature(SearchActor(repository)))
 *     override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): SearchRouter {
 *         return SearchRouter(navigator, logger)
 *     }
 * }
 *
 * screen<SearchRoute> { _ -> remember { SearchScreen(repository) }.Content() }
 * ```
 *
 * @param STATE состояние View
 * @param EVENT события View
 * @param ACTIONS действия экрана
 * @param ROUTER Router экрана
 * @param VM ViewModel экрана
 * @param viewModelClass класс [VM]: по нему ViewModel находят в хранилище
 */
public abstract class StrataScreen<

    /**
     * View экрана. Одна на всю жизнь объекта экрана.
     */
    public abstract val view: StrataView<STATE, EVENT, ACTIONS>

    /**
     * Создаёт ViewModel вместе с фичами. Вызывается один раз, пока экран есть в стеке. Поворот её не пересоздаёт.
     *
     * @return новая ViewModel
     */
    public abstract fun createViewModel(): VM

    /**
     * Создаёт Router. Вызывается заново после поворота и каждый раз, когда экран снова появляется в композиции.
     *
     * @param navigator навигация этого экрана
     * @param logger лог экрана из `LocalStrataScreenLogger`
     * @return новый Router
     */
    public abstract fun createRouter(navigator: Navigator, logger: StrataScreenLogger): ROUTER

    /**
     * Рисует экран. Вызывается там, где экран зарегистрирован, внутри `StrataNavHost`.
     */
    @OptIn(StrataScreenHostApi::class)
```

`strata-screen/src/androidMain/kotlin/io/github/nakulov/strata/screen/host/ActivityCloser.kt`
```kotlin
/**
 * Закрывает Activity из её Router.
 *
 * ### Когда
 * Activity открыли ради результата, например оплаты. Объект приходит в `StrataActivity.createRouter`.
 *
 * ### Как работает
 * После поворота Activity новая, и Router вместе с этим объектом создаётся заново.
 */
public class ActivityCloser internal constructor(

    /**
     * Закрывает Activity без результата. Открывшая Activity получает `RESULT_CANCELED`.
     */
    public fun close() {

    /**
     * Закрывает Activity с результатом. Открывшая Activity получает `RESULT_OK`.
     *
     * @param resultIntent данные результата; их формат задаёт приложение, обычно в `ActivityResultContract`
     */
    public fun close(resultIntent: Intent) {
```

`strata-screen/src/androidMain/kotlin/io/github/nakulov/strata/screen/host/StrataActivity.kt`
```kotlin
/**
 * Базовый класс Activity: создаёт навигацию, ViewModel, Router и View и связывает их.
 *
 * ### Когда
 * У Activity есть своя логика поверх экранов: вход в аккаунт, общая ошибка. Для отдельного экрана есть `StrataScreen`.
 *
 * ### Как работает
 * Всё связано до первой отрисовки, поэтому News работают сразу. Стек экранов View рисует сама через `StrataNavHost`.
 * Router отправляет команды в корневой стек.
 *
 * ### Пример
 * ```
 * class MainActivity :
 *     StrataActivity<MainViewState, NoEvents, MainActions, MainRouter, MainViewModel>(MainViewModel::class) {
 *
 *     override val screens = createAppScreens()
 *     override val startRoute = SearchRoute
 *
 *     override fun createViewModel(): MainViewModel = MainViewModel(createSessionFeature())
 *     override fun createRouter(
 *         holder: NavigationHolder,
 *         closer: ActivityCloser,
 *         logger: StrataScreenLogger,
 *     ): MainRouter = MainRouter(holder, logger)
 *     override fun createView(holder: NavigationHolder): MainView = MainView(holder)
 * }
 * ```
 *
 * @param STATE состояние View
 * @param EVENT события View
 * @param ACTIONS действия Activity
 * @param ROUTER Router Activity
 * @param VM ViewModel Activity
 * @param viewModelClass класс [VM]: по нему ViewModel находят в хранилище
 */
public abstract class StrataActivity<

    /**
     * Лог Activity и всех экранов её стека. По умолчанию — `Log.w` с тегом `Strata`.
     */
    protected open val screenLogger: StrataScreenLogger = createPlatformLogger()

    /**
     * Экраны, которые можно открыть в этой Activity.
     */
    protected abstract val screens: Screens

    /**
     * Маршрут первого экрана. Не используется, если стек восстановлен после поворота или убийства процесса.
     */
    protected abstract val startRoute: Route

    /**
     * Действия Activity для кода вне View, например для колбэка Activity Result API. Доступны после `onCreate`.
     */
    protected val actions: ACTIONS

    /**
     * Создаёт ViewModel вместе с фичами. Поворот её не пересоздаёт.
     *
     * @return новая ViewModel
     */
    protected abstract fun createViewModel(): VM

    /**
     * Создаёт Router. Вызывается в каждом `onCreate`, в том числе после поворота.
     *
     * @param holder навигация Activity: команды идут в корневой стек
     * @param closer закрывает эту Activity
     * @param logger лог из [screenLogger]
     * @return новый Router
     */
    protected abstract fun createRouter(

    /**
     * Создаёт View. Вызывается в каждом `onCreate`, в том числе после поворота.
     *
     * @param holder навигация Activity; View передаёт её в `StrataNavHost`, чтобы нарисовать стек
     * @return новая View
     */
    protected abstract fun createView(holder: NavigationHolder): StrataView<STATE, EVENT, ACTIONS>

    /**
     * Вызывается в конце `onCreate`, когда всё связано и показано. Место для своей настройки, например
     * `enableEdgeToEdge()`: сам `onCreate` переопределить нельзя.
     *
     * @param savedInstanceState сохранённое состояние Activity; `null` — Activity создана впервые
     */
    protected open fun onActivityCreated(savedInstanceState: Bundle?) {
```

- [ ] 2. В `detekt-project.yml` добавить модуль в список `documentedModules` после `strata-navigation-test`:

```yaml
      - '**/strata-screen/src/*Main/**'
```

- [ ] 3. Запустить `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [ ] 4. Коммит «KDoc strata-screen описан по правилу, его наличие проверяет detekt»

### Приёмка
- [ ] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: `strata-screen` в списке `documentedModules`, находок правил `comments` нет ни в `detektMainDesktop`, ни в `detektMainAndroid`
- [ ] Крайние случаи обработаны: у методов жизненного цикла ViewModel описано, когда и сколько раз они вызываются

## PR 7: `strata-screen-test` описан, проверка действует на всех модулях
**Объём:** 3 файла `strata-screen-test` — KDoc; `detekt-project.yml` — последний модуль в списке; ≈ 4 файла

### Задача 18: сценарий экрана; проверка модуля
- Изменить: `strata-screen-test/src/commonMain/kotlin/io/github/nakulov/strata/screen/test/` — `RunScreenTest.kt`, `ScreenSnapshot.kt`, `ScreenTestScope.kt` — KDoc
- Изменить: `detekt-project.yml` — `strata-screen-test` в списке `documentedModules`

Тест — проверка detekt для всего модуля.

- [ ] 1. Применить KDoc (формат блоков: KDoc и строка кода, перед которой он стоит; прежний KDoc заменяется, остальное не меняется):

`strata-screen-test/src/commonMain/kotlin/io/github/nakulov/strata/screen/test/RunScreenTest.kt`
```kotlin
/**
 * Выполняет сценарий экрана без Compose и возвращает то, что увидела бы View.
 *
 * ### Когда
 * Тест проверяет ViewModel вместе с настоящими фичами и Router. Навигацию проверяют по командам `RecordingNavigator`
 * из `strata-navigation-test`.
 *
 * ### Как работает
 * На время сценария `Dispatchers.Main` заменён тестовым. Поэтому ViewModel создаёт сам сценарий, а не тест заранее.
 *
 * ### Пример
 * ```
 * val snapshot = runScreenTest(
 *     router = SearchRouter(navigator, logger),
 *     logger = logger,
 *     viewModelSupplier = { SearchViewModel(SearchFeature(repository)) },
 * ) {
 *     create()
 *     visible()
 *     viewModel.search(query = "kotlin")
 * }
 * snapshot.viewState shouldBe expectedState
 * ```
 *
 * @param STATE состояние View
 * @param EVENT события View
 * @param ACTIONS действия экрана
 * @param ROUTER Router экрана
 * @param VM ViewModel экрана
 * @param router Router, который получает News навигации
 * @param logger лог экрана; обычно мок
 * @param viewModelSupplier создаёт ViewModel с новыми фичами; вызывается ещё раз при `saveAndRecreate`
 * @param scenarioConsumer шаги сценария
 * @return состояние View и все её события к концу сценария
 */
@OptIn(ExperimentalCoroutinesApi::class)
```

`strata-screen-test/src/commonMain/kotlin/io/github/nakulov/strata/screen/test/ScreenSnapshot.kt`
```kotlin
/**
 * Что View увидела к концу сценария [runScreenTest].
 *
 * @param STATE состояние View
 * @param EVENT события View
 * @property viewState последнее состояние
 * @property events все события по порядку с начала сценария, включая события до `saveAndRecreate`
 */
public data class ScreenSnapshot<STATE : ViewState, EVENT : ViewNews>(
```

`strata-screen-test/src/commonMain/kotlin/io/github/nakulov/strata/screen/test/ScreenTestScope.kt`
```kotlin
/**
 * Шаги сценария [runScreenTest]: повторяют то, что с экраном делает `StrataScreen`.
 *
 * ### Как работает
 * Сценарий начинают с [create]: до него фичи не запущены. Дальше вызывают действия [viewModel] и меняют видимость.
 *
 * ### Пример
 * ```
 * create()
 * visible()
 * viewModel.search(query = "kotlin")
 * saveAndRecreate()
 * ```
 *
 * @param STATE состояние View
 * @param EVENT события View
 * @param ACTIONS действия экрана
 * @param ROUTER Router экрана
 * @param VM ViewModel экрана
 * @param router Router, который получает News навигации
 * @param logger лог экрана
 * @param viewModelSupplier создаёт ViewModel
 * @param scope scope теста
 */
@OptIn(ExperimentalCoroutinesApi::class, StrataScreenHostApi::class)

    /**
     * ViewModel экрана. После [saveAndRecreate] здесь новая, прежнюю не используют.
     */
    public var viewModel: VM = viewModelSupplier()

    /**
     * Открывает экран: запускает фичи и вызывает `onCreate` у ViewModel.
     */
    public fun create() {

    /**
     * Показывает экран: вызывает `onVisible` с причиной, по которой он был скрыт.
     */
    public fun visible() {

    /**
     * Скрывает экран: вызывает `onHidden`. Ничего не делает, если экран не показан.
     *
     * @param reason почему экран скрылся
     */
    public fun hidden(reason: VisibilityReason) {

    /**
     * Имитирует убийство процесса: сохраняет фичи, создаёт новую ViewModel, восстанавливает фичи и вызывает `onCreate`.
     * Экран после этого скрыт, показывает его [visible].
     *
     * На Android сохранению нужен настоящий `Bundle`, поэтому такой тест запускают на десктопе или с Robolectric.
     */
    public fun saveAndRecreate() {
```

- [ ] 2. В `detekt-project.yml` добавить модуль в список `documentedModules` после `strata-screen`:

```yaml
      - '**/strata-screen-test/src/*Main/**'
```

- [ ] 3. Запустить `./gradlew :strata-screen-test:check` — `BUILD SUCCESSFUL`
- [ ] 4. Коммит «KDoc strata-screen-test описан по правилу, его наличие проверяет detekt»

### Приёмка
- [ ] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: в списке `documentedModules` все 8 модулей `strata-*`
- [ ] Крайние случаи обработаны: сборка падает на новом публичном объявлении без KDoc и на KDoc, где описана часть параметров
- [ ] Критерии цели из «Обзора» — по пунктам
- [ ] Документация: `docs/project/kdoc.md` совпадает с тем, что проверяет `detekt-project.yml`

## Открыто
- нет

## После завершения
- Завести в Backlog задачу: своё правило detekt для KDoc без `@param` у объявления с параметрами. Готовые правила такой KDoc пропускают.
- Ручная проверка: в IDE навести курсор на `Actor.on`, `StrataNavHost`, `StrataViewModel` — разделы, пример и параметры читаются без перехода в исходник.
