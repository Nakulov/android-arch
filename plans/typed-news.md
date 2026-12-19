# News в Strata типизированы

**Цель:** у каждой News экрана есть тип получателя, и News без получателя не компилируется.
**Архитектура:** в `strata-core` — маркер `News` и граница `NEWS : News`. В `strata-screen` — `sealed interface ScreenNews : News` с тремя наследниками: `NavigationNews` (Router), `ViewNews` (View), `FeatureNews` (`onNews()` ViewModel). `StrataViewModel` принимает только фичи с `ScreenNews`, поэтому `when` в `deliver` полный и без `else`.
**Стек:** Kotlin Multiplatform, kotlinx-coroutines, Kotest + KotestKit, MockK, detekt, валидация ABI Kotlin Gradle Plugin.

---

## Ограничения
Жёстких ограничений нет. Из груминга #144:
- `NoEvents` не меняется.
- Поток данных не меняется: фича → `deliver` → Router, View или `onNews()`.
- `ViewNews` или `NavigationNews` чужого типа — исключение при запуске, как сейчас.
- `onNews()` не переопределён — предупреждение в лог, текст прежний.
- Автотеста «код не компилируется» нет: вместо него разовая проверка в приёмке PR 3.
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: маркер `News`, тип `ScreenNews` и получатель `FeatureNews`; граница параметра `NEWS` у фичи, реакций и процессоров.
- Какую проблему решает: сейчас `NEWS : Any`, а `deliver` и `onNews` принимают `Any`. News любого типа, даже `String`, компилируется и молча уходит в `onNews()`.
- Как встраивается: `NavigationNews` и `ViewNews` становятся наследниками `ScreenNews`, поэтому фичи с одним видом News не меняются.
- Критерии цели:
  - фича с `NEWS = News` (маркер без получателя) в `features` не компилируется;
  - фича с News типа `String` не компилируется;
  - в `StrataViewModel.deliver` нет `else`, `onNews` принимает `FeatureNews`;
  - сборка и тесты всех модулей, включая сэмплы, зелёные после каждого PR.

## Контекст
- Задействованные файлы:
  - `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/Feature.kt:32` — граница `NEWS : Any`
  - `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/processor/` — `Reaction.kt:10,15`, `PreProcessor.kt:9`, `PostProcessor.kt:9` — та же граница
  - `strata-core-test/src/commonMain/kotlin/io/github/nakulov/strata/core/test/FeatureTest.kt:29` — та же граница
  - `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/viewmodel/StrataViewModel.kt:42,137,141,148` — `features`, `onNews`, `start`, `deliver`
  - `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/news/` — маркеры получателей
  - `sample/counter/src/commonMain/kotlin/io/github/nakulov/strata/sample/counter/main/feature/counter/CounterFeature.kt:11-13` — `Feature<…, Any>`, ждёт эту задачу
- Паттерны: маркер-интерфейс с KDoc — `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/action/Action.kt`.
- Зависимости: `strata-screen` отдаёт `strata-core` через `api` (`strata-screen/build.gradle.kts`), потребителю `News` видна.
- Дампы API `*/api/**/*.api` порождены: меняешь публичный API — `./gradlew :<модуль>:updateLegacyAbi`, дампы в том же коммите. Без этого `check` падает на `checkLegacyAbi`.
- Порядок трёх PR и код плана проверены на копии проекта: `./gradlew build` зелёный после каждого PR. После проверки изменён только текст KDoc у `News` и комментария у `ScreenTestNews`; правки README и `docs/` на копии не применялись.

## Структура файлов
Карта пакетов `strata-core`:
- `io.github.nakulov.strata.core.news` — News фичи
- Источник структуры: `COM-PKG-1` — `docs/project/screen-layout.md` описывает только экраны. Имя зоны `news` уже принято в `strata-screen`.

Сокращения: `<core>` = `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core`, `<coreSpec>` = `strata-core/src/commonTest/kotlin/io/github/nakulov/strata/core`, `<coreTest>` = `strata-core-test/src/commonMain/kotlin/io/github/nakulov/strata/core/test`, `<coreTestSpec>` = `strata-core-test/src/commonTest/kotlin/io/github/nakulov/strata/core/test`, `<screen>` = `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen`, `<fixture>` = `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture`, `<screenSpec>` = `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen`, `<sample>` = `strata-screen-test/src/desktopTest/kotlin/io/github/nakulov/strata/screen/test/fixture`, `<counter>` = `sample/counter/src/commonMain/kotlin/io/github/nakulov/strata/sample/counter/main`.

