# Магазин показывает экраны на Dagger для Android и desktop

**Цель:** в `sample/dagger` появляется магазин — каталог, карточка товара и история заказов, экраны которых собирает Dagger, с приложениями для Android и desktop.
**Архитектура:** 10 модулей: экраны (`catalog`, `orders`), контракт (`orders-api`), хранилища с интерфейсами (`products`, `products-api`, `order-storage`, `order-storage-api`), части Activity (`launch`) и два приложения со своим `AppComponent`. Экраны объявлены через `@ScreenEntry`, приложение находит их само через `@StrataApp`. Модули подключают Strata плагинами `io.github.nakulov.strata.dagger` и `.dagger.app`, как у пользователя библиотеки.
**Стек:** Kotlin Multiplatform (Android и desktop), Compose Multiplatform и Material 3, Dagger 2.61, KSP, Kotest `BehaviorSpec` с KotestKit, mockk, Kover, detekt.

---

## Ограничения
- Не трогать: код нынешних семплов (`sample/*`, кроме новой папки `sample/dagger`) — решение груминга; общие скрипты сборки меняются.
- Не трогать: код модулей `strata-*`, кроме `strata-dagger/README.md`. Нашлась ошибка в библиотеке — остановиться и спросить: её правка идёт отдельной задачей.
- Настройки эмулятора без вопроса не менять.
- Отступление: KT-CLASS-9 — вложенный `interface Factory` в компонентах Dagger; причина — в «Структуре файлов», «Отступления в тестовых компонентах» (решение пользователя, 2026-12-24).
- Отступление: KT-NAME-9 — имя `screens()` без префикса в компонентах Dagger; причина — там же (решение пользователя, 2026-12-24).
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: магазин на Dagger и то, что ему нужно от сборки: подстановка исходников `strata-*` по координатам и общий скрипт для созданного кода.
- Какую проблему решает, что даёт: видно, как объявить экран, передать ему данные из маршрута, отдать зависимость приложения сразу в фичу, подключить второй модуль. Проверено в настоящем приложении, а не только в тестах процессора и плагина.
- Как встраивается: новые модули в `sample/dagger`, нынешние семплы не меняются. Сюда же следующие подзадачи #10 (#274–#277) добавляют свои части.
- Критерии цели:
  - магазин запускается на Android и desktop, экраны общие;
  - UI-тесты на настоящем `AppComponent`: каталог → карточка → «Назад»; каталог → пустые «Заказы»; карточка → 3 → «Заказать» → «Назад» → «Заказы» → «Чайник × 3»;
  - `./gradlew build` зелёный;
  - магазин собирается и с `-Pstrata.useArtifacts`;
  - на Android количество на карточке переживает поворот и убийство процесса;
  - в README сказано, что это за пример, как его запустить и что теряется после убийства процесса.

## Контекст
- Задействованные файлы:
  - `settings.gradle.kts:82` — место модулей `sample/dagger`, сразу после `:sample:counter-api`
  - `gradle/libs.versions.toml:90` — плагины `build-logic`
  - `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/publishing/ArtifactSubstitution.kt` — подстановка `strata-*` в семплах
  - `build-logic/convention/src/main/kotlin/strata.ksp.gradle.kts` — исключение созданного кода из detekt
  - `strata-dagger/README.md` — как подключают плагины и собирают граф
- Паттерны: экран — раскладка `sample/counter`; контракт — `sample/picker-api` и `CreatePickerContract.kt`; Activity — `sample/app-android/.../session/MainActivity.kt`; desktop — `sample/app-desktop`.
- Зависимости: `StackFactory<MainStack>`, `@StrataApp`, `@ScreenEntry` из `strata-dagger`; `StrataActivity`, `NoNavigationRouter`, `NoActions`, `NoEvents` из `strata-screen`; `ScreenContract` из `strata-navigation`.

## Структура файлов
Общий корень пакетов — `io.github.nakulov.strata.sample.dagger`.

Карта пакетов `products-api` и `order-storage-api`:
- `products.api`, `order.storage.api` — интерфейс хранилища
- `products.api.model`, `order.storage.api.model` — данные хранилища

Карта пакетов `products` и `order-storage`:
- `products`, `order.storage` — реализация хранилища с её модулем Dagger; зона одна, пакет плоский

Карта пакетов `orders-api`:
- `orders.api` — контракт истории заказов

Карта пакетов `orders`:
- `orders` — точки входа модуля
- `orders.main.feature.orders` — фича истории, данные в `model`
- `orders.main.router` — маршрут истории
- `orders.main.view` — View истории, данные в `model`
- `orders.main.viewmodel` — ViewModel истории

Карта пакетов `catalog`:
- `catalog` — точки входа модуля
- `catalog.main.feature.catalog`, `catalog.main.router`, `catalog.main.view`, `catalog.main.viewmodel` — экран каталога
- `catalog.product.feature.product`, `catalog.product.router`, `catalog.product.view`, `catalog.product.viewmodel` — экран карточки
- `catalog.product.feature.product.saving` — сохранение количества

Карта пакетов `launch`:
- `launch.main.feature.launch`, `launch.main.view`, `launch.main.viewmodel` — пустые части `LaunchActivity`

Карта пакетов `app-desktop` и `app-android`:
- `app.desktop`, `app.android` — сборка приложения; зона одна, пакет плоский

- Источник структуры: STRATA-SCREEN-1…6 для модулей экранов, `COM-PKG-1` и `COM-PKG-2` для остальных — в документации проекта структуры нет.
- Отступление, согласованное в груминге: `XScreens.kt` с `@ScreenEntry` в корне модуля, экран без класса `Screen`, `ProductParams` в `feature/product/model`. Правило банка меняет engineering-standards#452; до неё это не нарушение.
- Отступления в тестовых компонентах `CatalogTestComponent` и `OrdersTestComponent`:
  - вложенный `interface Factory` (KT-CLASS-9) — Dagger принимает `@Component.Factory` только внутри компонента;
  - имя `screens()` без префикса (KT-NAME-9) — так компонент описан в `strata-dagger/README.md:141`, пример показывает то же.

Сборка:
- Изменить: `settings.gradle.kts:82` — новые модули
- Изменить: `gradle/libs.versions.toml` — Kover и плагины для модулей магазина
- Изменить: `build-logic/convention/src/main/kotlin/strata.multiplatform.gradle.kts:9` — кто применяет плагин (комментарий)
- Изменить: `build.gradle.kts:1` — плагины Kotlin и Dagger загружаются один раз
- Изменить: `build-logic/convention/build.gradle.kts:17` — зависимость от Kover
- Изменить: `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/publishing/ArtifactSubstitution.kt:9` — исходники `strata-*` по координатам
- Создать: `build-logic/convention/src/main/kotlin/strata.generated.gradle.kts` — созданный код вне проверок стандарта
- Изменить: `build-logic/convention/src/main/kotlin/strata.ksp.gradle.kts` — берёт исключения из `strata.generated`

Хранилища (`sample/dagger/<модуль>/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/…`, спеки — в `src/desktopTest/…`):
- Создать: `products-api` — `build.gradle.kts`, `ProductStorage.kt` (вход: `getProducts(): List<ProductModel>`, `getProduct(id: Long): ProductModel`), `model/ProductModel.kt`
- Создать: `products` — `build.gradle.kts`, `ConstantProductStorage.kt`, `ProductsModule.kt`
- Создать: `products` — `ConstantProductStorageSpec.kt`, `ConstantProductStorageSpecData.kt`
- Создать: `order-storage-api` — `build.gradle.kts`, `OrderStorage.kt` (вход: `getOrders(): List<OrderModel>`, `addOrder(order: OrderModel)`), `model/OrderModel.kt`
- Создать: `order-storage` — `build.gradle.kts`, `MemoryOrderStorage.kt`, `OrderStorageModule.kt`
- Создать: `order-storage` — `MemoryOrderStorageSpec.kt`, `MemoryOrderStorageSpecData.kt`

История заказов:
- Создать: `orders-api` — `build.gradle.kts`, `OrdersContract.kt` (вход: `ScreenContract<Unit>`)
- Создать: `orders` — `build.gradle.kts`, `OrdersScreens.kt`, `CreateOrdersContract.kt` (вход: `createOrdersContract(): OrdersContract`)
- Создать: `orders/main` — `OrdersActor.kt`, `OrdersFeature.kt`, `OrdersAction.kt`, `OrdersEffect.kt`, `OrdersState.kt`, `OrdersRoute.kt`, `OrdersView.kt`, `OrdersViewState.kt`, `OrdersViewModel.kt`
- Создать: спеки `orders` — `OrdersTestComponent.kt`, `OrdersScreensSpec.kt`, `CreateOrdersContractSpec.kt`, `OrdersFeatureSpec.kt`, `OrdersRouteSpec.kt`, их `SpecData` и `orders/orders_route.json`

Каталог и карточка:
- Создать: `catalog` — `build.gradle.kts`, `CatalogScreens.kt`
- Создать: `catalog/main` — `CatalogActor.kt`, `CatalogFeature.kt`, `CatalogAction.kt`, `CatalogEffect.kt`, `CatalogState.kt`, `CatalogRoute.kt`, `CatalogNavigation.kt`, `CatalogRouter.kt`, `CatalogActions.kt`, `CatalogView.kt`, `CatalogViewState.kt`, `CatalogViewModel.kt`
- Создать: `catalog/product` — `ProductActor.kt`, `ProductFeature.kt`, `ProductAction.kt`, `ProductEffect.kt`, `ProductParams.kt`, `ProductState.kt`, `ProductSaved.kt`, `ProductSaver.kt`, `ProductRoute.kt`, `ProductNavigation.kt`, `ProductRouter.kt`, `ProductActions.kt`, `ProductView.kt`, `ProductEvent.kt`, `ProductViewState.kt`, `ProductViewModel.kt`
- Создать: спеки `catalog` — `CatalogTestComponent.kt`, `CatalogScreensSpec.kt`, `CatalogFeatureSpec.kt`, `CatalogRouteSpec.kt`, `CatalogRouterSpec.kt`, `ProductFeatureSpec.kt`, `ProductSaverSpec.kt`, `ProductRouteSpec.kt`, `ProductRouterSpec.kt`, их `SpecData`, `catalog/catalog_route.json`, `catalog/product_route.json`, `catalog/product_saved.json`

Приложения:
- Создать: `app-desktop` — `build.gradle.kts`, `AppComponent.kt`, `OrdersContractModule.kt`, `ShopApp.kt`, `Main.kt`, `ShopAppSpec.kt`, `ShopAppSpecData.kt`
- Создать: `launch` — `build.gradle.kts`, `LaunchAction.kt`, `LaunchState.kt`, `LaunchActor.kt`, `LaunchFeature.kt`, `LaunchViewState.kt`, `LaunchView.kt`, `LaunchViewModel.kt`, `LaunchViewSpec.kt`, `LaunchViewSpecData.kt`
- Создать: `app-android` — `build.gradle.kts`, `AndroidManifest.xml`, `AppComponent.kt`, `OrdersContractModule.kt`, `ShopApplication.kt`, `LaunchActivity.kt`

