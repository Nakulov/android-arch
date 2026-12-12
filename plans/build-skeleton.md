# Каркас сборки Strata

**Цель:** собрать каркас сборки Strata — `build-logic` с плагинами модулей, каталог версий, KMP-цели Android и десктоп, публикацию отдельных артефактов, подмену `project(...)` на артефакты и CI.
**Архитектура:** внутренний `build-logic` (`includeBuild` в `pluginManagement`) с плагинами-классами `Plugin<Project>` по роли модуля; общая настройка — extension-функции `Project`; версии и id плагинов — только в `gradle/libs.versions.toml`, `build-logic` читает его же. Первый модуль `strata-core` и два приложения sample проверяют плагины сборкой.
**Стек:** Gradle 9.9.4, Kotlin 2.5.0 (KMP), AGP 9.5.3 (`com.android.kotlin.multiplatform.library`, `com.android.application`), Compose Multiplatform 1.13.0, `maven-publish`, KotestKit 2.3.1, GitHub Actions.

---

## Ограничения
- Не трогать: блок `# >>> engineering-standards … # <<< engineering-standards` в `.gitignore` — его пишет и сверяет setup стандарта; исключение для wrapper — ниже блока.
- В `strata-*` — только каркас сборки, без кода библиотеки: код — задачи #3 и дальше.
- Не подключаем `standards.kotlin` (detekt, покрытие): он не поддерживает KMP до выпуска Nakulov/engineering-standards#424 (`groom-2.md:29`) — отдельной задачей.
- Не подключаем свой detekt/Kover в `build-logic` — отклонено в груминге (`groom-2.md:30`).
- Setup стандарта (блок `.gitignore`, `.editorconfig`, `.github/`) коммитит пользователь до работы по плану — отдельно от задачи; без блока `.gitignore` в коммиты сборки попадут `build/` и `.gradle/`. Задача 1 начинается с проверки, что `.gitignore` чистый.
- Лимит PR в этой задаче — 25 файлов (согласовано с пользователем: каркас без сложной логики).
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: сборка Gradle с нуля — wrapper, каталог версий, `settings.gradle.kts`, `build-logic` с плагинами `strata.library`, `strata.sample.android`, `strata.sample.desktop`, модуль `strata-core`, приложения `:sample:app-android` и `:sample:app-desktop`, публикация в mavenLocal и GitHub Packages, CI сборки и выпуска, README.
- Какую проблему решает, что даёт: у модулей Strata единый каркас — новый модуль `strata-*` подключает один плагин и получает KMP-цели, контроль API и публикацию; sample проверяет библиотеку и через исходники, и через опубликованные артефакты.
- Как встраивается: модули подключают плагины через `alias(libs.plugins.strata.…)`; sample зависит от библиотеки через `projects.strataCore`; при `-Pstrata.useArtifacts` зависимость подменяется на `io.github.nakulov.strata:strata-core:$version` из mavenLocal.
- Критерии цели:
  - `./gradlew build` — `BUILD SUCCESSFUL`, локально и в CI (`build.yml` на PR);
  - `./gradlew publishToMavenLocal` кладёт в `~/.m2/repository/io/github/nakulov/strata/` артефакты `strata-core`, `strata-core-android`, `strata-core-desktop` версии `0.0.0-SNAPSHOT`;
  - `namespace` AAR `strata-core` — `io.github.nakulov.strata.core`;
  - `check` модуля `strata-core` включает проверку публичного API (`explicitApi` + дамп ABI);
  - `:sample:app-android:assembleDebug` и `:sample:app-desktop:build` зелёные и с `project(...)`, и с `-Pstrata.useArtifacts`; во втором случае отчёт зависимостей показывает `project :strata-core -> io.github.nakulov.strata:strata-core:0.0.0-SNAPSHOT`;
  - выпуск по тегу `vX.Y.Z` публикует модули версией `X.Y.Z` в GitHub Packages (`release.yml`).

## Контекст
- Задействованные файлы: репозиторий без сборки — есть только `.editorconfig`, `.gitignore`, `.github/` (шаблоны задач и PR), `plans/`.
- Паттерны:
  - KotestKit — `/Users/nakulov/projects/KotestKit/settings.gradle.kts` (репозиторий GitHub Packages с `gpr.user`/`gpr.key`, foojay), `build.gradle.kts` (публикация `GitHubPackages` с `credentials(PasswordCredentials::class)`), `gradle.properties` (`version=0.0.0-SNAPSHOT`), `.github/workflows/build.yml`, `release.yml` — образцы для настроек, публикации и CI;
  - jisho — `/Users/nakulov/projects/jisho/gradle/gradle-daemon-jvm.properties` (генерируется `updateDaemonJvm`, `toolchainVersion=21`);
  - образец `KotestKit/settings.gradle.kts` написан с отступом 2 — пишем по `.editorconfig` (4).
- Зависимости: KotestKit `io.github.nakulov:kotestkit:2.3.1` — только в GitHub Packages (`https://maven.pkg.github.com/Nakulov/KotestKit`), тянет `kotest-runner-junit5` и `kotest-assertions-core` через `api`.
- Версии — последние стабильные на 2026-12-12 (maven-metadata): Kotlin 2.5.0, AGP 9.5.3 (9.6 — alpha), CMP 1.13.0, Gradle 9.9.4, androidx `activity-compose` 1.13.0 (1.14 — alpha), foojay-resolver 1.0.0; Compose 1.13.0 требует платформу 37.1 и `minSdk` 24; локально есть только `~/Library/Android/sdk/platforms/android-37.0`, 37.1 AGP скачивает при сборке.

## Структура файлов

Обвязка Gradle:
- Изменить: `.gitignore` — исключение `!gradle/wrapper/gradle-wrapper.jar` ниже блока стандарта (строка `*.jar` иначе прячет wrapper)
- Создать: `gradle.properties` — версия `0.0.0-SNAPSHOT` и параметры Gradle
- Создать: `gradle/libs.versions.toml` — единственный источник версий и id плагинов
- Создать: `settings.gradle.kts` — `build-logic`, репозитории, модули, typesafe accessors
- Создать: `build.gradle.kts` — плагины Kotlin, AGP, Compose на classpath корня (`apply false`)
- Создать: `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`, `gradle/wrapper/gradle-wrapper.properties` — wrapper Gradle 9.9.4 (порождённые)
- Создать: `gradle/gradle-daemon-jvm.properties` — JDK 21 демона (порождённый)

`build-logic` — общее:
- Создать: `build-logic/settings.gradle.kts` — репозитории и корневой каталог `libs`
- Создать: `build-logic/convention/build.gradle.kts` — `kotlin-dsl`, регистрация плагинов
- Создать: `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/StrataBuild.kt` — константы сборки: группа, префикс модулей, JVM, SDK
- Создать: `…/buildlogic/Libs.kt` — доступ к каталогу `libs` из плагина; вход: `Project.libs: VersionCatalog`
- Создать: `…/buildlogic/Namespace.kt` — пакет и `namespace` из пути модуля; вход: `Project.createNamespace(): String`

