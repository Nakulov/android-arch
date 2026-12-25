# Контейнер держит стеки, а не вкладки

**Цель:** API контейнера Strata говорит о стеках: один стек или несколько, а «назад» с первого экрана не первого стека настраивается при регистрации.
**Архитектура:** Сначала имена меняются послойно: сохранённое дерево, внутренние адреса, команда, область, регистрация. Затем к регистрации добавляются форма с одним стеком и `StackBack`. Последней правится логика жеста «назад» в хосте: когда откроется не предыдущая видимая запись, предпросмотра нет.
**Стек:** Kotlin Multiplatform, Compose Multiplatform, Navigation 3, kotlinx.serialization, Kotest + MockK.

---

## Ограничения
- Не трогать: `strata-core`, `strata-dagger`, `strata-dagger-ksp` — контейнера в них нет, объявление контейнера на Dagger — задача #275.
- В `strata-navigation-adaptive` — только тесты: его публичный API вкладок не называет.
- Свои имена семплов остаются: `TabsPanel`, `TabItem`, `SelectTab` в News, `activeTab` у панели. Там экран рисует вкладки.
- Имена тестовых экранов и их помощников остаются: `TestRoute.Tabs`, `TABS_ID`, `makeTabs…`, `tabCommand`, названия случаев о вкладках. Это тестовое приложение с вкладками, а не API.
- Новых модулей и пакетов нет.
- `StackBack` в сохранённое дерево не попадает: берётся из регистрации по маршруту контейнера.
- Правило STRATA-SCREEN-7 банка здесь не правится — Nakulov/engineering-standards#461, после слияния переименования.
- Изменено при плане (решение 3 груминга): ключи JSON — lowerCamelCase по `JSON-FMT-3`, а не `start_route` и `active_stack`. Заодно меняются `host_result` и `opener_id`: старое дерево всё равно не читается. Согласовано: пользователь, в плане, 2026-12-25 — все ключи дерева по правилу.