PR 1:
- Создать: `<core>/news/News.kt` — маркер News фичи
- Изменить: `strata-core/api/android/strata-core.api`, `strata-core/api/desktop/strata-core.api` — порождённые дампы
- Создать: `<screen>/news/ScreenNews.kt` — общий тип News экрана
- Создать: `<screen>/news/FeatureNews.kt` — маркер News для ViewModel
- Изменить: `<screen>/news/NavigationNews.kt:7`, `<screen>/news/ViewNews.kt:7` — наследуют `ScreenNews`
- Изменить: `strata-screen/api/android/strata-screen.api`, `strata-screen/api/desktop/strata-screen.api` — порождённые дампы
- Изменить: `<fixture>/feature/ScreenTestNews.kt`, `ScreenTestAction.kt`, `ScreenTestFeature.kt` — фича тестов с `ScreenNews`
- Изменить: `<fixture>/viewmodel/ScreenTestActions.kt`, `TestViewModel.kt`, `<fixture>/view/TestView.kt`, `TestScreen.kt` — `ScreenNews` вместо `ScreenTestNews`
- Изменить: `<screenSpec>/viewmodel/ArityViewModel.kt`, `NoEventsViewModel.kt` — то же

PR 2:
- Изменить: `<screen>/viewmodel/StrataViewModel.kt` — принимает и разводит только `ScreenNews`
- Изменить: `strata-screen/api/android/strata-screen.api`, `strata-screen/api/desktop/strata-screen.api` — порождённые дампы
- Изменить: `<screenSpec>/viewmodel/ArityViewModel.kt` — тип списка фич
- Изменить: `<sample>/feature/SampleAction.kt`, `SampleFeature.kt`, `<sample>/viewmodel/SampleActions.kt`, `SampleViewModel.kt` — `ScreenNews` вместо `SampleNews`
- Изменить: `<counter>/feature/counter/CounterFeature.kt` — `ScreenNews` вместо `Any`
- Изменить: `strata-screen/README.md`, `docs/project/screen-layout.md` — три получателя News

PR 3:
- Изменить: `<core>/Feature.kt`, `<core>/processor/Reaction.kt`, `PreProcessor.kt`, `PostProcessor.kt` — граница `NEWS : News`
- Изменить: `<coreTest>/FeatureTest.kt` — та же граница
- Изменить: `strata-core/api/android/strata-core.api`, `strata-core/api/desktop/strata-core.api` — порождённые дампы
- Создать: `<coreSpec>/fixture/TestNews.kt`, `<coreTestSpec>/StepNews.kt` — News тестов
- Изменить: `<coreSpec>/fixture/TestFeature.kt`, `<coreSpec>/FeatureSpec.kt`, `<coreSpec>/processor/ReactionSpec.kt` — News типа `TestNews`
- Изменить: `<coreTestSpec>/StepFeature.kt`, `FeatureTestSpec.kt` — News типа `StepNews`
- Изменить: `strata-core/README.md` — маркер `News`

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — вариант А, `ScreenNews` между `News` и тремя получателями.
- Решения:
  - `FeatureNews`, а не `ViewModelNews`, — второе легко спутать с `ViewNews`.
  - `ScreenNews` — `sealed`: иначе `when` без `else` не полный. Следствие: общего своего `sealed`-типа у News разных получателей нет, такая фича объявляет `Feature<…, ScreenNews>`.
  - `ScreenTestNews` и `SampleNews` остаются наборами News для тестов: каждый их наследник реализует тип одного получателя. Типом News у фич и действий становится `ScreenNews`.
  - Маркер `News` появляется раньше границы: `out ScreenNews` в `StrataViewModel` компилируется и при `NEWS : Any`, поэтому каждый PR собирается сам.
- Изменено при плане: груминг решил «один PR», стало три — 39 файлов вместе с дампами API при лимите 20 (согласовано 2026-12-19). `CounterNews` уже убран в #143.
- Обратная совместимость: не сохраняется намеренно. `onNews(news: Any)` становится `onNews(news: FeatureNews)`, News без маркера перестаёт компилироваться — это и есть цель.
- Запасной: нет — подход проверен сборкой копии.
- Отклонено: только маркер `News` и ошибка в `else` — забытый тип роняет экран при запуске, а не при компиляции. Ошибка или абстрактный `onNews` — фича может стоять на двух экранах, и второму её `FeatureNews` не нужна.

## Технические детали
- Иерархия: `News` ← `ScreenNews` (`sealed`) ← `NavigationNews`, `ViewNews` (← `NoEvents`), `FeatureNews`.
- Вход: `StrataViewModel(features: List<Feature<*, *, *, out ScreenNews>>, eventClass: KClass<EVENT>)`, `onNews(news: FeatureNews)`.
- `StateSource`, `viewStateOf` и `FeatureStorage` остаются на `Feature<*, *, *, *>`: News они не читают.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: у каждой News экрана есть тип получателя
  - [ ] Задача 1: Маркер `News` в `strata-core`
  - [ ] Задача 2: Типы получателей в `strata-screen`
  - [ ] Задача 3: Фикстуры `strata-screen` отправляют `ScreenNews`
  - [ ] Приёмка
- PR 2: `StrataViewModel` принимает только News с получателем
  - [ ] Задача 4: `StrataViewModel` разводит `ScreenNews` без `else`
  - [ ] Задача 5: Документация экрана
  - [ ] Приёмка