`build-logic` — библиотека:
- Создать: `…/buildlogic/KotlinMultiplatform.kt` — цели `android` + `jvm("desktop")`, тесты на Kotest; вход: `Project.configureKotlinMultiplatform()`
- Создать: `…/buildlogic/PublicApi.kt` — `explicitApi` и дамп ABI в `check`; вход: `Project.configurePublicApi()`
- Создать: `…/buildlogic/Publishing.kt` — `maven-publish`, POM, репозиторий `GitHubPackages`; вход: `Project.configurePublishing()`
- Создать: `…/buildlogic/StrataLibraryPlugin.kt` — плагин `strata.library`
- Создать: `strata-core/build.gradle.kts` — первый библиотечный модуль
- Создать: `strata-core/api/…` — дамп публичного API (порождённый `updateLegacyAbi`)

`build-logic` — sample:
- Создать: `…/buildlogic/ComposeCompiler.kt` — компилятор Compose; вход: `Project.applyComposeCompiler()`
- Создать: `…/buildlogic/ArtifactSubstitution.kt` — подмена `strata-*` на артефакты по `-Pstrata.useArtifacts`; вход: `Project.substituteStrataArtifacts()`
- Создать: `…/buildlogic/StrataSampleAndroidPlugin.kt` — плагин `strata.sample.android`
- Создать: `…/buildlogic/StrataSampleDesktopPlugin.kt` — плагин `strata.sample.desktop`
- Создать: `sample/app-android/build.gradle.kts`, `sample/app-android/src/main/AndroidManifest.xml`, `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/MainActivity.kt` — Android-приложение sample
- Создать: `sample/app-desktop/build.gradle.kts`, `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/Main.kt` — десктоп-приложение sample

CI и документация:
- Создать: `.github/workflows/build.yml` — сборка и `publishToMavenLocal` на PR и push в `dev`
- Создать: `.github/workflows/release.yml` — публикация по тегу `vX.Y.Z`
- Создать: `README.md` — сборка, настройка токена, публикация, sample на артефактах

`…/buildlogic/` = `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/`.

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — по пунктам 1–8 `groom-2.md`.
- Подход и архитектура: плагины — классы `Plugin<Project>` в `build-logic/convention`, зарегистрированы в `gradlePlugin { }` с id из каталога; общая настройка — `internal` extension-функции `Project` в отдельных файлах (одна ответственность на файл); плагины Kotlin/AGP/Compose — `compileOnly` в `build-logic` и `apply false` в корне.
- Решения:
  - набор плагинов в задаче — `strata.library`, `strata.sample.android`, `strata.sample.desktop`; `strata.library.compose` добавляет задача `strata-screen`, `strata.sample.library` — #11 (изменено при плане: без модуля плагин не проверяется сборкой; общие функции готовы к переиспользованию);
  - `standards.kotlin` (detekt, покрытие) — не в #2, отдельной задачей после выпуска Nakulov/engineering-standards#424 (изменено при плане, согласовано с пользователем 2026-12-12: груминг ставил его последним шагом #2, но тогда #2 блокируется чужим репозиторием); до подключения правила банка с проверкой detekt ловит только ревью;
  - цепочки (KT-FMT-2): типизированные accessors Gradle (`libs.plugins.strata.library`, `libs.androidx.activity.compose`, `compose.desktop.currentOs`, `projects.strataCore`) — одно имя-получатель, не цепочка; звенья после них и все прочие цепочки — по правилу;
  - тест для `build-logic`: не пишем — логика сборки (namespace, подмена, публикация) проверяется командами сборки в шагах задач; функциональные тесты GradleTestKit — дороже каркаса, который они проверяют;
  - `namespace` и пакет — из пути модуля: `:strata-core` → `io.github.nakulov.strata.core`, `:sample:app-android` → `io.github.nakulov.strata.sample.app.android` — одно правило для библиотеки и sample;
  - id плагинов Kotlin/AGP — `private const` в файле, где применяются; id компилятора Compose нужен двум плагинам sample — функция `applyComposeCompiler()` (KT-CLASS-3);
  - каталог читается через `VersionCatalogsExtension` (`Project.libs`), без `the<LibrariesForLibs>()` (отклонено в груминге 2/8);
  - версия foojay-resolver в `settings.gradle.kts` — строкой: каталог в блоке `plugins { }` настроек недоступен.
- Как вписывается в систему: новый модуль `strata-*` = `include` в настройках + `alias(libs.plugins.strata.library)`; подмена на артефакты находит его по префиксу сама.
- Обратная совместимость: не нужна — сборки ещё нет.
- Запасной: AGP 9.4.1 / Kotlin 2.4.21 (версии KotestKit) — переходим, если Kotlin 2.5.0 + AGP 9.5.3 + CMP 1.13.0 не собираются вместе.
- Отклонено (груминг): `library/core` → `:library:core`; precompiled script plugins; строковый `id("strata.library")` в модулях; отдельный плагин публикации; флаг `strata { compose = true }`; vanniktech; свой detekt и Kover в `build-logic`; binary-compatibility-validator; sample на координатах каталога с обратной подменой.

## Технические детали
- Координаты: groupId `io.github.nakulov.strata`; artifactId = имя модуля, KMP добавляет `-android`, `-desktop`; версия — `version` из `gradle.properties`, выпуск — `-Pversion=X.Y.Z`.
- Репозитории: чтение KotestKit — `gpr.user`/`gpr.key` (`~/.gradle/gradle.properties`, в CI — из `GITHUB_TOKEN`); публикация — `GitHubPackagesUsername`/`GitHubPackagesPassword` (`ORG_GRADLE_PROJECT_*` в CI).
- Android-цель KMP: тип DSL `com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget` — extension на `kotlin { }`; не компилируется в AGP 9.5 — тот же блок с `KotlinMultiplatformAndroidLibraryExtension` того же пакета (⚠️ в «Прогресс»). Host-тесты Android у этого плагина выключены по умолчанию — тесты только на `desktop`.
- ABI: `kotlin { abiValidation() }` (`@OptIn(ExperimentalAbiValidation::class)`); в KGP 2.5 свойство `enabled` удалено — вызов `abiValidation()` сам включает проверку; задачи KGP 2.2+ — `checkLegacyAbi`, `updateLegacyAbi`; другое имя в 2.5 — шаг 2 задачи 3 его покажет, имя в `PublicApi.kt` меняется на показанное.
- Поток `-Pstrata.useArtifacts`: настройки добавляют `mavenLocal()` с `includeGroup("io.github.nakulov.strata")` → плагин sample ставит `dependencySubstitution` для каждого `rootProject.subprojects` с префиксом `strata-` → разрешение берёт KMP-публикацию из `~/.m2`, Gradle module metadata выбирает вариант `-android` или `-desktop`.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: сборка и публикация библиотечного модуля Strata
  - [x] Задача 1: Обвязка Gradle
  - [x] Задача 2: `build-logic` и плагин `strata.library` с KMP-целями
  - [x] Задача 3: Контроль публичного API
  - [x] Задача 4: Публикация
  - [x] Задача 5: CI и README
  - [x] Приёмка