Документация:
- Изменить: `README.md:54` — раздел «Магазин на Dagger»
- Изменить: `strata-dagger/README.md:13` — ссылка на магазин

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — магазин из 10 модулей.
- Подход и архитектура: `catalog` → `products-api`, `order-storage-api`, `orders-api`; `orders` → `orders-api`, `order-storage-api`; хранилища → свой `-api`; приложения → экраны и хранилища, `app-android` ещё `launch`. Модули экранов друг от друга не зависят, реализации хранилищ видят только приложения.
- Решения:
  - одно хранилище заказов на `AppComponent` — два независимых модуля получают из графа один и тот же объект;
  - количество на карточке хранит `Saver`, заказы — в памяти: видно, что переживает убийство процесса, а что нет;
  - история читает заказы один раз, при открытии: пока она открыта, оформить заказ негде (второе окно — #276);
  - `OrdersContract` в граф кладёт каждое приложение своим `OrdersContractModule` — временно, до #274;
  - `LaunchActivity` — `StrataActivity` с пустыми частями, собранными руками, — до #277.
- Изменено при плане:
  - блоков PR 12, а не 8: с тестами в лимит 20 файлов меньше не помещается (решение пользователя, 2026-12-23);
  - модули Dagger у хранилищ — интерфейсы с `@Binds`, а не `@Provides`: для `@Provides` хранилищу нужен процессор Dagger, иначе приложение не находит созданную фабрику. Поэтому `ConstantProductStorage` и `MemoryOrderStorage` публичные;
  - `strata.generated` ещё и ставит Android lint после KSP: при параллельной сборке lint читал папку созданного кода, пока KSP её переписывал, и падал с `FileNotFoundException`.
- Как вписывается в систему: семплы берут `strata-*` из исходников и тогда, когда модуль подключил их по координатам через плагин. С `-Pstrata.useArtifacts` — по-прежнему из `~/.m2`.
- Обратная совместимость: не нужна — публичный API библиотеки не меняется, `sample` не публикуется.
- Запасной: нет — подход проверен целиком на копии репозитория.
- Отклонено:
  - палитра на Dagger — два почти одинаковых набора и нет зависимости уровня приложения;
  - `ComponentActivity` без частей — нарушает общую логику Strata;
  - корзина — ею пользуется один `catalog`, данных для истории не даёт;
  - модуль Dagger в `orders` — его нет в списке STRATA-SCREEN-1;
  - блок `kover` в каждом модуле — повтор, в новом модуле легко забыть.

## Технические детали
- Структуры данных: `ProductModel(id: Long, name: String, description: String)`, `OrderModel(productName: String, quantity: Int)`. Маршруты: `catalog`, `product` с полем `id`, `orders`. Сохраняется `ProductSaved(quantity: Int)`.
- Поток заказа: каталог → `ProductRoute(id)` → `params` → `ProductParams(id)` в `ProductActor` → «Заказать» пишет в `OrderStorage` → Snackbar «Заказ оформлен», экран остаётся. «Заказы» → маршрут из `OrdersContract` → `OrdersActor` читает тот же `OrderStorage`.
- Ошибки: товара с таким `id` нет — ошибка в коде, `ProductStorage` падает с текстом «Нет товара с id …». Количество не меньше 1: «−» выключена, фича лишнее действие пропускает. Пустая история — обычное состояние.
- Правки в шагах: «найти» — точный текст, он в файле один; «заменить на» — чем его заменить.
- Правки блоком `diff`: куски разделены строкой `@@`, каждый кусок — один вызов Edit. Найти — строки с пробелом и с `-` в начале, заменить — на строки с пробелом и с `+`; сам первый знак строки в файл не входит. Найденный текст в файле один.
- Команда упала с `OutOfMemoryError: Compressed class space` — это накопившийся старый процесс Gradle, а не код. Повтори её с `"-Dorg.gradle.jvmargs=-Xmx4g -Dfile.encoding=UTF-8 -XX:CompressedClassSpaceSize=2g"`: запустится отдельный процесс. Файлы проекта ради этого не менять, чужие процессы не останавливать.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: у магазина есть хранилища
  - [x] Задача 1: Хранилище товаров
  - [x] Задача 2: Хранилище заказов
  - [x] Приёмка
- PR 2: сборка принимает модули с плагином Dagger
  - [x] Задача 3: Исходники Strata по координатам
  - [x] Задача 4: Созданный код вне проверок стандарта
  - [x] Приёмка
- PR 3: экран истории показывает заказы
  - [x] Задача 5: Экран истории заказов
  - [x] Приёмка
- PR 4: экран каталога показывает товары
  - [x] Задача 6: Экран каталога
  - [x] Приёмка
- PR 5: карточка показывает товар по данным из маршрута
  - [x] Задача 7: Карточка товара
  - [x] Приёмка
- PR 6: каталог открывает карточку
  - [x] Задача 8: Переход на карточку
  - [x] Приёмка
- PR 7: карточка закрывается кнопкой «Назад»
  - [x] Задача 9: «Назад» с карточки
  - [x] Приёмка
- PR 8: на карточке выбирают количество
  - [x] Задача 10: Количество с сохранением
  - [x] Приёмка
- PR 9: товар заказывают с карточки
  - [x] Задача 11: Заказ
  - [x] Приёмка
- PR 10: каталог открывает заказы по контракту
  - [x] Задача 12: Контракт истории заказов
  - [x] Приёмка
- PR 11: магазин запускается на desktop
  - [x] Задача 13: Реализация контракта
  - [x] Задача 14: Приложение для desktop
  - [x] Приёмка
- PR 12: магазин запускается на Android
  - [x] Задача 15: Пустые части Activity
  - [x] Задача 16: Приложение для Android
  - [x] Задача 17: Магазин в README
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- запуск на desktop
- проверка на Android: поворот и убийство процесса
- проверка на опубликованных артефактах

## PR 1: у магазина есть хранилища
**Объём:** `products-api`, `products`, `order-storage-api`, `order-storage`, `settings.gradle.kts`, `gradle/libs.versions.toml`, комментарий в `strata.multiplatform.gradle.kts`; 19 файлов

### Задача 1: Хранилище товаров
- Создать: модуль `sample/dagger/products-api` — интерфейс хранилища товаров
- Создать: модуль `sample/dagger/products` — постоянный список товаров с модулем Dagger
- Изменить: `settings.gradle.kts:82`, `gradle/libs.versions.toml:90` — новые модули и плагин для них
- Изменить: `build-logic/convention/src/main/kotlin/strata.multiplatform.gradle.kts:9` — комментарий, кто применяет плагин

- [x] 1. Тест: все товары, товар по номеру, неизвестный номер

**Создать `sample/dagger/products/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/products/ConstantProductStorageSpec.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.products

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.withGivens
import io.kotest.core.spec.style.BehaviorSpec

class ConstantProductStorageSpec : BehaviorSpec({
    val storage = ConstantProductStorage()

    shouldReturnTest(expected = makeProducts(), options = TestOptions(name = "все товары")) {
        storage.getProducts()
    }

    withGivens(
        nameFn = { case -> "товар: ${case.arg1}" },
        case(arg1 = KETTLE_ID, arg2 = makeKettle()),
        case(arg1 = SPOON_ID, arg2 = makeSpoon()),
    ) { id, expected ->
        shouldReturnTest(expected) {
            storage.getProduct(id)
        }
    }

    shouldThrowWithMessageTest<IllegalStateException>(message = "Нет товара с id 4") {
        storage.getProduct(id = 4)
    }
})
```

**Создать `sample/dagger/products/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/products/ConstantProductStorageSpecData.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.products

import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel

const val KETTLE_ID = 1L
const val SPOON_ID = 3L

fun makeProducts(): List<ProductModel> {
    return listOf(
        makeKettle(),
        makeMug(),
        makeSpoon(),
    )
}

fun makeKettle(): ProductModel {
    return ProductModel(
        id = KETTLE_ID,
        name = "Чайник",
        description = "Кипятит литр воды за три минуты",
    )
}

fun makeSpoon(): ProductModel {
    return ProductModel(
        id = SPOON_ID,
        name = "Ложка",
        description = "Размешивает сахар без звона",
    )
}

private fun makeMug(): ProductModel {
    return ProductModel(
        id = 2,
        name = "Кружка",
        description = "Держит чай тёплым целый час",
    )
}
```

- [x] 2. Минимальный код: два модуля и их подключение

**Изменить `settings.gradle.kts`** — найти:
```kotlin
include(":sample:counter-api")
```
заменить на:
```kotlin
include(":sample:counter-api")
include(":sample:dagger:products")
include(":sample:dagger:products-api")
```

**Изменить `gradle/libs.versions.toml`** — найти:
```toml
strata-library = { id = "strata.library" }
```
заменить на:
```toml
strata-library = { id = "strata.library" }
strata-multiplatform = { id = "strata.multiplatform" }
```

**Изменить `build-logic/convention/src/main/kotlin/strata.multiplatform.gradle.kts`:**
```diff
@@
-// Применяют strata.library и strata.sample.library.
+// Применяют strata.library, strata.sample.library и хранилища sample/dagger.
```

**Создать `sample/dagger/products-api/build.gradle.kts`:**
```kotlin
plugins {
    // Без strata.sample.library: экранов в модуле нет, Compose ему не нужен.
    alias(libs.plugins.strata.multiplatform)
}

// Порог — замер (KT-TEST-7): в модуле только интерфейс и модель, спек нет.
standards {
    coverageMinBound = 0
}
```

**Создать `sample/dagger/products-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/products/api/ProductStorage.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.products.api

import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel

/** Товары магазина. Экраны видят только этот интерфейс, реализацию из `products` подставляет приложение. */
interface ProductStorage {

    fun getProducts(): List<ProductModel>

    /** Товара с таким [id] нет — ошибка в коде: номер приходит только из [getProducts]. */
    fun getProduct(id: Long): ProductModel
}
```

**Создать `sample/dagger/products-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/products/api/model/ProductModel.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.products.api.model

data class ProductModel(
    val id: Long,
    val name: String,
    val description: String,
)
```

**Создать `sample/dagger/products/build.gradle.kts`:**
```kotlin
plugins {
    // Без strata.sample.library: экранов в модуле нет, Compose ему не нужен.
    alias(libs.plugins.strata.multiplatform)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // ProductStorage — в сигнатуре модуля Dagger.
            api(projects.sample.dagger.productsApi)
            implementation(libs.dagger)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается, не снижается.
standards {
    coverageMinBound = 100
}
```

**Создать `sample/dagger/products/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/products/ConstantProductStorage.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.products

import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage
import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel
import javax.inject.Inject

/** Пример без сети: товары — постоянный список. */
class ConstantProductStorage
@Inject constructor() : ProductStorage {

    private val products = listOf(
        ProductModel(
            id = 1,
            name = "Чайник",
            description = "Кипятит литр воды за три минуты",
        ),
        ProductModel(
            id = 2,
            name = "Кружка",
            description = "Держит чай тёплым целый час",
        ),
        ProductModel(
            id = 3,
            name = "Ложка",
            description = "Размешивает сахар без звона",
        ),
    )

    override fun getProducts(): List<ProductModel> {
        return products
    }

    override fun getProduct(id: Long): ProductModel {
        return checkNotNull(products.find { product -> product.id == id }) { "Нет товара с id $id" }
    }
}
```

**Создать `sample/dagger/products/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/products/ProductsModule.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.products

import dagger.Binds
import dagger.Module
import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage

/** Кладёт [ProductStorage] в граф приложения. */
@Module
interface ProductsModule {

    // @Binds, а не @Provides: для @Provides модулю понадобился бы процессор Dagger, а так хватает библиотеки.
    @Binds
    fun bindProductStorage(storage: ConstantProductStorage): ProductStorage
}
```

- [x] 3. Запустить `./gradlew :sample:dagger:products:desktopTest --tests '*ConstantProductStorageSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:dagger:products:check :sample:dagger:products-api:check` — `BUILD SUCCESSFUL`; падение — имя правила detekt или порог покрытия
- [x] 5. Коммит — тест и код вместе: «Хранилище товаров магазина»

### Задача 2: Хранилище заказов
- Создать: модуль `sample/dagger/order-storage-api` — интерфейс хранилища заказов
- Создать: модуль `sample/dagger/order-storage` — заказы в памяти с модулем Dagger
- Изменить: `settings.gradle.kts:82` — новые модули

- [x] 1. Тест: заказов ещё нет, заказы в порядке оформления

**Создать `sample/dagger/order-storage/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/order/storage/MemoryOrderStorageSpec.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.order.storage

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe

class MemoryOrderStorageSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val storage = MemoryOrderStorage()

    shouldReturnTest(expected = emptyList(), options = TestOptions(name = "заказов ещё нет")) {
        storage.getOrders()
    }

    given(name = "два одинаковых заказа и ещё один") {
        `when` {
            storage.addOrder(makeKettleOrder())
            storage.addOrder(makeKettleOrder())
            storage.addOrder(makeMugOrder())
            then {
                storage.getOrders() shouldBe makeThreeOrders()
            }
        }
    }
})
```

**Создать `sample/dagger/order-storage/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/order/storage/MemoryOrderStorageSpecData.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.order.storage

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

fun makeKettleOrder(): OrderModel {
    return OrderModel(productName = "Чайник", quantity = 3)
}

fun makeMugOrder(): OrderModel {
    return OrderModel(productName = "Кружка", quantity = 1)
}

fun makeThreeOrders(): List<OrderModel> {
    return listOf(
        makeKettleOrder(),
        makeKettleOrder(),
        makeMugOrder(),
    )
}
```

- [x] 2. Минимальный код: два модуля и их подключение

**Изменить `settings.gradle.kts`** — найти:
```kotlin
include(":sample:counter-api")
```
заменить на:
```kotlin
include(":sample:counter-api")
include(":sample:dagger:order-storage")
include(":sample:dagger:order-storage-api")
```

**Создать `sample/dagger/order-storage-api/build.gradle.kts`:**
```kotlin
plugins {
    // Без strata.sample.library: экранов в модуле нет, Compose ему не нужен.
    alias(libs.plugins.strata.multiplatform)
}

// Порог — замер (KT-TEST-7): в модуле только интерфейс и модель, спек нет.
standards {
    coverageMinBound = 0
}
```

**Создать `sample/dagger/order-storage-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/order/storage/api/OrderStorage.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.order.storage.api

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

/** Заказы магазина. В приложении хранилище одно: карточка товара пишет в него, а история заказов читает. */
interface OrderStorage {

    /** Заказы в том порядке, в котором их оформили. */
    fun getOrders(): List<OrderModel>

    fun addOrder(order: OrderModel)
}
```

**Создать `sample/dagger/order-storage-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/order/storage/api/model/OrderModel.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.order.storage.api.model

data class OrderModel(
    val productName: String,
    val quantity: Int,
)
```

**Создать `sample/dagger/order-storage/build.gradle.kts`:**
```kotlin
plugins {
    // Без strata.sample.library: экранов в модуле нет, Compose ему не нужен.
    alias(libs.plugins.strata.multiplatform)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // OrderStorage — в сигнатуре модуля Dagger.
            api(projects.sample.dagger.orderStorageApi)
            implementation(libs.dagger)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается, не снижается.
standards {
    coverageMinBound = 100
}
```

**Создать `sample/dagger/order-storage/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/order/storage/MemoryOrderStorage.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.order.storage

import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Пример без базы данных: заказы в памяти, после убийства процесса их нет. `@Singleton` — одно хранилище на всё
 * приложение. Экраны обращаются к нему только из главного потока.
 */
@Singleton
class MemoryOrderStorage
@Inject constructor() : OrderStorage {

    private val orders = mutableListOf<OrderModel>()

    override fun getOrders(): List<OrderModel> {
        return orders.toList()
    }

    override fun addOrder(order: OrderModel) {
        orders.add(order)
    }
}
```

**Создать `sample/dagger/order-storage/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/order/storage/OrderStorageModule.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.order.storage

import dagger.Binds
import dagger.Module
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage

/** Кладёт [OrderStorage] в граф приложения. */
@Module
interface OrderStorageModule {

    // @Binds, а не @Provides: для @Provides модулю понадобился бы процессор Dagger, а так хватает библиотеки.
    @Binds
    fun bindOrderStorage(storage: MemoryOrderStorage): OrderStorage
}
```

- [x] 3. Запустить `./gradlew :sample:dagger:order-storage:desktopTest --tests '*MemoryOrderStorageSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:dagger:order-storage:check :sample:dagger:order-storage-api:check` — `BUILD SUCCESSFUL`; падение — имя правила detekt или порог покрытия
- [x] 5. Коммит — тест и код вместе: «Хранилище заказов магазина»

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: хранилища отдают товары и заказы
- [x] Крайние случаи обработаны: неизвестный номер товара, пустой список заказов, два одинаковых заказа

## PR 2: сборка принимает модули с плагином Dagger
**Объём:** `gradle/libs.versions.toml`, `build.gradle.kts`, `build-logic/convention` — подстановка исходников и скрипт для созданного кода; 6 файлов

### Задача 3: Исходники Strata по координатам
- Изменить: `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/publishing/ArtifactSubstitution.kt:9` — по умолчанию координаты `strata-*` ведут на исходники
- Изменить: `gradle/libs.versions.toml` — плагины `strata-dagger-gradle`
- Изменить: `build.gradle.kts:1` — плагины Kotlin и Dagger загружаются один раз

- [x] 1. Тест: не применим — скрипты сборки; проверяют их шаги 3 и 4 и модули следующих блоков
- [x] 2. Код: подстановка в обе стороны и плагины в корне

**Изменить `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/publishing/ArtifactSubstitution.kt`** — найти:
```kotlin
// -Pstrata.useArtifacts: sample берёт strata-* из mavenLocal — ловит ошибки публикации (api/implementation, POM,
// вариант десктопа), невидимые при зависимости на исходники.
```
заменить на:
```kotlin
// Sample берёт все strata-* из одного места. По умолчанию — исходники: плагин io.github.nakulov.strata.dagger
// подключает strata-dagger по координатам, как у пользователя, а такой версии в репозиториях нет.
// -Pstrata.useArtifacts — из mavenLocal: ловит ошибки публикации (api/implementation, POM, вариант десктопа),
// невидимые при зависимости на исходники.
```

**Изменить `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/publishing/ArtifactSubstitution.kt`** — найти:
```kotlin
        .isPresent
    if (!isArtifactsRequested) return
```
заменить на:
```kotlin
        .isPresent
```

**Изменить `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/publishing/ArtifactSubstitution.kt`** — найти:
```kotlin
            substituteWithArtifacts(strataProjects, artifactVersion)
```
заменить на:
```kotlin
            if (isArtifactsRequested) {
                substituteWithArtifacts(strataProjects, artifactVersion)
            } else {
                substituteWithSources(strataProjects)
            }
```

**Изменить `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/publishing/ArtifactSubstitution.kt`** — найти:
```kotlin
            .using(module("${StrataBuild.GROUP}:${strataProject.name}:$artifactVersion"))
    }
}
```
заменить на:
```kotlin
            .using(module("${StrataBuild.GROUP}:${strataProject.name}:$artifactVersion"))
    }
}

private fun DependencySubstitutions.substituteWithSources(strataProjects: List<Project>) {
    strataProjects.forEach { strataProject ->
        substitute(module("${StrataBuild.GROUP}:${strataProject.name}"))
            .using(project(strataProject.path))
    }
}
```

**Изменить `gradle/libs.versions.toml`** — найти:
```toml
strata-sample-library = { id = "strata.sample.library" }
```
заменить на:
```toml
strata-sample-library = { id = "strata.sample.library" }

# Плагины strata-dagger-gradle: версии нет — их даёт includeBuild("strata-dagger-gradle").
strata-dagger = { id = "io.github.nakulov.strata.dagger" }
strata-dagger-app = { id = "io.github.nakulov.strata.dagger.app" }
```

**Изменить `build.gradle.kts`** — найти:
```kotlin
// strata-dagger-gradle — отдельная сборка: команды корня сами в неё не заходят. Без этих задач CI и выпуск
```
заменить на:
```kotlin
// Плагин Kotlin и плагин Dagger загружаются один раз на всю сборку. Без этого блока модули sample/dagger загрузили бы
// их заново, и Kotlin предупредил бы: «The Kotlin Gradle plugin was loaded multiple times».
plugins {
    alias(libs.plugins.strata.library) apply false
    alias(libs.plugins.strata.dagger) apply false
}

// strata-dagger-gradle — отдельная сборка: команды корня сами в неё не заходят. Без этих задач CI и выпуск
```

- [x] 3. Запустить `./gradlew :sample:palette:check` — `BUILD SUCCESSFUL`: нынешний семпл собирается с подстановкой
- [x] 4. Запустить `./gradlew :strata-dagger:check` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew publishToMavenLocal` — `BUILD SUCCESSFUL`; модули Strata попадают в `~/.m2`
- [x] 6. Запустить `./gradlew :sample:app-desktop:assemble -Pstrata.useArtifacts` — `BUILD SUCCESSFUL`: нынешний семпл собирается на артефактах
- [x] 7. Коммит: «Семплы берут модули Strata из исходников и по координатам»

### Задача 4: Созданный код вне проверок стандарта
- Создать: `build-logic/convention/src/main/kotlin/strata.generated.gradle.kts` — созданный код вне detekt и покрытия, lint после KSP
- Изменить: `build-logic/convention/src/main/kotlin/strata.ksp.gradle.kts` — только KSP и общий скрипт
- Изменить: `build-logic/convention/build.gradle.kts:17`, `gradle/libs.versions.toml` — Kover и новый плагин

- [x] 1. Тест: не применим — скрипты сборки; что созданный код не виден detekt и покрытию, показывают модули следующих блоков
- [x] 2. Код: общий скрипт

**Изменить `gradle/libs.versions.toml`** — найти:
```toml
detekt = "2.0.0-alpha.6"
```
заменить на:
```toml
detekt = "2.0.0-alpha.6"
# Версия kover-gradle-plugin — как в зависимостях standards, сверять там же.
kover = "0.9.11"
```

**Изменить `gradle/libs.versions.toml`** — найти:
```toml
detekt-gradle-plugin = { module = "dev.detekt:detekt-gradle-plugin", version.ref = "detekt" }
```
заменить на:
```toml
detekt-gradle-plugin = { module = "dev.detekt:detekt-gradle-plugin", version.ref = "detekt" }
kover-gradle-plugin = { module = "org.jetbrains.kotlinx:kover-gradle-plugin", version.ref = "kover" }
```

**Изменить `gradle/libs.versions.toml`** — найти:
```toml
strata-ksp = { id = "strata.ksp" }
```
заменить на:
```toml
strata-generated = { id = "strata.generated" }
strata-ksp = { id = "strata.ksp" }
```

**Изменить `build-logic/convention/build.gradle.kts`** — найти:
```kotlin
    implementation(libs.detekt.gradle.plugin)
```
заменить на:
```kotlin
    implementation(libs.detekt.gradle.plugin)
    // Kover тоже применяет standards.kotlin; класс KoverProjectExtension нужен strata.generated.
    implementation(libs.kover.gradle.plugin)
```

**Создать `build-logic/convention/src/main/kotlin/strata.generated.gradle.kts`:**
```kotlin
import com.google.devtools.ksp.gradle.KspAATask
import dev.detekt.gradle.Detekt
import kotlinx.kover.gradle.plugin.dsl.KoverProjectExtension

// Код, созданный при сборке: его никто не правит, поэтому стандарт проверяет только написанный. Подключают strata.ksp
// и модули с плагином io.github.nakulov.strata.dagger.
tasks.withType<Detekt>()
    .configureEach {
        exclude { element ->
            val file = element.file
            "/build/generated/" in file.invariantSeparatorsPath
        }
    }

// Android lint читает папку созданного кода, но KSP не ждёт: без порядка он падает, если KSP в этот момент её
// переписывает.
tasks.matching { task ->
    task.name
        .startsWith(prefix = "lintAnalyze")
}
    .configureEach { mustRunAfter(tasks.withType<KspAATask>()) }

// Kover подключает standards.kotlin.
pluginManager.withPlugin(/* id = */ "org.jetbrains.kotlinx.kover") {
    extensions.configure<KoverProjectExtension> {
        currentProject {
            sources {
                // Java в модулях нет: её создаёт только Dagger.
                excludeJava = true
            }
        }
        reports {
            filters {
                excludes {
                    // Kotlin создаёт strata-dagger-ksp: имена — по объявлению экрана и по @StrataApp.
                    classes(
                        "*EntryModule",
                        "*EntryModule\$*",
                        "*EntryBindings",
                        "*EntryBindings\$*",
                        "*EntryComponent",
                        "*EntryComponent\$*",
                        "*.StrataAppModule",
                        "*.StrataAppModule\$*",
                        "*.MainStackComponent",
                        "*.MainStackComponent\$*",
                    )
                }
            }
        }
    }
}
```

**Заменить целиком `build-logic/convention/src/main/kotlin/strata.ksp.gradle.kts`:**
```kotlin
// KSP: запускает процессоры, которые создают код при сборке. Сами процессоры модуль подключает к каждой цели
// (`kspDesktop`, `kspAndroid`).
plugins {
    id(/* id = */ "com.google.devtools.ksp")
    id(/* id = */ "strata.generated")
}
```

- [x] 3. Запустить `./gradlew :strata-dagger:check` — `BUILD SUCCESSFUL`: модуль с KSP проверяется по-прежнему, порог покрытия не меняется
- [x] 4. Коммит: «Созданный код не попадает в detekt и покрытие»

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Запустить `./gradlew publishToMavenLocal` — `BUILD SUCCESSFUL`
- [x] Запустить `./gradlew :sample:app-desktop:assemble -Pstrata.useArtifacts` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: нынешние семплы и модули с KSP собираются и проверяются как раньше
- [x] Крайние случаи обработаны: с `-Pstrata.useArtifacts` семплы по-прежнему берут `strata-*` из `~/.m2`

## PR 3: экран истории показывает заказы
**Объём:** модуль `orders` без контракта, `settings.gradle.kts`; 20 файлов

### Задача 5: Экран истории заказов
- Создать: модуль `sample/dagger/orders` — экран истории без навигации, объявленный через `@ScreenEntry`
- Изменить: `settings.gradle.kts` — новый модуль

- [x] 1. Тест: загрузка с заказами и без, экран из маленького графа Dagger, JSON маршрута

**Создать `sample/dagger/orders/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/feature/orders/OrdersFeatureSpec.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.orders.main.feature.orders

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model.OrdersAction
import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model.OrdersState
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class OrdersFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val storage = mockk<OrderStorage>()
    val feature = OrdersFeature(OrdersActor(storage))

    withGivens(
        nameFn = { case -> "загрузка: ${case.arg1}" },
        case(arg1 = makeKettleOrders()),
        case(arg1 = emptyList()),
    ) { orders ->
        every { storage.getOrders() } returns orders
        `when` {
            runTest {
                feature.test(this) { _ ->
                    accept(OrdersAction.Load)
                    advanceUntilIdle()
                }
            }
            then {
                feature.state
                    .value shouldBe OrdersState(orders = orders)
            }
        }
    }
})
```

**Создать `sample/dagger/orders/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/feature/orders/OrdersFeatureSpecData.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.orders.main.feature.orders

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

