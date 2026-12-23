# Экраны модулей попадают в приложение сами

**Цель:** модуль экранов и приложение подключаются одной строкой `plugins`, а приложение находит экраны модулей без правки своего кода.
**Архитектура:** процессор в модуле экрана создаёт указатель в общем пакете. Процессор в приложении собирает указатели в `StrataAppModule` для компонента с `@StrataApp`. Два Gradle-плагина из отдельной сборки `strata-dagger-gradle` подключают библиотеку, KSP и процессор, а приложению показывают зависимости его зависимостей.
**Стек:** Kotlin 2.5.0, KSP 2.3.16, Dagger 2.61, KotlinPoet 2.5.0, Android Gradle Plugin 9.5.3, Gradle 9.9.4, Kotest с KotestKit 2.3.1, kctfork 0.16.0, Gradle TestKit

---

## Ограничения
- Не трогать: `.github/workflows/` — связка с CI и выпуском идёт через корневые `build`, `check`, `publish` (груминг, «Архитектура»)
- Не трогать: `sample/`, `strata-core*`, `strata-navigation*`, `strata-screen*` — ядро и нынешние семплы не меняются (груминг, «Архитектура»)
- Не входит: пересборка и повтор маршрутов — #273; хранение стека — #276; R8 — #278; подстановка исходников вместо координат, `-Pstrata.useArtifacts` для плагина и корневые `apply false` — #281
- Чужие и старые версии KSP и Kotlin не поддерживаются и не проверяются (груминг, решение 4)
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: указатель `@ModuleIndex`, `@StrataApp` и `StrataAppModule`, основной стек `mainStack().create().screens`, плагины `io.github.nakulov.strata.dagger` и `io.github.nakulov.strata.dagger.app`, проверка через TestKit
- Какую проблему решает, что даёт: сейчас экран нового модуля вписывают в компонент приложения руками, а KSP и процессор — в каждую платформу. Забыл `kspDesktop` — Android собирается, а desktop нет. После задачи хватает строки `plugins` в модуле и строки `dependencies` в приложении
- Как встраивается: `strata-dagger` и `strata-dagger-ksp` дополняются, `strata-dagger-gradle` — новая отдельная сборка (`includeBuild`), `strata-dagger-gradle-test` — новый модуль корневой сборки без публикации
- Критерии цели:
  - модуль экранов и приложение подключаются одной строкой `plugins`
  - третий модуль экранов открывается без правки кода приложения
  - экраны модуля, подключённого через другой модуль, попадают в приложение сами
  - `./gradlew build` проверяет это через TestKit; повторный `build` без правок TestKit не запускает
  - `./gradlew publishToMavenLocal` и `publish` публикуют плагин вместе с модулями

## Контекст
- Задействованные файлы:
  - `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/ScreenEntryProcessor.kt` — читает объявления экранов и создаёт модули Dagger
  - `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/` — печать созданного кода: `EntryFile.kt`, `ComponentCode.kt`, `EntryNames.kt`, `StrataNames.kt`
  - `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/fixture/` — компиляция примеров через kctfork
  - `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/` — граф с одним экраном
  - `build-logic/convention/src/main/kotlin/` — `strata.jvm.library`, `strata.publishing`
- Паттерны: созданный код печатают функции `create…File` из пакета `code`; тексты созданных файлов сравниваются целиком; публичный API под дампом `updateLegacyAbi`
- Зависимости: задача опирается на #287 (экран по объявлению), влит в `dev`
- Код плана собран в копии репозитория по блокам: после каждого блока зелёный `check` изменённых модулей, полный `./gradlew build` — после последнего блока, код 0. Полная сборка после блоков 1–7 не запускалась

## Структура файлов
Карта пакетов `strata-dagger` (`io.github.nakulov.strata.dagger`), новые:
- `index` — указатель на модуль экрана
- `app` — пометка компонента приложения
- `stack` — стек экранов

Карта пакетов `strata-dagger-ksp` (`io.github.nakulov.strata.dagger.ksp`), новые:
- `index` — чтение указателей подключённых модулей
- `app` — сборка `StrataAppModule`

Карта пакетов `strata-dagger-gradle` (`io.github.nakulov.strata.dagger.gradle`), новый модуль:
- корень — плагины, которые подключает пользователь
- `artifact` — координаты библиотеки и процессора
- `module` — устройство модуля с Kotlin: Multiplatform, Android, JVM
- `classpath` — видимость зависимостей для компиляций
- `processor` — настройка процессора
- `fixture` (тесты) — настроенный проект Gradle

Карта пакетов `strata-dagger-gradle-test` (`io.github.nakulov.strata.dagger.gradle.test`), новый модуль: один пакет — сборка проекта пользователя; сам проект — в папке `project/`
- Источник структуры: журнал груминга (секция «Архитектура») и `COM-PKG` — в документации проекта структуры нет

Указатель (PR 1):
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/index/ModuleIndex.kt` — указатель на модуль Dagger одного экрана
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/GeneratedApiOptIn.kt` — `createGeneratedApiOptIn(): AnnotationSpec`
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/IndexFile.kt` — `createIndexFile(module): FileSpec`
- Изменить: `…/ksp/code/EntryFile.kt:9` — принимает `names`; `…/ksp/code/StrataNames.kt:17`; `…/ksp/ScreenEntryProcessor.kt:46`
- Изменить: `…/ksp/ScreenEntryProcessorSpec.kt:43`, `ScreenEntryProcessorSpecData.kt` — текст указателя
- Изменить: `strata-dagger/api/android/strata-dagger.api`, `strata-dagger/api/desktop/strata-dagger.api` — дамп (порождает команда)

`StrataAppModule` (PR 2):
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/app/StrataApp.kt` — пометка компонента приложения
- Создать: `…/ksp/index/IndexReader.kt` — `readModules(resolver): List<ClassName>`
- Создать: `…/ksp/code/AppFile.kt` — `createAppFile(packageName, screenModules): FileSpec`
- Создать: `…/ksp/app/AppGenerator.kt` — `generate(resolver, apps, ownModules)`
- Изменить: `…/ksp/ScreenEntryProcessor.kt`, `ScreenEntryProcessorProvider.kt`, `code/StrataNames.kt`; `strata-dagger/…/entry/ScreenEntry.kt` — KDoc
- Создать: `…/ksp/app/AppGeneratorSpec.kt`, `AppGeneratorSpecData.kt` — экраны приложения и ошибки
- Изменить: `…/ksp/fixture/CompileEntry.kt`, `CompiledEntry.kt` — сборка приложения с подключённым модулем
- Изменить: `strata-dagger/src/desktopTest/…/graph/ResultsAppComponent.kt`; два дампа `.api`

Основной стек (PR 3):
- Создать: `strata-dagger/src/commonMain/…/stack/MainStack.kt`, `StackFactory.kt`, `StrataStack.kt`, `NoScreensModule.kt`
- Изменить: `strata-dagger/…/StrataDaggerGeneratedApi.kt:12`, `app/StrataApp.kt`; `…/ksp/code/AppFile.kt`, `ComponentCode.kt:73`, `StrataNames.kt`
- Создать: `strata-dagger/src/desktopTest/…/graph/HomeScreenModule.kt` — экран, собранный руками; `stack/StackFactorySpec.kt` — новый стек на каждый `create()`
- Изменить: `…/graph/ResultsAppComponent.kt`, `ResultsEntrySpecData.kt`; `AppGeneratorSpec.kt`, `AppGeneratorSpecData.kt`; два дампа `.api`

Сборка плагина и Kotlin JVM (PR 4):
- Создать: `build-logic/convention/src/main/kotlin/strata.jvm.gradle.kts` — модуль на Kotlin JVM без публикации; `io/github/nakulov/strata/buildlogic/config/RepositoryFiles.kt` — `findRepositoryFile(name): File`
- Изменить: `build-logic/convention/src/main/kotlin/strata.jvm.library.gradle.kts`, `gradle/libs.versions.toml:30,86`, `detekt-project.yml:7`, `settings.gradle.kts:63`
- Создать: `build.gradle.kts` — задачи корня заходят в сборку плагина
- Создать: `strata-dagger-gradle/settings.gradle.kts`, `build.gradle.kts`, `api/strata-dagger-gradle.api` (порождает команда)
- Создать: `strata-dagger-gradle/src/main/…/StrataDaggerPlugin.kt`, `artifact/StrataArtifacts.kt`, `module/KotlinModule.kt`, `module/KotlinModules.kt`, `module/JvmModule.kt`
- Создать: `strata-dagger-gradle/src/test/…/StrataDaggerPluginSpec.kt`, `StrataDaggerPluginSpecData.kt`, `fixture/ConfigureModule.kt`, `fixture/ConfiguredModule.kt`

Kotlin Multiplatform и Android (PR 5):
- Создать: `strata-dagger-gradle/src/main/…/module/MultiplatformModule.kt`, `AndroidModule.kt`, `AndroidJava.kt`, `KotlinCompilations.kt`
- Изменить: `module/KotlinModule.kt`, `module/KotlinModules.kt`, `module/JvmModule.kt`, `StrataDaggerPlugin.kt`, `build.gradle.kts`, `gradle/libs.versions.toml`; спека, её данные и `fixture/ConfigureModule.kt`

Плагин приложения (PR 6):
- Создать: `strata-dagger-gradle/src/main/…/StrataDaggerAppPlugin.kt`, `classpath/RuntimeVisibility.kt`, `processor/AppPluginMissingArgument.kt`, `module/CompileClasspath.kt`
- Изменить: `StrataDaggerPlugin.kt`, все файлы `module/`, кроме `AndroidJava.kt`; `build.gradle.kts`, дамп `.api`
- Создать: `StrataDaggerAppPluginSpec.kt`, `StrataDaggerAppPluginSpecData.kt`; изменить: `StrataDaggerPluginSpecData.kt`, оба файла `fixture/`
- Изменить: `strata-dagger/README.md` — подключение плагинами, стек, граф в тесте

TestKit (PR 7 и PR 8):
- Изменить: `build-logic/convention/src/main/kotlin/strata.publishing.gradle.kts` — репозиторий в `build/`; `settings.gradle.kts`
- Создать: `strata-dagger-gradle-test/build.gradle.kts`, `src/test/…/UserProject.kt`, `UserBuild.kt`, `UserProjectSpec.kt`, `UserProjectSpecData.kt`
- Создать: `strata-dagger-gradle-test/project/` — проект пользователя: в PR 7 `shared`, `search`, `app-desktop`, в PR 8 `history`, `profile`, `app-android`

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подход и архитектура: подходы — из груминга: указатели и `StrataAppModule`, два плагина, расширенная видимость, TestKit отдельным модулем
- Решения:
  - Имя указателя — из полного имени модуля Dagger, `_` удваивается: пакет у всех указателей один, и `a.b_c` с `a_b.c` не должны совпасть
  - Приложение создаётся, только когда прочитаны все объявления: иначе экран с типом от другого процессора в него не попал бы
  - Экраны приложения процессор берёт напрямую, а не по указателям: KSP показал бы созданные в этой же сборке файлы только на следующем проходе
  - Модули экранов подключаются к компоненту стека, а не к компоненту приложения: у каждого стека свой набор экранов, #276 добавит к нему второй стек
  - Видимость — атрибут `Usage.JAVA_RUNTIME` на classpath компиляции. Ставится в `afterEvaluate`: раньше его перезаписывают Kotlin и Android-плагин (проверено опытом)
  - Процессор узнаёт, что модуль не приложение, по настройке `strata.dagger.appPlugin=missing`. Настройки нет — плагин не подключён вовсе, и ошибки нет
  - `strata.jvm` отделён от `strata.jvm.library`: плагину и TestKit не подходит публикация библиотеки
  - TestKit получает модули из `build/testkit-repository`, а не из `~/.m2`: тест не может взять старый код
  - Тест внутри проекта пользователя — тоже на KotestKit: `gpr.user` и `gpr.key` внутренняя сборка берёт из той же папки Gradle, что и сам репозиторий; в CI их туда уже пишет `build.yml`
  - Внутренняя сборка TestKit — без кеша сборки: исход задачи не зависит от того, что уже собирали на машине
- Как вписывается в систему: `strata-dagger` о Gradle не знает, без плагина всё подключается руками; версия библиотеки равна версии плагина
- Обратная совместимость: не нужна — `strata-dagger` помечен «В разработке»; ручное подключение модулей к `@Component` продолжает работать
- Запасной: видно только подключённое явно, плагин сообщает о пропущенном — переходим, если расширенная видимость откажет на настоящем приложении
- Отклонено: имя модуля из компонента (`AppComponentModule`) — в каждом проекте своё, и не видно, что модуль от Strata
- Отклонено: плагин сам определяет приложение или настройка `isApp` — у desktop нет надёжного признака, а блок настройки легко забыть
- Отклонено: `mainStack().screens` — не видно, что каждый вызов создаёт новый стек
- Отклонено: KSP подключает пользователь — две строки в каждом модуле
- Отклонено: TestKit в сборке плагина с артефактами из `~/.m2` — без публикации тест проверил бы старый код
- Изменено при плане: 8 PR вместо 4 — файлов ≈ 90 вместо 65, по лимиту 20 на PR (согласовано 2026-12-23)
- Минус принят: `publish` на выпуске пишет ещё и в локальные папки `build/testkit-repository`

## Технические детали
- Указатель: `object search_SearchEntryModule` с `@ModuleIndex(module = SearchEntryModule::class)` в пакете `io.github.nakulov.strata.dagger.index`
- `StrataAppModule` — `internal object` в пакете компонента с `@StrataApp`; рядом с PR 3 — `MainStackComponent`
- Опция KSP: `strata.dagger.appPlugin=missing` — только у задач основного кода в модуле без `.app`
- Версия плагина: `-Pversion` доходит до отдельной сборки, `version` корневого `gradle.properties` — нет, поэтому скрипт читает его сам; в плагин версия попадает файлом `strata-dagger-gradle.properties`
- Публикация SNAPSHOT каждый раз создаёт файлы с новым именем: папка TestKit перед публикацией очищается, а тесты сравнивают содержимое, а не имена
- Поток обработки: объявление → модуль Dagger и указатель → процессор приложения читает указатели из classpath и добавляет свои модули → `StrataAppModule` → Dagger собирает граф → `mainStack().create().screens`

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: модуль экрана оставляет указатель на себя
  - [x] Задача 1: указатель `@ModuleIndex`
  - [x] Задача 2: процессор создаёт указатель
  - [x] Приёмка
- PR 2: `StrataAppModule` собирает экраны всех модулей
  - [x] Задача 3: пометка `@StrataApp`
  - [x] Задача 4: процессор создаёт `StrataAppModule`
  - [x] Задача 5: граф `strata-dagger` на `StrataAppModule`
  - [x] Приёмка
- PR 3: приложение получает основной стек с готовыми экранами
  - [x] Задача 6: `mainStack().create().screens`
  - [x] Приёмка
- PR 4: плагин подключает экран к модулю на Kotlin JVM
  - [x] Задача 7: `strata.jvm` без публикации
  - [x] Задача 8: сборка `strata-dagger-gradle`
  - [x] Приёмка
- PR 5: плагин работает в Kotlin Multiplatform и Android
  - [x] Задача 9: платформы Multiplatform и Android
  - [x] Приёмка
- PR 6: приложение подключается своим плагином
  - [x] Задача 10: плагин `.app` и расширенная видимость
  - [x] Задача 11: README
  - [x] Приёмка
- PR 7: TestKit собирает desktop-приложение на опубликованных модулях
  - [x] Задача 12: репозиторий для TestKit
  - [x] Задача 13: проект пользователя с desktop-приложением
  - [x] Приёмка
- PR 8: TestKit проверяет несколько модулей экранов и Android
  - [ ] Задача 14: `history`, `profile` и Android-приложение
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- первый выпуск по тегу: плагин появился в GitHub Packages

## PR 1: модуль экрана оставляет указатель на себя
**Объём:** указатель в `strata-dagger` и его печать в `strata-dagger-ksp`; 10 файлов

### Задача 1: указатель `@ModuleIndex`
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/index/ModuleIndex.kt` — указатель на модуль Dagger одного экрана
- Изменить: `strata-dagger/api/android/strata-dagger.api`, `strata-dagger/api/desktop/strata-dagger.api` — дамп

- [x] 1. Тест: не применим — аннотация без логики, её поведение проверяет задача 2
- [x] 2. Создать `ModuleIndex.kt`:

```kotlin
package io.github.nakulov.strata.dagger.index

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import kotlin.reflect.KClass

/**
 * Указатель на модуль Dagger одного экрана. По указателям приложение находит экраны подключённых модулей.
 *
 * ### Как работает
 * `strata-dagger-ksp` создаёт указатель рядом с модулем экрана. Все указатели лежат в одном пакете, поэтому
 * приложению не нужно знать пакеты экранов.
 *
 * @property module модуль Dagger, который открывает экран
 */
@StrataDaggerGeneratedApi
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.BINARY)
public annotation class ModuleIndex(
    val module: KClass<*>,
)
```

- [x] 3. Запустить `./gradlew :strata-dagger:updateLegacyAbi` — код выхода 0, в обоих дампах появился `ModuleIndex`. Отдельной командой от `check`: вместе Gradle сообщает о неявной зависимости задач
- [x] 4. Запустить `./gradlew :strata-dagger:check` — код выхода 0
- [x] 5. Коммит — «Указатель на модуль экрана»

### Задача 2: процессор создаёт указатель
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/GeneratedApiOptIn.kt` — разрешение на API созданного кода
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/IndexFile.kt` — текст указателя
- Изменить: `…/ksp/code/EntryFile.kt:9`, `…/ksp/code/StrataNames.kt:17`, `…/ksp/ScreenEntryProcessor.kt:46`
- Изменить: `…/ksp/ScreenEntryProcessorSpec.kt:43`, `ScreenEntryProcessorSpecData.kt` — текст и имя указателя

- [x] 1. Падающий тест: текст указателя и имя с подчёркиванием. В `ScreenEntryProcessorSpec.kt` — перед группой `"объявление: …"`:

```kotlin
    withGivens(
        nameFn = { case -> "указатель: ${case.arg1}" },
        case(
            arg1 = "search_SearchEntryModule.kt",
            arg2 = makePlainEntry(),
            arg3 = INDEX_CODE,
        ),
        case(
            arg1 = "search_Found__itemModule.kt",
            arg2 = makeUnderscoreEntry(),
            arg3 = UNDERSCORE_INDEX_CODE,
        ),
    ) { fileName, entry, expected ->
        shouldReturnTest(expected) { compileEntry(SCREEN_CODE, entry).files[fileName] }
    }