- PR 2: sample на библиотеке с подменой на артефакты
  - [x] Задача 6: Плагины приложений sample
  - [x] Задача 7: Приложения sample
  - [x] Задача 8: Подмена на артефакты
  - [x] Приёмка

**После завершения** (внешнее, без чекбоксов):
- В настройках пакета KotestKit (GitHub → Packages → kotestkit → Manage Actions access) дать репозиторию `android-arch` доступ на чтение — иначе `GITHUB_TOKEN` в CI не скачает KotestKit.
- Завести задачу «Подключить `standards.kotlin` в `strata.library`» — после выпуска Nakulov/engineering-standards#424.
- Пробный выпуск `v0.0.1` (по желанию) — проверить `release.yml` и пакеты в GitHub Packages.

## PR 1: сборка и публикация библиотечного модуля Strata
**Объём:** обвязка Gradle (10 файлов, из них 5 порождённых), `build-logic` библиотеки (9), `strata-core` (1 + дамп API 1–2), CI (2), README (1); ≈ 24–25 файлов

### Задача 1: Обвязка Gradle
- Изменить: `.gitignore` — в конец файла
- Создать: `gradle.properties`, `gradle/libs.versions.toml`, `settings.gradle.kts`
- Создать (порождённые): `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`, `gradle/wrapper/gradle-wrapper.properties`, `gradle/gradle-daemon-jvm.properties`

Тест: не применим — файлы настроек без логики; тест — запуск `./gradlew help`.

- [x] 0. Запустить `git status --short .gitignore` — пустой вывод (setup стандарта закоммичен пользователем). Не пусто — остановиться и спросить пользователя
- [x] 1. `.gitignore` — дописать в конец файла (после строки `.kotlin/` блока проекта):
  ```gitignore

  # Gradle wrapper — единственный jar в репозитории: без него ./gradlew не запускается.
  !gradle/wrapper/gradle-wrapper.jar
  ```
- [x] 2. `gradle.properties`:
  ```properties
  # Локальная сборка — младше любой опубликованной версии; номер выпуска приходит только из тега (-Pversion).
  version=0.0.0-SNAPSHOT
  # Android-сборке не хватает памяти демона по умолчанию.
  org.gradle.jvmargs=-Xmx4g -Dfile.encoding=UTF-8
  org.gradle.caching=true
  org.gradle.configuration-cache=true
  ```
- [x] 3. `gradle/libs.versions.toml`:
  ```toml
  [versions]
  # Последние стабильные на 2026-12-12; совместимость Kotlin ↔ AGP ↔ Gradle проверена сборкой (#2).
  kotlin = "2.5.0"
  agp = "9.5.3"
  kotestkit = "2.3.1"

  [libraries]
  # Build logic
  android-gradle-plugin = { module = "com.android.tools.build:gradle", version.ref = "agp" }
  kotlin-gradle-plugin = { module = "org.jetbrains.kotlin:kotlin-gradle-plugin", version.ref = "kotlin" }

  # Tests
  kotestkit = { module = "io.github.nakulov:kotestkit", version.ref = "kotestkit" }

  [plugins]
  kotlin-multiplatform = { id = "org.jetbrains.kotlin.multiplatform", version.ref = "kotlin" }
  android-kotlin-multiplatform-library = { id = "com.android.kotlin.multiplatform.library", version.ref = "agp" }

  # Плагины build-logic: версии нет — их даёт includeBuild("build-logic").
  strata-library = { id = "strata.library" }
  ```
- [x] 4. `settings.gradle.kts` (без `build-logic` и модулей — их добавит задача 2):
  ```kotlin
  pluginManagement {
      repositories {
          google()
          mavenCentral()
          gradlePluginPortal()
      }
  }

  plugins {
      // Версия строкой: каталог libs в блоке plugins настроек недоступен.
      id(/* id = */ "org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
  }

  dependencyResolutionManagement {
      repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
      repositories {
          google()
          mavenCentral()
          // KotestKit публикуется только в GitHub Packages: без gpr.user/gpr.key не скачать.
          maven {
              url = uri(/* path = */ "https://maven.pkg.github.com/Nakulov/KotestKit")
              credentials {
                  username = providers.gradleProperty(/* propertyName = */ "gpr.user")
                      .orNull
                  password = providers.gradleProperty(/* propertyName = */ "gpr.key")
                      .orNull
              }
              content {
                  includeGroup(/* group = */ "io.github.nakulov")
              }
          }
      }
  }

  enableFeaturePreview(/* name = */ "TYPESAFE_PROJECT_ACCESSORS")

  rootProject.name = "strata"
  ```
- [x] 5. Wrapper — чужим wrapper'ом KotestKit, затем своим (второй прогон кладёт jar самой 9.9.4):
  `/Users/nakulov/projects/KotestKit/gradlew -p /Users/nakulov/projects/android-arch wrapper --gradle-version=9.9.4 --distribution-type=bin` — `BUILD SUCCESSFUL`
  `./gradlew wrapper --gradle-version=9.9.4 --distribution-type=bin` — `BUILD SUCCESSFUL`
- [x] 6. JDK демона: `./gradlew updateDaemonJvm --jvm-version=21` — `BUILD SUCCESSFUL`, появился `gradle/gradle-daemon-jvm.properties` с `toolchainVersion=21`
- [x] 7. Запустить `./gradlew help` — `BUILD SUCCESSFUL`; `git status --short gradle/wrapper` — показывает `gradle-wrapper.jar` (не спрятан `.gitignore`)
- [x] 8. Коммит — все файлы задачи

### Задача 2: `build-logic` и плагин `strata.library` с KMP-целями
- Создать: `build-logic/settings.gradle.kts`, `build-logic/convention/build.gradle.kts`
- Создать: `…/buildlogic/StrataBuild.kt`, `Libs.kt`, `Namespace.kt`, `KotlinMultiplatform.kt`, `StrataLibraryPlugin.kt`
- Создать: `build.gradle.kts`, `strata-core/build.gradle.kts`
- Изменить: `settings.gradle.kts` — `includeBuild("build-logic")`, `include(":strata-core")`

Тест: не применим — `build-logic` проверяется сборкой `strata-core` (шаги 9–11); Kotest-спек в `strata-core` нет до #3.

- [x] 1. `build-logic/settings.gradle.kts`:
  ```kotlin
  dependencyResolutionManagement {
      repositories {
          google()
          mavenCentral()
          gradlePluginPortal()
      }
      versionCatalogs {
          create(/* name = */ "libs") {
              // Один каталог на сборку и build-logic: версии плагинов не дублируются.
              from(files("../gradle/libs.versions.toml"))
          }
      }
  }

  rootProject.name = "build-logic"
  include(":convention")
  ```
