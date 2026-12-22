# Маршруты и сохранённое состояние сэмплов проверяются образцом JSON

**Цель:** у каждого `@Serializable` маршрута и `*Saved` в `sample/*/src/commonMain` есть образец JSON с проверкой чтения и записи, у фичи `palette` — своя спека.
**Архитектура:** маршрут — спека `<Имя>RouteSpec` рядом с маршрутом, фабрика `Json` на маршрут в `<Имя>RouteSpecData.kt` (как `HomeRouteSpecData.kt:13`), полиморфный образец с полем `type`; `*Saved` — блок `withJson` в существующей `<Фича>SaverSpec` (как `ConfirmSaverSpec.kt:30`). Код `commonMain` не меняется.
**Стек:** Kotlin Multiplatform (desktop), Kotest `BehaviorSpec`, KotestKit `withJson` (`kotestkit-serialization`), kotlinx.serialization, mockk.

---

## Ограничения
- Не трогать: `sample/*/src/commonMain` — задача только про тесты, образцы и тестовые зависимости.
- Порог покрытия (`coverageMinBound`) не снижается — KT-TEST-7.
- Не входит: сохранение цвета палитры — не сохраняется намеренно (`PaletteState.kt`); тесты мастера на убийство процесса — #231.
- Не входит: автоматическая проверка полноты образцов — остаётся в Backlog (груминг #236).
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: образцы JSON для 9 маршрутов без проверки (`counter` 2, `palette` 1, `sheet` 2, `wizard` 4), перевод 3 маршрутов `windows` со сверки строки имени на образец, перевод 3 маршрутов `tabs` на фабрику на маршрут, образцы для 8 `*Saved`, `PaletteFeatureSpec`.
- Какую проблему решает: смена `@SerialName` маршрута или поля `*Saved` сбрасывает сохранённое у пользователя, а сборка остаётся зелёной; маршруты проверяются двумя способами; фича `palette` проверена только UI-тестами.
- Как встраивается: новые спеки и образцы в `desktopTest` модулей сэмплов; в `counter`, `sheet`, `palette` — тестовые зависимости.
- Критерии цели:
  - `./gradlew :sample:counter:check :sample:palette:check :sample:sheet:check :sample:wizard:check :sample:windows:check :sample:tabs:check :sample:list-detail:check :sample:session:check` — `BUILD SUCCESSFUL`;
  - у каждого `@Serializable` маршрута и `*Saved` в `sample/*/src/commonMain` есть образец JSON — сверка по списку `grep` (вручную);
  - ни одна спека сэмплов не сверяет `descriptor.serialName` строкой;
  - фича `palette` проверена `PaletteFeatureSpec`: выбор, сброс, открытие выбора с текущим цветом и без него.

## Контекст
- Задействованные файлы:
  - `sample/home/src/desktopTest/kotlin/io/github/nakulov/strata/sample/home/main/router/HomeRouteSpec.kt`, `HomeRouteSpecData.kt` — образец спеки маршрута и фабрики `Json` на маршрут;
  - `sample/list-detail/src/desktopTest/kotlin/io/github/nakulov/strata/sample/list/detail/filter/router/ItemFilterRouteSpecData.kt` — тот же образец для `internal` `ResultRoute`;
  - `sample/payment/src/desktopTest/kotlin/io/github/nakulov/strata/sample/payment/confirm/feature/confirm/saving/ConfirmSaverSpec.kt:30` — образец блока `withJson` для `*Saved`;
  - `sample/sheet/src/desktopTest/kotlin/io/github/nakulov/strata/sample/sheet/home/feature/home/SheetHomeFeatureSpec.kt` — образец спеки фичи (`feature.test`, `newsConsumer`);
  - `sample/windows/src/desktopTest/.../main/router/WindowsRouteSpec.kt`, `.../dialog/router/DialogRouteSpec.kt`, `.../page/router/PageRouteSpec.kt` — сверка `descriptor.serialName` строкой;
  - `sample/tabs/src/desktopTest/kotlin/io/github/nakulov/strata/sample/tabs/TabsScreensSpecData.kt:26-45` — общая `makeRoutesJson()`, три константы образцов, `makeDeeperPageRoute()`; других пользователей нет (`grep -rn makeRoutesJson sample`).
- Паттерны:
  - спека маршрута: `withJson(json = make<Имя>RouteJson()) { shouldDecodeTest<Route>(…); shouldEncodeTest<Route>(…) }`, комментарий-причина над блоком;
  - фабрика: `Json(DefaultTestJson) { serializersModule = SerializersModule { polymorphic(Route::class) { subclass(<Имя>::class) } } }`;
  - образец маршрута-объекта — `{ "type": "<SerialName>" }`, ресурс — `<папка модуля>/<имя>_route.json` в `src/desktopTest/resources`.
- Зависимости: `libs.kotestkit.serialization` и `libs.kotlinx.serialization.json` в `desktopTest` — как в `sample/windows/build.gradle.kts:20-22`; в `counter`, `sheet`, `palette` их нет. `projects.strataCoreTest` (`feature.test`) в `palette` нет.
- Команда одной спеки: задача теста KMP-модуля — `desktopTest`, а не `test` из README кодстайла: `./gradlew :sample:<модуль>:desktopTest --tests '*<Имя>Spec*'`.

## Структура файлов
Корень тестов модуля `M` — `sample/M/src/desktopTest/kotlin/io/github/nakulov/strata/sample/…`, ресурсы — `sample/M/src/desktopTest/resources/…`. Пути ниже — полные.

**counter**
- Изменить: `sample/counter/build.gradle.kts` — `kotestkit-serialization`, `kotlinx-serialization-json` в `desktopTest`
- Создать: `sample/counter/src/desktopTest/kotlin/io/github/nakulov/strata/sample/counter/main/router/CounterRouteSpec.kt` — чтение и запись образца `CounterRoute`
- Создать: `sample/counter/src/desktopTest/kotlin/io/github/nakulov/strata/sample/counter/main/router/CounterRouteSpecData.kt` — ресурс, `makeCounterRouteJson(): Json`
- Создать: `sample/counter/src/desktopTest/resources/counter/counter_route.json` — образец
- Создать: `sample/counter/src/desktopTest/kotlin/io/github/nakulov/strata/sample/counter/picker/router/CounterPickerRouteSpec.kt` — образец `CounterPickerRoute`
- Создать: `sample/counter/src/desktopTest/kotlin/io/github/nakulov/strata/sample/counter/picker/router/CounterPickerRouteSpecData.kt` — ресурс, `makeCounterPickerRouteJson(): Json`
- Создать: `sample/counter/src/desktopTest/resources/counter/counter_picker_route.json` — образец
- Изменить: `sample/counter/src/desktopTest/kotlin/io/github/nakulov/strata/sample/counter/main/feature/counter/saving/CounterSaverSpec.kt` — блок `withJson` для `CounterSaved`
- Создать: `sample/counter/src/desktopTest/kotlin/io/github/nakulov/strata/sample/counter/main/feature/counter/saving/CounterSaverSpecData.kt` — `COUNTER_SAVED_RESOURCE`
- Создать: `sample/counter/src/desktopTest/resources/counter/counter_saved.json` — образец

**sheet**
- Изменить: `sample/sheet/build.gradle.kts` — `kotestkit-serialization`, `kotlinx-serialization-json` в `desktopTest`
- Создать: `sample/sheet/src/desktopTest/kotlin/io/github/nakulov/strata/sample/sheet/home/router/SheetHomeRouteSpec.kt`, `SheetHomeRouteSpecData.kt` — образец `SheetHomeRoute`, `makeSheetHomeRouteJson(): Json`
- Создать: `sample/sheet/src/desktopTest/resources/sheet/sheet_home_route.json`
- Создать: `sample/sheet/src/desktopTest/kotlin/io/github/nakulov/strata/sample/sheet/counter/router/SheetRouteSpec.kt`, `SheetRouteSpecData.kt` — образец `SheetRoute`, `makeSheetRouteJson(): Json`
- Создать: `sample/sheet/src/desktopTest/resources/sheet/sheet_route.json`
- Изменить: `sample/sheet/src/desktopTest/kotlin/io/github/nakulov/strata/sample/sheet/home/feature/home/saving/SheetHomeSaverSpec.kt` — блок `withJson` для `SheetHomeSaved`
- Создать: `sample/sheet/src/desktopTest/kotlin/io/github/nakulov/strata/sample/sheet/home/feature/home/saving/SheetHomeSaverSpecData.kt` — `SHEET_HOME_SAVED_RESOURCE`
- Создать: `sample/sheet/src/desktopTest/resources/sheet/sheet_home_saved.json`

**palette**
- Изменить: `sample/palette/build.gradle.kts` — `kotestkit-serialization`, `kotlinx-serialization-json`, `strataCoreTest` в `desktopTest`
- Создать: `sample/palette/src/desktopTest/kotlin/io/github/nakulov/strata/sample/palette/main/router/PaletteRouteSpec.kt`, `PaletteRouteSpecData.kt` — образец `PaletteRoute`, `makePaletteRouteJson(): Json`
- Создать: `sample/palette/src/desktopTest/resources/palette/palette_route.json`
- Создать: `sample/palette/src/desktopTest/kotlin/io/github/nakulov/strata/sample/palette/main/feature/palette/PaletteFeatureSpec.kt` — выбор, сброс, открытие выбора
- Создать: `sample/palette/src/desktopTest/kotlin/io/github/nakulov/strata/sample/palette/main/feature/palette/PaletteFeatureSpecData.kt` — `GREEN_COLOR`

**wizard**
- Создать: `sample/wizard/src/desktopTest/kotlin/io/github/nakulov/strata/sample/wizard/shell/router/WizardRouteSpec.kt`, `WizardRouteSpecData.kt` — образец `WizardRoute`, `makeWizardRouteJson(): Json`
- Создать: `sample/wizard/src/desktopTest/resources/wizard/wizard_route.json`
- Создать: `sample/wizard/src/desktopTest/kotlin/io/github/nakulov/strata/sample/wizard/step/router/WizardStepRouteSpec.kt`, `WizardStepRouteSpecData.kt` — три шага, `makeWizardStepRouteJson(): Json` с тремя `subclass`
- Создать: `sample/wizard/src/desktopTest/resources/wizard/first_step_route.json`, `second_step_route.json`, `third_step_route.json`

**windows**
- Изменить: `sample/windows/src/desktopTest/kotlin/io/github/nakulov/strata/sample/windows/main/router/WindowsRouteSpec.kt` — сверка строки → образец
- Создать: `sample/windows/src/desktopTest/kotlin/io/github/nakulov/strata/sample/windows/main/router/WindowsRouteSpecData.kt` — `makeWindowsRouteJson(): Json`
- Создать: `sample/windows/src/desktopTest/resources/windows/windows_route.json`
- Изменить: `sample/windows/src/desktopTest/kotlin/io/github/nakulov/strata/sample/windows/dialog/router/DialogRouteSpec.kt` — сверка строки → образец
- Создать: `sample/windows/src/desktopTest/kotlin/io/github/nakulov/strata/sample/windows/dialog/router/DialogRouteSpecData.kt` — `makeDialogRouteJson(): Json`
- Создать: `sample/windows/src/desktopTest/resources/windows/dialog_route.json`
- Изменить: `sample/windows/src/desktopTest/kotlin/io/github/nakulov/strata/sample/windows/page/router/PageRouteSpec.kt` — сверка строки убрана, образец полиморфный
- Изменить: `sample/windows/src/desktopTest/kotlin/io/github/nakulov/strata/sample/windows/page/router/PageRouteSpecData.kt:3` — `makePageRouteJson(): Json`
- Изменить: `sample/windows/src/desktopTest/resources/windows/page_route.json` — поле `type`
- Изменить: `sample/windows/src/desktopTest/kotlin/io/github/nakulov/strata/sample/windows/main/feature/windows/saving/WindowsSaverSpec.kt` — блок `withJson` для `WindowsSaved`
- Создать: `sample/windows/src/desktopTest/kotlin/io/github/nakulov/strata/sample/windows/main/feature/windows/saving/WindowsSaverSpecData.kt` — `WINDOWS_SAVED_RESOURCE`
- Создать: `sample/windows/src/desktopTest/resources/windows/windows_saved.json`

**session**
- Изменить: `sample/session/src/desktopTest/kotlin/io/github/nakulov/strata/sample/session/main/feature/session/saving/SessionSaverSpec.kt` — блок `withJson` для `SessionSaved`
- Изменить: `sample/session/src/desktopTest/kotlin/io/github/nakulov/strata/sample/session/main/feature/session/saving/SessionSaverSpecData.kt:4` — `SESSION_SAVED_RESOURCE`
- Создать: `sample/session/src/desktopTest/resources/session/session_saved.json`
- Изменить: `sample/session/src/desktopTest/kotlin/io/github/nakulov/strata/sample/session/login/feature/login/saving/LoginSaverSpec.kt` — блок `withJson` для `LoginSaved`
- Создать: `sample/session/src/desktopTest/kotlin/io/github/nakulov/strata/sample/session/login/feature/login/saving/LoginSaverSpecData.kt` — `LOGIN_SAVED_RESOURCE`
- Создать: `sample/session/src/desktopTest/resources/session/login_saved.json`

**tabs**
- Изменить: `sample/tabs/src/desktopTest/kotlin/io/github/nakulov/strata/sample/tabs/shell/router/TabsRouteSpec.kt` — фабрика на маршрут
- Создать: `sample/tabs/src/desktopTest/kotlin/io/github/nakulov/strata/sample/tabs/shell/router/TabsRouteSpecData.kt` — ресурс, `makeTabsRouteJson(): Json`
- Изменить: `sample/tabs/src/desktopTest/kotlin/io/github/nakulov/strata/sample/tabs/note/router/NoteRouteSpec.kt` — фабрика на маршрут
- Создать: `sample/tabs/src/desktopTest/kotlin/io/github/nakulov/strata/sample/tabs/note/router/NoteRouteSpecData.kt` — ресурс, `makeNoteRouteJson(): Json`
- Изменить: `sample/tabs/src/desktopTest/kotlin/io/github/nakulov/strata/sample/tabs/page/router/PageRouteSpec.kt` — фабрика на маршрут
- Создать: `sample/tabs/src/desktopTest/kotlin/io/github/nakulov/strata/sample/tabs/page/router/PageRouteSpecData.kt` — ресурс, `makeDeeperPageRoute(): PageRoute`, `makePageRouteJson(): Json`
- Изменить: `sample/tabs/src/desktopTest/kotlin/io/github/nakulov/strata/sample/tabs/TabsScreensSpecData.kt:26-45` — убрать `makeRoutesJson()`, три константы образцов, `makeDeeperPageRoute()`
- Изменить: `sample/tabs/src/desktopTest/kotlin/io/github/nakulov/strata/sample/tabs/page/feature/page/saving/PageSaverSpec.kt` — блок `withJson` для `PageSaved`
- Изменить: `sample/tabs/src/desktopTest/kotlin/io/github/nakulov/strata/sample/tabs/page/feature/page/saving/PageSaverSpecData.kt:3` — `PAGE_SAVED_RESOURCE`
- Создать: `sample/tabs/src/desktopTest/resources/tabs/page_saved.json`

**list-detail**
- Изменить: `sample/list-detail/src/desktopTest/kotlin/io/github/nakulov/strata/sample/list/detail/detail/feature/detail/saving/ItemDetailSaverSpec.kt` — блок `withJson` для `ItemDetailSaved`
- Создать: `sample/list-detail/src/desktopTest/kotlin/io/github/nakulov/strata/sample/list/detail/detail/feature/detail/saving/ItemDetailSaverSpecData.kt` — `ITEM_DETAIL_SAVED_RESOURCE`
- Создать: `sample/list-detail/src/desktopTest/resources/list_detail/item_detail_saved.json`
- Изменить: `sample/list-detail/src/desktopTest/kotlin/io/github/nakulov/strata/sample/list/detail/list/feature/list/saving/ItemListSaverSpec.kt` — блок `withJson` для `ItemListSaved`
- Создать: `sample/list-detail/src/desktopTest/kotlin/io/github/nakulov/strata/sample/list/detail/list/feature/list/saving/ItemListSaverSpecData.kt` — `ITEM_LIST_SAVED_RESOURCE`
- Создать: `sample/list-detail/src/desktopTest/resources/list_detail/item_list_saved.json`

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подход и архитектура: из груминга (#236, журнал `groom-236.md`) — образец JSON для каждого маршрута и `*Saved`, один способ во всех сэмплах.
- Решения:
  - фабрика `Json` на маршрут, в `<Имя>RouteSpecData.kt` рядом со спекой — так 10 из 13 спек, спека маршрута не зависит от корня модуля (груминг 2/4);
  - образец `*Saved` — блок `withJson` в существующей `<Фича>SaverSpec` — как `WizardSaverSpec`, `ConfirmSaverSpec` (груминг 1/4);
  - путь образца `*Saved` — константа `<ИМЯ>_SAVED_RESOURCE` в `<Фича>SaverSpecData.kt`: образец `ConfirmSaverSpec.kt:31-32` нарушает KT-CLASS-3 (литерал дважды), пишем по банку; готовые `ConfirmSaverSpec`, `WizardSaverSpec` не трогаем (при плане, 2026-12-22, объём ≈ 60 → ≈ 68);
  - шаги мастера — одна `WizardStepRouteSpec` с тремя парами чтение/запись: спека повторяет файл кода `WizardStepRoute.kt` (груминг 3/4); `withGivens` не применим: `withJson` работает только в корне спеки — перегрузки для `ContainerScope` и `TestScope` помечены `@Deprecated(level = ERROR)` «withJson работает только в корне спеки» (`kotestkit-serialization-2.3.1-sources.jar`, `WithJson.kt`), а тело `withGivens` — контейнер;
  - `windows` `PageRoute` тоже переходит на полиморфный образец: его образец без `type` имя не проверял, а строковая сверка — второй способ (при плане, 2026-12-22);
  - `makeDeeperPageRoute()` уходит из `TabsScreensSpecData.kt` в `tabs/page/router/PageRouteSpecData.kt` со своей константой заголовка: её зовёт только `PageRouteSpec`, а спека маршрута не зависит от корня модуля (при плане, 2026-12-22);
  - блоки PR — по цели: новые образцы маршрутов (PR 1 — counter, sheet; PR 2 — palette, wizard со спекой фичи палитры), один способ для готовых проверок маршрутов (PR 3 — windows, tabs), образцы `*Saved` (PR 4); целиком в лимит 20 файлов тема не влезает (ревью плана, М1);
  - `PaletteFeatureSpecData.kt` — свой `GREEN_COLOR`, не `PALETTE_GREEN` из `PaletteRouterSpecData.kt:8`: спека фичи не зависит от данных спеки Router (ревью плана, М2).
- Как вписывается в систему: только `desktopTest` и тестовые зависимости; код сэмплов не меняется.
- Обратная совместимость: не нужна — меняются только тесты.
- Запасной: фабрика `Json` на модуль (как было в `tabs`) — переходим, если полиморфный `Json` с одним `subclass` не разбирает `internal` `ResultRoute` (`CounterPickerRoute`, `SheetRoute`); образец `ItemFilterRouteSpecData.kt` показывает, что разбирает.
- Отклонено:
  - сверка имени строкой для маршрутов без параметров — остаются два способа, для ровности пришлось бы менять 8 готовых образцов;
  - фабрика `Json` на модуль — оставляет два способа;
  - три спеки на шаги мастера — нет файлов кода с такими именами, 6 файлов вместо 2;
  - `*Saved` отдельной задачей — риск тот же, что у маршрутов;
  - автоматическая проверка полноты образцов — новый тулинг, отдельный груминг.

## Технические детали
- Образец маршрута-объекта: `{ "type": "<SerialName>" }`; маршрута с полями — `type` плюс поля (`windows/page_route.json`: `"type": "windows_page", "number": 2`).
- Образец `*Saved` — поля по `@SerialName`, без `type`: `*Saved` пишется своим сериализатором, не полиморфно.
- Значения образцов `*Saved` — не по умолчанию, чтобы потеря поля при разборе была видна (KT-KIT-12, граница проверки).
- JSON — отступ 2 пробела, перевод строки в конце файла.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: образцы JSON в сэмплах counter, sheet
  - [x] Задача 1: маршруты counter проверяются образцом
  - [x] Задача 2: `CounterSaved` проверяется образцом
  - [x] Задача 3: маршруты sheet проверяются образцом
  - [x] Задача 4: `SheetHomeSaved` проверяется образцом
  - [x] Приёмка
- PR 2: образцы JSON в сэмплах palette, wizard; спека фичи палитры
  - [x] Задача 5: `PaletteRoute` проверяется образцом
  - [x] Задача 6: `PaletteFeatureSpec`
  - [x] Задача 7: `WizardRoute` проверяется образцом
  - [x] Задача 8: шаги мастера проверяются образцом
  - [x] Приёмка
- PR 3: маршруты windows, tabs проверяются одним способом — образцом с фабрикой на маршрут
  - [x] Задача 9: `WindowsRoute` — образец вместо строки
  - [x] Задача 10: `DialogRoute` — образец вместо строки
  - [x] Задача 11: `PageRoute` (windows) — полиморфный образец вместо строки
  - [x] Задача 12: `TabsRoute` — фабрика на маршрут
  - [x] Задача 13: `NoteRoute` — фабрика на маршрут
  - [x] Задача 14: `PageRoute` (tabs) — фабрика на маршрут, общая фабрика убрана
  - [x] Приёмка
- PR 4: образцы `*Saved` в windows, session, tabs, list-detail
  - [x] Задача 15: `WindowsSaved` проверяется образцом
  - [x] Задача 16: `SessionSaved` проверяется образцом
  - [x] Задача 17: `LoginSaved` проверяется образцом
  - [x] Задача 18: `PageSaved` проверяется образцом
  - [ ] Задача 19: `ItemDetailSaved` проверяется образцом
  - [ ] Задача 20: `ItemListSaved` проверяется образцом
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- Сверка полноты образцов по списку `grep` — раздел «После завершения».

## PR 1: образцы JSON в сэмплах counter, sheet
**Объём:** `sample/counter` — 2 маршрута, `CounterSaved`, сборка; `sample/sheet` — 2 маршрута, `SheetHomeSaved`, сборка; ≈ 20 файлов

### Задача 1: маршруты counter проверяются образцом
- Изменить: `sample/counter/build.gradle.kts` — тестовые зависимости
- Создать: `sample/counter/src/desktopTest/kotlin/io/github/nakulov/strata/sample/counter/main/router/CounterRouteSpec.kt`, `CounterRouteSpecData.kt`
- Создать: `sample/counter/src/desktopTest/resources/counter/counter_route.json`
- Создать: `sample/counter/src/desktopTest/kotlin/io/github/nakulov/strata/sample/counter/picker/router/CounterPickerRouteSpec.kt`, `CounterPickerRouteSpecData.kt`
- Создать: `sample/counter/src/desktopTest/resources/counter/counter_picker_route.json`

- [x] 1. Тест: спеки и данные двух маршрутов; зависимости `desktopTest`.
  `sample/counter/build.gradle.kts` — в блоке `getByName(/* name = */ "desktopTest").dependencies`:
  ```kotlin
          getByName(/* name = */ "desktopTest").dependencies {
              implementation(projects.strataCoreTest)
              implementation(projects.strataScreenTest)
              implementation(projects.strataNavigationTest)
              implementation(libs.kotestkit.serialization)
              implementation(libs.kotlinx.coroutines.test)
              implementation(libs.kotlinx.serialization.json)
              implementation(libs.compose.ui.test)
              implementation(compose.desktop.currentOs)
          }
  ```
  `CounterRouteSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.counter.main.router

  import io.github.nakulov.kotestkit.serialization.withJson
  import io.github.nakulov.strata.navigation.Route
  import io.kotest.core.spec.style.BehaviorSpec

  class CounterRouteSpec : BehaviorSpec({
      // Маршрут лежит в сохранённом дереве: смена имени сбросила бы стек пользователя.
      withJson(json = makeCounterRouteJson()) {
          shouldDecodeTest<Route>(resource = COUNTER_ROUTE_RESOURCE, expected = CounterRoute)
          shouldEncodeTest<Route>(value = CounterRoute, resource = COUNTER_ROUTE_RESOURCE)
      }
  })
  ```
  `CounterRouteSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.counter.main.router

  import io.github.nakulov.kotestkit.serialization.DefaultTestJson
  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.json.Json
  import kotlinx.serialization.modules.SerializersModule
  import kotlinx.serialization.modules.polymorphic
  import kotlinx.serialization.modules.subclass

  const val COUNTER_ROUTE_RESOURCE = "counter/counter_route.json"

  // Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type.
  fun makeCounterRouteJson(): Json {
      return Json(DefaultTestJson) {
          serializersModule = SerializersModule {
              polymorphic(Route::class) {
                  subclass(CounterRoute::class)
              }
          }
      }
  }
  ```
  `CounterPickerRouteSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.counter.picker.router

  import io.github.nakulov.kotestkit.serialization.withJson
  import io.github.nakulov.strata.navigation.Route
  import io.kotest.core.spec.style.BehaviorSpec

  class CounterPickerRouteSpec : BehaviorSpec({
      // Маршрут лежит в сохранённом дереве: смена имени сбросила бы стек пользователя.
      withJson(json = makeCounterPickerRouteJson()) {
          shouldDecodeTest<Route>(resource = COUNTER_PICKER_ROUTE_RESOURCE, expected = CounterPickerRoute)
          shouldEncodeTest<Route>(value = CounterPickerRoute, resource = COUNTER_PICKER_ROUTE_RESOURCE)
      }
  })
  ```
  `CounterPickerRouteSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.counter.picker.router

  import io.github.nakulov.kotestkit.serialization.DefaultTestJson
  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.json.Json
  import kotlinx.serialization.modules.SerializersModule
  import kotlinx.serialization.modules.polymorphic
  import kotlinx.serialization.modules.subclass

  const val COUNTER_PICKER_ROUTE_RESOURCE = "counter/counter_picker_route.json"

  // Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type.
  fun makeCounterPickerRouteJson(): Json {
      return Json(DefaultTestJson) {
          serializersModule = SerializersModule {
              polymorphic(Route::class) {
                  subclass(CounterPickerRoute::class)
              }
          }
      }
  }
  ```
- [x] 2. Минимальный код: образцы.
  `counter/counter_route.json`:
  ```json
  {
    "type": "counter"
  }
  ```
  `counter/counter_picker_route.json`:
  ```json
  {
    "type": "counter_picker"
  }
  ```
- [x] 3. Запустить `./gradlew :sample:counter:desktopTest --tests '*CounterRouteSpec*' --tests '*CounterPickerRouteSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:counter:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — спеки, данные, образцы, сборка вместе

### Задача 2: `CounterSaved` проверяется образцом
- Изменить: `sample/counter/src/desktopTest/kotlin/io/github/nakulov/strata/sample/counter/main/feature/counter/saving/CounterSaverSpec.kt`
- Создать: `sample/counter/src/desktopTest/kotlin/io/github/nakulov/strata/sample/counter/main/feature/counter/saving/CounterSaverSpecData.kt` — путь образца
- Создать: `sample/counter/src/desktopTest/resources/counter/counter_saved.json`

- [x] 1. Тест: блок `withJson` в конец спеки, импорт `io.github.nakulov.kotestkit.serialization.withJson` — между `io.github.nakulov.kotestkit.TestOptions` и `io.github.nakulov.kotestkit.shouldReturnTest`.
  ```kotlin
      // Сохранённое состояние переживает смену версии: смена имени поля потеряла бы счёт.
      withJson {
          shouldDecodeTest(resource = COUNTER_SAVED_RESOURCE, expected = CounterSaved(count = 3))
          shouldEncodeTest(value = CounterSaved(count = 3), resource = COUNTER_SAVED_RESOURCE)
      }
  })
  ```
  `CounterSaverSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.counter.main.feature.counter.saving

  const val COUNTER_SAVED_RESOURCE = "counter/counter_saved.json"
  ```
- [x] 2. Минимальный код: образец `counter/counter_saved.json`:
  ```json
  {
    "count": 3
  }
  ```
- [x] 3. Запустить `./gradlew :sample:counter:desktopTest --tests '*CounterSaverSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:counter:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — спека и образец вместе