```

  В `ScreenEntryProcessorSpecData.kt` — перед `fun makeCompiled()`:

```kotlin
const val INDEX_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package io.github.nakulov.strata.dagger.index

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import kotlin.OptIn
import search.SearchEntryModule

@ModuleIndex(module = SearchEntryModule::class)
public object search_SearchEntryModule
"""

const val UNDERSCORE_INDEX_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package io.github.nakulov.strata.dagger.index

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import kotlin.OptIn
import search.Found_itemModule

@ModuleIndex(module = Found_itemModule::class)
public object search_Found__itemModule
"""
```

  и после `makePlainEntry()`:

```kotlin
fun makeUnderscoreEntry(): String {
    return makeEntryCode(
        modules = "Found_itemModule::class",
        code = "@ScreenEntry internal val found_item = screenEntry<SearchRoute, SearchView, SearchViewModel>()",
    )
}
```

- [x] 2. Запустить `./gradlew :strata-dagger-ksp:test --tests "*ScreenEntryProcessorSpec"` — падают 2 теста группы «указатель»: `Expected "@file:OptIn(StrataDaggerGeneratedApi::class)…`, а файла нет (`null`)
- [x] 3. Минимальный код. Создать `code/GeneratedApiOptIn.kt`:

```kotlin
package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName

// Имя, а не OptIn::class: компилятор не даёт ссылаться на OptIn как на класс.
internal fun createGeneratedApiOptIn(): AnnotationSpec {
    return AnnotationSpec.builder(ClassName(packageName = "kotlin", "OptIn"))
        .addMember(format = "%T::class", StrataNames.generatedApi)
        .build()
}
```

  Создать `code/IndexFile.kt`:

```kotlin
package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.TypeSpec

private const val PACKAGE_SEPARATOR = "."
private const val WORD_SEPARATOR = "_"

// Указатель на модуль экрана: по нему модуль находит приложение. Пакет у всех указателей один, поэтому имя — из
// полного имени модуля. Подчёркивание удваивается, чтобы a.b_c и a_b.c не дали одно имя.
internal fun createIndexFile(module: ClassName): FileSpec {
    val name = module.canonicalName
        .replace(WORD_SEPARATOR, WORD_SEPARATOR + WORD_SEPARATOR)
        .replace(PACKAGE_SEPARATOR, WORD_SEPARATOR)
    val annotation = AnnotationSpec.builder(StrataNames.moduleIndex)
        .addMember(format = "module = %T::class", module)
        .build()
    val index = TypeSpec.objectBuilder(name)
        .addAnnotation(annotation)
        .build()
    return FileSpec.builder(StrataNames.INDEX_PACKAGE, name)
        .addAnnotation(createGeneratedApiOptIn())
        .addType(index)
        .build()
}
```

  `code/StrataNames.kt` — вместо строки `val generatedApi = …`:

```kotlin
    // Общий пакет указателей всех модулей: по нему приложение находит экраны.
    const val INDEX_PACKAGE = "$DAGGER.index"

    val generatedApi = ClassName(DAGGER, "StrataDaggerGeneratedApi")
    val moduleIndex = ClassName(INDEX_PACKAGE, "ModuleIndex")
```

  `code/EntryFile.kt` — убрать импорты `AnnotationSpec` и `ClassName`; начало функции до `.addType(createModule(names))` заменить, остальное не меняется:

```kotlin
// Весь созданный код одного объявления — один файл с именем модуля.
internal fun createEntryFile(entry: ScreenEntryModel, names: EntryNames): FileSpec {
    val file = FileSpec.builder(names.module)
        .addAnnotation(createGeneratedApiOptIn())
```

  `ScreenEntryProcessor.kt` — добавить импорты `io.github.nakulov.strata.dagger.ksp.code.EntryNames` и `io.github.nakulov.strata.dagger.ksp.code.createIndexFile`; в `generate` последнюю строку (`createEntryFile(entry).writeTo(…)`) заменить:

```kotlin
        val dependencies = Dependencies(aggregating = true, source)
        val names = EntryNames(entry.property)
        createEntryFile(entry, names).writeTo(codeGenerator, dependencies)
        createIndexFile(names.module).writeTo(codeGenerator, dependencies)
```

- [x] 4. Запустить `./gradlew :strata-dagger-ksp:test --tests "*ScreenEntryProcessorSpec"` — зелёный
- [x] 5. Запустить `./gradlew :strata-dagger-ksp:check` — код выхода 0 (тесты, detekt, покрытие)
- [x] 6. Коммит — «Процессор создаёт указатель на модуль экрана»

### Приёмка
- [x] Запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check` — код выхода 0
- [x] Что даёт этот PR — проверено: рядом с `SearchEntryModule` создан `search_SearchEntryModule`
- [x] Крайние случаи обработаны: подчёркивание в имени объявления

## PR 2: `StrataAppModule` собирает экраны всех модулей
**Объём:** `@StrataApp`, чтение указателей, `StrataAppModule`, ошибки процессора; 15 файлов

### Задача 3: пометка `@StrataApp`
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/app/StrataApp.kt` — пометка компонента приложения
- Изменить: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/ScreenEntry.kt` — KDoc
- Изменить: два дампа `.api`

- [x] 1. Тест: не применим — аннотация без логики, поведение проверяет задача 4
- [x] 2. Создать `StrataApp.kt`:

```kotlin
package io.github.nakulov.strata.dagger.app

/**
 * Помечает компонент Dagger всего приложения. Для него `strata-dagger-ksp` создаёт `StrataAppModule` со всеми
 * экранами приложения.
 *
 * ### Как работает
 * `StrataAppModule` появляется в пакете компонента. В него входят экраны с `@ScreenEntry` из самого приложения и
 * из всех модулей, которые оно видит. Новый экран попадает в приложение без правки компонента. В одном пакете
 * такой компонент один.
 *
 * ### Пример
 * ```
 * @StrataApp
 * @Component(modules = [StrataAppModule::class])
 * interface AppComponent {
 *
 *     fun screens(): Set<ScreenFactory<*>>
 * }
 * ```
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.BINARY)
public annotation class StrataApp
```

  `ScreenEntry.kt` — KDoc целиком:

```kotlin
/**
 * Помечает объявление экрана. По нему `strata-dagger-ksp` создаёт модуль Dagger, который открывает экран.
 *
 * ### Как работает
 * Ставится на свойство верхнего уровня, значение которого — [screenEntry]. Имя модуля — из имени свойства:
 * `searchEntry` → `SearchEntryModule`. В компонент приложения с `@StrataApp` модуль попадает сам.
 *
 * ### Пример
 * ```
 * @ScreenEntry
 * internal val searchEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()
 * ```
 */
```

- [x] 3. Запустить `./gradlew :strata-dagger:updateLegacyAbi` — код выхода 0, в дампах появился `StrataApp`
- [x] 4. Запустить `./gradlew :strata-dagger:check` — код выхода 0
- [x] 5. Коммит — «Пометка компонента приложения @StrataApp»

### Задача 4: процессор создаёт `StrataAppModule`
- Создать: `…/ksp/index/IndexReader.kt` — чтение указателей; `…/ksp/code/AppFile.kt` — текст модуля; `…/ksp/app/AppGenerator.kt` — сборка и ошибки
- Изменить: `…/ksp/ScreenEntryProcessor.kt`, `ScreenEntryProcessorProvider.kt`, `code/StrataNames.kt`
- Изменить: `…/ksp/fixture/CompileEntry.kt`, `CompiledEntry.kt` — приложение с подключённым модулем
- Создать: `…/ksp/app/AppGeneratorSpec.kt`, `AppGeneratorSpecData.kt` — экраны подключённого модуля и свои, приложение без экранов, ошибки

- [x] 1. Падающий тест. `fixture/CompiledEntry.kt` целиком:

```kotlin
package io.github.nakulov.strata.dagger.ksp.fixture

import java.io.File

// outcome — код выхода и за ним ошибки без пути папки: сбой без сообщения не спутать с успехом.
internal class CompiledEntry(
    val outcome: List<String>,
    val files: Map<String, String>,
    val classesDir: File,
)
```

  `fixture/CompileEntry.kt` — добавить импорты `com.tschuchort.compiletesting.kspProcessorOptions` и `java.io.File`; функцию `compileEntry` вместе с её комментарием и `@OptIn` заменить на:

```kotlin
// Исключение KT-TEST-6: результат компиляции не сравнить с ожидаемым целиком — в нём папки и классы запуска, поэтому
// тесты сравнивают код выхода, строки ошибок и тексты созданных файлов.
internal fun compileEntry(vararg sources: String): CompiledEntry {
    return compile(sources.toList())
}

// Как compileEntry, но с собранным раньше модулем в classpath — так приложение видит подключённый модуль — и с
// настройками, которые процессору передаёт Gradle-плагин.
internal fun compileApp(
    library: CompiledEntry,
    app: String,
    options: Map<String, String> = emptyMap(),
): CompiledEntry {
    return compile(
        listOf(app),
        listOf(library.classesDir),
        options,
    )
}

@OptIn(ExperimentalCompilerApi::class)
private fun compile(
    sources: List<String>,
    classpath: List<File> = emptyList(),
    options: Map<String, String> = emptyMap(),
): CompiledEntry {
    val compilation = KotlinCompilation()
    compilation.sources = sources.mapIndexed { index, code -> SourceFile.kotlin(name = "Source$index.kt", code) }
    compilation.inheritClassPath = true
    compilation.classpaths = classpath
    compilation.jvmTarget = "17"
    compilation.compilerPluginRegistrars = listOf(ComposePluginRegistrar())
    compilation.configureKsp {
        symbolProcessorProviders += ScreenEntryProcessorProvider()
        symbolProcessorProviders += KspComponentProcessor.Provider()
        symbolProcessorProviders += SymbolProcessorProvider { environment ->
            OtherProcessor(environment.codeGenerator)
        }
    }
    compilation.kspProcessorOptions = options.toMutableMap()
    val result = compilation.compile()
    val files = compilation.kspSourcesDir
        .walkTopDown()
        .filter { file -> file.isFile }
        .associate { file -> file.name to file.readText() }
    val exitCode = result.exitCode
    return CompiledEntry(
        outcome = listOf(exitCode.name) + result.findErrors(),
        files = files,
        classesDir = result.outputDirectory,
    )
}
```

  `app/AppGeneratorSpec.kt` целиком:

```kotlin
package io.github.nakulov.strata.dagger.ksp.app

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileApp
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class AppGeneratorSpec : BehaviorSpec({
    // Модуль экранов, подключённый к приложению: один на все случаи, приложение его не меняет.
    val library = compileEntry(SCREEN_CODE, LIBRARY_CODE)

    shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "подключённый модуль собирается")) {
        library.outcome
    }

    withGivens(
        nameFn = { case -> "приложение: ${case.arg1}" },
        case(
            arg1 = "экраны подключённого модуля и свой",
            arg2 = makeOwnEntryApp(),
            arg3 = APP_MODULE_CODE,
        ),
        case(
            arg1 = "тип своего экрана создаёт другой процессор",
            arg2 = makeGeneratedRouterApp(),
            arg3 = APP_MODULE_CODE,
        ),
    ) { _, app, expected ->
        val compiled = compileApp(library, app)
        shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "собирается с Dagger")) {
            compiled.outcome
        }
        shouldReturnTest(expected, options = TestOptions(name = "текст StrataAppModule")) {
            compiled.files["StrataAppModule.kt"]
        }
    }

    withGivens(
        nameFn = { case -> "сборка приложения: ${case.arg1}" },
        case(
            arg1 = "два @StrataApp в одном пакете",
            arg2 = library,
            arg3 = TWO_APPS_CODE,
            arg4 = emptyMap(),
            arg5 = makeAppModuleExists(line = 12),
        ),
        case(
            arg1 = "StrataAppModule в пакете уже есть",
            arg2 = library,
            arg3 = EXISTING_MODULE_APP_CODE,
            arg4 = emptyMap(),
            arg5 = makeAppModuleExists(line = 10),
        ),
        case(
            arg1 = "тесты приложения видят StrataAppModule из основного кода",
            arg2 = compileEntry(SCREEN_CODE, MAIN_CODE),
            arg3 = BARE_APP_CODE,
            arg4 = emptyMap(),
            arg5 = makeAppModuleExists(line = 8),
        ),
        case(
            arg1 = "тип в объявлении не найден",
            arg2 = library,
            arg3 = makeMissingTypeApp(),
            arg4 = emptyMap(),
            arg5 = makeMissingType(),
        ),
        case(
            arg1 = "плагин .app не подключён",
            arg2 = library,
            arg3 = BARE_APP_CODE,
            arg4 = makeMissingPluginOptions(),
            arg5 = makeAppPluginMissing(),
        ),
    ) { _, connected, app, options, expected ->
        shouldReturnTest(expected) {
            val compiled = compileApp(
                connected,
                app,
                options,
            )
            compiled.outcome
        }
    }

    shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "приложение без экранов")) {
        compileEntry(SCREEN_CODE, EMPTY_APP_CODE).outcome
    }
})
```

  `app/AppGeneratorSpecData.kt` целиком:

```kotlin
package io.github.nakulov.strata.dagger.ksp.app

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR

const val LIBRARY_CODE = """
package search

import io.github.nakulov.strata.dagger.entry.*

@ScreenEntry internal val searchEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()
"""

const val APP_MODULE_CODE = """package app

import dagger.Module
import search.SearchEntryModule

@Module(includes = [
  HistoryEntryModule::class,
  SearchEntryModule::class
])
internal object StrataAppModule
"""

const val EMPTY_APP_CODE = """
package app

import dagger.Component
import io.github.nakulov.strata.dagger.app.StrataApp

@StrataApp
@Component(modules = [StrataAppModule::class])
interface AppComponent
"""

// Без StrataAppModule в modules: иначе к ошибке плагина добавилась бы ошибка Dagger о ненайденном модуле.
const val BARE_APP_CODE = """
package app

import dagger.Component
import io.github.nakulov.strata.dagger.app.StrataApp

@StrataApp
@Component
interface AppComponent
"""

const val TWO_APPS_CODE = """
package app

import dagger.Component
import io.github.nakulov.strata.dagger.app.StrataApp

@StrataApp
@Component
interface AppComponent

@StrataApp
@Component
interface OtherAppComponent
"""

const val EXISTING_MODULE_APP_CODE = """
package app

import dagger.Component
import io.github.nakulov.strata.dagger.app.StrataApp

object StrataAppModule

@StrataApp
@Component
interface AppComponent
"""

// Основной код приложения: его StrataAppModule уже создан, а @StrataApp стоит ещё и в тестах того же пакета.
const val MAIN_CODE = """
package app

internal object StrataAppModule
"""

fun makeOwnEntryApp(): String {
    return makeAppCode(
        code = "@ScreenEntry internal val historyEntry = screenEntry<HistoryRoute, SearchView, SearchViewModel>()",
    )
}

fun makeGeneratedRouterApp(): String {
    return makeAppCode(
        code = """
            class HistoryViewModel @Inject constructor() :
                StrataViewModel<SearchViewState, NoEvents, NoActions, GeneratedRouter>(
                    features = emptyList(),
                    eventClass = NoEvents::class,
                ) {
                override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
                override val actions: NoActions = NoActions
            }

            @ScreenEntry internal val historyEntry = screenEntry<HistoryRoute, SearchView, HistoryViewModel>()
        """,
    )
}

fun makeMissingTypeApp(): String {
    return makeAppCode(
        code = "@ScreenEntry internal val historyEntry = screenEntry<HistoryRoute, SearchView, MissingViewModel>()",
    )
}

fun makeMissingPluginOptions(): Map<String, String> {
    return mapOf("strata.dagger.appPlugin" to "missing")
}

fun makeAppModuleExists(line: Int): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source0.kt:$line: StrataAppModule в этом пакете уже есть: перенеси компонент с @StrataApp в другой пакет",
    )
}

// Причина — первой: сообщение Dagger о ненайденном StrataAppModule — только её следствие.
fun makeMissingType(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source0.kt:24: Тип в объявлении экрана не найден, поэтому StrataAppModule не создан",
        "e: [ksp] ComponentProcessingStep was unable to process 'app.AppComponent' because 'StrataAppModule' " +
            "could not be resolved.",
    )
}

fun makeAppPluginMissing(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source0.kt:8: @StrataApp — только в модуле приложения: подключи к нему плагин " +
            "io.github.nakulov.strata.dagger.app",
    )
}

private fun makeAppCode(code: String): String {
    return """
        package app

        import dagger.Component
        import io.github.nakulov.strata.dagger.app.StrataApp
        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.navigation.Route
        import io.github.nakulov.strata.navigation.screen.*
        import io.github.nakulov.strata.screen.news.*
        import io.github.nakulov.strata.screen.view.*
        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
        import javax.inject.Inject
        import kotlinx.coroutines.flow.MutableStateFlow
        import kotlinx.coroutines.flow.StateFlow
        import search.*

        object HistoryRoute : Route

        @StrataApp
        @Component(modules = [StrataAppModule::class])
        interface AppComponent {
            fun screens(): Set<ScreenFactory<*>>
        }

        $code
    """
}
```

- [x] 2. Запустить `./gradlew :strata-dagger-ksp:test --tests "*AppGeneratorSpec"` — падают 10 тестов из 11: Dagger пишет `…'StrataAppModule' could not be resolved`, текста `StrataAppModule` нет (`null`), а вместо ошибок процессора — `OK`. Проходит только «подключённый модуль собирается»
- [x] 3. Минимальный код. `code/StrataNames.kt` — после `INDEX_PACKAGE`:

```kotlin

    // Модуль, который пользователь подключает к компоненту с @StrataApp.
    const val APP_MODULE = "StrataAppModule"
