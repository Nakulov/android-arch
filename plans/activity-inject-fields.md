# Activity получает свои зависимости через @Inject

**Цель:** Activity на `InjectedActivity` получает объекты из графа полями с `@Inject`, и к `startRoute` они уже заполнены.
**Архитектура:** компонент Activity, который создаёт `strata-dagger-ksp`, отдаёт `MembersInjector` этой Activity. `InjectedActivity` вызывает его сама в каждом `onCreate`, когда впервые берёт части из графа. Поля, в том числе базовых классов, ищет Dagger.
**Стек:** Kotlin, Dagger 2.61 (`MembersInjector`), KSP и KotlinPoet, Kotest с KotestKit, MockK.

---

## Ограничения
- Не трогать: `sample/dagger/` — ни одной Activity магазина объект из графа не нужен; поле туда ставится только на время ручной проверки и в коммит не входит
- Не трогать: `strata-screen/` — у `StrataActivity` без `InjectedActivity` графа нет
- Своих проверок полей в процессоре нет: ошибки сборки показывает Dagger, их тексты не проверяем
- Не входит: разбор ссылок и `onNewIntent` (#37), R8 (#278)
- Настройки эмулятора менять только с разрешения пользователя

## Обзор
- Что реализуется: поля с `@Inject` в Activity с `@ActivityEntry` и в её базовых классах.
- Какую проблему решает, что даёт: Activity создаёт Android, поэтому конструктора с `@Inject` у неё нет. Сейчас первый экран из другого модуля или разбор ссылки приходится доставать из графа руками через `application`.
- Как встраивается: ещё одна функция в `ActivityComponent` и один вызов в `InjectedActivity`. Пользователю новый API не нужен, хватает `@Inject`.
- Критерии цели:
  - поля самой Activity и её базовых классов заполнены до `startRoute`, в том числе после поворота;
  - Activity без полей собирается и работает как раньше;
  - Activity получает полем контракт из модуля, который видит только через граф;
  - README и KDoc говорят, когда поля пустые и какие ошибки возможны.

## Контекст
- Задействованные файлы (`…/activity/` в `strata-dagger` — `strata-dagger/src/androidMain/kotlin/io/github/nakulov/strata/dagger/activity/`):
  - `…/activity/ActivityComponent.kt:17` — интерфейс компонента Activity, от него наследует созданный код
  - `…/activity/RetainedActivity.kt:14` — экраны и компонент, которые переживают поворот
  - `…/activity/InjectedActivity.kt:75` — `retained by lazy`, первое обращение к графу
  - `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/activity/ActivityFile.kt:88` — `createComponent`, создаёт компонент Activity
  - `strata-screen/src/androidMain/kotlin/io/github/nakulov/strata/screen/host/StrataActivity.kt` — `onCreate`: `navigationHolder(this, screens, startRoute)`, `screens` читается раньше `startRoute`
- Паттерны: Router и View `RetainedActivity` создаёт заново на каждый вызов и не хранит; `inject` устроен так же.
- Зависимости: новых нет. `dagger.MembersInjector` приходит с `api(libs.dagger)`.
- Проверено на копии (2026-12-29): `check` модулей `strata-dagger` и `strata-dagger-ksp` и сборка магазина зелёные и после задачи 1, и после задачи 3; `strata-dagger-gradle-test:check` зелёный с полем в `LaunchActivity` без правки `app-android/build.gradle.kts`; новая спека на старом коде падает. Запуск на устройстве, `./gradlew build` целиком и магазин на артефактах не проверялись.

## Структура файлов
Новых файлов и пакетов нет.

Компонент Activity отдаёт то, что заполняет её поля:
- Изменить: `strata-dagger/src/androidMain/kotlin/io/github/nakulov/strata/dagger/activity/ActivityComponent.kt:17` — параметр типа `ACTIVITY`; вход: `getMembersInjector(): MembersInjector<ACTIVITY>`
- Изменить: `strata-dagger/src/androidMain/kotlin/io/github/nakulov/strata/dagger/activity/ActivityComponentFactory.kt:17` — четвёртый параметр типа в результате
- Изменить: `strata-dagger/src/androidHostTest/kotlin/io/github/nakulov/strata/dagger/activity/ActivityFactoriesSpec.kt:38` — тип мока
- Изменить: `strata-dagger/api/android/strata-dagger.api` — снимок публичного API, порождает команда
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/activity/ActivityFile.kt:94` — компонент называет класс Activity
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/activity/ActivityEntriesSpec.kt`, `ActivityEntriesSpecData.kt` — Activity с полем и с полем в базовом классе

Activity заполняет свои поля:
- Изменить: `strata-dagger/src/androidMain/kotlin/io/github/nakulov/strata/dagger/activity/RetainedActivity.kt:14` — вход: `inject(activity: ACTIVITY)`
- Изменить: `strata-dagger/src/androidHostTest/kotlin/io/github/nakulov/strata/dagger/activity/RetainedActivitySpec.kt` — заполнение до поворота и после
- Изменить: `strata-dagger/src/androidMain/kotlin/io/github/nakulov/strata/dagger/activity/ActivityFactories.kt:39` — четвёртый параметр типа в результате
- Изменить: `strata-dagger/src/androidMain/kotlin/io/github/nakulov/strata/dagger/activity/InjectedActivity.kt:75` — вызов `inject(this)`, KDoc

Проверка на проекте пользователя (`strata-dagger-gradle-test/project/app-android/src/main/kotlin/user/app/`):
- Изменить: `LaunchActivity.kt:19` — контракт другого модуля приходит полем
- Изменить: `CreateStartRoute.kt:9` — маршрут из переданного контракта

Документация:
- Изменить: `strata-dagger/README.md:286` — поля Activity, ошибки сборки и запуска

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — поля с `@Inject`, которые заполняет `InjectedActivity`.
- Решения:
  - Заполнение — внутри `retained by lazy`, сразу после получения компонента. `onCreate` читает `screens` раньше `startRoute`, поэтому к `startRoute` поля готовы, а у новой Activity после поворота `lazy` свой, и поля заполняются снова.
  - `RetainedActivity` саму Activity не хранит: он переживает поворот и удержал бы старую.
  - У `ActivityComponent` четвёртый параметр типа `ACTIVITY`, а не `MembersInjector<*>`: `getMembersInjector()` созданный компонент наследует от `ActivityComponent`, отдельной функции в созданном коде не нужно, и нового `@Suppress` тоже. Уже существующее приведение типа в `InjectedActivity` остаётся одно.
  - `getMembersInjector()` есть у каждой Activity, даже без полей: для класса без `@Inject` Dagger отдаёт пустой `MembersInjector`.
- Как вписывается в систему: поле видит то же, что ViewModel Activity: общие объекты стека, модули из `@ActivityEntry`, данные `createParams`. Навигацию, `ActivityCloser` и `StackSlot` поле не получит, они есть только у Router и View.
- Обратная совместимость: не нужна. `ActivityComponent` помечен `@StrataDaggerGeneratedApi`, его реализует только созданный код, а версии `strata-dagger` и `strata-dagger-ksp` выходят вместе.
- Отклонено: первый маршрут выбирает отдельный класс, названный в `@ActivityEntry`, — решает только `startRoute` и даёт два способа задать первый маршрут.

## Технические детали
- Порядок в `onCreate`: `screens` → стек, `createParams`, компонент → `inject(this)` (сначала поля базовых классов) → `startRoute` → ViewModel, Router, View → `onActivityCreated`.
- После поворота `createParams` не вызывается, компонент прежний. Объект без scope в поле новый, `@ScreenScope`, `@StackScope` и `@Singleton` — прежний.
- Созданный код: `internal interface MainActivityEntryComponent : ActivityComponent<MainView, MainViewModel, MainRouter, MainActivity>`.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: Activity получает объекты из графа полями с `@Inject`
  - [x] Задача 1: Компонент Activity отдаёт то, что заполняет её поля
  - [x] Задача 2: InjectedActivity заполняет поля до startRoute
  - [ ] Задача 3: Activity проверочного проекта получает контракт полем
  - [ ] Задача 4: README описывает поля Activity
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- ручная проверка запуска и поворота на магазине
- проверка магазина на опубликованных артефактах

## PR 1: Activity получает объекты из графа полями с `@Inject`
**Объём:** `strata-dagger` — компонент, заполнение, спеки, снимок API, README; `strata-dagger-ksp` — созданный код и спека; `strata-dagger-gradle-test` — Activity с полем; ≈ 14 файлов

### Задача 1: Компонент Activity отдаёт то, что заполняет её поля
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/activity/ActivityEntriesSpec.kt:16` — имена случаев с полем
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/activity/ActivityEntriesSpecData.kt:44` — ожидаемый код и поля в примерах
- Изменить: `strata-dagger/src/androidMain/kotlin/io/github/nakulov/strata/dagger/activity/ActivityComponent.kt` — `ACTIVITY` и `getMembersInjector()`
- Изменить: `strata-dagger/src/androidMain/kotlin/io/github/nakulov/strata/dagger/activity/ActivityComponentFactory.kt:17` — тип результата
- Изменить: `strata-dagger/src/androidMain/kotlin/io/github/nakulov/strata/dagger/activity/RetainedActivity.kt:16` — тип компонента
- Изменить: `strata-dagger/src/androidHostTest/kotlin/io/github/nakulov/strata/dagger/activity/ActivityFactoriesSpec.kt:38`, `RetainedActivitySpec.kt:41` — типы моков
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/activity/ActivityFile.kt:94` — четвёртый аргумент типа
- Изменить: `strata-dagger/api/android/strata-dagger.api` — порождённый

- [x] 1. Падающий тест: Activity с полем и с полем в базовом классе собираются, а их компонент называет класс Activity. Activity без полей — прежний случай «без данных и переходов».

  `ActivityEntriesSpec.kt`, первый и третий случаи первого `withGivens`:
  ```kotlin
        case(
            arg1 = "с данными, своим Router, модулем и полем",
            arg2 = makeFullActivity(),
            arg3 = FULL_ACTIVITY_CODE,
        ),
  ```
  ```kotlin
        // Типы частей и данных называют базовые классы, поле — тоже у базового, а сам наследник пуст.
        case(
            arg1 = "через свои базовые классы с полем и typealias",
            arg2 = makeInheritedActivity(),
            arg3 = FULL_ACTIVITY_CODE,
        ),
  ```
  `ActivityEntriesSpecData.kt`, в `FULL_ACTIVITY_CODE` и в `PLAIN_ACTIVITY_CODE`:
  ```kotlin
  internal interface MainActivityEntryComponent : ActivityComponent<MainView, MainViewModel, MainRouter, MainActivity> {
  ```
  ```kotlin
  internal interface MainActivityEntryComponent : ActivityComponent<MainView, MainViewModel, NoNavigationRouter, MainActivity> {
  ```
  `ActivityEntriesSpecData.kt`, в `makeFullActivity()` и в `makeInheritedActivity()`; `String` отдаёт `TitleModule` из `FULL_PARTS`:
  ```kotlin
        @ActivityEntry(modules = [TitleModule::class])
        internal class MainActivity : $ACTIVITY_BASE {
            @Inject
            lateinit var title: String
            $START_ROUTE
            $CREATE_PARAMS
        }""",
  ```
  ```kotlin
        abstract class QueryActivity : ParamsActivity<MainParams, MainView>() {
            @Inject
            lateinit var title: String
            $CREATE_PARAMS
        }
  ```
- [x] 2. Запустить `./gradlew :strata-dagger-ksp:test --tests '*ActivityEntriesSpec*'` — падает случай «текст модуля»: ожидался `ActivityComponent<MainView, MainViewModel, MainRouter, MainActivity>`, получен `ActivityComponent<MainView, MainViewModel, MainRouter>`
- [x] 3. Минимальный код: компонент отдаёт `MembersInjector` своей Activity.

  `ActivityComponent.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.dagger.activity

  import dagger.MembersInjector
  import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi

  /**
   * Компонент Dagger одной Activity. От него наследует компонент, который создаёт `strata-dagger-ksp`.
   *
   * ### Как работает
   * Компонент живёт вместе с ViewModel Activity. Router и View он сам не хранит, а отдаёт их фабрики: в каждом `onCreate`
   * они новые.
   *
   * @param V View Activity
   * @param VM ViewModel Activity
   * @param ROUTER Router Activity
   * @param ACTIVITY сама Activity
   */
  @StrataDaggerGeneratedApi
  public interface ActivityComponent<V, VM, ROUTER, ACTIVITY> {

      /**
       * Создаёт ViewModel. Activity вызывает его один раз, поворот его не повторяет.
       *
       * @return новая ViewModel
       */
      public fun createViewModel(): VM

      /**
       * Отдаёт фабрику Router.
       *
       * @return фабрика Router
       */
      public fun getRouterFactory(): ActivityRouterFactory<ROUTER>

      /**
       * Отдаёт фабрику View.
       *
       * @return фабрика View
       */
      public fun getViewFactory(): ActivityViewFactory<V>

      /**
       * Отдаёт объект, который заполняет поля Activity с `@Inject`.
       *
       * @return заполняет поля самой Activity и её базовых классов
       */
      public fun getMembersInjector(): MembersInjector<ACTIVITY>
  }
  ```
  `ActivityComponentFactory.kt`:
  ```kotlin
      public fun create(params: Any): ActivityComponent<*, *, *, *>
  ```
  `RetainedActivity.kt`, параметр конструктора (класс Activity ему понадобится в задаче 2):
  ```kotlin
      private val component: ActivityComponent<V, VM, ROUTER, *>,
  ```
  `ActivityFactoriesSpec.kt`:
  ```kotlin
      val activityComponent = mockk<ActivityComponent<*, *, *, *>> {
  ```
  `RetainedActivitySpec.kt`:
  ```kotlin
      val component = mockk<ActivityComponent<String, String, String, String>> {
  ```
  `ActivityFile.kt`, в `createComponent`:
  ```kotlin
      val activityComponent = StrataNames.activityComponent
          .parameterizedBy(
              entry.view,
              entry.viewModel,
              entry.router,
              entry.activity,
          )
  ```
- [x] 4. Запустить `./gradlew :strata-dagger:updateKotlinAbi` — `BUILD SUCCESSFUL`; в `strata-dagger/api/android/strata-dagger.api` добавилась одна строка: `public abstract fun getMembersInjector ()Ldagger/MembersInjector;`
- [x] 5. Запустить `./gradlew :strata-dagger-ksp:test --tests '*ActivityEntriesSpec*'` — `BUILD SUCCESSFUL`
- [x] 6. Запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check --parallel` — `BUILD SUCCESSFUL`
- [x] 7. Коммит — тест, код и `strata-dagger.api` вместе

### Задача 2: InjectedActivity заполняет поля до startRoute
- Изменить: `strata-dagger/src/androidHostTest/kotlin/io/github/nakulov/strata/dagger/activity/RetainedActivitySpec.kt` — заполнение до поворота и после
- Изменить: `strata-dagger/src/androidMain/kotlin/io/github/nakulov/strata/dagger/activity/RetainedActivity.kt:14` — `inject(activity)`
- Изменить: `strata-dagger/src/androidMain/kotlin/io/github/nakulov/strata/dagger/activity/ActivityFactories.kt:39` — тип результата
- Изменить: `strata-dagger/src/androidMain/kotlin/io/github/nakulov/strata/dagger/activity/InjectedActivity.kt:75` — вызов `inject(this)`, KDoc

Новый код: функции `inject` ещё нет, поэтому красного прогона нет. `InjectedActivity` исключена из покрытия (`strata-dagger/build.gradle.kts`), место вызова проверяется вручную, см. «После завершения».

- [x] 1. Тест: поля заполняются и у первой Activity, и у новой после поворота.

  `RetainedActivitySpec.kt`, к импортам:
  ```kotlin
  import dagger.MembersInjector
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.mockk.verifySequence
  ```
  К константам файла, первыми:
  ```kotlin
  private const val FIRST_ACTIVITY = "Activity до поворота"
  private const val SECOND_ACTIVITY = "Activity после поворота"
  ```
  Мок, компонент и новый случай сразу после `retained`:
  ```kotlin
      val membersInjector = mockk<MembersInjector<String>>(relaxUnitFun = true)
      val component = mockk<ActivityComponent<String, String, String, String>> {
          every { getRouterFactory() } returns routerFactory
          every { getViewFactory() } returns viewFactory
          every { getMembersInjector() } returns membersInjector
      }
      val retained = RetainedActivity(Screens(emptySet()), component)

      given(name = "поля Activity заполнены до поворота и после") {
          `when` {
              retained.inject(FIRST_ACTIVITY)
              retained.inject(SECOND_ACTIVITY)
              then {
                  verifySequence {
                      membersInjector.injectMembers(FIRST_ACTIVITY)
                      membersInjector.injectMembers(SECOND_ACTIVITY)
                  }
              }
          }
      }
  ```
- [x] 2. Минимальный код: `RetainedActivity` передаёт Activity в `MembersInjector`, `InjectedActivity` вызывает его при первом обращении к графу.

  `RetainedActivity.kt`, объявление и первая функция:
  ```kotlin
  internal class RetainedActivity<V, VM, ROUTER, ACTIVITY>(
      val screens: Screens,
      private val component: ActivityComponent<V, VM, ROUTER, ACTIVITY>,
  ) : ViewModel() {

      // Саму Activity здесь не сохраняем: после поворота осталась бы старая.
      fun inject(activity: ACTIVITY) {
          component.getMembersInjector()
              .injectMembers(activity)
      }
  ```
  `ActivityFactories.kt`, результат `getOrCreate`:
  ```kotlin
      ): RetainedActivity<*, *, *, *> {
  ```
  `InjectedActivity.kt`, свойство `retained` (`@Suppress` прежний, нового нет):
  ```kotlin
      // Не раньше onCreate: в конструкторе у Activity ещё нет ни Application, ни Intent. Типы сверил процессор: компонент
      // создан по типам этого же класса. onCreate читает screens раньше startRoute, поэтому поля к нему уже заполнены.
      @Suppress("UNCHECKED_CAST")
      private val retained by lazy {
          val factories = getActivityFactories(application)
          val parts = factories.getOrCreate(activityClass = javaClass, owner = this) { createParams(intent) }
          val typedParts = parts as RetainedActivity<V, VM, ROUTER, InjectedActivity<*, *, *, *, *, *>>
          typedParts.inject(this)
          typedParts
      }
  ```
  `InjectedActivity.kt`, KDoc класса: абзац после слов «у ViewModel они удержали бы старую Activity после поворота.»:
  ```kotlin
   *
   * Сама Activity получает объекты из графа полями с `@Inject`: её создаёт Android, а не Dagger. Поля, в том числе
   * базовых классов, заполняются в каждом `onCreate` до [startRoute]. Поэтому [startRoute], которому нужно поле, пишут
   * через `get()` или `by lazy`: обычный `val` вычисляется раньше, и приложение упадёт.
  ```
  `InjectedActivity.kt`, KDoc класса, в примере вместо `override val startRoute: Route = SearchRoute`:
  ```kotlin
   *     override val startRoute: Route
   *         get() = search.createRoute()
   *
   *     @Inject
   *     lateinit var search: SearchContract
  ```
  `InjectedActivity.kt`, KDoc `createParams`: абзац после слов «его передают через `actions`.»:
  ```kotlin
       *
       * Поля Activity с `@Inject` здесь ещё пустые: они заполняются из графа, которому нужны эти данные.
  ```
- [x] 3. Запустить `./gradlew :strata-dagger:testAndroidHostTest --tests '*RetainedActivitySpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-dagger:check` — `BUILD SUCCESSFUL`; снимок API после задачи 1 не меняется
- [x] 5. Коммит — тест и код вместе

### Задача 3: Activity проверочного проекта получает контракт полем
- Изменить: `strata-dagger-gradle-test/project/app-android/src/main/kotlin/user/app/CreateStartRoute.kt` — контракт параметром
- Изменить: `strata-dagger-gradle-test/project/app-android/src/main/kotlin/user/app/LaunchActivity.kt` — поле и `startRoute` через `get()`

Проверочный проект сам и есть тест: его собирает `UserProjectSpec`, случай «приложения и тест модуля экранов». Граф соберётся, только если Dagger нашёл контракт для поля. `app-android/build.gradle.kts` не меняется: `search-api` приложению открывает плагин `.app`.

- [ ] 1. Проверочный проект: первый маршрут Activity даёт контракт из `search-api`.

  `CreateStartRoute.kt` целиком:
  ```kotlin
  package user.app

  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.contract.ScreenContract
  import io.github.nakulov.strata.navigation.contract.createRoute

  // createRoute() — функция верхнего уровня из библиотеки Android: приложение должно её видеть.
  internal fun createStartRoute(contract: ScreenContract<Unit>): Route {
      return contract.createRoute()
  }
  ```
  `LaunchActivity.kt` целиком:
  ```kotlin
  package user.app

  import io.github.nakulov.strata.dagger.activity.ActivityEntry
  import io.github.nakulov.strata.dagger.activity.InjectedActivity
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.news.NoNavigationRouter
  import io.github.nakulov.strata.screen.view.NoActions
  import user.home.launch.viewmodel.LaunchViewModel
  import user.search.api.SearchContract
  import user.shared.PlainView
  import user.shared.PlainViewState
  import javax.inject.Inject

  @ActivityEntry
  class LaunchActivity :
      InjectedActivity<PlainViewState, NoEvents, NoActions, NoNavigationRouter, PlainView, LaunchViewModel>(
          LaunchViewModel::class,
      ) {

      override val startRoute: Route
          get() = createStartRoute(search)

      // Первый экран — из другого модуля. Activity создаёт Android, поэтому контракт она получает полем.
      @Inject
      lateinit var search: SearchContract
  }
  ```
- [ ] 2. Запустить `./gradlew :strata-dagger-gradle-test:test --tests '*UserProjectSpec*'` — `BUILD SUCCESSFUL`
- [ ] 3. Запустить `./gradlew :strata-dagger-gradle-test:check` — `BUILD SUCCESSFUL`
- [ ] 4. Коммит

### Задача 4: README описывает поля Activity
- Изменить: `strata-dagger/README.md:296` — подраздел раздела «Activity»
- Изменить: `strata-dagger/README.md:424` — две ошибки сборки
- Изменить: `strata-dagger/README.md:450` — ошибка запуска

Тест: не применим — текст. Проверки языка — тоже.

- [ ] 1. Раздел «Activity»: после пункта «Саму Activity в данные не клади: после поворота она осталась бы в памяти.» добавить:
  ````markdown

  Саму Activity создаёт Android, поэтому свои объекты из графа она получает не через конструктор, а полями. Например,
  контракт, если первый экран лежит в другом модуле:

  ```kotlin
  @ActivityEntry
  class SearchActivity :
      InjectedActivity<SearchViewState, NoEvents, SearchActions, SearchRouter, SearchView, SearchViewModel>(
          SearchViewModel::class,
      ) {

      override val startRoute: Route
          get() = search.createRoute()

      @Inject
      lateinit var search: SearchContract
  }
  ```

  - Поля, в том числе базовых классов, заполняются в каждом `onCreate` до `startRoute`. В `onNewIntent` они уже готовы.
  - Маршрут берётся из поля — пиши `startRoute` через `get()` или `by lazy`: обычный `val` вычисляется раньше.
  - В `createParams` поля ещё пустые: графу сначала нужны эти данные.
  - После поворота поля получает новая Activity. Объект без scope создаётся заново, а с `@ScreenScope`, `@StackScope` или
    `@Singleton` остаётся прежним. Саму Activity такому объекту не отдавай: после поворота старая осталась бы в памяти.
  ````
- [ ] 2. Раздел «Ошибки сборки», таблица: после строки «`Тип в объявлении Activity не найден`» добавить:
  ```markdown
  | `Dagger does not support injection into private fields` | убери `private` у поля Activity с `@Inject`                       |
  | `ActivityCloser cannot be provided without an @Inject constructor` | убери поле: навигацию и `ActivityCloser` получает Router, `StackSlot` — View |
  ```
- [ ] 3. Раздел «Ошибки сборки», список «ошибка появится только при запуске, если»: после пункта «модуль с Activity не подключён к приложению;» добавить:
  ```markdown
  - к полю Activity с `@Inject` обратились раньше времени: в `createParams`, в обычном `val` или без `InjectedActivity` —
    `UninitializedPropertyAccessException`;
  ```
- [ ] 4. Коммит

### Приёмка
- [ ] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: `LaunchActivity` проверочного проекта получает контракт полем
- [ ] Крайние случаи обработаны: Activity без полей, поле в базовом классе, вторая Activity после поворота
- [ ] В диффе нет файлов `sample/dagger/` и `strata-screen/`
- [ ] Критерии цели из «Обзора» — по пунктам; порядок заполнения на устройстве — в «После завершения»
- [ ] Документация: `strata-dagger/README.md`, KDoc `InjectedActivity` и `ActivityComponent`

## Открыто
- Нет

## После завершения
До слияния, запускает пользователь или сессия с его разрешения:
- Ручная проверка: заполнение полей при запуске и после поворота.
  1. В `sample/dagger/app-android/src/main/kotlin/io/github/nakulov/strata/sample/dagger/app/android/LaunchActivity.kt` временно заменить `startRoute` и добавить импорты `io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage` и `javax.inject.Inject`:
     ```kotlin
     override val startRoute: Route
         get() {
             check(::orders.isInitialized) { "поле пустое" }
             return HomeRoute
         }

     @Inject
     lateinit var orders: OrderStorage
     ```
  2. `./gradlew :sample:dagger:app-android:installDebug`, открыть «Strata Dagger» — открылись разделы, падения нет.
  3. Повернуть экран — приложение не упало: `startRoute` читается в каждом `onCreate`, поле новой Activity заполнено. Поворот меняет настройку эмулятора — сначала спросить пользователя.
  4. Открыть кассу: «Оплатить» в «Заказах» — `PaymentActivity` без полей работает как раньше.
  5. Вернуть `LaunchActivity.kt` магазина: `git status` по `sample/dagger/` чистый.
- Магазин на опубликованных артефактах: `./gradlew publishToMavenLocal`, затем `./gradlew :sample:dagger:app-android:assembleDebug -Pstrata.useArtifacts` — `BUILD SUCCESSFUL`.