### Задача 3: маршруты sheet проверяются образцом
- Изменить: `sample/sheet/build.gradle.kts` — тестовые зависимости
- Создать: `sample/sheet/src/desktopTest/kotlin/io/github/nakulov/strata/sample/sheet/home/router/SheetHomeRouteSpec.kt`, `SheetHomeRouteSpecData.kt`
- Создать: `sample/sheet/src/desktopTest/resources/sheet/sheet_home_route.json`
- Создать: `sample/sheet/src/desktopTest/kotlin/io/github/nakulov/strata/sample/sheet/counter/router/SheetRouteSpec.kt`, `SheetRouteSpecData.kt`
- Создать: `sample/sheet/src/desktopTest/resources/sheet/sheet_route.json`

- [x] 1. Тест: спеки и данные двух маршрутов; зависимости `desktopTest`.
  `sample/sheet/build.gradle.kts`:
  ```kotlin
          getByName(/* name = */ "desktopTest").dependencies {
              implementation(projects.strataCoreTest)
              implementation(projects.strataNavigationTest)
              implementation(libs.kotestkit.serialization)
              implementation(libs.kotlinx.coroutines.test)
              implementation(libs.kotlinx.serialization.json)
              implementation(libs.compose.ui.test)
              implementation(compose.desktop.currentOs)
          }
  ```
  `SheetHomeRouteSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.home.router

  import io.github.nakulov.kotestkit.serialization.withJson
  import io.github.nakulov.strata.navigation.Route
  import io.kotest.core.spec.style.BehaviorSpec

  class SheetHomeRouteSpec : BehaviorSpec({
      // Маршрут лежит в сохранённом дереве: смена имени сбросила бы стек пользователя.
      withJson(json = makeSheetHomeRouteJson()) {
          shouldDecodeTest<Route>(resource = SHEET_HOME_ROUTE_RESOURCE, expected = SheetHomeRoute)
          shouldEncodeTest<Route>(value = SheetHomeRoute, resource = SHEET_HOME_ROUTE_RESOURCE)
      }
  })
  ```
  `SheetHomeRouteSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.home.router

  import io.github.nakulov.kotestkit.serialization.DefaultTestJson
  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.json.Json
  import kotlinx.serialization.modules.SerializersModule
  import kotlinx.serialization.modules.polymorphic
  import kotlinx.serialization.modules.subclass

  const val SHEET_HOME_ROUTE_RESOURCE = "sheet/sheet_home_route.json"

  // Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type.
  fun makeSheetHomeRouteJson(): Json {
      return Json(DefaultTestJson) {
          serializersModule = SerializersModule {
              polymorphic(Route::class) {
                  subclass(SheetHomeRoute::class)
              }
          }
      }
  }
  ```
  `SheetRouteSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.counter.router

  import io.github.nakulov.kotestkit.serialization.withJson
  import io.github.nakulov.strata.navigation.Route
  import io.kotest.core.spec.style.BehaviorSpec

  class SheetRouteSpec : BehaviorSpec({
      // Маршрут лежит в сохранённом дереве: смена имени сбросила бы стек пользователя.
      withJson(json = makeSheetRouteJson()) {
          shouldDecodeTest<Route>(resource = SHEET_ROUTE_RESOURCE, expected = SheetRoute)
          shouldEncodeTest<Route>(value = SheetRoute, resource = SHEET_ROUTE_RESOURCE)
      }
  })
  ```
  `SheetRouteSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.counter.router

  import io.github.nakulov.kotestkit.serialization.DefaultTestJson
  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.json.Json
  import kotlinx.serialization.modules.SerializersModule
  import kotlinx.serialization.modules.polymorphic
  import kotlinx.serialization.modules.subclass

  const val SHEET_ROUTE_RESOURCE = "sheet/sheet_route.json"

  // Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type.
  fun makeSheetRouteJson(): Json {
      return Json(DefaultTestJson) {
          serializersModule = SerializersModule {
              polymorphic(Route::class) {
                  subclass(SheetRoute::class)
              }
          }
      }
  }
  ```