- PR 3: News любой фичи ограничены маркером `News`
  - [ ] Задача 6: Граница `NEWS : News`
  - [ ] Задача 7: README ядра
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- Нет.

## PR 1: у каждой News экрана есть тип получателя
**Объём:** маркер, типы получателей, фикстуры `strata-screen`, дампы API; 18 файлов

### Задача 1: Маркер `News` в `strata-core`
- Создать: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/news/News.kt` — маркер News фичи
- Изменить: `strata-core/api/android/strata-core.api`, `strata-core/api/desktop/strata-core.api` — порождённые

Тест: не применим — интерфейс без логики.

- [ ] 1. Создать `News.kt`:
  ```kotlin
  package io.github.nakulov.strata.core.news

  /**
   * Маркер News фичи — сообщения за её границу. Получателей ядро не знает: их типы объявляет тот, кто запускает фичу.
   */
  public interface News
  ```
- [ ] 2. Запустить `./gradlew :strata-core:updateLegacyAbi` — `BUILD SUCCESSFUL`, в обоих дампах появился `io/github/nakulov/strata/core/news/News`
- [ ] 3. Запустить `./gradlew :strata-core:check` — `BUILD SUCCESSFUL`
- [ ] 4. Коммит — код и дампы вместе

### Задача 2: Типы получателей в `strata-screen`
- Создать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/news/ScreenNews.kt` — общий тип News экрана
- Создать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/news/FeatureNews.kt` — маркер News для ViewModel
- Изменить: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/news/NavigationNews.kt:7`, `ViewNews.kt:7` — наследуют `ScreenNews`
- Изменить: `strata-screen/api/android/strata-screen.api`, `strata-screen/api/desktop/strata-screen.api` — порождённые

Тест: не применим — интерфейсы без логики; разводку проверяет `StrataViewModelSpec`.

- [ ] 1. Создать `ScreenNews.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.news

  import io.github.nakulov.strata.core.news.News

  /**
   * News фичи экрана. Получателей три, у каждого свой тип: [NavigationNews] — Router, [ViewNews] — View,
   * [FeatureNews] — ViewModel. Сам [ScreenNews] не наследуют: фича с News разных получателей объявляет
   * `Feature<…, ScreenNews>`.
   */
  public sealed interface ScreenNews : News
  ```
- [ ] 2. Создать `FeatureNews.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.news

  /**
   * Маркер News фичи для ViewModel: `StrataViewModel` передаёт её в `onNews` — так ViewModel связывает фичи экрана.
   * Тип News фичи — наследник: `sealed interface SearchNews : FeatureNews`.
   */
  public interface FeatureNews : ScreenNews
  ```
- [ ] 3. Унаследовать существующие маркеры, KDoc не менять:
  ```diff
  -public interface NavigationNews
  +public interface NavigationNews : ScreenNews
  ```
  ```diff
  -public interface ViewNews
  +public interface ViewNews : ScreenNews
  ```