fun makeKettleOrders(): List<OrderModel> {
    return listOf(OrderModel(productName = "Чайник", quantity = 3))
}
```

**Создать `sample/dagger/orders/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/router/OrdersRouteSpec.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.orders.main.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class OrdersRouteSpec : BehaviorSpec({
    // Маршрут лежит в сохранённом дереве: смена имени сбросила бы стек пользователя.
    withJson(json = makeOrdersRouteJson()) {
        shouldDecodeTest<Route>(resource = ORDERS_ROUTE_RESOURCE, expected = OrdersRoute)
        shouldEncodeTest<Route>(value = OrdersRoute, resource = ORDERS_ROUTE_RESOURCE)
    }
})
```

**Создать `sample/dagger/orders/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/router/OrdersRouteSpecData.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.orders.main.router

import io.github.nakulov.kotestkit.serialization.DefaultTestJson
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

const val ORDERS_ROUTE_RESOURCE = "orders/orders_route.json"

// Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type.
fun makeOrdersRouteJson(): Json {
    return Json(DefaultTestJson) {
        serializersModule = SerializersModule {
            polymorphic(Route::class) {
                subclass(OrdersRoute::class)
            }
        }
    }
}
```

**Создать `sample/dagger/orders/src/desktopTest/resources/orders/orders_route.json`:**
```json
{
  "type": "orders"
}
```

**Создать `sample/dagger/orders/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/orders/OrdersTestComponent.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.orders

import dagger.BindsInstance
import dagger.Component
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage

// Маленький граф одного экрана: вместо хранилища приложения — то, что передаст тест.
@Component(modules = [OrdersEntryModule::class])
internal interface OrdersTestComponent {

    fun screens(): Set<ScreenFactory<*>>

    @Component.Factory
    interface Factory {

        fun create(
            @BindsInstance
            storage: OrderStorage,
        ): OrdersTestComponent
    }
}
```

**Создать `sample/dagger/orders/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/orders/OrdersScreensSpec.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.orders

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.test.testNavigationHolder
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.orders.main.router.OrdersRoute
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class OrdersScreensSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Main нужен StrataView и viewModelScope; на десктопе его нет — подмена до теста.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    val storage = mockk<OrderStorage>()
    val component = DaggerOrdersTestComponent.factory()
        .create(storage)
    // Мок без заглушек: предупреждение держателя роняет тест.
    val holder = testNavigationHolder(
        Screens(component.screens()),
        OrdersRoute,
        mockk<StrataNavigationLogger>(),
    )

    given(name = "в хранилище два заказа") {
        every { storage.getOrders() } returns makeTwoOrders()
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                waitForIdle()
                then {
                    onNodeWithText(KETTLE_ORDER_TEXT).assertExists()
                    onNodeWithText(MUG_ORDER_TEXT).assertExists()
                    onNodeWithText(NO_ORDERS_TEXT).assertDoesNotExist()
                }
            }
        }
    }

    given(name = "заказов ещё не было") {
        every { storage.getOrders() } returns emptyList()
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                waitForIdle()
                then {
                    onNodeWithText(NO_ORDERS_TEXT).assertExists()
                }
            }
        }
    }
})
```

**Создать `sample/dagger/orders/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/orders/OrdersScreensSpecData.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.orders

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

const val KETTLE_ORDER_TEXT = "Чайник × 3"
const val MUG_ORDER_TEXT = "Кружка × 1"
const val NO_ORDERS_TEXT = "Заказов пока нет"

fun makeTwoOrders(): List<OrderModel> {
    return listOf(
        OrderModel(productName = "Чайник", quantity = 3),
        OrderModel(productName = "Кружка", quantity = 1),
    )
}
```

- [x] 2. Минимальный код: модуль и экран

**Изменить `settings.gradle.kts`** — найти:
```kotlin
include(":sample:dagger:order-storage-api")
```
заменить на:
```kotlin
include(":sample:dagger:order-storage-api")
include(":sample:dagger:orders")
```

**Создать `sample/dagger/orders/build.gradle.kts`:**
```kotlin
plugins {
    alias(libs.plugins.strata.sample.library)
    alias(libs.plugins.strata.serialization)
    alias(libs.plugins.strata.generated)
    alias(libs.plugins.strata.dagger)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.strataCore)
            implementation(projects.strataNavigation)
            implementation(projects.strataScreen)
            implementation(projects.sample.dagger.orderStorageApi)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
        }
        // UI-тесты Compose — только на десктопе: Android host-тестам нужен Robolectric.
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(projects.strataCoreTest)
            implementation(projects.strataNavigationTest)
            implementation(libs.kotestkit.serialization)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.kotlinx.serialization.json)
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

**Создать `sample/dagger/orders/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/router/OrdersRoute.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.orders.main.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("orders")
internal data object OrdersRoute : Route
```

**Создать `sample/dagger/orders/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/feature/orders/model/OrdersAction.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface OrdersAction : Action {

    data object Load : OrdersAction, Wish
}
```

**Создать `sample/dagger/orders/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/feature/orders/model/OrdersEffect.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

internal sealed interface OrdersEffect {

    data class Loaded(
        val orders: List<OrderModel>,
    ) : OrdersEffect
}
```

**Создать `sample/dagger/orders/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/feature/orders/model/OrdersState.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

internal data class OrdersState(
    val orders: List<OrderModel>,
)
```

**Создать `sample/dagger/orders/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/feature/orders/OrdersActor.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.orders.main.feature.orders

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.Strategy
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model.OrdersAction
import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model.OrdersEffect
import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model.OrdersState
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

// Хранилище — зависимость приложения: Dagger передаёт её сразу сюда, минуя ViewModel и экран.
internal class OrdersActor
@Inject constructor(
    private val storage: OrderStorage,
) : Actor<OrdersAction, OrdersState, OrdersEffect>() {

    init {
        // Данные в памяти: ошибка здесь — ошибка в коде, приложение падает.
        on<OrdersAction.Load>(Strategy.Latest, errorFunction = { _ -> null }) { _, _ ->
            flowOf(OrdersEffect.Loaded(orders = storage.getOrders()))
        }
    }
}
```

**Создать `sample/dagger/orders/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/feature/orders/OrdersFeature.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.orders.main.feature.orders

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model.OrdersAction
import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model.OrdersEffect
import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model.OrdersState
import io.github.nakulov.strata.screen.news.NoNavigation
import javax.inject.Inject

internal class OrdersFeature
@Inject constructor(
    actor: OrdersActor,
) : Feature<OrdersAction, OrdersState, OrdersEffect, NoNavigation>(
    initialState = OrdersState(orders = emptyList()),
    actor = actor,
    reducer = { state, effect ->
        when (effect) {
            is OrdersEffect.Loaded -> state.copy(orders = effect.orders)
        }
    },
)
```

**Создать `sample/dagger/orders/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/view/model/OrdersViewState.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.orders.main.view.model

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
import io.github.nakulov.strata.screen.view.ViewState

internal data class OrdersViewState(
    val orders: List<OrderModel>,
) : ViewState
```

**Создать `sample/dagger/orders/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/view/OrdersView.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.orders.main.view

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
import io.github.nakulov.strata.sample.dagger.orders.main.view.model.OrdersViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StrataView
import javax.inject.Inject

private const val SCREEN_PADDING = 16
private const val TITLE = "Заказы"
private const val NO_ORDERS = "Заказов пока нет"
private const val QUANTITY_SEPARATOR = " × "

// В панели только заголовок: своего Router у экрана нет, назад возвращает система.
internal class OrdersView
@Inject constructor() : StrataView<OrdersViewState, NoEvents, NoActions>() {

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content(state: OrdersViewState, actions: NoActions) {
        val orders = state.orders
        Scaffold(topBar = { TopAppBar(title = { Text(text = TITLE) }) }) { padding ->
            if (orders.isEmpty()) {
                Text(
                    text = NO_ORDERS,
                    modifier = Modifier.padding(padding)
                        .padding(all = SCREEN_PADDING.dp),
                )
            } else {
                OrderList(orders, padding)
            }
        }
    }

    @Composable
    private fun OrderList(orders: List<OrderModel>, padding: PaddingValues) {
        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = padding) {
            items(orders) { order ->
                Text(
                    text = order.productName + QUANTITY_SEPARATOR + order.quantity,
                    modifier = Modifier.padding(all = SCREEN_PADDING.dp),
                )
            }
        }
    }
}
```

**Создать `sample/dagger/orders/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/viewmodel/OrdersViewModel.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.orders.main.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.OrdersFeature
import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model.OrdersAction
import io.github.nakulov.strata.sample.dagger.orders.main.view.model.OrdersViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

internal class OrdersViewModel
@Inject constructor(
    private val feature: OrdersFeature,
) : StrataViewModel<OrdersViewState, NoEvents, NoActions, NoNavigationRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
) {

    override val viewState: StateFlow<OrdersViewState> = viewStateOf(feature) { state ->
        OrdersViewState(orders = state.orders)
    }

    override val actions: NoActions = NoActions

    // Один раз при открытии: пока история открыта, новый заказ оформить негде.
    override fun onCreate() {
        feature.accept(OrdersAction.Load)
    }
}
```

**Создать `sample/dagger/orders/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/orders/OrdersScreens.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.orders

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.screenEntry
import io.github.nakulov.strata.sample.dagger.orders.main.router.OrdersRoute
import io.github.nakulov.strata.sample.dagger.orders.main.view.OrdersView
import io.github.nakulov.strata.sample.dagger.orders.main.viewmodel.OrdersViewModel

@ScreenEntry
internal val ordersEntry = screenEntry<OrdersRoute, OrdersView, OrdersViewModel>()
```

- [x] 3. Запустить `./gradlew :sample:dagger:orders:desktopTest --tests '*Orders*Spec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:dagger:orders:check` — `BUILD SUCCESSFUL`; падение — имя правила detekt или порог покрытия
- [x] 5. Коммит — тест и код вместе: «Экран истории заказов на Dagger»

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: экран собран графом Dagger и показывает «Чайник × 3»
- [x] Крайние случаи обработаны: заказов нет — «Заказов пока нет»

## PR 4: экран каталога показывает товары
**Объём:** модуль `catalog` с экраном `main`, `settings.gradle.kts`; 20 файлов

### Задача 6: Экран каталога
- Создать: модуль `sample/dagger/catalog` — экран каталога, пока без переходов
- Изменить: `settings.gradle.kts` — новый модуль

- [x] 1. Тест: загрузка товаров, экран из маленького графа Dagger, JSON маршрута

**Создать `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/feature/catalog/CatalogFeatureSpec.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog.model.CatalogAction
import io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog.model.CatalogState
import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class CatalogFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val storage = mockk<ProductStorage> {
        every { getProducts() } returns makeCatalogProducts()
    }
    val feature = CatalogFeature(CatalogActor(storage))

    given(name = "товары загружены") {
        `when` {
            runTest {
                feature.test(this) { _ ->
                    accept(CatalogAction.Load)
                    advanceUntilIdle()
                }
            }
            then {
                feature.state
                    .value shouldBe CatalogState(products = makeCatalogProducts())
            }
        }
    }
})
```

**Создать `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/feature/catalog/CatalogFeatureSpecData.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog

import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel

fun makeCatalogProducts(): List<ProductModel> {
    return listOf(
        ProductModel(
            id = 1,
            name = "Чайник",
            description = "Кипятит литр воды",
        ),
    )
}
```

**Создать `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/router/CatalogRouteSpec.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.main.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class CatalogRouteSpec : BehaviorSpec({
    // Маршрут лежит в сохранённом дереве: смена имени сбросила бы стек пользователя.
    withJson(json = makeCatalogRouteJson()) {
        shouldDecodeTest<Route>(resource = CATALOG_ROUTE_RESOURCE, expected = CatalogRoute)
        shouldEncodeTest<Route>(value = CatalogRoute, resource = CATALOG_ROUTE_RESOURCE)
    }
})
```

**Создать `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/router/CatalogRouteSpecData.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.main.router

import io.github.nakulov.kotestkit.serialization.DefaultTestJson
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

const val CATALOG_ROUTE_RESOURCE = "catalog/catalog_route.json"

// Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type.
fun makeCatalogRouteJson(): Json {
    return Json(DefaultTestJson) {
        serializersModule = SerializersModule {
            polymorphic(Route::class) {
                subclass(CatalogRoute::class)
            }
        }
    }
}
```

**Создать `sample/dagger/catalog/src/desktopTest/resources/catalog/catalog_route.json`:**
```json
{
  "type": "catalog"
}
```

**Создать `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogTestComponent.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog

import dagger.BindsInstance
import dagger.Component
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage

// Маленький граф экранов модуля: вместо зависимостей приложения — то, что передаст тест.
@Component(modules = [CatalogEntryModule::class])
internal interface CatalogTestComponent {

    fun screens(): Set<ScreenFactory<*>>

    @Component.Factory
    interface Factory {

        fun create(
            @BindsInstance
            products: ProductStorage,
        ): CatalogTestComponent
    }
}
```