- [x] 2. `build-logic/convention/build.gradle.kts`:
  ```kotlin
  plugins {
      `kotlin-dsl`
  }

  dependencies {
      // compileOnly: классы плагинов нужны для компиляции, а на classpath сборки их кладёт корень (apply false).
      compileOnly(libs.android.gradle.plugin)
      compileOnly(libs.kotlin.gradle.plugin)
  }

  gradlePlugin {
      plugins {
          register(/* name = */ "strataLibrary") {
              id = libs.plugins.strata.library.get()
                  .pluginId
              implementationClass = "io.github.nakulov.strata.buildlogic.StrataLibraryPlugin"
          }
      }
  }
  ```
- [x] 3. `…/buildlogic/StrataBuild.kt`:
  ```kotlin
  package io.github.nakulov.strata.buildlogic

  internal object StrataBuild {

      const val GROUP = "io.github.nakulov.strata"
      const val MODULE_PREFIX = "strata-"
      const val JVM_VERSION = 17
      const val ANDROID_COMPILE_SDK = 37
      // Приложения sample тестируются на последней платформе — та же, что для компиляции.
      const val ANDROID_TARGET_SDK = 37
      const val ANDROID_MIN_SDK = 23
  }
  ```
- [x] 4. `…/buildlogic/Libs.kt`:
  ```kotlin
  package io.github.nakulov.strata.buildlogic

  import org.gradle.api.Project
  import org.gradle.api.artifacts.VersionCatalog
  import org.gradle.api.artifacts.VersionCatalogsExtension
  import org.gradle.kotlin.dsl.getByType

  private const val CATALOG_NAME = "libs"

  internal val Project.libs: VersionCatalog
      get() = extensions.getByType<VersionCatalogsExtension>()
          .named(CATALOG_NAME)
  ```
- [x] 5. `…/buildlogic/Namespace.kt`:
  ```kotlin
  package io.github.nakulov.strata.buildlogic

  import org.gradle.api.Project

  private const val PATH_SEPARATOR = ':'
  private const val WORD_SEPARATOR = '-'
  private const val PACKAGE_SEPARATOR = '.'

  // :strata-core → io.github.nakulov.strata.core, :sample:app-android → io.github.nakulov.strata.sample.app.android.
  internal fun Project.createNamespace(): String {
      val suffix = path.removePrefix(prefix = PATH_SEPARATOR.toString())
          .removePrefix(prefix = StrataBuild.MODULE_PREFIX)
          .replace(oldChar = PATH_SEPARATOR, newChar = PACKAGE_SEPARATOR)
          .replace(oldChar = WORD_SEPARATOR, newChar = PACKAGE_SEPARATOR)
      return StrataBuild.GROUP + PACKAGE_SEPARATOR + suffix
  }
  ```
- [x] 6. `…/buildlogic/KotlinMultiplatform.kt`:
  ```kotlin
  package io.github.nakulov.strata.buildlogic

  import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
  import org.gradle.api.Project
  import org.gradle.api.tasks.testing.Test
  import org.gradle.kotlin.dsl.configure
  import org.gradle.kotlin.dsl.withType
  import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

  private const val DESKTOP_TARGET = "desktop"
  private const val COMMON_TEST = "commonTest"
  private const val KOTESTKIT = "kotestkit"

  internal fun Project.configureKotlinMultiplatform() {
      val kotestkit = libs.findLibrary(KOTESTKIT)
          .get()
      extensions.configure<KotlinMultiplatformExtension> {
          jvmToolchain(StrataBuild.JVM_VERSION)
          jvm(DESKTOP_TARGET)
          extensions.configure<KotlinMultiplatformAndroidLibraryTarget> {
              namespace = createNamespace()
              compileSdk = StrataBuild.ANDROID_COMPILE_SDK
              minSdk = StrataBuild.ANDROID_MIN_SDK
          }
          sourceSets.getByName(COMMON_TEST)
              .dependencies {
                  implementation(kotestkit)
              }
      }
      // Android host-тесты выключены: тесты commonTest идут только на цели desktop, Kotest — на JUnit Platform.
      tasks.withType<Test>()
          .configureEach {
              useJUnitPlatform()
          }
  }
  ```
- [x] 7. `…/buildlogic/StrataLibraryPlugin.kt` (публикацию и API добавят задачи 3 и 4):
  ```kotlin
  package io.github.nakulov.strata.buildlogic

  import org.gradle.api.Plugin
  import org.gradle.api.Project

  private const val KOTLIN_MULTIPLATFORM_PLUGIN = "org.jetbrains.kotlin.multiplatform"
  private const val ANDROID_LIBRARY_PLUGIN = "com.android.kotlin.multiplatform.library"

  /**
   * Плагин библиотечного модуля `strata-*`: KMP-цели Android и десктоп, контроль публичного API, публикация.
   */
  class StrataLibraryPlugin : Plugin<Project> {

      override fun apply(target: Project) {
          target.pluginManager
              .apply(KOTLIN_MULTIPLATFORM_PLUGIN)
          target.pluginManager
              .apply(ANDROID_LIBRARY_PLUGIN)
          target.configureKotlinMultiplatform()
      }
  }
  ```
- [x] 8. Корень и модуль:
  `build.gradle.kts`:
  ```kotlin
  // Плагины build-logic подключают Kotlin и AGP по id: их классы должны быть на classpath корня, иначе каждый
  // модуль загрузит свою копию плагина.
  plugins {
      alias(libs.plugins.kotlin.multiplatform) apply false
      alias(libs.plugins.android.kotlin.multiplatform.library) apply false
  }
  ```
  `strata-core/build.gradle.kts`:
  ```kotlin
  plugins {
      alias(libs.plugins.strata.library)
  }
  ```
  `settings.gradle.kts` — первой строкой блока `pluginManagement { }` добавить `includeBuild`, в конец файла — `include(":strata-core")`:
  ```kotlin
  pluginManagement {
      includeBuild(/* rootProject = */ "build-logic")
      repositories {
  ```
  ```kotlin
  rootProject.name = "strata"

  include(":strata-core")
  ```
- [x] 9. Запустить `./gradlew :strata-core:build` — `BUILD SUCCESSFUL`. Падает на `Unresolved reference: KotlinMultiplatformAndroidLibraryTarget` — заменить тип на `KotlinMultiplatformAndroidLibraryExtension` (тот же пакет), ⚠️ в «Прогресс»
- [x] 10. Запустить `./gradlew :strata-core:dependencies --configuration desktopTestRuntimeClasspath` — в выводе `io.github.nakulov:kotestkit:2.3.1` и `io.kotest:kotest-runner-junit5` (KotestKit разрешается из GitHub Packages)
- [x] 11. Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] 12. Коммит

### Задача 3: Контроль публичного API
- Создать: `…/buildlogic/PublicApi.kt`
- Изменить: `…/buildlogic/StrataLibraryPlugin.kt` — вызов `configurePublicApi()`
- Создать (порождённые): `strata-core/api/…`

Тест: не применим — проверка — `check` проходит с дампом и падает на его расхождении (шаги 4–5).