- [ ] 4. Запустить `./gradlew :strata-screen:updateLegacyAbi` — `BUILD SUCCESSFUL`, в обоих дампах появились `ScreenNews` и `FeatureNews`
- [ ] 5. Запустить `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [ ] 6. Коммит — код и дампы вместе

### Задача 3: Фикстуры `strata-screen` отправляют `ScreenNews`
- Изменить: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture/feature/` — `ScreenTestNews.kt`, `ScreenTestAction.kt`, `ScreenTestFeature.kt`
- Изменить: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture/viewmodel/` — `ScreenTestActions.kt`, `TestViewModel.kt`
- Изменить: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture/view/` — `TestView.kt`, `TestScreen.kt`
- Изменить: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/viewmodel/` — `ArityViewModel.kt`, `NoEventsViewModel.kt`

Рефакторинг без изменения поведения: проверки в спеках прежние, новых случаев нет.

- [ ] 1. Фича и её News. `ScreenTestNews.kt`:
  ```diff
   import io.github.nakulov.strata.navigation.command.NavigationCommand
  +import io.github.nakulov.strata.screen.news.FeatureNews
   import io.github.nakulov.strata.screen.news.NavigationNews
   import io.github.nakulov.strata.screen.news.ViewNews

  +// Набор News для тестов по получателям. Тип News фичи — ScreenNews: он sealed, и этот набор его не наследует.
   sealed interface ScreenTestNews {
  ```
  ```diff
       data class Counted(
           val count: Int,
  -    ) : ScreenTestNews
  +    ) : ScreenTestNews, FeatureNews
  ```
  `ScreenTestAction.kt`:
  ```diff
   import io.github.nakulov.strata.core.action.Wish
  +import io.github.nakulov.strata.screen.news.ScreenNews
  ```
  ```diff
       data class Emit(
  -        val news: ScreenTestNews,
  +        val news: ScreenNews,
       ) : ScreenTestAction, Wish
  ```
  `ScreenTestFeature.kt`:
  ```diff
   import io.github.nakulov.strata.core.saving.Saver
  +import io.github.nakulov.strata.screen.news.ScreenNews
  ```
  ```diff
  -) : Feature<ScreenTestAction, Int, ScreenTestAction, ScreenTestNews>(
  +) : Feature<ScreenTestAction, Int, ScreenTestAction, ScreenNews>(
  ```
- [ ] 2. Действия и ViewModel. `ScreenTestActions.kt`:
  ```diff
  -import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
  +import io.github.nakulov.strata.screen.news.ScreenNews
   import io.github.nakulov.strata.screen.view.ViewActions

   interface ScreenTestActions : ViewActions {

  -    fun emit(news: ScreenTestNews)
  +    fun emit(news: ScreenNews)
   }
  ```
  `TestViewModel.kt` (импорт `ScreenTestNews` остаётся — нужен для `ScreenTestNews.Shown`):
  ```diff
   import io.github.nakulov.strata.screen.fixture.news.TestRouter
  +import io.github.nakulov.strata.screen.news.ScreenNews
   import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
  ```
  ```diff
  -    private val newsOnHidden: ScreenTestNews? = null,
  +    private val newsOnHidden: ScreenNews? = null,
  ```
  ```diff
  -    override fun emit(news: ScreenTestNews) {
  +    override fun emit(news: ScreenNews) {
  ```
  `ArityViewModel.kt` (импорт `ScreenTestNews` остаётся):
  ```diff
   import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestActions
  +import io.github.nakulov.strata.screen.news.ScreenNews
   import kotlinx.coroutines.flow.StateFlow
  ```
  ```diff
  -        override fun emit(news: ScreenTestNews) {
  +        override fun emit(news: ScreenNews) {
  ```
  `NoEventsViewModel.kt`:
  ```diff
   import io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature
  -import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
   import io.github.nakulov.strata.screen.fixture.news.NoActionsRouter
   import io.github.nakulov.strata.screen.fixture.viewmodel.TestViewState
   import io.github.nakulov.strata.screen.news.NoEvents
  +import io.github.nakulov.strata.screen.news.ScreenNews
   import io.github.nakulov.strata.screen.view.NoActions
  ```
  ```diff
  -    fun emit(news: ScreenTestNews) {
  +    fun emit(news: ScreenNews) {
  ```
- [ ] 3. View и экран. `TestView.kt` (импорт `ScreenTestNews` остаётся):
  ```diff
   import io.github.nakulov.strata.screen.fixture.viewmodel.TestViewState
  +import io.github.nakulov.strata.screen.news.ScreenNews
   import io.github.nakulov.strata.screen.view.StrataView
  ```
  ```diff
  -    private fun createOpenPicker(): ScreenTestNews {
  +    private fun createOpenPicker(): ScreenNews {
  ```
  `TestScreen.kt` (импорт `ScreenTestNews` остаётся):
  ```diff
   import io.github.nakulov.strata.screen.log.StrataScreenLogger
  +import io.github.nakulov.strata.screen.news.ScreenNews
   import io.github.nakulov.strata.screen.view.StrataView
  ```
  ```diff
  -    private val newsOnHidden: ScreenTestNews?,
  +    private val newsOnHidden: ScreenNews?,
  ```
- [ ] 4. Запустить `./gradlew :strata-screen:desktopTest --tests '*StrataViewModelSpec*'` — `BUILD SUCCESSFUL`
- [ ] 5. Запустить `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [ ] 6. Коммит

### Приёмка
- [ ] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [ ] У каждой News экрана есть тип получателя: `NavigationNews`, `ViewNews` и `FeatureNews` наследуют `ScreenNews`, `ScreenTestNews.Counted` — `FeatureNews`
- [ ] Крайний случай: `NoEvents` не изменён и остаётся `ViewNews`

## PR 2: `StrataViewModel` принимает только News с получателем
**Объём:** `StrataViewModel`, дампы API, фикстуры `strata-screen-test`, сэмпл `counter`, документация экрана; 11 файлов

### Задача 4: `StrataViewModel` разводит `ScreenNews` без `else`
- Изменить: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/viewmodel/StrataViewModel.kt` — принимает и разводит только `ScreenNews`
- Изменить: `strata-screen/api/android/strata-screen.api`, `strata-screen/api/desktop/strata-screen.api` — порождённые
- Изменить: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/viewmodel/ArityViewModel.kt` — тип списка фич
- Изменить: `strata-screen-test/src/desktopTest/kotlin/io/github/nakulov/strata/screen/test/fixture/` — `feature/SampleAction.kt`, `feature/SampleFeature.kt`, `viewmodel/SampleActions.kt`, `viewmodel/SampleViewModel.kt`
- Изменить: `sample/counter/src/commonMain/kotlin/io/github/nakulov/strata/sample/counter/main/feature/counter/CounterFeature.kt` — `ScreenNews` вместо `Any`

Одним коммитом: новый тип `features` сразу требует `ScreenNews` от фич во всех модулях. Поведение прежнее, его проверяет `StrataViewModelSpec`: разводка по получателям и предупреждение для `Counted`.

- [ ] 1. Тестовые классы. `ArityViewModel.kt` (импорт `ScreenNews` уже есть):
  ```diff
  -    registered: List<Feature<*, *, *, *>>,
  +    registered: List<Feature<*, *, *, out ScreenNews>>,
  ```
  `SampleAction.kt`:
  ```diff
   import io.github.nakulov.strata.core.action.Wish
  +import io.github.nakulov.strata.screen.news.ScreenNews
  ```
  ```diff
       data class Emit(
  -        val news: SampleNews,
  +        val news: ScreenNews,
       ) : SampleAction, Wish
  ```
  `SampleFeature.kt`:
  ```diff
   import io.github.nakulov.strata.core.processor.Reaction
  +import io.github.nakulov.strata.screen.news.ScreenNews
  ```
  ```diff
  -) : Feature<SampleAction, Int, SampleAction, SampleNews>(
  +) : Feature<SampleAction, Int, SampleAction, ScreenNews>(
  ```
  `SampleActions.kt`:
  ```diff
  -import io.github.nakulov.strata.screen.test.fixture.feature.SampleNews
  +import io.github.nakulov.strata.screen.news.ScreenNews
   import io.github.nakulov.strata.screen.view.ViewActions
  ```
  ```diff
  -    fun emit(news: SampleNews)
  +    fun emit(news: ScreenNews)
  ```
  `SampleViewModel.kt` (импорт `SampleNews` остаётся — нужен для `SampleNews.Shown`):
  ```diff
   import io.github.nakulov.strata.core.accept
  +import io.github.nakulov.strata.screen.news.ScreenNews
   import io.github.nakulov.strata.screen.test.fixture.feature.SampleAction
  ```
  ```diff
  -    override fun emit(news: SampleNews) {
  +    override fun emit(news: ScreenNews) {
  ```
- [ ] 2. `StrataViewModel.kt`:
  ```diff
   import io.github.nakulov.strata.screen.log.StrataScreenLogger
  +import io.github.nakulov.strata.screen.news.FeatureNews
   import io.github.nakulov.strata.screen.news.NavigationNews
   import io.github.nakulov.strata.screen.news.Router
  +import io.github.nakulov.strata.screen.news.ScreenNews
   import io.github.nakulov.strata.screen.news.ViewNews
  ```
  ```diff
  - * сама — [NavigationNews] в Router экрана, [ViewNews] во View, остальные — в [onNews]. При первом подключении к
  + * сама — [NavigationNews] в Router экрана, [ViewNews] во View, [FeatureNews] — в [onNews]. При первом подключении к
  ```
  ```diff
  -    private val features: List<Feature<*, *, *, *>>,
  +    private val features: List<Feature<*, *, *, out ScreenNews>>,
  ```
  ```diff
  -    /** News без маркера: связь между фичами — `stats.accept(…)`. По умолчанию — предупреждение в лог экрана. */
  -    protected open fun onNews(news: Any) {
  +    /** News для ViewModel: связь между фичами — `stats.accept(…)`. По умолчанию — предупреждение в лог экрана. */
  +    protected open fun onNews(news: FeatureNews) {
           logger.warn(message = "${this::class.simpleName}: News без получателя — $news")
       }

  -    private fun start(feature: Feature<*, *, *, *>) {
  +    private fun start(feature: Feature<*, *, *, out ScreenNews>) {
  ```
  ```diff
  -    private fun deliver(news: Any) {
  +    private fun deliver(news: ScreenNews) {
           when (news) {
               is NavigationNews -> dispatchNavigation(news)
               is ViewNews -> eventQueue.trySend(requireEvent(news))
  -            else -> onNews(news)
  +            is FeatureNews -> onNews(news)
           }
       }
  ```
- [ ] 3. `CounterFeature.kt`:
  ```diff
   import io.github.nakulov.strata.sample.counter.main.view.model.CounterEvent
  +import io.github.nakulov.strata.screen.news.ScreenNews

  -// News — Any: навигация и событие View — разные типы, общий маркер News появится в #144.
   internal class CounterFeature :
  -    Feature<CounterAction, CounterState, CounterAction, Any>(
  +    Feature<CounterAction, CounterState, CounterAction, ScreenNews>(
  ```
- [ ] 4. Запустить `./gradlew :strata-screen:updateLegacyAbi` — `BUILD SUCCESSFUL`, в обоих дампах `onNews (Lio/github/nakulov/strata/screen/news/FeatureNews;)V`
- [ ] 5. Запустить `./gradlew :strata-screen:desktopTest --tests '*StrataViewModelSpec*'` — `BUILD SUCCESSFUL`
- [ ] 6. Запустить `./gradlew :strata-screen:check :strata-screen-test:check :sample:counter:check` — `BUILD SUCCESSFUL`
- [ ] 7. Коммит — код, тесты и дампы вместе

### Задача 5: Документация экрана
- Изменить: `strata-screen/README.md:64-70,82` — три получателя News
- Изменить: `docs/project/screen-layout.md:34,84` — News для `onNews()` — `FeatureNews`

Тест: не применим — текст.

- [ ] 1. `strata-screen/README.md`, раздел «News»:
  ```diff
   ## News

  +Каждая News экрана — `ScreenNews` одного из трёх типов, по получателю. Фича, у News которой получателя нет, в
  +`features` не компилируется.
  +
   - `NavigationNews` — в Router экрана; тип навигации Router — `navigationClass`, другой — ошибка.
  ```
  ```diff
  -- Остальные — `onNews(news)` ViewModel: связь между фичами. Не переопределён — предупреждение в лог экрана.
  +- `FeatureNews` — в `onNews(news)` ViewModel: связь между фичами. Не переопределён — предупреждение в лог экрана.
  +
  +Фича с News разных получателей объявляет `Feature<…, ScreenNews>`: `ScreenNews` — `sealed`, своего общего типа у таких
  +News нет. Навигацию или событие другого экрана компилятор в ней не заметит — это ошибка при запуске.
  ```
  Раздел «Router»: навигация теперь не может быть `SearchNews`, это имя News для ViewModel:
  ```diff
  -            is SearchNews.OpenItem -> navigator.execute(NavigationCommand.Push(route = AppRoute.Item(news.id)))
  +            is SearchNavigation.OpenItem -> navigator.execute(NavigationCommand.Push(route = AppRoute.Item(news.id)))
  ```
- [ ] 2. `docs/project/screen-layout.md`:
  ```diff
  -          ProductsNews           только News для onNews()
  +          ProductsNews           : FeatureNews, только для onNews()
  ```
  ```diff
  -- Фича отправляет `NavigationNews` экрана из `router/` и `ViewNews` из `view/model/`, их разводит `StrataViewModel`. Своя `XNews` — только для `onNews()`.
  +- Фича отправляет `NavigationNews` экрана из `router/` и `ViewNews` из `view/model/`, их разводит `StrataViewModel`. Своя `XNews : FeatureNews` — только для `onNews()`. News разных получателей — `Feature<…, ScreenNews>`.
  ```
- [ ] 3. Коммит

### Приёмка
- [ ] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [ ] `StrataViewModel` принимает только News с получателем: в `deliver` нет `else`, `onNews` принимает `FeatureNews`
- [ ] Крайние случаи проходят в `StrataViewModelSpec` без правки спеки: чужой `ViewNews` и экран без событий — исключение, `onNews` не переопределён — предупреждение `TestViewModel: News без получателя — Counted(count=2)`

## PR 3: News любой фичи ограничены маркером `News`
**Объём:** `strata-core`, `strata-core-test`, их тесты, дампы API, README ядра; 15 файлов

### Задача 6: Граница `NEWS : News`
- Изменить: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/Feature.kt:32`, `processor/Reaction.kt:10,15`, `processor/PreProcessor.kt:9`, `processor/PostProcessor.kt:9` — граница
- Изменить: `strata-core-test/src/commonMain/kotlin/io/github/nakulov/strata/core/test/FeatureTest.kt:29` — граница
- Изменить: `strata-core/api/android/strata-core.api`, `strata-core/api/desktop/strata-core.api` — порождённые
- Создать: `strata-core/src/commonTest/kotlin/io/github/nakulov/strata/core/fixture/TestNews.kt` — News тестов ядра
- Изменить: `strata-core/src/commonTest/kotlin/io/github/nakulov/strata/core/` — `fixture/TestFeature.kt`, `FeatureSpec.kt`, `processor/ReactionSpec.kt`
- Создать: `strata-core-test/src/commonTest/kotlin/io/github/nakulov/strata/core/test/StepNews.kt` — News тестов `Feature.test`
- Изменить: `strata-core-test/src/commonTest/kotlin/io/github/nakulov/strata/core/test/` — `StepFeature.kt`, `FeatureTestSpec.kt`

Одним коммитом: граница ядра сразу ломает `Feature.test` и фикстуры с News типа `Int`. Поведение прежнее, проверки те же.

- [ ] 1. Тесты `strata-core`. Создать `TestNews.kt`:
  ```kotlin
  package io.github.nakulov.strata.core.fixture

  import io.github.nakulov.strata.core.news.News

  data class TestNews(
      val id: Int,
  ) : News
  ```
  `TestFeature.kt`:
  ```diff
  -    preProcessor: PreProcessor<Int, Int, TestAction, Int>? = null,
  -    postProcessor: PostProcessor<Int, Int, TestAction, Int>? = null,
  +    preProcessor: PreProcessor<Int, Int, TestAction, TestNews>? = null,
  +    postProcessor: PostProcessor<Int, Int, TestAction, TestNews>? = null,
       saver: Saver<Int, *>? = null,
  -) : Feature<TestAction, Int, Int, Int>(
  +) : Feature<TestAction, Int, Int, TestNews>(
  ```
  `FeatureSpec.kt`:
  ```diff
   import io.github.nakulov.strata.core.fixture.TestFeature
  +import io.github.nakulov.strata.core.fixture.TestNews
   import io.github.nakulov.strata.core.log.StrataCoreLogger
  ```
  ```diff
  -    val preProcessor = mockk<PreProcessor<Int, Int, TestAction, Int>>()
  -    val postProcessor = mockk<PostProcessor<Int, Int, TestAction, Int>>()
  -    val newsConsumer = mockk<(Int) -> Unit> {
  +    val preProcessor = mockk<PreProcessor<Int, Int, TestAction, TestNews>>()
  +    val postProcessor = mockk<PostProcessor<Int, Int, TestAction, TestNews>>()
  +    val newsConsumer = mockk<(TestNews) -> Unit> {
  ```
  ```diff
  -        every { postProcessor.process(FIRST_ID, FIRST_ID) } returns listOf(Reaction.Out(news = FIRST_ID))
  -        every { postProcessor.process(SECOND_ID, SECOND_ID) } returns listOf(Reaction.Out(news = SECOND_ID))
  +        every { postProcessor.process(FIRST_ID, FIRST_ID) } returns listOf(
  +            Reaction.Out(news = TestNews(id = FIRST_ID)),
  +        )
  +        every { postProcessor.process(SECOND_ID, SECOND_ID) } returns listOf(
  +            Reaction.Out(news = TestNews(id = SECOND_ID)),
  +        )
  ```
  ```diff
  -                    newsConsumer(FIRST_ID)
  -                    newsConsumer(SECOND_ID)
  +                    newsConsumer(TestNews(id = FIRST_ID))
  +                    newsConsumer(TestNews(id = SECOND_ID))
  ```
  `ReactionSpec.kt`:
  ```diff
   import io.github.nakulov.strata.core.fixture.AMBIGUOUS_MESSAGE
  +import io.github.nakulov.strata.core.fixture.FIRST_ID
   import io.github.nakulov.strata.core.fixture.TestAction
  +import io.github.nakulov.strata.core.fixture.TestNews
   import io.kotest.core.spec.style.BehaviorSpec

  -private const val NEWS_TEXT = "новость"
  -
   class ReactionSpec : BehaviorSpec({
  -    shouldReturnTest(expected = NEWS_TEXT) {
  -        Reaction.Out(news = NEWS_TEXT)
  +    shouldReturnTest(expected = TestNews(id = FIRST_ID)) {
  +        Reaction.Out(news = TestNews(id = FIRST_ID))
               .news
       }
  ```
- [ ] 2. Тесты `strata-core-test`. Создать `StepNews.kt`:
  ```kotlin
  package io.github.nakulov.strata.core.test

  import io.github.nakulov.strata.core.news.News

  data class StepNews(
      val step: Int,
  ) : News
  ```
  `StepFeature.kt`:
  ```diff
  -) : Feature<StepAction, Int, Int, Int>(
  +) : Feature<StepAction, Int, Int, StepNews>(
  ```
  ```diff
  -    postProcessor = { _, effect -> listOf(Reaction.Out(news = effect)) },
  +    postProcessor = { _, effect -> listOf(Reaction.Out(news = StepNews(step = effect))) },
  ```
  `FeatureTestSpec.kt`:
  ```diff
  -    val newsConsumer = mockk<(List<Int>) -> Unit> {
  +    val newsConsumer = mockk<(List<StepNews>) -> Unit> {
  ```
  ```diff
  -                verifySequence { newsConsumer(listOf(STEP_EFFECT)) }
  +                verifySequence { newsConsumer(listOf(StepNews(step = STEP_EFFECT))) }
  ```
- [ ] 3. Граница. `Feature.kt`:
  ```diff
   import io.github.nakulov.strata.core.log.createPlatformLogger
  +import io.github.nakulov.strata.core.news.News
   import io.github.nakulov.strata.core.processor.PostProcessor
  ```
  ```diff
  -public abstract class Feature<ACTION : Action, STATE, EFFECT : Any, NEWS : Any>(
  +public abstract class Feature<ACTION : Action, STATE, EFFECT : Any, NEWS : News>(
  ```
  `Reaction.kt`:
  ```diff
   import io.github.nakulov.strata.core.action.requireSingleMarker
  +import io.github.nakulov.strata.core.news.News
  ```
  ```diff
  -public sealed interface Reaction<out ACTION : Action, out NEWS : Any> {
  +public sealed interface Reaction<out ACTION : Action, out NEWS : News> {
  ```
  ```diff
  -    public data class Out<out NEWS : Any>(
  +    public data class Out<out NEWS : News>(
  ```
  `PreProcessor.kt`:
  ```diff
   import io.github.nakulov.strata.core.action.Action
  +import io.github.nakulov.strata.core.news.News
  ```
  ```diff
  -public fun interface PreProcessor<in STATE, in EFFECT : Any, out ACTION : Action, out NEWS : Any> {
  +public fun interface PreProcessor<in STATE, in EFFECT : Any, out ACTION : Action, out NEWS : News> {
  ```
  `PostProcessor.kt`:
  ```diff
   import io.github.nakulov.strata.core.action.Action
  +import io.github.nakulov.strata.core.news.News
  ```
  ```diff
  -public fun interface PostProcessor<in STATE, in EFFECT : Any, out ACTION : Action, out NEWS : Any> {
  +public fun interface PostProcessor<in STATE, in EFFECT : Any, out ACTION : Action, out NEWS : News> {
  ```
  `FeatureTest.kt`:
  ```diff
   import io.github.nakulov.strata.core.action.Action
  +import io.github.nakulov.strata.core.news.News
   import kotlinx.coroutines.CoroutineScope
  ```
  ```diff
  -public fun <ACTION : Action, STATE, EFFECT : Any, NEWS : Any> Feature<ACTION, STATE, EFFECT, NEWS>.test(
  +public fun <ACTION : Action, STATE, EFFECT : Any, NEWS : News> Feature<ACTION, STATE, EFFECT, NEWS>.test(
  ```
- [ ] 4. Запустить `./gradlew :strata-core:updateLegacyAbi` — `BUILD SUCCESSFUL`, в обоих дампах `Reaction$Out` с `getNews ()Lio/github/nakulov/strata/core/news/News;`
- [ ] 5. Запустить `./gradlew :strata-core:desktopTest :strata-core-test:desktopTest` — `BUILD SUCCESSFUL`
- [ ] 6. Запустить `./gradlew :strata-core:check :strata-core-test:check` — `BUILD SUCCESSFUL`
- [ ] 7. Коммит — код, тесты и дампы вместе

### Задача 7: README ядра
- Изменить: `strata-core/README.md:8-25,62` — маркер `News`

Тест: не применим — текст.

- [ ] 1. Пример в «Частях фичи»: объявить News фичи между `SearchAction` и `SearchActor` — без него `Feature<…, SearchNews>` ниже не компилируется:
  ```diff
       data object Retry : SearchAction, Internal
   }

  +sealed interface SearchNews : News {
  +
  +    data object Found : SearchNews
  +}
  +
   class SearchActor(
  ```
- [ ] 2. Таблица «Части фичи» и раздел «Доставка»:
  ```diff
   | `PreProcessor` / `PostProcessor` | Реакции на Effect до и после Reducer: `Out(news)` наружу, `Next(internal)` обратно в Actor |
  +| `News` | Маркер сообщений фичи за её границу; тип News фичи — его наследник, другой тип не компилируется |
   | `Saver` | Что сохранить на случай убийства процесса, необязательный |
  ```
  ```diff
  -- `news` — для одного получателя; News до подписки ждут.
  +- `news` — для одного получателя; News до подписки ждут. Типы получателей ядро не знает: для экрана это `ScreenNews`
  +  из `strata-screen`.
  ```
- [ ] 3. Коммит

### Приёмка
- [ ] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [ ] News без получателя не компилируется — разовая проверка, файл не коммитить. Создать `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/viewmodel/LostNewsCheck.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.viewmodel

  import io.github.nakulov.strata.core.Feature
  import io.github.nakulov.strata.core.news.News
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestAction
  import io.github.nakulov.strata.screen.fixture.news.NoActionsRouter
  import io.github.nakulov.strata.screen.fixture.viewmodel.TestViewState
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.view.NoActions

  abstract class LostNewsViewModel(
      lost: Feature<ScreenTestAction, Int, ScreenTestAction, News>,
  ) : StrataViewModel<TestViewState, NoEvents, NoActions, NoActionsRouter>(
      features = listOf(lost),
      eventClass = NoEvents::class,
  )

  fun acceptText(feature: Feature<ScreenTestAction, Int, ScreenTestAction, String>) {
      println(feature)
  }
  ```
  Выполнить `./gradlew :strata-screen:compileTestKotlinDesktop` — сборка падает с двумя ошибками: `Argument type mismatch: actual type is 'List<Feature<ScreenTestAction, Int, ScreenTestAction, News>>', but 'List<Feature<*, *, *, out ScreenNews>>' was expected` и `Type argument is not within its bounds … must be subtype of 'News', but actual: 'String'`. Затем удалить `LostNewsCheck.kt`
- [ ] Критерии цели из «Обзора» закрыты: 1 и 2 — разовой проверкой выше, 3 — приёмкой PR 2, 4 — `./gradlew build`

## Открыто
Нет.

## После завершения
Нет: ручной проверки на устройстве не требуется, поведение экранов не меняется.