**Создать `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogScreensSpec.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.test.testNavigationHolder
import io.github.nakulov.strata.sample.dagger.catalog.main.router.CatalogRoute
import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class CatalogScreensSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Main нужен StrataView и viewModelScope; на десктопе его нет — подмена до теста.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    val products = mockk<ProductStorage> {
        every { getProducts() } returns makeProducts()
    }
    val component = DaggerCatalogTestComponent.factory()
        .create(products)
    // Мок без заглушек: предупреждение держателя роняет тест.
    val holder = testNavigationHolder(
        Screens(component.screens()),
        CatalogRoute,
        mockk<StrataNavigationLogger>(),
    )

    given(name = "каталог открыт") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                waitForIdle()
                then {
                    onNodeWithText(KETTLE_NAME).assertExists()
                    onNodeWithText(MUG_NAME).assertExists()
                }
            }
        }
    }
})
```

**Создать `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogScreensSpecData.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog

import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel

const val KETTLE_ID = 1L
const val KETTLE_NAME = "Чайник"
const val KETTLE_DESCRIPTION = "Кипятит литр воды"
const val MUG_ID = 2L
const val MUG_NAME = "Кружка"
const val MUG_DESCRIPTION = "Держит чай тёплым"

fun makeProducts(): List<ProductModel> {
    return listOf(makeKettle(), makeMug())
}

fun makeKettle(): ProductModel {
    return ProductModel(
        id = KETTLE_ID,
        name = KETTLE_NAME,
        description = KETTLE_DESCRIPTION,
    )
}

fun makeMug(): ProductModel {
    return ProductModel(
        id = MUG_ID,
        name = MUG_NAME,
        description = MUG_DESCRIPTION,
    )
}
```

- [x] 2. Минимальный код: модуль и экран

**Изменить `settings.gradle.kts`** — найти:
```kotlin
include(":sample:counter-api")
```
заменить на:
```kotlin
include(":sample:counter-api")
include(":sample:dagger:catalog")
```

**Создать `sample/dagger/catalog/build.gradle.kts`:**
```kotlin
plugins {
    alias(libs.plugins.strata.sample.library)
    alias(libs.plugins.strata.serialization)
    alias(libs.plugins.strata.generated)
    alias(libs.plugins.strata.dagger)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.strataCore)
            implementation(projects.strataNavigation)
            implementation(projects.strataScreen)
            implementation(projects.sample.dagger.productsApi)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
        }
        // UI-тесты Compose — только на десктопе: Android host-тестам нужен Robolectric.
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(projects.strataCoreTest)
            implementation(projects.strataNavigationTest)
            implementation(libs.kotestkit.serialization)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.kotlinx.serialization.json)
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

**Создать `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/router/CatalogRoute.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.main.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Маршрут каталога: с него приложение начинает работу. */
@Serializable
@SerialName("catalog")
data object CatalogRoute : Route
```

**Создать `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/feature/catalog/model/CatalogAction.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface CatalogAction : Action {

    data object Load : CatalogAction, Wish
}
```

**Создать `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/feature/catalog/model/CatalogEffect.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog.model

import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel

internal sealed interface CatalogEffect {

    data class Loaded(
        val products: List<ProductModel>,
    ) : CatalogEffect
}
```

**Создать `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/feature/catalog/model/CatalogState.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog.model

import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel

internal data class CatalogState(
    val products: List<ProductModel>,
)
```

**Создать `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/feature/catalog/CatalogActor.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.Strategy
import io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog.model.CatalogAction
import io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog.model.CatalogEffect
import io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog.model.CatalogState
import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

internal class CatalogActor
@Inject constructor(
    private val storage: ProductStorage,
) : Actor<CatalogAction, CatalogState, CatalogEffect>() {

    init {
        // Данные в памяти: ошибка здесь — ошибка в коде, приложение падает.
        on<CatalogAction.Load>(Strategy.Latest, errorFunction = { _ -> null }) { _, _ ->
            flowOf(CatalogEffect.Loaded(products = storage.getProducts()))
        }
    }
}
```

**Создать `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/feature/catalog/CatalogFeature.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog.model.CatalogAction
import io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog.model.CatalogEffect
import io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog.model.CatalogState
import io.github.nakulov.strata.screen.news.NoNavigation
import javax.inject.Inject

internal class CatalogFeature
@Inject constructor(
    actor: CatalogActor,
) : Feature<CatalogAction, CatalogState, CatalogEffect, NoNavigation>(
    initialState = CatalogState(products = emptyList()),
    actor = actor,
    reducer = { state, effect ->
        when (effect) {
            is CatalogEffect.Loaded -> state.copy(products = effect.products)
        }
    },
)
```

**Создать `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/view/model/CatalogViewState.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.main.view.model

import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel
import io.github.nakulov.strata.screen.view.ViewState

internal data class CatalogViewState(
    val products: List<ProductModel>,
) : ViewState
```

**Создать `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/view/CatalogView.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.main.view

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.sample.dagger.catalog.main.view.model.CatalogViewState
import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StrataView
import javax.inject.Inject

private const val CARD_MARGIN = 8
private const val CARD_PADDING = 16
private const val TITLE = "Каталог"

internal class CatalogView
@Inject constructor() : StrataView<CatalogViewState, NoEvents, NoActions>() {

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content(state: CatalogViewState, actions: NoActions) {
        Scaffold(topBar = { TopAppBar(title = { Text(text = TITLE) }) }) { padding ->
            LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = padding) {
                items(state.products) { product -> ProductItem(product) }
            }
        }
    }

    @Composable
    private fun ProductItem(product: ProductModel) {
        Card(
            modifier = Modifier.fillMaxWidth()
                .padding(all = CARD_MARGIN.dp),
        ) {
            Text(text = product.name, modifier = Modifier.padding(all = CARD_PADDING.dp))
        }
    }
}
```

**Создать `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/viewmodel/CatalogViewModel.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.main.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog.CatalogFeature
import io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog.model.CatalogAction
import io.github.nakulov.strata.sample.dagger.catalog.main.view.model.CatalogViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

internal class CatalogViewModel
@Inject constructor(
    private val feature: CatalogFeature,
) : StrataViewModel<CatalogViewState, NoEvents, NoActions, NoNavigationRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
) {

    override val viewState: StateFlow<CatalogViewState> = viewStateOf(feature) { state ->
        CatalogViewState(products = state.products)
    }

    override val actions: NoActions = NoActions

    override fun onCreate() {
        feature.accept(CatalogAction.Load)
    }
}
```

**Создать `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogScreens.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.screenEntry
import io.github.nakulov.strata.sample.dagger.catalog.main.router.CatalogRoute
import io.github.nakulov.strata.sample.dagger.catalog.main.view.CatalogView
import io.github.nakulov.strata.sample.dagger.catalog.main.viewmodel.CatalogViewModel

@ScreenEntry
internal val catalogEntry = screenEntry<CatalogRoute, CatalogView, CatalogViewModel>()
```

- [x] 3. Запустить `./gradlew :sample:dagger:catalog:desktopTest --tests '*Catalog*Spec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:dagger:catalog:check` — `BUILD SUCCESSFUL`; падение — имя правила detekt или порог покрытия
- [x] 5. Коммит — тест и код вместе: «Экран каталога на Dagger»

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: каталог показывает товары из подменённого хранилища
- [x] Крайние случаи обработаны: до загрузки список пуст

## PR 5: карточка показывает товар по данным из маршрута
**Объём:** экран `product` в модуле `catalog`; 18 файлов

### Задача 7: Карточка товара
- Создать: экран `sample/dagger/catalog/…/catalog/product` — название и описание товара, номер — из `ProductParams`
- Изменить: `CatalogScreens.kt`, `CatalogTestComponent.kt`, `CatalogScreensSpec.kt` — второй экран модуля

- [x] 1. Тест: загрузка по номеру из `params`, экран по маршруту, JSON маршрута

**Создать `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/ProductFeatureSpec.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.product.feature.product

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductAction
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductParams
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductState
import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class ProductFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val products = mockk<ProductStorage> {
        every { getProduct(MUG_ID) } returns makeMug()
    }
    val feature = ProductFeature(ProductActor(ProductParams(id = MUG_ID), products))

    given(name = "товар загружен по номеру из params") {
        `when` {
            runTest {
                feature.test(this) { _ ->
                    accept(ProductAction.Load)
                    advanceUntilIdle()
                }
            }
            then {
                feature.state
                    .value shouldBe ProductState(product = makeMug())
            }
        }
    }
})
```

**Создать `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/ProductFeatureSpecData.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.product.feature.product

import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel

const val MUG_ID = 2L

fun makeMug(): ProductModel {
    return ProductModel(
        id = MUG_ID,
        name = "Кружка",
        description = "Держит чай тёплым",
    )
}
```

**Создать `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/router/ProductRouteSpec.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.product.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class ProductRouteSpec : BehaviorSpec({
    // Маршрут лежит в сохранённом дереве: смена имени сбросила бы стек пользователя.
    withJson(json = makeProductRouteJson()) {
        shouldDecodeTest<Route>(resource = PRODUCT_ROUTE_RESOURCE, expected = ProductRoute(id = 2))
        shouldEncodeTest<Route>(value = ProductRoute(id = 2), resource = PRODUCT_ROUTE_RESOURCE)
    }
})
```

**Создать `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/router/ProductRouteSpecData.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.product.router

import io.github.nakulov.kotestkit.serialization.DefaultTestJson
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

const val PRODUCT_ROUTE_RESOURCE = "catalog/product_route.json"

// Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type.
fun makeProductRouteJson(): Json {
    return Json(DefaultTestJson) {
        serializersModule = SerializersModule {
            polymorphic(Route::class) {
                subclass(ProductRoute::class)
            }
        }
    }
}
```

**Создать `sample/dagger/catalog/src/desktopTest/resources/catalog/product_route.json`:**
```json
{
  "type": "product",
  "id": 2
}
```

**Изменить `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogTestComponent.kt`** — найти:
```kotlin
@Component(modules = [CatalogEntryModule::class])
```
заменить на:
```kotlin
@Component(modules = [CatalogEntryModule::class, ProductEntryModule::class])
```

**Изменить `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogScreensSpec.kt`** — найти:
```kotlin
import io.github.nakulov.strata.navigation.host.StrataNavHost
```
заменить на:
```kotlin
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.host.StrataNavHost
```

**Изменить `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogScreensSpec.kt`** — найти:
```kotlin
import io.github.nakulov.strata.sample.dagger.catalog.main.router.CatalogRoute
```
заменить на:
```kotlin
import io.github.nakulov.strata.sample.dagger.catalog.main.router.CatalogRoute
import io.github.nakulov.strata.sample.dagger.catalog.product.router.ProductRoute
```

**Изменить `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogScreensSpec.kt`** — найти:
```kotlin
        every { getProducts() } returns makeProducts()
```
заменить на:
```kotlin
        every { getProducts() } returns makeProducts()
        every { getProduct(MUG_ID) } returns makeMug()
```

**Изменить `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogScreensSpec.kt`** — найти:
```kotlin
                    onNodeWithText(MUG_NAME).assertExists()
                }
            }
        }
    }
})
```
заменить на:
```kotlin
                    onNodeWithText(MUG_NAME).assertExists()
                }
            }
        }
    }

    given(name = "карточка открыта маршрутом с номером товара") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                runOnIdle { holder.execute(NavigationCommand.Push(route = ProductRoute(id = MUG_ID))) }
                waitForIdle()
                then {
                    onNodeWithText(MUG_DESCRIPTION).assertExists()
                    onNodeWithText(KETTLE_NAME).assertDoesNotExist()
                }
            }
        }
    }
})
```

- [x] 2. Минимальный код: экран карточки и его объявление

**Создать `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/router/ProductRoute.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.product.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("product")
internal data class ProductRoute(
    @SerialName("id")
    val id: Long,
) : Route
```

**Создать `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/model/ProductParams.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model

// Что фиче нужно из маршрута: сам маршрут она не видит.
internal data class ProductParams(
    val id: Long,
)
```

**Создать `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/model/ProductAction.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface ProductAction : Action {

    data object Load : ProductAction, Wish
}
```

**Создать `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/model/ProductEffect.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model

import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel

internal sealed interface ProductEffect {

    data class Loaded(
        val product: ProductModel,
    ) : ProductEffect
}
```

**Создать `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/model/ProductState.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model

import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel

// product = null — товар ещё не загружен.
internal data class ProductState(
    val product: ProductModel? = null,
)
```

**Создать `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/ProductActor.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.product.feature.product

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.Strategy
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductAction
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductEffect
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductParams
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductState
import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

// Dagger собирает части из двух мест: params — данные этого экрана, products — зависимость приложения.
internal class ProductActor
@Inject constructor(
    private val params: ProductParams,
    private val products: ProductStorage,
) : Actor<ProductAction, ProductState, ProductEffect>() {

    init {
        // Данные в памяти: ошибка здесь — ошибка в коде, приложение падает.
        on<ProductAction.Load>(Strategy.Latest, errorFunction = { _ -> null }) { _, _ ->
            flowOf(ProductEffect.Loaded(product = products.getProduct(params.id)))
        }
    }
}
```

**Создать `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/ProductFeature.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.product.feature.product

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductAction
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductEffect
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductState
import io.github.nakulov.strata.screen.news.NoNavigation
import javax.inject.Inject

internal class ProductFeature
@Inject constructor(
    actor: ProductActor,
) : Feature<ProductAction, ProductState, ProductEffect, NoNavigation>(
    initialState = ProductState(),
    actor = actor,
    reducer = { state, effect ->
        when (effect) {
            is ProductEffect.Loaded -> state.copy(product = effect.product)
        }
    },
)
```

**Создать `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/view/model/ProductViewState.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.product.view.model

import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel
import io.github.nakulov.strata.screen.view.ViewState

internal data class ProductViewState(
    val product: ProductModel? = null,
) : ViewState
```

**Создать `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/view/ProductView.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.product.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.sample.dagger.catalog.product.view.model.ProductViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StrataView
import javax.inject.Inject

private const val SCREEN_PADDING = 16

internal class ProductView
@Inject constructor() : StrataView<ProductViewState, NoEvents, NoActions>() {

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content(state: ProductViewState, actions: NoActions) {
        val product = state.product ?: return
        Scaffold(topBar = { TopAppBar(title = { Text(text = product.name) }) }) { padding ->
            Column(
                modifier = Modifier.padding(padding)
                    .padding(all = SCREEN_PADDING.dp),
            ) {
                Text(text = product.description)
            }
        }
    }
}
```

**Создать `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/viewmodel/ProductViewModel.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.product.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.ProductFeature
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductAction
import io.github.nakulov.strata.sample.dagger.catalog.product.view.model.ProductViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

internal class ProductViewModel
@Inject constructor(
    private val feature: ProductFeature,
) : StrataViewModel<ProductViewState, NoEvents, NoActions, NoNavigationRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
) {

    override val viewState: StateFlow<ProductViewState> = viewStateOf(feature) { state ->
        ProductViewState(product = state.product)
    }

    override val actions: NoActions = NoActions

    override fun onCreate() {
        feature.accept(ProductAction.Load)
    }
}
```

**Заменить целиком `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogScreens.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.screenEntry
import io.github.nakulov.strata.sample.dagger.catalog.main.router.CatalogRoute
import io.github.nakulov.strata.sample.dagger.catalog.main.view.CatalogView
import io.github.nakulov.strata.sample.dagger.catalog.main.viewmodel.CatalogViewModel
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductParams
import io.github.nakulov.strata.sample.dagger.catalog.product.router.ProductRoute
import io.github.nakulov.strata.sample.dagger.catalog.product.view.ProductView
import io.github.nakulov.strata.sample.dagger.catalog.product.viewmodel.ProductViewModel

@ScreenEntry
internal val catalogEntry = screenEntry<CatalogRoute, CatalogView, CatalogViewModel>()

@ScreenEntry
internal val productEntry = screenEntry<ProductRoute, ProductParams, ProductView, ProductViewModel>(
    params = { route -> ProductParams(id = route.id) },
)
```

- [x] 3. Запустить `./gradlew :sample:dagger:catalog:desktopTest --tests '*Product*Spec*' --tests '*CatalogScreensSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:dagger:catalog:check` — `BUILD SUCCESSFUL`; падение — имя правила detekt или порог покрытия
- [x] 5. Коммит — тест и код вместе: «Карточка товара получает номер через ProductParams»

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: маршрут с номером 2 открывает карточку «Кружка»
- [x] Крайние случаи обработаны: до загрузки товара карточка пуста и не падает

## PR 6: каталог открывает карточку
**Объём:** экран `main` в модуле `catalog` — действия, новости и Router; 12 файлов

### Задача 8: Переход на карточку
- Создать: `CatalogNavigation.kt`, `CatalogRouter.kt`, `CatalogActions.kt` — переход из каталога
- Изменить: фича, View и ViewModel каталога — нажатие на товар
- Изменить: `CatalogFeatureSpec.kt`, `CatalogScreensSpec.kt`; создать: `CatalogRouterSpec.kt`