```

  Создать `index/IndexReader.kt`:

```kotlin
package io.github.nakulov.strata.dagger.ksp.index

import com.google.devtools.ksp.KspExperimental
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSAnnotation
import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.ksp.toClassName
import io.github.nakulov.strata.dagger.ksp.code.StrataNames

// Находит модули экранов по указателям подключённых модулей.
internal class IndexReader {

    // Чтение пакета в KSP помечено экспериментальным: другого способа найти классы подключённых модулей у него нет.
    // Порядок — по имени: созданный код не зависит от порядка модулей в classpath.
    @OptIn(KspExperimental::class)
    fun readModules(resolver: Resolver): List<ClassName> {
        return resolver.getDeclarationsFromPackage(StrataNames.INDEX_PACKAGE)
            .flatMap { declaration -> declaration.annotations }
            .filter { annotation -> isModuleIndex(annotation) }
            .map { annotation -> readModule(annotation) }
            .sorted()
            .toList()
    }

    private fun isModuleIndex(annotation: KSAnnotation): Boolean {
        val moduleIndex = StrataNames.moduleIndex
        val type = annotation.annotationType
        return type.resolve()
            .declaration
            .qualifiedName
            ?.asString() == moduleIndex.canonicalName
    }

    private fun readModule(annotation: KSAnnotation): ClassName {
        val module = annotation.arguments
            .first()
            .value as KSType
        return module.toClassName()
    }
}
```

  Создать `code/AppFile.kt`:

```kotlin
package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.joinToCode
import dagger.Module

// Модуль со всеми экранами приложения: его подключает пользователь.
internal fun createAppFile(packageName: String, screenModules: List<ClassName>): FileSpec {
    val includes = screenModules.map { module -> CodeBlock.of(format = "%T::class", module) }
        .joinToCode(separator = ",\n", prefix = "includes = [\n⇥", suffix = "\n⇤]")
    val module = AnnotationSpec.builder(Module::class)
        .addMember(includes)
        .build()
    val appModule = TypeSpec.objectBuilder(StrataNames.APP_MODULE)
        .addModifiers(KModifier.INTERNAL)
        .addAnnotation(module)
        .build()
    return FileSpec.builder(ClassName(packageName, StrataNames.APP_MODULE))
        .addType(appModule)
        .build()
}
```

  Создать `app/AppGenerator.kt`:

```kotlin
package io.github.nakulov.strata.dagger.ksp.app

import com.google.devtools.ksp.getClassDeclarationByName
import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.ksp.writeTo
import io.github.nakulov.strata.dagger.ksp.code.StrataNames
import io.github.nakulov.strata.dagger.ksp.code.createAppFile
import io.github.nakulov.strata.dagger.ksp.index.IndexReader

private const val APP_PLUGIN_OPTION = "strata.dagger.appPlugin"
private const val MISSING = "missing"
private const val APP_PLUGIN_MISSING =
    "@StrataApp — только в модуле приложения: подключи к нему плагин io.github.nakulov.strata.dagger.app"
private const val APP_MODULE_EXISTS =
    "StrataAppModule в этом пакете уже есть: перенеси компонент с @StrataApp в другой пакет"

// Создаёт StrataAppModule для компонента с @StrataApp.
internal class AppGenerator(
    private val codeGenerator: CodeGenerator,
    private val logger: KSPLogger,
    private val options: Map<String, String>,
) {

    private val indexReader = IndexReader()

    // ownModules — экраны самого приложения: их указатели созданы в этой же сборке, и KSP показал бы их не сразу.
    fun generate(
        resolver: Resolver,
        apps: List<KSClassDeclaration>,
        ownModules: Set<ClassName>,
    ) {
        if (apps.isEmpty()) return
        val screenModules = (indexReader.readModules(resolver) + ownModules).distinct()
            .sorted()
        apps.groupBy { app -> getPackage(app) }
            .forEach { (packageName, samePackage) ->
                val error = findError(
                    resolver,
                    packageName,
                    samePackage,
                )
                if (error == null) {
                    generateApp(
                        samePackage.first(),
                        packageName,
                        screenModules,
                    )
                } else {
                    logger.error(error, samePackage.last())
                }
            }
    }

    private fun findError(
        resolver: Resolver,
        packageName: String,
        apps: List<KSClassDeclaration>,
    ): String? {
        val existing = resolver.getClassDeclarationByName(name = "$packageName.${StrataNames.APP_MODULE}")
        return when {
            options[APP_PLUGIN_OPTION] == MISSING -> APP_PLUGIN_MISSING
            existing != null || apps.size > 1 -> APP_MODULE_EXISTS
            else -> null
        }
    }

    private fun generateApp(
        app: KSClassDeclaration,
        packageName: String,
        screenModules: List<ClassName>,
    ) {
        // aggregating: новый экран меняет StrataAppModule, хотя сам компонент не правили.
        val source = requireNotNull(app.containingFile)
        createAppFile(packageName, screenModules).writeTo(codeGenerator, Dependencies(aggregating = true, source))
    }

    private fun getPackage(app: KSClassDeclaration): String {
        val packageName = app.packageName
        return packageName.asString()
    }
}
```

  `ScreenEntryProcessor.kt` целиком:

```kotlin
package io.github.nakulov.strata.dagger.ksp

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.ksp.writeTo
import io.github.nakulov.strata.dagger.ksp.app.AppGenerator
import io.github.nakulov.strata.dagger.ksp.code.EntryNames
import io.github.nakulov.strata.dagger.ksp.code.createEntryFile
import io.github.nakulov.strata.dagger.ksp.code.createIndexFile
import io.github.nakulov.strata.dagger.ksp.entry.EntryReading
import io.github.nakulov.strata.dagger.ksp.entry.ScreenEntryModel
import io.github.nakulov.strata.dagger.ksp.entry.ScreenEntryReader

private const val SCREEN_ENTRY = "io.github.nakulov.strata.dagger.entry.ScreenEntry"
private const val STRATA_APP = "io.github.nakulov.strata.dagger.app.StrataApp"
private const val NOT_SCREEN_ENTRY = "@ScreenEntry ставится на свойство верхнего уровня со значением screenEntry<…>(…)"
private const val UNRESOLVED_ENTRY = "Тип в объявлении экрана не найден, поэтому StrataAppModule не создан"

internal class ScreenEntryProcessor(
    private val codeGenerator: CodeGenerator,
    private val logger: KSPLogger,
    options: Map<String, String>,
) : SymbolProcessor {

    private val reader = ScreenEntryReader()
    private val appGenerator = AppGenerator(
        codeGenerator,
        logger,
        options,
    )
    private val ownModules = mutableSetOf<ClassName>()

    // Объявления, из-за которых приложение ещё не собрано.
    private var blockingEntries = emptyList<KSPropertyDeclaration>()

    // Возвращает объявления, у которых тип ещё не найден: KSP покажет их на следующем проходе. Тип не появился —
    // ошибку на исходной строке показывает компилятор. Приложение ждёт вместе с ними: иначе экран в него не попал бы.
    override fun process(resolver: Resolver): List<KSAnnotated> {
        val readings = resolver.getSymbolsWithAnnotation(SCREEN_ENTRY)
            .filterIsInstance<KSPropertyDeclaration>()
            .associateWith { property -> reader.read(property) }
        readings.forEach { (property, reading) -> applyReading(property, reading) }
        val unresolved = readings.filterValues { reading -> reading == EntryReading.Unresolved }
            .keys
            .toList()
        val apps = resolver.getSymbolsWithAnnotation(STRATA_APP)
            .filterIsInstance<KSClassDeclaration>()
            .toList()
        blockingEntries = if (apps.isEmpty()) emptyList() else unresolved
        return if (unresolved.isEmpty()) {
            appGenerator.generate(
                resolver,
                apps,
                ownModules,
            )
            emptyList()
        } else {
            unresolved + apps
        }
    }

    // Без этой ошибки пользователь увидел бы только сообщение Dagger, что StrataAppModule не найден.
    override fun finish() {
        blockingEntries.forEach { property -> logger.error(UNRESOLVED_ENTRY, property) }
    }

    private fun applyReading(property: KSPropertyDeclaration, reading: EntryReading) {
        when (reading) {
            is EntryReading.Ready -> generate(property, reading.entry)
            is EntryReading.NotScreenEntry -> logger.error(NOT_SCREEN_ENTRY, property)
            is EntryReading.Unresolved -> Unit
        }
    }

    private fun generate(property: KSPropertyDeclaration, entry: ScreenEntryModel) {
        // aggregating: объявление читается при каждой правке модуля. Иначе после правки одного @Component KSP не
        // покажет Dagger созданный раньше модуль экрана, и сборка упадёт.
        val source = requireNotNull(property.containingFile)
        val dependencies = Dependencies(aggregating = true, source)
        val names = EntryNames(entry.property)
        createEntryFile(entry, names).writeTo(codeGenerator, dependencies)
        createIndexFile(names.module).writeTo(codeGenerator, dependencies)
        ownModules += names.module
    }
}
```

  `ScreenEntryProcessorProvider.kt` — первый абзац KDoc и тело `create`:

```kotlin
/**
 * Точка входа процессора. KSP находит её сам, когда модуль подключает `strata-dagger-ksp`. По каждому объявлению с
 * `@ScreenEntry` процессор создаёт модуль Dagger, который открывает экран. Для компонента с `@StrataApp` он создаёт
 * `StrataAppModule` со всеми экранами приложения.
 *
```

```kotlin
    override fun create(environment: SymbolProcessorEnvironment): SymbolProcessor {
        return ScreenEntryProcessor(
            environment.codeGenerator,
            environment.logger,
            environment.options,
        )
    }
```

- [x] 4. Запустить `./gradlew :strata-dagger-ksp:test --tests "*AppGeneratorSpec"` — зелёный
- [x] 5. Запустить `./gradlew :strata-dagger-ksp:check` — код выхода 0
- [x] 6. Коммит — «StrataAppModule собирает экраны всех модулей»

### Задача 5: граф `strata-dagger` на `StrataAppModule`
- Изменить: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/ResultsAppComponent.kt` — экран приходит через `StrataAppModule`

- [x] 1. Тест: прежние проверки `ResultsEntrySpec` на новом компоненте. `ResultsAppComponent.kt` целиком:

```kotlin
package io.github.nakulov.strata.dagger.graph

import dagger.BindsInstance
import dagger.Component
import io.github.nakulov.strata.dagger.app.StrataApp
import io.github.nakulov.strata.navigation.screen.ScreenFactory

@StrataApp
@Component(modules = [StrataAppModule::class])
interface ResultsAppComponent {

    fun screens(): Set<ScreenFactory<*>>

    // Вложенный вопреки KT-CLASS-9: Dagger требует объявлять фабрику внутри компонента.
    @Component.Factory
    interface Factory {

        fun create(@BindsInstance probe: PartsProbe): ResultsAppComponent
    }
}
```

- [x] 2. Запустить `./gradlew :strata-dagger:desktopTest` — зелёный: экран по-прежнему открывается, но модуль в компонент не вписан
- [x] 3. Запустить `./gradlew :strata-dagger:check` — код выхода 0
- [x] 4. Коммит — «Тестовый граф strata-dagger получает экраны из StrataAppModule»

### Приёмка
- [x] Запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check` — код выхода 0
- [x] Что даёт этот PR — проверено: в `StrataAppModule` — экраны подключённого модуля и самого приложения
- [x] Крайние случаи обработаны: тип от другого процессора, приложение без экранов, два `@StrataApp` в пакете, готовый `StrataAppModule`, `@StrataApp` ещё и в тестах приложения, ненайденный тип, нет плагина `.app`

## PR 3: приложение получает основной стек с готовыми экранами
**Объём:** пакет `stack` в `strata-dagger` и компонент стека в созданном коде; 17 файлов

### Задача 6: `mainStack().create().screens`
Одна задача: созданный код ссылается на новые классы библиотеки, а их покрытие дают тесты графа.
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/stack/MainStack.kt`, `StackFactory.kt`, `StrataStack.kt`, `NoScreensModule.kt`
- Изменить: `…/dagger/StrataDaggerGeneratedApi.kt:12`, `…/dagger/app/StrataApp.kt` — KDoc
- Изменить: `…/ksp/code/AppFile.kt`, `ComponentCode.kt:73`, `StrataNames.kt`
- Изменить: `…/ksp/app/AppGeneratorSpec.kt`, `AppGeneratorSpecData.kt` — текст с компонентом стека, экран, собранный руками
- Создать: `strata-dagger/src/desktopTest/…/graph/HomeScreenModule.kt`, `stack/StackFactorySpec.kt`; изменить: `graph/ResultsAppComponent.kt`, `graph/ResultsEntrySpecData.kt`
- Изменить: два дампа `.api`

- [x] 1. Падающий тест. `AppGeneratorSpec.kt` — первый случай группы «сборка приложения»:

```kotlin
        case(
            arg1 = "экран собран руками",
            arg2 = library,
            arg3 = makeHandMadeScreenApp(),
            arg4 = emptyMap(),
            arg5 = makeCompiled(),
        ),
```

  `AppGeneratorSpecData.kt` — заменить `APP_MODULE_CODE` и `EMPTY_APP_CODE`:

```kotlin
const val APP_MODULE_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package app

import dagger.Module
import dagger.Provides
import dagger.Subcomponent
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.stack.MainStack
import io.github.nakulov.strata.dagger.stack.NoScreensModule
import io.github.nakulov.strata.dagger.stack.StackFactory
import io.github.nakulov.strata.dagger.stack.StrataStack
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import kotlin.OptIn
import kotlin.collections.Set
import search.SearchEntryModule

@Module(subcomponents = [MainStackComponent::class])
internal object StrataAppModule {
  @Provides
  public fun provideMainStack(components: MainStackComponent.Factory): StackFactory<MainStack> = StackFactory { StrataStack(components.create().screens()) }
}

@Subcomponent(modules = [
  NoScreensModule::class,
  HistoryEntryModule::class,
  SearchEntryModule::class,
])
internal interface MainStackComponent {
  public fun screens(): Set<ScreenFactory<*>>

  @Subcomponent.Factory
  public interface Factory {
    public fun create(): MainStackComponent
  }
}
"""

const val EMPTY_APP_CODE = """
package app

import dagger.Component
import io.github.nakulov.strata.dagger.app.StrataApp
import io.github.nakulov.strata.dagger.stack.MainStack
import io.github.nakulov.strata.dagger.stack.StackFactory

@StrataApp
@Component(modules = [StrataAppModule::class])
interface AppComponent {
    fun mainStack(): StackFactory<MainStack>
}
"""
```

  после `makeGeneratedRouterApp()` добавить:

```kotlin
// Ошибка Dagger о нехватке ScreenFactory здесь значила бы, что компонент стека не видит экран приложения.
fun makeHandMadeScreenApp(): String {
    return makeAppCode(
        appModules = "StrataAppModule::class, HandMadeModule::class",
        code = """
            @Module
            object HandMadeModule {
                @Provides
                @IntoSet
                fun provideHistory(): ScreenFactory<*> = screen<HistoryRoute> { _ -> }
            }
        """,
    )
}
```

  в `makeMissingType()` строку `Source0.kt:24` заменить на `Source0.kt:28`; `makeAppCode` заменить:

```kotlin
private fun makeAppCode(code: String, appModules: String = "StrataAppModule::class"): String {
    return """
        package app

        import dagger.Component
        import dagger.Module
        import dagger.Provides
        import dagger.multibindings.IntoSet
        import io.github.nakulov.strata.dagger.app.StrataApp
        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.dagger.stack.*
        import io.github.nakulov.strata.navigation.Route
        import io.github.nakulov.strata.navigation.screen.*
        import io.github.nakulov.strata.screen.news.*
        import io.github.nakulov.strata.screen.view.*
        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
        import javax.inject.Inject
        import kotlinx.coroutines.flow.MutableStateFlow
        import kotlinx.coroutines.flow.StateFlow
        import search.*

        object HistoryRoute : Route

        @StrataApp
        @Component(modules = [$appModules])
        interface AppComponent {
            fun mainStack(): StackFactory<MainStack>
        }

        $code
    """
}
```

- [x] 2. Запустить `./gradlew :strata-dagger-ksp:test --tests "*AppGeneratorSpec"` — падают 6 тестов: `expected:<["OK"]> but was:<["COMPILATION_ERROR", "…'StackFactory' could not be resolved."]>` и текст `StrataAppModule`
- [x] 3. Библиотека. `StrataDaggerGeneratedApi.kt` — вместо строки `@Target(…)`:

```kotlin
@Target(
    AnnotationTarget.CLASS,
    AnnotationTarget.CONSTRUCTOR,
    AnnotationTarget.FUNCTION,
)
```

  Создать `stack/MainStack.kt`:

```kotlin
package io.github.nakulov.strata.dagger.stack

/**
 * Основной стек приложения. Интерфейс только называет стек в типе [StackFactory], реализовывать его не нужно.
 */
public interface MainStack
```

  Создать `stack/StackFactory.kt`:

```kotlin
package io.github.nakulov.strata.dagger.stack

/**
 * Создаёт стек [STACK]. Фабрику даёт компонент приложения с `@StrataApp`.
 *
 * ### Как работает
 * Каждый вызов [create] даёт новый стек, поэтому результат хранят: в Activity — через `by lazy`, в `@Composable` —
 * через `remember`.
 *
 * ### Пример
 * ```
 * class MainActivity : ComponentActivity() {
 *
 *     private val screens: Screens by lazy {
 *         appComponent.mainStack()
 *             .create()
 *             .screens
 *     }
 * }
 * ```
 *
 * @param STACK какой стек создаётся, например [MainStack]
 */
public fun interface StackFactory<STACK> {

    /**
     * Создаёт новый стек.
     *
     * @return стек с готовым набором экранов
     */
    public fun create(): StrataStack
}
```

  Создать `stack/StrataStack.kt`:

```kotlin
package io.github.nakulov.strata.dagger.stack

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.Screens

/**
 * Один стек экранов. Его создаёт [StackFactory].
 *
 * ### Пример
 * ```
 * val stack = appComponent.mainStack()
 *     .create()
 * val screens = stack.screens
 * ```
 *
 * @param factories описания экранов, по одному на класс маршрута
 * @throws IllegalArgumentException если два экрана открываются одним маршрутом
 */