- [x] 1. `…/buildlogic/PublicApi.kt`:
  ```kotlin
  package io.github.nakulov.strata.buildlogic

  import org.gradle.api.Project
  import org.gradle.kotlin.dsl.configure
  import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
  import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation

  private const val CHECK_TASK = "check"
  private const val CHECK_ABI_TASK = "checkLegacyAbi"

  // Валидация ABI в KGP экспериментальная; отдельный binary-compatibility-validator отклонён — развитие ушло в KGP.
  @OptIn(ExperimentalAbiValidation::class)
  internal fun Project.configurePublicApi() {
      extensions.configure<KotlinMultiplatformExtension> {
          explicitApi()
          abiValidation()
      }
      tasks.named(CHECK_TASK) {
          dependsOn(CHECK_ABI_TASK)
      }
  }
  ```
  `StrataLibraryPlugin.apply` — после `target.configureKotlinMultiplatform()`:
  ```kotlin
          target.configurePublicApi()
  ```
- [x] 2. Запустить `./gradlew :strata-core:tasks --all` — в выводе `checkLegacyAbi` и `updateLegacyAbi`. Имена другие — заменить `CHECK_ABI_TASK` и команду шага 3 на показанные, ⚠️ в «Прогресс»
- [x] 3. Запустить `./gradlew :strata-core:updateLegacyAbi` — `BUILD SUCCESSFUL`, дамп в `strata-core/api/`
- [x] 4. Запустить `./gradlew :strata-core:check` — `BUILD SUCCESSFUL`; в выводе `--dry-run` той же команды есть `:strata-core:checkLegacyAbi`
- [x] 5. Проверка падения: дописать в конец любого файла из `strata-core/api/` строку `public final class Fake {}` (Edit), запустить `./gradlew :strata-core:check` — падает на `checkLegacyAbi` с расхождением дампа (`API check failed`); вернуть дамп — `./gradlew :strata-core:updateLegacyAbi` (дамп ещё не в git), `./gradlew :strata-core:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — `PublicApi.kt`, плагин и всё из `strata-core/api/`

### Задача 4: Публикация
- Создать: `…/buildlogic/Publishing.kt`
- Изменить: `…/buildlogic/StrataLibraryPlugin.kt` — вызов `configurePublishing()`

Тест: не применим — проверка — содержимое mavenLocal после `publishToMavenLocal` (шаги 2–3).

- [x] 1. `…/buildlogic/Publishing.kt`:
  ```kotlin
  package io.github.nakulov.strata.buildlogic

  import org.gradle.api.Project
  import org.gradle.api.credentials.PasswordCredentials
  import org.gradle.api.publish.PublishingExtension
  import org.gradle.api.publish.maven.MavenPublication
  import org.gradle.kotlin.dsl.configure
  import org.gradle.kotlin.dsl.credentials
  import org.gradle.kotlin.dsl.withType

  private const val MAVEN_PUBLISH_PLUGIN = "maven-publish"
  private const val REPOSITORY_NAME = "GitHubPackages"
  private const val REPOSITORY_URL = "https://maven.pkg.github.com/Nakulov/android-arch"
  private const val PROJECT_URL = "https://github.com/Nakulov/android-arch"

  // KMP сам создаёт публикацию на каждую цель (strata-core-android, strata-core-desktop) и корневую с метаданными.
  internal fun Project.configurePublishing() {
      pluginManager.apply(MAVEN_PUBLISH_PLUGIN)
      group = StrataBuild.GROUP
      extensions.configure<PublishingExtension> {
          publications.withType<MavenPublication>()
              .configureEach {
                  pom {
                      name.set(project.name)
                      url.set(PROJECT_URL)
                  }
              }
          repositories {
              maven {
                  name = REPOSITORY_NAME
                  url = uri(REPOSITORY_URL)
                  // Логин и токен — свойства GitHubPackagesUsername / GitHubPackagesPassword, нужны только при publish.
                  credentials(PasswordCredentials::class)
              }
          }
      }
  }
  ```
  `StrataLibraryPlugin.apply` — после `target.configurePublicApi()`:
  ```kotlin
          target.configurePublishing()
  ```
- [x] 2. Запустить `./gradlew publishToMavenLocal` — `BUILD SUCCESSFUL`; `ls ~/.m2/repository/io/github/nakulov/strata` — `strata-core`, `strata-core-android`, `strata-core-desktop`; в каждой — папка `0.0.0-SNAPSHOT`
- [x] 3. Запустить `unzip -p ~/.m2/repository/io/github/nakulov/strata/strata-core-android/0.0.0-SNAPSHOT/strata-core-android-0.0.0-SNAPSHOT.aar AndroidManifest.xml` — `package="io.github.nakulov.strata.core"`
- [x] 4. Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит

### Задача 5: CI и README
- Создать: `.github/workflows/build.yml`, `.github/workflows/release.yml`, `README.md`

Тест: не применим — workflow проверяется прогоном CI на PR этого блока (приёмка); README — текст.

- [x] 1. `.github/workflows/build.yml`:
  ```yaml
  name: build
  on:
    pull_request:
      branches: [dev, 'long/**']
    push:
      branches: [dev]
  permissions:
    contents: read
    packages: read
  jobs:
    check:
      runs-on: ubuntu-latest
      steps:
        - uses: actions/checkout@v7
        - uses: actions/setup-java@v6
          with:
            distribution: corretto
            # Gradle — на 21 (gradle/gradle-daemon-jvm.properties), код компилируется под 17 (jvmToolchain в build-logic).
            java-version: |
              17
              21
            cache: gradle
        - name: Учётные данные GitHub Packages
          # KotestKit — только в GitHub Packages. На чистом раннере ~/.gradle ещё нет.
          run: |
            mkdir -p ~/.gradle
            printf 'gpr.user=%s\ngpr.key=%s\n' "$GPR_USER" "$GPR_KEY" >> ~/.gradle/gradle.properties
          env:
            GPR_USER: ${{ github.actor }}
            GPR_KEY: ${{ secrets.GITHUB_TOKEN }}
        - run: ./gradlew build
        # Публикация не уходит в сеть: проверяет, что POM и KMP-метаданные собираются для каждого модуля.
        - run: ./gradlew publishToMavenLocal
  ```
- [x] 2. `.github/workflows/release.yml`:
  ```yaml
  # Выпуск по тегу vX.Y.Z: тег ставит task release, в его тексте — заметки выпуска. Шаги «Общее» — для всех проектов,
  # «Проектное» — свои; договор — docs/commands/release.md стандарта, «Общее и проектное». Тесты не запускаются:
  # task release ставит тег только при зелёном check на этом коммите.
  name: Выпуск

  on:
    push:
      tags: ["v*"]

  permissions:
    contents: write
    # Проектное: публикация в GitHub Packages.
    packages: write

  jobs:
    release:
      runs-on: ubuntu-latest
      env:
        TAG: ${{ github.ref_name }}
      steps:
        - uses: actions/checkout@v7
          with:
            fetch-depth: 0
        # Общее: выпуск — только с коммита dev; номер — из тега.
        - name: Тег на коммите dev
          run: |
            git fetch --quiet origin dev
            git merge-base --is-ancestor "$GITHUB_SHA" origin/dev
            echo "VERSION=${TAG#v}" >> "$GITHUB_ENV"
        # Общее: заметки — текст аннотированного тега; checkout мог сделать тег лёгким — забираем заново.
        - name: Заметки из тега
          run: |
            git fetch --quiet --force origin "refs/tags/$TAG:refs/tags/$TAG"
            test "$(git cat-file -t "$TAG")" = tag
            git tag --list --format='%(contents)' "$TAG" > "$RUNNER_TEMP/notes.md"
            test -s "$RUNNER_TEMP/notes.md"
        # Проектное: окружение сборки. Gradle — на 21 (gradle/gradle-daemon-jvm.properties), код — под 17.
        - uses: actions/setup-java@v6
          with:
            distribution: corretto
            java-version: |
              17
              21
            cache: gradle
        # Проектное: KotestKit — из GitHub Packages. На чистом раннере ~/.gradle ещё нет.
        - name: Учётные данные GitHub Packages
          run: |
            mkdir -p ~/.gradle
            printf 'gpr.user=%s\ngpr.key=%s\n' "$GPR_USER" "$GPR_KEY" >> ~/.gradle/gradle.properties
          env:
            GPR_USER: ${{ github.actor }}
            GPR_KEY: ${{ secrets.GITHUB_TOKEN }}
        # Проектное: публикация всех модулей одной версией — -Pversion перебивает 0.0.0-SNAPSHOT из gradle.properties.
        - name: Публикация
          run: ./gradlew publish -Pversion="$VERSION"
          env:
            ORG_GRADLE_PROJECT_GitHubPackagesUsername: ${{ github.actor }}
            ORG_GRADLE_PROJECT_GitHubPackagesPassword: ${{ github.token }}
        # Общее: Release — только после успешной публикации.
        - name: Release
          env:
            GH_TOKEN: ${{ secrets.GITHUB_TOKEN }}
          run: gh release create "$TAG" --verify-tag --title "$TAG" --notes-file "$RUNNER_TEMP/notes.md"
  ```
- [x] 3. `README.md`:
  ````markdown
  # Strata

  Библиотека экрана (MVI + Compose) для Android и десктопа. Модули публикуются отдельными артефактами
  `io.github.nakulov.strata:<модуль>`.

  ## Настройка токена

  Сборка скачивает KotestKit из GitHub Packages, а GitHub Packages отдаёт пакеты только по токену.

  1. Создай classic-токен GitHub с правом `read:packages`.
  2. Добавь в `~/.gradle/gradle.properties`:
     ```properties
     gpr.user=<логин GitHub>
     gpr.key=<токен>
     ```

  ## Сборка

  - `./gradlew build` — сборка и проверки всех модулей, включая дамп публичного API.
  - `./gradlew :<модуль>:updateLegacyAbi` — обновить дамп API после изменения публичного API модуля.
  - `./gradlew publishToMavenLocal` — публикация в `~/.m2` версией `0.0.0-SNAPSHOT`.

  ## Выпуск

  Тег `vX.Y.Z` на коммите `dev` запускает `.github/workflows/release.yml`: все модули публикуются версией `X.Y.Z`
  в GitHub Packages. Подключение у потребителя — репозиторий `https://maven.pkg.github.com/Nakulov/android-arch`
  с тем же токеном.
  ````