- [x] 2. Минимальный код: образцы.
  `sheet/sheet_home_route.json`:
  ```json
  {
    "type": "sheet_home"
  }
  ```
  `sheet/sheet_route.json`:
  ```json
  {
    "type": "sheet_counter"
  }
  ```
- [x] 3. Запустить `./gradlew :sample:sheet:desktopTest --tests '*SheetHomeRouteSpec*' --tests '*SheetRouteSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:sheet:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — спеки, данные, образцы, сборка вместе

### Задача 4: `SheetHomeSaved` проверяется образцом
- Изменить: `sample/sheet/src/desktopTest/kotlin/io/github/nakulov/strata/sample/sheet/home/feature/home/saving/SheetHomeSaverSpec.kt`
- Создать: `sample/sheet/src/desktopTest/kotlin/io/github/nakulov/strata/sample/sheet/home/feature/home/saving/SheetHomeSaverSpecData.kt` — путь образца
- Создать: `sample/sheet/src/desktopTest/resources/sheet/sheet_home_saved.json`

- [x] 1. Тест: блок `withJson` в конец спеки, импорт `io.github.nakulov.kotestkit.serialization.withJson` — после `io.github.nakulov.kotestkit.case`.
  ```kotlin
      // Сохранённое состояние переживает смену версии: смена имени поля потеряла бы результат sheet.
      withJson {
          shouldDecodeTest(resource = SHEET_HOME_SAVED_RESOURCE, expected = SheetHomeSaved(count = 1))
          shouldEncodeTest(value = SheetHomeSaved(count = 1), resource = SHEET_HOME_SAVED_RESOURCE)
      }
  })
  ```
  `SheetHomeSaverSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.home.feature.home.saving

  const val SHEET_HOME_SAVED_RESOURCE = "sheet/sheet_home_saved.json"
  ```
- [x] 2. Минимальный код: образец `sheet/sheet_home_saved.json`:
  ```json
  {
    "count": 1
  }
  ```
- [x] 3. Запустить `./gradlew :sample:sheet:desktopTest --tests '*SheetHomeSaverSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:sheet:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — спека и образец вместе