Порядок — как у нового кода: тест обращается к новым типам и на старом коде не компилируется.

- [x] 1. Тест: новость перехода, команда Router, нажатие на товар на экране

**Создать `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/router/CatalogRouterSpec.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.main.router

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.sample.dagger.catalog.product.router.ProductRoute
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk

class CatalogRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val navigator = RecordingNavigator()
    val router = CatalogRouter(navigator, mockk<StrataScreenLogger>())

    given(name = "открыта карточка товара") {
        `when` {
            router.onNavigation(CatalogNavigation.OpenProduct(id = 2))
            then {
                navigator.commands shouldBe listOf(NavigationCommand.Push(route = ProductRoute(id = 2)))
            }
        }
    }
})
```

**Изменить `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/feature/catalog/CatalogFeatureSpec.kt`:**
```diff
@@
 import io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog.model.CatalogState
+import io.github.nakulov.strata.sample.dagger.catalog.main.router.CatalogNavigation
@@
 import io.mockk.every
+import io.mockk.justRun
 import io.mockk.mockk
+import io.mockk.verifySequence
@@
+    val newsConsumer = mockk<(List<CatalogNavigation>) -> Unit> {
+        justRun { this@mockk(any()) }
+    }
     val storage = mockk<ProductStorage> {
@@
-                feature.test(this) { _ ->
+                feature.test(this) { news ->
                     accept(CatalogAction.Load)
                     advanceUntilIdle()
+                    newsConsumer(news)
                 }
             }
             then {
+                verifySequence { newsConsumer(emptyList()) }
                 feature.state
                     .value shouldBe CatalogState(products = makeCatalogProducts())
             }
         }
     }
+
+    given(name = "открыт товар") {
+        `when` {
+            runTest {
+                feature.test(this) { news ->
+                    accept(CatalogAction.OpenProduct(id = 2))
+                    advanceUntilIdle()
+                    newsConsumer(news)
+                }
+            }
+            then {
+                verifySequence { newsConsumer(listOf(CatalogNavigation.OpenProduct(id = 2))) }
+                feature.state
+                    .value shouldBe CatalogState(products = emptyList())
+            }
+        }
+    }
```

**Изменить `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogScreensSpec.kt`:**
```diff
@@
 import androidx.compose.ui.test.onNodeWithText
+import androidx.compose.ui.test.performClick
@@
-import io.github.nakulov.strata.navigation.command.NavigationCommand
 import io.github.nakulov.strata.navigation.host.StrataNavHost
@@
 import io.github.nakulov.strata.sample.dagger.catalog.main.router.CatalogRoute
-import io.github.nakulov.strata.sample.dagger.catalog.product.router.ProductRoute
@@
-    given(name = "карточка открыта маршрутом с номером товара") {
+    given(name = "товар нажат в каталоге") {
@@
-                runOnIdle { holder.execute(NavigationCommand.Push(route = ProductRoute(id = MUG_ID))) }
+                onNodeWithText(MUG_NAME).performClick()
```

- [x] 2. Минимальный код: действие, новость, Router и нажатие

**Создать `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/router/CatalogNavigation.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.main.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface CatalogNavigation : NavigationNews {

    data class OpenProduct(
        val id: Long,
    ) : CatalogNavigation
}
```

**Создать `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/view/CatalogActions.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.main.view

import io.github.nakulov.strata.screen.view.ViewActions

internal interface CatalogActions : ViewActions {

    fun openProduct(id: Long)
}
```

**Создать `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/router/CatalogRouter.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.main.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.dagger.catalog.main.view.CatalogActions
import io.github.nakulov.strata.sample.dagger.catalog.product.router.ProductRoute
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router
import javax.inject.Inject

internal class CatalogRouter
@Inject constructor(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<CatalogNavigation, CatalogActions>(navigationClass = CatalogNavigation::class, logger) {

    override fun onNavigation(news: CatalogNavigation) {
        when (news) {
            is CatalogNavigation.OpenProduct ->
                navigator.execute(NavigationCommand.Push(route = ProductRoute(id = news.id)))
        }
    }
}
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/feature/catalog/model/CatalogAction.kt`:**
```diff
@@
     data object Load : CatalogAction, Wish
+
+    data class OpenProduct(
+        val id: Long,
+    ) : CatalogAction,
+        Wish
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/feature/catalog/model/CatalogEffect.kt`:**
```diff
@@
         val products: List<ProductModel>,
     ) : CatalogEffect
+
+    data class ProductOpened(
+        val id: Long,
+    ) : CatalogEffect
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/feature/catalog/CatalogActor.kt`:**
```diff
@@
             flowOf(CatalogEffect.Loaded(products = storage.getProducts()))
         }
+        on<CatalogAction.OpenProduct>(Strategy.Sequential, errorFunction = { _ -> null }) { action, _ ->
+            flowOf(CatalogEffect.ProductOpened(id = action.id))
+        }
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/feature/catalog/CatalogFeature.kt`:**
```diff
@@
 import io.github.nakulov.strata.core.Feature
+import io.github.nakulov.strata.core.processor.Reaction
@@
-import io.github.nakulov.strata.screen.news.NoNavigation
+import io.github.nakulov.strata.sample.dagger.catalog.main.router.CatalogNavigation
@@
-) : Feature<CatalogAction, CatalogState, CatalogEffect, NoNavigation>(
+) : Feature<CatalogAction, CatalogState, CatalogEffect, CatalogNavigation>(
@@
             is CatalogEffect.Loaded -> state.copy(products = effect.products)
+            is CatalogEffect.ProductOpened -> state
+        }
+    },
+    postProcessor = { _, effect ->
+        when (effect) {
+            is CatalogEffect.Loaded -> emptyList()
+            is CatalogEffect.ProductOpened -> listOf(Reaction.Out(CatalogNavigation.OpenProduct(id = effect.id)))
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/view/CatalogView.kt`:**
```diff
@@
-import io.github.nakulov.strata.screen.view.NoActions
 import io.github.nakulov.strata.screen.view.StrataView
@@
-@Inject constructor() : StrataView<CatalogViewState, NoEvents, NoActions>() {
+@Inject constructor() : StrataView<CatalogViewState, NoEvents, CatalogActions>() {
@@
-    override fun Content(state: CatalogViewState, actions: NoActions) {
+    override fun Content(state: CatalogViewState, actions: CatalogActions) {
@@
-                items(state.products) { product -> ProductItem(product) }
+                items(state.products) { product -> ProductItem(product, actions) }
@@
-    private fun ProductItem(product: ProductModel) {
+    private fun ProductItem(product: ProductModel, actions: CatalogActions) {
         Card(
+            onClick = { actions.openProduct(product.id) },
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/viewmodel/CatalogViewModel.kt`:**
```diff
@@
 import io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog.model.CatalogAction
+import io.github.nakulov.strata.sample.dagger.catalog.main.router.CatalogRouter
+import io.github.nakulov.strata.sample.dagger.catalog.main.view.CatalogActions
@@
-import io.github.nakulov.strata.screen.news.NoNavigationRouter
-import io.github.nakulov.strata.screen.view.NoActions
 import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
@@
-) : StrataViewModel<CatalogViewState, NoEvents, NoActions, NoNavigationRouter>(
+) : StrataViewModel<CatalogViewState, NoEvents, CatalogActions, CatalogRouter>(
@@
     eventClass = NoEvents::class,
-) {
+),
+    CatalogActions {
@@
-    override val actions: NoActions = NoActions
+    override val actions: CatalogActions
+        get() = this
@@
         feature.accept(CatalogAction.Load)
     }
+
+    override fun openProduct(id: Long) {
+        feature.accept(CatalogAction.OpenProduct(id = id))
+    }
```

- [x] 3. Запустить `./gradlew :sample:dagger:catalog:desktopTest --tests '*Catalog*Spec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:dagger:catalog:check` — `BUILD SUCCESSFUL`; падение — имя правила detekt или порог покрытия
- [x] 5. Коммит — тест и код вместе: «Каталог открывает карточку товара»

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: нажатие на «Кружка» открывает её карточку
- [x] Крайние случаи обработаны: открывается именно нажатый товар, а не первый

## PR 7: карточка закрывается кнопкой «Назад»
**Объём:** экран `product` в модуле `catalog` — действия, новости и Router; 13 файлов

### Задача 9: «Назад» с карточки
- Создать: `ProductNavigation.kt`, `ProductRouter.kt`, `ProductActions.kt` — закрытие карточки
- Изменить: фича, View и ViewModel карточки — кнопка «Назад»
- Изменить: `ProductFeatureSpec.kt`, `CatalogScreensSpec.kt`, `CatalogScreensSpecData.kt`; создать: `ProductRouterSpec.kt`

Порядок — как у нового кода: тест обращается к новым типам и на старом коде не компилируется.

- [x] 1. Тест: новость закрытия, команда Router, возврат в каталог

**Создать `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/router/ProductRouterSpec.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.product.router

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk

class ProductRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val navigator = RecordingNavigator()
    val router = ProductRouter(navigator, mockk<StrataScreenLogger>())

    given(name = "карточка закрыта") {
        `when` {
            router.onNavigation(ProductNavigation.Close)
            then {
                navigator.commands shouldBe listOf(NavigationCommand.Pop())
            }
        }
    }
})
```

**Изменить `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/ProductFeatureSpec.kt`:**
```diff
@@
 import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductState
+import io.github.nakulov.strata.sample.dagger.catalog.product.router.ProductNavigation
@@
 import io.mockk.every
+import io.mockk.justRun
 import io.mockk.mockk
+import io.mockk.verifySequence
@@
+    val newsConsumer = mockk<(List<ProductNavigation>) -> Unit> {
+        justRun { this@mockk(any()) }
+    }
     val products = mockk<ProductStorage> {
@@
-                feature.test(this) { _ ->
+                feature.test(this) { news ->
                     accept(ProductAction.Load)
                     advanceUntilIdle()
+                    newsConsumer(news)
                 }
             }
             then {
+                verifySequence { newsConsumer(emptyList()) }
                 feature.state
                     .value shouldBe ProductState(product = makeMug())
             }
         }
     }
+
+    given(name = "карточка закрыта") {
+        `when` {
+            runTest {
+                feature.test(this) { news ->
+                    accept(ProductAction.Close)
+                    advanceUntilIdle()
+                    newsConsumer(news)
+                }
+            }
+            then {
+                verifySequence { newsConsumer(listOf(ProductNavigation.Close)) }
+                feature.state
+                    .value shouldBe ProductState()
+            }
+        }
+    }
```

**Изменить `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogScreensSpecData.kt`:**
```diff
@@
+const val BACK = "Назад"
 const val KETTLE_ID = 1L
```

**Изменить `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogScreensSpec.kt`:**
```diff
@@
                     onNodeWithText(KETTLE_NAME).assertDoesNotExist()
                 }
             }
         }
     }
+
+    given(name = "«Назад» нажато на карточке") {
+        `when` {
+            runComposeUiTest {
+                setContent { StrataNavHost(holder) }
+                onNodeWithText(MUG_NAME).performClick()
+                waitForIdle()
+                onNodeWithText(BACK).performClick()
+                waitForIdle()
+                then {
+                    onNodeWithText(MUG_DESCRIPTION).assertDoesNotExist()
+                    onNodeWithText(KETTLE_NAME).assertExists()
+                }
+            }
+        }
+    }
```

- [x] 2. Минимальный код: действие, новость, Router и кнопка

**Создать `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/router/ProductNavigation.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.product.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface ProductNavigation : NavigationNews {

    data object Close : ProductNavigation
}
```

**Создать `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/view/ProductActions.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.product.view

import io.github.nakulov.strata.screen.view.ViewActions

internal interface ProductActions : ViewActions {

    fun close()
}
```

**Создать `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/router/ProductRouter.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.product.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.dagger.catalog.product.view.ProductActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router
import javax.inject.Inject

internal class ProductRouter
@Inject constructor(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<ProductNavigation, ProductActions>(navigationClass = ProductNavigation::class, logger) {

    override fun onNavigation(news: ProductNavigation) {
        when (news) {
            is ProductNavigation.Close -> navigator.execute(NavigationCommand.Pop())
        }
    }
}
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/model/ProductAction.kt`:**
```diff
@@
     data object Load : ProductAction, Wish
+
+    data object Close : ProductAction, Wish
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/model/ProductEffect.kt`:**
```diff
@@
         val product: ProductModel,
     ) : ProductEffect
+
+    data object Closed : ProductEffect
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/ProductActor.kt`:**
```diff
@@
             flowOf(ProductEffect.Loaded(product = products.getProduct(params.id)))
         }
+        on<ProductAction.Close>(Strategy.Sequential, errorFunction = { _ -> null }) { _, _ ->
+            flowOf(ProductEffect.Closed)
+        }
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/ProductFeature.kt`:**
```diff
@@
 import io.github.nakulov.strata.core.Feature
+import io.github.nakulov.strata.core.processor.Reaction
@@
-import io.github.nakulov.strata.screen.news.NoNavigation
+import io.github.nakulov.strata.sample.dagger.catalog.product.router.ProductNavigation
@@
-) : Feature<ProductAction, ProductState, ProductEffect, NoNavigation>(
+) : Feature<ProductAction, ProductState, ProductEffect, ProductNavigation>(
@@
             is ProductEffect.Loaded -> state.copy(product = effect.product)
+            is ProductEffect.Closed -> state
+        }
+    },
+    postProcessor = { _, effect ->
+        when (effect) {
+            is ProductEffect.Loaded -> emptyList()
+            is ProductEffect.Closed -> listOf(Reaction.Out(news = ProductNavigation.Close))
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/view/ProductView.kt`:**
```diff
@@
 import androidx.compose.material3.Text
+import androidx.compose.material3.TextButton
 import androidx.compose.material3.TopAppBar
@@
-import io.github.nakulov.strata.screen.view.NoActions
 import io.github.nakulov.strata.screen.view.StrataView
@@
+private const val BACK = "Назад"
 private const val SCREEN_PADDING = 16
@@
-@Inject constructor() : StrataView<ProductViewState, NoEvents, NoActions>() {
+@Inject constructor() : StrataView<ProductViewState, NoEvents, ProductActions>() {
@@
-    override fun Content(state: ProductViewState, actions: NoActions) {
+    override fun Content(state: ProductViewState, actions: ProductActions) {
@@
-        Scaffold(topBar = { TopAppBar(title = { Text(text = product.name) }) }) { padding ->
+        Scaffold(
+            topBar = {
+                TopAppBar(
+                    title = { Text(text = product.name) },
+                    navigationIcon = { TextButton(onClick = { actions.close() }) { Text(text = BACK) } },
+                )
+            },
+        ) { padding ->
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/viewmodel/ProductViewModel.kt`:**
```diff
@@
 import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductAction
+import io.github.nakulov.strata.sample.dagger.catalog.product.router.ProductRouter
+import io.github.nakulov.strata.sample.dagger.catalog.product.view.ProductActions
@@
-import io.github.nakulov.strata.screen.news.NoNavigationRouter
-import io.github.nakulov.strata.screen.view.NoActions
 import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
@@
-) : StrataViewModel<ProductViewState, NoEvents, NoActions, NoNavigationRouter>(
+) : StrataViewModel<ProductViewState, NoEvents, ProductActions, ProductRouter>(
@@
     eventClass = NoEvents::class,
-) {
+),
+    ProductActions {
@@
-    override val actions: NoActions = NoActions
+    override val actions: ProductActions
+        get() = this
@@
         feature.accept(ProductAction.Load)
     }
+
+    override fun close() {
+        feature.accept(ProductAction.Close)
+    }
```

- [x] 3. Запустить `./gradlew :sample:dagger:catalog:desktopTest --tests '*Product*Spec*' --tests '*CatalogScreensSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:dagger:catalog:check` — `BUILD SUCCESSFUL`; падение — имя правила detekt или порог покрытия
- [x] 5. Коммит — тест и код вместе: «Карточка закрывается кнопкой „Назад“»

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: «Назад» возвращает в каталог
- [x] Крайние случаи обработаны: описания товара после возврата на экране нет

## PR 8: на карточке выбирают количество
**Объём:** экран `product` в модуле `catalog` — «−»/«+» и `ProductSaver`; 17 файлов

### Задача 10: Количество с сохранением
- Создать: `ProductSaved.kt`, `ProductSaver.kt` — сохранение количества
- Изменить: фича, View и ViewModel карточки — «−» и «+»
- Изменить: `ProductFeatureSpec.kt`, `CatalogScreensSpec.kt`, `CatalogScreensSpecData.kt`; создать: `ProductSaverSpec.kt`, `ProductSaverSpecData.kt`, `product_saved.json`

Порядок — как у нового кода: тест обращается к новым типам и на старом коде не компилируется.

- [x] 1. Тест: количество с нижней границей, сохранение и его JSON, кнопки на экране

