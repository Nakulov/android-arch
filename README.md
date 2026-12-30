# Strata

Библиотека экрана (MVI + Compose) для Android и десктопа. Модули публикуются отдельными артефактами
`io.github.nakulov.strata:<модуль>`.

## Настройка токена

Сборка скачивает из GitHub Packages KotestKit и плагин проверок `standards.kotlin` (detekt и порог покрытия), а GitHub
Packages отдаёт пакеты только по токену.

1. Создай classic-токен GitHub с правом `read:packages`.
2. Добавь в `~/.gradle/gradle.properties`:
   ```properties
   gpr.user=<логин GitHub>
   gpr.key=<токен>
   ```

В CI тот же токен — секрет репозитория `GPR_KEY`.

## Сборка

- `./gradlew build` — сборка и проверки всех модулей: тесты, detekt, порог покрытия, дамп публичного API.
- `./gradlew :<модуль>:updateLegacyAbi` — обновить дамп API после изменения публичного API модуля.
- `./gradlew publishToMavenLocal` — публикация в `~/.m2` версией `0.0.0-SNAPSHOT`.

## Выпуск

Тег `vX.Y.Z` на коммите `dev` запускает `.github/workflows/release.yml`: все модули публикуются версией `X.Y.Z`
в GitHub Packages. Подключение у потребителя — репозиторий `https://maven.pkg.github.com/Nakulov/android-arch`
с тем же токеном.

## Проверка соглашений у потребителя

Два соглашения ядра компилятор не проверяет: наследник `Feature` только передаёт части, а действие помечено ровно
одним маркером — `Wish` или `Internal`. Их ловят правила detekt из артефакта `strata-detekt`:

```kotlin
dependencies {
    implementation("io.github.nakulov.strata:strata-core:<версия>")
    detektPlugins("io.github.nakulov.strata:strata-detekt:<версия>")
}
```

Что нужно, чтобы правила работали:

- detekt 2.x, совместимый с `2.0.0-alpha.6`;
- `buildUponDefaultConfig = true` в блоке `detekt` — правила включены конфигом внутри артефакта, без этого флага detekt
  его не читает;
- задачи с анализом типов: `detektMain`, `detektTest`, в KMP — `detektMainDesktop` и другие по целям. Обычная `detekt`
  эти правила пропускает.

Отключить правило — своим конфигом detekt: набор `strata`, правила `FeatureOnlyPassesParts` и `SingleActionMarker`.

## Магазин на Dagger

Пример `strata-dagger` — в `sample/dagger`: каталог с карточкой товара и история заказов — два раздела с панелью
внизу, оформление заказа по шагам — на всё окно.
Экраны общие для Android и desktop, у каждого приложения свой `AppComponent`.

- desktop — `./gradlew :sample:dagger:app-desktop:run`
- Android — `./gradlew :sample:dagger:app-android:installDebug`, приложение «Strata Dagger»
- Android, релиз с R8 — `./gradlew :sample:dagger:app-android:installRelease`. Подписан отладочным ключом, поэтому
  ставится поверх отладочного

На что смотреть:

- контейнер `home` берёт первые экраны разделов у `CatalogContract` и `OrdersContract`: модулей разделов он не видит;
- карточка открывает оформление через `CheckoutContract` поверх панели разделов и получает `CheckoutResult`;
- оформление — контейнер `checkout` с двумя шагами: доставка и проверка. Шаги берут у него общую фичу через
  `createNestedScreenEntry`, поэтому выбор не теряется при возврате на первый шаг;
- оформление пишет заказ в `OrderStorage`, открытая история видит его сразу: модули не знают друг о друге, хранилище
  им даёт Dagger;
- desktop: в меню «Окно» — «Новое окно» и «Касса». У каждого окна свой стек, а заказы общие: оформленный в одном окне
  виден в «Заказах» другого;
- касса — модуль `payment` со своим стеком `PaymentStack`. Сеанс оплаты один на её окно: номер одинаков на обоих экранах,
  а у второй кассы он другой. Оплаченный заказ отмечен в «Заказах»;
- «Оплатить» в «Заказах» открывает кассу с этим заказом: на Android — `PaymentActivity`, на desktop — новое окно. Router
  «Заказов» один и просит об этом `PaymentOpener`, а чем открыть, решает приложение;
- Android: части `LaunchActivity` и `PaymentActivity` создаёт Dagger. Стек у них разный, а сеанс оплаты переживает
  поворот;
- карточка получает номер товара через `ProductParams`;
- после поворота на месте всё, после убийства процесса — открытые экраны, количество на карточке и способ доставки.
  Заказы лежат в памяти, поэтому пропадают.

## Sample на опубликованных артефактах

Sample по умолчанию зависит от исходников модулей. Проверка того, что видит потребитель:

```
./gradlew publishToMavenLocal
./gradlew :sample:app-desktop:run -Pstrata.useArtifacts
```

С флагом `strata.useArtifacts` модули `strata-*` берутся из `~/.m2`: видны ошибки публикации — `implementation`
вместо `api`, неполный POM, пропавший вариант десктопа.