### Приёмка
- [x] Запустить `./gradlew :sample:counter:check :sample:sheet:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: у `CounterRoute`, `CounterPickerRoute`, `CounterSaved`, `SheetHomeRoute`, `SheetRoute`, `SheetHomeSaved` есть образец
- [x] Крайние случаи обработаны: `internal` `ResultRoute` (`CounterPickerRoute`, `SheetRoute`) разбирается полиморфно

## PR 2: образцы JSON в сэмплах palette, wizard; спека фичи палитры
**Объём:** `sample/palette` — маршрут, `PaletteFeatureSpec`, сборка; `sample/wizard` — `WizardRoute`, три шага; ≈ 14 файлов

### Задача 5: `PaletteRoute` проверяется образцом
- Изменить: `sample/palette/build.gradle.kts` — тестовые зависимости
- Создать: `sample/palette/src/desktopTest/kotlin/io/github/nakulov/strata/sample/palette/main/router/PaletteRouteSpec.kt`, `PaletteRouteSpecData.kt`
- Создать: `sample/palette/src/desktopTest/resources/palette/palette_route.json`

- [x] 1. Тест: спека, данные, зависимости.
  `sample/palette/build.gradle.kts`:
  ```kotlin
          getByName(/* name = */ "desktopTest").dependencies {
              // Реализация выбора — только в UI-тесте: приложение собирает её с палитрой так же.
              implementation(projects.sample.picker)
              implementation(projects.strataNavigationTest)
              implementation(libs.kotestkit.serialization)
              implementation(libs.kotlinx.coroutines.test)
              implementation(libs.kotlinx.serialization.json)
              implementation(libs.compose.ui.test)
              implementation(compose.desktop.currentOs)
          }
  ```
  `PaletteRouteSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.palette.main.router

  import io.github.nakulov.kotestkit.serialization.withJson
  import io.github.nakulov.strata.navigation.Route
  import io.kotest.core.spec.style.BehaviorSpec

  class PaletteRouteSpec : BehaviorSpec({
      // Маршрут лежит в сохранённом дереве: смена имени сбросила бы стек пользователя.
      withJson(json = makePaletteRouteJson()) {
          shouldDecodeTest<Route>(resource = PALETTE_ROUTE_RESOURCE, expected = PaletteRoute)
          shouldEncodeTest<Route>(value = PaletteRoute, resource = PALETTE_ROUTE_RESOURCE)
      }
  })
  ```
  `PaletteRouteSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.palette.main.router

  import io.github.nakulov.kotestkit.serialization.DefaultTestJson
  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.json.Json
  import kotlinx.serialization.modules.SerializersModule
  import kotlinx.serialization.modules.polymorphic
  import kotlinx.serialization.modules.subclass

  const val PALETTE_ROUTE_RESOURCE = "palette/palette_route.json"

  // Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type.
  fun makePaletteRouteJson(): Json {
      return Json(DefaultTestJson) {
          serializersModule = SerializersModule {
              polymorphic(Route::class) {
                  subclass(PaletteRoute::class)
              }
          }
      }
  }
  ```
- [x] 2. Минимальный код: образец `palette/palette_route.json`:
  ```json
  {
    "type": "palette"
  }
  ```
- [x] 3. Запустить `./gradlew :sample:palette:desktopTest --tests '*PaletteRouteSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:palette:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — спека, данные, образец, сборка вместе