**Создать `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/saving/ProductSaverSpec.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.saving

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.makeMug
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductState
import io.kotest.core.spec.style.BehaviorSpec

class ProductSaverSpec : BehaviorSpec({
    val saver = ProductSaver()

    shouldReturnTest(
        expected = ProductSaved(quantity = 2),
        options = TestOptions(name = "save отдаёт количество без товара"),
    ) {
        saver.save(ProductState(product = makeMug(), quantity = 2))
    }

    shouldReturnTest(
        expected = ProductState(quantity = 3),
        options = TestOptions(name = "restore берёт сохранённое количество"),
    ) {
        saver.restore(initial = ProductState(), saved = ProductSaved(quantity = 3))
    }

    // Сохранённое состояние переживает смену версии: смена имени поля потеряла бы количество.
    withJson {
        shouldDecodeTest(resource = PRODUCT_SAVED_RESOURCE, expected = ProductSaved(quantity = 3))
        shouldEncodeTest(value = ProductSaved(quantity = 3), resource = PRODUCT_SAVED_RESOURCE)
    }
})
```

**Создать `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/saving/ProductSaverSpecData.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.saving

const val PRODUCT_SAVED_RESOURCE = "catalog/product_saved.json"
```

**Создать `sample/dagger/catalog/src/desktopTest/resources/catalog/product_saved.json`:**
```json
{
  "quantity": 3
}
```

**Изменить `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/ProductFeatureSpec.kt`:**
```diff
@@
-        nameFn = { case -> "действие: ${case.arg1}" },
+        nameFn = { case -> "действия: ${case.arg1}" },
@@
-            arg1 = ProductAction.Load,
+            arg1 = listOf(ProductAction.Load),
@@
+        case(
+            arg1 = listOf(ProductAction.Increase, ProductAction.Increase),
+            arg2 = emptyList(),
+            arg3 = ProductState(quantity = 3),
+        ),
+        case(
+            arg1 = listOf(ProductAction.Increase, ProductAction.Decrease),
+            arg2 = emptyList(),
+            arg3 = ProductState(quantity = 1),
+        ),
+        // Меньше одного не бывает: лишнее «−» фича пропускает.
+        case(
+            arg1 = listOf(ProductAction.Decrease),
+            arg2 = emptyList(),
+            arg3 = ProductState(quantity = 1),
+        ),
         case(
-            arg1 = ProductAction.Close,
+            arg1 = listOf(ProductAction.Close),
@@
-    ) { action, expectedNews, expectedState ->
+    ) { actions, expectedNews, expectedState ->
@@
-                    accept(action)
+                    actions.forEach { action -> accept(action) }
```

**Изменить `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogScreensSpecData.kt`:**
```diff
@@
 const val BACK_TEXT = "Назад"
+const val DECREASE_TEXT = "−"
+const val INCREASE_TEXT = "+"
```

**Изменить `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogScreensSpec.kt`:**
```diff
@@
 import androidx.compose.ui.test.ExperimentalTestApi
+import androidx.compose.ui.test.assertIsEnabled
+import androidx.compose.ui.test.assertIsNotEnabled
@@
+    given(name = "количество меняли на карточке") {
+        `when` {
+            runComposeUiTest {
+                setContent { StrataNavHost(holder) }
+                onNodeWithText(MUG_NAME).performClick()
+                waitForIdle()
+                onNodeWithText(DECREASE_TEXT).assertIsNotEnabled()
+                onNodeWithText(INCREASE_TEXT).performClick()
+                onNodeWithText(INCREASE_TEXT).performClick()
+                onNodeWithText(DECREASE_TEXT).performClick()
+                waitForIdle()
+                then {
+                    onNodeWithText(text = "2").assertExists()
+                    onNodeWithText(DECREASE_TEXT).assertIsEnabled()
+                }
+            }
+        }
+    }
+
     given(name = "«Назад» нажато на карточке") {
```

- [x] 2. Минимальный код: действия, правило нижней границы, сохранение и кнопки

**Создать `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/saving/ProductSaved.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.saving

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ProductSaved(
    @SerialName("quantity")
    val quantity: Int,
)
```

**Создать `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/saving/ProductSaver.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.saving

import io.github.nakulov.strata.core.saving.Saver
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductState
import kotlinx.serialization.serializer

// Товар не сохраняется: после убийства процесса его снова даёт хранилище по номеру из params.
internal class ProductSaver : Saver<ProductState, ProductSaved>(serializer<ProductSaved>()) {

    override fun save(state: ProductState): ProductSaved {
        return ProductSaved(quantity = state.quantity)
    }

    override fun restore(initial: ProductState, saved: ProductSaved): ProductState {
        return initial.copy(quantity = saved.quantity)
    }
}
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/model/ProductAction.kt`:**
```diff
@@
+    data object Increase : ProductAction, Wish
+
+    data object Decrease : ProductAction, Wish
+
     data object Close : ProductAction, Wish
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/model/ProductEffect.kt`:**
```diff
@@
+    data object Increased : ProductEffect
+
+    data object Decreased : ProductEffect
+
     data object Closed : ProductEffect
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/model/ProductState.kt`:**
```diff
@@
+private const val MIN_QUANTITY = 1
+
 // product = null — товар ещё не загружен.
@@
+    val quantity: Int = MIN_QUANTITY,
     val product: ProductModel? = null,
-)
+) {
+
+    val canDecrease: Boolean
+        get() = quantity > MIN_QUANTITY
+}
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/ProductActor.kt`:**
```diff
@@
+        on<ProductAction.Increase>(Strategy.Sequential, errorFunction = { _ -> null }) { _, _ ->
+            flowOf(ProductEffect.Increased)
+        }
+        on<ProductAction.Decrease>(Strategy.Sequential, errorFunction = { _ -> null }) { _, _ ->
+            flowOf(ProductEffect.Decreased)
+        }
         on<ProductAction.Close>(Strategy.Sequential, errorFunction = { _ -> null }) { _, _ ->
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/ProductFeature.kt`:**
```diff
@@
 import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductState
+import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.saving.ProductSaver
@@
             is ProductEffect.Loaded -> state.copy(product = effect.product)
+            is ProductEffect.Increased -> state.copy(quantity = state.quantity + 1)
+            is ProductEffect.Decreased -> createDecreasedState(state)
@@
-            is ProductEffect.Loaded -> emptyList()
             is ProductEffect.Closed -> listOf(Reaction.Out(news = ProductNavigation.Closed))
+            else -> emptyList()
         }
     },
+    saver = ProductSaver(),
 )
+
+private fun createDecreasedState(state: ProductState): ProductState {
+    if (!state.canDecrease) return state
+    return state.copy(quantity = state.quantity - 1)
+}
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/view/ProductActions.kt`:**
```diff
@@
+    fun increase()
+
+    fun decrease()
+
     fun close()
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/view/model/ProductViewState.kt`:**
```diff
@@
+    val quantity: Int,
+    val canDecrease: Boolean,
     val product: ProductModel? = null,
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/view/ProductView.kt`:**
```diff
@@
 import androidx.compose.foundation.layout.Column
+import androidx.compose.foundation.layout.Row
@@
 import androidx.compose.runtime.Composable
+import androidx.compose.ui.Alignment
@@
 private const val BACK = "Назад"
+private const val DECREASE = "−"
+private const val INCREASE = "+"
@@
                 Text(text = product.description)
+                Quantity(state, actions)
             }
         }
     }
+
+    @Composable
+    private fun Quantity(state: ProductViewState, actions: ProductActions) {
+        Row(verticalAlignment = Alignment.CenterVertically) {
+            TextButton(onClick = { actions.decrease() }, enabled = state.canDecrease) { Text(text = DECREASE) }
+            Text(
+                text = state.quantity
+                    .toString(),
+            )
+            TextButton(onClick = { actions.increase() }) { Text(text = INCREASE) }
+        }
+    }
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/viewmodel/ProductViewModel.kt`:**
```diff
@@
-        ProductViewState(product = state.product)
+        ProductViewState(
+            quantity = state.quantity,
+            canDecrease = state.canDecrease,
+            product = state.product,
+        )
@@
+    override fun increase() {
+        feature.accept(ProductAction.Increase)
+    }
+
+    override fun decrease() {
+        feature.accept(ProductAction.Decrease)
+    }
+
     override fun close() {
```

- [x] 3. Запустить `./gradlew :sample:dagger:catalog:desktopTest --tests '*Product*Spec*' --tests '*CatalogScreensSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:dagger:catalog:check` — `BUILD SUCCESSFUL`; падение — имя правила detekt или порог покрытия
- [x] 5. Коммит — тест и код вместе: «Количество на карточке переживает убийство процесса»

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: «+», «+», «−» показывают 2
- [x] Крайние случаи обработаны: при 1 «−» выключена, лишнее действие фича пропускает; товар в сохранённое не попадает

## PR 9: товар заказывают с карточки
**Объём:** экран `product` в модуле `catalog` — заказ и Snackbar; 14 файлов

### Задача 11: Заказ
- Создать: `ProductEvent.kt` — событие «заказ оформлен»
- Изменить: `sample/dagger/catalog/build.gradle.kts` — зависимость от хранилища заказов
- Изменить: фича, View и ViewModel карточки — «Заказать»
- Изменить: `ProductFeatureSpec.kt`, `ProductFeatureSpecData.kt`, `CatalogTestComponent.kt`, `CatalogScreensSpec.kt`, `CatalogScreensSpecData.kt`

Порядок — как у нового кода: тест обращается к новым типам и на старом коде не компилируется.

- [x] 1. Тест: заказ двух штук, Snackbar и хранилище после нажатия «Заказать»

**Изменить `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/ProductFeatureSpecData.kt`:**
```diff
@@
+import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
 import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel
@@
 const val MUG_ID = 2L
+private const val MUG_NAME = "Кружка"
@@
-        name = "Кружка",
+        name = MUG_NAME,
         description = "Держит чай тёплым",
     )
 }
+
+fun makeMugOrder(): OrderModel {
+    return OrderModel(productName = MUG_NAME, quantity = 2)
+}
```

**Изменить `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/ProductFeatureSpec.kt`:**
```diff
@@
 import io.github.nakulov.strata.sample.dagger.catalog.product.router.ProductNavigation
+import io.github.nakulov.strata.sample.dagger.catalog.product.view.model.ProductEvent
+import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
 import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage
+import io.github.nakulov.strata.screen.news.ScreenNews
@@
-    val newsConsumer = mockk<(List<ProductNavigation>) -> Unit> {
+    val newsConsumer = mockk<(List<ScreenNews>) -> Unit> {
@@
-    val feature = ProductFeature(ProductActor(ProductParams(id = MUG_ID), products))
+    val orders = mockk<OrderStorage> {
+        justRun { addOrder(any()) }
+    }
+    val actor = ProductActor(
+        params = ProductParams(id = MUG_ID),
+        products = products,
+        orders = orders,
+    )
+    val feature = ProductFeature(actor)
@@
                     .value shouldBe expectedState
             }
         }
     }
+
+    given(name = "заказаны две штуки") {
+        `when` {
+            runTest {
+                feature.test(this) { news ->
+                    accept(ProductAction.Increase)
+                    advanceUntilIdle()
+                    accept(ProductAction.Order)
+                    advanceUntilIdle()
+                    newsConsumer(news)
+                }
+            }
+            then {
+                verifySequence { orders.addOrder(makeMugOrder()) }
+                verifySequence { newsConsumer(listOf(ProductEvent.Ordered)) }
+                feature.state
+                    .value shouldBe ProductState(quantity = 2)
+            }
+        }
+    }
```

**Изменить `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogTestComponent.kt`:**
```diff
@@
+import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
 import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage
@@
             products: ProductStorage,
+            @BindsInstance
+            orders: OrderStorage,
```

**Изменить `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogScreensSpecData.kt`:**
```diff
@@
+import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
 import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel
@@
 const val INCREASE_TEXT = "+"
+const val ORDER_TEXT = "Заказать"
+const val ORDERED_TEXT = "Заказ оформлен"
@@
         description = MUG_DESCRIPTION,
     )
 }
+
+fun makeMugOrder(): OrderModel {
+    return OrderModel(productName = MUG_NAME, quantity = 1)
+}
```

**Изменить `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogScreensSpec.kt`:**
```diff
@@
+import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
 import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage
@@
 import io.mockk.every
+import io.mockk.justRun
 import io.mockk.mockk
+import io.mockk.verifySequence
@@
+    val orders = mockk<OrderStorage> {
+        justRun { addOrder(any()) }
+    }
     val component = DaggerCatalogTestComponent.factory()
-        .create(products)
+        .create(products, orders)
@@
+    given(name = "товар заказан на карточке") {
+        `when` {
+            runComposeUiTest {
+                setContent { StrataNavHost(holder) }
+                onNodeWithText(MUG_NAME).performClick()
+                waitForIdle()
+                onNodeWithText(ORDER_TEXT).performClick()
+                waitForIdle()
+                then {
+                    onNodeWithText(ORDERED_TEXT).assertExists()
+                    onNodeWithText(MUG_DESCRIPTION).assertExists()
+                    verifySequence { orders.addOrder(makeMugOrder()) }
+                }
+            }
+        }
+    }
+
     given(name = "«Назад» нажато на карточке") {
```

- [x] 2. Минимальный код: запись заказа, событие и кнопка

**Изменить `sample/dagger/catalog/build.gradle.kts`:**
```diff
@@
+            implementation(projects.sample.dagger.orderStorageApi)
             implementation(projects.sample.dagger.productsApi)
```

**Создать `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/view/model/ProductEvent.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.product.view.model

import io.github.nakulov.strata.screen.news.ViewNews

internal sealed interface ProductEvent : ViewNews {

    data object Ordered : ProductEvent
}
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/model/ProductAction.kt`:**
```diff
@@
+    data object Order : ProductAction, Wish
+
     data object Close : ProductAction, Wish
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/model/ProductEffect.kt`:**
```diff
@@
+    data object Ordered : ProductEffect
+
     data object Closed : ProductEffect
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/ProductActor.kt`:**
```diff
@@
+import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
+import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
 import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage
+import kotlinx.coroutines.flow.Flow
@@
-// Dagger собирает части из двух мест: params — данные этого экрана, products — зависимость приложения.
+// Dagger собирает части из двух мест: params — данные этого экрана, хранилища — зависимости приложения.
@@
     private val products: ProductStorage,
+    private val orders: OrderStorage,
@@
+        on<ProductAction.Order>(Strategy.Sequential, errorFunction = { _ -> null }) { _, state ->
+            order(state.quantity)
+        }
         on<ProductAction.Close>(Strategy.Sequential, errorFunction = { _ -> null }) { _, _ ->
             flowOf(ProductEffect.Closed)
         }
     }
+
+    private fun order(quantity: Int): Flow<ProductEffect> {
+        val product = products.getProduct(params.id)
+        orders.addOrder(OrderModel(productName = product.name, quantity = quantity))
+        return flowOf(ProductEffect.Ordered)
+    }
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/ProductFeature.kt`:**
```diff
@@
 import io.github.nakulov.strata.sample.dagger.catalog.product.router.ProductNavigation
+import io.github.nakulov.strata.sample.dagger.catalog.product.view.model.ProductEvent
+import io.github.nakulov.strata.screen.news.ScreenNews
@@
-) : Feature<ProductAction, ProductState, ProductEffect, ProductNavigation>(
+) : Feature<ProductAction, ProductState, ProductEffect, ScreenNews>(
@@
+            is ProductEffect.Ordered -> state
             is ProductEffect.Closed -> state
@@
+    postProcessor = { _, effect ->
+        when (effect) {
+            is ProductEffect.Ordered -> listOf(Reaction.Out(news = ProductEvent.Ordered))
+            else -> emptyList()
+        }
+    },
     saver = ProductSaver(),
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/view/ProductActions.kt`:**
```diff
@@
+    fun order()
+
     fun close()
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/view/ProductView.kt`:**
```diff
@@
+import androidx.compose.material3.Button
 import androidx.compose.material3.ExperimentalMaterial3Api
 import androidx.compose.material3.Scaffold
+import androidx.compose.material3.SnackbarHost
+import androidx.compose.material3.SnackbarHostState
@@
+import io.github.nakulov.strata.sample.dagger.catalog.product.view.model.ProductEvent
 import io.github.nakulov.strata.sample.dagger.catalog.product.view.model.ProductViewState
-import io.github.nakulov.strata.screen.news.NoEvents
@@
 private const val INCREASE = "+"
+private const val ORDER = "Заказать"
+private const val ORDERED = "Заказ оформлен"
@@
-@Inject constructor() : StrataView<ProductViewState, NoEvents, ProductActions>() {
+@Inject constructor() : StrataView<ProductViewState, ProductEvent, ProductActions>() {
+
+    private val snackbars = SnackbarHostState()
@@
                 )
             },
+            snackbarHost = { SnackbarHost(snackbars) },
@@
                 Quantity(state, actions)
+                Button(onClick = { actions.order() }) { Text(text = ORDER) }
             }
         }
     }
 
+    override suspend fun onEvent(event: ProductEvent) {
+        when (event) {
+            is ProductEvent.Ordered -> snackbars.showSnackbar(message = ORDERED)
+        }
+    }
+
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/viewmodel/ProductViewModel.kt`:**
```diff
@@
+import io.github.nakulov.strata.sample.dagger.catalog.product.view.model.ProductEvent
 import io.github.nakulov.strata.sample.dagger.catalog.product.view.model.ProductViewState
-import io.github.nakulov.strata.screen.news.NoEvents
@@
-) : StrataViewModel<ProductViewState, NoEvents, ProductActions, ProductRouter>(
+) : StrataViewModel<ProductViewState, ProductEvent, ProductActions, ProductRouter>(
@@
-    eventClass = NoEvents::class,
+    eventClass = ProductEvent::class,
@@
+    override fun order() {
+        feature.accept(ProductAction.Order)
+    }
+
     override fun close() {
```