## Обзор
- Что реализуется: две формы регистрации (`startRouteFunction` и `stacksFunction`), `StackBack`, `scope.stacks`, `scope.activeStack`, `SelectStack`, `ContainerStack`; жест «назад» без ложного предпросмотра.
- Какую проблему решает, что даёт: у мастера вкладок нет, а сейчас он описан как «контейнер с одной вкладкой»; списку разделов навязан возврат на первый раздел. Имена нужны до контейнера на Dagger (#275).
- Как встраивается: форма с одним стеком передаёт прежней фабрике список из одного маршрута; дерево, команды и хост общие.
- Критерии цели:
  - `./gradlew build` зелёный;
  - в публичном API нет имён `Tab`: `git grep -n Tab -- 'strata-*/api/*'` ничего не находит (до работы — 36 строк);
  - мастер зарегистрирован через `startRouteFunction`;
  - тесты `ToStart`, `Close` и жеста проходят;
  - жест проверен вручную на Android.

## Контекст
- Сокращения путей в плане:
  - `nav/` — `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/`
  - `navTest/` — `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/`
  - `navDesktop/` — `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/`
  - `adaptiveTest/` — `strata-navigation-adaptive/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/adaptive/scene/`
  - `screen/` — `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/`
  - `listDetail/` — `sample/list-detail/src/commonMain/kotlin/io/github/nakulov/strata/sample/list/detail/`
  - `tabs/` — `sample/tabs/src/commonMain/kotlin/io/github/nakulov/strata/sample/tabs/`
- Номера строк — по `dev` 9e35781a. Предыдущие блоки их сдвигают: ищи строку по тексту «было».
- Паттерны: сборщики `screen` и `container` — `inline reified` с `@JvmName` у форм, которые на JVM совпадают (`nav/screen/ContainerBuilder.kt:74`); редьюсеры возвращают `Reduction`; данные спек — `<Имя>SpecData.kt`.
- Опыт на копии `dev` 9e35781a: код блоков 1, 6, 8 и 9 собран и проверен под прежними именами (`tabsFunction`, `StackAddress.Tab`, `activeTab`). `./gradlew build` прошёл с кодом 0 для блоков 6, 8 и 9; для блока 1 прошли `detektTestDesktop` и `desktopTest` модуля. Переименования блоков 2–5 и 7 на копии не прогонялись, жест на Android-устройстве — тоже.
- Команды:
  - одна спека — `./gradlew :strata-navigation:desktopTest --tests '*<Имя>Spec*'`: модуль мультиплатформенный, задача спек — `desktopTest`. Kotest может выполнить и остальные спеки модуля, это около 15 секунд;
  - дамп API — `./gradlew :strata-navigation:updateLegacyAbi`, сразу после правки публичного API и **отдельным запуском**: вместе с `check` сборка падает на неявной зависимости `checkKotlinAbi`;
  - проверки — `./gradlew :<модуль>:check`; несколько модулей — одной командой с `--parallel`.
- Импорты — по алфавиту: `tree.ContainerStack` встаёт перед `tree.EntryContainer`, `command.StackReducer` — перед `command.StackTrimmer`.

## Структура файлов

Отвечает за сохранённое дерево и его адреса:
- Изменить: `nav/tree/EntryContainer.kt` — стеки контейнера, активный стек, ключи JSON
- Создать: `nav/tree/ContainerStack.kt` вместо `TabStack.kt` — один стек контейнера
- Изменить: `nav/tree/StackAddress.kt`, `NavigationState.kt`, `EntryTreeWalker.kt`, `StackEntry.kt`, `EntryLocation.kt`
- Изменить: `strata-navigation/src/commonTest/resources/codec/{tabs_state,opener_state,host_result_state}.json` — образцы формата
- Изменить: `navTest/holder/CreateNavigationHolderSpec.kt`, `CreateNavigationHolderSpecData.kt` — дерево с прежними ключами
- Изменить: `navTest/tree/NavigationStateSpec.kt`, `NavigationStateSpecData.kt`, `navTest/NavigationSpecData.kt`, `navTest/host/transition/TransitionSelectorSpecData.kt`, `navTest/host/HostEntryFactorySpec.kt`

Отвечает за команды и «назад»:
- Создать: `nav/command/StackReducer.kt` вместо `TabReducer.kt` — выбор стека; вход: `selectStack(target: StackTarget, stack: Route): Reduction`
- Изменить: `nav/command/BackReducer.kt` — «назад» по `StackBack` контейнера
- Изменить: `nav/command/NavigationCommand.kt`, `CommandReducer.kt`, `EntryFactory.kt`, `TargetStack.kt`
- Создать: `navTest/command/StackReducerSpec.kt`, `StackReducerSpecData.kt` вместо `TabReducerSpec*`
- Изменить: `navTest/command/BackReducerSpec.kt`, `BackReducerSpecData.kt`, `CommandReducerSpec.kt`, `CommandReducerSpecData.kt`, `EntryFactorySpec.kt`, `EntryFactorySpecData.kt`, `PopReducerSpecData.kt`

Отвечает за регистрацию и область:
- Создать: `nav/screen/StackBack.kt` — куда ведёт «назад» с первого экрана не первого стека
- Изменить: `nav/screen/ContainerBuilder.kt`, `LambdaContainerFactory.kt`, `ScreenFactory.kt`, `Screens.kt`, `ContainerScope.kt`, `LocalContainerScope.kt`, `StrataTransitions.kt`
- Изменить: `navTest/screen/ScreenSpecData.kt`, `ScreensSpec.kt`, `navDesktop/screen/ContainerBuilderSpec.kt`, `ContainerScopeSpecData.kt`

Отвечает за хост и держатель:
- Создать: `nav/host/RememberHostSceneState.kt` — сцены хоста
- Создать: `nav/host/RememberHostBackState.kt` — обработчики «назад» хоста
- Изменить: `nav/host/StrataNavHost.kt`, `ContainerShell.kt`, `nav/holder/NavigationHolder.kt`, `Navigator.kt`, `CreateNavigationHolder.kt`; комментарии — `ContainerPanel.kt`, `ContainerShellScene.kt`, `CreateContainerSceneDecorator.kt`, `RememberTreeNavEntries.kt`, `saving/RememberContainerStates.kt`, `transition/TransitionSelector.kt`
- Изменить: `navTest/holder/NavigationHolderSpec.kt`, `NavigationHolderSpecData.kt`, `navDesktop/host/` — `StrataNavHostSpec.kt`, `StrataNavHostSpecData.kt`, `ContainerPanelSpecData.kt`, `ContainerTestShell.kt`, `LocalRoutesAboveSpecData.kt`, `saving/RememberContainerStateSpecData.kt`, `saving/RememberContainerStatesSpecData.kt`

Отвечает за вызовы вне ядра:
- Изменить: `screen/host/StrataContainerScreen.kt`, `screen/view/StrataContainerView.kt` — KDoc
- Изменить: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture/view/TestContainerView.kt`, `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/host/StrataContainerScreenSpec.kt`, `StrataContainerScreenSpecData.kt`
- Изменить: `adaptiveTest/DetailPaneSpecData.kt`, `RememberListDetailStrategySpecData.kt`
- Изменить: семплы `sample/tabs`, `sample/list-detail`, `sample/wizard` — вызовы API
- Изменить: `strata-navigation/README.md`, `strata-screen/README.md`
- Порождённые: `strata-navigation/api/android/strata-navigation.api`, `strata-navigation/api/desktop/strata-navigation.api`

Всего ≈ 75 файлов → 10 PR в long-ветке.

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — две формы регистрации.
- Решения:
  - две формы, а не одна со списком, — у мастера один стек, и пустой список для него невозможен уже при сборке;
  - `stackBack` есть только у формы `stacksFunction` — с одним стеком выбирать не из чего;
  - по умолчанию `ToStart` — поведение нынешних вкладок не меняется;
  - стек называют маршрутом, с которым он создан, даже после `Replace` первого экрана;
  - жест без предпросмотра включается, когда видимые записи после «назад» — не нынешние без верхней.
- Как вписывается в систему: `BackReducer` спрашивает `StackBack` у `Screens`, как `EntryFactory` спрашивает стеки.
- Обратная совместимость: не нужна — выпусков не было (`0.0.0-SNAPSHOT`). Дерево со старыми ключами не читается: приложение начинает со стартового экрана с предупреждением в логе.
- Запасной: нет — правка жеста проверена опытом.
- Отклонено:
  - одна форма со списком — мастер пишет `listOf(…)` ради одного экрана, пустой список виден только при открытии;
  - всегда возвращать на стартовый стек — поведение вкладок остаётся в ядре под именами стеков;
  - история посещённых стеков — её пришлось бы хранить в дереве, случая нет;
  - старые ключи JSON или чтение обоих наборов — код ради версий, которые не выпускались;
  - показывать в жесте первый стек — переделка списка видимых записей и анимации;
  - семпл для `Close` — хватает тестов и рецепта;
  - два вида контейнера — базовые классы и формы объявления удваиваются.

## Технические детали
- Ключи JSON: `tabs` → `stacks`, `tab` → `startRoute`, `active_tab` → `activeStack`, `host_result` → `hostResult`, `opener_id` → `openerId`. Остальные прежние. Имена типов маршрутов (`"found_item"`) — значения, не меняются.
- «Назад»: от самого глубокого активного стека вверх. В стеке больше одного экрана — закрыть верхний. Первый экран не первого стека: `ToStart` — показать первый стек, `Close` — уровнем выше, то есть закрыть контейнер. Выше ничего нет — «назад» получает приложение.
- Вызов `container` без имени первого параметра не собирается (`Overload resolution ambiguity`): в KDoc и README примеры с именем.
- Порядок обработчиков жеста: Nav3, затем свой без предпросмотра, затем обработчики экранов. Сильнее добавленный позже.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: Сохранённое дерево пишется новыми ключами
  - [x] Задача 1: Ключи стеков контейнера
  - [x] Задача 2: Ключи результата и открывшего
  - [x] Приёмка
- PR 2: Дерево навигации называет стеки стеками
  - [x] Задача 3: `ContainerStack` и поля `EntryContainer`
  - [x] Приёмка
- PR 3: Внутренний код команд называет стеки стеками
  - [x] Задача 4: `StackAddress.Container` и `StackReducer`
  - [x] Задача 5: Текст ошибки о незнакомом стеке
  - [x] Приёмка
- PR 4: Стек выбирает команда `SelectStack`
  - [x] Задача 6: `SelectStack`
  - [x] Приёмка
- PR 5: Оболочка получает стеки из `ContainerScope`
  - [x] Задача 7: `scope.stacks` и `scope.activeStack`
  - [x] Приёмка
- PR 6: Контейнер с одним стеком регистрируется первым экраном
  - [x] Задача 8: Формы `startRouteFunction`
  - [x] Задача 9: Мастер на `startRouteFunction`
  - [x] Приёмка
- PR 7: Контейнер с несколькими стеками регистрируется через `stacksFunction`
  - [x] Задача 10: Текст ошибки о пустых стеках
  - [x] Задача 11: `stacksFunction`
  - [x] Приёмка
- PR 8: «Назад» с первого экрана не первого стека настраивается
  - [x] Задача 12: `StackBack` в регистрации
  - [x] Задача 13: `BackReducer` учитывает `StackBack`
  - [x] Приёмка
- PR 9: Жест «назад» не показывает экран, который не откроется
  - [x] Задача 14: Жест без ложного предпросмотра
  - [x] Приёмка
- PR 10: Документация описывает стеки
  - [x] Задача 15: KDoc и комментарии
  - [x] Задача 16: README `strata-navigation`
  - [x] Задача 17: README `strata-screen`
  - [x] Приёмка

**После завершения** (внешнее, без чекбоксов):
- ручная проверка жеста на Android — перед слиянием PR 9;
- Nakulov/engineering-standards#461 — после слияния.

## PR 1: Сохранённое дерево пишется новыми ключами
**Объём:** 4 файла `nav/tree/`, 3 образца JSON, `CreateNavigationHolderSpec` с данными; ≈ 9 файлов

### Задача 1: Ключи стеков контейнера
- Изменить: `nav/tree/EntryContainer.kt:17,19`, `nav/tree/TabStack.kt:15` — ключи
- Изменить: `strata-navigation/src/commonTest/resources/codec/tabs_state.json` — образец
- Изменить: `navTest/holder/CreateNavigationHolderSpec.kt:123`, `CreateNavigationHolderSpecData.kt:14` — дерево с прежними ключами

- [x] 1. Падающий тест: образец с новыми ключами; дерево с прежними ключами даёт стартовый экран и предупреждение

  `tabs_state.json` — целиком:
  ```json
  {
    "root": [
      {
        "id": "home",
        "route": {
          "type": "home"
        }
      },
      {
        "id": "tabs",
        "route": {
          "type": "tabs"
        },
        "container": {
          "stacks": [
            {
              "startRoute": {
                "type": "feed"
              },
              "entries": [
                {
                  "id": "feed",
                  "route": {
                    "type": "feed"
                  }
                },
                {
                  "id": "item",
                  "route": {
                    "type": "item",
                    "id": 7
                  }
                }
              ]
            },
            {
              "startRoute": {
                "type": "profile"
              },
              "entries": [
                {
                  "id": "profile",
                  "route": {
                    "type": "profile"
                  }
                }
              ]
            }
          ],
          "activeStack": {
            "type": "feed"
          }
        }
      }
    ]
  }
  ```

  `CreateNavigationHolderSpecData.kt` — после `CREATE_HOLDER_BROKEN_JSON`:
  ```kotlin

  // Дерево с ключами контейнера, какими они были до переименования вкладок в стеки.
  const val CREATE_HOLDER_OLD_KEYS_JSON =
      """{"root":[{"id":"$CREATE_HOLDER_SAVED_ID","route":{"type":"home"},"container":{"tabs":[""" +
          """{"tab":{"type":"home"},"entries":[{"id":"inner","route":{"type":"home"}}]}],""" +
          """"active_tab":{"type":"home"}}}]}"""
  ```

  `CreateNavigationHolderSpec.kt` — вместо `given(name = "сохранённое дерево не читается") { … }`:
  ```kotlin
      withGivens(
          nameFn = { case -> "сохранённое дерево не читается: ${case.arg1}" },
          case(arg1 = "неизвестный маршрут", arg2 = CREATE_HOLDER_BROKEN_JSON),
          case(arg1 = "прежние ключи контейнера", arg2 = CREATE_HOLDER_OLD_KEYS_JSON),
      ) { _, savedText ->
          `when` {
              val holder = createNavigationHolder(
                  screens = makeCreateHolderScreens(),
                  start = TestRoute.Home,
                  savedText = savedText,
                  logger = logger,
                  idSupplier = idSupplier,
              )
              then {
                  holder.state
                      .value shouldBe makeCreateHolderCreatedState()
                  verifySequence { logger.warn(any()) }
              }
          }
      }
  ```
- [x] 2. Запустить `./gradlew :strata-navigation:desktopTest --tests '*CreateNavigationHolderSpec*' --tests '*NavigationStateCodecSpec*'` — падают три случая: `data class diff for …NavigationState` (старое дерево прочиталось), `Encountered an unknown key 'stacks' at path: $.root[1].container` и `object has extra field(s) [tabs,active_tab] and missing field(s) [stacks,activeStack]`
- [x] 3. Минимальный код: ключи

  | Файл | Было | Стало |
  |------|------|-------|
  | `EntryContainer.kt` | `@SerialName("tabs")` | `@SerialName("stacks")` |
  | `EntryContainer.kt` | `@SerialName("active_tab")` | `@SerialName("activeStack")` |
  | `TabStack.kt` | `@SerialName("tab")` | `@SerialName("startRoute")` |
- [x] 4. Запустить команду шага 2 — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест и код вместе

### Задача 2: Ключи результата и открывшего
- Изменить: `nav/tree/NavigationState.kt:28`, `nav/tree/StackEntry.kt:30` — ключи
- Изменить: `strata-navigation/src/commonTest/resources/codec/{opener_state,host_result_state}.json` — образцы

- [x] 1. Падающий тест: образцы с новыми ключами

  `opener_state.json` — целиком:
  ```json
  {
    "root": [
      {
        "id": "home",
        "route": {
          "type": "home"
        }
      },
      {
        "id": "picker",
        "route": {
          "type": "picker"
        },
        "openerId": "home"
      }
    ]
  }
  ```
  `host_result_state.json` — `"host_result": {` → `"hostResult": {`
- [x] 2. Запустить `./gradlew :strata-navigation:desktopTest --tests '*NavigationStateCodecSpec*'` — падает: `Encountered an unknown key 'openerId'` и `Encountered an unknown key 'hostResult'`
- [x] 3. Минимальный код: `NavigationState.kt` — `@SerialName("host_result")` → `@SerialName("hostResult")`; `StackEntry.kt` — `@SerialName("opener_id")` → `@SerialName("openerId")`
- [x] 4. Запустить команду шага 2 — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: в `nav/tree/` нет ключей `tabs`, `tab`, `active_tab`, `host_result`, `opener_id`
- [x] Крайние случаи обработаны: дерево с прежними ключами не роняет запуск

## PR 2: Дерево навигации называет стеки стеками
**Объём:** 10 файлов `nav/` (`TabStack.kt` удалён и не считается), 5 файлов данных спек, 2 дампа API; ≈ 17 файлов

### Задача 3: `ContainerStack` и поля `EntryContainer`
- Создать: `nav/tree/ContainerStack.kt`; удалить `nav/tree/TabStack.kt`
- Изменить: `nav/tree/EntryContainer.kt`, `EntryTreeWalker.kt`, `NavigationState.kt:63,74,85`, `StackEntry.kt:14`, `nav/command/BackReducer.kt:36-40`, `CommandReducer.kt:267`, `EntryFactory.kt`, `TabReducer.kt:16-21`, `nav/host/ContainerShell.kt:31-32`
- Изменить: данные спек — см. шаг 1

Поведение не меняется: прежние проверки переходят на новые имена.

- [x] 1. Тест: данные спек под новые имена

  Во всех файлах таблицы: импорт `tree.TabStack` → `tree.ContainerStack` (первым среди `tree`), `TabStack(tab = ` → `ContainerStack(startRoute = `; внутри `EntryContainer(…)`: `tabs = ` → `stacks = `, `activeTab = ` → `activeStack = `. Там, где `TabStack(` разбит на строки, меняются обе: `TabStack(` и `tab = `.

  | Файл | Строки | Ещё |
  |------|--------|-----|
  | `navTest/NavigationSpecData.kt` | 6, 82–83, 101–105 | параметр `activeTab: TestRoute` у `makeTabState` и `makeTabsEntry` → `activeStack: TestRoute`, их тела: `makeTabsEntry(feedEntries, activeStack)`, `activeStack = activeStack` |
  | `navTest/command/CommandReducerSpecData.kt` | 19, 52–54, 66, 77–79, 86, 170–174 | — |
  | `navTest/command/EntryFactorySpecData.kt` | 6, 33–43 | — |
  | `navTest/command/PopReducerSpecData.kt` | 14, 214–215 | — |
  | `navTest/host/transition/TransitionSelectorSpecData.kt` | 23, 141–142 | параметр `activeTab` у `makeTabsState` (150, 154) → `activeStack` |
- [x] 2. Минимальный код: новые имена

  `nav/tree/ContainerStack.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.tree

  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  /**
   * Один стек контейнера.
   *
   * @property startRoute маршрут, с которым стек создан. По нему стек называют и выбирают, даже если первый экран
   * заменён командой `Replace`
   * @property entries записи стека снизу вверх; первая — первый экран стека
   */
  @Serializable
  public data class ContainerStack(
      @SerialName("startRoute")
      public val startRoute: Route,
      @SerialName("entries")
      public val entries: List<StackEntry>,
  )
  ```

  `nav/tree/EntryContainer.kt` — целиком; текст ошибки пока прежний, его меняет задача 5:
  ```kotlin
  package io.github.nakulov.strata.navigation.tree

  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  private const val UNKNOWN_STACK = "Вкладки нет в контейнере: "

  /**
   * Стеки контейнера: экрана, внутри которого открываются другие экраны.
   *
   * @property stacks стеки по порядку; первый — стартовый
   * @property activeStack маршрут, с которым создан показанный стек
   */
  @Serializable
  public data class EntryContainer(
      @SerialName("stacks")
      public val stacks: List<ContainerStack>,
      @SerialName("activeStack")
      public val activeStack: Route,
  ) {

      internal fun requireStack(startRoute: Route): ContainerStack {
          val found = stacks.firstOrNull { stack -> stack.startRoute == startRoute }
          return requireNotNull(found) { UNKNOWN_STACK + startRoute }
      }

      internal fun getActiveEntries(): List<StackEntry> {
          return requireStack(activeStack)
              .entries
      }

      internal fun withStackEntries(startRoute: Route, entries: List<StackEntry>): EntryContainer {
          requireStack(startRoute)
          return copy(
              stacks = stacks.map { stack ->
                  if (stack.startRoute == startRoute) {
                      stack.copy(entries = entries)
                  } else {
                      stack
                  }
              },
          )
      }
  }
  ```

  `nav/tree/EntryTreeWalker.kt` — комментарий и функции; остальное прежнее:
  ```kotlin
  // Рекурсивный обход записей: корневой стек и стеки записей-контейнеров. Состояния у обхода нет —
  // NavigationState держит только дерево и его публичные операции.
  ```
  ```kotlin
      fun findActiveStacks(top: StackEntry): List<StackAddress> {
          val container = top.container ?: return emptyList()
          val address = StackAddress.Tab(containerId = top.id, tab = container.activeStack)
          val activeEntries = container.getActiveEntries()
          return listOf(address) + findActiveStacks(activeEntries.last())
      }
  ```
  ```kotlin
      fun flattenAll(entries: List<StackEntry>): List<StackEntry> {
          return entries.flatMap { entry ->
              val stacks = entry.container
                  ?.stacks
                  .orEmpty()
              val innerEntries = stacks.flatMap { stack -> flattenAll(stack.entries) }
              listOf(entry) + innerEntries
          }
      }

      private fun findEntryInContainer(container: EntryContainer?, entryId: String): StackEntry? {
          return container?.stacks
              ?.firstNotNullOfOrNull { stack -> findEntryIn(stack.entries, entryId) }
      }

      private fun findContainerPathInStacks(entry: StackEntry, entryId: String): List<StackEntry>? {
          val stacks = entry.container?.stacks ?: return null
          val innerPath = stacks.firstNotNullOfOrNull { stack -> findContainerPathIn(stack.entries, entryId) }
          return innerPath?.let { path -> listOf(entry) + path }
      }

      private fun findLocationInContainer(
          entry: StackEntry,
          isEntryTopmost: Boolean,
          entryId: String,
      ): EntryLocation? {
          val container = entry.container ?: return null
          val stacks = container.stacks
          return stacks.firstNotNullOfOrNull { stack ->
              findLocationIn(
                  entries = stack.entries,
                  address = StackAddress.Tab(containerId = entry.id, tab = stack.startRoute),
                  isStackTopmost = isEntryTopmost,
                  entryId = entryId,
              )
          }
      }

      private fun transformInContainer(
          container: EntryContainer,
          entryId: String,
          transformFunction: (StackEntry) -> StackEntry,
      ): EntryContainer {
          val stacks = container.stacks
          return container.copy(
              stacks = stacks.map { stack ->
                  stack.copy(
                      entries = transformIn(
                          stack.entries,
                          entryId,
                          transformFunction,
                      ),
                  )
              },
          )
      }
  ```
  Вызов в `findContainerPathIn`: `findContainerPathInTabs(entry, entryId)` → `findContainerPathInStacks(entry, entryId)`.

  `nav/command/EntryFactory.kt` — импорт `tree.ContainerStack` вместо `tree.TabStack`, комментарий и функция:
  ```kotlin
  // У контейнера сразу создаются все стеки с первым экраном каждого: стек не пустеет, стартовый — первый.
  // idSupplier — id новой записи: в работе случайный UUID, в тестах заданный.
  ```
  ```kotlin
      fun createEntry(route: Route): StackEntry {
          val startRoutes = screens.findTabs(route)
          return StackEntry(
              id = idSupplier(),
              route = route,
              container = startRoutes?.let { routes -> createContainer(routes) },
          )
      }

      private fun createContainer(startRoutes: List<Route>): EntryContainer {
          return EntryContainer(
              stacks = startRoutes.map { startRoute ->
                  ContainerStack(startRoute = startRoute, entries = listOf(createEntry(startRoute)))
              },
              activeStack = startRoutes.first(),
          )
      }
  ```

  Точечные замены:

  | Файл | Было | Стало |
  |------|------|-------|
  | `NavigationState.kt` | `.requireTab(address.tab)` | `.requireStack(address.tab)` |
  | `NavigationState.kt` | `.withTabEntries(address.tab, entries)` | `.withStackEntries(address.tab, entries)` |
  | `NavigationState.kt` | `EntryTreeWalker.findActiveTabs(root.last())` | `EntryTreeWalker.findActiveStacks(root.last())` |
  | `StackEntry.kt` | `@property container вкладки экрана-контейнера;` | `@property container стеки экрана-контейнера;` |
  | `BackReducer.kt` | `val startTab = container.tabs` | `val startTab = container.stacks` |
  | `BackReducer.kt` | `.tab` (после `.first()`) | `.startRoute` |
  | `BackReducer.kt` | `container.copy(activeTab = startTab)` | `container.copy(activeStack = startTab)` |
  | `CommandReducer.kt` | `tab = container.activeTab` | `tab = container.activeStack` |
  | `TabReducer.kt` | `container.requireTab(tab)` | `container.requireStack(tab)` |
  | `TabReducer.kt` | `container.activeTab == tab` | `container.activeStack == tab` |
  | `TabReducer.kt` | `container.withTabEntries(tab, tabEntries.take(n = 1))` | `container.withStackEntries(tab, tabEntries.take(n = 1))` |
  | `TabReducer.kt` | `container.copy(activeTab = tab)` | `container.copy(activeStack = tab)` |
  | `ContainerShell.kt` | `tabs = container.tabs.map { stack -> stack.tab },` | `tabs = container.stacks.map { stack -> stack.startRoute },` |
  | `ContainerShell.kt` | `activeTab = container.activeTab,` | `activeTab = container.activeStack,` |
- [x] 3. Запустить `./gradlew :strata-navigation:updateLegacyAbi` — `BUILD SUCCESSFUL`, в двух дампах `TabStack` сменился на `ContainerStack`
- [x] 4. Запустить `./gradlew :strata-navigation:desktopTest` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест, код и дампы вместе

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `git grep -n TabStack -- ':!plans'` ничего не находит
- [x] Крайние случаи обработаны: образцы JSON не менялись, формат прежний

## PR 3: Внутренний код команд называет стеки стеками
**Объём:** 8 файлов `nav/`, 8 файлов спек и данных; ≈ 16 файлов (`TabReducer*` удалены и не считаются)

### Задача 4: `StackAddress.Container` и `StackReducer`
- Создать: `nav/command/StackReducer.kt`, `navTest/command/StackReducerSpec.kt`, `StackReducerSpecData.kt`; удалить `TabReducer.kt`, `TabReducerSpec.kt`, `TabReducerSpecData.kt`
- Изменить: `nav/tree/StackAddress.kt`, `EntryTreeWalker.kt`, `NavigationState.kt:53,62,72`, `nav/command/BackReducer.kt`, `CommandReducer.kt:32,128,267`, `nav/holder/CreateNavigationHolder.kt:11,36`
- Изменить: спеки — см. шаг 1

- [x] 1. Тест: прежние проверки под новые имена

  `navTest/command/StackReducerSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.command

  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.shouldThrowExactlyTest
  import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.strata.navigation.TestRoute
  import io.kotest.core.spec.style.BehaviorSpec

  class StackReducerSpec : BehaviorSpec({
      val reducer = StackReducer()

      withGivens(
          nameFn = { case -> "стек: ${case.arg1}" },
          case(arg1 = TestRoute.Profile, arg2 = makeTabApplied(makeTabFeedEntries(), TestRoute.Profile)),
          case(arg1 = TestRoute.Feed, arg2 = makeTabApplied(makeTabFeedRootEntries(), TestRoute.Feed)),
      ) { stack, expected ->
          shouldReturnTest(expected) {
              reducer.selectStack(makeTabRootTarget(), stack)
          }
      }
      shouldThrowWithMessageTest<IllegalStateException>(message = NOT_CONTAINER_MESSAGE) {
          reducer.selectStack(makeHomeOnlyRootTarget(), TestRoute.Feed)
      }
      shouldThrowExactlyTest<IllegalArgumentException> {
          reducer.selectStack(makeTabRootTarget(), TestRoute.Home)
      }
  })
  ```
  `navTest/command/StackReducerSpecData.kt` — содержимое `TabReducerSpecData.kt`; параметр `activeTab` у `makeTabApplied` → `activeStack`.

  | Файл | Было | Стало |
  |------|------|-------|
  | `BackReducerSpecData.kt:28`, `CommandReducerSpecData.kt:99,107,118,187,195`, `NavigationStateSpec.kt:149,152`, `NavigationStateSpecData.kt:17,21` | `StackAddress.Tab(containerId = …, tab = …)` | `StackAddress.Container(containerId = …, startRoute = …)` |
  | `CommandReducerSpec.kt:27` | `val tabReducer = mockk<TabReducer>()` | `val stackReducer = mockk<StackReducer>()` |
  | `CommandReducerSpec.kt:32` | `tabReducer = tabReducer,` | `stackReducer = stackReducer,` |
  | `CommandReducerSpec.kt:81,188` | `tabReducer.selectTab(` | `stackReducer.selectStack(` |

  `navTest/host/HostEntryFactorySpec.kt:68-70` — длина строки не больше 120:
  ```kotlin
          case(
              arg1 = makeFeedEntry(),
              arg2 = StackAddress.Container(containerId = TABS_ID, startRoute = TestRoute.Feed),
          ),
          case(
              arg1 = makeItemEntry(),
              arg2 = StackAddress.Container(containerId = TABS_ID, startRoute = TestRoute.Feed),
          ),
          case(
              arg1 = makeProfileEntry(),
              arg2 = StackAddress.Container(containerId = TABS_ID, startRoute = TestRoute.Profile),
          ),
  ```
- [x] 2. Минимальный код

  `nav/tree/StackAddress.kt` — вместо `Tab`:
  ```kotlin
      data class Container(
          val containerId: String,
          val startRoute: Route,
      ) : StackAddress
  ```

  `nav/command/StackReducer.kt` — текст ошибки пока прежний, его меняет задача 6 вместе с командой:
  ```kotlin
  package io.github.nakulov.strata.navigation.command

  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.tree.StackTarget

  private const val NOT_CONTAINER =
      "SelectTab: на вершине стека не контейнер — вкладку выбирает контейнер или OnParent(SelectTab) из вкладки"

  // Повторный выбор активного стека закрывает в нём всё до первого экрана.
  internal class StackReducer {

      fun selectStack(target: StackTarget, stack: Route): Reduction {
          val entries = target.entries
          val top = entries.last()
          val container = checkNotNull(top.container) { NOT_CONTAINER }
          val stackEntries = container.requireStack(stack)
              .entries
          val selected = if (container.activeStack == stack) {
              container.withStackEntries(stack, stackEntries.take(n = 1))
          } else {
              container.copy(activeStack = stack)
          }
          val current = target.state
          return Reduction.Applied(state = current.withEntry(top.id) { entry -> entry.copy(container = selected) })
      }
  }
  ```

  `nav/command/BackReducer.kt` — комментарий класса и функции:
  ```kotlin
  // От самого глубокого стека активного пути вверх: снять верхнюю запись, с первого экрана не первого стека — на
  // первый, иначе — уровнем выше; на корне — отказ, «назад» решает платформа.
  ```
  ```kotlin
              address is StackAddress.Container -> selectStartStack(target.state, address)
  ```
  ```kotlin
      private fun selectStartStack(state: NavigationState, address: StackAddress.Container): Reduction? {
          val entry = checkNotNull(state.findEntry(address.containerId)) { CONTAINER_GONE }
          val container = checkNotNull(entry.container) { CONTAINER_GONE }
          val startRoute = container.stacks
              .first()
              .startRoute
          if (address.startRoute == startRoute) return null
          val selected = container.copy(activeStack = startRoute)
          return Reduction.Applied(state = state.withEntry(entry.id) { current -> current.copy(container = selected) })
      }
  ```

  | Файл | Было | Стало |
  |------|------|-------|
  | `CommandReducer.kt:32` | `private val tabReducer: TabReducer,` | `private val stackReducer: StackReducer,` |
  | `CommandReducer.kt:128` | `tabReducer.selectTab(target, command.tab)` | `stackReducer.selectStack(target, command.tab)` |
  | `CommandReducer.kt:267` | `StackAddress.Tab(containerId = top.id, tab = container.activeStack)` | `StackAddress.Container(containerId = top.id, startRoute = container.activeStack)` |
  | `EntryTreeWalker.kt` | `StackAddress.Tab(containerId = top.id, tab = container.activeStack)` | `StackAddress.Container(containerId = top.id, startRoute = container.activeStack)` |
  | `EntryTreeWalker.kt` | `StackAddress.Tab(containerId = entry.id, tab = stack.startRoute)` | `StackAddress.Container(containerId = entry.id, startRoute = stack.startRoute)` |
  | `NavigationState.kt:53,62,72` | `is StackAddress.Tab ->` | `is StackAddress.Container ->` |
  | `NavigationState.kt` | `address.tab` (два места) | `address.startRoute` |
  | `CreateNavigationHolder.kt:11` | `import …command.TabReducer` | `import …command.StackReducer` — перед `StackTrimmer` |
  | `CreateNavigationHolder.kt:36` | `tabReducer = TabReducer(),` | `stackReducer = StackReducer(),` |
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 5: Текст ошибки о незнакомом стеке
- Изменить: `nav/tree/EntryContainer.kt:7`
- Изменить: `navTest/command/StackReducerSpec.kt`, `StackReducerSpecData.kt`

- [x] 1. Падающий тест: выбор стека, которого нет в контейнере

  `StackReducerSpecData.kt`:
  ```kotlin
  const val UNKNOWN_STACK_MESSAGE = "Стека нет в контейнере: Home"
  ```
  `StackReducerSpec.kt` — вместо `shouldThrowExactlyTest`, его импорт удалить:
  ```kotlin
      shouldThrowWithMessageTest<IllegalArgumentException>(message = UNKNOWN_STACK_MESSAGE) {
          reducer.selectStack(makeTabRootTarget(), TestRoute.Home)
      }
  ```
- [x] 2. Запустить `./gradlew :strata-navigation:desktopTest --tests '*StackReducerSpec*'` — падает: ожидалось «Стека нет в контейнере: Home», пришло «Вкладки нет в контейнере: Home»
- [x] 3. Минимальный код: `private const val UNKNOWN_STACK = "Стека нет в контейнере: "`
- [x] 4. Запустить команду шага 2 — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `git grep -nE 'TabReducer|StackAddress\.Tab' -- ':!plans'` ничего не находит
- [x] Крайние случаи обработаны: повторный выбор активного стека и незнакомый стек — в `StackReducerSpec`

## PR 4: Стек выбирает команда `SelectStack`
**Объём:** 5 файлов `nav/`, 8 файлов спек и данных, 4 файла семплов, 2 дампа API; ≈ 19 файлов

### Задача 6: `SelectStack`
- Изменить: `nav/command/NavigationCommand.kt:112,121,128,134,140-151`, `CommandReducer.kt:128`, `StackReducer.kt`, `nav/holder/NavigationHolder.kt:69,71`, `Navigator.kt:13,24`
- Изменить: спеки, семплы — см. шаги 1 и 2

- [x] 1. Тест: спеки под новое имя команды и новый текст ошибки

  `StackReducerSpecData.kt`:
  ```kotlin
  const val NOT_CONTAINER_MESSAGE =
      "SelectStack: на вершине стека не контейнер — стек выбирает контейнер или OnParent(SelectStack) из его экрана"
  ```
  Во всех файлах: `NavigationCommand.SelectTab(tab = ` → `NavigationCommand.SelectStack(stack = `.

  | Файл | Строки | Ещё |
  |------|--------|-----|
  | `navTest/command/CommandReducerSpec.kt` | 80, 82, 185 | в названиях случаев `SelectTab` → `SelectStack` |
  | `navTest/command/CommandReducerSpecData.kt` | 164, 202 | комментарий: `после SelectStack(Profile)` |
  | `navDesktop/host/saving/RememberContainerStatesSpecData.kt` | 62, 66 | — |
  | `navDesktop/host/StrataNavHostSpecData.kt` | 199, 234, 255, 316, 323, 420, 435, 482–483 | `makeSelectTabCommand(tab: TestRoute)` → `makeSelectStackCommand(stack: TestRoute)`, в теле — `SelectStack(stack = stack)` |
  | `adaptiveTest/RememberListDetailStrategySpecData.kt` | 73 | — |
  | `strata-screen/…/fixture/view/TestContainerView.kt` | 50 | — |
  | `strata-screen/…/host/StrataContainerScreenSpec.kt` | 75 | — |
  | `sample/list-detail/…/shell/router/ListDetailShellRouterSpec.kt` | 25 | News `ListDetailShellNavigation.SelectTab` не меняется |
  | `sample/tabs/…/shell/router/TabsRouterSpec.kt` | 25 | News `TabsNavigation.SelectTab` не меняется |
- [x] 2. Минимальный код

  `NavigationCommand.kt` — вместо `SelectTab`:
  ```kotlin
      /**
       * Показывает стек контейнера, который лежит на вершине стека. Если этот стек уже показан, закрывает в нём всё до
       * первого экрана.
       *
       * На вершине не контейнер — ошибка [IllegalStateException]. Стека нет в контейнере — ошибка
       * [IllegalArgumentException].
       *
       * @property stack маршрут, с которым стек создан при открытии контейнера. Он прежний, даже если первый экран
       * стека заменён командой [Replace]
       */
      public data class SelectStack(
          public val stack: Route,
      ) : StackCommand
  ```

  | Файл | Было | Стало |
  |------|------|-------|
  | `NavigationCommand.kt:112` | `Так открывают экран на всё окно поверх вкладок.` | `Так открывают экран на всё окно, поверх контейнера.` |
  | `NavigationCommand.kt:121` | `Применяет команду к активной вкладке контейнера, который лежит на вершине стека. Если на вершине не контейнер —` | `Применяет команду к активному стеку контейнера, который лежит на вершине стека. Если на вершине не контейнер —` |
  | `NavigationCommand.kt:128` | `SelectTab(tab = SearchRoute)` | `SelectStack(stack = SearchRoute)` |
  | `NavigationCommand.kt:134` | `команда для стека активной вкладки` | `команда для активного стека контейнера` |
  | `CommandReducer.kt:128` | `is NavigationCommand.SelectTab -> stackReducer.selectStack(target, command.tab)` | `is NavigationCommand.SelectStack -> stackReducer.selectStack(target, command.stack)` |
  | `StackReducer.kt` | `"SelectTab: на вершине стека не контейнер — вкладку выбирает контейнер или OnParent(SelectTab) из вкладки"` | `"SelectStack: на вершине стека не контейнер — стек выбирает контейнер или OnParent(SelectStack) из его экрана"` |
  | `NavigationHolder.kt:69` | `SelectTab` (в обратных кавычках) | `SelectStack` (в обратных кавычках) |
  | `NavigationHolder.kt:71`, `Navigator.kt:24` | `или вкладки нет в контейнере` | `или стека нет в контейнере` |
  | `Navigator.kt:13-14` | `Фоновая вкладка команды принимает, экран под` / `диалогом — нет.` | `Экран фонового стека команды принимает, экран` / `под диалогом — нет.` |
  | `listDetail/shell/router/ListDetailShellRouter.kt:20`, `tabs/shell/router/TabsRouter.kt:20` | `NavigationCommand.SelectTab(tab = news.tab)` | `NavigationCommand.SelectStack(stack = news.tab)` |
- [x] 3. Запустить `./gradlew :strata-navigation:updateLegacyAbi` — `BUILD SUCCESSFUL`, в дампах `SelectTab` сменился на `SelectStack`
- [x] 4. Запустить `./gradlew :strata-navigation:desktopTest --tests '*StackReducerSpec*' --tests '*CommandReducerSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-navigation:check :strata-navigation-adaptive:check :strata-screen:check :sample:tabs:check :sample:list-detail:check --parallel` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест, код и дампы вместе

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `git grep -n 'NavigationCommand.SelectTab' -- ':!plans'` находит только README (их меняет PR 10)
- [x] Крайние случаи обработаны: на вершине не контейнер — текст называет `SelectStack`

## PR 5: Оболочка получает стеки из `ContainerScope`
**Объём:** 2 файла `nav/`, 2 файла `screen/` (KDoc), 2 семпла, 4 файла данных спек, 2 дампа API; ≈ 12 файлов

### Задача 7: `scope.stacks` и `scope.activeStack`
- Изменить: `nav/screen/ContainerScope.kt`, `nav/host/ContainerShell.kt:14-15,31-32`, `screen/view/StrataContainerView.kt:18,29,45`, `screen/host/StrataContainerScreen.kt:20,24,78`
- Изменить: `listDetail/shell/view/ListDetailShellView.kt:28,30-31`, `tabs/shell/view/TabsShellView.kt:28-29`
- Изменить: данные спек — см. шаг 1

- [x] 1. Тест: данные спек под новые имена

  | Файл | Было | Стало |
  |------|------|-------|
  | `navTest/screen/ScreenSpecData.kt:99-100` | `tabs = listOf(TestRoute.Feed),` / `activeTab = TestRoute.Feed,` | `stacks = listOf(TestRoute.Feed),` / `activeStack = TestRoute.Feed,` |
  | `navDesktop/host/ContainerPanelSpecData.kt:24` | `scope.activeTab in scope.shownRoutes` | `scope.activeStack in scope.shownRoutes` |
  | `navDesktop/host/ContainerTestShell.kt:24` | `scope.activeTab.toString()` | `scope.activeStack.toString()` |
  | `strata-screen/…/fixture/view/TestContainerView.kt:29` | `CONTAINER_TAB_PREFIX + scope.activeTab` | `CONTAINER_TAB_PREFIX + scope.activeStack` |
- [x] 2. Минимальный код

  `nav/screen/ContainerScope.kt` — KDoc и конструктор:
  ```kotlin
  /**
   * Что знает оболочка контейнера о своих стеках. Её создаёт `StrataNavHost` и передаёт в `container`.
   *
   * ### Как работает
   * Все значения взяты из дерева навигации, поэтому подсветка вкладки или раздела не отстаёт от показанного экрана. Во
   * время перехода оболочка рисуется дважды. У уходящей и у новой свои значения.
   *
   * Стек называют маршрутом, с которым он создан, даже если его первый экран заменён командой `Replace`.
   *
   * Сама область стек не переключает. Оболочка сообщает о выборе наружу, а стек меняет команда `SelectStack`.
   *
   * ### Пример
   * ```
   * @Composable
   * fun HomeShell(scope: ContainerScope, tabConsumer: (Route) -> Unit) {
   *     Column {
   *         Box(modifier = Modifier.weight(weight = 1f)) { scope.Content() }
   *         HomeTabs(
   *             tabs = scope.stacks,
   *             activeTab = scope.activeStack,
   *             tabConsumer = tabConsumer,
   *             modifier = Modifier.containerPanel(scope),
   *         )
   *     }
   * }
   * ```
   *
   * @property containerId id записи контейнера
   * @property stacks маршруты, с которыми созданы стеки, в порядке регистрации
   * @property activeStack маршрут, с которым создан показанный стек
   * @property shownRoutes маршруты стека контейнера, которые сейчас видны, снизу вверх; их несколько, когда экраны стоят
   * рядом. Вложенный контейнер представлен своим маршрутом, диалог сюда не входит
   * @param contentAction рисует экран активного стека
   */
  public class ContainerScope
  internal constructor(
      internal val containerId: String,
      public val stacks: List<Route>,
      public val activeStack: Route,
      public val shownRoutes: List<Route>,
      private val contentAction: @Composable () -> Unit,
  ) {

      /**
       * Рисует экран активного стека. Оболочка вызывает его там, где должен быть экран.
       */
      @Composable
      public fun Content() {
          contentAction()
      }
  }
  ```

  `nav/host/ContainerShell.kt` — комментарий и аргументы:
  ```kotlin
  // Оболочка одного контейнера: запись-контейнер рисуется под своей областью — стеки и активный из дерева, слот —
  // то, что внутри контейнера: следующая оболочка или экран стека. shownEntry — запись стека этого контейнера, через
  ```
  ```kotlin
              stacks = container.stacks.map { stack -> stack.startRoute },
              activeStack = container.activeStack,
  ```

  | Файл | Было | Стало |
  |------|------|-------|
  | `StrataContainerView.kt:18-19` | `Вкладки, показанную вкладку и вложенный экран View берёт из [ContainerScope], остальное — из состояния. Вкладку` / `меняют ещё «назад» и ссылка, поэтому копия в состоянии отставала бы от показанного экрана.` | `Стеки, показанный стек и вложенный экран View берёт из [ContainerScope], остальное — из состояния. Стек меняют` / `ещё «назад» и ссылка, поэтому копия в состоянии отставала бы от показанного экрана.` |
  | `StrataContainerView.kt:29` | `HomeTabs(scope.tabs, scope.activeTab, tabConsumer` | `HomeTabs(scope.stacks, scope.activeStack, tabConsumer` |
  | `StrataContainerView.kt:45` | `@param scope вкладки и вложенный экран;` | `@param scope стеки и вложенный экран;` |
  | `StrataContainerScreen.kt:20-21` | `вкладки с панелью или мастер из шагов. Для экрана без вложенных есть` / `[StrataScreen].` | `вкладки с панелью, список разделов или мастер. Для экрана без вложенных` / `есть [StrataScreen].` |
  | `StrataContainerScreen.kt:24` | `Вкладки и показанный экран View` | `Стеки и показанный экран View` |
  | `StrataContainerScreen.kt:78` | «вкладку переключает `SelectTab`» | «стек переключает `SelectStack`» |
  | `ListDetailShellView.kt:28` | `scope.activeTab in scope.shownRoutes` | `scope.activeStack in scope.shownRoutes` |
  | `ListDetailShellView.kt:30-31`, `TabsShellView.kt:28-29` | `tabs = scope.tabs,` / `activeTab = scope.activeTab,` | `tabs = scope.stacks,` / `activeTab = scope.activeStack,` |
- [x] 3. Запустить `./gradlew :strata-navigation:updateLegacyAbi` — `BUILD SUCCESSFUL`, в дампах `getTabs` и `getActiveTab` сменились на `getStacks` и `getActiveStack`
- [x] 4. Запустить `./gradlew :strata-navigation:desktopTest :strata-screen:desktopTest --parallel` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-navigation:check :strata-screen:check :sample:tabs:check :sample:list-detail:check --parallel` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест, код и дампы вместе

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `git grep -n Tab -- 'strata-*/api/*'` ничего не находит
- [x] Крайние случаи обработаны: UI-тесты семплов `tabs` и `list-detail` прошли без правки ожиданий

## PR 6: Контейнер с одним стеком регистрируется первым экраном
**Объём:** `ContainerBuilder.kt`, `WizardScreens.kt`, 9 файлов спек и данных; ≈ 11 файлов. Дампы API не меняются: `inline reified` в них не попадает (опыт)

### Задача 8: Формы `startRouteFunction`
- Изменить: `nav/screen/ContainerBuilder.kt` — две новые функции
- Изменить: `navTest/screen/ScreenSpecData.kt`, `navDesktop/screen/ContainerBuilderSpec.kt` — новые случаи
- Изменить: остальные данные спек, где у контейнера один стек, — таблица шага 1

- [x] 1. Тест: переход форм с одним стеком; первый экран получает поле маршрута; контейнер без результата

  `ScreenSpecData.kt` — `makeFlowContainer` и `makeSlotContainer` переходят на новую форму, две функции добавляются:
  ```kotlin
  // Мастер: первый шаг получает поле маршрута контейнера.
  fun makeFlowContainer(): ScreenFactory<TestRoute.Flow> {
      return container<TestRoute.Flow, TestResult>(
          startRouteFunction = { route -> TestRoute.Item(id = route.itemId) },
      ) { _, _ -> }
  }

  fun makeTransitionSingleContainer(): ScreenFactory<TestRoute.Tabs> {
      return container<TestRoute.Tabs>(
          startRouteFunction = { _ -> TestRoute.Feed },
          transitions = StrataTransitions.default,
      ) { _, _ -> }
  }

  fun makeTransitionSingleFlowContainer(): ScreenFactory<TestRoute.Flow> {
      return container<TestRoute.Flow, TestResult>(
          startRouteFunction = { _ -> TestRoute.Feed },
          transitions = StrataTransitions.default,
      ) { _, _ -> }
  }
  ```
  ```kotlin
  // Оболочка рисует слот активного стека из области, которую дал хост.
  fun makeSlotContainer(): ScreenFactory<TestRoute.Tabs> {
      return container<TestRoute.Tabs>(startRouteFunction = { _ -> TestRoute.Feed }) { _, scope ->
          scope.Content()
      }
  }
  ```
  `ContainerBuilderSpec.kt` — в `withGivens` «свой переход», перед случаем «не задан»:
  ```kotlin
          case(
              arg1 = "контейнер с одним стеком",
              arg2 = makeTransitionSingleContainer(),
              arg3 = StrataTransitions.default,
          ),
          case(
              arg1 = "контейнер с одним стеком и результатом",
              arg2 = makeTransitionSingleFlowContainer(),
              arg3 = StrataTransitions.default,
          ),
  ```
  `makeTransitionContainer` и `makeTransitionFlowContainer` остаются на прежней форме: они проверяют её.

  | Файл | Было | Стало |
  |------|------|-------|
  | `adaptiveTest/DetailPaneSpecData.kt:28` | `tabsFunction = { _ -> listOf(PaneTestRoute.Mail) }` | `startRouteFunction = { _ -> PaneTestRoute.Mail }` |
  | `navDesktop/host/ContainerPanelSpecData.kt:22`, `LocalRoutesAboveSpecData.kt:26`, `StrataNavHostSpecData.kt:398`, `saving/RememberContainerStateSpecData.kt:26`, `navDesktop/screen/ContainerScopeSpecData.kt:24` | `tabsFunction = { _ -> listOf(TestRoute.Feed) }` | `startRouteFunction = { _ -> TestRoute.Feed }` |
  | `StrataNavHostSpecData.kt:193`, `ContainerScopeSpecData.kt:31` | `tabsFunction = { route -> listOf(TestRoute.Item(id = route.itemId)) },` | `startRouteFunction = { route -> TestRoute.Item(id = route.itemId) },` |
  | `StrataNavHostSpecData.kt:406-408,428-430`, `saving/RememberContainerStatesSpecData.kt:77-79` | `tabsFunction = { route ->` / `listOf(TestRoute.Item(id = route.itemId))` / `},` | `startRouteFunction = { route -> TestRoute.Item(id = route.itemId) },` |

  Строка `LocalRoutesAboveSpecData.kt:26` после замены остаётся одной: она короче 120.
- [x] 2. Минимальный код: в `ContainerBuilder.kt` — фраза `Мастер — контейнер с одной вкладкой.` в KDoc первой функции удаляется, в конец файла:
  ```kotlin

  /**
   * Описывает контейнер с одним стеком.
   *
   * ### Когда
   * Мастер из нескольких шагов или экран с общим заголовком: стек внутри один, и переключать нечего.
   *
   * ### Пример
   * ```
   * container<FilterWizardRoute>(
   *     startRouteFunction = { _ -> CategoryStepRoute },
   * ) { _, scope -> scope.Content() }
   * ```
   *
   * @param R маршрут контейнера
   * @param startRouteFunction по маршруту контейнера возвращает маршрут первого экрана
   * @param transitions переход, с которым контейнер открывается, закрывается и ведётся жестом «назад» — целиком, вместе
   * с оболочкой, на любом шаге; `null` — переход хоста. Экраны внутри контейнера открываются со своими переходами
   * @param contentConsumer рисует оболочку; получает маршрут контейнера и область со стеком
   * @return фабрика для [Screens]
   */
  @JvmName("singleStackContainer")
  public inline fun <reified R : Route> container(
      noinline startRouteFunction: (R) -> Route,
      transitions: StrataTransitions? = null,
      noinline contentConsumer: @Composable (R, ContainerScope) -> Unit,
  ): ScreenFactory<R> {
      return container<R>(
          tabsFunction = { route -> listOf(startRouteFunction(route)) },
          transitions = transitions,
          contentConsumer = contentConsumer,
      )
  }

  /**
   * Описывает контейнер с одним стеком, который возвращает результат при закрытии.
   *
   * ### Когда
   * Мастер из нескольких шагов отдаёт итог экрану, который его открыл.
   *
   * ### Пример
   * ```
   * container<FilterWizardRoute, FilterResult>(
   *     startRouteFunction = { route -> CategoryStepRoute(route.category) },
   * ) { _, scope -> scope.Content() }
   * ```
   *
   * @param R маршрут контейнера; он же объявляет тип результата
   * @param O тип результата; должен совпадать с типом в маршруте, иначе код не скомпилируется
   * @param startRouteFunction по маршруту контейнера возвращает маршрут первого экрана
   * @param transitions переход, с которым контейнер открывается, закрывается и ведётся жестом «назад» — целиком, вместе
   * с оболочкой, на любом шаге; `null` — переход хоста. Экраны внутри контейнера открываются со своими переходами
   * @param contentConsumer рисует оболочку; получает маршрут контейнера и область со стеком
   * @return фабрика для [Screens]
   */
  @JvmName("singleStackContainerWithResult")
  public inline fun <reified R : ResultRoute<O>, reified O : NavigationResult> container(
      noinline startRouteFunction: (R) -> Route,
      transitions: StrataTransitions? = null,
      noinline contentConsumer: @Composable (R, ContainerScope) -> Unit,
  ): ScreenFactory<R> {
      return container<R, O>(
          tabsFunction = { route -> listOf(startRouteFunction(route)) },
          transitions = transitions,
          contentConsumer = contentConsumer,
      )
  }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:updateLegacyAbi` — `BUILD SUCCESSFUL`, дампы без изменений
- [x] 4. Запустить `./gradlew :strata-navigation:desktopTest --tests '*ContainerBuilderSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-navigation:check :strata-navigation-adaptive:check --parallel` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест и код вместе

### Задача 9: Мастер на `startRouteFunction`
- Изменить: `sample/wizard/src/commonMain/kotlin/io/github/nakulov/strata/sample/wizard/WizardScreens.kt:69`

- [x] 1. Тест: новый не нужен — `WizardScreensSpec` уже проверяет первый шаг, результат и жест
- [x] 2. Минимальный код: `tabsFunction = { _ -> listOf(steps.first()) },` → `startRouteFunction = { _ -> steps.first() },`
- [x] 3. Запустить `./gradlew :sample:wizard:desktopTest --tests '*WizardScreensSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:wizard:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: мастер зарегистрирован через `startRouteFunction`
- [x] Крайние случаи обработаны: обе формы, с результатом и без, — в `ContainerBuilderSpec`

## PR 7: Контейнер с несколькими стеками регистрируется через `stacksFunction`
**Объём:** 5 файлов `nav/`, `StrataContainerScreen.kt` (KDoc), 8 файлов спек и данных, 2 семпла; ≈ 16 файлов

### Задача 10: Текст ошибки о пустых стеках
- Изменить: `nav/screen/LambdaContainerFactory.kt:8-11,29`
- Изменить: `navTest/screen/ScreenSpecData.kt:41`, `navDesktop/screen/ContainerBuilderSpec.kt:56,60`

- [x] 1. Падающий тест: `ScreenSpecData.kt` — `const val INVALID_STACKS_MESSAGE = "Стеки контейнера пусты или повторяются: Tabs"` вместо `INVALID_TABS_MESSAGE`; в `ContainerBuilderSpec.kt` — `message = INVALID_STACKS_MESSAGE`, `"неверные вкладки: ${case.arg1}"` → `"неверные стеки: ${case.arg1}"`
- [x] 2. Запустить `./gradlew :strata-navigation:desktopTest --tests '*ContainerBuilderSpec*'` — падает: ожидалось «Стеки контейнера пусты или повторяются: Tabs», пришло «Вкладки контейнера пусты или повторяются: Tabs»
- [x] 3. Минимальный код: константа и её вызов, комментарий класса
  ```kotlin
  private const val INVALID_STACKS = "Стеки контейнера пусты или повторяются: "

  // @PublishedApi — её создаёт inline-сборщик container<R> { … } в коде приложения. Пустой список уронил бы выбор
  // стартового стека, повторы — выбор стека по маршруту: ошибка — сразу с именем маршрута.
  ```
- [x] 4. Запустить команду шага 2 — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест и код вместе

### Задача 11: `stacksFunction`
- Изменить: `nav/screen/ContainerBuilder.kt`, `LambdaContainerFactory.kt`, `ScreenFactory.kt:47-50,68-73`, `Screens.kt:64-66`, `nav/command/EntryFactory.kt`
- Изменить: `screen/host/StrataContainerScreen.kt:41`, `listDetail/ListDetailScreens.kt:58`, `tabs/TabsScreens.kt:47`
- Изменить: спеки — см. шаг 1

- [x] 1. Тест: прежние проверки под новые имена

  | Файл | Было | Стало |
  |------|------|-------|
  | `navTest/command/EntryFactorySpec.kt:16,19-22` | `val tabs = makeFactoryTabs()`, `findTabs(…)`, `returns tabs` | `val startRoutes = makeFactoryTabs()`, `findStacks(…)`, `returns startRoutes` |
  | `navTest/screen/ScreensSpec.kt:26` | `screens.findTabs(TestRoute.Home)` | `screens.findStacks(TestRoute.Home)` |
  | `navDesktop/screen/ContainerBuilderSpec.kt:52-53` | `makeFlowTabs()`, `factory.findTabs(` | `makeFlowStacks()`, `factory.findStacks(` |
  | `navDesktop/screen/ContainerBuilderSpec.kt:57-58,61` | `makeEmptyTabsContainer()`, `makeRepeatedTabsContainer()`, `invalidFactory.findTabs(` | `makeEmptyStacksContainer()`, `makeRepeatedStacksContainer()`, `invalidFactory.findStacks(` |
  | `navTest/screen/ScreenSpecData.kt` | `makeFlowTabs`, `makeEmptyTabsContainer`, `makeRepeatedTabsContainer`, `tabsFunction = ` | `makeFlowStacks`, `makeEmptyStacksContainer`, `makeRepeatedStacksContainer`, `stacksFunction = ` |
  | `navDesktop/host/StrataNavHostSpecData.kt:416,487`, `navDesktop/host/saving/RememberContainerStatesSpecData.kt:70`, `adaptiveTest/RememberListDetailStrategySpecData.kt:45`, `strata-screen/…/host/StrataContainerScreenSpecData.kt:89` | `tabsFunction = ` | `stacksFunction = ` |
- [x] 2. Минимальный код

  `ContainerBuilder.kt` — первые две функции; в формах с одним стеком (задача 8) `tabsFunction = { route -> … }` → `stacksFunction = { route -> … }`:
  ```kotlin
  /**
   * Описывает контейнер с несколькими стеками: экран, внутри которого открываются другие экраны.
   *
   * ### Когда
   * Нужны вкладки с общей панелью или список разделов, и у каждого раздела свои открытые экраны. Для мастера и других
   * контейнеров с одним стеком есть форма с `startRouteFunction`.
   *
   * ### Как работает
   * Контейнер рисует только оболочку, например панель вкладок и общий заголовок. Экран активного стека появляется там,
   * где оболочка вызвала `scope.Content()`. Контейнер всегда занимает всё окно.
   *
   * Все стеки создаются сразу при открытии контейнера, показан первый. Пустой список или повтор в нём — ошибка
   * [IllegalArgumentException] при открытии контейнера.
   *
   * ### Пример
   * ```
   * container<HomeRoute>(
   *     stacksFunction = { _ -> listOf(SearchRoute, FavoritesRoute) },
   * ) { _, scope -> HomeShell(scope) }
   * ```
   *
   * @param R маршрут контейнера
   * @param stacksFunction по маршруту контейнера возвращает маршруты первых экранов, по одному на стек; первый стек —
   * стартовый
   * @param transitions переход, с которым контейнер открывается, закрывается и ведётся жестом «назад» — целиком, вместе
   * с оболочкой, на любом шаге; `null` — переход хоста. Экраны внутри контейнера открываются со своими переходами
   * @param contentConsumer рисует оболочку; получает маршрут контейнера и область со стеками
   * @return фабрика для [Screens]
   */
  public inline fun <reified R : Route> container(
      noinline stacksFunction: (R) -> List<Route>,
      transitions: StrataTransitions? = null,
      noinline contentConsumer: @Composable (R, ContainerScope) -> Unit,
  ): ScreenFactory<R> {
      return LambdaContainerFactory(
          routeClass = R::class,
          routeSerializer = serializer<R>(),
          resultType = null,
          transitions = transitions,
          stacksFunction = stacksFunction,
          contentConsumer = contentConsumer,
      )
  }

  // JvmName: сигнатура на JVM та же, что у container<R>, — тип результата лишь параметр типа. У форм с одним стеком она
  // тоже совпала бы: тип результата лямбды на JVM стирается.

  /**
   * Описывает контейнер с несколькими стеками, который возвращает результат при закрытии.
   *
   * ### Когда
   * Контейнер отдаёт итог экрану, который его открыл. Контейнер без результата — `container<R>`.
   *
   * ### Пример
   * ```
   * container<FilterRoute, FilterResult>(
   *     stacksFunction = { route -> listOf(CategoryRoute(route.category), PriceRoute) },
   * ) { _, scope -> FilterShell(scope) }
   * ```
   *
   * @param R маршрут контейнера; он же объявляет тип результата
   * @param O тип результата; должен совпадать с типом в маршруте, иначе код не скомпилируется
   * @param stacksFunction по маршруту контейнера возвращает маршруты первых экранов, по одному на стек; первый стек —
   * стартовый
   * @param transitions переход, с которым контейнер открывается, закрывается и ведётся жестом «назад» — целиком, вместе
   * с оболочкой, на любом шаге; `null` — переход хоста. Экраны внутри контейнера открываются со своими переходами
   * @param contentConsumer рисует оболочку; получает маршрут контейнера и область со стеками
   * @return фабрика для [Screens]
   */
  @JvmName("containerWithResult")
  public inline fun <reified R : ResultRoute<O>, reified O : NavigationResult> container(
      noinline stacksFunction: (R) -> List<Route>,
      transitions: StrataTransitions? = null,
      noinline contentConsumer: @Composable (R, ContainerScope) -> Unit,
  ): ScreenFactory<R> {
      return LambdaContainerFactory(
          routeClass = R::class,
          routeSerializer = serializer<R>(),
          resultType = ResultType.of<O>(),
          transitions = transitions,
          stacksFunction = stacksFunction,
          contentConsumer = contentConsumer,
      )
  }
  ```

  `LambdaContainerFactory.kt` — параметр `private val stacksFunction: (R) -> List<Route>,` и функция:
  ```kotlin
      override fun findStacks(route: R): List<Route> {
          val stacks = stacksFunction(route)
          require(stacks.isNotEmpty() && stacks.distinct() == stacks) { INVALID_STACKS + routeClass.simpleName }
          return stacks
      }
  ```

  `ScreenFactory.kt`:
  ```kotlin
      // Стеки задаёт регистрация контейнера от его маршрута; обычный экран — не контейнер.
      internal open fun findStacks(route: R): List<Route>? {
          return null
      }
  ```
  ```kotlin
      internal fun findRouteStacks(route: Route): List<Route>? {
          // Как в RouteContent: фабрика взята по классу маршрута (Screens.requireFactory) — приведение к R проверено
          // реестром; подавление согласовано планом #68 (KT-DOC-7).
          @Suppress("UNCHECKED_CAST")
          return findStacks(route as R)
      }
  ```

  `Screens.kt`:
  ```kotlin
      internal fun findStacks(route: Route): List<Route>? {
          return requireFactory(route).findRouteStacks(route)
      }
  ```

  | Файл | Было | Стало |
  |------|------|-------|
  | `EntryFactory.kt` | `screens.findTabs(route)` | `screens.findStacks(route)` |
  | `StrataContainerScreen.kt:41`, `ListDetailScreens.kt:58`, `TabsScreens.kt:47` | `tabsFunction = ` | `stacksFunction = ` |
  | `ListDetailScreens.kt:56` | `// Один список на вкладки контейнера и на надписи панели:` | `// Один список на стеки контейнера и на надписи панели:` |
- [x] 3. Запустить `./gradlew :strata-navigation:updateLegacyAbi` — `BUILD SUCCESSFUL`, дампы без изменений
- [x] 4. Запустить `./gradlew :strata-navigation:desktopTest --tests '*ContainerBuilderSpec*' --tests '*ScreensSpec*' --tests '*EntryFactorySpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-navigation:check :strata-navigation-adaptive:check :strata-screen:check :sample:tabs:check :sample:list-detail:check --parallel` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `git grep -nE 'tabsFunction|findTabs' -- '*.kt'` ничего не находит
- [x] Крайние случаи обработаны: пустой список и повтор — в `ContainerBuilderSpec`

## PR 8: «Назад» с первого экрана не первого стека настраивается
**Объём:** 9 файлов `nav/`, 5 файлов спек и данных, 2 дампа API; ≈ 16 файлов

### Задача 12: `StackBack` в регистрации
- Создать: `nav/screen/StackBack.kt`
- Изменить: `nav/screen/ContainerBuilder.kt`, `LambdaContainerFactory.kt`, `ScreenFactory.kt`, `Screens.kt`
- Изменить: `navTest/screen/ScreenSpecData.kt`, `ScreensSpec.kt`, `navDesktop/screen/ContainerBuilderSpec.kt`

- [x] 1. Тест: значение по умолчанию, `Close` в обеих формах, `Screens` отдаёт значение по маршруту

  `ScreenSpecData.kt`:
  ```kotlin
  fun makeCloseContainer(): ScreenFactory<TestRoute.Tabs> {
      return container<TestRoute.Tabs>(
          stacksFunction = { _ -> listOf(TestRoute.Feed, TestRoute.Profile) },
          stackBack = StackBack.Close,
      ) { _, _ -> }
  }

  fun makeCloseFlowContainer(): ScreenFactory<TestRoute.Flow> {
      return container<TestRoute.Flow, TestResult>(
          stacksFunction = { _ -> listOf(TestRoute.Feed, TestRoute.Profile) },
          stackBack = StackBack.Close,
      ) { _, _ -> }
  }
  ```
  `ContainerBuilderSpec.kt` — после `withGivens` «свой переход»:
  ```kotlin
      withGivens(
          nameFn = { case -> "«назад» с первого экрана не первого стека: ${case.arg1}" },
          case(arg1 = "не задан", arg2 = makeTransitionContainer(), arg3 = StackBack.ToStart),
          case(arg1 = "контейнер", arg2 = makeCloseContainer(), arg3 = StackBack.Close),
          case(arg1 = "контейнер с результатом", arg2 = makeCloseFlowContainer(), arg3 = StackBack.Close),
      ) { name, stackBackFactory, expected ->
          shouldReturnTest(expected, options = TestOptions(name)) {
              stackBackFactory.stackBack
          }
      }
  ```
  `ScreensSpec.kt` — после проверки `findStacks`:
  ```kotlin
      shouldReturnTest(expected = StackBack.Close) {
          Screens(setOf(makeCloseContainer())).getStackBack(TestRoute.Tabs)
      }
  ```
- [x] 2. Минимальный код

  `nav/screen/StackBack.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.screen

  /**
   * Куда ведёт «назад» с первого экрана стека, если этот стек в контейнере не первый.
   *
   * Со второго и следующих экранов «назад» всегда закрывает верхний экран стека. С первого экрана первого стека «назад»
   * закрывает контейнер.
   */
  public enum class StackBack {
      /**
       * Показывает первый стек контейнера. Так ведут себя вкладки нижней панели.
       */
      ToStart,

      /**
       * Закрывает контейнер вместе со всеми стеками. Так ведёт себя список разделов: разделы равны, и возвращаться к
       * первому незачем. Если под контейнером ничего нет, «назад» получает приложение.
       */
      Close,
  }
  ```
  `ContainerBuilder.kt` — в обеих формах `stacksFunction`:
  - KDoc после `@param stacksFunction`: ` * @param stackBack куда ведёт «назад» с первого экрана не первого стека; по умолчанию — на первый стек`;
  - параметр после `stacksFunction`: `stackBack: StackBack = StackBack.ToStart,`;
  - аргумент `LambdaContainerFactory` после `transitions = transitions,`: `stackBack = stackBack,`.

  `LambdaContainerFactory.kt` — параметр после `transitions: StrataTransitions?,`: `override val stackBack: StackBack,`.

  `ScreenFactory.kt` — перед `findStacks`:
  ```kotlin
      // Читается только у контейнера; у обычного экрана и контейнера с одним стеком выбирать не из чего.
      internal open val stackBack: StackBack = StackBack.ToStart
  ```
  `Screens.kt` — после `findStacks`:
  ```kotlin
      internal fun getStackBack(route: Route): StackBack {
          return requireFactory(route).stackBack
      }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:updateLegacyAbi` — `BUILD SUCCESSFUL`, в дампах появился `StackBack`, у `LambdaContainerFactory` — новый параметр
- [x] 4. Запустить `./gradlew :strata-navigation:desktopTest --tests '*ContainerBuilderSpec*' --tests '*ScreensSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест, код и дампы вместе

### Задача 13: `BackReducer` учитывает `StackBack`
- Изменить: `nav/command/BackReducer.kt`, `nav/holder/CreateNavigationHolder.kt:39`, KDoc `nav/holder/NavigationHolder.kt:78`, `nav/host/StrataNavHost.kt:26-27`
- Изменить: `navTest/command/BackReducerSpec.kt`, `BackReducerSpecData.kt`

- [x] 1. Тест: `ToStart`, `Close`, вложенные контейнеры с разными режимами

  `BackReducerSpec.kt` — целиком:
  ```kotlin
  package io.github.nakulov.strata.navigation.command

  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.makeHomeOnlyState
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.screen.StackBack
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.every
  import io.mockk.mockk

  class BackReducerSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val popReducer = mockk<PopReducer> {
          every { pop(makeBackFeedTarget(), result = null) } returns makeBackPopped()
          every { pop(makeBackRootTarget(), result = null) } returns makeBackPopped()
          every { pop(makeBackProfileRootTarget(), result = null) } returns makeBackPopped()
          every { pop(makeBackDeepProfileTarget(), result = null) } returns makeBackPopped()
          every { pop(makeBackNestedOuterTarget(), result = null) } returns makeBackPopped()
      }
      val screens = mockk<Screens>()
      val reducer = BackReducer(popReducer, screens)

      withGivens(
          nameFn = { case -> "Назад, ToStart: ${case.arg1}" },
          case(arg1 = makeBackDeepFeedState(), arg2 = makeBackPopped()),
          case(arg1 = makeBackProfileState(), arg2 = makeBackStartTabApplied()),
          case(arg1 = makeBackFeedRootState(), arg2 = makeBackPopped()),
          case(arg1 = makeHomeOnlyState(), arg2 = makeRejected(BACK_AT_ROOT_MESSAGE)),
      ) { state, expected ->
          shouldReturnTest(expected) {
              every { screens.getStackBack(TestRoute.Tabs) } returns StackBack.ToStart
              reducer.back(state)
          }
      }
      withGivens(
          nameFn = { case -> "Назад, Close: ${case.arg1}" },
          case(arg1 = "второй стек, два экрана", arg2 = makeBackDeepProfileState(), arg3 = makeBackPopped()),
          case(arg1 = "второй стек, первый экран", arg2 = makeBackProfileState(), arg3 = makeBackPopped()),
          case(
              arg1 = "второй стек, контейнер в корне",
              arg2 = makeBackOnlyTabsState(),
              arg3 = makeRejected(BACK_AT_ROOT_MESSAGE),
          ),
      ) { name, state, expected ->
          shouldReturnTest(expected, options = TestOptions(name)) {
              every { screens.getStackBack(TestRoute.Tabs) } returns StackBack.Close
              reducer.back(state)
          }
      }
      withGivens(
          nameFn = { case -> "Назад из вложенного контейнера: ${case.arg1}" },
          case(
              arg1 = "вложенный закрывается, внешний возвращает на первый стек",
              arg2 = StackBack.Close,
              arg3 = StackBack.ToStart,
              arg4 = makeBackNestedStartApplied(),
          ),
          case(
              arg1 = "вложенный возвращает на первый стек, внешний закрывается",
              arg2 = StackBack.ToStart,
              arg3 = StackBack.Close,
              arg4 = makeBackNestedInnerApplied(),
          ),
          case(
              arg1 = "закрываются оба",
              arg2 = StackBack.Close,
              arg3 = StackBack.Close,
              arg4 = makeBackPopped(),
          ),
      ) { name, innerBack, outerBack, expected ->
          shouldReturnTest(expected, options = TestOptions(name)) {
              every { screens.getStackBack(makeBackInnerRoute()) } returns innerBack
              every { screens.getStackBack(TestRoute.Tabs) } returns outerBack
              reducer.back(makeBackNestedState())
          }
      }
  })
  ```

  `BackReducerSpecData.kt` — новые импорты: `INNER_TABS_ID`, `ITEM_KEY`, `makeHomeEntry`, `makeInnerFeedEntry`, `makeItemEntry`, `makePickerEntry`, `makeProfileEntry`, `makeTabsEntry` из `io.github.nakulov.strata.navigation`; `ContainerStack`, `EntryContainer`, `StackEntry` из `….tree`. После `makeBackRootTarget`:
  ```kotlin
  fun makeBackDeepProfileState(): NavigationState {
      val profileEntries = listOf(makeProfileEntry(), makeItemEntry())
      val tabs = makeTabsEntry(
          makeTabFeedRootEntries(),
          TestRoute.Profile,
          profileEntries,
      )
      return NavigationState(root = listOf(makeHomeEntry(), tabs))
  }

  fun makeBackOnlyTabsState(): NavigationState {
      return NavigationState(root = listOf(makeTabsEntry(makeTabFeedRootEntries(), TestRoute.Profile)))
  }

  internal fun makeBackProfileRootTarget(): StackTarget {
      return StackTarget(state = makeBackProfileState(), address = StackAddress.Root)
  }

  internal fun makeBackDeepProfileTarget(): StackTarget {
      return StackTarget(
          state = makeBackDeepProfileState(),
          address = StackAddress.Container(containerId = TABS_ID, startRoute = TestRoute.Profile),
      )
  }

  // Во втором стеке внешнего контейнера один экран — вложенный контейнер, и в нём активен второй стек.
  fun makeBackNestedState(): NavigationState {
      return makeBackNested(outerStack = TestRoute.Profile, innerStack = TestRoute.Picker)
  }

  internal fun makeBackNestedStartApplied(): Reduction {
      return Reduction.Applied(state = makeBackNested(outerStack = TestRoute.Feed, innerStack = TestRoute.Picker))
  }

  internal fun makeBackNestedInnerApplied(): Reduction {
      return Reduction.Applied(state = makeBackNested(outerStack = TestRoute.Profile, innerStack = TestRoute.Home))
  }

  internal fun makeBackNestedOuterTarget(): StackTarget {
      return StackTarget(state = makeBackNestedState(), address = StackAddress.Root)
  }

  fun makeBackInnerRoute(): TestRoute {
      return TestRoute.Flow(itemId = ITEM_KEY)
  }

  private fun makeBackNested(outerStack: TestRoute, innerStack: TestRoute): NavigationState {
      val inner = StackEntry(
          id = INNER_TABS_ID,
          route = makeBackInnerRoute(),
          container = EntryContainer(
              stacks = listOf(
                  ContainerStack(startRoute = TestRoute.Home, entries = listOf(makeInnerFeedEntry())),
                  ContainerStack(startRoute = TestRoute.Picker, entries = listOf(makePickerEntry())),
              ),
              activeStack = innerStack,
          ),
      )
      val outer = makeTabsEntry(
          makeTabFeedRootEntries(),
          outerStack,
          listOf(inner),
      )
      return NavigationState(root = listOf(makeHomeEntry(), outer))
  }
  ```
- [x] 2. Минимальный код

  `BackReducer.kt` — импорты `screen.Screens` и `screen.StackBack`, комментарий, конструктор, условие в `selectStartStack`:
  ```kotlin
  // От самого глубокого стека активного пути вверх: снять верхнюю запись, с первого экрана не первого стека — по
  // stackBack контейнера, иначе — уровнем выше; на корне — отказ, «назад» решает платформа.
  internal class BackReducer(
      private val popReducer: PopReducer,
      private val screens: Screens,
  ) {
  ```
  ```kotlin
          if (address.startRoute == startRoute || screens.getStackBack(entry.route) == StackBack.Close) return null
  ```
  `CreateNavigationHolder.kt` — `BackReducer(popReducer)` → `BackReducer(popReducer, screens)`.

  KDoc `NavigationHolder.back`:
  ```kotlin
       * Возвращается на шаг назад: закрывает верхний экран. С первого экрана не первого стека контейнера — туда, куда
       * ведёт `StackBack` этого контейнера.
  ```
  KDoc `StrataNavHost`:
  ```kotlin
   * Экран хранит ViewModel и `rememberSaveable`, пока он есть в дереве навигации, даже в фоновом стеке контейнера.
   * «Назад» закрывает верхний экран, а с первого экрана не первого стека ведёт туда, куда задано `StackBack` контейнера.
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*BackReducerSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: случаи `Close` в `BackReducerSpec` зелёные
- [x] Крайние случаи обработаны: контейнер в корне, два экрана в стеке, вложенные контейнеры с разными режимами

## PR 9: Жест «назад» не показывает экран, который не откроется
**Объём:** 4 файла `nav/`, 4 файла спек и данных; ≈ 8 файлов

### Задача 14: Жест без ложного предпросмотра
- Создать: `nav/host/RememberHostSceneState.kt` — сцены хоста; вход: `rememberHostSceneState(treeEntries, sceneStrategies, onBackAction): SceneState<Route>`
- Создать: `nav/host/RememberHostBackState.kt` — обработчики «назад»; вход: `rememberHostBackState(holder, state, sceneState): NavigationEventState<SceneInfo<Route>>`
- Изменить: `nav/host/StrataNavHost.kt`, `nav/holder/NavigationHolder.kt:111-114`
- Изменить: `navDesktop/host/StrataNavHostSpec.kt`, `StrataNavHostSpecData.kt`, `navTest/holder/NavigationHolderSpec.kt`, `NavigationHolderSpecData.kt`

- [x] 1. Падающий тест: жест со второго стека контейнера над главным экраном; рядом — контейнер в корне и обработчик самого экрана

  `NavigationHolderSpec` меняется в шаге 3: до появления `isBackWithoutPreview` её новые случаи не компилируются, и падение ничего бы не показало.

  `StrataNavHostSpec.kt` — импорты `androidx.compose.ui.test.assertCountEquals`, `androidx.compose.ui.test.onAllNodesWithText`, `io.github.nakulov.strata.navigation.screen.StackBack`; после given «„назад“ на корне контейнера с нестартовой вкладки»:
  ```kotlin
      given(name = "жест «назад» со второго стека контейнера в корне — без предпросмотра") {
          excludeRecords {
              events.equals(any())
              events.onResult(any())
              events.onExecuted(any())
          }
          `when` {
              runComposeUiTest {
                  setContent {
                      HostBackInputEffect(backInput)
                      StrataNavHost(tabsHolder)
                  }
                  onNodeWithText(HOST_FEED_LABEL).performClick()
                  waitForIdle()
                  backInput.swipe(HOST_HALF_SWIPE)
                  waitForIdle()
                  onAllNodesWithText(HOST_FEED_LABEL).assertCountEquals(HOST_NO_NODES)
                  backInput.back()
                  waitForIdle()
                  onNodeWithText(HOST_FEED_LABEL).assertExists()
              }
              then {
                  verifySequence {
                      events.onShown(label = HOST_FEED_LABEL, count = HOST_FIRST_SHOW)
                      events.onShown(label = HOST_PROFILE_LABEL, count = HOST_FIRST_SHOW)
                      events.onShown(label = HOST_FEED_LABEL, count = HOST_SECOND_SHOW)
                  }
              }
          }
      }
      withGivens(
          nameFn = { case -> "жест «назад» со второго стека контейнера над главным экраном: ${case.arg1}" },
          case(
              arg1 = StackBack.ToStart,
              arg2 = HOST_NO_NODES,
              arg3 = HOST_FEED_LABEL,
          ),
          case(
              arg1 = StackBack.Close,
              arg2 = HOST_ONE_NODE,
              arg3 = HOST_HOME_LABEL,
          ),
      ) { stackBack, previewedHomes, labelAfterBack ->
          val stackBackHolder = createDetachedNavigationHolder(
              makeHostStackBackScreens(events, stackBack),
              TestRoute.Home,
              logger,
          )
          excludeRecords {
              events.equals(any())
              events.onResult(any())
              events.onExecuted(any())
              events.onViewModelCleared(any())
          }
          `when` {
              runComposeUiTest {
                  setContent {
                      HostBackInputEffect(backInput)
                      StrataNavHost(stackBackHolder)
                  }
                  onNodeWithText(HOST_HOME_LABEL).performClick()
                  waitForIdle()
                  onNodeWithText(HOST_FEED_LABEL).performClick()
                  waitForIdle()
                  backInput.swipe(HOST_HALF_SWIPE)
                  waitForIdle()
                  onAllNodesWithText(HOST_HOME_LABEL).assertCountEquals(previewedHomes)
                  backInput.back()
                  waitForIdle()
                  onNodeWithText(labelAfterBack).assertExists()
              }
              then {
                  verifySequence {
                      events.onShown(label = HOST_HOME_LABEL, count = HOST_FIRST_SHOW)
                      events.onShown(label = HOST_FEED_LABEL, count = HOST_FIRST_SHOW)
                      events.onShown(label = HOST_PROFILE_LABEL, count = HOST_FIRST_SHOW)
                      events.onShown(labelAfterBack, count = HOST_SECOND_SHOW)
                  }
              }
          }
      }
      given(name = "свой обработчик «назад» экрана во втором стеке — раньше возврата на первый стек") {
          val ownBackHolder = createDetachedNavigationHolder(
              makeHostOwnBackScreens(events),
              TestRoute.Home,
              logger,
          )
          excludeRecords {
              events.equals(any())
              events.onResult(any())
              events.onExecuted(any())
          }
          `when` {
              runComposeUiTest {
                  setContent {
                      HostBackInputEffect(backInput)
                      StrataNavHost(ownBackHolder)
                  }
                  onNodeWithText(HOST_HOME_LABEL).performClick()
                  waitForIdle()
                  onNodeWithText(HOST_FEED_LABEL).performClick()
                  waitForIdle()
                  backInput.back()
                  waitForIdle()
              }
              then {
                  verifySequence {
                      events.onShown(label = HOST_HOME_LABEL, count = HOST_FIRST_SHOW)
                      events.onShown(label = HOST_FEED_LABEL, count = HOST_FIRST_SHOW)
                      events.onShown(label = HOST_PROFILE_LABEL, count = HOST_FIRST_SHOW)
                      events.onAppBack()
                  }
              }
          }
      }
  ```

  `StrataNavHostSpecData.kt` — импорт `….screen.StackBack`; константы после `HOST_HALF_SWIPE`; функции после `makeHostTabsScreens`:
  ```kotlin
  const val HOST_NO_NODES = 0
  const val HOST_ONE_NODE = 1
  ```
  ```kotlin
  // Главный экран открывает контейнер из ленты и профиля; лента по клику выбирает профиль.
  fun makeHostStackBackScreens(events: HostEvents, stackBack: StackBack): Screens {
      return Screens(
          setOf(
              makeStackBackHomeScreen(events),
              makeStackBackContainer(stackBack),
              makeStackBackFeedScreen(events),
              screen<TestRoute.Profile> { _ ->
                  RouteTestScreen(
                      HOST_PROFILE_LABEL,
                      makeSelectStackCommand(TestRoute.Feed),
                      events,
                  )
              },
          ),
      )
  }

  // То же, но у профиля свой обработчик «назад».
  fun makeHostOwnBackScreens(events: HostEvents): Screens {
      return Screens(
          setOf(
              makeStackBackHomeScreen(events),
              makeStackBackContainer(StackBack.ToStart),
              makeStackBackFeedScreen(events),
              screen<TestRoute.Profile> { _ ->
                  AppBackHandler(events)
                  RouteTestScreen(
                      HOST_PROFILE_LABEL,
                      makeSelectStackCommand(TestRoute.Feed),
                      events,
                  )
              },
          ),
      )
  }

  private fun makeStackBackHomeScreen(events: HostEvents): ScreenFactory<TestRoute.Home> {
      return screen<TestRoute.Home> { _ ->
          RouteTestScreen(
              HOST_HOME_LABEL,
              NavigationCommand.Push(route = TestRoute.Tabs),
              events,
          )
      }
  }

  private fun makeStackBackFeedScreen(events: HostEvents): ScreenFactory<TestRoute.Feed> {
      return screen<TestRoute.Feed> { _ ->
          RouteTestScreen(
              HOST_FEED_LABEL,
              makeSelectStackCommand(TestRoute.Profile),
              events,
          )
      }
  }

  private fun makeStackBackContainer(stackBack: StackBack): ScreenFactory<TestRoute.Tabs> {
      return container<TestRoute.Tabs>(
          stacksFunction = { _ -> listOf(TestRoute.Feed, TestRoute.Profile) },
          stackBack = stackBack,
      ) { _, scope -> scope.Content() }
  }
  ```
- [x] 2. Запустить `./gradlew :strata-navigation:desktopTest --tests '*StrataNavHostSpec*'` — падает один случай, `ToStart`: `Failed to assert count of nodes. Reason: Did not expect any node but found '1' node that satisfies: (… contains 'Главный' …)`
- [x] 3. Минимальный код

  `NavigationHolder.kt` — вместо `canGoBack`:
  ```kotlin
      // Жест Nav3 показывает предыдущую видимую запись. true — «назад» откроет другую, и показывать её нельзя. Хост
      // спрашивает на каждой рекомпозиции: дерево не меняется, отказ не пишется в лог.
      internal fun isBackWithoutPreview(state: NavigationState): Boolean {
          val stateAfterBack = findStateAfterBack(state) ?: return false
          val previewIds = state.getVisibleEntries()
              .dropLast(n = 1)
              .map { entry -> entry.id }
          val idsAfterBack = stateAfterBack.getVisibleEntries()
              .map { entry -> entry.id }
          return idsAfterBack != previewIds
      }
  ```

  `RememberHostSceneState.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.remember
  import androidx.compose.runtime.rememberUpdatedState
  import androidx.navigation3.scene.SceneState
  import androidx.navigation3.scene.SceneStrategy
  import androidx.navigation3.scene.rememberSceneState
  import io.github.nakulov.strata.navigation.Route

  // Декоратор один на хост: Nav3 не пересчитывает сцены по смене декоратора, поэтому оболочки он читает из State при
  // отрисовке.
  @Composable
  internal fun rememberHostSceneState(
      treeEntries: TreeNavEntries,
      sceneStrategies: List<SceneStrategy<Route>>,
      onBackAction: () -> Unit,
  ): SceneState<Route> {
      val shellsState = rememberUpdatedState(treeEntries.shellsByContentKey)
      val sceneDecorator = remember(shellsState) { createContainerSceneDecorator(shellsState) }
      val sceneStrategy = remember(sceneStrategies) { createSceneStrategy(sceneStrategies) }
      return rememberSceneState(
          entries = treeEntries.visibleEntries,
          sceneStrategies = listOf(sceneStrategy),
          sceneDecoratorStrategies = listOf(sceneDecorator),
          onBack = onBackAction,
      )
  }
  ```

  `RememberHostBackState.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.runtime.Composable
  import androidx.navigation3.scene.NavigationBackHandler
  import androidx.navigation3.scene.SceneInfo
  import androidx.navigation3.scene.SceneState
  import androidx.navigation3.scene.rememberNavigationEventState
  import androidx.navigationevent.NavigationEventInfo
  import androidx.navigationevent.compose.NavigationBackHandler
  import androidx.navigationevent.compose.NavigationEventState
  import androidx.navigationevent.compose.rememberNavigationEventState
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.holder.NavigationHolder
  import io.github.nakulov.strata.navigation.tree.NavigationState

  // Подключает «назад» хоста и отдаёт состояние жеста для NavDisplay. Сильнее тот обработчик, который добавлен позже,
  // поэтому порядок важен: обработчик Nav3, за ним — без предпросмотра, а обработчики экранов NavDisplay добавит после.
  @Composable
  internal fun rememberHostBackState(
      holder: NavigationHolder,
      state: NavigationState,
      sceneState: SceneState<Route>,
  ): NavigationEventState<SceneInfo<Route>> {
      val sceneEventState = rememberNavigationEventState(sceneState)
      NavigationBackHandler(
          sceneState,
          sceneEventState,
          onBackCompleted = { holder.back() },
      )
      // Жест Nav3 показал бы предыдущую видимую запись, а «назад» откроет другую.
      NavigationBackHandler(
          state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
          isBackEnabled = holder.isBackWithoutPreview(state),
          onBackCompleted = { holder.back() },
      )
      return sceneEventState
  }
  ```

  `StrataNavHost.kt`:
  - удалить импорты `rememberUpdatedState`, `NavigationEventInfo`, `NavigationBackHandler`, `rememberNavigationEventState`;
  - удалить `visibleEntries`, `shellsState`, `sceneDecorator`, `sceneStrategy` с их комментарием и вызов `NavigationBackHandler` с комментарием;
  - после `transitionSelector`:
    ```kotlin
        val sceneState = rememberHostSceneState(
            treeEntries,
            sceneStrategies,
            onBackAction = { holder.back() },
        )
        val sceneEventState = rememberHostBackState(
            holder,
            state,
            sceneState,
        )
    ```
  - вызов `NavDisplay`:
    ```kotlin
                NavDisplay(
                    sceneState = sceneState,
                    navigationEventState = sceneEventState,
                    modifier = modifier.then(rootModifier),
                    transitionSpec = { createForwardTransform(transitionSelector) },
                    popTransitionSpec = { createBackwardTransform(transitionSelector) },
                    predictivePopTransitionSpec = { swipeEdge ->
                        createPredictiveBackTransform(transitionSelector, swipeEdge)
                    },
                )
    ```

  `NavigationHolderSpecData.kt` — после `makeHolderBackApplied`:
  ```kotlin
  // «Назад» показал другой экран, а не тот, что под верхним.
  internal fun makeHolderOtherApplied(): Reduction {
      val otherEntry = StackEntry(id = HOLDER_MISSING_ID, route = TestRoute.Picker)
      return Reduction.Applied(state = NavigationState(root = listOf(otherEntry)))
  }
  ```
  `NavigationHolderSpec.kt` — вместо `withGivens` «можно ли „назад“»; в двух given «проверка „назад“ …» `holder.canGoBack(` → `holder.isBackWithoutPreview(`:
  ```kotlin
      withGivens(
          nameFn = { case -> "«назад» без предпросмотра: ${case.arg1}" },
          case(arg1 = "откроется предыдущая запись", arg2 = makeHolderBackApplied(), arg3 = false),
          case(arg1 = "откроется другая запись", arg2 = makeHolderOtherApplied(), arg3 = true),
          case(arg1 = "возвращаться некуда", arg2 = makeHolderRejected(), arg3 = false),
      ) { name, reduction, expected ->
          shouldReturnTest(expected, options = TestOptions(name)) {
              every { backReducer.back(makeHolderStartState()) } returns reduction
              holder.isBackWithoutPreview(makeHolderStartState())
          }
      }
  ```
- [x] 4. Запустить `./gradlew :strata-navigation:desktopTest --tests '*StrataNavHostSpec*' --tests '*NavigationHolderSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: случай `ToStart` в `StrataNavHostSpec` зелёный
- [x] Крайние случаи обработаны: `Close` показывает экран под контейнером; контейнер в корне — без предпросмотра; обработчик экрана сильнее; переходы жеста в семплах `tabs`, `wizard`, `list-detail` — их тесты в `build`
- [ ] Вручную на Android до слияния — сценарий в «После завершения»; настройки эмулятора без спроса не менять — ✋ вручную: не автоматизируется, проверяет человек

## PR 10: Документация описывает стеки
**Объём:** 11 файлов с комментариями и KDoc, 2 README; ≈ 13 файлов

### Задача 15: KDoc и комментарии
Тест: не применим — меняются только комментарии; порядок тегов KDoc проверяет detekt.

- [x] 1. Заменить тексты; строка длиннее 120 — перенести слово на следующую

  | Файл | Было | Стало |
  |------|------|-------|
  | `nav/command/TargetStack.kt:20` | `экран откроется на всё окно, поверх вкладок.` | `экран откроется на всё окно, поверх контейнеров.` |
  | `nav/tree/EntryLocation.kt:3-4` | `фоновая вкладка` / `принимает команды` | `экран фонового стека` / `принимает команды` |
  | `nav/host/ContainerPanel.kt:8` | `пока экран вкладки сменяется с анимацией` | `пока экран внутри контейнера сменяется с анимацией` |
  | `nav/host/ContainerPanel.kt:11` | `Панель вкладок или общий заголовок` | `Панель вкладок, список разделов или общий заголовок` |
  | `nav/host/ContainerShellScene.kt:10-11` | `активная вкладка в них всегда из текущего дерева`; `после смены вкладки` | `активный стек в них всегда из текущего дерева`; `после смены стека` |
  | `nav/host/CreateContainerSceneDecorator.kt:7` | `Сцену записи вкладки оборачивает` | `Сцену записи внутри контейнера оборачивает` |
  | `nav/host/RememberTreeNavEntries.kt:16` | `фоновая вкладка живёт, пока она в дереве` | `фоновый стек живёт, пока он в дереве` |
  | `nav/host/saving/RememberContainerStates.kt:12` | `фоновая вкладка сохраняется вместе со своими` | `фоновый стек сохраняется вместе со своими` |
  | `nav/host/transition/TransitionSelector.kt:13` | `без контейнеров и вкладок. Своего перехода нет или только сменилась вкладка` | `без контейнеров. Своего перехода нет или только сменился стек` |
  | `nav/screen/LocalContainerScope.kt:9` | `меняется с активной вкладкой` | `меняется с активным стеком` |
  | `nav/screen/StrataTransitions.kt:23` | `Смена вкладки экран не открывает` | `Смена стека контейнера экран не открывает` |

  `screen/host/StrataScreen.kt:19` не меняется: «контейнер с вкладками или шагами» — примеры экранов.
- [x] 2. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 3. Коммит

### Задача 16: README `strata-navigation`
Тест: не применим — документ.

- [x] 1. Раздел «Контейнер» (строки 47–108, вместе с заголовком) — заменить до абзаца «Шаг мастера получает хранилище ViewModel…»:

  ````markdown
  ### Контейнер

  Контейнер — экран, внутри которого один или несколько стеков, и общий UI вокруг них — оболочка. Как показать стеки —
  вкладками, списком разделов или шагами, — решает оболочка. Форм регистрации две:

  ```kotlin
  container<AppRoute.Tabs>(
      stacksFunction = { _ -> listOf(AppRoute.List, AppRoute.Settings) },
  ) { _, scope ->
      val tabsScreen = remember { TabsScreen() }
      tabsScreen.Content(scope)
  }
  container<AppRoute.EditFlow, EditResult>(
      startRouteFunction = { route -> AppRoute.EditStep(id = route.itemId) },
  ) { _, scope -> scope.Content() }
  ```

  - `stacksFunction` — несколько стеков: маршруты первых экранов, первый стек — стартовый.
  - `startRouteFunction` — один стек: маршрут первого экрана. Так описывают мастер.

  Обе функции получают маршрут контейнера, поэтому первый экран может взять его поля. Имя параметра пишется всегда: без
  него компилятор не различит формы. Контейнер с результатом для `Pop(result = …)`, снимающего контейнер, — маршрут
  `ResultRoute<O>` и `container<R, O>`.

  Оболочку хост рисует вокруг экрана активного стека: `scope.stacks` — стеки, `scope.activeStack` — показанный,
  `scope.Content()` — его экран; всё — из дерева навигации. `scope.Content()` рисует только активный стек: два стека
  рядом контейнер не показывает. Стек называют маршрутом, с которым он создан, даже когда его первый экран заменён.
  Экран анимируется переходом, а панель, помеченная `Modifier.containerPanel(scope)`, стоит на месте. Диалог из стека —
  поверх, без оболочки; вложенный контейнер — оболочка в оболочке.

  Оболочка — экран контейнера `StrataContainerScreen` из `strata-screen`, `scope` приходит в его View. Вёрстка вкладок:

  ```kotlin
  Column {
      Box(modifier = Modifier.weight(1f)) {
          scope.Content()
      }
      Row(modifier = Modifier.containerPanel(scope)) {
          scope.stacks.forEach { stack ->
              TabButton(
                  isSelected = stack == scope.activeStack,
                  onClickAction = { actions.selectTab(stack) },
              )
          }
      }
  }
  ```

  Тап по вкладке — действие → News → Router контейнера → `NavigationCommand.SelectStack(stack)`. Navigator
  записи-контейнера выбирает стек, повторный выбор активного закрывает в нём всё до первого экрана. Экран целиком —
  раздел «Контейнер с вкладками» в README `strata-screen`.

  «Назад» закрывает верхний экран стека. Куда он ведёт с первого экрана не первого стека, задаёт `stackBack` при
  регистрации. Пример — «Настройки» со стеками «Профиль» и «Уведомления», открытые с «Главной»; показаны «Уведомления»:

  | `stackBack`                        | «Назад» откроет | Подходит        |
  |------------------------------------|-----------------|-----------------|
  | `StackBack.ToStart` (по умолчанию) | «Профиль»       | вкладкам        |
  | `StackBack.Close`                  | «Главную»       | списку разделов |

  С «Профиля», первого стека, «назад» закрывает «Настройки» в обоих случаях. Под контейнером ничего нет — «назад»
  получает приложение. У вложенных контейнеров каждый решает по своему `stackBack`.

  `scope.shownRoutes` — маршруты стека контейнера, видимые внутри оболочки: один экран или несколько рядом, если так
  решила `SceneStrategy`. Вложенный контейнер — своим маршрутом, диалог не входит. Ширину окна навигация не знает —
  панель прячет проект. Панель — только пока виден первый экран стека, один или рядом с деталью:

  ```kotlin
  if (scope.activeStack in scope.shownRoutes) {
      BottomBar(modifier = Modifier.containerPanel(scope))
  }
  ```

  На узком окне панель уезжает вместе со списком и возвращается с ним. Первый экран стека заменён (`Replace`,
  `NewStack`) — проверяется конкретный маршрут: `AppRoute.List in scope.shownRoutes`.

  Стеки и активный стек идут во View оболочки из `scope`, мимо `ViewState`, — осознанное исключение: источник правды —
  дерево, подсветка не отстаёт от экрана.

  `rememberSaveable` и `SavedStateHandle` в оболочке работают как на обычном экране: переживают смену стека, поворот и
  убийство процесса, пока контейнер есть в дереве. Во время перехода оболочка рисуется в двух сценах сразу, и у каждой
  своя копия `rememberSaveable`: новая начинает со значений прежней, а изменения в уходящей после этого теряются.
  ````
- [x] 2. Остальные строки

  | Строка | Было | Стало |
  |--------|------|-------|
  | 150 | `Смена вкладки экран не открывает — работает переход хоста.` | `Смена стека экран не открывает — работает переход хоста.` |
  | 168–170 | абзац «Хост держит ViewModel…» | текст под таблицей |
  | 188 | строка `SelectTab(tab)` — «вкладка контейнера» | строка `SelectStack(stack)` — «показать стек контейнера; уже показан — закрыть в нём всё до первого экрана» |
  | 191 | `Выбор вкладки и шаг в ней —` | `Выбор стека и экран в нём —` |
  | 192 | `Sequence(SelectTab(tab), OnChild(Push(route)))`; «ошибка, как у `SelectTab`» | `Sequence(SelectStack(stack), OnChild(Push(route)))`; «ошибка, как у `SelectStack`» |
  | «Список под экраном другого стека» | `(экран корня над вкладками)` | `(экран корня над контейнером)` |
  | «Экран на всё окно» | `Экран на всё окно поверх вкладок —`; `список во вкладке;` | `Экран на всё окно поверх контейнера —`; `список внутри контейнера;` |
  | «Маршруты во View» | `вкладки и активную вкладку ей даёт` | `стеки и активный стек ей даёт` |

  Таблицу команд выровнять по самой широкой ячейке. Абзац вместо строк 168–170:

  ```markdown
  Хост держит ViewModel и `rememberSaveable` каждой записи дерева, пока она в дереве: фоновый стек контейнера
  возвращается в прежнем состоянии. «Назад» идёт по дереву: снимает верхнюю запись активного пути, с первого экрана не
  первого стека — по `stackBack` контейнера; на корне — уходит платформе. Жест показывает экран, который откроется, а
  возврат на первый стек идёт без предпросмотра.
  ```
- [x] 3. Коммит

### Задача 17: README `strata-screen`
Тест: не применим — документ.

- [x] 1. Правки «Контейнера с вкладками» и видимости

  | Строка | Было | Стало |
  |--------|------|-------|
  | 52–53 | `смена вкладки` / `и переходы внутри вкладки` | `смена стека` / `и переходы внутри стека` |
  | 177 | `вкладки, активную вкладку и место вложенного экрана.` | `стеки, активный стек и место вложенного экрана. Каждая вкладка — стек контейнера.` |
  | 187–188 | `tabs = scope.tabs,` / `activeTab = scope.activeTab,` | `tabs = scope.stacks,` / `activeTab = scope.activeStack,` |
  | 204 | `NavigationCommand.SelectTab(tab = news.tab)` | `NavigationCommand.SelectStack(stack = news.tab)` |
  | 224 | `tabsFunction = ` | `stacksFunction = ` |
  | 230 | последнее слово `SelectTab` (News `HomeNavigation.SelectTab` не меняется) | `SelectStack` |
- [x] 2. Новый раздел — после списка «Контейнера с вкладками», перед «Контейнер с общей фичей»:

  ````markdown
  ### Контейнер со списком разделов

  Список разделов слева, справа — экран раздела. Экран контейнера тот же, что у вкладок; отличаются вёрстка и «назад».
  Разделы равны, поэтому «назад» с любого из них закрывает весь контейнер, а не возвращает к первому разделу:

  ```kotlin
  container<AppRoute.Settings>(
      stacksFunction = { _ -> listOf(AppRoute.Profile, AppRoute.Notifications) },
      stackBack = StackBack.Close,
  ) { _, scope ->
      val settingsScreen = remember { SettingsScreen() }
      settingsScreen.Content(scope)
  }
  ```

  Вёрстка во View:

  ```kotlin
  Row {
      SectionList(
          sections = scope.stacks,
          activeSection = scope.activeStack,
          sectionConsumer = { section -> actions.selectSection(section) },
          modifier = Modifier.containerPanel(scope),
      )
      Box(modifier = Modifier.weight(1f)) { scope.Content() }
  }
  ```
  ````
- [x] 3. Коммит

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `git grep -nE 'tabsFunction|scope\.tabs|scope\.activeTab|NavigationCommand\.SelectTab|TabStack' -- ':!plans'` ничего не находит
- [x] Крайние случаи обработаны: `git grep -niE 'вклад' -- 'strata-*/src/commonMain/*' 'strata-navigation/README.md' 'strata-screen/README.md'` — остались только места, где экран рисует вкладки
- [ ] Критерии цели из «Обзора» — по пунктам; жест на Android — ✋ вручную: не автоматизируется, проверяет человек
- [x] Документация: README обоих модулей — задачи 16 и 17

## Открыто
- Нет.

## После завершения
- Ручная проверка на Android, до слияния PR 9, приложение `sample:app-android`, жест «назад» от края экрана с удержанием:
  1. «Пример: вкладки», выбрана не первая вкладка — экран под примером не показывается, открывается первая вкладка.
  2. Обычный экран поверх другого — предпросмотр прежний, открывается показанный экран.
  3. Мастер, первый шаг — мастер уходит вниз целиком; второй шаг — виден первый.
- Nakulov/engineering-standards#461 — правка STRATA-SCREEN-7 после слияния long-ветки.