- [x] 4. Запустить `./gradlew build` — `BUILD SUCCESSFUL` (workflow повторяет эти команды)
- [x] 5. Коммит

### Приёмка
- [x] Запустить `./gradlew build publishToMavenLocal` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `strata-core` собирается, проверяет API и публикуется в mavenLocal тремя артефактами (задача 4, шаг 2)
- [x] Крайние случаи обработаны: сборка без `gpr.user`/`gpr.key` падает на скачивании KotestKit с ответом 401, а не раньше (`./gradlew help` проходит)
- [x] CI `build` на PR блока — зелёный (нет — проверить доступ пакета KotestKit для `android-arch`, «После завершения»)
- [x] Документация: README — раздел «Настройка токена» и «Выпуск»

## PR 2: sample на библиотеке с подменой на артефакты
**Объём:** `build-logic` sample (5 файлов), каталог, корень, настройки (3), приложения sample (5), README (1); ≈ 14 файлов

### Задача 6: Плагины приложений sample
- Создать: `…/buildlogic/ComposeCompiler.kt`, `StrataSampleAndroidPlugin.kt`, `StrataSampleDesktopPlugin.kt`
- Изменить: `build-logic/convention/build.gradle.kts` — регистрация двух плагинов
- Изменить: `gradle/libs.versions.toml` — версии и плагины Compose, приложений
- Изменить: `build.gradle.kts` — `apply false` новых плагинов

Тест: не применим — плагины проверяет сборка приложений в задаче 7.

- [x] 1. `gradle/libs.versions.toml` — в `[versions]` после `kotestkit`:
  ```toml
  compose-multiplatform = "1.13.0"
  androidx-activity = "1.13.0"
  ```
  в `[libraries]` после `kotlin-gradle-plugin` и перед `# Tests`:
  ```toml

  # Sample
  androidx-activity-compose = { module = "androidx.activity:activity-compose", version.ref = "androidx-activity" }
  compose-foundation = { module = "org.jetbrains.compose.foundation:foundation", version.ref = "compose-multiplatform" }
  ```
  в `[plugins]` после `android-kotlin-multiplatform-library`:
  ```toml
  android-application = { id = "com.android.application", version.ref = "agp" }
  kotlin-jvm = { id = "org.jetbrains.kotlin.jvm", version.ref = "kotlin" }
  kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
  compose-multiplatform = { id = "org.jetbrains.compose", version.ref = "compose-multiplatform" }
  ```
  в конец `[plugins]`:
  ```toml
  strata-sample-android = { id = "strata.sample.android" }
  strata-sample-desktop = { id = "strata.sample.desktop" }
  ```
- [x] 2. `build.gradle.kts` — в `plugins { }` после двух строк:
  ```kotlin
      alias(libs.plugins.android.application) apply false
      alias(libs.plugins.kotlin.jvm) apply false
      alias(libs.plugins.kotlin.compose) apply false
      alias(libs.plugins.compose.multiplatform) apply false
  ```
  и комментарий над `plugins` — «Kotlin и AGP» → «Kotlin, AGP и Compose».
- [x] 3. `build-logic/convention/build.gradle.kts` — в `gradlePlugin.plugins { }` после `strataLibrary`:
  ```kotlin
          register(/* name = */ "strataSampleAndroid") {
              id = libs.plugins.strata.sample.android.get()
                  .pluginId
              implementationClass = "io.github.nakulov.strata.buildlogic.StrataSampleAndroidPlugin"
          }
          register(/* name = */ "strataSampleDesktop") {
              id = libs.plugins.strata.sample.desktop.get()
                  .pluginId
              implementationClass = "io.github.nakulov.strata.buildlogic.StrataSampleDesktopPlugin"
          }
  ```