### Задача 6: `PaletteFeatureSpec`
- Изменить: `sample/palette/build.gradle.kts` — `strataCoreTest` в `desktopTest`
- Создать: `sample/palette/src/desktopTest/kotlin/io/github/nakulov/strata/sample/palette/main/feature/palette/PaletteFeatureSpec.kt` — выбор, сброс, открытие выбора
- Создать: `sample/palette/src/desktopTest/kotlin/io/github/nakulov/strata/sample/palette/main/feature/palette/PaletteFeatureSpecData.kt` — цвет

- [x] 1. Тест: спека фичи по образцу `SheetHomeFeatureSpec.kt`; `feature.test` — из `strataCoreTest`.
  `sample/palette/build.gradle.kts` — строка после комментария и `projects.sample.picker`:
  ```kotlin
              implementation(projects.sample.picker)
              implementation(projects.strataCoreTest)
              implementation(projects.strataNavigationTest)
  ```
  `PaletteFeatureSpecData.kt` — свой цвет, не `PALETTE_GREEN` из `PaletteRouterSpecData.kt:8`: спека фичи не зависит от данных спеки Router:
  ```kotlin
  package io.github.nakulov.strata.sample.palette.main.feature.palette

  const val GREEN_COLOR = "зелёный"
  ```
  `PaletteFeatureSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.palette.main.feature.palette

  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.core.accept
  import io.github.nakulov.strata.core.test.test
  import io.github.nakulov.strata.sample.palette.main.feature.palette.model.PaletteAction
  import io.github.nakulov.strata.sample.palette.main.feature.palette.model.PaletteState
  import io.github.nakulov.strata.sample.palette.main.router.PaletteNavigation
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
  class PaletteFeatureSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val newsConsumer = mockk<(List<PaletteNavigation>) -> Unit> {
          justRun { this@mockk(any()) }
      }
      val feature = PaletteFeature()

      given(name = "выбран цвет") {
          `when` {
              runTest {
                  feature.test(this) { news ->
                      accept(PaletteAction.Select(color = GREEN_COLOR))
                      advanceUntilIdle()
                      newsConsumer(news)
                  }
              }
              then {
                  verifySequence { newsConsumer(emptyList()) }
                  feature.state
                      .value shouldBe PaletteState(color = GREEN_COLOR)
              }
          }
      }

      given(name = "выбранный цвет сброшен") {
          `when` {
              runTest {
                  feature.test(this) { news ->
                      accept(PaletteAction.Select(color = GREEN_COLOR))
                      accept(PaletteAction.Clear)
                      advanceUntilIdle()
                      newsConsumer(news)
                  }
              }
              then {
                  verifySequence { newsConsumer(emptyList()) }
                  feature.state
                      .value shouldBe PaletteState(color = null)
              }
          }
      }

      given(name = "выбор открыт с текущим цветом") {
          `when` {
              runTest {
                  feature.test(this) { news ->
                      accept(PaletteAction.Select(color = GREEN_COLOR))
                      accept(PaletteAction.OpenPicker)
                      advanceUntilIdle()
                      newsConsumer(news)
                  }
              }
              then {
                  verifySequence { newsConsumer(listOf(PaletteNavigation.OpenPicker(selected = GREEN_COLOR))) }
                  feature.state
                      .value shouldBe PaletteState(color = GREEN_COLOR)
              }
          }
      }

      given(name = "выбор открыт без цвета") {
          `when` {
              runTest {
                  feature.test(this) { news ->
                      accept(PaletteAction.OpenPicker)
                      advanceUntilIdle()
                      newsConsumer(news)
                  }
              }
              then {
                  verifySequence { newsConsumer(listOf(PaletteNavigation.OpenPicker(selected = null))) }
                  feature.state
                      .value shouldBe PaletteState(color = null)
              }
          }
      }
  })
  ```
- [x] 2. Минимальный код: не нужен — фича уже есть (`PaletteFeature.kt`); спека проверяет существующее поведение.
- [x] 3. Запустить `./gradlew :sample:palette:desktopTest --tests '*PaletteFeatureSpec*'` — `BUILD SUCCESSFUL`, 4 теста
- [x] 4. Запустить `./gradlew :sample:palette:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — спека, данные, сборка вместе

### Задача 7: `WizardRoute` проверяется образцом
- Создать: `sample/wizard/src/desktopTest/kotlin/io/github/nakulov/strata/sample/wizard/shell/router/WizardRouteSpec.kt`, `WizardRouteSpecData.kt`
- Создать: `sample/wizard/src/desktopTest/resources/wizard/wizard_route.json`

- [x] 1. Тест:
  `WizardRouteSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.wizard.shell.router

  import io.github.nakulov.kotestkit.serialization.withJson
  import io.github.nakulov.strata.navigation.Route
  import io.kotest.core.spec.style.BehaviorSpec

  class WizardRouteSpec : BehaviorSpec({
      // Маршрут лежит в сохранённом дереве: смена имени сбросила бы стек пользователя.
      withJson(json = makeWizardRouteJson()) {
          shouldDecodeTest<Route>(resource = WIZARD_ROUTE_RESOURCE, expected = WizardRoute)
          shouldEncodeTest<Route>(value = WizardRoute, resource = WIZARD_ROUTE_RESOURCE)
      }
  })
  ```
  `WizardRouteSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.wizard.shell.router

  import io.github.nakulov.kotestkit.serialization.DefaultTestJson
  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.json.Json
  import kotlinx.serialization.modules.SerializersModule
  import kotlinx.serialization.modules.polymorphic
  import kotlinx.serialization.modules.subclass

  const val WIZARD_ROUTE_RESOURCE = "wizard/wizard_route.json"

  // Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type.
  fun makeWizardRouteJson(): Json {
      return Json(DefaultTestJson) {
          serializersModule = SerializersModule {
              polymorphic(Route::class) {
                  subclass(WizardRoute::class)
              }
          }
      }
  }
  ```
- [x] 2. Минимальный код: образец `wizard/wizard_route.json`:
  ```json
  {
    "type": "wizard"
  }
  ```
- [x] 3. Запустить `./gradlew :sample:wizard:desktopTest --tests '*WizardRouteSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:wizard:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — спека, данные, образец вместе

### Задача 8: шаги мастера проверяются образцом
- Создать: `sample/wizard/src/desktopTest/kotlin/io/github/nakulov/strata/sample/wizard/step/router/WizardStepRouteSpec.kt`, `WizardStepRouteSpecData.kt`
- Создать: `sample/wizard/src/desktopTest/resources/wizard/first_step_route.json`, `second_step_route.json`, `third_step_route.json`

- [x] 1. Тест:
  `WizardStepRouteSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.wizard.step.router

  import io.github.nakulov.kotestkit.serialization.withJson
  import io.github.nakulov.strata.navigation.Route
  import io.kotest.core.spec.style.BehaviorSpec

  class WizardStepRouteSpec : BehaviorSpec({
      // Шаги лежат в сохранённом дереве мастера: смена имени сбросила бы пройденные шаги.
      withJson(json = makeWizardStepRouteJson()) {
          shouldDecodeTest<Route>(resource = FIRST_STEP_ROUTE_RESOURCE, expected = WizardStepRoute.First)
          shouldEncodeTest<Route>(value = WizardStepRoute.First, resource = FIRST_STEP_ROUTE_RESOURCE)
          shouldDecodeTest<Route>(resource = SECOND_STEP_ROUTE_RESOURCE, expected = WizardStepRoute.Second)
          shouldEncodeTest<Route>(value = WizardStepRoute.Second, resource = SECOND_STEP_ROUTE_RESOURCE)
          shouldDecodeTest<Route>(resource = THIRD_STEP_ROUTE_RESOURCE, expected = WizardStepRoute.Third)
          shouldEncodeTest<Route>(value = WizardStepRoute.Third, resource = THIRD_STEP_ROUTE_RESOURCE)
      }
  })
  ```
  `WizardStepRouteSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.wizard.step.router

  import io.github.nakulov.kotestkit.serialization.DefaultTestJson
  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.json.Json
  import kotlinx.serialization.modules.SerializersModule
  import kotlinx.serialization.modules.polymorphic
  import kotlinx.serialization.modules.subclass

  const val FIRST_STEP_ROUTE_RESOURCE = "wizard/first_step_route.json"
  const val SECOND_STEP_ROUTE_RESOURCE = "wizard/second_step_route.json"
  const val THIRD_STEP_ROUTE_RESOURCE = "wizard/third_step_route.json"

  // Как в сохранённом дереве: шаг — полиморфный Route, его имя — в поле type.
  fun makeWizardStepRouteJson(): Json {
      return Json(DefaultTestJson) {
          serializersModule = SerializersModule {
              polymorphic(Route::class) {
                  subclass(WizardStepRoute.First::class)
                  subclass(WizardStepRoute.Second::class)
                  subclass(WizardStepRoute.Third::class)
              }
          }
      }
  }
  ```
- [x] 2. Минимальный код: образцы.
  `wizard/first_step_route.json`:
  ```json
  {
    "type": "wizard_first"
  }
  ```
  `wizard/second_step_route.json`:
  ```json
  {
    "type": "wizard_second"
  }
  ```
  `wizard/third_step_route.json`:
  ```json
  {
    "type": "wizard_third"
  }
  ```