- [x] 3. Запустить `./gradlew :sample:dagger:catalog:desktopTest --tests '*Product*Spec*' --tests '*CatalogScreensSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:dagger:catalog:check` — `BUILD SUCCESSFUL`; падение — имя правила detekt или порог покрытия
- [x] 5. Коммит — тест и код вместе: «Товар заказывают с карточки»

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: заказ попал в `OrderStorage`, показан «Заказ оформлен»
- [x] Крайние случаи обработаны: после заказа карточка остаётся открытой, количество не меняется

## PR 10: каталог открывает заказы по контракту
**Объём:** `orders-api`, экран `main` в модуле `catalog`, `settings.gradle.kts`; 18 файлов

### Задача 12: Контракт истории заказов
- Создать: модуль `sample/dagger/orders-api` — контракт истории заказов
- Изменить: `settings.gradle.kts`, `sample/dagger/catalog/build.gradle.kts` — новый модуль и зависимость от него
- Изменить: фича, Router, View и ViewModel каталога — кнопка «Заказы»
- Изменить: `CatalogFeatureSpec.kt`, `CatalogRouterSpec.kt`, `CatalogTestComponent.kt`, `CatalogScreensSpec.kt`, `CatalogScreensSpecData.kt`

Порядок — как у нового кода: тест обращается к новым типам и на старом коде не компилируется.

- [x] 1. Тест: оба перехода в фиче и в Router, нажатие «Заказы» на экране

**Изменить `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/feature/catalog/CatalogFeatureSpec.kt`:**
```diff
@@
+import io.github.nakulov.kotestkit.case
 import io.github.nakulov.kotestkit.then
 import io.github.nakulov.kotestkit.`when`
+import io.github.nakulov.kotestkit.withGivens
@@
-    given(name = "открыт товар") {
+    withGivens(
+        nameFn = { case -> "переход: ${case.arg1}" },
+        case(arg1 = CatalogAction.OpenProduct(id = 2), arg2 = CatalogNavigation.OpenProduct(id = 2)),
+        case(arg1 = CatalogAction.OpenOrders, arg2 = CatalogNavigation.OpenOrders),
+    ) { action, navigation ->
         `when` {
             runTest {
                 feature.test(this) { news ->
-                    accept(CatalogAction.OpenProduct(id = 2))
+                    accept(action)
@@
-                verifySequence { newsConsumer(listOf(CatalogNavigation.OpenProduct(id = 2))) }
+                verifySequence { newsConsumer(listOf(navigation)) }
```

**Заменить целиком `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/router/CatalogRouterSpec.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.main.router

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.sample.dagger.catalog.product.router.ProductRoute
import io.github.nakulov.strata.sample.dagger.orders.api.OrdersContract
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk

class CatalogRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val ordersRoute = mockk<Route>()
    val orders = mockk<OrdersContract> {
        every { createRoute(Unit) } returns ordersRoute
    }
    val navigator = RecordingNavigator()
    val router = CatalogRouter(
        navigator = navigator,
        orders = orders,
        logger = mockk<StrataScreenLogger>(),
    )

    withGivens(
        nameFn = { case -> "новость: ${case.arg1}" },
        case(arg1 = CatalogNavigation.OpenProduct(id = 2), arg2 = ProductRoute(id = 2)),
        case(arg1 = CatalogNavigation.OpenOrders, arg2 = ordersRoute),
    ) { news, route ->
        `when` {
            router.onNavigation(news)
            then {
                navigator.commands shouldBe listOf(NavigationCommand.Push(route = route))
            }
        }
    }
})
```

**Изменить `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogTestComponent.kt`:**
```diff
@@
 import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
+import io.github.nakulov.strata.sample.dagger.orders.api.OrdersContract
@@
             orders: OrderStorage,
+            @BindsInstance
+            contract: OrdersContract,
```

**Изменить `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogScreensSpecData.kt`:**
```diff
@@
 const val ORDERED_TEXT = "Заказ оформлен"
+const val ORDERS_TEXT = "Заказы"
```

**Изменить `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogScreensSpec.kt`:**
```diff
@@
 import io.github.nakulov.strata.sample.dagger.catalog.main.router.CatalogRoute
+import io.github.nakulov.strata.sample.dagger.catalog.product.router.ProductRoute
 import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
+import io.github.nakulov.strata.sample.dagger.orders.api.OrdersContract
@@
+    // Экрана заказов в этом модуле нет: контракт теста ведёт на карточку, по ней виден переход.
+    val contract = mockk<OrdersContract> {
+        every { createRoute(Unit) } returns ProductRoute(id = MUG_ID)
+    }
     val component = DaggerCatalogTestComponent.factory()
-        .create(products, orders)
+        .create(
+            products,
+            orders,
+            contract,
+        )
@@
+    given(name = "«Заказы» нажаты в каталоге") {
+        `when` {
+            runComposeUiTest {
+                setContent { StrataNavHost(holder) }
+                onNodeWithText(ORDERS_TEXT).performClick()
+                waitForIdle()
+                then {
+                    onNodeWithText(MUG_DESCRIPTION).assertExists()
+                }
+            }
+        }
+    }
+
     given(name = "количество меняли на карточке") {
```

- [x] 2. Минимальный код: модуль контракта и кнопка в каталоге

**Изменить `settings.gradle.kts`:**
```diff
@@
 include(":sample:dagger:orders")
+include(":sample:dagger:orders-api")
```

**Создать `sample/dagger/orders-api/build.gradle.kts`:**
```kotlin
plugins {
    alias(libs.plugins.strata.sample.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Контракт наследует базу навигации: вызывающий видит её через api этого модуля.
            api(projects.strataNavigation)
        }
    }
}

// Порог — замер (KT-TEST-7): в модуле только интерфейс, спек нет.
standards {
    coverageMinBound = 0
}
```

**Создать `sample/dagger/orders-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/orders/api/OrdersContract.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.orders.api

import io.github.nakulov.strata.navigation.contract.ScreenContract

/** Открытие истории заказов из другого модуля: сам маршрут — `internal` в `sample:dagger:orders`. */
fun interface OrdersContract : ScreenContract<Unit>
```

**Изменить `sample/dagger/catalog/build.gradle.kts`:**
```diff
@@
+            implementation(projects.sample.dagger.ordersApi)
             implementation(projects.sample.dagger.productsApi)
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/feature/catalog/model/CatalogAction.kt`:**
```diff
@@
     ) : CatalogAction,
         Wish
+
+    data object OpenOrders : CatalogAction, Wish
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/feature/catalog/model/CatalogEffect.kt`:**
```diff
@@
         val id: Long,
     ) : CatalogEffect
+
+    data object OrdersOpened : CatalogEffect
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/feature/catalog/CatalogActor.kt`:**
```diff
@@
             flowOf(CatalogEffect.ProductOpened(id = action.id))
         }
+        on<CatalogAction.OpenOrders>(Strategy.Sequential, errorFunction = { _ -> null }) { _, _ ->
+            flowOf(CatalogEffect.OrdersOpened)
+        }
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/feature/catalog/CatalogFeature.kt`:**
```diff
@@
             is CatalogEffect.ProductOpened -> state
+            is CatalogEffect.OrdersOpened -> state
@@
             is CatalogEffect.ProductOpened -> listOf(Reaction.Out(news = CatalogNavigation.OpenProduct(id = effect.id)))
+            is CatalogEffect.OrdersOpened -> listOf(Reaction.Out(news = CatalogNavigation.OpenOrders))
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/router/CatalogNavigation.kt`:**
```diff
@@
         val id: Long,
     ) : CatalogNavigation
+
+    data object OpenOrders : CatalogNavigation
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/router/CatalogRouter.kt`:**
```diff
@@
 import io.github.nakulov.strata.navigation.command.NavigationCommand
+import io.github.nakulov.strata.navigation.contract.createRoute
@@
 import io.github.nakulov.strata.sample.dagger.catalog.product.router.ProductRoute
+import io.github.nakulov.strata.sample.dagger.orders.api.OrdersContract
@@
+// Карточка — экран этого модуля, её маршрут виден; заказы — другой модуль, их маршрут даёт контракт.
 internal class CatalogRouter
@@
     private val navigator: Navigator,
+    private val orders: OrdersContract,
@@
                 navigator.execute(NavigationCommand.Push(route = ProductRoute(id = news.id)))
+
+            is CatalogNavigation.OpenOrders -> navigator.execute(NavigationCommand.Push(route = orders.createRoute()))
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/view/CatalogActions.kt`:**
```diff
@@
     fun openProduct(id: Long)
+
+    fun openOrders()
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/view/CatalogView.kt`:**
```diff
@@
 import androidx.compose.material3.Text
+import androidx.compose.material3.TextButton
 import androidx.compose.material3.TopAppBar
@@
+private const val ORDERS = "Заказы"
 private const val TITLE = "Каталог"
@@
-        Scaffold(topBar = { TopAppBar(title = { Text(text = TITLE) }) }) { padding ->
+        Scaffold(
+            topBar = {
+                TopAppBar(
+                    title = { Text(text = TITLE) },
+                    actions = { TextButton(onClick = { actions.openOrders() }) { Text(text = ORDERS) } },
+                )
+            },
+        ) { padding ->
```

**Изменить `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/viewmodel/CatalogViewModel.kt`:**
```diff
@@
         feature.accept(CatalogAction.OpenProduct(id = id))
     }
+
+    override fun openOrders() {
+        feature.accept(CatalogAction.OpenOrders)
+    }
```

- [x] 3. Запустить `./gradlew :sample:dagger:catalog:desktopTest --tests '*Catalog*Spec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:dagger:catalog:check :sample:dagger:orders-api:check` — `BUILD SUCCESSFUL`; падение — имя правила detekt или порог покрытия
- [x] 5. Коммит — тест и код вместе: «Каталог открывает заказы по контракту»

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: «Заказы» открывают маршрут, который дал контракт
- [x] Крайние случаи обработаны: `catalog` не зависит от `orders`, только от `orders-api`

## PR 11: магазин запускается на desktop
**Объём:** `createOrdersContract()` в `orders`, модуль `app-desktop`, `settings.gradle.kts`; 11 файлов

### Задача 13: Реализация контракта
- Создать: `CreateOrdersContract.kt` — контракт ведёт на маршрут истории
- Изменить: `sample/dagger/orders/build.gradle.kts` — зависимость от `orders-api`
- Создать: `CreateOrdersContractSpec.kt`

- [x] 1. Тест: контракт отдаёт `OrdersRoute`

**Создать `sample/dagger/orders/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/orders/CreateOrdersContractSpec.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.orders

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.navigation.contract.createRoute
import io.github.nakulov.strata.sample.dagger.orders.main.router.OrdersRoute
import io.kotest.core.spec.style.BehaviorSpec

class CreateOrdersContractSpec : BehaviorSpec({
    shouldReturnTest(expected = OrdersRoute, options = TestOptions(name = "контракт ведёт на историю заказов")) {
        createOrdersContract().createRoute()
    }
})
```

- [x] 2. Минимальный код: функция контракта

**Изменить `sample/dagger/orders/build.gradle.kts`:**
```diff
@@
             implementation(projects.sample.dagger.orderStorageApi)
+            // OrdersContract — в сигнатуре createOrdersContract().
+            api(projects.sample.dagger.ordersApi)
```

**Создать `sample/dagger/orders/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/orders/CreateOrdersContract.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.orders

import io.github.nakulov.strata.sample.dagger.orders.api.OrdersContract
import io.github.nakulov.strata.sample.dagger.orders.main.router.OrdersRoute

/** Контракт истории заказов: приложение кладёт его в граф, а получает его модуль, который открывает заказы. */
fun createOrdersContract(): OrdersContract {
    return OrdersContract { _ -> OrdersRoute }
}
```

- [x] 3. Запустить `./gradlew :sample:dagger:orders:desktopTest --tests '*CreateOrdersContractSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:dagger:orders:check` — `BUILD SUCCESSFUL`; падение — имя правила detekt или порог покрытия
- [x] 5. Коммит — тест и код вместе: «Контракт ведёт на историю заказов»

### Задача 14: Приложение для desktop
- Создать: модуль `sample/dagger/app-desktop` — окно магазина на `AppComponent`
- Изменить: `settings.gradle.kts` — новый модуль
- Создать: `ShopAppSpec.kt`, `ShopAppSpecData.kt` — пути пользователя на настоящем графе

- [x] 1. Тест: карточка и «Назад», пустые «Заказы», «Чайник × 3»

**Создать `sample/dagger/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/ShopAppSpec.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.app.desktop

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec

// Граф настоящий: проверяется, что приложение собрало экраны, хранилища и контракт вместе.
@OptIn(ExperimentalTestApi::class)
class ShopAppSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val component = DaggerAppComponent.create()

    given(name = "карточка открыта и закрыта") {
        `when` {
            runComposeUiTest {
                setContent { ShopApp(component) }
                onNodeWithText(KETTLE_TEXT).performClick()
                waitForIdle()
                onNodeWithText(ORDER_TEXT).assertExists()
                onNodeWithText(BACK_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(ORDER_TEXT).assertDoesNotExist()
                    onNodeWithText(CATALOG_TITLE).assertExists()
                }
            }
        }
    }

    given(name = "«Заказы» открыты до первого заказа") {
        `when` {
            runComposeUiTest {
                setContent { ShopApp(component) }
                onNodeWithText(ORDERS_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(NO_ORDERS_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "заказаны три чайника") {
        `when` {
            runComposeUiTest {
                setContent { ShopApp(component) }
                onNodeWithText(KETTLE_TEXT).performClick()
                waitForIdle()
                onNodeWithText(INCREASE_TEXT).performClick()
                onNodeWithText(INCREASE_TEXT).performClick()
                onNodeWithText(ORDER_TEXT).performClick()
                onNodeWithText(BACK_TEXT).performClick()
                waitForIdle()
                onNodeWithText(ORDERS_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(THREE_KETTLES_TEXT).assertExists()
                }
            }
        }
    }
})
```

**Создать `sample/dagger/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/ShopAppSpecData.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.app.desktop

const val BACK_TEXT = "Назад"
const val CATALOG_TITLE = "Каталог"
const val INCREASE_TEXT = "+"
const val KETTLE_TEXT = "Чайник"
const val NO_ORDERS_TEXT = "Заказов пока нет"
const val ORDER_TEXT = "Заказать"
const val ORDERS_TEXT = "Заказы"
const val THREE_KETTLES_TEXT = "Чайник × 3"
```

- [x] 2. Минимальный код: граф приложения и окно

**Изменить `settings.gradle.kts`:**
```diff
@@
+include(":sample:dagger:app-desktop")
 include(":sample:dagger:catalog")
```

**Создать `sample/dagger/app-desktop/build.gradle.kts`:**
```kotlin
plugins {
    alias(libs.plugins.strata.sample.desktop)
    alias(libs.plugins.strata.generated)
    alias(libs.plugins.strata.dagger.app)
}

dependencies {
    implementation(projects.strataNavigation)
    implementation(projects.sample.dagger.catalog)
    implementation(projects.sample.dagger.orders)
    implementation(projects.sample.dagger.orderStorage)
    implementation(projects.sample.dagger.products)
    implementation(compose.desktop.currentOs)
    implementation(libs.kotlinx.coroutines.swing)
    testImplementation(libs.compose.ui.test)
}

compose.desktop {
    application {
        mainClass = "io.github.nakulov.strata.sample.dagger.app.desktop.MainKt"
    }
}

// Порог — замер (KT-TEST-7): поднимается, не снижается.
standards {
    coverageMinBound = 100
}

kover {
    reports {
        filters {
            excludes {
                // Точка входа: application { } держит поток до закрытия окна, в тестах её не вызвать.
                classes(
                    "io.github.nakulov.strata.sample.dagger.app.desktop.MainKt",
                    "io.github.nakulov.strata.sample.dagger.app.desktop.MainKt\$*",
                    "io.github.nakulov.strata.sample.dagger.app.desktop.ComposableSingletons\$MainKt",
                )
            }
        }
    }
}
```

**Создать `sample/dagger/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/OrdersContractModule.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.app.desktop

import dagger.Module
import dagger.Provides
import io.github.nakulov.strata.sample.dagger.orders.api.OrdersContract
import io.github.nakulov.strata.sample.dagger.orders.createOrdersContract

// Временно, до задачи #274: пока контракт в граф кладёт каждое приложение само.
@Module
internal object OrdersContractModule {

    @Provides
    fun provideOrdersContract(): OrdersContract {
        return createOrdersContract()
    }
}
```