- [x] 4. `…/buildlogic/ComposeCompiler.kt`:
  ```kotlin
  package io.github.nakulov.strata.buildlogic

  import org.gradle.api.Project

  private const val COMPOSE_COMPILER_PLUGIN = "org.jetbrains.kotlin.plugin.compose"

  internal fun Project.applyComposeCompiler() {
      pluginManager.apply(COMPOSE_COMPILER_PLUGIN)
  }
  ```
- [x] 5. `…/buildlogic/StrataSampleAndroidPlugin.kt` (подмену добавит задача 8):
  ```kotlin
  package io.github.nakulov.strata.buildlogic

  import com.android.build.api.dsl.ApplicationExtension
  import org.gradle.api.Plugin
  import org.gradle.api.Project
  import org.gradle.kotlin.dsl.configure
  import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

  private const val ANDROID_APPLICATION_PLUGIN = "com.android.application"

  /**
   * Плагин Android-приложения sample с Compose: Kotlin встроен в AGP 9, отдельный плагин Kotlin не применяется.
   */
  class StrataSampleAndroidPlugin : Plugin<Project> {

      override fun apply(target: Project) {
          target.pluginManager
              .apply(ANDROID_APPLICATION_PLUGIN)
          target.applyComposeCompiler()
          target.extensions
              .configure<ApplicationExtension> {
                  namespace = target.createNamespace()
                  compileSdk = StrataBuild.ANDROID_COMPILE_SDK
                  defaultConfig {
                      applicationId = target.createNamespace()
                      minSdk = StrataBuild.ANDROID_MIN_SDK
                      targetSdk = StrataBuild.ANDROID_TARGET_SDK
                  }
              }
          target.extensions
              .configure<KotlinAndroidProjectExtension> {
                  jvmToolchain(StrataBuild.JVM_VERSION)
              }
      }
  }
  ```
- [x] 6. `…/buildlogic/StrataSampleDesktopPlugin.kt`:
  ```kotlin
  package io.github.nakulov.strata.buildlogic

  import org.gradle.api.Plugin
  import org.gradle.api.Project
  import org.gradle.kotlin.dsl.configure
  import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

  private const val KOTLIN_JVM_PLUGIN = "org.jetbrains.kotlin.jvm"
  private const val COMPOSE_MULTIPLATFORM_PLUGIN = "org.jetbrains.compose"

  /**
   * Плагин десктоп-приложения sample: Kotlin JVM и Compose Desktop; главный класс задаёт модуль в `compose.desktop`.
   */
  class StrataSampleDesktopPlugin : Plugin<Project> {

      override fun apply(target: Project) {
          target.pluginManager
              .apply(KOTLIN_JVM_PLUGIN)
          target.pluginManager
              .apply(COMPOSE_MULTIPLATFORM_PLUGIN)
          target.applyComposeCompiler()
          target.extensions
              .configure<KotlinJvmProjectExtension> {
                  jvmToolchain(StrataBuild.JVM_VERSION)
              }
      }
  }
  ```
- [x] 7. Запустить `./gradlew help` — `BUILD SUCCESSFUL` (`build-logic` компилируется)
- [x] 8. Коммит

### Задача 7: Приложения sample
- Создать: `sample/app-android/build.gradle.kts`, `sample/app-android/src/main/AndroidManifest.xml`, `…/sample/app/android/MainActivity.kt`
- Создать: `sample/app-desktop/build.gradle.kts`, `…/sample/app/desktop/Main.kt`
- Изменить: `settings.gradle.kts` — `include` приложений
- Изменить: `…/buildlogic/StrataBuild.kt`, `…/buildlogic/KotlinMultiplatform.kt`, `…/buildlogic/StrataSampleAndroidPlugin.kt` — `compileSdk` 37.1 и `minSdk` 24: этого требует Compose 1.13.0 (`checkDebugAarMetadata`, manifest merger)

Тест: не применим — точки входа приложений без логики; проверка — сборка (шаги 7–8).

- [x] 1. `sample/app-android/build.gradle.kts`:
  ```kotlin
  plugins {
      alias(libs.plugins.strata.sample.android)
  }

  dependencies {
      implementation(projects.strataCore)
      implementation(libs.androidx.activity.compose)
      implementation(libs.compose.foundation)
  }
  ```
- [x] 2. `sample/app-android/src/main/AndroidManifest.xml`:
  ```xml
  <?xml version="1.0" encoding="utf-8"?>
  <manifest xmlns:android="http://schemas.android.com/apk/res/android">

      <application android:label="Strata">
          <activity
              android:name=".MainActivity"
              android:exported="true">
              <intent-filter>
                  <action android:name="android.intent.action.MAIN" />
                  <category android:name="android.intent.category.LAUNCHER" />
              </intent-filter>
          </activity>
      </application>
  </manifest>
  ```
- [x] 3. `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/MainActivity.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.app.android

  import android.os.Bundle
  import androidx.activity.ComponentActivity
  import androidx.activity.compose.setContent
  import androidx.compose.foundation.text.BasicText

  class MainActivity : ComponentActivity() {

      override fun onCreate(savedInstanceState: Bundle?) {
          super.onCreate(savedInstanceState)
          // Каталог примеров — задача #11; пока приложение проверяет сборку и подключение strata-core.
          setContent {
              BasicText(text = "Strata")
          }
      }
  }
  ```
- [x] 4. `sample/app-desktop/build.gradle.kts`:
  ```kotlin
  plugins {
      alias(libs.plugins.strata.sample.desktop)
  }

  dependencies {
      implementation(projects.strataCore)
      implementation(compose.desktop.currentOs)
      implementation(libs.compose.foundation)
  }

  compose.desktop {
      application {
          mainClass = "io.github.nakulov.strata.sample.app.desktop.MainKt"
      }
  }
  ```
- [x] 5. `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/Main.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.app.desktop

  import androidx.compose.foundation.text.BasicText
  import androidx.compose.ui.window.Window
  import androidx.compose.ui.window.application

  private const val APP_TITLE = "Strata"

  fun main() {
      application {
          Window(onCloseRequest = { exitApplication() }, title = APP_TITLE) {
              // Каталог примеров — задача #11; пока приложение проверяет сборку и подключение strata-core.
              BasicText(text = APP_TITLE)
          }
      }
  }
  ```
  `settings.gradle.kts` — в конец файла:
  ```kotlin
  include(":sample:app-android")
  include(":sample:app-desktop")
  ```