- [x] 3. Запустить `./gradlew :sample:wizard:desktopTest --tests '*WizardStepRouteSpec*'` — `BUILD SUCCESSFUL`, 6 тестов
- [x] 4. Запустить `./gradlew :sample:wizard:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — спека, данные, образцы вместе

### Приёмка
- [x] Запустить `./gradlew :sample:palette:check :sample:wizard:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: у `PaletteRoute`, `WizardRoute`, трёх шагов мастера есть образец; `PaletteFeatureSpec` проверяет фичу без экрана
- [x] Крайние случаи обработаны: открытие выбора без цвета передаёт `selected = null`

## PR 3: маршруты windows, tabs проверяются одним способом — образцом с фабрикой на маршрут
**Объём:** `sample/windows` — 3 спеки маршрутов со сверки строки на образец; `sample/tabs` — 3 спеки маршрутов на фабрику на маршрут, `TabsScreensSpecData.kt`; ≈ 16 файлов

### Задача 9: `WindowsRoute` — образец вместо строки
- Изменить: `sample/windows/src/desktopTest/kotlin/io/github/nakulov/strata/sample/windows/main/router/WindowsRouteSpec.kt`
- Создать: `sample/windows/src/desktopTest/kotlin/io/github/nakulov/strata/sample/windows/main/router/WindowsRouteSpecData.kt`
- Создать: `sample/windows/src/desktopTest/resources/windows/windows_route.json`

Рефакторинг теста без изменения поведения кода — как новый код.
- [x] 1. Тест: спека целиком заменяется.
  `WindowsRouteSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.windows.main.router

  import io.github.nakulov.kotestkit.serialization.withJson
  import io.github.nakulov.strata.navigation.Route
  import io.kotest.core.spec.style.BehaviorSpec

  class WindowsRouteSpec : BehaviorSpec({
      // Маршрут лежит в сохранённом дереве: смена имени сбросила бы стек пользователя.
      withJson(json = makeWindowsRouteJson()) {
          shouldDecodeTest<Route>(resource = WINDOWS_ROUTE_RESOURCE, expected = WindowsRoute)
          shouldEncodeTest<Route>(value = WindowsRoute, resource = WINDOWS_ROUTE_RESOURCE)
      }
  })
  ```
  `WindowsRouteSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.windows.main.router

  import io.github.nakulov.kotestkit.serialization.DefaultTestJson
  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.json.Json
  import kotlinx.serialization.modules.SerializersModule
  import kotlinx.serialization.modules.polymorphic
  import kotlinx.serialization.modules.subclass

  const val WINDOWS_ROUTE_RESOURCE = "windows/windows_route.json"

  // Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type.
  fun makeWindowsRouteJson(): Json {
      return Json(DefaultTestJson) {
          serializersModule = SerializersModule {
              polymorphic(Route::class) {
                  subclass(WindowsRoute::class)
              }
          }
      }
  }
  ```
- [x] 2. Минимальный код: образец `windows/windows_route.json`:
  ```json
  {
    "type": "windows_home"
  }
  ```
- [x] 3. Запустить `./gradlew :sample:windows:desktopTest --tests '*WindowsRouteSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:windows:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — спека, данные, образец вместе

### Задача 10: `DialogRoute` — образец вместо строки
- Изменить: `sample/windows/src/desktopTest/kotlin/io/github/nakulov/strata/sample/windows/dialog/router/DialogRouteSpec.kt`
- Создать: `sample/windows/src/desktopTest/kotlin/io/github/nakulov/strata/sample/windows/dialog/router/DialogRouteSpecData.kt`
- Создать: `sample/windows/src/desktopTest/resources/windows/dialog_route.json`

- [x] 1. Тест: спека целиком заменяется.
  `DialogRouteSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.windows.dialog.router

  import io.github.nakulov.kotestkit.serialization.withJson
  import io.github.nakulov.strata.navigation.Route
  import io.kotest.core.spec.style.BehaviorSpec

  class DialogRouteSpec : BehaviorSpec({
      // Маршрут лежит в сохранённом дереве: смена имени сбросила бы стек пользователя.
      withJson(json = makeDialogRouteJson()) {
          shouldDecodeTest<Route>(resource = DIALOG_ROUTE_RESOURCE, expected = DialogRoute)
          shouldEncodeTest<Route>(value = DialogRoute, resource = DIALOG_ROUTE_RESOURCE)
      }
  })
  ```
  `DialogRouteSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.windows.dialog.router

  import io.github.nakulov.kotestkit.serialization.DefaultTestJson
  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.json.Json
  import kotlinx.serialization.modules.SerializersModule
  import kotlinx.serialization.modules.polymorphic
  import kotlinx.serialization.modules.subclass

  const val DIALOG_ROUTE_RESOURCE = "windows/dialog_route.json"

  // Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type.
  fun makeDialogRouteJson(): Json {
      return Json(DefaultTestJson) {
          serializersModule = SerializersModule {
              polymorphic(Route::class) {
                  subclass(DialogRoute::class)
              }
          }
      }
  }
  ```
- [x] 2. Минимальный код: образец `windows/dialog_route.json`:
  ```json
  {
    "type": "windows_dialog"
  }
  ```
- [x] 3. Запустить `./gradlew :sample:windows:desktopTest --tests '*DialogRouteSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:windows:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — спека, данные, образец вместе

### Задача 11: `PageRoute` (windows) — полиморфный образец вместо строки
- Изменить: `sample/windows/src/desktopTest/kotlin/io/github/nakulov/strata/sample/windows/page/router/PageRouteSpec.kt`
- Изменить: `sample/windows/src/desktopTest/kotlin/io/github/nakulov/strata/sample/windows/page/router/PageRouteSpecData.kt:3`
- Изменить: `sample/windows/src/desktopTest/resources/windows/page_route.json`

- [x] 1. Тест: спека и данные целиком.
  `PageRouteSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.windows.page.router

  import io.github.nakulov.kotestkit.serialization.withJson
  import io.github.nakulov.strata.navigation.Route
  import io.kotest.core.spec.style.BehaviorSpec

  class PageRouteSpec : BehaviorSpec({
      // Маршрут лежит в сохранённом дереве: смена имени или поля сбросила бы стек пользователя.
      withJson(json = makePageRouteJson()) {
          shouldDecodeTest<Route>(resource = PAGE_ROUTE_RESOURCE, expected = PageRoute(number = 2))
          shouldEncodeTest<Route>(value = PageRoute(number = 2), resource = PAGE_ROUTE_RESOURCE)
      }
  })
  ```
  `PageRouteSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.windows.page.router

  import io.github.nakulov.kotestkit.serialization.DefaultTestJson
  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.json.Json
  import kotlinx.serialization.modules.SerializersModule
  import kotlinx.serialization.modules.polymorphic
  import kotlinx.serialization.modules.subclass

  const val PAGE_ROUTE_RESOURCE = "windows/page_route.json"

  // Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type.
  fun makePageRouteJson(): Json {
      return Json(DefaultTestJson) {
          serializersModule = SerializersModule {
              polymorphic(Route::class) {
                  subclass(PageRoute::class)
              }
          }
      }
  }
  ```
- [x] 2. Запустить `./gradlew :sample:windows:desktopTest --tests '*PageRouteSpec*'` — падает: в образце нет поля `type` — `shouldDecodeTest` не находит дискриминатор (`Class discriminator was missing`), `shouldEncodeTest` — лишний ключ `type`
- [x] 3. Минимальный код: образец `windows/page_route.json`:
  ```json
  {
    "type": "windows_page",
    "number": 2
  }
  ```
- [x] 4. Запустить `./gradlew :sample:windows:desktopTest --tests '*PageRouteSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :sample:windows:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — спека, данные, образец вместе

### Задача 12: `TabsRoute` — фабрика на маршрут
- Изменить: `sample/tabs/src/desktopTest/kotlin/io/github/nakulov/strata/sample/tabs/shell/router/TabsRouteSpec.kt`
- Создать: `sample/tabs/src/desktopTest/kotlin/io/github/nakulov/strata/sample/tabs/shell/router/TabsRouteSpecData.kt`
- Изменить: `sample/tabs/src/desktopTest/kotlin/io/github/nakulov/strata/sample/tabs/TabsScreensSpecData.kt:26` — убрать `TABS_ROUTE_RESOURCE`

Рефакторинг теста — как новый код; образец `tabs/tabs_route.json` не меняется.
- [x] 1. Тест: спека целиком, новые данные, строка `const val TABS_ROUTE_RESOURCE = "tabs/tabs_route.json"` удалена из `TabsScreensSpecData.kt`.
  `TabsRouteSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.shell.router

  import io.github.nakulov.kotestkit.serialization.withJson
  import io.github.nakulov.strata.navigation.Route
  import io.kotest.core.spec.style.BehaviorSpec

  class TabsRouteSpec : BehaviorSpec({
      // Маршрут попадает в сохранённое дерево: образец ловит смену имени и формата.
      withJson(json = makeTabsRouteJson()) {
          shouldDecodeTest<Route>(resource = TABS_ROUTE_RESOURCE, expected = TabsRoute)
          shouldEncodeTest<Route>(value = TabsRoute, resource = TABS_ROUTE_RESOURCE)
      }
  })
  ```
  `TabsRouteSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.shell.router

  import io.github.nakulov.kotestkit.serialization.DefaultTestJson
  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.json.Json
  import kotlinx.serialization.modules.SerializersModule
  import kotlinx.serialization.modules.polymorphic
  import kotlinx.serialization.modules.subclass

  const val TABS_ROUTE_RESOURCE = "tabs/tabs_route.json"

  // Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type.
  fun makeTabsRouteJson(): Json {
      return Json(DefaultTestJson) {
          serializersModule = SerializersModule {
              polymorphic(Route::class) {
                  subclass(TabsRoute::class)
              }
          }
      }
  }
  ```
- [x] 2. Минимальный код: не нужен — образец уже есть.
- [x] 3. Запустить `./gradlew :sample:tabs:desktopTest --tests '*TabsRouteSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:tabs:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — спека, данные, правка `TabsScreensSpecData.kt` вместе