public class StrataStack
@StrataDaggerGeneratedApi
public constructor(
    factories: Set<ScreenFactory<*>>,
) {

    /**
     * Все экраны стека. Набор передают держателю навигации.
     */
    public val screens: Screens = Screens(factories)
}
```

  Создать `stack/NoScreensModule.kt`:

```kotlin
package io.github.nakulov.strata.dagger.stack

import dagger.Module
import dagger.multibindings.Multibinds
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.navigation.screen.ScreenFactory

/**
 * Модуль Dagger с пустым набором экранов. С ним приложение, в котором ещё нет экранов, собирается без ошибки.
 */
@StrataDaggerGeneratedApi
@Module
public interface NoScreensModule {

    /**
     * Объявляет набор экранов стека. Экраны добавляют в него их модули.
     *
     * @return набор экранов; пустой, если экранов нет
     */
    @Multibinds
    public fun screens(): Set<ScreenFactory<*>>
}
```

  `app/StrataApp.kt` — в KDoc перед `### Пример` добавить абзац, а в примере строку `fun screens(): …` заменить:

```kotlin
 * Экран, собранный руками, кладут в граф через `@Provides @IntoSet` с типом `ScreenFactory<*>`.
 *
```

```kotlin
 *     fun mainStack(): StackFactory<MainStack>
```

- [x] 4. Процессор. `code/StrataNames.kt` — после `DAGGER_SCREEN` и после `moduleIndex`:

```kotlin
private const val DAGGER_STACK = "$DAGGER.stack"
```

```kotlin
    val mainStack = ClassName(DAGGER_STACK, "MainStack")
    val stackFactory = ClassName(DAGGER_STACK, "StackFactory")
    val strataStack = ClassName(DAGGER_STACK, "StrataStack")
    val noScreensModule = ClassName(DAGGER_STACK, "NoScreensModule")
```

  `code/ComponentCode.kt:73` — функция становится общей, тело не меняется:

```kotlin
// Фабрика компонента: instances — объекты, которые он получает при создании.
internal fun createFactory(component: ClassName, instances: List<Pair<String, TypeName>>): TypeSpec {
```

  `code/AppFile.kt` целиком:

```kotlin
package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.SET
import com.squareup.kotlinpoet.STAR
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.joinToCode
import dagger.Module
import dagger.Provides
import dagger.Subcomponent

private const val SCREENS = "screens"

// Граф экранов приложения: модуль, который подключает пользователь, и компонент основного стека.
internal fun createAppFile(packageName: String, screenModules: List<ClassName>): FileSpec {
    val component = ClassName(packageName, "MainStackComponent")
    return FileSpec.builder(ClassName(packageName, StrataNames.APP_MODULE))
        .addAnnotation(createGeneratedApiOptIn())
        .addType(createAppModule(component))
        .addType(createStackComponent(component, screenModules))
        .build()
}

private fun createAppModule(component: ClassName): TypeSpec {
    val module = AnnotationSpec.builder(Module::class)
        .addMember(format = EntryNames.SUBCOMPONENTS_FORMAT, component)
        .build()
    val stackFactory = StrataNames.stackFactory
        .parameterizedBy(StrataNames.mainStack)
    val provideMainStack = FunSpec.builder(name = "provideMainStack")
        .addAnnotation(Provides::class)
        .addParameter(EntryNames.COMPONENTS, component.nestedClass(EntryNames.FACTORY))
        .returns(stackFactory)
        .addStatement(
            format = "return·%T·{·%T(${EntryNames.COMPONENTS}.${EntryNames.CREATE}().$SCREENS())·}",
            StrataNames.stackFactory,
            StrataNames.strataStack,
        )
        .build()
    return TypeSpec.objectBuilder(StrataNames.APP_MODULE)
        .addModifiers(KModifier.INTERNAL)
        .addAnnotation(module)
        .addFunction(provideMainStack)
        .build()
}

// Экраны, собранные руками, лежат в компоненте приложения: Dagger сам складывает их с экранами этого компонента.
private fun createStackComponent(component: ClassName, screenModules: List<ClassName>): TypeSpec {
    val modules = (listOf(StrataNames.noScreensModule) + screenModules)
        .map { module -> CodeBlock.of(format = "%T::class", module) }
        .joinToCode(
            separator = ",\n",
            prefix = "modules = [\n⇥",
            suffix = ",\n⇤]",
        )
    val subcomponent = AnnotationSpec.builder(Subcomponent::class)
        .addMember(modules)
        .build()
    val screenFactory = StrataNames.screenFactory
        .parameterizedBy(STAR)
    val screens = FunSpec.builder(SCREENS)
        .addModifiers(KModifier.ABSTRACT)
        .returns(SET.parameterizedBy(screenFactory))
        .build()
    return TypeSpec.interfaceBuilder(component)
        .addModifiers(KModifier.INTERNAL)
        .addAnnotation(subcomponent)
        .addFunction(screens)
        .addType(createFactory(component, instances = emptyList()))
        .build()
}
```

- [x] 5. Тест графа. Создать `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/HomeScreenModule.kt`:

```kotlin
package io.github.nakulov.strata.dagger.graph

import androidx.compose.foundation.text.BasicText
import dagger.Module
import dagger.Provides
import dagger.multibindings.IntoSet
import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.screen

// Экран без объявления, собранный руками: в граф его кладёт само приложение.
@Module
object HomeScreenModule {

    @Provides
    @IntoSet
    fun provideHome(): ScreenFactory<*> {
        return screen<SearchRoute.Home> { _ -> BasicText(text = "Поиск") }
    }
}
```

  `graph/ResultsAppComponent.kt` — импорт `ScreenFactory` заменить на `io.github.nakulov.strata.dagger.stack.MainStack` и `io.github.nakulov.strata.dagger.stack.StackFactory`, компонент:

```kotlin
@StrataApp
@Component(modules = [StrataAppModule::class, HomeScreenModule::class])
interface ResultsAppComponent {

    fun mainStack(): StackFactory<MainStack>
```

  `graph/ResultsEntrySpecData.kt` — убрать импорты `BasicText`, `Screens`, `screen`; добавить `io.github.nakulov.strata.dagger.stack.MainStack` и `io.github.nakulov.strata.dagger.stack.StackFactory`; `makeResultsHolder` заменить на две функции:

```kotlin
fun makeResultsHolder(probe: PartsProbe, logger: StrataNavigationLogger): NavigationHolder {
    val stack = makeMainStack(probe).create()
    return testNavigationHolder(
        stack.screens,
        SearchRoute.Home,
        logger,
    )
}

fun makeMainStack(probe: PartsProbe): StackFactory<MainStack> {
    return DaggerResultsAppComponent.factory()
        .create(probe)
        .mainStack()
}
```

  Создать `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/stack/StackFactorySpec.kt`:

```kotlin
package io.github.nakulov.strata.dagger.stack

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.dagger.graph.makeMainStack
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.types.beTheSameInstanceAs
import io.mockk.mockk

class StackFactorySpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val mainStack = makeMainStack(probe = mockk())
    val screens = mainStack.create()
        .screens

    shouldReturnTest(
        expected = beTheSameInstanceAs(screens).invert(),
        options = TestOptions(name = "каждый стек — со своим набором экранов"),
    ) {
        mainStack.create()
            .screens
    }
})
```

- [x] 6. Запустить `./gradlew :strata-dagger-ksp:test :strata-dagger:desktopTest` — зелёный
- [x] 7. Запустить `./gradlew :strata-dagger:updateLegacyAbi` — код выхода 0, в дампах — пакет `stack`
- [x] 8. Запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check` — код выхода 0
- [x] 9. Коммит — «Приложение берёт из графа основной стек»

### Приёмка
- [x] Запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check` — код выхода 0
- [x] Что даёт этот PR — проверено: `mainStack().create().screens` открывает экран из объявления и экран, собранный руками
- [x] Крайние случаи обработаны: приложение без экранов, новый набор экранов на каждый `create()`

## PR 4: плагин подключает экран к модулю на Kotlin JVM
**Объём:** отдельная сборка `strata-dagger-gradle` с плагином `io.github.nakulov.strata.dagger` для Kotlin JVM и её связь с корнем; 19 файлов

### Задача 7: `strata.jvm` без публикации
- Создать: `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/config/RepositoryFiles.kt` — поиск общего файла репозитория
- Создать: `build-logic/convention/src/main/kotlin/strata.jvm.gradle.kts` — модуль на Kotlin JVM
- Изменить: `build-logic/convention/src/main/kotlin/strata.jvm.library.gradle.kts` — поверх `strata.jvm`
- Изменить: `gradle/libs.versions.toml:86` — плагины `strata-jvm`, `strata-publishing`

- [x] 1. Тест: прежние проверки `strata-dagger-ksp` и `strata-detekt` — они собираются через `strata.jvm.library`, поведение не меняется
- [x] 2. Код. Создать `RepositoryFiles.kt`:

```kotlin
package io.github.nakulov.strata.buildlogic.config

import org.gradle.api.Project
import java.io.File

// Общий файл репозитория. strata-dagger-gradle — отдельная сборка: для неё он лежит на уровень выше корня сборки.
internal fun Project.findRepositoryFile(name: String): File {
    return listOf(rootDir, rootDir.parentFile)
        .map { directory -> directory.resolve(name) }
        .first { file -> file.exists() }
}
```

  Создать `strata.jvm.gradle.kts`:

```kotlin
import io.github.nakulov.strata.buildlogic.config.StrataBuild
import io.github.nakulov.strata.buildlogic.config.findRepositoryFile
import io.github.nakulov.strata.buildlogic.config.libs

// Модуль Strata на Kotlin JVM, а не KMP: для инструментов сборки. Тесты Kotest на JUnit Platform и detekt с правилами
// проекта. Порог `standards { coverageMinBound }` задаёт модуль. Применяют strata.jvm.library, strata-dagger-gradle
// и strata-dagger-gradle-test.
plugins {
    id(/* id = */ "org.jetbrains.kotlin.jvm")
    id(/* id = */ "standards.kotlin")
}

kotlin {
    jvmToolchain(StrataBuild.JVM_VERSION)
}

dependencies {
    testImplementation(libs.kotestkit)
}

tasks.withType<Test>()
    .configureEach {
        useJUnitPlatform()
    }

// Правила проекта поверх стандарта — как в strata.multiplatform.
detekt {
    config.from(findRepositoryFile(name = "detekt-project.yml"))
}
```

  `strata.jvm.library.gradle.kts` — убрать оба импорта, `jvmToolchain(…)`, блоки `dependencies`, `tasks.withType<Test>()` и `detekt`; блок `publishing` не меняется. Начало файла до него:

```kotlin
// Библиотечный модуль strata-* на Kotlin JVM (strata.jvm) с публикацией (strata.publishing). Порог
// `standards { coverageMinBound }` задаёт модуль.
plugins {
    id(/* id = */ "strata.jvm")
    id(/* id = */ "strata.publishing")
}

kotlin {
    explicitApi()
}

java {
    withSourcesJar()
}
```

  `gradle/libs.versions.toml`, раздел плагинов build-logic — строка до и строка после `strata-jvm-library`:

```toml
strata-jvm = { id = "strata.jvm" }
strata-jvm-library = { id = "strata.jvm.library" }
strata-publishing = { id = "strata.publishing" }
```

- [x] 3. Запустить `./gradlew :strata-dagger-ksp:check :strata-detekt:check` — код выхода 0
- [x] 4. Коммит — «Модуль на Kotlin JVM отделён от публикации»

### Задача 8: сборка `strata-dagger-gradle`
- Создать: `strata-dagger-gradle/settings.gradle.kts`, `strata-dagger-gradle/build.gradle.kts` — отдельная сборка
- Создать: `build.gradle.kts` в корне; изменить: `settings.gradle.kts:63`, `detekt-project.yml:7`, `gradle/libs.versions.toml:30`
- Создать: `strata-dagger-gradle/src/main/kotlin/io/github/nakulov/strata/dagger/gradle/StrataDaggerPlugin.kt` — плагин модуля экранов
- Создать: `…/gradle/artifact/StrataArtifacts.kt` — координаты; `…/gradle/module/KotlinModule.kt`, `KotlinModules.kt`, `JvmModule.kt` — устройство модуля
- Создать: `strata-dagger-gradle/src/test/…/StrataDaggerPluginSpec.kt`, `StrataDaggerPluginSpecData.kt`, `fixture/ConfigureModule.kt`, `fixture/ConfiguredModule.kt` — куда подключены библиотека и процессор, модуль без Kotlin
- Создать: `strata-dagger-gradle/api/strata-dagger-gradle.api` — дамп (порождает команда)

- [x] 1. Сборка. `gradle/libs.versions.toml` — после `detekt-gradle-plugin`:

```toml

# Gradle-плагин (strata-dagger-gradle)
kotlin-gradle-plugin = { module = "org.jetbrains.kotlin:kotlin-gradle-plugin", version.ref = "kotlin" }
ksp-gradle-plugin = { module = "com.google.devtools.ksp:symbol-processing-gradle-plugin", version.ref = "ksp" }
```

  `detekt-project.yml` — после строки `'**/strata-dagger/src/*Main/**'`:

```yaml
      - '**/strata-dagger-gradle/src/main/**'
```

  `settings.gradle.kts` корня — после `rootProject.name = "strata"`:

```kotlin

includeBuild(/* rootProject = */ "strata-dagger-gradle")
```

  Создать `build.gradle.kts` в корне:

```kotlin
// strata-dagger-gradle — отдельная сборка: команды корня сами в неё не заходят. Без этих задач CI и выпуск
// пропустили бы плагин.
val pluginBuild: IncludedBuild = gradle.includedBuild(/* name = */ "strata-dagger-gradle")

listOf(
    "build",
    "check",
    "publish",
    "publishToMavenLocal",
).forEach { taskName ->
    tasks.register(taskName) {
        dependsOn(pluginBuild.task(":$taskName"))
    }
}
```

  Создать `strata-dagger-gradle/settings.gradle.kts`:

```kotlin
// Отдельная сборка: плагин нужен корневой сборке раньше, чем она настроит свои модули.
pluginManagement {
    includeBuild(/* rootProject = */ "../build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
        // standards.kotlin публикуется только в GitHub Packages: без gpr.user/gpr.key не скачать.
        maven {
            url = uri(/* path = */ "https://maven.pkg.github.com/Nakulov/engineering-standards")
            credentials {
                username = providers.gradleProperty(/* propertyName = */ "gpr.user")
                    .orNull
                password = providers.gradleProperty(/* propertyName = */ "gpr.key")
                    .orNull
            }
            // Маркер плагина — группа standards.kotlin, сам плагин и правила detekt — io.github.nakulov.standards.
            content {
                includeGroup(/* group = */ "standards.kotlin")
                includeGroup(/* group = */ "io.github.nakulov.standards")
            }
        }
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
    versionCatalogs {
        create(/* name = */ "libs") {
            // Один каталог на все сборки репозитория.
            from(files("../gradle/libs.versions.toml"))
        }
    }
}

rootProject.name = "strata-dagger-gradle"
```

  Создать `strata-dagger-gradle/build.gradle.kts`:

```kotlin
import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation
import java.util.Properties

plugins {
    `java-gradle-plugin`
    alias(libs.plugins.strata.jvm)
    alias(libs.plugins.strata.publishing)
}

// -Pversion доходит сюда сам, а gradle.properties корня — нет: у отдельной сборки свои свойства.
if (version == Project.DEFAULT_VERSION) {
    val propertiesFile = layout.projectDirectory
        .file(/* path = */ "../gradle.properties")
    val rootProperties = providers.fileContents(propertiesFile)
        .asText
        .map { text ->
            val properties = Properties()
            properties.load(text.reader())
            properties
        }
    version = rootProperties.get()
        .getProperty(/* key = */ "version")
}

kotlin {
    explicitApi()
    // Плагин подключает потребитель: публичный API под контролем, как у strata.library.
    @OptIn(ExperimentalAbiValidation::class)
    abiValidation()
}

java {
    withSourcesJar()
}

tasks.check {
    dependsOn("checkLegacyAbi")
}

gradlePlugin {
    plugins {
        create(/* name = */ "strataDagger") {
            id = "io.github.nakulov.strata.dagger"
            implementationClass = "io.github.nakulov.strata.dagger.gradle.StrataDaggerPlugin"
        }
    }
}

// Плагин подключает strata-dagger и процессор своей версии: он узнаёт её из этого файла.
val pluginVersion = version.toString()
val versionDirectory: Provider<Directory> = layout.buildDirectory
    .dir(/* path = */ "generated/version")
val writeVersion = tasks.register<WriteProperties>(/* name = */ "writeVersion") {
    destinationFile = versionDirectory.map { directory ->
        directory.file(/* path = */ "strata-dagger-gradle.properties")
    }
    property(/* name = */ "version", pluginVersion)
}

sourceSets.main {
    resources.srcDir(files(versionDirectory).builtBy(writeVersion))
}

dependencies {
    // KSP приносит плагин: пользователь его не подключает.
    implementation(libs.ksp.gradle.plugin)

    testImplementation(libs.kotlin.gradle.plugin)
}

// Порог — замер (KT-TEST-7): поднимается, не снижается.
standards {
    coverageMinBound = 100
}
```

- [x] 2. Тест. Создать `fixture/ConfiguredModule.kt`:

```kotlin
package io.github.nakulov.strata.dagger.gradle.fixture

// Что плагин сделал с модулем: к каким конфигурациям подключил библиотеку и процессор.
internal data class ConfiguredModule(
    val library: List<String>,
    val processor: List<String>,
)
```

  Создать `fixture/ConfigureModule.kt`:

```kotlin
package io.github.nakulov.strata.dagger.gradle.fixture

import io.kotest.assertions.throwables.shouldThrowExactly
import org.gradle.api.Project
import org.gradle.api.ProjectConfigurationException
import org.gradle.api.internal.project.ProjectInternal
import org.gradle.testfixtures.ProjectBuilder

private const val LIBRARY = "strata-dagger"
private const val PROCESSOR = "strata-dagger-ksp"

// Исключение KT-TEST-6: проект Gradle с ожидаемым целиком не сравнить, поэтому настроенный модуль переводится в списки
// имён. evaluate() — внутренняя функция Gradle: без неё afterEvaluate плагинов не выполнится.
internal fun configureModule(pluginId: String, setupConsumer: (Project) -> Unit): ConfiguredModule {
    val project = ProjectBuilder.builder()
        .withName(/* name = */ "search")
        .build()
    setupConsumer(project)
    project.pluginManager
        .apply(pluginId)
    (project as ProjectInternal).evaluate()
    return ConfiguredModule(
        library = findConfigurations(project, LIBRARY),
        processor = findConfigurations(project, PROCESSOR),
    )
}

// Сообщение плагина Gradle прячет в причину: сверху — общее «A problem occurred configuring root project».
internal fun findConfigurationError(pluginId: String, setupConsumer: (Project) -> Unit): String? {
    val error = shouldThrowExactly<ProjectConfigurationException> { configureModule(pluginId, setupConsumer) }
    return error.cause
        ?.message
}

private fun findConfigurations(project: Project, artifact: String): List<String> {
    return project.configurations
        .filter { configuration ->
            configuration.dependencies
                .any { dependency -> dependency.name == artifact }
        }
        .map { configuration -> configuration.name }
        .sorted()
}
```

  Создать `StrataDaggerPluginSpec.kt`:

```kotlin
package io.github.nakulov.strata.dagger.gradle

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.dagger.gradle.fixture.configureModule
import io.github.nakulov.strata.dagger.gradle.fixture.findConfigurationError
import io.kotest.core.spec.style.BehaviorSpec

class StrataDaggerPluginSpec : BehaviorSpec({
    shouldReturnTest(
        expected = makeJvmModule(),
        options = TestOptions(name = "Kotlin JVM: подключает библиотеку и процессор"),
    ) {
        configureModule(MODULE_PLUGIN, makeJvmSetup())
    }

    shouldReturnTest(expected = NO_KOTLIN_MESSAGE, options = TestOptions(name = "модуль без Kotlin — ошибка")) {
        findConfigurationError(MODULE_PLUGIN, makeNoKotlinSetup())
    }
})
```

  Создать `StrataDaggerPluginSpecData.kt`:

```kotlin
package io.github.nakulov.strata.dagger.gradle

import io.github.nakulov.strata.dagger.gradle.fixture.ConfiguredModule
import org.gradle.api.Project

const val MODULE_PLUGIN = "io.github.nakulov.strata.dagger"
const val NO_KOTLIN_MESSAGE =
    "Плагин io.github.nakulov.strata.dagger работает в модуле с Kotlin: подключи Kotlin JVM. Модуль: :"

fun makeJvmSetup(): (Project) -> Unit {
    return { project ->
        project.pluginManager
            .apply(/* pluginId = */ "org.jetbrains.kotlin.jvm")
    }
}

fun makeNoKotlinSetup(): (Project) -> Unit {
    return { project ->
        project.pluginManager
            .apply(/* pluginId = */ "java")
    }
}

internal fun makeJvmModule(): ConfiguredModule {
    return ConfiguredModule(
        library = listOf(element = "implementation"),
        processor = listOf("ksp", "kspTest"),
    )
}
```

- [x] 3. Минимальный код. Создать `artifact/StrataArtifacts.kt`:

```kotlin
package io.github.nakulov.strata.dagger.gradle.artifact

import java.util.Properties

private const val GROUP = "io.github.nakulov.strata"
private const val VERSION_FILE = "/strata-dagger-gradle.properties"

// Библиотека и процессор той же версии, что и плагин: он выпускается вместе с ними.
internal object StrataArtifacts {

    val library: String = "$GROUP:strata-dagger:${readVersion()}"
    val processor: String = "$GROUP:strata-dagger-ksp:${readVersion()}"

    private fun readVersion(): String {
        val properties = Properties()
        StrataArtifacts::class.java
            .getResourceAsStream(VERSION_FILE)
            .use { stream -> properties.load(stream) }
        return properties.getProperty(/* key = */ "version")
    }
}
```

  Создать `module/KotlinModule.kt`:

```kotlin
package io.github.nakulov.strata.dagger.gradle.module

// Модуль с Kotlin глазами плагина: куда подключать библиотеку и процессор.
internal interface KotlinModule {

    companion object {

        const val JVM_PLUGIN = "org.jetbrains.kotlin.jvm"

        val PLUGINS: List<String> = listOf(element = JVM_PLUGIN)
    }

    // Куда модуль подключает strata-dagger.
    val dependencyConfiguration: String

    // Имена конфигураций KSP: по одной на платформу и на её тесты.
    fun onProcessorConfiguration(nameConsumer: (String) -> Unit)
}
```

  Создать `module/KotlinModules.kt`:

```kotlin
package io.github.nakulov.strata.dagger.gradle.module

import org.gradle.api.Project

// Вызывает moduleConsumer, когда к модулю подключён Kotlin: порядок плагинов в блоке plugins не важен.
internal fun Project.onKotlinModule(moduleConsumer: (KotlinModule) -> Unit) {
    pluginManager.withPlugin(KotlinModule.JVM_PLUGIN) { moduleConsumer(JvmModule()) }
}
```

  Создать `module/JvmModule.kt`:

```kotlin
package io.github.nakulov.strata.dagger.gradle.module

internal class JvmModule : KotlinModule {

    override val dependencyConfiguration: String = "implementation"

    override fun onProcessorConfiguration(nameConsumer: (String) -> Unit) {
        listOf("ksp", "kspTest").forEach { name -> nameConsumer(name) }
    }
}
```

  Создать `StrataDaggerPlugin.kt`:

```kotlin
package io.github.nakulov.strata.dagger.gradle

import io.github.nakulov.strata.dagger.gradle.artifact.StrataArtifacts
import io.github.nakulov.strata.dagger.gradle.module.KotlinModule
import io.github.nakulov.strata.dagger.gradle.module.onKotlinModule
import org.gradle.api.GradleException
import org.gradle.api.Plugin
import org.gradle.api.Project

private const val KSP_PLUGIN = "com.google.devtools.ksp"
private const val NO_KOTLIN =
    "Плагин io.github.nakulov.strata.dagger работает в модуле с Kotlin: подключи Kotlin JVM. Модуль: "

/**
 * Плагин модуля экранов, id `io.github.nakulov.strata.dagger`. Он подключает `strata-dagger`, KSP и процессор
 * `strata-dagger-ksp` к модулю и к его тестам.
 *
 * ### Как работает
 * Работает в Kotlin JVM. Версия `strata-dagger` равна версии плагина.
 *
 * ### Пример
 * ```
 * plugins {
 *     id("org.jetbrains.kotlin.jvm")
 *     id("io.github.nakulov.strata.dagger") version "<версия>"
 * }
 * ```
 */
public class StrataDaggerPlugin : Plugin<Project> {

    override fun apply(project: Project) {
        project.pluginManager
            .apply(KSP_PLUGIN)
        project.onKotlinModule { module -> connect(project, module) }
        project.afterEvaluate { evaluated -> requireKotlin(evaluated) }
    }

    private fun connect(project: Project, module: KotlinModule) {
        project.dependencies
            .add(module.dependencyConfiguration, StrataArtifacts.library)
        module.onProcessorConfiguration { name ->
            project.configurations
                .matching { configuration -> configuration.name == name }
                .configureEach { configuration ->
                    val processor = project.dependencies
                        .create(StrataArtifacts.processor)
                    configuration.dependencies
                        .add(processor)
                }
        }
    }

    private fun requireKotlin(project: Project) {
        val plugins = project.pluginManager
        val hasKotlin = KotlinModule.PLUGINS
            .any { id -> plugins.hasPlugin(id) }
        if (!hasKotlin) throw GradleException(NO_KOTLIN + project.path)
    }
}
```

- [x] 4. Запустить `./gradlew :strata-dagger-gradle:test` — зелёный
- [x] 5. Запустить `./gradlew :strata-dagger-gradle:updateLegacyAbi` — код выхода 0, появился `strata-dagger-gradle/api/strata-dagger-gradle.api` с `StrataDaggerPlugin`
- [x] 6. Запустить `./gradlew :strata-dagger-gradle:check` — код выхода 0 (тесты, detekt, покрытие, дамп)
- [x] 7. Коммит — «Плагин strata-dagger для Kotlin JVM»

### Приёмка
- [x] Запустить `./gradlew :strata-dagger-gradle:check :strata-dagger-ksp:check :strata-detekt:check` — код выхода 0
- [x] Запустить `./gradlew build` — код выхода 0, в выводе есть задачи `:strata-dagger-gradle:…`
- [x] Что даёт этот PR — проверено: к модулю на Kotlin JVM подключены библиотека и процессор
- [x] Крайние случаи обработаны: модуль без Kotlin — понятная ошибка

## PR 5: плагин работает в Kotlin Multiplatform и Android
**Объём:** устройство модулей Multiplatform и Android; 13 файлов

### Задача 9: платформы Multiplatform и Android
- Создать: `strata-dagger-gradle/src/main/…/module/MultiplatformModule.kt` — цели Multiplatform; `AndroidModule.kt` — приложение или библиотека Android; `AndroidJava.kt` — Java в Android-цели; `KotlinCompilations.kt` — признак тестовой компиляции
- Изменить: `module/KotlinModule.kt`, `module/KotlinModules.kt`, `StrataDaggerPlugin.kt` — новые виды модулей; `module/JvmModule.kt` — имена конфигураций, общие с Android
- Изменить: `strata-dagger-gradle/build.gradle.kts`, `gradle/libs.versions.toml` — Kotlin и Android-плагин для компиляции
- Изменить: `StrataDaggerPluginSpec.kt`, `StrataDaggerPluginSpecData.kt`, `fixture/ConfigureModule.kt` — четыре вида модулей и Multiplatform без Android с целью JS

- [x] 1. Падающий тест. `gradle/libs.versions.toml` — перед `kotlin-gradle-plugin`:

```toml
android-gradle-plugin = { module = "com.android.tools.build:gradle", version.ref = "agp" }
```

  `strata-dagger-gradle/build.gradle.kts` — блок `dependencies` целиком:

```kotlin
dependencies {
    // KSP приносит плагин: пользователь его не подключает.
    implementation(libs.ksp.gradle.plugin)
    // Kotlin и Android-плагин даёт проект пользователя.
    compileOnly(libs.kotlin.gradle.plugin)
    compileOnly(libs.android.gradle.plugin)

    testImplementation(libs.kotlin.gradle.plugin)
    testImplementation(libs.android.gradle.plugin)
}
```

  `fixture/ConfigureModule.kt` — `findConfigurations` целиком:

```kotlin
private fun findConfigurations(project: Project, artifact: String): List<String> {
    // Разрешаемые конфигурации — копии: в них зависимости складывает уже Android-плагин.
    return project.configurations
        .filter { configuration -> !configuration.isCanBeResolved }
        .filter { configuration ->
            configuration.dependencies
                .any { dependency -> dependency.name == artifact }
        }
        .map { configuration -> configuration.name }
        .sorted()
}
```

  `StrataDaggerPluginSpec.kt` — импорты `io.github.nakulov.kotestkit.case` и `io.github.nakulov.kotestkit.withGivens`; первый `shouldReturnTest` (Kotlin JVM) заменить:

```kotlin
    withGivens(
        nameFn = { case -> "модуль экранов: ${case.arg1}" },
        case(
            arg1 = "Kotlin Multiplatform",
            arg2 = makeMultiplatformSetup(),
            arg3 = makeMultiplatformModule(),
        ),
        case(
            arg1 = "Kotlin Multiplatform без Android и с JS",
            arg2 = makeDesktopAndJsSetup(),
            arg3 = makeDesktopModule(),
        ),
        case(
            arg1 = "библиотека Android",
            arg2 = makeAndroidLibrarySetup(),
            arg3 = makeAndroidModule(),
        ),
        case(
            arg1 = "приложение Android",
            arg2 = makeAndroidAppSetup(),
            arg3 = makeAndroidModule(),
        ),
        case(
            arg1 = "Kotlin JVM",
            arg2 = makeJvmSetup(),
            arg3 = makeJvmModule(),
        ),
    ) { _, setup, expected ->
        shouldReturnTest(expected, options = TestOptions(name = "подключает библиотеку и процессор")) {
            configureModule(MODULE_PLUGIN, setup)
        }
    }
```

  `StrataDaggerPluginSpecData.kt` — импорты `com.android.build.api.dsl.ApplicationExtension`, `com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget`, `com.android.build.api.dsl.LibraryExtension`, `org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension`; `NO_KOTLIN_MESSAGE` заменить и добавить под ним:

```kotlin
const val NO_KOTLIN_MESSAGE =
    "Плагин io.github.nakulov.strata.dagger работает в модуле с Kotlin: подключи Kotlin Multiplatform, Android или " +
        "Kotlin JVM. Модуль: :"
const val COMPILE_SDK = 36
const val MIN_SDK = 24

fun makeMultiplatformSetup(): (Project) -> Unit {
    return { project ->
        project.pluginManager
            .apply(/* pluginId = */ "org.jetbrains.kotlin.multiplatform")
        project.pluginManager
            .apply(/* pluginId = */ "com.android.kotlin.multiplatform.library")
        val kotlin = project.extensions
            .getByType(KotlinMultiplatformExtension::class.java)
        kotlin.jvm(name = "desktop")
        kotlin.targets
            .withType(KotlinMultiplatformAndroidLibraryTarget::class.java)
            .configureEach { target ->
                target.namespace = "search"
                target.compileSdk = COMPILE_SDK
                target.minSdk = MIN_SDK
                target.withHostTest { }
            }
    }
}

// Dagger работает только на JVM: к цели JS плагин ничего не подключает.
fun makeDesktopAndJsSetup(): (Project) -> Unit {
    return { project ->
        project.pluginManager
            .apply(/* pluginId = */ "org.jetbrains.kotlin.multiplatform")
        val kotlin = project.extensions
            .getByType(KotlinMultiplatformExtension::class.java)
        kotlin.jvm(name = "desktop")
        kotlin.js { nodejs() }
    }
}

fun makeAndroidLibrarySetup(): (Project) -> Unit {
    return { project ->
        project.pluginManager
            .apply(/* pluginId = */ "com.android.library")
        val android = project.extensions
            .getByType(LibraryExtension::class.java)
        android.namespace = "search"
        android.compileSdk = COMPILE_SDK
    }
}

fun makeAndroidAppSetup(): (Project) -> Unit {
    return { project ->
        project.pluginManager
            .apply(/* pluginId = */ "com.android.application")
        val android = project.extensions
            .getByType(ApplicationExtension::class.java)
        android.namespace = "search"
        android.compileSdk = COMPILE_SDK
    }
}
```

  перед `makeJvmModule()`:

```kotlin
internal fun makeMultiplatformModule(): ConfiguredModule {
    return ConfiguredModule(
        library = listOf(element = "commonMainImplementation"),
        processor = listOf(
            "kspAndroid",
            "kspAndroidHostTest",
            "kspDesktop",
            "kspDesktopTest",
        ),
    )
}

internal fun makeDesktopModule(): ConfiguredModule {
    return ConfiguredModule(
        library = listOf(element = "commonMainImplementation"),
        processor = listOf("kspDesktop", "kspDesktopTest"),
    )
}

internal fun makeAndroidModule(): ConfiguredModule {
    return ConfiguredModule(
        library = listOf(element = "implementation"),
        processor = listOf(
            "ksp",
            "kspAndroidTest",
            "kspTest",
        ),
    )
}
```

- [x] 2. Запустить `./gradlew :strata-dagger-gradle:test` — падают 5 тестов из 6: оба Multiplatform и оба Android — `ProjectConfigurationException` (плагин считает, что в модуле нет Kotlin), «модуль без Kotlin» — другой текст ошибки
- [x] 3. Минимальный код. Создать `module/KotlinCompilations.kt`:

```kotlin
package io.github.nakulov.strata.dagger.gradle.module

import org.jetbrains.kotlin.gradle.plugin.KotlinCompilation

internal fun isTest(compilation: KotlinCompilation<*>): Boolean {
    return compilation.name != KotlinCompilation.MAIN_COMPILATION_NAME
}
```

  Создать `module/AndroidJava.kt`:

```kotlin
package io.github.nakulov.strata.dagger.gradle.module

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

// Dagger создаёт фабрики на Java: без этого Android-цель KMP их не скомпилирует. Отдельный файл: в модуле без
// Android-плагина его классов нет, и упоминать их можно только в коде, который там не выполняется.
internal fun enableAndroidJava(kotlin: KotlinMultiplatformExtension) {
    kotlin.targets
        .withType(KotlinMultiplatformAndroidLibraryTarget::class.java)
        .configureEach { target -> target.withJava() }
}
```

  Создать `module/AndroidModule.kt`:

```kotlin
package io.github.nakulov.strata.dagger.gradle.module

// Приложение или библиотека Android: Kotlin встроен в Android-плагин.
internal class AndroidModule : KotlinModule {

    override val dependencyConfiguration: String = KotlinModule.IMPLEMENTATION

    override fun onProcessorConfiguration(nameConsumer: (String) -> Unit) {
        listOf(
            KotlinModule.KSP,
            KotlinModule.KSP_TEST,
            "kspAndroidTest",
        ).forEach { name -> nameConsumer(name) }
    }
}
```

  `module/JvmModule.kt` целиком:

```kotlin
package io.github.nakulov.strata.dagger.gradle.module

internal class JvmModule : KotlinModule {

    override val dependencyConfiguration: String = KotlinModule.IMPLEMENTATION

    override fun onProcessorConfiguration(nameConsumer: (String) -> Unit) {
        listOf(KotlinModule.KSP, KotlinModule.KSP_TEST).forEach { name -> nameConsumer(name) }
    }
}
```

  Создать `module/MultiplatformModule.kt`:

```kotlin
package io.github.nakulov.strata.dagger.gradle.module

import org.gradle.api.Project
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinCompilation
import org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType
import org.jetbrains.kotlin.gradle.plugin.KotlinTarget

private const val ANDROID_TARGET_PLUGIN = "com.android.kotlin.multiplatform.library"
private val DAGGER_PLATFORMS = setOf(KotlinPlatformType.jvm, KotlinPlatformType.androidJvm)

internal class MultiplatformModule(
    project: Project,
) : KotlinModule {

    override val dependencyConfiguration: String = "commonMainImplementation"

    private val kotlin = project.extensions
        .getByType(KotlinMultiplatformExtension::class.java)
    private val targets = kotlin.targets
        .matching { target -> target.platformType in DAGGER_PLATFORMS }

    init {
        project.pluginManager
            .withPlugin(ANDROID_TARGET_PLUGIN) { enableAndroidJava(kotlin) }
    }

    override fun onProcessorConfiguration(nameConsumer: (String) -> Unit) {
        targets.configureEach { target ->
            target.compilations
                .configureEach { compilation -> nameConsumer(createProcessorName(target, compilation)) }
        }
    }

    // kspAndroid, kspAndroidHostTest, kspDesktop, kspDesktopTest: имена даёт KSP — платформа и компиляция.
    private fun createProcessorName(target: KotlinTarget, compilation: KotlinCompilation<*>): String {
        val suffix = if (isTest(compilation)) capitalize(compilation.name) else ""
        return "ksp" + capitalize(target.targetName) + suffix
    }

    private fun capitalize(name: String): String {
        return name.replaceFirstChar { char -> char.uppercase() }
    }
}
```

  `module/KotlinModule.kt` — первая строка комментария и `companion object`:

```kotlin
// Модуль с Kotlin глазами плагина: одинаково для Kotlin Multiplatform, Android и Kotlin JVM.
internal interface KotlinModule {

    companion object {

        const val MULTIPLATFORM_PLUGIN = "org.jetbrains.kotlin.multiplatform"
        const val JVM_PLUGIN = "org.jetbrains.kotlin.jvm"
        const val ANDROID_APP_PLUGIN = "com.android.application"
        const val ANDROID_LIBRARY_PLUGIN = "com.android.library"

        val PLUGINS: List<String> = listOf(
            MULTIPLATFORM_PLUGIN,
            JVM_PLUGIN,
            ANDROID_APP_PLUGIN,
            ANDROID_LIBRARY_PLUGIN,
        )

        // Имена конфигураций, одинаковые в Kotlin JVM и в Android.
        const val IMPLEMENTATION = "implementation"
        const val KSP = "ksp"
        const val KSP_TEST = "kspTest"
    }
```

  `module/KotlinModules.kt` — функция целиком:

```kotlin
internal fun Project.onKotlinModule(moduleConsumer: (KotlinModule) -> Unit) {
    pluginManager.withPlugin(KotlinModule.MULTIPLATFORM_PLUGIN) { moduleConsumer(MultiplatformModule(project)) }
    pluginManager.withPlugin(KotlinModule.JVM_PLUGIN) { moduleConsumer(JvmModule()) }
    pluginManager.withPlugin(KotlinModule.ANDROID_APP_PLUGIN) { moduleConsumer(AndroidModule()) }
    pluginManager.withPlugin(KotlinModule.ANDROID_LIBRARY_PLUGIN) { moduleConsumer(AndroidModule()) }
}
```

  `StrataDaggerPlugin.kt` — `NO_KOTLIN` и KDoc:

```kotlin
private const val NO_KOTLIN =
    "Плагин io.github.nakulov.strata.dagger работает в модуле с Kotlin: подключи Kotlin Multiplatform, Android или " +
        "Kotlin JVM. Модуль: "

/**
 * Плагин модуля экранов, id `io.github.nakulov.strata.dagger`. Он подключает `strata-dagger`, KSP и процессор
 * `strata-dagger-ksp` ко всем платформам модуля, в том числе к тестам.
 *
 * ### Как работает
 * Работает в Kotlin Multiplatform, Android и Kotlin JVM. Версия `strata-dagger` равна версии плагина.
 *
 * ### Пример
 * ```
 * plugins {
 *     id("org.jetbrains.kotlin.multiplatform")
 *     id("io.github.nakulov.strata.dagger") version "<версия>"
 * }
 * ```
 */
```

- [x] 4. Запустить `./gradlew :strata-dagger-gradle:test` — зелёный
- [x] 5. Запустить `./gradlew :strata-dagger-gradle:check` — код выхода 0
- [x] 6. Коммит — «Плагин strata-dagger для Kotlin Multiplatform и Android»

### Приёмка
- [x] Запустить `./gradlew :strata-dagger-gradle:check` — код выхода 0
- [x] Что даёт этот PR — проверено: процессор подключён к каждой платформе и к её тестам
- [x] Крайние случаи обработаны: модуль без Android-плагина, цели не на JVM пропускаются

## PR 6: приложение подключается своим плагином
**Объём:** плагин `io.github.nakulov.strata.dagger.app`, видимость зависимостей зависимостей, README; 19 файлов

### Задача 10: плагин `.app` и расширенная видимость
- Создать: `strata-dagger-gradle/src/main/…/StrataDaggerAppPlugin.kt` — плагин приложения
- Создать: `classpath/RuntimeVisibility.kt` — видимость зависимостей зависимостей; `processor/AppPluginMissingArgument.kt` — настройка процессора; `module/CompileClasspath.kt` — classpath компиляции
- Изменить: `StrataDaggerPlugin.kt`, `module/KotlinModule.kt`, `KotlinModules.kt`, `KotlinCompilations.kt`, `JvmModule.kt`, `AndroidModule.kt`, `MultiplatformModule.kt`, `build.gradle.kts`
- Создать: `StrataDaggerAppPluginSpec.kt`, `StrataDaggerAppPluginSpecData.kt` — приложение на трёх видах модулей
- Изменить: `StrataDaggerPluginSpecData.kt`, `fixture/ConfigureModule.kt`, `fixture/ConfiguredModule.kt` — видимость и настройка процессора
- Изменить: `strata-dagger-gradle/api/strata-dagger-gradle.api` — дамп

- [x] 1. Падающий тест. `fixture/ConfiguredModule.kt` целиком:

```kotlin
package io.github.nakulov.strata.dagger.gradle.fixture

// Что плагин сделал с модулем: к каким конфигурациям подключил библиотеку и процессор, какие компиляции видят
// зависимости зависимостей и какие задачи KSP знают, что модуль не приложение.
internal data class ConfiguredModule(
    val library: List<String>,
    val processor: List<String>,
    val wideClasspaths: List<String>,
    val notAppTasks: List<String>,
)
```

  `fixture/ConfigureModule.kt` — импорты `com.google.devtools.ksp.gradle.KspAATask` и `org.gradle.api.attributes.Usage`; в `configureModule` возврат заменить, в конец файла добавить две функции:

```kotlin
    return ConfiguredModule(
        library = findConfigurations(project, LIBRARY),
        processor = findConfigurations(project, PROCESSOR),
        wideClasspaths = findWideClasspaths(project),
        notAppTasks = findNotAppTasks(project),
    )
```

```kotlin
private fun findWideClasspaths(project: Project): List<String> {
    return project.configurations
        .filter { configuration ->
            configuration.attributes
                .getAttribute(Usage.USAGE_ATTRIBUTE)
                ?.name == Usage.JAVA_RUNTIME
        }
        .map { configuration -> configuration.name }
        .filter { name -> name.endsWith(suffix = "compileClasspath", ignoreCase = true) }
        .sorted()
}

private fun findNotAppTasks(project: Project): List<String> {
    return project.tasks
        .withType(KspAATask::class.java)
        .filter { task ->
            task.commandLineArgumentProviders
                .get()
                .any { provider -> "strata.dagger.appPlugin=missing" in provider.asArguments() }
        }
        .map { task -> task.name }
        .sorted()
}
```

  `StrataDaggerPluginSpecData.kt` — после `MODULE_PLUGIN`:

```kotlin
const val APP_PLUGIN = "io.github.nakulov.strata.dagger.app"
```

  и по два аргумента в конец `ConfiguredModule(…)` — в `makeMultiplatformModule()`, `makeDesktopModule()`, `makeAndroidModule()` и `makeJvmModule()` по порядку:

```kotlin
        wideClasspaths = listOf("androidHostTestCompileClasspath", "desktopTestCompileClasspath"),
        notAppTasks = listOf(
            "kspAndroidMain",
            "kspCommonMainKotlinMetadata",
            "kspKotlinDesktop",
        ),
```

```kotlin
        wideClasspaths = listOf(element = "desktopTestCompileClasspath"),
        notAppTasks = listOf(
            "kspCommonMainKotlinMetadata",
            "kspKotlinDesktop",
            "kspKotlinJs",
        ),
```

```kotlin
        wideClasspaths = listOf("debugAndroidTestCompileClasspath", "debugUnitTestCompileClasspath"),
        notAppTasks = listOf("kspDebugKotlin", "kspReleaseKotlin"),
```

```kotlin
        wideClasspaths = listOf(element = "testCompileClasspath"),
        notAppTasks = listOf(element = "kspKotlin"),
```

  Создать `StrataDaggerAppPluginSpec.kt`:

```kotlin
package io.github.nakulov.strata.dagger.gradle

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.gradle.fixture.configureModule
import io.kotest.core.spec.style.BehaviorSpec

class StrataDaggerAppPluginSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "приложение: ${case.arg1}" },
        case(
            arg1 = "Kotlin Multiplatform",
            arg2 = makeMultiplatformSetup(),
            arg3 = makeMultiplatformApp(),
        ),
        case(
            arg1 = "Android",
            arg2 = makeAndroidAppSetup(),
            arg3 = makeAndroidApp(),
        ),
        case(
            arg1 = "Kotlin JVM",
            arg2 = makeJvmSetup(),
            arg3 = makeJvmApp(),
        ),
    ) { _, setup, expected ->
        shouldReturnTest(expected, options = TestOptions(name = "видит зависимости зависимостей")) {
            configureModule(APP_PLUGIN, setup)
        }
    }
})
```

  Создать `StrataDaggerAppPluginSpecData.kt`:

```kotlin
package io.github.nakulov.strata.dagger.gradle

import io.github.nakulov.strata.dagger.gradle.fixture.ConfiguredModule

// Отличие от модуля экранов — основной код видит зависимости зависимостей, и @StrataApp в нём разрешён.
internal fun makeMultiplatformApp(): ConfiguredModule {
    return makeMultiplatformModule().copy(
        wideClasspaths = listOf(
            "androidCompileClasspath",
            "androidHostTestCompileClasspath",
            "desktopCompileClasspath",
            "desktopTestCompileClasspath",
        ),
        notAppTasks = emptyList(),
    )
}

internal fun makeAndroidApp(): ConfiguredModule {
    return makeAndroidModule().copy(
        wideClasspaths = listOf(
            "debugAndroidTestCompileClasspath",
            "debugCompileClasspath",
            "debugUnitTestCompileClasspath",
            "releaseCompileClasspath",
        ),
        notAppTasks = emptyList(),
    )
}

internal fun makeJvmApp(): ConfiguredModule {
    return makeJvmModule().copy(
        wideClasspaths = listOf("compileClasspath", "testCompileClasspath"),
        notAppTasks = emptyList(),
    )
}
```

- [x] 2. Запустить `./gradlew :strata-dagger-gradle:test` — падают 8 тестов из 9: модуль экранов — `wideClasspaths: Missing elements from index 0`, приложение — `Plugin with id 'io.github.nakulov.strata.dagger.app' not found`
- [x] 3. Минимальный код. Создать `module/CompileClasspath.kt`:

```kotlin
package io.github.nakulov.strata.dagger.gradle.module

// Конфигурация Gradle, из которой компилятор берёт зависимости.
internal data class CompileClasspath(
    val configurationName: String,
    val isTest: Boolean,
)
```

  `module/KotlinModule.kt` — в конец интерфейса:

```kotlin

    // Вызывает classpathConsumer, когда модуль уже настроен: раньше Kotlin и Android-плагин перезаписали бы атрибуты.
    fun onCompileClasspath(classpathConsumer: (CompileClasspath) -> Unit)
```

  `module/KotlinCompilations.kt` — в конец файла:

```kotlin

internal fun createClasspath(compilation: KotlinCompilation<*>): CompileClasspath {
    return CompileClasspath(
        configurationName = compilation.compileDependencyConfigurationName,
        isTest = isTest(compilation),
    )
}
```

  `module/JvmModule.kt` целиком:

```kotlin
package io.github.nakulov.strata.dagger.gradle.module

import org.gradle.api.Project
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

internal class JvmModule(
    private val project: Project,
) : KotlinModule {

    override val dependencyConfiguration: String = KotlinModule.IMPLEMENTATION

    override fun onProcessorConfiguration(nameConsumer: (String) -> Unit) {
        listOf(KotlinModule.KSP, KotlinModule.KSP_TEST).forEach { name -> nameConsumer(name) }
    }

    override fun onCompileClasspath(classpathConsumer: (CompileClasspath) -> Unit) {
        project.afterEvaluate { evaluated ->
            evaluated.extensions
                .getByType(KotlinJvmProjectExtension::class.java)
                .target
                .compilations
                .forEach { compilation -> classpathConsumer(createClasspath(compilation)) }
        }
    }
}
```

  `module/AndroidModule.kt` целиком:

```kotlin
package io.github.nakulov.strata.dagger.gradle.module

import com.android.build.api.variant.AndroidComponentsExtension
import com.android.build.api.variant.Component
import com.android.build.api.variant.Variant
import org.gradle.api.Project

// Приложение или библиотека Android: Kotlin встроен в Android-плагин.
internal class AndroidModule(
    private val project: Project,
) : KotlinModule {

    override val dependencyConfiguration: String = KotlinModule.IMPLEMENTATION

    override fun onProcessorConfiguration(nameConsumer: (String) -> Unit) {
        listOf(
            KotlinModule.KSP,
            KotlinModule.KSP_TEST,
            "kspAndroidTest",
        ).forEach { name -> nameConsumer(name) }
    }

    override fun onCompileClasspath(classpathConsumer: (CompileClasspath) -> Unit) {
        val components = project.extensions
            .getByType(AndroidComponentsExtension::class.java)
        val allVariants = components.selector()
            .all()
        components.onVariants(allVariants) { variant ->
            project.afterEvaluate { sendClasspaths(variant, classpathConsumer) }
        }
    }

    private fun sendClasspaths(variant: Variant, classpathConsumer: (CompileClasspath) -> Unit) {
        classpathConsumer(createClasspath(variant, isTest = false))
        variant.nestedComponents
            .forEach { component -> classpathConsumer(createClasspath(component, isTest = true)) }
    }

    private fun createClasspath(component: Component, isTest: Boolean): CompileClasspath {
        val configuration = component.compileConfiguration
        return CompileClasspath(
            configurationName = configuration.name,
            isTest = isTest,
        )
    }
}
```

  `module/MultiplatformModule.kt` — параметр `project: Project` сделать `private val project: Project`; после `onProcessorConfiguration`:

```kotlin

    override fun onCompileClasspath(classpathConsumer: (CompileClasspath) -> Unit) {
        project.afterEvaluate {
            targets.flatMap { target -> target.compilations }
                .forEach { compilation -> classpathConsumer(createClasspath(compilation)) }
        }
    }
```

  `module/KotlinModules.kt` — три последние строки функции:

```kotlin
    pluginManager.withPlugin(KotlinModule.JVM_PLUGIN) { moduleConsumer(JvmModule(project)) }
    pluginManager.withPlugin(KotlinModule.ANDROID_APP_PLUGIN) { moduleConsumer(AndroidModule(project)) }
    pluginManager.withPlugin(KotlinModule.ANDROID_LIBRARY_PLUGIN) { moduleConsumer(AndroidModule(project)) }
```

  Создать `classpath/RuntimeVisibility.kt`:

```kotlin
package io.github.nakulov.strata.dagger.gradle.classpath

import org.gradle.api.Project
import org.gradle.api.attributes.Usage

// Показывает компиляции зависимости зависимостей: Dagger собирает граф из классов, которые модули прячут за
// implementation. Для этого компиляция просит у зависимостей вариант для запуска вместо варианта для сборки.
internal fun Project.showRuntimeDependencies(configurationName: String) {
    val runtime = objects.named(Usage::class.java, Usage.JAVA_RUNTIME)
    configurations.named(configurationName)
        .configure { configuration ->
            configuration.attributes
                .attribute(Usage.USAGE_ATTRIBUTE, runtime)
        }
}
```

  Создать `processor/AppPluginMissingArgument.kt`:

```kotlin
package io.github.nakulov.strata.dagger.gradle.processor

import org.gradle.process.CommandLineArgumentProvider

// Настройка процессора: модуль не приложение, @StrataApp в нём — ошибка. Читает её AppGenerator в strata-dagger-ksp.
internal class AppPluginMissingArgument : CommandLineArgumentProvider {

    override fun asArguments(): Iterable<String> {
        return listOf(element = "strata.dagger.appPlugin=missing")
    }
}
```

  Создать `StrataDaggerAppPlugin.kt`:

```kotlin
package io.github.nakulov.strata.dagger.gradle

import io.github.nakulov.strata.dagger.gradle.classpath.showRuntimeDependencies
import io.github.nakulov.strata.dagger.gradle.module.CompileClasspath
import io.github.nakulov.strata.dagger.gradle.module.onKotlinModule
import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * Плагин приложения, id `io.github.nakulov.strata.dagger.app`. Он делает то же, что [StrataDaggerPlugin], и
 * показывает приложению зависимости его зависимостей.
 *
 * ### Как работает
 * Граф всего приложения Dagger собирает в самом приложении, поэтому должен видеть всё, что в него войдёт. Модули
 * экранов при этом оставляют свои зависимости в `implementation`. Экраны модуля, подключённого через другой модуль,
 * тоже попадают в приложение.
 *
 * ### Пример
 * ```
 * plugins {
 *     id("com.android.application")
 *     id("io.github.nakulov.strata.dagger.app") version "<версия>"
 * }
 * ```
 */
public class StrataDaggerAppPlugin : Plugin<Project> {

    override fun apply(project: Project) {
        project.pluginManager
            .apply(StrataDaggerPlugin::class.java)
        project.onKotlinModule { module ->
            module.onCompileClasspath { classpath -> showMainDependencies(project, classpath) }
        }
    }

    // Компиляциям тестов то же самое делает StrataDaggerPlugin.
    private fun showMainDependencies(project: Project, classpath: CompileClasspath) {
        if (classpath.isTest) return
        project.showRuntimeDependencies(classpath.configurationName)
    }
}
```

  `StrataDaggerPlugin.kt` — импорты `com.google.devtools.ksp.gradle.KspAATask`, `io.github.nakulov.strata.dagger.gradle.classpath.showRuntimeDependencies`, `io.github.nakulov.strata.dagger.gradle.processor.AppPluginMissingArgument` и правки:

```diff
 private const val KSP_PLUGIN = "com.google.devtools.ksp"
+private const val TEST_TASK_MARK = "Test"
```

```diff
- * Работает в Kotlin Multiplatform, Android и Kotlin JVM. Версия `strata-dagger` равна версии плагина.
+ * Работает в Kotlin Multiplatform, Android и Kotlin JVM. Версия `strata-dagger` равна версии плагина. Тесты модуля
+ * видят зависимости его зависимостей, чтобы Dagger собрал в тесте граф из модулей экранов.
```

```diff
-        project.afterEvaluate { evaluated -> requireKotlin(evaluated) }
+        project.afterEvaluate { evaluated ->
+            requireKotlin(evaluated)
+            addAppPluginMissingArgument(evaluated)
+        }
```

  в конец `connect`:

```kotlin
        module.onCompileClasspath { classpath ->
            if (classpath.isTest) {
                project.showRuntimeDependencies(classpath.configurationName)
            }
        }
```

  в конец класса:

```kotlin

    // Процессор узнаёт, что @StrataApp стоит не в приложении. В тестах @StrataApp — маленький граф, ему .app не нужен.
    private fun addAppPluginMissingArgument(project: Project) {
        val isApp = project.plugins
            .hasPlugin(StrataDaggerAppPlugin::class.java)
        if (isApp) return
        project.tasks
            .withType(KspAATask::class.java)
            .matching { task -> TEST_TASK_MARK !in task.name }
            .configureEach { task ->
                task.commandLineArgumentProviders
                    .add(AppPluginMissingArgument())
            }
    }
```

  `strata-dagger-gradle/build.gradle.kts` — в `gradlePlugin { plugins { … } }` после `strataDagger`:

```kotlin
        create(/* name = */ "strataDaggerApp") {
            id = "io.github.nakulov.strata.dagger.app"
            implementationClass = "io.github.nakulov.strata.dagger.gradle.StrataDaggerAppPlugin"
        }
```

- [x] 4. Запустить `./gradlew :strata-dagger-gradle:test` — зелёный
- [x] 5. Запустить `./gradlew :strata-dagger-gradle:updateLegacyAbi` — код выхода 0, в дампе появился `StrataDaggerAppPlugin`
- [x] 6. Запустить `./gradlew :strata-dagger-gradle:check` — код выхода 0
- [x] 7. Коммит — «Плагин приложения strata-dagger»

### Задача 11: README
- Изменить: `strata-dagger/README.md` — разделы «Подключение» и «Компонент приложения», новый раздел «Граф в тесте»

- [x] 1. Тест: не применим — документация, поведение из неё проверяет TestKit в PR 7 и PR 8
- [x] 2. Раздел «Подключение»: текст между заголовком и абзацем «Если проект проверяет detekt…» заменить:

````markdown
Модулю экранов нужен один плагин. Библиотеку, KSP, Dagger и его процессор он подключает сам — ко всем платформам и к
тестам:

```kotlin
plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("io.github.nakulov.strata.dagger") version "<версия>"
}
```

Модулю приложения — другой:

```kotlin
plugins {
    id("com.android.application")
    id("io.github.nakulov.strata.dagger.app") version "<версия>"
}
```

- Плагины работают в Kotlin Multiplatform, Android и Kotlin JVM. Kotlin и Android-плагин подключает проект, KSP — нет.
- Плагины лежат в том же репозитории, что и модули Strata: добавь его и в `pluginManagement { repositories { … } }`.
- Плагин приложения показывает ему зависимости его зависимостей: Dagger собирает в нём граф целиком. Модули экранов
  поэтому оставляют свои зависимости в `implementation`.
- Модуль с экранами компилируется под JVM 17 или новее: `kotlin { jvmToolchain(17) }`.
````

- [x] 3. Раздел «Компонент приложения»: весь текст под заголовком, до раздела «Сколько живут части экрана», заменить:

````markdown
Экраны приложение находит само: при сборке появляется `StrataAppModule` со всеми экранами самого приложения и его модулей,
в том числе подключённых через другой модуль:

```kotlin
@StrataApp
@Component(modules = [StrataAppModule::class])
interface AppComponent {

    fun mainStack(): StackFactory<MainStack>
}
```

Каждый `create()` даёт новый стек, поэтому его экраны хранят. В Activity:

```kotlin
private val screens: Screens by lazy {
    appComponent.mainStack()
        .create()
        .screens
}
```

В окне desktop:

```kotlin
val screens = remember {
    appComponent.mainStack()
        .create()
        .screens
}
```

- Компонент приложения создаётся один раз: в `Application` или в `main`, не в Activity.
- Новый модуль экранов — строка в `dependencies` приложения. Не подключён совсем — приложение соберётся, а переход на его
  экран закончится ошибкой «Экран не зарегистрирован в Screens».
- В одном пакете — один компонент с `@StrataApp`: `StrataAppModule` создаётся в пакете компонента.

Экран, собранный руками, приложение кладёт в граф само:

```kotlin
@Module
object AboutModule {

    @Provides
    @IntoSet
    fun provideAbout(): ScreenFactory<*> {
        return screen<AboutRoute> { _ -> AboutContent() }
    }
}
```

Модуль подключают рядом: `@Component(modules = [StrataAppModule::class, AboutModule::class])`.
````

  Сразу после него — новый раздел второго уровня с заголовком «Граф в тесте» и текстом:

````markdown
`@StrataApp` берёт все экраны, которые видит модуль. Для теста одного экрана хватит обычного компонента с его модулем:

```kotlin
@Component(modules = [SearchEntryModule::class])
interface SearchTestComponent {

    fun screens(): Set<ScreenFactory<*>>
}
```
````

- [x] 4. Коммит — «README: подключение strata-dagger плагинами»

### Приёмка
- [x] Запустить `./gradlew :strata-dagger-gradle:check` — код выхода 0
- [x] Запустить `./gradlew build` — код выхода 0
- [x] Что даёт этот PR — проверено: приложение видит зависимости зависимостей на Multiplatform, Android и JVM
- [x] Крайние случаи обработаны: тесты модуля экранов видят то же, модуль без `.app` сообщает об этом процессору
- [x] Документация: `strata-dagger/README.md` — ручного подключения KSP в нём больше нет

## PR 7: TestKit собирает desktop-приложение на опубликованных модулях
**Объём:** репозиторий для TestKit и модуль `strata-dagger-gradle-test` с desktop-приложением; 20 файлов

### Задача 12: репозиторий для TestKit
- Изменить: `build-logic/convention/src/main/kotlin/strata.publishing.gradle.kts` — публикация в `build/testkit-repository`

- [x] 1. Тест: не применим — настройка публикации, её проверяет сборка проекта пользователя в задаче 13
- [x] 2. После `group = StrataBuild.GROUP`:

```kotlin

// Репозиторий для strata-dagger-gradle-test: его тесты берут модули такими, какими их получит пользователь. SNAPSHOT
// публикуется каждый раз под новым именем, поэтому перед публикацией папка очищается.
val testKitRepository: Provider<Directory> = layout.buildDirectory
    .dir(/* path = */ "testkit-repository")
val cleanTestKitRepository = tasks.register<Delete>(/* name = */ "cleanTestKitRepository") {
    delete(testKitRepository)
}

tasks.withType<PublishToMavenRepository>()
    .named { name -> name.endsWith(suffix = "ToTestKitRepository") }
    .configureEach { dependsOn(cleanTestKitRepository) }
```

  в `publishing { repositories { … } }` после репозитория GitHub Packages:

```kotlin
        maven {
            name = "TestKit"
            url = uri(testKitRepository)
        }
```

- [x] 3. Запустить `./gradlew :strata-dagger-ksp:publishAllPublicationsToTestKitRepository` — код выхода 0, в `strata-dagger-ksp/build/testkit-repository` есть jar и pom
- [x] 4. Коммит — «Локальный репозиторий для TestKit»

### Задача 13: проект пользователя с desktop-приложением
- Изменить: `settings.gradle.kts` — модуль `:strata-dagger-gradle-test`
- Создать: `strata-dagger-gradle-test/build.gradle.kts` — публикация перед тестом, входы для кеша
- Создать: `strata-dagger-gradle-test/project/` — `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`; модули `shared` (пустые View и ViewModel), `search` (экран), `app-desktop` (приложение)
- Создать: `strata-dagger-gradle-test/src/test/kotlin/io/github/nakulov/strata/dagger/gradle/test/UserProject.kt`, `UserBuild.kt`, `UserProjectSpec.kt`, `UserProjectSpecData.kt` — приложение собирается, экран подключённого модуля в нём есть

- [x] 1. Модуль. `settings.gradle.kts` корня — после `include(":strata-dagger")`:

```kotlin
include(":strata-dagger-gradle-test")
```

  Создать `strata-dagger-gradle-test/build.gradle.kts`:

```kotlin
// Проверяет плагин целиком, как у пользователя: собирает проект из папки project/ на опубликованных модулях. Отдельный
// модуль, а не тесты плагина: его сборка не видит модулей корня и не опубликовала бы их. Не публикуется.
plugins {
    alias(libs.plugins.strata.jvm)
}

private val pluginModule = "strata-dagger-gradle"
private val publishTask = "publishAllPublicationsToTestKitRepository"
private val publishedModules = listOf(
    "strata-core",
    "strata-navigation",
    "strata-screen",
    "strata-dagger",
    "strata-dagger-ksp",
)

dependencies {
    testImplementation(gradleTestKit())
}

tasks.test {
    publishedModules.forEach { module -> dependsOn(":$module:$publishTask") }
    val pluginBuild = gradle.includedBuild(pluginModule)
    dependsOn(pluginBuild.task(":$publishTask"))
    // Публикация меняет имена и даты файлов при каждом запуске, а содержимое — нет. Тесты сравнивают содержимое,
    // поэтому без правок кода берутся из кеша.
    val repositories = (publishedModules + pluginModule)
        .map { module -> rootDir.resolve("$module/build/testkit-repository") }
    val artifacts = repositories.map { repository ->
        fileTree(repository).matching {
            include(
                "**/*.jar",
                "**/*.aar",
                "**/*.pom",
            )
        }
    }
    val testProject = layout.projectDirectory
        .dir(/* path = */ "project")
    val gradleHome = gradle.gradleUserHomeDir
    inputs.files(artifacts)
        .withPropertyName(/* propertyName = */ "publishedModules")
        .withPathSensitivity(PathSensitivity.NONE)
    inputs.dir(testProject)
        .withPropertyName(/* propertyName = */ "testProject")
        .withPathSensitivity(PathSensitivity.RELATIVE)
    inputs.file(rootDir.resolve(relative = "gradle/libs.versions.toml"))
        .withPropertyName(/* propertyName = */ "versions")
        .withPathSensitivity(PathSensitivity.NONE)
    systemProperty(/* name = */ "strata.version", version.toString())
    systemProperty(/* name = */ "strata.gradleHome", gradleHome.path)
}

// Своего кода у модуля нет: порог покрытия — ноль.
standards {
    coverageMinBound = 0
}
```

- [x] 2. Проект пользователя, папка `strata-dagger-gradle-test/project/`. Создать `settings.gradle.kts`:

```kotlin
// Проект пользователя: strata-* и плагины — опубликованные, версии остального — из каталога репозитория.
val strataRoot: String = providers.gradleProperty(/* propertyName = */ "strataRoot")
    .get()

pluginManagement {
    val strataRoot = providers.gradleProperty(/* propertyName = */ "strataRoot")
        .get()
    val strataVersion = providers.gradleProperty(/* propertyName = */ "strataVersion")
        .get()
    plugins {
        id(/* id = */ "io.github.nakulov.strata.dagger") version strataVersion
    }
    repositories {
        maven { url = uri(/* path = */ "$strataRoot/strata-dagger-gradle/build/testkit-repository") }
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
    repositories {
        listOf(
            "strata-core",
            "strata-navigation",
            "strata-screen",
            "strata-dagger",
            "strata-dagger-ksp",
        ).forEach { module ->
            maven { url = uri(/* path = */ "$strataRoot/$module/build/testkit-repository") }
        }
        google()
        mavenCentral()
    }
    versionCatalogs {
        create(/* name = */ "libs") {
            from(files("$strataRoot/gradle/libs.versions.toml"))
        }
    }
}

rootProject.name = "strata-dagger-user"

include(":shared")
include(":search")
include(":app-desktop")
```

  Создать `build.gradle.kts`:

```kotlin
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

plugins {
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    id(/* id = */ "io.github.nakulov.strata.dagger") apply false
}

// Общее для всех модулей: свои скрипты показывают только то, что проверяют тесты.
subprojects {
    pluginManager.withPlugin(/* id = */ "org.jetbrains.kotlin.multiplatform") {
        extensions.configure<KotlinMultiplatformExtension> {
            jvmToolchain(jdkVersion = 17)
            jvm(name = "desktop")
        }
    }
}
```

  Создать `gradle.properties`:

```properties
org.gradle.jvmargs=-Xmx3g -Dfile.encoding=UTF-8
org.gradle.parallel=true
org.gradle.configuration-cache=true
android.useAndroidX=true
```

  Создать `shared/build.gradle.kts`:

```kotlin
plugins {
    id(/* id = */ "org.jetbrains.kotlin.multiplatform")
    id(/* id = */ "org.jetbrains.kotlin.plugin.compose")
    id(/* id = */ "io.github.nakulov.strata.dagger")
}
```

  Создать `shared/src/commonMain/kotlin/user/shared/PlainViewState.kt`:

```kotlin
package user.shared

import io.github.nakulov.strata.screen.view.ViewState

class PlainViewState : ViewState
```

  Создать `shared/src/commonMain/kotlin/user/shared/PlainView.kt`:

```kotlin
package user.shared

import androidx.compose.runtime.Composable
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StrataView
import javax.inject.Inject

// Экраны проекта пустые: тесты проверяют сборку графа, а не показ.
class PlainView
@Inject constructor() : StrataView<PlainViewState, NoEvents, NoActions>() {

    @Composable
    override fun Content(state: PlainViewState, actions: NoActions) {
        // Показывать нечего.
    }
}
```

  Создать `shared/src/commonMain/kotlin/user/shared/PlainViewModel.kt`:

```kotlin
package user.shared

import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

class PlainViewModel
@Inject constructor() : StrataViewModel<PlainViewState, NoEvents, NoActions, NoNavigationRouter>(
    features = emptyList(),
    eventClass = NoEvents::class,
) {

    override val viewState: StateFlow<PlainViewState> = MutableStateFlow(PlainViewState())
    override val actions: NoActions = NoActions
}
```

  Создать `search/build.gradle.kts`:

```kotlin
plugins {
    id(/* id = */ "org.jetbrains.kotlin.multiplatform")
    id(/* id = */ "org.jetbrains.kotlin.plugin.compose")
    id(/* id = */ "org.jetbrains.kotlin.plugin.serialization")
    id(/* id = */ "io.github.nakulov.strata.dagger")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Спрятана от приложения: собрать граф ему даёт плагин .app.
            implementation(project(path = ":shared"))
        }
    }
}
```

  Создать `search/src/commonMain/kotlin/user/search/SearchRoute.kt`:

```kotlin
package user.search

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.Serializable

@Serializable
data object SearchRoute : Route
```

  Создать `search/src/commonMain/kotlin/user/search/SearchEntry.kt`:

```kotlin
package user.search

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.screenEntry
import user.shared.PlainView
import user.shared.PlainViewModel

@ScreenEntry
internal val searchEntry = screenEntry<SearchRoute, PlainView, PlainViewModel>()
```

  Создать `app-desktop/build.gradle.kts`:

```kotlin
plugins {
    id(/* id = */ "org.jetbrains.kotlin.jvm")
    id(/* id = */ "io.github.nakulov.strata.dagger.app")
    application
}

kotlin {
    jvmToolchain(jdkVersion = 17)
}

application {
    mainClass = "user.app.MainKt"
}

dependencies {
    implementation(project(path = ":search"))
}
```

  Создать `app-desktop/src/main/kotlin/user/app/AppComponent.kt`:

```kotlin
package user.app

import dagger.Component
import io.github.nakulov.strata.dagger.app.StrataApp
import io.github.nakulov.strata.dagger.stack.MainStack
import io.github.nakulov.strata.dagger.stack.StackFactory

@StrataApp
@Component(modules = [StrataAppModule::class])
interface AppComponent {

    fun mainStack(): StackFactory<MainStack>
}
```

  Создать `app-desktop/src/main/kotlin/user/app/Main.kt`:

```kotlin
package user.app

// Граф создаётся по-настоящему: набор экранов собирается без ошибки о повторе маршрута.
fun main() {
    DaggerAppComponent.create()
        .mainStack()
        .create()
        .screens
    println(message = "Стек создан")
}
```

- [x] 3. Тест. Создать `UserBuild.kt`:

```kotlin
package io.github.nakulov.strata.dagger.gradle.test

// Итог сборки проекта пользователя: исходы названных задач и экраны, которые попали в StrataAppModule.
internal data class UserBuild(
    val outcomes: List<String>,
    val screens: List<String>,
)
```

  Создать `UserProject.kt`:

