# Окна и «назад» на десктопе

**Цель:** закрепить поведение «назад» и окон на десктопе документацией и UI-тестами и показать его в примере со вторым окном.
**Архитектура:** код `strata-navigation` не меняется — только KDoc `holder.back()` и `StrataNavHost`; гарантии (диалог Compose закрывается первым, обработчик приложения получает «назад» на корне, держатели окон независимы) — UI-тестами через `HostBackInput`. Пример — модуль `sample/windows` (экраны-функции, окно открывает `WindowOpener` приложения) и подключение в `app-desktop`: второе окно со своим стеком, Esc на его корне закрывает окно.
**Стек:** Kotlin Multiplatform, Compose Multiplatform 1.13.0, Navigation 3 1.2.0, androidx `navigationevent`, lifecycle 2.11.0, savedstate 1.4.0; тесты — Kotest `BehaviorSpec` + KotestKit, MockK, `runComposeUiTest`.

---

## Ограничения
- Не трогать логику: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/StrataNavHost.kt`, `.../holder/NavigationHolder.kt` — меняется только KDoc (груминг #8, п. 1/4 и решение о клавишах).
- Библиотека не привязывает клавиши «назад» и не меняет поведение Esc из CMP; рецепта привязки нет (груминг #8, решение о клавишах 2026-12-15).
- Тестов с настоящим `Window` нет — «назад» в тестах только через `NavigationEventInput` (груминг #8, п. 4/4).
- Пример не зависит от других примеров, без предметной области (`groom-1.md` п. 9/9).
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: KDoc-предупреждение у `holder.back()`, строка про обработчик приложения на корне в KDoc `StrataNavHost`; UI-тесты гарантий «назад» и окон; модуль примера `sample/windows`; второе окно и обработчик на корне в `app-desktop`.
- Какую проблему решает: на десктопе нет системной кнопки «назад»; приложению нужно знать, что даёт библиотека (Esc из CMP, диалог закрывается первым, корень — за приложением, держатель на окно) и что решает оно само (клавиши, поведение на корне, открытие окон).
- Как встраивается: окно = `Window { rememberNavigationHolder(...); StrataNavHost(holder) }` — у окна CMP свой `ViewModelStoreOwner`; обработчик приложения — `NavigationBackHandler` до `StrataNavHost`.
- Критерии цели:
  - KDoc `holder.back()` предупреждает, что `back()` обходит диспетчер `navigationevent`;
  - KDoc `StrataNavHost` описывает обработчик приложения на корне, порядок регистрации и что клавиши — решение приложения;
  - тест: обычный Compose `Dialog` на экране — «назад» закрывает только диалог;
  - тест: обработчик приложения до `StrataNavHost` получает «назад» на корне и не получает, когда стек может вернуться;
  - тест: два держателя у разных владельцев независимы, очистка хранилища владельца очищает ViewModel его экранов;
  - пример: модуль `sample/windows` подключён к `app-desktop`, второе окно со своим стеком, Esc на корне второго окна закрывает его;
  - `./gradlew check` — `BUILD SUCCESSFUL`;
  - ручная проверка в примере (раздел «После завершения»).

## Контекст
- Задействованные файлы:
  - `strata-navigation/src/commonMain/.../host/StrataNavHost.kt:21-28` — KDoc хоста; `:49-55` — свой `NavigationBackHandler` по `holder.canGoBack(state)` при одной видимой записи;
  - `strata-navigation/src/commonMain/.../holder/NavigationHolder.kt:54-57` — `back()` с однострочным KDoc;
  - `strata-navigation/src/desktopTest/.../host/HostBackInput.kt`, `HostBackInputEffect.kt` — «назад» в тестах через диспетчер;
  - `strata-navigation/src/desktopTest/.../host/StrataNavHostSpec.kt:149-198` — образцы «диалог закрыт по Esc», «назад на корне уходит платформе»;
  - `strata-navigation/src/desktopTest/.../host/RememberNavigationHolderSpec.kt` — спека `rememberNavigationHolder`;
  - `strata-navigation/src/desktopTest/.../host/RouteTestScreen.kt`, `HostEvents.kt` — тестовый экран и события;
  - `sample/tabs/build.gradle.kts`, `sample/tabs/.../TabsScreens.kt` — образец модуля примера на экранах-функциях;
  - `sample/picker/src/desktopTest/.../PickerScreensSpec.kt` — образец UI-теста примера через `testNavigationHolder`;
  - `sample/app-desktop/.../Main.kt`, `DemoApp.kt`, `navigation/DemoScreens.kt`, `src/test/.../DemoAppSpec.kt` — демо десктопа.
- Паттерны:
  - CMP 1.13.0: владелец окна — `DefaultArchitectureComponentsOwner` (`PlatformOwnerProvider.skiko.kt:55`) + `enableSavedStateHandles()` (`ComposeContainer.desktop.kt:146,211`); тестовый владелец окна строится так же;
  - `createSavedStateHandle` требует `enableSavedStateHandles()` (`SavedStateHandleSupport.kt:139-145`, lifecycle 2.11.0);
  - Compose `Dialog` добавляет свой обработчик в тот же диспетчер (`Dialog.skiko.kt:178-191`, из груминга).
- Зависимости: `strata-navigation` отдаёт `lifecycle-viewmodel-compose` и `navigation3-ui` через `api` (`strata-navigation/build.gradle.kts:15-17`); `LocalNavigator` — публичный (`host/LocalNavigator.kt:13`); `createPlatformLogger` — `internal` (`log/PlatformLogger.kt:3`), поэтому лог страниц примера приложение создаёт само.

## Структура файлов
PR 1 — поведение «назад» и окон на десктопе закреплено в библиотеке:
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/holder/NavigationHolder.kt:54` — KDoc `back()`: обходит диспетчер «назад»
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/StrataNavHost.kt:21-28` — KDoc: обработчик приложения на корне, порядок регистрации, клавиши
- Изменить: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/HostEvents.kt` — события `onDialogDismissed`, `onAppBack`
- Создать: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/ComposeDialogTestScreen.kt` — экран теста с обычным Compose `Dialog`
- Создать: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/AppBackHandler.kt` — обработчик «назад» приложения в тесте
- Создать: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/TestWindowOwner.kt` — владелец окна для теста; вход: `createTestWindowOwner(): DefaultArchitectureComponentsOwner`
- Создать: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/TestWindow.kt` — окно в тесте: держатель и хост у своего владельца
- Изменить: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/StrataNavHostSpec.kt` — случаи «Compose Dialog», «обработчик приложения»
- Изменить: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/StrataNavHostSpecData.kt` — экраны с Compose `Dialog`, текст диалога
- Изменить: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/RememberNavigationHolderSpec.kt` — случай «два окна»

PR 2 — модуль примера «окна»:
- Изменить: `settings.gradle.kts:77` — `include(":sample:windows")`
- Создать: `sample/windows/build.gradle.kts` — сборка модуля примера
- Создать: `sample/windows/src/commonMain/kotlin/io/github/nakulov/strata/sample/windows/WindowsRoute.kt` — маршруты примера
- Создать: `sample/windows/src/commonMain/kotlin/io/github/nakulov/strata/sample/windows/WindowOpener.kt` — открытие окна приложением; вход: `fun open(start: Route)`
- Создать: `sample/windows/src/commonMain/kotlin/io/github/nakulov/strata/sample/windows/WindowsHome.kt` — главный экран примера
- Создать: `sample/windows/src/commonMain/kotlin/io/github/nakulov/strata/sample/windows/WindowsPage.kt` — страница стека окна
- Создать: `sample/windows/src/commonMain/kotlin/io/github/nakulov/strata/sample/windows/PageViewModel.kt` — пишет в лог очистку ViewModel страницы
- Создать: `sample/windows/src/commonMain/kotlin/io/github/nakulov/strata/sample/windows/WindowsScreens.kt` — фабрики экранов; вход: `createWindowsScreens(opener: WindowOpener, logger: StrataNavigationLogger): Set<ScreenFactory<*>>`
- Создать: `sample/windows/src/desktopTest/kotlin/io/github/nakulov/strata/sample/windows/WindowsScreensSpec.kt` — экраны примера
- Создать: `sample/windows/src/desktopTest/kotlin/io/github/nakulov/strata/sample/windows/WindowsScreensSpecData.kt` — тексты экранов

PR 3 — второе окно в демо десктопа:
- Изменить: `sample/app-desktop/build.gradle.kts:12` — зависимость `projects.sample.windows`
- Создать: `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/OpenWindows.kt` — открытые дополнительные окна; вход: `open(start: Route)`, `close(id: Int)`, `windows: Map<Int, Route>`
- Создать: `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/WindowContent.kt` — содержимое окна: держатель, обработчик на корне, хост; вход: `WindowContent(screens: Screens, start: Route, rootBackAction: () -> Unit)`
- Изменить: `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/navigation/DemoScreens.kt:30` — `createDemoScreens(opener, logger)`, пункт «Пример: окна»
- Изменить: `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/DemoApp.kt` — экраны параметром
- Изменить: `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/Main.kt` — окна из `OpenWindows`
- Создать: `sample/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/app/desktop/OpenWindowsSpec.kt` — открытие и закрытие окон
- Создать: `sample/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/app/desktop/OpenWindowsSpecData.kt` — ожидаемые наборы окон
- Создать: `sample/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/app/desktop/WindowContentSpec.kt` — «назад» на корне окна и над страницей
- Создать: `sample/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/app/desktop/WindowContentSpecData.kt` — тексты страниц
- Создать: `sample/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/app/desktop/AppBackInput.kt` — «назад» платформы для теста
- Создать: `sample/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/app/desktop/AppBackInputEffect.kt` — подключает вход к диспетчеру
- Изменить: `sample/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/app/desktop/DemoAppSpec.kt` — `DemoApp(screens)`, случай «Пример: окна»
- Изменить: `sample/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/app/desktop/DemoAppSpecData.kt` — тексты пункта «окна»

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подход и архитектура: из груминга — библиотека не берёт решения приложения на десктопе: клавиши, корень и открытие окон — за приложением; библиотека документирует границы и закрепляет их тестами.
- Подходы: из груминга — «библиотека не берёт решения приложения на десктопе».
- Решения:
  - тесты PR 1 проверяют уже существующее поведение — красного прогона нет; упал — это находка в библиотеке: ⚠️ и к пользователю, код библиотеки без согласия не правим;
  - «держатель получает `onCleared`» проверяется через ViewModel экранов окна: у `NavigationHolderViewModel` нет наблюдаемого `onCleared`, а хранилища записей Nav3 живут в хранилище владельца окна и очищаются вместе с ним — изменено при плане;
  - пример — экраны-функции (как `sample/tabs`), окно открывает `WindowOpener`, его реализует приложение; Router примера не используется — выбор пользователя при плане (вариант А), чтобы PR 2 уложился в лимит;
  - лог очистки страниц — существующий `StrataNavigationLogger`, а не новая обёртка; реализацию с `System.err` приложение создаёт в точке входа `Main.kt` (исключена из покрытия) — системный вызов только в реализации обёртки;
  - Esc на корне второго окна закрывает окно, на корне главного — ничего: пример решения приложения на корне;
  - тестовый вход «назад» в `app-desktop` (`AppBackInput`, `AppBackInputEffect`) — копия `HostBackInput` из тестов `strata-navigation`: тесты модуля другому модулю не видны; вынос в `strata-navigation-test` меняет публичный API тестового модуля — дублирование (2 файла по ~10 строк) проще.
- Как вписывается в систему: у каждого окна свой `ViewModelStoreOwner` CMP → свой держатель; результат и команды между окнами — через состояние приложения.
- Обратная совместимость: не нужна — публичный API библиотеки не меняется; `DemoApp` и `createDemoScreens` — код примера.
- Запасной: свой класс `TestWindowOwner` в тестах — повтор `DefaultArchitectureComponentsOwner` (код — в задаче 4, «Запасной путь») — переходим, если `createTestWindowOwner` с `@OptIn(InternalComposeUiApi::class)` не компилируется.
- Отклонено:
  - параметр `onRootBack` у `StrataNavHost` — выбор приложения в библиотеке, на Android забирает «назад» у системы;
  - набор клавиш параметром библиотеки, Esc по умолчанию только закрывает записи поверх — привязка клавиш вне зоны библиотеки;
  - тест с настоящим `Window` — медленный и хрупкий тест на код CMP;
  - команда открытия окна в библиотеке — открытие окна — состояние приложения (`groom-1.md:81`);
  - пример с полным стеком Feature/Router/ViewModel — ≈ 10 файлов сверх, PR не укладывается в лимит.

## Технические детали
- Структуры данных: `WindowsRoute` — `Home` (`@SerialName("windows_home")`), `Page(number: Int)` (`@SerialName("windows_page")`); `OpenWindows` — `SnapshotStateMap<Int, Route>`, ключ — номер открытия (два окна с одним стартом — разные окна).
- Поток «назад» на десктопе: Esc → (если не взял элемент в фокусе и `onKeyEvent` окна) диспетчер `navigationevent` окна → последний добавленный включённый обработчик: Compose `Dialog` → `NavDisplay` (видимых записей > 1) или свой обработчик `StrataNavHost` (`canGoBack`) → обработчик приложения, добавленный до хоста.
- Тестовое окно: `DefaultArchitectureComponentsOwner(enforceMainThread = false)` + `enableSavedStateHandles()`; закрытие — композиция окна уходит, затем `viewModelStore.clear()` (как CMP при `DESTROYED`, `PlatformOwnerProvider.skiko.kt:97`).

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: поведение «назад» и окон на десктопе закреплено в библиотеке
  - [x] Задача 1: KDoc `holder.back()` и `StrataNavHost`
  - [x] Задача 2: Compose `Dialog` на экране закрывается «назад» первым
  - [x] Задача 3: обработчик приложения до хоста получает «назад» только на корне
  - [x] Задача 4: держатели двух окон независимы
  - [x] Приёмка
- PR 2: модуль примера «окна»
  - [x] Задача 5: модуль `sample/windows` с экранами и `WindowOpener`
  - [x] Приёмка
- PR 3: второе окно в демо десктопа
  - [x] Задача 6: `OpenWindows` — открытые окна приложения
  - [x] Задача 7: `WindowContent` — окно с обработчиком на корне
  - [x] Задача 8: демо десктопа открывает пример и второе окно
  - [x] Приёмка

**После завершения** (внешнее, без чекбоксов):
- ручная проверка в `./gradlew :sample:app-desktop:run` — раздел «После завершения»;
- комментарий в #1: решение `groom-1.md:81` изменено в #8 (уже записан при груминге — проверить).

## PR 1: поведение «назад» и окон на десктопе закреплено в библиотеке
**Объём:** KDoc `NavigationHolder.kt`, `StrataNavHost.kt`; тесты и вспомогательные файлы в `strata-navigation/src/desktopTest/.../host/`; ≈ 10 файлов

### Задача 1: KDoc `holder.back()` и `StrataNavHost`
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/holder/NavigationHolder.kt:54` — KDoc `back()`
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/StrataNavHost.kt:21-28` — KDoc хоста

Тест: не применим — меняется только KDoc, поведения нет; проверка формата — detekt в `check`.

- [x] 1. KDoc `back()` в `NavigationHolder.kt` — было:
  ```kotlin
      /** «Назад» по активному пути: снимает верхнюю запись или возвращает на стартовую вкладку. */
      public fun back(): CommandResult {
  ```
  стало:
  ```kotlin
      /**
       * «Назад» по активному пути: снимает верхнюю запись или возвращает на стартовую вкладку. Вызов идёт мимо
       * диспетчера `navigationevent`: обработчики поверх экрана — обычный Compose `Dialog`, свой
       * `NavigationBackHandler` — его не получают, и пользователь уходит с экрана вместо закрытия диалога. «Назад» от
       * пользователя — клавишу, кнопку мыши — приложение отправляет в диспетчер своим `NavigationEventInput`, а не
       * вызовом `back()`.
       */
      public fun back(): CommandResult {
  ```
- [x] 2. KDoc `StrataNavHost` — было:
  ```kotlin
  /**
   * Рисует дерево навигации [holder] через Navigation 3: у каждой записи дерева — свои ViewModel и `rememberSaveable`,
   * запись фоновой вкладки хранит их, пока она в дереве. «Назад» и predictive back — `holder.back()`; на корне
   * контейнера с нестартовой вкладкой «назад» возвращает на стартовую, на корне без контейнера — уходит платформе.
  ```
  стало:
  ```kotlin
  /**
   * Рисует дерево навигации [holder] через Navigation 3: у каждой записи дерева — свои ViewModel и `rememberSaveable`,
   * запись фоновой вкладки хранит их, пока она в дереве. «Назад» и predictive back — `holder.back()`; на корне
   * контейнера с нестартовой вкладкой «назад» возвращает на стартовую, на корне без контейнера — уходит платформе.
   * Поведение на корне решает приложение: свой `NavigationBackHandler` в окне до `StrataNavHost` получает «назад»,
   * когда стеку некуда возвращаться; без него на Android работает система, на десктопе — ничего. Обработчик
   * приложения регистрируется раньше хоста: диспетчер отдаёт «назад» последнему добавленному включённому
   * обработчику, и обработчик, добавленный позже (например, пересозданный по смене ключа), перехватит «назад» у
   * стека. Клавиши «назад» хост не привязывает: на десктопе Esc уходит в «назад» по правилу Compose Multiplatform,
   * если его не взял элемент в фокусе; другие клавиши и кнопку мыши «назад» привязывает приложение. У каждого окна —
   * свой держатель (`rememberNavigationHolder` в окне) и свой хост.
  ```
  (остальные строки KDoc — со строки «[sceneStrategies] — свои стратегии…» — без изменений.)
- [x] 3. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 4. Коммит — «KDoc: «назад» мимо диспетчера и обработчик приложения на корне»

### Задача 2: Compose `Dialog` на экране закрывается «назад» первым
- Изменить: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/HostEvents.kt` — `onDialogDismissed()`
- Создать: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/ComposeDialogTestScreen.kt`
- Изменить: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/StrataNavHostSpecData.kt` — `HOST_COMPOSE_DIALOG_TEXT`, `makeHostComposeDialogScreens`
- Изменить: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/StrataNavHostSpec.kt` — случай

Тест существующего поведения: кода библиотеки нет, красного прогона нет. Упал — ⚠️, к пользователю, библиотеку не правим.

- [x] 1. Тест: «обычный Compose Dialog на экране — «назад» закрывает только диалог».
  `HostEvents.kt` — добавить после `onViewModelCleared`:
  ```kotlin
      fun onDialogDismissed()
  ```
  `ComposeDialogTestScreen.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.getValue
  import androidx.compose.runtime.mutableStateOf
  import androidx.compose.runtime.remember
  import androidx.compose.runtime.setValue
  import androidx.compose.ui.window.Dialog
  import androidx.lifecycle.ViewModel
  import androidx.lifecycle.viewmodel.compose.viewModel

  // Исключение KT-TEST-6: экран теста хоста с обычным Compose Dialog — не записью стека. Диалог открыт сразу, его
  // закрытие и очистка ViewModel экрана отмечаются в событиях: по ним видно, кого закрыл «назад» — диалог или экран.
  @Composable
  fun ComposeDialogTestScreen(label: String, events: HostEvents) {
      var isDialogShown by remember { mutableStateOf(value = true) }
      viewModel<ViewModel> {
          object : ViewModel() {
              override fun onCleared() {
                  events.onViewModelCleared(label)
              }
          }
      }
      BasicText(text = label)
      if (isDialogShown) {
          Dialog(
              onDismissRequest = {
                  isDialogShown = false
                  events.onDialogDismissed()
              },
          ) {
              BasicText(text = HOST_COMPOSE_DIALOG_TEXT)
          }
      }
  }
  ```
  `StrataNavHostSpecData.kt` — константа после `HOST_PROFILE_TAB` и функция после `makeHostLifecycleScreens`:
  ```kotlin
  const val HOST_COMPOSE_DIALOG_TEXT = "Обычный диалог"
  ```
  ```kotlin
  // Главный экран открывает элемент; элемент держит обычный Compose Dialog, а не запись-диалог стека.
  fun makeHostComposeDialogScreens(events: HostEvents): Screens {
      return Screens(
          setOf(
              screen<TestRoute.Home> { _ ->
                  RouteTestScreen(
                      HOST_HOME_LABEL,
                      makeOpenItemCommand(),
                      events,
                  )
              },
              screen<TestRoute.Item> { _ -> ComposeDialogTestScreen(HOST_ITEM_LABEL, events) },
          ),
      )
  }
  ```
  `StrataNavHostSpec.kt` — держатель после `shellHolder`:
  ```kotlin
      val composeDialogHolder = createDetachedNavigationHolder(
          makeHostComposeDialogScreens(events),
          TestRoute.Home,
          logger,
      )
  ```
  случай после «диалог закрыт по Esc»:
  ```kotlin
      given(name = "обычный Compose Dialog на экране — «назад» закрывает только диалог") {
          excludeRecords {
              events.equals(any())
              events.onResult(any())
              events.onExecuted(any())
          }
          `when` {
              runComposeUiTest {
                  setContent {
                      HostBackInputEffect(backInput)
                      StrataNavHost(composeDialogHolder)
                  }
                  onNodeWithText(HOST_HOME_LABEL).performClick()
                  waitForIdle()
                  backInput.back()
                  waitForIdle()
                  onNodeWithText(HOST_COMPOSE_DIALOG_TEXT).assertDoesNotExist()
                  onNodeWithText(HOST_ITEM_LABEL).assertExists()
              }
              then {
                  verifySequence {
                      events.onShown(label = HOST_HOME_LABEL, count = HOST_FIRST_SHOW)
                      events.onDialogDismissed()
                  }
              }
          }
      }
  ```
- [x] 2. Запустить `./gradlew :strata-navigation:desktopTest --tests '*StrataNavHostSpec*'` — `BUILD SUCCESSFUL`. Упал на `events.onViewModelCleared(Элемент)` вместо `onDialogDismissed` — диалог не получил «назад» первым: ⚠️, стоп, к пользователю.
- [x] 3. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 4. Коммит — тест и вспомогательные файлы вместе: «Тест: «назад» закрывает обычный Compose Dialog, а не экран»

### Задача 3: обработчик приложения до хоста получает «назад» только на корне
- Изменить: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/HostEvents.kt` — `onAppBack()`
- Создать: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/AppBackHandler.kt`
- Изменить: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/StrataNavHostSpec.kt` — два случая

Тест существующего поведения — как в задаче 2.

- [x] 1. Тесты: «обработчик приложения до хоста — «назад» на корне», «обработчик приложения до хоста — «назад» над записью уходит стеку».
  `HostEvents.kt` — добавить после `onDialogDismissed`:
  ```kotlin
      fun onAppBack()
  ```
  `AppBackHandler.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.runtime.Composable
  import androidx.navigationevent.NavigationEventInfo
  import androidx.navigationevent.compose.NavigationBackHandler
  import androidx.navigationevent.compose.rememberNavigationEventState

  /** Обработчик «назад» приложения в окне: стоит до хоста и отмечает в [events], что «назад» дошёл до приложения. */
  @Composable
  fun AppBackHandler(events: HostEvents) {
      NavigationBackHandler(
          state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
          isBackEnabled = true,
          onBackCompleted = { events.onAppBack() },
      )
  }
  ```
  `StrataNavHostSpec.kt` — случаи после ««назад» на корне уходит платформе, а не держателю»:
  ```kotlin
      given(name = "обработчик приложения до хоста — «назад» на корне") {
          excludeRecords {
              events.equals(any())
              events.onResult(any())
              events.onExecuted(any())
          }
          `when` {
              runComposeUiTest {
                  setContent {
                      HostBackInputEffect(backInput)
                      AppBackHandler(events)
                      StrataNavHost(itemHolder)
                  }
                  waitForIdle()
                  backInput.back()
                  waitForIdle()
              }
              then {
                  verifySequence {
                      events.onShown(label = HOST_HOME_LABEL, count = HOST_FIRST_SHOW)
                      events.onAppBack()
                  }
              }
          }
      }
      given(name = "обработчик приложения до хоста — «назад» над записью уходит стеку") {
          excludeRecords {
              events.equals(any())
              events.onResult(any())
              events.onExecuted(any())
          }
          `when` {
              runComposeUiTest {
                  setContent {
                      HostBackInputEffect(backInput)
                      AppBackHandler(events)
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
  ```
- [x] 2. Запустить `./gradlew :strata-navigation:desktopTest --tests '*StrataNavHostSpec*'` — `BUILD SUCCESSFUL`. Упал на «корне» без `onAppBack` или «над записью» с `onAppBack` — предположение груминга о диспетчере (п. 2/4) неверно: ⚠️, стоп, к пользователю.
- [x] 3. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 4. Коммит — «Тест: обработчик приложения до хоста получает «назад» только на корне»

### Задача 4: держатели двух окон независимы
- Создать: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/TestWindowOwner.kt`
- Создать: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/TestWindow.kt`
- Изменить: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/RememberNavigationHolderSpec.kt` — случай «два окна»

Тест существующего поведения — как в задаче 2.

- [x] 1. Тест: «два окна: переход в первом, второе закрыто».
  `TestWindowOwner.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.ui.InternalComposeUiApi
  import androidx.compose.ui.platform.DefaultArchitectureComponentsOwner
  import androidx.lifecycle.enableSavedStateHandles

  // Исключение KT-TEST-6: владелец окна для теста — как у окна CMP (ComposeContainer.desktop.kt:146,211): своё
  // хранилище ViewModel и SavedStateRegistry с SavedStateHandle. Lifecycle без проверки потока — тест не на главном.
  @OptIn(InternalComposeUiApi::class)
  fun createTestWindowOwner(): DefaultArchitectureComponentsOwner {
      val owner = DefaultArchitectureComponentsOwner(enforceMainThread = false)
      owner.enableSavedStateHandles()
      return owner
  }
  ```
  `TestWindow.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.CompositionLocalProvider
  import androidx.lifecycle.ViewModelStoreOwner
  import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.screen.Screens

  // Исключение KT-TEST-6: окно в тесте. Держатель и хост — у своего владельца, как у окна CMP; закрытое окно
  // (isOpen = false) уходит из композиции, как закрытый Window.
  @Composable
  fun TestWindow(
      owner: ViewModelStoreOwner,
      screens: Screens,
      logger: StrataNavigationLogger,
      isOpen: Boolean,
  ) {
      if (!isOpen) return
      CompositionLocalProvider(LocalViewModelStoreOwner provides owner) {
          val holder = rememberNavigationHolder(
              screens,
              TestRoute.Home,
              logger,
          )
          StrataNavHost(holder)
      }
  }
  ```
  `RememberNavigationHolderSpec.kt` — моки после `logger`:
  ```kotlin
      val firstWindowEvents = mockk<HostEvents>(relaxUnitFun = true)
      val secondWindowEvents = mockk<HostEvents>(relaxUnitFun = true)
  ```
  случай после «держатель владельца композиции»:
  ```kotlin
      given(name = "два окна: переход в первом, второе закрыто") {
          val firstOwner = createTestWindowOwner()
          val secondOwner = createTestWindowOwner()
          val isSecondOpen = mutableStateOf(value = true)
          excludeRecords {
              firstWindowEvents.equals(any())
              firstWindowEvents.onResult(any())
              firstWindowEvents.onExecuted(any())
              secondWindowEvents.equals(any())
          }
          `when` {
              runComposeUiTest {
                  setContent {
                      Column {
                          TestWindow(
                              owner = firstOwner,
                              screens = makeHostScreens(firstWindowEvents, makeOpenItemCommand()),
                              logger = logger,
                              isOpen = true,
                          )
                          TestWindow(
                              owner = secondOwner,
                              screens = makeHostScreens(secondWindowEvents, makeOpenItemCommand()),
                              logger = logger,
                              isOpen = isSecondOpen.value,
                          )
                      }
                  }
                  onAllNodesWithText(HOST_HOME_LABEL)
                      .onFirst()
                      .performClick()
                  waitForIdle()
                  isSecondOpen.value = false
                  waitForIdle()
                  secondOwner.viewModelStore.clear()
                  waitForIdle()
              }
              // По verifySequence на окно: порядок показа экранов двух окон в одном кадре — не поведение держателя.
              then {
                  verifySequence {
                      firstWindowEvents.onShown(label = HOST_HOME_LABEL, count = HOST_FIRST_SHOW)
                      firstWindowEvents.onShown(label = HOST_ITEM_LABEL, count = HOST_FIRST_SHOW)
                  }
                  verifySequence {
                      secondWindowEvents.onShown(label = HOST_HOME_LABEL, count = HOST_FIRST_SHOW)
                      secondWindowEvents.onViewModelCleared(HOST_HOME_LABEL)
                  }
              }
          }
      }
  ```
  импорты спеки: `androidx.compose.foundation.layout.Column`, `androidx.compose.runtime.mutableStateOf`, `androidx.compose.ui.test.onAllNodesWithText`, `androidx.compose.ui.test.onFirst`, `androidx.compose.ui.test.performClick`, `io.mockk.excludeRecords`.
  **Запасной путь** — только если `createTestWindowOwner` не компилируется (opt-in `InternalComposeUiApi` недоступен): `TestWindowOwner.kt` вместо функции — класс, повтор `DefaultArchitectureComponentsOwner` (`PlatformOwnerProvider.skiko.kt:55-97`):
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.lifecycle.HasDefaultViewModelProviderFactory
  import androidx.lifecycle.LifecycleOwner
  import androidx.lifecycle.LifecycleRegistry
  import androidx.lifecycle.SAVED_STATE_REGISTRY_OWNER_KEY
  import androidx.lifecycle.SavedStateViewModelFactory
  import androidx.lifecycle.VIEW_MODEL_STORE_OWNER_KEY
  import androidx.lifecycle.ViewModelProvider
  import androidx.lifecycle.ViewModelStore
  import androidx.lifecycle.ViewModelStoreOwner
  import androidx.lifecycle.enableSavedStateHandles
  import androidx.lifecycle.viewmodel.CreationExtras
  import androidx.lifecycle.viewmodel.MutableCreationExtras
  import androidx.savedstate.SavedStateRegistry
  import androidx.savedstate.SavedStateRegistryController
  import androidx.savedstate.SavedStateRegistryOwner

  // Исключение KT-TEST-6: владелец окна для теста — повтор владельца окна CMP (PlatformOwnerProvider.skiko.kt:55-97):
  // своё хранилище ViewModel и SavedStateRegistry с SavedStateHandle. Lifecycle без проверки потока — тест не на главном.
  class TestWindowOwner :
      ViewModelStoreOwner,
      LifecycleOwner,
      SavedStateRegistryOwner,
      HasDefaultViewModelProviderFactory {

      override val viewModelStore: ViewModelStore = ViewModelStore()
      override val lifecycle: LifecycleRegistry = LifecycleRegistry.createUnsafe(this)
      override val defaultViewModelProviderFactory: ViewModelProvider.Factory = SavedStateViewModelFactory()
      override val savedStateRegistry: SavedStateRegistry
          get() = savedStateController.savedStateRegistry
      override val defaultViewModelCreationExtras: CreationExtras
          get() {
              val extras = MutableCreationExtras()
              extras[SAVED_STATE_REGISTRY_OWNER_KEY] = this
              extras[VIEW_MODEL_STORE_OWNER_KEY] = this
              return extras
          }

      private val savedStateController = SavedStateRegistryController.create(this)

      init {
          savedStateController.performAttach()
          savedStateController.performRestore(savedState = null)
          enableSavedStateHandles()
      }
  }
  ```
  в спеке тогда `val firstOwner = TestWindowOwner()`, `val secondOwner = TestWindowOwner()`, без `InternalComposeUiApi` в `@OptIn`; переход — строкой ⚠️ в «Прогресс».
  спека использует тип владельца окна из `createTestWindowOwner()` — аннотация класса спеки: `@OptIn(ExperimentalTestApi::class, InternalComposeUiApi::class)` (импорт `androidx.compose.ui.InternalComposeUiApi`).
- [x] 2. Запустить `./gradlew :strata-navigation:desktopTest --tests '*RememberNavigationHolderSpec*'` — `BUILD SUCCESSFUL`. Упал на `onViewModelCleared` в первом окне или без него во втором — хранилища окон связаны: ⚠️, стоп, к пользователю. Не компилируется `DefaultArchitectureComponentsOwner` (`opt-in … InternalComposeUiApi`) — запасной путь из шага 1, ⚠️.
- [x] 3. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 4. Коммит — «Тест: держатели двух окон независимы»

### Приёмка
- [x] Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: KDoc на месте, три гарантии закреплены тестами
- [x] Крайние случаи обработаны: «назад» над записью при обработчике приложения уходит стеку; закрытие одного окна не трогает другое

## PR 2: модуль примера «окна»
**Объём:** `settings.gradle.kts`; `sample/windows/` — сборка, маршруты, `WindowOpener`, экраны, спека; ≈ 10 файлов

### Задача 5: модуль `sample/windows` с экранами и `WindowOpener`
- Изменить: `settings.gradle.kts:77` — `include(":sample:windows")`
- Создать: `sample/windows/build.gradle.kts`
- Создать: `sample/windows/src/commonMain/kotlin/io/github/nakulov/strata/sample/windows/WindowsRoute.kt`
- Создать: `sample/windows/src/commonMain/kotlin/io/github/nakulov/strata/sample/windows/WindowOpener.kt`
- Создать: `sample/windows/src/commonMain/kotlin/io/github/nakulov/strata/sample/windows/WindowsHome.kt`
- Создать: `sample/windows/src/commonMain/kotlin/io/github/nakulov/strata/sample/windows/WindowsPage.kt`
- Создать: `sample/windows/src/commonMain/kotlin/io/github/nakulov/strata/sample/windows/PageViewModel.kt`
- Создать: `sample/windows/src/commonMain/kotlin/io/github/nakulov/strata/sample/windows/WindowsScreens.kt`
- Создать: `sample/windows/src/desktopTest/kotlin/io/github/nakulov/strata/sample/windows/WindowsScreensSpec.kt`
- Создать: `sample/windows/src/desktopTest/kotlin/io/github/nakulov/strata/sample/windows/WindowsScreensSpecData.kt`

Новый код.

- [x] 1. Тест: экраны примера.
  `WindowsScreensSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.windows

  const val FIRST_PAGE = 1
  const val OPEN_WINDOW_TEXT = "Новое окно"
  const val OPEN_PAGE_TEXT = "Открыть страницу"
  const val NEXT_TEXT = "Дальше"
  const val SECOND_PAGE_TEXT = "Страница 2"
  const val SHOW_DIALOG_TEXT = "Показать диалог"
  const val DIALOG_TEXT = "Esc закрывает только диалог"
  const val INPUT_HINT_TEXT = "Esc в поле ввода не уводит назад"
  const val TYPED_TEXT = "Текст"
  const val FIRST_PAGE_CLEARED_TEXT = "Очищена ViewModel страницы 1"
  ```
  `WindowsScreensSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.windows

  import androidx.compose.ui.geometry.Offset
  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.click
  import androidx.compose.ui.test.isRoot
  import androidx.compose.ui.test.onFirst
  import androidx.compose.ui.test.onNodeWithText
  import androidx.compose.ui.test.performClick
  import androidx.compose.ui.test.performTextReplacement
  import androidx.compose.ui.test.performTouchInput
  import androidx.compose.ui.test.runComposeUiTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.host.StrataNavHost
  import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.test.testNavigationHolder
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.mockk
  import io.mockk.verifySequence

  @OptIn(ExperimentalTestApi::class)
  class WindowsScreensSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val opener = mockk<WindowOpener>(relaxUnitFun = true)
      val pageLogger = mockk<StrataNavigationLogger>(relaxUnitFun = true)
      // Мок без заглушек: предупреждение держателя роняет тест.
      val holderLogger = mockk<StrataNavigationLogger>()
      val holder = testNavigationHolder(
          Screens(createWindowsScreens(opener, pageLogger)),
          WindowsRoute.Home,
          holderLogger,
      )

      given(name = "новое окно") {
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder) }
                  onNodeWithText(OPEN_WINDOW_TEXT).performClick()
                  waitForIdle()
              }
              then {
                  verifySequence { opener.open(WindowsRoute.Page(number = FIRST_PAGE)) }
              }
          }
      }

      given(name = "страница и следующая страница в том же окне") {
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder) }
                  onNodeWithText(OPEN_PAGE_TEXT).performClick()
                  onNodeWithText(NEXT_TEXT).performClick()
                  waitForIdle()
                  then {
                      onNodeWithText(SECOND_PAGE_TEXT).assertExists()
                  }
              }
          }
      }

      given(name = "страница закрыта «назад»") {
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder) }
                  onNodeWithText(OPEN_PAGE_TEXT).performClick()
                  waitForIdle()
                  holder.back()
                  waitForIdle()
              }
              then {
                  verifySequence { pageLogger.warn(FIRST_PAGE_CLEARED_TEXT) }
              }
          }
      }

      given(name = "диалог показан и закрыт касанием вне него") {
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder) }
                  onNodeWithText(SHOW_DIALOG_TEXT).performClick()
                  waitForIdle()
                  onNodeWithText(DIALOG_TEXT).assertExists()
                  onAllNodes(isRoot())
                      .onFirst()
                      .performTouchInput { click(position = Offset.Zero) }
                  waitForIdle()
                  then {
                      onNodeWithText(DIALOG_TEXT).assertDoesNotExist()
                  }
              }
          }
      }

      given(name = "текст в поле ввода") {
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder) }
                  onNodeWithText(INPUT_HINT_TEXT).performTextReplacement(TYPED_TEXT)
                  waitForIdle()
                  then {
                      onNodeWithText(TYPED_TEXT).assertExists()
                  }
              }
          }
      }
  })
  ```
- [x] 2. Минимальный код.
  `settings.gradle.kts` — после `include(":sample:wizard")`:
  ```kotlin
  include(":sample:windows")
  ```
  `sample/windows/build.gradle.kts`:
  ```kotlin
  plugins {
      alias(libs.plugins.strata.sample.library)
      alias(libs.plugins.strata.serialization)
  }

  kotlin {
      sourceSets {
          commonMain.dependencies {
              // ScreenFactory, Route и StrataNavigationLogger — в API модуля: приложение кладёт фабрики в свой Screens
              // и передаёт лог страниц.
              api(projects.strataNavigation)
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
  `WindowsRoute.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.windows

  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  // Без @Serializable: родитель не корень сериализации — Screens сохраняет маршруты полиморфно по классам экранов.
  /**
   * Маршруты примера «окна»: [Home] — главный экран примера, [Page] — страница стека окна; второе окно открывается
   * с [Page].
   */
  sealed interface WindowsRoute : Route {

      @Serializable
      @SerialName("windows_home")
      data object Home : WindowsRoute

      @Serializable
      @SerialName("windows_page")
      data class Page(
          @SerialName("number")
          val number: Int,
      ) : WindowsRoute
  }
  ```
  `WindowOpener.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.windows

  import io.github.nakulov.strata.navigation.Route

  /**
   * Открывает новое окно приложения со стеком от [open]`(start)`. Открытие окна — не команда навигации: окно, его
   * держатель и хост создаёт приложение, у окна — свой стек.
   */
  fun interface WindowOpener {

      fun open(start: Route)
  }
  ```
  `WindowsHome.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.windows

  import androidx.compose.foundation.background
  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.layout.padding
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.foundation.text.BasicTextField
  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.getValue
  import androidx.compose.runtime.mutableStateOf
  import androidx.compose.runtime.remember
  import androidx.compose.runtime.saveable.rememberSaveable
  import androidx.compose.runtime.setValue
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.graphics.Color
  import androidx.compose.ui.unit.dp
  import androidx.compose.ui.window.Dialog
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.host.LocalNavigator

  private const val SCREEN_PADDING = 16
  private const val FIRST_PAGE = 1
  private const val TITLE = "Окна и Esc"
  private const val INPUT_HINT = "Esc в поле ввода не уводит назад"
  private const val SHOW_DIALOG = "Показать диалог"
  private const val DIALOG_TEXT = "Esc закрывает только диалог"
  private const val OPEN_PAGE = "Открыть страницу"
  private const val OPEN_WINDOW = "Новое окно"

  // Главный экран примера: поле ввода и обычный Compose Dialog — для ручной проверки Esc; страница в этом окне и
  // новое окно со своим стеком.
  @Composable
  internal fun WindowsHome(opener: WindowOpener) {
      val navigator = LocalNavigator.current
      var text by rememberSaveable { mutableStateOf(value = INPUT_HINT) }
      var isDialogShown by remember { mutableStateOf(value = false) }
      Column(
          modifier = Modifier.background(Color.White)
              .padding(all = SCREEN_PADDING.dp),
      ) {
          BasicText(text = TITLE)
          BasicTextField(value = text, onValueChange = { value -> text = value })
          BasicText(text = SHOW_DIALOG, modifier = Modifier.clickable { isDialogShown = true })
          BasicText(
              text = OPEN_PAGE,
              modifier = Modifier.clickable {
                  navigator.execute(NavigationCommand.Push(route = WindowsRoute.Page(number = FIRST_PAGE)))
              },
          )
          BasicText(
              text = OPEN_WINDOW,
              modifier = Modifier.clickable { opener.open(WindowsRoute.Page(number = FIRST_PAGE)) },
          )
      }
      if (isDialogShown) {
          Dialog(onDismissRequest = { isDialogShown = false }) {
              BasicText(
                  text = DIALOG_TEXT,
                  modifier = Modifier.background(Color.White)
                      .padding(all = SCREEN_PADDING.dp),
              )
          }
      }
  }
  ```
  `WindowsPage.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.windows

  import androidx.compose.foundation.background
  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.layout.padding
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.graphics.Color
  import androidx.compose.ui.unit.dp
  import androidx.lifecycle.viewmodel.compose.viewModel
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.host.LocalNavigator
  import io.github.nakulov.strata.navigation.log.StrataNavigationLogger

  private const val SCREEN_PADDING = 16
  private const val PAGE_PREFIX = "Страница "
  private const val NEXT = "Дальше"

  // Страница стека окна: следующая — в том же окне. ViewModel страницы пишет очистку в лог: при уходе «назад» и при
  // закрытии окна.
  @Composable
  internal fun WindowsPage(route: WindowsRoute.Page, logger: StrataNavigationLogger) {
      val navigator = LocalNavigator.current
      viewModel { PageViewModel(route.number, logger) }
      Column(
          modifier = Modifier.background(Color.White)
              .padding(all = SCREEN_PADDING.dp),
      ) {
          BasicText(text = PAGE_PREFIX + route.number)
          BasicText(
              text = NEXT,
              modifier = Modifier.clickable {
                  navigator.execute(NavigationCommand.Push(route = WindowsRoute.Page(number = route.number + 1)))
              },
          )
      }
  }
  ```
  `PageViewModel.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.windows

  import androidx.lifecycle.ViewModel
  import io.github.nakulov.strata.navigation.log.StrataNavigationLogger

  private const val CLEARED_PREFIX = "Очищена ViewModel страницы "

  // Очистка видна в логе: по ней вручную проверяется, что закрытое окно освобождает ViewModel своих экранов.
  internal class PageViewModel(
      private val number: Int,
      private val logger: StrataNavigationLogger,
  ) : ViewModel() {

      override fun onCleared() {
          logger.warn(CLEARED_PREFIX + number)
      }
  }
  ```
  `WindowsScreens.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.windows

  import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.screen.ScreenFactory
  import io.github.nakulov.strata.navigation.screen.screen

  /**
   * Экраны примера «окна» для `Screens` приложения: пример открывается маршрутом [WindowsRoute.Home]. Новое окно
   * открывает [opener] приложения; страницы пишут очистку своих ViewModel в [logger].
   */
  fun createWindowsScreens(opener: WindowOpener, logger: StrataNavigationLogger): Set<ScreenFactory<*>> {
      return setOf(
          screen<WindowsRoute.Home> { _ -> WindowsHome(opener) },
          screen<WindowsRoute.Page> { route -> WindowsPage(route, logger) },
      )
  }
  ```
- [x] 3. Запустить `./gradlew :sample:windows:desktopTest --tests '*WindowsScreensSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:windows:check` — `BUILD SUCCESSFUL` (порог покрытия 100)
- [x] 5. Коммит — тест и код вместе: «Модуль примера «окна»: экраны и открытие окна приложением»

### Приёмка
- [x] Запустить `./gradlew :sample:windows:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: модуль собирается, экраны открываются, `WindowOpener` вызывается с `Page(1)`
- [x] Крайние случаи обработаны: очистка ViewModel страницы при уходе «назад» пишется в лог

## PR 3: второе окно в демо десктопа
**Объём:** `sample/app-desktop/` — сборка, `OpenWindows`, `WindowContent`, `Main.kt`, `DemoApp.kt`, `DemoScreens.kt`, спеки и тестовый вход «назад»; ≈ 14 файлов

### Задача 6: `OpenWindows` — открытые окна приложения
- Изменить: `sample/app-desktop/build.gradle.kts:12` — `implementation(projects.sample.windows)`
- Создать: `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/OpenWindows.kt`
- Создать: `sample/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/app/desktop/OpenWindowsSpec.kt`
- Создать: `sample/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/app/desktop/OpenWindowsSpecData.kt`

Новый код.

- [x] 1. Тест.
  `OpenWindowsSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.app.desktop

  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.sample.windows.WindowsRoute

  const val FIRST_WINDOW_ID = 0
  const val SECOND_WINDOW_ID = 1

  fun makeTwoWindows(): Map<Int, Route> {
      return mapOf(
          FIRST_WINDOW_ID to WindowsRoute.Page(number = 1),
          SECOND_WINDOW_ID to WindowsRoute.Page(number = 1),
      )
  }

  fun makeSecondWindowOnly(): Map<Int, Route> {
      return mapOf(SECOND_WINDOW_ID to WindowsRoute.Page(number = 1))
  }
  ```
  `OpenWindowsSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.app.desktop

  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.sample.windows.WindowsRoute
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.shouldBe

  class OpenWindowsSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val openWindows = OpenWindows()

      given(name = "два окна с одним стартом") {
          `when` {
              openWindows.open(WindowsRoute.Page(number = 1))
              openWindows.open(WindowsRoute.Page(number = 1))
              then {
                  openWindows.windows shouldBe makeTwoWindows()
              }
          }
      }

      given(name = "первое из двух окон закрыто") {
          `when` {
              openWindows.open(WindowsRoute.Page(number = 1))
              openWindows.open(WindowsRoute.Page(number = 1))
              openWindows.close(FIRST_WINDOW_ID)
              then {
                  openWindows.windows shouldBe makeSecondWindowOnly()
              }
          }
      }
  })
  ```
- [x] 2. Минимальный код.
  `sample/app-desktop/build.gradle.kts` — после `implementation(projects.sample.palette)`:
  ```kotlin
      implementation(projects.sample.windows)
  ```
  `OpenWindows.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.app.desktop

  import androidx.compose.runtime.mutableStateMapOf
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.sample.windows.WindowOpener

  // Дополнительные окна приложения: пример просит окно через WindowOpener, Main рисует Window на каждое. Ключ — номер
  // открытия: два окна с одним стартом — разные окна. Карта — snapshot: Main перерисовывает окна при открытии и
  // закрытии.
  class OpenWindows : WindowOpener {

      val windows: Map<Int, Route>
          get() = windowsById.toMap()

      private val windowsById = mutableStateMapOf<Int, Route>()

      private var nextId = 0

      override fun open(start: Route) {
          windowsById[nextId] = start
          nextId += 1
      }

      fun close(id: Int) {
          windowsById.remove(id)
      }
  }
  ```
- [x] 3. Запустить `./gradlew :sample:app-desktop:test --tests '*OpenWindowsSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:app-desktop:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — «Открытые окна демо десктопа»

### Задача 7: `WindowContent` — окно с обработчиком на корне
- Создать: `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/WindowContent.kt`
- Создать: `sample/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/app/desktop/AppBackInput.kt`
- Создать: `sample/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/app/desktop/AppBackInputEffect.kt`
- Создать: `sample/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/app/desktop/WindowContentSpec.kt`
- Создать: `sample/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/app/desktop/WindowContentSpecData.kt`
- Изменить: `sample/app-desktop/build.gradle.kts` — `testImplementation(libs.mockk)` (плагин `strata.sample.desktop` mockk не подключает)
- Изменить (только если не разрешается `navigationevent`, шаг 2): `sample/app-desktop/build.gradle.kts` — `implementation(libs.navigation3.ui)`

Новый код.

- [x] 1. Тест.
  `AppBackInput.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.app.desktop

  import androidx.navigationevent.NavigationEventInput

  /** «Назад» платформы для теста: `runComposeUiTest` не передаёт Esc в диспетчер, вход отправляет «назад» напрямую. */
  class AppBackInput : NavigationEventInput() {

      fun back() {
          dispatchOnBackCompleted()
      }
  }
  ```
  `AppBackInputEffect.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.app.desktop

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.DisposableEffect
  import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner

  /** Подключает [input] к диспетчеру «назад» композиции на время её жизни. */
  @Composable
  fun AppBackInputEffect(input: AppBackInput) {
      val owner = checkNotNull(LocalNavigationEventDispatcherOwner.current) { "Нет владельца диспетчера «назад»" }
      val dispatcher = owner.navigationEventDispatcher
      DisposableEffect(dispatcher, input) {
          dispatcher.addInput(input)
          onDispose { dispatcher.removeInput(input) }
      }
  }
  ```
  `sample/app-desktop/build.gradle.kts` — в `dependencies` после `testImplementation(libs.compose.ui.test)`:
  ```kotlin
  testImplementation(libs.mockk)
  ```
  `WindowContentSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.app.desktop

  const val PAGE_NEXT = "Дальше"
  const val FIRST_PAGE_TITLE = "Страница 1"
  ```
  `WindowContentSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.app.desktop

  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.onNodeWithText
  import androidx.compose.ui.test.performClick
  import androidx.compose.ui.test.runComposeUiTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.sample.windows.WindowOpener
  import io.github.nakulov.strata.sample.windows.WindowsRoute
  import io.github.nakulov.strata.sample.windows.createWindowsScreens
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.confirmVerified
  import io.mockk.mockk
  import io.mockk.verifySequence

  @OptIn(ExperimentalTestApi::class)
  class WindowContentSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val rootBackAction = mockk<() -> Unit>(relaxed = true)
      val opener = mockk<WindowOpener>()
      val pageLogger = mockk<StrataNavigationLogger>(relaxUnitFun = true)
      val screens = Screens(createWindowsScreens(opener, pageLogger))
      val backInput = AppBackInput()

      given(name = "«назад» на корне окна") {
          `when` {
              runComposeUiTest {
                  setContent {
                      AppBackInputEffect(backInput)
                      WindowContent(
                          screens,
                          WindowsRoute.Page(number = 1),
                          rootBackAction,
                      )
                  }
                  waitForIdle()
                  backInput.back()
                  waitForIdle()
              }
              then {
                  verifySequence { rootBackAction() }
              }
          }
      }

      given(name = "«назад» над второй страницей окна") {
          `when` {
              runComposeUiTest {
                  setContent {
                      AppBackInputEffect(backInput)
                      WindowContent(
                          screens,
                          WindowsRoute.Page(number = 1),
                          rootBackAction,
                      )
                  }
                  onNodeWithText(PAGE_NEXT).performClick()
                  waitForIdle()
                  backInput.back()
                  waitForIdle()
                  then {
                      onNodeWithText(FIRST_PAGE_TITLE).assertExists()
                      confirmVerified(rootBackAction)
                  }
              }
          }
      }
  })
  ```
- [x] 2. Минимальный код — `WindowContent.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.app.desktop

  import androidx.compose.runtime.Composable
  import androidx.navigationevent.NavigationEventInfo
  import androidx.navigationevent.compose.NavigationBackHandler
  import androidx.navigationevent.compose.rememberNavigationEventState
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.host.StrataNavHost
  import io.github.nakulov.strata.navigation.host.rememberNavigationHolder
  import io.github.nakulov.strata.navigation.screen.Screens

  // Дополнительное окно: держатель — у владельца окна, у окна свой стек. «Назад» на корне стека получает обработчик
  // приложения: он зарегистрирован до хоста, и хост отдаёт ему «назад», когда стеку некуда возвращаться.
  @Composable
  fun WindowContent(
      screens: Screens,
      start: Route,
      rootBackAction: () -> Unit,
  ) {
      val holder = rememberNavigationHolder(screens, start)
      NavigationBackHandler(
          state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
          isBackEnabled = true,
          onBackCompleted = rootBackAction,
      )
      StrataNavHost(holder)
  }
  ```
  `androidx.navigationevent` приходит транзитивно: `strata-navigation` отдаёт `navigation3-ui` через `api` (`strata-navigation/build.gradle.kts:15`). Компиляция падает на `Unresolved reference: navigationevent` — в `sample/app-desktop/build.gradle.kts` после `implementation(projects.sample.windows)` добавить строку `implementation(libs.navigation3.ui)` и отметить ⚠️ в «Прогресс».
- [x] 3. Запустить `./gradlew :sample:app-desktop:test --tests '*WindowContentSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:app-desktop:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — «Окно демо десктопа: обработчик приложения на корне»

### Задача 8: демо десктопа открывает пример и второе окно
- Изменить: `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/navigation/DemoScreens.kt:30`
- Изменить: `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/DemoApp.kt`
- Изменить: `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/Main.kt`
- Изменить: `sample/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/app/desktop/DemoAppSpec.kt`
- Изменить: `sample/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/app/desktop/DemoAppSpecData.kt`

Изменение поведения: `DemoApp(screens)` и пункт «Пример: окна». Тест на старом коде не компилируется (`DemoApp()` без параметра) — красного прогона на проверке нет; шаги — как у нового кода.

- [x] 1. Тест.
  `DemoAppSpecData.kt` — добавить:
  ```kotlin
  const val OPEN_WINDOWS_SAMPLE = "Пример: окна"
  const val WINDOWS_TITLE = "Окна и Esc"
  ```
  `DemoAppSpec.kt` — уровень спеки (после `class DemoAppSpec : BehaviorSpec({`):
  ```kotlin
      isolationMode = IsolationMode.InstancePerRoot

      // Мок без заглушек: окна в этих случаях не открываются.
      val opener = mockk<WindowOpener>()
      val screens = createDemoScreens(opener, mockk<StrataNavigationLogger>(relaxUnitFun = true))
  ```
  во всех случаях `setContent { DemoApp() }` → `setContent { DemoApp(screens) }`; новый случай после «Пример: между модулями»:
  ```kotlin
      given(name = "пункт «Пример: окна»") {
          `when` {
              runComposeUiTest {
                  setContent { DemoApp(screens) }
                  onNodeWithText(OPEN_WINDOWS_SAMPLE).performClick()
                  waitForIdle()
                  then {
                      onNodeWithText(WINDOWS_TITLE).assertExists()
                  }
              }
          }
      }
  ```
  импорты: `io.github.nakulov.strata.navigation.log.StrataNavigationLogger`, `io.github.nakulov.strata.sample.app.desktop.navigation.createDemoScreens`, `io.github.nakulov.strata.sample.windows.WindowOpener`, `io.kotest.core.spec.IsolationMode`, `io.mockk.mockk`.
- [x] 2. Минимальный код.
  `DemoScreens.kt` — константа после `OPEN_MODULES_SAMPLE`:
  ```kotlin
  private const val OPEN_WINDOWS_SAMPLE = "Пример: окна"
  ```
  было:
  ```kotlin
  fun createDemoScreens(): Screens {
  ```
  ```kotlin
      return Screens(demoScreens + createTabsScreens() + createWizardScreens() + moduleScreens)
  }
  ```
  стало:
  ```kotlin
  // opener открывает окна примера «окна»; logger — куда страницы этого примера пишут очистку своих ViewModel.
  fun createDemoScreens(opener: WindowOpener, logger: StrataNavigationLogger): Screens {
  ```
  ```kotlin
      val sampleScreens = createTabsScreens() + createWizardScreens() + createWindowsScreens(opener, logger)
      return Screens(demoScreens + sampleScreens + moduleScreens)
  }
  ```
  в `createHomeScreen` после строки `OPEN_MODULES_SAMPLE to …`:
  ```kotlin
                  OPEN_WINDOWS_SAMPLE to NavigationCommand.Push(route = WindowsRoute.Home),
  ```
  импорты: `io.github.nakulov.strata.navigation.log.StrataNavigationLogger`, `io.github.nakulov.strata.sample.windows.WindowOpener`, `io.github.nakulov.strata.sample.windows.WindowsRoute`, `io.github.nakulov.strata.sample.windows.createWindowsScreens`.
  `DemoApp.kt` — целиком:
  ```kotlin
  package io.github.nakulov.strata.sample.app.desktop

  import androidx.compose.runtime.Composable
  import io.github.nakulov.strata.navigation.host.StrataNavHost
  import io.github.nakulov.strata.navigation.host.rememberNavigationHolder
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.sample.app.desktop.navigation.DemoRoute

  // Демо навигации в главном окне: держатель у владельца окна, хост рисует его дерево. Экраны — общие для всех окон
  // приложения. Обработчика на корне нет: Esc на корне главного окна ничего не делает.
  @Composable
  fun DemoApp(screens: Screens) {
      val holder = rememberNavigationHolder(screens, DemoRoute.Home)
      StrataNavHost(holder)
  }
  ```
  `Main.kt` — целиком:
  ```kotlin
  package io.github.nakulov.strata.sample.app.desktop

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.key
  import androidx.compose.runtime.remember
  import androidx.compose.ui.window.Window
  import androidx.compose.ui.window.application
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.sample.app.desktop.navigation.createDemoScreens

  private const val APP_TITLE = "Strata"
  private const val WINDOW_TITLE_PREFIX = "Strata — окно "

  fun main() {
      application {
          val openWindows = remember { OpenWindows() }
          // Реализация обёртки лога — в точке входа: только здесь системный вызов, остальной код видит интерфейс.
          val screens = remember {
              createDemoScreens(openWindows, StrataNavigationLogger { message -> System.err.println(message) })
          }
          Window(onCloseRequest = { exitApplication() }, title = APP_TITLE) {
              // Каталог примеров — задача #11; пока окно показывает демо навигации.
              DemoApp(screens)
          }
          for ((id, start) in openWindows.windows) {
              key(id) {
                  ExtraWindow(
                      id = id,
                      start = start,
                      screens = screens,
                      openWindows = openWindows,
                  )
              }
          }
      }
  }

  // Esc на корне дополнительного окна закрывает его — решение приложения, не библиотеки.
  @Composable
  private fun ExtraWindow(
      id: Int,
      start: Route,
      screens: Screens,
      openWindows: OpenWindows,
  ) {
      Window(onCloseRequest = { openWindows.close(id) }, title = WINDOW_TITLE_PREFIX + id) {
          WindowContent(
              screens,
              start,
              rootBackAction = { openWindows.close(id) },
          )
      }
  }
  ```
- [x] 3. Запустить `./gradlew :sample:app-desktop:test --tests '*DemoAppSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:app-desktop:check` — `BUILD SUCCESSFUL` (порог покрытия 100; `MainKt` исключён, `build.gradle.kts:34-43`)
- [x] 5. Коммит — «Демо десктопа: пример «окна» и второе окно со своим стеком»

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: второе окно открывается из примера, Esc на его корне его закрывает
- [x] Крайние случаи обработаны: «назад» над второй страницей окна уходит стеку, а не обработчику приложения; два окна с одним стартом — разные окна
- [x] Последний блок: критерии цели из «Обзора» — по пунктам

## Открыто
- нет

## После завершения
- Ручная проверка — `./gradlew :sample:app-desktop:run`, пункт «Пример: окна»:
  1. Поставить фокус в поле ввода, нажать Esc — экран остаётся «Окна и Esc». Если Esc из поля уводит назад, это поведение `BasicTextField` в CMP, а не библиотеки: комментарий в #8 с версией CMP; в примере текст поля и константа `INPUT_HINT` меняются на «Esc в поле ввода уводит назад — поведение Compose Multiplatform», без своего кода для Esc.
  2. «Показать диалог», Esc — закрывается только диалог, экран остаётся.
  3. «Открыть страницу», Esc — возврат на «Окна и Esc»; в консоли «Очищена ViewModel страницы 1».
  4. Esc на «Окна и Esc» — возврат на главный экран демо.
  5. Esc на главном экране демо — ничего не происходит: обработчика на корне главного окна нет.
  6. «Пример: окна» → «Новое окно» — открывается окно «Strata — окно 0» со «Страница 1»; «Дальше» в нём — «Страница 2», главное окно не меняется.
  7. Esc во втором окне — «Страница 1», в консоли «Очищена ViewModel страницы 2»; ещё Esc — окно закрывается, в консоли «Очищена ViewModel страницы 1».
  8. Открыть второе окно снова, «Дальше», закрыть крестиком — в консоли «Очищена ViewModel страницы 1» и «…страницы 2».