### Задача 13: `NoteRoute` — фабрика на маршрут
- Изменить: `sample/tabs/src/desktopTest/kotlin/io/github/nakulov/strata/sample/tabs/note/router/NoteRouteSpec.kt`
- Создать: `sample/tabs/src/desktopTest/kotlin/io/github/nakulov/strata/sample/tabs/note/router/NoteRouteSpecData.kt`
- Изменить: `sample/tabs/src/desktopTest/kotlin/io/github/nakulov/strata/sample/tabs/TabsScreensSpecData.kt` — убрать `NOTE_ROUTE_RESOURCE`

- [x] 1. Тест: спека целиком, новые данные, строка `const val NOTE_ROUTE_RESOURCE = "tabs/note_route.json"` удалена из `TabsScreensSpecData.kt`.
  `NoteRouteSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.note.router

  import io.github.nakulov.kotestkit.serialization.withJson
  import io.github.nakulov.strata.navigation.Route
  import io.kotest.core.spec.style.BehaviorSpec

  class NoteRouteSpec : BehaviorSpec({
      // Маршрут попадает в сохранённое дерево: образец ловит смену имени и формата.
      withJson(json = makeNoteRouteJson()) {
          shouldDecodeTest<Route>(resource = NOTE_ROUTE_RESOURCE, expected = NoteRoute)
          shouldEncodeTest<Route>(value = NoteRoute, resource = NOTE_ROUTE_RESOURCE)
      }
  })
  ```
  `NoteRouteSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.note.router

  import io.github.nakulov.kotestkit.serialization.DefaultTestJson
  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.json.Json
  import kotlinx.serialization.modules.SerializersModule
  import kotlinx.serialization.modules.polymorphic
  import kotlinx.serialization.modules.subclass

  const val NOTE_ROUTE_RESOURCE = "tabs/note_route.json"

  // Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type.
  fun makeNoteRouteJson(): Json {
      return Json(DefaultTestJson) {
          serializersModule = SerializersModule {
              polymorphic(Route::class) {
                  subclass(NoteRoute::class)
              }
          }
      }
  }
  ```
- [x] 2. Минимальный код: не нужен — образец уже есть.
- [x] 3. Запустить `./gradlew :sample:tabs:desktopTest --tests '*NoteRouteSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:tabs:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — спека, данные, правка `TabsScreensSpecData.kt` вместе

### Задача 14: `PageRoute` (tabs) — фабрика на маршрут, общая фабрика убрана
- Изменить: `sample/tabs/src/desktopTest/kotlin/io/github/nakulov/strata/sample/tabs/page/router/PageRouteSpec.kt`
- Создать: `sample/tabs/src/desktopTest/kotlin/io/github/nakulov/strata/sample/tabs/page/router/PageRouteSpecData.kt`
- Изменить: `sample/tabs/src/desktopTest/kotlin/io/github/nakulov/strata/sample/tabs/TabsScreensSpecData.kt` — убрать `PAGE_ROUTE_RESOURCE`, `makeRoutesJson()`, `makeDeeperPageRoute()` и их импорты

- [x] 1. Тест:
  `PageRouteSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.page.router

  import io.github.nakulov.kotestkit.serialization.withJson
  import io.github.nakulov.strata.navigation.Route
  import io.kotest.core.spec.style.BehaviorSpec

  class PageRouteSpec : BehaviorSpec({
      // Маршрут попадает в сохранённое дерево: образец ловит смену имени и формата.
      withJson(json = makePageRouteJson()) {
          shouldDecodeTest<Route>(resource = PAGE_ROUTE_RESOURCE, expected = makeDeeperPageRoute())
          shouldEncodeTest<Route>(value = makeDeeperPageRoute(), resource = PAGE_ROUTE_RESOURCE)
      }
  })
  ```
  `PageRouteSpecData.kt` — заголовок своей константой: спека маршрута не зависит от корня модуля; значение — как в образце `tabs/page_route.json`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.page.router

  import io.github.nakulov.kotestkit.serialization.DefaultTestJson
  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.json.Json
  import kotlinx.serialization.modules.SerializersModule
  import kotlinx.serialization.modules.polymorphic
  import kotlinx.serialization.modules.subclass

  const val PAGE_ROUTE_RESOURCE = "tabs/page_route.json"
  const val PAGE_ROUTE_TITLE = "Первая"

  // Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type.
  fun makePageRouteJson(): Json {
      return Json(DefaultTestJson) {
          serializersModule = SerializersModule {
              polymorphic(Route::class) {
                  subclass(PageRoute::class)
              }
          }
      }
  }

  internal fun makeDeeperPageRoute(): PageRoute {
      return PageRoute(title = PAGE_ROUTE_TITLE, depth = 1)
  }
  ```
  `TabsScreensSpecData.kt` — целиком:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs

  const val FIRST_TAB_TEXT = "Первая"
  const val SECOND_TAB_TEXT = "Вторая"
  const val FIRST_ROOT_TEXT = "Первая · глубина 0"
  const val FIRST_DEEPER_TEXT = "Первая · глубина 1"
  const val SECOND_ROOT_TEXT = "Вторая · глубина 0"
  const val SECOND_DEEPER_TEXT = "Вторая · глубина 1"
  const val INCREMENT_TEXT = "Плюс один"
  const val COUNT_ONE_TEXT = "Счёт: 1"
  const val DEEPER_TEXT = "Глубже"
  const val OPEN_NOTE_TEXT = "Заметка"
  const val NOTE_TEXT = "Заметка поверх вкладок"
  const val CLOSE_NOTE_TEXT = "Закрыть"
  ```
- [x] 2. Минимальный код: не нужен — образец уже есть.
- [x] 3. Запустить `./gradlew :sample:tabs:desktopTest --tests '*PageRouteSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:tabs:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — спека, данные, `TabsScreensSpecData.kt` вместе

### Приёмка
- [x] Запустить `./gradlew :sample:windows:check :sample:tabs:check` — `BUILD SUCCESSFUL`
- [x] Запустить `! grep -rn serialName sample --include='*Spec.kt'` — пусто: строкой имя маршрута не сверяет ни одна спека
- [x] Запустить `! grep -rn makeRoutesJson sample` — пусто: общей фабрики на модуль нет
- [x] Крайние случаи обработаны: маршрут с полем (`PageRoute(number = 2)` в windows) — образец с `type` и полем

## PR 4: образцы `*Saved` в windows, session, tabs, list-detail
**Объём:** `sample/windows` — `WindowsSaved`; `sample/session` — `SessionSaved`, `LoginSaved`; `sample/tabs` — `PageSaved`; `sample/list-detail` — `ItemDetailSaved`, `ItemListSaved`; ≈ 18 файлов

### Задача 15: `WindowsSaved` проверяется образцом
- Изменить: `sample/windows/src/desktopTest/kotlin/io/github/nakulov/strata/sample/windows/main/feature/windows/saving/WindowsSaverSpec.kt`
- Создать: `sample/windows/src/desktopTest/kotlin/io/github/nakulov/strata/sample/windows/main/feature/windows/saving/WindowsSaverSpecData.kt` — путь образца
- Создать: `sample/windows/src/desktopTest/resources/windows/windows_saved.json`

- [x] 1. Тест: блок `withJson` в конец спеки, импорт `io.github.nakulov.kotestkit.serialization.withJson` — после `io.github.nakulov.kotestkit.case`.
  ```kotlin
      // Сохранённое состояние переживает смену версии: смена имени поля потеряла бы набранный текст.
      withJson {
          shouldDecodeTest(resource = WINDOWS_SAVED_RESOURCE, expected = WindowsSaved(text = TYPED_TEXT))
          shouldEncodeTest(value = WindowsSaved(text = TYPED_TEXT), resource = WINDOWS_SAVED_RESOURCE)
      }
  })
  ```
  `WindowsSaverSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.windows.main.feature.windows.saving

  const val WINDOWS_SAVED_RESOURCE = "windows/windows_saved.json"
  ```
- [x] 2. Минимальный код: образец `windows/windows_saved.json` — значение `TYPED_TEXT` (`WindowsScreensSpecData.kt:12`):
  ```json
  {
    "text": "Текст"
  }
  ```