```kotlin
package io.github.nakulov.strata.dagger.gradle.test

import org.gradle.testkit.runner.BuildResult
import org.gradle.testkit.runner.GradleRunner
import java.io.File

private const val PROJECT_DIR = "project"
private const val APP_MODULE_PATH = "app-desktop/build/generated/ksp/main/kotlin/user/app/StrataAppModule.kt"

// Исключение KT-TEST-6: настоящую сборку Gradle не подменить, а её вывод не сравнить целиком — в нём пути и время.
// Поэтому тесты сравнивают исходы задач и список экранов в созданном StrataAppModule.
internal class UserProject(
    private val directory: File,
) {

    init {
        File(PROJECT_DIR).copyRecursively(directory)
    }

    // Собирает проект. Аргументы — задачи, как в командной строке Gradle, и свойства `-P`.
    fun createBuild(arguments: List<String>): UserBuild {
        val result = createRunner(arguments).build()
        val outcomes = arguments.filter { argument -> argument.startsWith(prefix = ":") }
            .map { path -> findOutcome(result, path) }
        return UserBuild(outcomes = outcomes, screens = readAppScreens())
    }

    private fun readAppScreens(): List<String> {
        return directory.resolve(APP_MODULE_PATH)
            .readLines()
            .filter { line -> line.endsWith(suffix = "EntryModule::class,") }
            .map { line -> line.trim() }
    }

    private fun createRunner(arguments: List<String>): GradleRunner {
        val root = getRepositoryRoot()
        val version = System.getProperty(/* key = */ "strata.version")
        // Без кеша сборки: иначе исход задачи зависел бы от того, что уже собирали на этой машине.
        val options = listOf(
            "-PstrataRoot=$root",
            "-PstrataVersion=$version",
            "--no-build-cache",
        )
        // Папка Gradle — как у самой сборки: иначе тест каждый раз скачивал бы Android-плагин и Compose заново.
        return GradleRunner.create()
            .withProjectDir(directory)
            .withTestKitDir(File(System.getProperty(/* key = */ "strata.gradleHome")))
            .withArguments(arguments + options)
    }

    private fun findOutcome(result: BuildResult, path: String): String {
        val task = result.task(path)
        return task?.outcome
            .toString()
    }

    private fun getRepositoryRoot(): File {
        return File(/* pathname = */ "..").canonicalFile
    }
}
```

  Создать `UserProjectSpec.kt`:

```kotlin
package io.github.nakulov.strata.dagger.gradle.test

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.shouldBe

// Проект пользователя целиком: опубликованные плагины, библиотека и процессор.
class UserProjectSpec : BehaviorSpec({
    val project = UserProject(directory = tempdir())

    given(name = "desktop-приложение с модулем экранов") {
        `when` {
            val build = project.createBuild(listOf(element = ":app-desktop:run"))
            then {
                build shouldBe makeDesktopBuild()
            }
        }
    }
})
```

  Создать `UserProjectSpecData.kt`:

```kotlin
package io.github.nakulov.strata.dagger.gradle.test

private const val SUCCESS = "SUCCESS"

internal fun makeDesktopBuild(): UserBuild {
    return UserBuild(
        outcomes = listOf(SUCCESS),
        screens = listOf(element = "SearchEntryModule::class,"),
    )
}
```

- [x] 4. Запустить `./gradlew :strata-dagger-gradle-test:test` — зелёный, 1 тест
- [x] 5. Запустить `./gradlew :strata-dagger-gradle-test:check` — код выхода 0
- [x] 6. Коммит — «TestKit собирает desktop-приложение на опубликованном плагине»

### Приёмка
- [x] Запустить `./gradlew :strata-dagger-gradle-test:check` — код выхода 0
- [x] Повторный запуск той же команды без правок — `:strata-dagger-gradle-test:test UP-TO-DATE`
- [x] Что даёт этот PR — проверено: desktop-приложение на опубликованном плагине создаёт стек с экраном `search`
- [x] Крайние случаи обработаны: зависимость `search` спрятана за `implementation`

## PR 8: TestKit проверяет несколько модулей экранов и Android
**Объём:** модули `history`, `profile`, `app-android`, Android-цель у модулей экранов; 20 файлов

### Задача 14: `history`, `profile` и Android-приложение
Пути — от `strata-dagger-gradle-test/`.
- Создать: `project/history/` — `build.gradle.kts`, `HistoryRoute.kt`, `HistoryEntry.kt`, `HistoryComponent.kt`: модуль, который приложение получает через `search`
- Создать: `project/profile/` — `build.gradle.kts`, `ProfileRoute.kt`, `ProfileEntry.kt`: третий модуль, подключается свойством `withProfile`
- Создать: `project/app-android/` — `build.gradle.kts`, `AndroidManifest.xml`, `AppComponent.kt`
- Создать: `project/search/src/androidMain/kotlin/user/search/SearchComponent.kt`, `project/search/src/desktopTest/kotlin/user/search/SearchGraphSpec.kt`
- Изменить: `project/settings.gradle.kts`, `project/build.gradle.kts`, `build.gradle.kts` модулей `shared`, `search`, `app-desktop`
- Изменить: `src/test/…/UserProject.kt`, `UserProjectSpec.kt`, `UserProjectSpecData.kt` — Android, экраны через другой модуль, третий модуль, приложение без плагина `.app`

- [ ] 1. Тест. `UserProject.kt` — все константы файла:

```kotlin
private const val PROJECT_DIR = "project"
private const val LOCAL_PROPERTIES = "local.properties"
private const val APP_SCRIPT_PATH = "app-desktop/build.gradle.kts"
private const val APP_MODULE_PATH = "app-desktop/build/generated/ksp/main/kotlin/user/app/StrataAppModule.kt"
private const val APP_PLUGIN = "io.github.nakulov.strata.dagger.app"
private const val MODULE_PLUGIN = "io.github.nakulov.strata.dagger"
private const val ERROR_PREFIX = "e: "
private const val STRATA_APP = "@StrataApp"
private const val SOURCES_DIR = "/kotlin/"
```

  `init` целиком и под ним — новая функция:

```kotlin
    init {
        File(PROJECT_DIR).copyRecursively(directory)
        // Путь к Android SDK: на машине разработчика — из local.properties репозитория, в CI — из ANDROID_HOME.
        val localProperties = getRepositoryRoot().resolve(LOCAL_PROPERTIES)
        if (localProperties.exists()) {
            localProperties.copyTo(directory.resolve(LOCAL_PROPERTIES))
        }
    }

    // Частая ошибка: приложение подключает плагин модуля экранов вместо плагина приложения.
    fun replaceAppPlugin() {
        val script = directory.resolve(APP_SCRIPT_PATH)
        val text = script.readText()
        script.writeText(text.replace(APP_PLUGIN, MODULE_PLUGIN))
    }
```

  после `createBuild`:

```kotlin

    // Собирает проект, который не должен собраться. Возвращает только ошибки процессора Strata: рядом Dagger пишет
    // свои — о том, что StrataAppModule не создан. Путь папки убран: она у каждого запуска своя.
    fun findStrataErrors(arguments: List<String>): List<String> {
        val result = createRunner(arguments).buildAndFail()
        return result.output
            .lines()
            .filter { line -> line.startsWith(ERROR_PREFIX) && STRATA_APP in line }
            .map { line -> line.substringAfterLast(SOURCES_DIR) }
    }
```

  `UserProjectSpec.kt` целиком:

```kotlin
package io.github.nakulov.strata.dagger.gradle.test

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.shouldBe

// Проект пользователя целиком: опубликованные плагины, библиотека и процессор.
class UserProjectSpec : BehaviorSpec({
    val project = UserProject(directory = tempdir())
    val wrongProject = UserProject(directory = tempdir())

    withGivens(
        nameFn = { case -> case.arg1 },
        // Одна сборка на все приложения: модули собираются один раз. Android-приложение падает с Duplicate class,
        // если модули создали один и тот же класс, а тест search — если граф в тесте не видит зависимостей history.
        case(
            arg1 = "приложения и тест модуля экранов",
            arg2 = makeAppTasks(),
            arg3 = makeAppsBuild(),
        ),
        case(
            arg1 = "третий модуль экранов без правки кода приложения",
            arg2 = makeProfileArguments(),
            arg3 = makeProfileBuild(),
        ),
    ) { _, arguments, expected ->
        `when` {
            val build = project.createBuild(arguments)
            then {
                build shouldBe expected
            }
        }
    }

    given(name = "приложение с плагином модуля экранов") {
        wrongProject.replaceAppPlugin()
        `when` {
            val errors = wrongProject.findStrataErrors(listOf(element = ":app-desktop:run"))
            then {
                errors shouldBe makeAppPluginMissing()
            }
        }
    }
})
```

  `UserProjectSpecData.kt` целиком:

```kotlin
package io.github.nakulov.strata.dagger.gradle.test

private const val DESKTOP_RUN = ":app-desktop:run"
private const val SUCCESS = "SUCCESS"
private const val HISTORY_MODULE = "HistoryEntryModule::class,"
private const val SEARCH_MODULE = "SearchEntryModule::class,"

fun makeAppTasks(): List<String> {
    return listOf(
        ":app-android:assembleDebug",
        DESKTOP_RUN,
        ":search:desktopTest",
    )
}

fun makeProfileArguments(): List<String> {
    return listOf(DESKTOP_RUN, "-PwithProfile")
}

// history к приложению не подключён: он приходит через search.
internal fun makeAppsBuild(): UserBuild {
    return UserBuild(
        outcomes = listOf(
            SUCCESS,
            SUCCESS,
            SUCCESS,
        ),
        screens = listOf(HISTORY_MODULE, SEARCH_MODULE),
    )
}

internal fun makeProfileBuild(): UserBuild {
    return UserBuild(
        outcomes = listOf(SUCCESS),
        screens = listOf(
            HISTORY_MODULE,
            "ProfileEntryModule::class,",
            SEARCH_MODULE,
        ),
    )
}

fun makeAppPluginMissing(): List<String> {
    return listOf(
        "user/app/AppComponent.kt:10: @StrataApp — только в модуле приложения: подключи к нему плагин " +
            "io.github.nakulov.strata.dagger.app",
    )
}
```

- [ ] 2. Проект. `project/settings.gradle.kts` — в `dependencyResolutionManagement { repositories { … } }` после `mavenCentral()`:

```kotlin
        // KotestKit публикуется только в GitHub Packages: gpr.user/gpr.key — из ~/.gradle, как у самого репозитория.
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
```

  и список модулей:

```kotlin
include(":shared")
include(":search")
include(":history")
include(":profile")
include(":app-android")
include(":app-desktop")
```

  `project/build.gradle.kts` целиком:

```kotlin
import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

plugins {
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.android.kotlin.multiplatform.library) apply false
    alias(libs.plugins.android.application) apply false
    id(/* id = */ "io.github.nakulov.strata.dagger") apply false
}

// Общее для всех модулей: свои скрипты показывают только то, что проверяют тесты.
subprojects {
    pluginManager.withPlugin(/* id = */ "com.android.kotlin.multiplatform.library") {
        extensions.configure<KotlinMultiplatformExtension> {
            jvmToolchain(jdkVersion = 17)
            jvm(name = "desktop")
            targets.withType<KotlinMultiplatformAndroidLibraryTarget>()
                .configureEach {
                    namespace = "user.${project.name}"
                    compileSdk {
                        version = release(version = 37) { minorApiLevel = 1 }
                    }
                    minSdk = 24
                }
        }
    }
}
```

  `project/shared/build.gradle.kts` — в `plugins` после Multiplatform:

```kotlin
    id(/* id = */ "com.android.kotlin.multiplatform.library")
```

  `project/search/build.gradle.kts` целиком:

```kotlin
plugins {
    id(/* id = */ "org.jetbrains.kotlin.multiplatform")
    id(/* id = */ "com.android.kotlin.multiplatform.library")
    id(/* id = */ "org.jetbrains.kotlin.plugin.compose")
    id(/* id = */ "org.jetbrains.kotlin.plugin.serialization")
    id(/* id = */ "io.github.nakulov.strata.dagger")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Спрятаны от приложений: собрать граф им даёт плагин .app.
            implementation(project(path = ":shared"))
            implementation(project(path = ":history"))
        }
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(libs.kotestkit)
        }
    }
}

tasks.withType<Test>()
    .configureEach {
        useJUnitPlatform()
    }
```

  Создать `project/history/build.gradle.kts` и такой же `project/profile/build.gradle.kts`:

```kotlin
plugins {
    id(/* id = */ "org.jetbrains.kotlin.multiplatform")
    id(/* id = */ "com.android.kotlin.multiplatform.library")
    id(/* id = */ "org.jetbrains.kotlin.plugin.compose")
    id(/* id = */ "org.jetbrains.kotlin.plugin.serialization")
    id(/* id = */ "io.github.nakulov.strata.dagger")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(path = ":shared"))
        }
    }
}
```

  Создать `project/history/src/commonMain/kotlin/user/history/HistoryRoute.kt`:

```kotlin
package user.history

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.Serializable

@Serializable
data object HistoryRoute : Route
```

  Создать `project/history/src/commonMain/kotlin/user/history/HistoryEntry.kt`:

```kotlin
package user.history

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.screenEntry
import user.shared.PlainView
import user.shared.PlainViewModel

@ScreenEntry
internal val historyEntry = screenEntry<HistoryRoute, PlainView, PlainViewModel>()
```

  Создать `project/history/src/androidMain/kotlin/user/history/HistoryComponent.kt`:

```kotlin
package user.history

import dagger.Component
import io.github.nakulov.strata.navigation.screen.ScreenFactory

@Component(modules = [HistoryEntryModule::class])
interface HistoryComponent {

    fun screens(): Set<ScreenFactory<*>>
}
```

  Создать `project/profile/src/commonMain/kotlin/user/profile/ProfileRoute.kt`:

```kotlin
package user.profile

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.Serializable

@Serializable
data object ProfileRoute : Route
```

  Создать `project/profile/src/commonMain/kotlin/user/profile/ProfileEntry.kt`:

```kotlin
package user.profile

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.screenEntry
import user.shared.PlainView
import user.shared.PlainViewModel

@ScreenEntry
internal val profileEntry = screenEntry<ProfileRoute, PlainView, PlainViewModel>()
```

  Создать `project/search/src/androidMain/kotlin/user/search/SearchComponent.kt`. Компонент — в `androidMain`: созданный модуль экрана из `commonMain` не виден:

```kotlin
package user.search

import dagger.Component
import io.github.nakulov.strata.navigation.screen.ScreenFactory

// Свой компонент модуля. Такой же есть в history: созданные Dagger классы в Android-приложении не должны повториться.
@Component(modules = [SearchEntryModule::class])
interface SearchComponent {

    fun screens(): Set<ScreenFactory<*>>
}
```

  Создать `project/search/src/desktopTest/kotlin/user/search/SearchGraphSpec.kt`. Компонент вложен в спеку: верхнеуровневая декларация в файле одна (KT-NAME-3):

```kotlin
package user.search

import dagger.Component
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.kotest.core.spec.style.BehaviorSpec
import user.history.HistoryEntryModule

class SearchGraphSpec : BehaviorSpec({
    val component = DaggerSearchGraphSpec_GraphComponent.create()

    shouldReturnTest(expected = 2, options = TestOptions(name = "граф теста создаёт экраны search и history")) {
        component.screens()
            .size
    }
}) {

    // Маленький граф в тесте модуля. Для экрана history ему нужен shared, который history прячет за implementation.
    @Component(modules = [SearchEntryModule::class, HistoryEntryModule::class])
    interface GraphComponent {

        fun screens(): Set<ScreenFactory<*>>
    }
}
```

  `project/app-desktop/build.gradle.kts` — блок `dependencies` заменить:

```kotlin
// Третий модуль экранов: тест подключает его, не трогая код приложения.
val withProfile: Provider<String> = providers.gradleProperty(/* propertyName = */ "withProfile")

dependencies {
    implementation(project(path = ":search"))
    if (withProfile.isPresent) {
        implementation(project(path = ":profile"))
    }
}
```

  Создать `project/app-android/build.gradle.kts`:

```kotlin
plugins {
    id(/* id = */ "com.android.application")
    id(/* id = */ "io.github.nakulov.strata.dagger.app")
}

android {
    namespace = "user.app"
    compileSdk {
        version = release(version = 37) { minorApiLevel = 1 }
    }
    defaultConfig {
        applicationId = "user.app"
        minSdk = 24
    }
}

kotlin {
    jvmToolchain(jdkVersion = 17)
}

dependencies {
    implementation(project(path = ":search"))
}
```

  Создать `project/app-android/src/main/AndroidManifest.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application />
</manifest>
```

  Создать `project/app-android/src/main/kotlin/user/app/AppComponent.kt` — как `app-desktop/src/main/kotlin/user/app/AppComponent.kt` в задаче 13, без изменений

- [ ] 3. Запустить `./gradlew :strata-dagger-gradle-test:test` — зелёный, 3 теста
- [ ] 4. Запустить `./gradlew :strata-dagger-gradle-test:check` — код выхода 0
- [ ] 5. Коммит — «TestKit: Android-приложение и третий модуль экранов»

### Приёмка
- [ ] Запустить `./gradlew build` — код выхода 0
- [ ] Запустить `./gradlew publishToMavenLocal` — код выхода 0, в `~/.m2` есть `strata-dagger-gradle` и маркеры обоих плагинов
- [ ] Что даёт этот PR — проверено: Android- и desktop-приложение собираются на нескольких модулях экранов
- [ ] Крайние случаи обработаны: экран через другой модуль, граф в тесте модуля, одинаковые компоненты в двух модулях, `@StrataApp` в модуле без плагина `.app`
- [ ] Критерии цели из «Обзора»:
  - модуль экранов и приложение подключаются одной строкой `plugins` — `project/search`, `project/app-android`, `project/app-desktop`
  - третий модуль открывается без правки кода — тест «третий модуль экранов без правки кода приложения»
  - экран модуля, подключённого через другой, найден — `HistoryEntryModule` в тесте «приложения и тест модуля экранов»
  - повторный `./gradlew build` без правок — `:strata-dagger-gradle-test:test UP-TO-DATE`
  - `./gradlew publish` включает плагин — в выводе `--dry-run` с заданными `GitHubPackagesUsername` и `GitHubPackagesPassword` есть задачи `:strata-dagger-gradle:publish…`

## Открыто
Нет.

## После завершения
- Первый выпуск по тегу: в GitHub Packages вместе с модулями появились `strata-dagger-gradle` и маркеры плагинов `io.github.nakulov.strata.dagger` и `io.github.nakulov.strata.dagger.app`