- [x] 6. SDK под Compose 1.13.0 (`androidx.compose.*-android:1.13.0` требуют `compileSdk` ≥ 37.1, `animation-core-android` — `minSdk` 24):
  `StrataBuild.kt` — после `ANDROID_COMPILE_SDK = 37`:
  ```kotlin
      const val ANDROID_COMPILE_SDK_MINOR = 1
  ```
  `ANDROID_MIN_SDK = 23` → `ANDROID_MIN_SDK = 24`; комментарий над `ANDROID_TARGET_SDK` — `// Приложения sample тестируются на последней платформе — без минорной версии.`
  `KotlinMultiplatform.kt` и `StrataSampleAndroidPlugin.kt` — `compileSdk = StrataBuild.ANDROID_COMPILE_SDK` заменить на:
  ```kotlin
  compileSdk {
      version = release(StrataBuild.ANDROID_COMPILE_SDK) {
          minorApiLevel = StrataBuild.ANDROID_COMPILE_SDK_MINOR
      }
  }
  ```
  Платформу android-37.1 AGP скачивает сам при первой сборке.
- [x] 7. Запустить `./gradlew :sample:app-android:assembleDebug :sample:app-desktop:build` — `BUILD SUCCESSFUL`
- [x] 8. Запустить `unzip -l sample/app-android/build/outputs/apk/debug/app-android-debug.apk` — в списке `classes.dex`; `./gradlew :sample:app-desktop:dependencies --configuration runtimeClasspath` — `project :strata-core` (зависимость на исходники)
- [x] 9. Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] 10. Коммит

### Задача 8: Подмена на артефакты
- Создать: `…/buildlogic/ArtifactSubstitution.kt`
- Изменить: `…/buildlogic/StrataSampleAndroidPlugin.kt`, `StrataSampleDesktopPlugin.kt` — вызов подмены
- Изменить: `settings.gradle.kts` — `mavenLocal()` при флаге
- Изменить: `README.md` — раздел о sample на артефактах

Тест: не применим — подмена проверяется отчётом зависимостей с флагом и без (шаги 5–7).

- [x] 1. `…/buildlogic/ArtifactSubstitution.kt`:
  ```kotlin
  package io.github.nakulov.strata.buildlogic

  import org.gradle.api.Project
  import org.gradle.api.artifacts.DependencySubstitutions

  private const val USE_ARTIFACTS_PROPERTY = "strata.useArtifacts"

  // -Pstrata.useArtifacts: sample берёт strata-* из mavenLocal — ловит ошибки публикации (api/implementation, POM,
  // вариант десктопа), невидимые при зависимости на исходники.
  internal fun Project.substituteStrataArtifacts() {
      val isArtifactsRequested = providers.gradleProperty(USE_ARTIFACTS_PROPERTY)
          .isPresent
      if (!isArtifactsRequested) return
      val strataProjects = rootProject.subprojects
          .filter { subproject ->
              subproject.name
                  .startsWith(StrataBuild.MODULE_PREFIX)
          }
      val artifactVersion = version.toString()
      configurations.configureEach {
          resolutionStrategy.dependencySubstitution {
              substituteWithArtifacts(strataProjects, artifactVersion)
          }
      }
  }

  private fun DependencySubstitutions.substituteWithArtifacts(strataProjects: List<Project>, artifactVersion: String) {
      strataProjects.forEach { strataProject ->
          substitute(project(strataProject.path))
              .using(module("${StrataBuild.GROUP}:${strataProject.name}:$artifactVersion"))
      }
  }
  ```
- [x] 2. В `StrataSampleAndroidPlugin.apply` и `StrataSampleDesktopPlugin.apply` последней строкой:
  ```kotlin
          target.substituteStrataArtifacts()
  ```
- [x] 3. `settings.gradle.kts` — в `dependencyResolutionManagement.repositories { }` первым, перед `google()`:
  ```kotlin
          // Только для -Pstrata.useArtifacts: sample на опубликованных strata-*, остальное — не из ~/.m2.
          val isArtifactsRequested = providers.gradleProperty(/* propertyName = */ "strata.useArtifacts")
              .isPresent
          if (isArtifactsRequested) {
              mavenLocal {
                  content {
                      includeGroup(/* group = */ "io.github.nakulov.strata")
                  }
              }
          }
  ```
- [x] 4. `README.md` — в конец:
  ````markdown

  ## Sample на опубликованных артефактах

  Sample по умолчанию зависит от исходников модулей. Проверка того, что видит потребитель:

  ```
  ./gradlew publishToMavenLocal
  ./gradlew :sample:app-desktop:run -Pstrata.useArtifacts
  ```

  С флагом `strata.useArtifacts` модули `strata-*` берутся из `~/.m2`: видны ошибки публикации — `implementation`
  вместо `api`, неполный POM, пропавший вариант десктопа.
  ````
- [x] 5. Запустить `./gradlew publishToMavenLocal` — `BUILD SUCCESSFUL`
- [x] 6. Запустить `./gradlew -Pstrata.useArtifacts :sample:app-desktop:dependencies --configuration runtimeClasspath` — в выводе `project :strata-core -> io.github.nakulov.strata:strata-core:0.0.0-SNAPSHOT`; без `-Pstrata.useArtifacts` — `project :strata-core` без стрелки
- [x] 7. Запустить `./gradlew -Pstrata.useArtifacts :sample:app-android:assembleDebug :sample:app-desktop:build` — `BUILD SUCCESSFUL`
- [x] 8. Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] 9. Коммит

### Приёмка
- [x] Запустить `./gradlew build publishToMavenLocal` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: приложения sample собираются и с исходниками, и с `-Pstrata.useArtifacts` (задача 8, шаги 6–7)
- [x] Крайние случаи обработаны: без флага `mavenLocal()` не подключён — `./gradlew :sample:app-desktop:dependencies --configuration runtimeClasspath` не показывает подмену; с флагом без публикации сборка падает на `Could not find io.github.nakulov.strata:strata-core:0.0.0-SNAPSHOT`, а не молча берёт исходники
- [x] Последний блок: критерии цели из «Обзора» — по пунктам
- [x] CI `build` на PR блока — зелёный (PR #18, `check` SUCCESS)
- [x] Документация: README — раздел «Sample на опубликованных артефактах»

## Открыто
- Подключение `standards.kotlin` (detekt, покрытие) в `strata.library` — пользователь заводит задачу — после выпуска Nakulov/engineering-standards#424.
- `minSdk` поднят до 24 под Compose 1.13.0 (задача 7, шаг 6); lifecycle KMP и Navigation 3 могут потребовать больше — проверить в задачах, которые их подключают.
- KotestKit в `commonTest` компилируется с одной JVM-целью; ABI-дамп покрывает Android-цель — первая спека и первый публичный API, #3 (в `strata-core` пока нет ни кода, ни тестов).
- Прогон sample на артефактах в CI — #11 (груминг 9/9).
- `strata.library.compose` — задача `strata-screen`; `strata.sample.library` — #11.
<!-- Дошёл до этого места — остановись и спроси. -->

## После завершения
- Ручная проверка: `./gradlew :sample:app-desktop:run` — открывается окно «Strata» с текстом «Strata»; закрытие окна завершает процесс.
- Ручная проверка: `./gradlew :sample:app-android:installDebug` на эмуляторе — запускается приложение «Strata» с текстом «Strata».
- Доступ пакета KotestKit для репозитория `android-arch` (Manage Actions access) — до первого прогона CI.