- [x] 3. Запустить `./gradlew :sample:windows:desktopTest --tests '*WindowsSaverSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:windows:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — спека, данные, образец вместе

### Задача 16: `SessionSaved` проверяется образцом
- Изменить: `sample/session/src/desktopTest/kotlin/io/github/nakulov/strata/sample/session/main/feature/session/saving/SessionSaverSpec.kt`
- Изменить: `sample/session/src/desktopTest/kotlin/io/github/nakulov/strata/sample/session/main/feature/session/saving/SessionSaverSpecData.kt:4` — путь образца
- Создать: `sample/session/src/desktopTest/resources/session/session_saved.json`

- [x] 1. Тест: блок `withJson` в конец спеки, импорт `io.github.nakulov.kotestkit.serialization.withJson` — между `io.github.nakulov.kotestkit.TestOptions` и `io.github.nakulov.kotestkit.shouldReturnTest`.
  ```kotlin
      // Сохранённое состояние переживает смену версии: смена имени поля потеряла бы вход.
      withJson {
          shouldDecodeTest(resource = SESSION_SAVED_RESOURCE, expected = SessionSaved(isSignedIn = true))
          shouldEncodeTest(value = SessionSaved(isSignedIn = true), resource = SESSION_SAVED_RESOURCE)
      }
  })
  ```
  `SessionSaverSpecData.kt` — целиком:
  ```kotlin
  package io.github.nakulov.strata.sample.session.main.feature.session.saving

  const val CREATED_ENTRY = "onCreate"
  const val ERROR_TEXT = "Сбой"
  const val SESSION_SAVED_RESOURCE = "session/session_saved.json"
  ```
- [x] 2. Минимальный код: образец `session/session_saved.json`:
  ```json
  {
    "isSignedIn": true
  }
  ```
- [x] 3. Запустить `./gradlew :sample:session:desktopTest --tests '*SessionSaverSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:session:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — спека, данные, образец вместе

### Задача 17: `LoginSaved` проверяется образцом
- Изменить: `sample/session/src/desktopTest/kotlin/io/github/nakulov/strata/sample/session/login/feature/login/saving/LoginSaverSpec.kt`
- Создать: `sample/session/src/desktopTest/kotlin/io/github/nakulov/strata/sample/session/login/feature/login/saving/LoginSaverSpecData.kt` — путь образца
- Создать: `sample/session/src/desktopTest/resources/session/login_saved.json`

- [x] 1. Тест: блок `withJson` в конец спеки, импорт `io.github.nakulov.kotestkit.serialization.withJson` — между `io.github.nakulov.kotestkit.TestOptions` и `io.github.nakulov.kotestkit.shouldReturnTest`.
  ```kotlin
      // Сохранённое состояние переживает смену версии: смена имени поля потеряла бы раскрытие пояснения.
      withJson {
          shouldDecodeTest(resource = LOGIN_SAVED_RESOURCE, expected = LoginSaved(isHintShown = true))
          shouldEncodeTest(value = LoginSaved(isHintShown = true), resource = LOGIN_SAVED_RESOURCE)
      }
  })
  ```
  `LoginSaverSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.session.login.feature.login.saving

  const val LOGIN_SAVED_RESOURCE = "session/login_saved.json"
  ```
- [x] 2. Минимальный код: образец `session/login_saved.json`:
  ```json
  {
    "isHintShown": true
  }
  ```
- [x] 3. Запустить `./gradlew :sample:session:desktopTest --tests '*LoginSaverSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:session:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — спека, данные, образец вместе

### Задача 18: `PageSaved` проверяется образцом
- Изменить: `sample/tabs/src/desktopTest/kotlin/io/github/nakulov/strata/sample/tabs/page/feature/page/saving/PageSaverSpec.kt`
- Изменить: `sample/tabs/src/desktopTest/kotlin/io/github/nakulov/strata/sample/tabs/page/feature/page/saving/PageSaverSpecData.kt:3` — путь образца
- Создать: `sample/tabs/src/desktopTest/resources/tabs/page_saved.json`

- [x] 1. Тест: блок `withJson` в конец спеки, импорт `io.github.nakulov.kotestkit.serialization.withJson` — между `io.github.nakulov.kotestkit.TestOptions` и `io.github.nakulov.kotestkit.shouldReturnTest`.
  ```kotlin
      // Сохранённое состояние переживает смену версии: смена имени поля потеряла бы счёт страницы.
      withJson {
          shouldDecodeTest(resource = PAGE_SAVED_RESOURCE, expected = PageSaved(count = 2))
          shouldEncodeTest(value = PageSaved(count = 2), resource = PAGE_SAVED_RESOURCE)
      }
  })
  ```
  `PageSaverSpecData.kt` — строка после импорта, перед `makeNewPage`:
  ```kotlin
  import io.github.nakulov.strata.sample.tabs.page.feature.page.model.PageState

  const val PAGE_SAVED_RESOURCE = "tabs/page_saved.json"

  internal fun makeNewPage(): PageState {
  ```
- [x] 2. Минимальный код: образец `tabs/page_saved.json`:
  ```json
  {
    "count": 2
  }
  ```
- [x] 3. Запустить `./gradlew :sample:tabs:desktopTest --tests '*PageSaverSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:tabs:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — спека и образец вместе

### Задача 19: `ItemDetailSaved` проверяется образцом
- Изменить: `sample/list-detail/src/desktopTest/kotlin/io/github/nakulov/strata/sample/list/detail/detail/feature/detail/saving/ItemDetailSaverSpec.kt`
- Создать: `sample/list-detail/src/desktopTest/kotlin/io/github/nakulov/strata/sample/list/detail/detail/feature/detail/saving/ItemDetailSaverSpecData.kt` — путь образца
- Создать: `sample/list-detail/src/desktopTest/resources/list_detail/item_detail_saved.json`

- [ ] 1. Тест: блок `withJson` в конец спеки, импорт `io.github.nakulov.kotestkit.serialization.withJson` — между `io.github.nakulov.kotestkit.TestOptions` и `io.github.nakulov.kotestkit.shouldReturnTest`.
  ```kotlin
      // Сохранённое состояние переживает смену версии: смена имени поля потеряла бы счёт элемента.
      withJson {
          shouldDecodeTest(resource = ITEM_DETAIL_SAVED_RESOURCE, expected = ItemDetailSaved(count = 2))
          shouldEncodeTest(value = ItemDetailSaved(count = 2), resource = ITEM_DETAIL_SAVED_RESOURCE)
      }
  })
  ```
  `ItemDetailSaverSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.list.detail.detail.feature.detail.saving

  const val ITEM_DETAIL_SAVED_RESOURCE = "list_detail/item_detail_saved.json"
  ```
- [ ] 2. Минимальный код: образец `list_detail/item_detail_saved.json`:
  ```json
  {
    "count": 2
  }
  ```
- [ ] 3. Запустить `./gradlew :sample:list-detail:desktopTest --tests '*ItemDetailSaverSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:list-detail:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит — спека и образец вместе

### Задача 20: `ItemListSaved` проверяется образцом
- Изменить: `sample/list-detail/src/desktopTest/kotlin/io/github/nakulov/strata/sample/list/detail/list/feature/list/saving/ItemListSaverSpec.kt`
- Создать: `sample/list-detail/src/desktopTest/kotlin/io/github/nakulov/strata/sample/list/detail/list/feature/list/saving/ItemListSaverSpecData.kt` — путь образца
- Создать: `sample/list-detail/src/desktopTest/resources/list_detail/item_list_saved.json`

- [ ] 1. Тест: блок `withJson` в конец спеки, импорт `io.github.nakulov.kotestkit.serialization.withJson` — между `io.github.nakulov.kotestkit.TestOptions` и `io.github.nakulov.kotestkit.shouldReturnTest`.
  ```kotlin
      // Сохранённое состояние переживает смену версии: смена имени поля или значения потеряла бы фильтр.
      withJson {
          shouldDecodeTest(resource = ITEM_LIST_SAVED_RESOURCE, expected = ItemListSaved(filter = ItemFilter.Even))
          shouldEncodeTest(value = ItemListSaved(filter = ItemFilter.Even), resource = ITEM_LIST_SAVED_RESOURCE)
      }
  })
  ```
  `ItemListSaverSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.list.detail.list.feature.list.saving

  const val ITEM_LIST_SAVED_RESOURCE = "list_detail/item_list_saved.json"
  ```
- [ ] 2. Минимальный код: образец `list_detail/item_list_saved.json` — значение по `@SerialName("even")` (`ItemFilter.kt:12`):
  ```json
  {
    "filter": "even"
  }
  ```
- [ ] 3. Запустить `./gradlew :sample:list-detail:desktopTest --tests '*ItemListSaverSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:list-detail:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит — спека и образец вместе

### Приёмка
- [ ] Запустить `./gradlew :sample:counter:check :sample:palette:check :sample:sheet:check :sample:wizard:check :sample:windows:check :sample:tabs:check :sample:list-detail:check :sample:session:check` — `BUILD SUCCESSFUL`
- [ ] Запустить `! grep -rn serialName sample --include='*Spec.kt'` — пусто
- [ ] Что даёт этот PR — проверено: у `WindowsSaved`, `SessionSaved`, `LoginSaved`, `PageSaved`, `ItemDetailSaved`, `ItemListSaved` есть образец
- [ ] Крайние случаи обработаны: значение `enum` в образце — по `@SerialName`
- [ ] Последний блок: критерии цели из «Обзора» — по пунктам: `check` восьми модулей; сверка образцов по `grep` (раздел «После завершения»); `serialName` в спеках нет; `PaletteFeatureSpec` есть

## Открыто
- нет

## После завершения
- Ручная проверка: `grep -rlE '@Serializable' sample/*/src/commonMain` — для каждого маршрута (`*Route`, шаги `WizardStepRoute`) и `*Saved` из списка есть ресурс `.json` в `src/desktopTest/resources` своего модуля и спека, которая его читает и пишет; модели `*-api` (`*Result`, `ItemFilter`) уже с образцами.