**Создать `sample/dagger/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/AppComponent.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.app.desktop

import dagger.Component
import io.github.nakulov.strata.dagger.app.StrataApp
import io.github.nakulov.strata.dagger.stack.MainStack
import io.github.nakulov.strata.dagger.stack.StackFactory
import io.github.nakulov.strata.sample.dagger.order.storage.OrderStorageModule
import io.github.nakulov.strata.sample.dagger.products.ProductsModule
import javax.inject.Singleton

@StrataApp
@Singleton
@Component(
    modules = [
        StrataAppModule::class,
        OrderStorageModule::class,
        OrdersContractModule::class,
        ProductsModule::class,
    ],
)
internal interface AppComponent {

    fun mainStack(): StackFactory<MainStack>
}
```

**Создать `sample/dagger/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/ShopApp.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.app.desktop

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.host.rememberNavigationHolder
import io.github.nakulov.strata.sample.dagger.catalog.main.router.CatalogRoute

// Содержимое окна магазина. Каждый create() даёт новый стек, поэтому экраны окна помнит remember.
@Composable
internal fun ShopApp(component: AppComponent) {
    val screens = remember {
        component.mainStack()
            .create()
            .screens
    }
    StrataNavHost(rememberNavigationHolder(screens, CatalogRoute))
}
```

**Создать `sample/dagger/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/Main.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.app.desktop

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

private const val WINDOW_TITLE = "Strata Dagger"

// Компонент — один на приложение, поэтому создаётся до окна.
fun main() {
    val component = DaggerAppComponent.create()
    application {
        Window(onCloseRequest = { exitApplication() }, title = WINDOW_TITLE) {
            ShopApp(component)
        }
    }
}
```

- [x] 3. Запустить `./gradlew :sample:dagger:app-desktop:test --tests '*ShopAppSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:dagger:app-desktop:check` — `BUILD SUCCESSFUL`; падение — имя правила detekt или порог покрытия
- [x] 5. Коммит — тест и код вместе: «Магазин на Dagger для desktop»

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: три пути пользователя проходят на настоящем `AppComponent`
- [x] Граф собран с `ProductsModule` и `OrderStorageModule`: хранилищам хватает библиотеки Dagger без процессора
- [x] Крайние случаи обработаны: «Заказы» до первого заказа показывают «Заказов пока нет»

## PR 12: магазин запускается на Android
**Объём:** модули `launch` и `app-android`, `settings.gradle.kts`, два README; 19 файлов

### Задача 15: Пустые части Activity
- Создать: модуль `sample/dagger/launch` — фича, View и ViewModel для `LaunchActivity`
- Изменить: `settings.gradle.kts` — новый модуль
- Создать: `LaunchViewSpec.kt`, `LaunchViewSpecData.kt`

- [x] 1. Тест: View рисует стек экранов

**Создать `sample/dagger/launch/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/launch/main/view/LaunchViewSpec.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.launch.main.view

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.sample.dagger.launch.main.feature.launch.LaunchFeature
import io.github.nakulov.strata.sample.dagger.launch.main.viewmodel.LaunchViewModel
import io.kotest.core.spec.style.BehaviorSpec

@OptIn(ExperimentalTestApi::class)
class LaunchViewSpec : BehaviorSpec({
    given(name = "Activity показана") {
        val viewModel = LaunchViewModel(LaunchFeature())
        val state = viewModel.viewState
            .value
        val view = LaunchView(makeStackSlot())
        `when` {
            runComposeUiTest {
                setContent { view.Content(state, viewModel.actions) }
                then {
                    onNodeWithText(STACK_TEXT).assertExists()
                }
            }
        }
    }
})
```

**Создать `sample/dagger/launch/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/launch/main/view/LaunchViewSpecData.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.launch.main.view

import androidx.compose.foundation.text.BasicText
import io.github.nakulov.strata.screen.view.StackSlot

const val STACK_TEXT = "стек экранов"

// Своя реализация, а не мок: composable-функцию мок не рисует (TEST-1).
fun makeStackSlot(): StackSlot {
    return StackSlot { modifier -> BasicText(text = STACK_TEXT, modifier = modifier) }
}
```

- [x] 2. Минимальный код: модуль и пустые части

**Изменить `settings.gradle.kts`:**
```diff
@@
 include(":sample:dagger:catalog")
+include(":sample:dagger:launch")
```

**Создать `sample/dagger/launch/build.gradle.kts`:**
```kotlin
plugins {
    alias(libs.plugins.strata.sample.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Базовые классы частей — в API модуля: приложение собирает их в своей Activity.
            api(projects.strataCore)
            api(projects.strataScreen)
            implementation(libs.compose.foundation)
        }
        // UI-тесты Compose — только на десктопе: Android host-тестам нужен Robolectric.
        getByName(/* name = */ "desktopTest").dependencies {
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

**Создать `sample/dagger/launch/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/launch/main/feature/launch/model/LaunchAction.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.launch.main.feature.launch.model

import io.github.nakulov.strata.core.action.Action

// Действий нет: Activity только открывает стек экранов.
sealed interface LaunchAction : Action
```

**Создать `sample/dagger/launch/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/launch/main/feature/launch/model/LaunchState.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.launch.main.feature.launch.model

data object LaunchState
```

**Создать `sample/dagger/launch/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/launch/main/feature/launch/LaunchActor.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.launch.main.feature.launch

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.sample.dagger.launch.main.feature.launch.model.LaunchAction
import io.github.nakulov.strata.sample.dagger.launch.main.feature.launch.model.LaunchState

// Обработчиков нет, потому что нет действий.
internal class LaunchActor : Actor<LaunchAction, LaunchState, LaunchAction>()
```

**Создать `sample/dagger/launch/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/launch/main/feature/launch/LaunchFeature.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.launch.main.feature.launch

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.sample.dagger.launch.main.feature.launch.model.LaunchAction
import io.github.nakulov.strata.sample.dagger.launch.main.feature.launch.model.LaunchState
import io.github.nakulov.strata.screen.news.NoNavigation

// Пустая: своей логики у Activity магазина нет, всё содержимое — на экранах стека.
class LaunchFeature :
    Feature<LaunchAction, LaunchState, LaunchAction, NoNavigation>(
        initialState = LaunchState,
        actor = LaunchActor(),
        reducer = { state, _ -> state },
    )
```

**Создать `sample/dagger/launch/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/launch/main/view/model/LaunchViewState.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.launch.main.view.model

import io.github.nakulov.strata.screen.view.ViewState

data object LaunchViewState : ViewState
```

**Создать `sample/dagger/launch/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/launch/main/view/LaunchView.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.launch.main.view

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.nakulov.strata.sample.dagger.launch.main.view.model.LaunchViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StackSlot
import io.github.nakulov.strata.screen.view.StrataView

// Рисует только стек: всё содержимое — на экранах.
class LaunchView(
    private val stack: StackSlot,
) : StrataView<LaunchViewState, NoEvents, NoActions>() {

    @Composable
    override fun Content(state: LaunchViewState, actions: NoActions) {
        stack.Content(modifier = Modifier.fillMaxSize())
    }
}
```

**Создать `sample/dagger/launch/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/launch/main/viewmodel/LaunchViewModel.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.launch.main.viewmodel

import io.github.nakulov.strata.sample.dagger.launch.main.feature.launch.LaunchFeature
import io.github.nakulov.strata.sample.dagger.launch.main.view.model.LaunchViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

class LaunchViewModel(
    feature: LaunchFeature,
) : StrataViewModel<LaunchViewState, NoEvents, NoActions, NoNavigationRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
) {

    override val viewState: StateFlow<LaunchViewState> = viewStateOf(feature) { _ -> LaunchViewState }

    override val actions: NoActions = NoActions
}
```

- [x] 3. Запустить `./gradlew :sample:dagger:launch:desktopTest --tests '*LaunchViewSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:dagger:launch:check` — `BUILD SUCCESSFUL`; падение — имя правила detekt или порог покрытия
- [x] 5. Коммит — тест и код вместе: «Пустые части Activity магазина»

### Задача 16: Приложение для Android
- Создать: модуль `sample/dagger/app-android` — `ShopApplication` с графом и `LaunchActivity`
- Изменить: `settings.gradle.kts` — новый модуль

- [x] 1. Тест: не применим — в модуле только сборка частей: экраны проверены в своих модулях, граф с теми же модулями Dagger — в `ShopAppSpec`; на устройстве — «После завершения»
- [x] 2. Код: граф, Application и Activity

**Изменить `settings.gradle.kts`:**
```diff
@@
+include(":sample:dagger:app-android")
 include(":sample:dagger:app-desktop")
```

**Создать `sample/dagger/app-android/build.gradle.kts`:**
```kotlin
plugins {
    alias(libs.plugins.strata.sample.android)
    alias(libs.plugins.strata.generated)
    alias(libs.plugins.strata.dagger.app)
}

dependencies {
    implementation(projects.strataNavigation)
    implementation(projects.strataScreen)
    implementation(projects.sample.dagger.catalog)
    implementation(projects.sample.dagger.launch)
    implementation(projects.sample.dagger.orders)
    implementation(projects.sample.dagger.orderStorage)
    implementation(projects.sample.dagger.products)
    implementation(libs.androidx.activity.compose)
}

// Порог — замер (KT-TEST-7): тестов в модуле нет.
standards {
    coverageMinBound = 0
}
```

**Создать `sample/dagger/app-android/src/main/AndroidManifest.xml`:**
```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <!-- Без панели темы: верхнюю панель рисует каждый экран. -->
    <application
        android:name=".ShopApplication"
        android:label="Strata Dagger"
        android:theme="@android:style/Theme.Material.Light.NoActionBar">
        <activity
            android:name=".LaunchActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

**Создать `sample/dagger/app-android/src/main/kotlin/io/github/nakulov/strata/sample/dagger/app/android/OrdersContractModule.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.app.android

import dagger.Module
import dagger.Provides
import io.github.nakulov.strata.sample.dagger.orders.api.OrdersContract
import io.github.nakulov.strata.sample.dagger.orders.createOrdersContract

// Временно, до задачи #274: пока контракт в граф кладёт каждое приложение само.
@Module
internal object OrdersContractModule {

    @Provides
    fun provideOrdersContract(): OrdersContract {
        return createOrdersContract()
    }
}
```

**Создать `sample/dagger/app-android/src/main/kotlin/io/github/nakulov/strata/sample/dagger/app/android/AppComponent.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.app.android

import dagger.Component
import io.github.nakulov.strata.dagger.app.StrataApp
import io.github.nakulov.strata.dagger.stack.MainStack
import io.github.nakulov.strata.dagger.stack.StackFactory
import io.github.nakulov.strata.sample.dagger.order.storage.OrderStorageModule
import io.github.nakulov.strata.sample.dagger.products.ProductsModule
import javax.inject.Singleton

@StrataApp
@Singleton
@Component(
    modules = [
        StrataAppModule::class,
        OrderStorageModule::class,
        OrdersContractModule::class,
        ProductsModule::class,
    ],
)
internal interface AppComponent {

    fun mainStack(): StackFactory<MainStack>
}
```

**Создать `sample/dagger/app-android/src/main/kotlin/io/github/nakulov/strata/sample/dagger/app/android/ShopApplication.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.app.android

import android.app.Application

// Компонент — один на приложение, поэтому живёт здесь, а не в Activity: её пересоздаёт поворот.
class ShopApplication : Application() {

    internal val component: AppComponent by lazy { DaggerAppComponent.create() }
}
```

**Создать `sample/dagger/app-android/src/main/kotlin/io/github/nakulov/strata/sample/dagger/app/android/LaunchActivity.kt`:**
```kotlin
package io.github.nakulov.strata.sample.dagger.app.android

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.sample.dagger.catalog.main.router.CatalogRoute
import io.github.nakulov.strata.sample.dagger.launch.main.feature.launch.LaunchFeature
import io.github.nakulov.strata.sample.dagger.launch.main.view.LaunchView
import io.github.nakulov.strata.sample.dagger.launch.main.view.model.LaunchViewState
import io.github.nakulov.strata.sample.dagger.launch.main.viewmodel.LaunchViewModel
import io.github.nakulov.strata.screen.host.ActivityCloser
import io.github.nakulov.strata.screen.host.StrataActivity
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StackSlot
import io.github.nakulov.strata.screen.view.StrataView

// Только открывает стек. Экраны собирает Dagger, а свои части — руками, до задачи #277.
class LaunchActivity :
    StrataActivity<LaunchViewState, NoEvents, NoActions, NoNavigationRouter, LaunchViewModel>(
        viewModelClass = LaunchViewModel::class,
    ) {

    // by lazy: Application у Activity появляется после конструктора.
    override val screens: Screens by lazy {
        (application as ShopApplication).component
            .mainStack()
            .create()
            .screens
    }

    override val startRoute: Route = CatalogRoute

    override fun createViewModel(): LaunchViewModel {
        return LaunchViewModel(LaunchFeature())
    }

    override fun createRouter(
        holder: NavigationHolder,
        closer: ActivityCloser,
        logger: StrataScreenLogger,
    ): NoNavigationRouter {
        return NoNavigationRouter(logger)
    }

    override fun createView(stack: StackSlot): StrataView<LaunchViewState, NoEvents, NoActions> {
        return LaunchView(stack)
    }
}
```

- [x] 3. Запустить `./gradlew :sample:dagger:app-android:check :sample:dagger:app-android:assembleDebug` — `BUILD SUCCESSFUL`; падение — имя правила detekt, Android lint или ошибка графа Dagger
- [x] 4. Коммит: «Магазин на Dagger для Android»

### Задача 17: Магазин в README
- Изменить: `README.md:54` — что это за пример, как запустить, что теряется после убийства процесса
- Изменить: `strata-dagger/README.md:13` — ссылка на магазин

- [x] 1. Тест: не применим — текст
- [x] 2. Текст в двух README

**Изменить `README.md`:**
```diff
@@
 Отключить правило — своим конфигом detekt: набор `strata`, правила `FeatureOnlyPassesParts` и `SingleActionMarker`.
 
+## Магазин на Dagger
+
+Пример `strata-dagger` — в `sample/dagger`: каталог, карточка товара и история заказов. Экраны общие для Android и
+desktop, у каждого приложения свой `AppComponent`.
+
+- desktop — `./gradlew :sample:dagger:app-desktop:run`
+- Android — `./gradlew :sample:dagger:app-android:installDebug`, приложение «Strata Dagger»
+
+На что смотреть:
+
+- карточка пишет заказ в `OrderStorage`, история читает его: модули не знают друг о друге, хранилище им даёт Dagger;
+- каталог открывает заказы через `OrdersContract`, а карточка получает номер товара через `ProductParams`;
+- после поворота на месте всё, после убийства процесса — открытые экраны и количество на карточке. Заказы лежат в
+  памяти, поэтому пропадают.
+
```

**Изменить `strata-dagger/README.md`:**
```diff
@@
 `searchEntry` → `SearchEntryModule`.
 
+Рабочий пример на Android и desktop — магазин в `sample/dagger`, как его запустить — в
+[README репозитория](../README.md#магазин-на-dagger).
+
```

- [x] 3. Коммит: «Магазин на Dagger описан в README»

### Приёмка
- [ ] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: `app-android` собирается со своим `AppComponent`
- [ ] Крайние случаи обработаны: компонент живёт в `ShopApplication`, поэтому поворот не создаёт новое хранилище заказов
- [ ] Критерии цели из «Обзора»:
  - [ ] магазин запускается на desktop и собирается для Android, экраны общие
  - [ ] три пути пользователя проходят в `ShopAppSpec` на настоящем `AppComponent`
  - [ ] `./gradlew build` зелёный
  - [ ] поворот и убийство процесса на Android, сборка с `-Pstrata.useArtifacts` — переданы пользователю в «После завершения»
- [ ] Документация: `README.md` и `strata-dagger/README.md` обновлены

## Открыто
- Нет.

## После завершения
- Проверка на desktop: `./gradlew :sample:dagger:app-desktop:run` — открывается окно «Strata Dagger» с каталогом; «Чайник» → «Заказать» → «Назад» → «Заказы» — «Чайник × 1».
- Проверка на Android; настройки эмулятора без вопроса не менять:
  1. `./gradlew :sample:dagger:app-android:installDebug`, открыть «Strata Dagger».
  2. Каталог → «Чайник» → «+», «+»: на карточке 3. Повернуть экран — карточка на месте, количество 3.
  3. «Заказать» — показано «Заказ оформлен», карточка остаётся.
  4. Свернуть приложение, убить процесс: `adb shell am kill io.github.nakulov.strata.sample.dagger.app.android`. Открыть снова из списка недавних — та же карточка, количество 3.
  5. «Назад» → «Заказы» — «Заказов пока нет»: заказы были в памяти, так и задумано.
- Проверка на опубликованных артефактах:
  1. `./gradlew publishToMavenLocal` — `BUILD SUCCESSFUL`.
  2. `./gradlew :sample:dagger:app-desktop:run -Pstrata.useArtifacts` — окно с каталогом, заказ доходит до «Заказов».
  3. `./gradlew :sample:dagger:app-android:installDebug -Pstrata.useArtifacts` — приложение открывается на каталоге.
