# Соглашения ядра Strata проверяются при сборке

**Цель:** сборка падает с понятным сообщением, если наследник `Feature` содержит что-то кроме передачи частей или действие помечено не ровно одним маркером.
**Архитектура:** новый модуль `strata-detekt` на Kotlin JVM — набор правил detekt `strata` из двух правил с анализом типов; конфиг внутри jar включает оба. Модуль публикуется вместе с остальными `strata-*`, а модули Strata и sample подключают его через `detektPlugins`.
**Стек:** Kotlin JVM 2.5.0, detekt 2.0.0-alpha.6 (Analysis API), Kotest + KotestKit, convention-плагины `build-logic`.

---

## Ограничения
- `detekt-api` — только `compileOnly`: во время работы его даёт detekt потребителя.
- Основной код `strata-detekt` не зависит от `strata-core`: типы ищутся по полным именам. Зависимость — только в тестах.
- Покрытие `strata-detekt` — `coverageMinBound = 100`.
- Подавлений ровно два, согласованы на груминге (`KT-DOC-7`): `TestAction.Ambiguous` и `makeAnonymousFeature()`.
- Контроль ABI (`.api`) для `strata-detekt` не заводим — решение при плане.
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: правила `FeatureOnlyPassesParts` и `SingleActionMarker`, их публикация и подключение к модулям этого репозитория.
- Какую проблему решает, что даёт: два соглашения ядра компилятор не проверяет. Два маркера падают только в рантайме, действие без маркера не ловится совсем.
- Как встраивается: `check` уже запускает задачи detekt с типами (`detektMainDesktop`, `detektTestDesktop`, `detektMainAndroid`, у JVM-модулей `detektMain`, `detektTest`) — правила работают в них.
- Критерии цели:
  - поле, метод, `init`, вложенный класс, `companion object` у наследника `Feature` или `val`/`var` в его конструкторе роняют `check`;
  - действие с двумя маркерами или без маркера роняет `check`;
  - сообщение говорит, что не так и как исправить;
  - на текущем коде `./gradlew build` зелёный;
  - потребитель подключает правила одной строкой `detektPlugins(…)`.

## Контекст
- Задействованные файлы:
  - `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/Feature.kt:64` — базовый класс фичи
  - `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/action/Action.kt` — `Action` и проверка двух маркеров в рантайме; `Wish.kt`, `Internal.kt` — маркеры, оба наследуют `Action`
  - `build-logic/convention/src/main/kotlin/strata.library.gradle.kts` — публикация, которая становится общей
  - `build-logic/convention/src/main/kotlin/strata.multiplatform.gradle.kts:50` — настройка detekt
- Паттерны: свои правила detekt стандарта — `gradle-plugin/detekt-rules` в engineering-standards (`Rule` + `Entity.atName` + `report`, спека через `findLintLines`).
- Зависимости: `dev.detekt:detekt-api`, `dev.detekt:detekt-test` версии `detekt` из каталога; `createEnvironment()` приходит с `detekt-test`.
- Проверено опытом (клон репозитория во временной папке, 2026-12-22): весь код плана собран, `./gradlew build` зелёный; нарушение в `CounterFeature` ловится и с исходниками, и с опубликованным jar (`-Pstrata.useArtifacts`).

## Структура файлов
Карта пакетов `strata-detekt` (`io.github.nakulov.strata.detekt`):
- корень — точка входа: набор правил для detekt
- `feature` — соглашение о наследнике `Feature`
- `action` — соглашение о маркерах действия
- `type` — проверка наследования по типам
- `fixture` (только тесты) — перевод находок detekt в сравнимый вид
- Источник структуры: `COM-PKG` — в документации проекта структуры нет; пакеты согласованы на груминге

PR 1 — 20 файлов:
- Создать: `build-logic/convention/src/main/kotlin/strata.publishing.gradle.kts` — группа, POM и репозиторий публикации
- Изменить: `build-logic/convention/src/main/kotlin/strata.library.gradle.kts` — публикация берётся из `strata.publishing`
- Создать: `build-logic/convention/src/main/kotlin/strata.jvm.library.gradle.kts` — библиотечный модуль на Kotlin JVM
- Изменить: `settings.gradle.kts:66` — модуль `:strata-detekt`
- Изменить: `gradle/libs.versions.toml:25,67` — `detekt-api`, `detekt-test`, плагин `strata-jvm-library`
- Изменить: `detekt-project.yml:11` — KDoc публичного API `strata-detekt` проверяется (KDOC-1)
- Создать: `strata-detekt/build.gradle.kts` — зависимости модуля
- Создать: `strata-detekt/src/main/kotlin/io/github/nakulov/strata/detekt/type/IsSubclassOf.kt` — вход: `KtClassOrObject.isSubclassOf(classId: ClassId): Boolean`
- Создать: `strata-detekt/src/main/kotlin/io/github/nakulov/strata/detekt/feature/FeatureOnlyPassesParts.kt` — правило о наследнике `Feature`
- Создать: `strata-detekt/src/main/kotlin/io/github/nakulov/strata/detekt/action/SingleActionMarker.kt` — правило о маркерах
- Создать: `strata-detekt/src/main/kotlin/io/github/nakulov/strata/detekt/StrataRuleSetProvider.kt` — набор правил
- Создать: `strata-detekt/src/main/resources/META-INF/services/dev.detekt.api.RuleSetProvider` — регистрация набора
- Создать: `strata-detekt/src/main/resources/config/config.yml` — включает правила у потребителя
- Создать: `strata-detekt/src/test/kotlin/io/github/nakulov/strata/detekt/fixture/FindLintLines.kt` — находки строками
- Создать: `strata-detekt/src/test/kotlin/io/github/nakulov/strata/detekt/feature/FeatureOnlyPassesPartsSpec.kt`, `FeatureOnlyPassesPartsSpecData.kt` — случаи правила
- Создать: `strata-detekt/src/test/kotlin/io/github/nakulov/strata/detekt/action/SingleActionMarkerSpec.kt`, `SingleActionMarkerSpecData.kt` — случаи правила
- Создать: `strata-detekt/src/test/kotlin/io/github/nakulov/strata/detekt/StrataRuleSetProviderSpec.kt`, `StrataRuleSetProviderSpecData.kt` — регистрация, состав и конфиг набора

PR 2 — 5 файлов:
- Изменить: `build-logic/convention/src/main/kotlin/strata.multiplatform.gradle.kts:48` — правила для KMP-модулей
- Изменить: `build-logic/convention/src/main/kotlin/strata.sample.desktop.gradle.kts:18` — правила для десктоп-приложения
- Изменить: `strata-core/src/commonTest/kotlin/io/github/nakulov/strata/core/fixture/TestAction.kt:17` — согласованное подавление
- Изменить: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/saving/FeatureStorageSpecData.kt:18` — согласованное подавление
- Изменить: `README.md:32` — подключение правил у потребителя

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — модуль `strata-detekt` в этом репозитории.
- Подход и архитектура: правило обходит классы и `object`, по типам решает, наследник ли это `Feature` или `Action`, и сообщает об одном нарушении на класс.
- Решения:
  - Kotlin JVM, а не KMP — detekt загружает правила в JVM сборки.
  - Convention-плагин `strata.jvm.library` — изменено при плане: на груминге `strata-detekt` применял общий плагин публикации напрямую. Kotlin-плагин с версией в скрипте модуля загружается вторым загрузчиком классов, и сборка падает: «The Kotlin Gradle plugin was loaded multiple times».
  - `strata-detekt` не применяет `strata.multiplatform`: тот сам подключает эти правила.
  - `compile-test-snippets=true` в тестах — пример с опечаткой иначе остаётся без типов, и случай «правило молчит» проходит впустую.
  - Спека сверяет текст файла регистрации, а не загрузку через `ServiceLoader` — изменено при плане: выбор набора из загруженных — логика в тесте (`KT-TEST-6`), результат зависит от порядка classpath. Загрузку самим detekt проверяет PR 2: красный прогон задачи 5 и приёмка.
- Как вписывается в систему: `release.yml` публикует модуль сам (`./gradlew publish`); с `-Pstrata.useArtifacts` sample берёт из `~/.m2` и правила.
- Обратная совместимость: нужна для публикации остальных `strata-*` — группа, POM и репозиторий не меняются, только переезжают.
- Запасной: нет — другие варианты отклонены на груминге.
- Отклонено: правила в `engineering-standards` — правило и контракт в разных репозиториях; правила в `build-logic` без публикации — внешние приложения их не получат; отложить до первого внешнего проекта; только правило про наследника.

## Технические детали
- Структуры данных и изменения: новых моделей нет.
- Параметры и форматы: набор `strata`, правила без настроек, кроме `active`. Находка — на имени класса, у анонимного `object` — на выражении.
- Поток обработки:
  1. `visitClassOrObject` — дешёвая проверка по тексту (есть ли тело, конкретный ли класс), затем типы.
  2. `isSubclassOf` смотрит родителей на любой глубине; тип не определился — `false`, правило молчит, ошибку покажет компилятор.
- Слабые места, приняты на груминге: обычная задача `detekt` (без типов) правила не выполняет; файлы `*.desktop.kt` и `*.android.kt` здесь исключены из detekt.
- У потребителя с `buildUponDefaultConfig = false` правила не включаются (проверено опытом) — в README.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: Модуль с правилами собирается и публикуется
  - [x] Задача 1: Публикация `strata-*` настроена в одном плагине
  - [ ] Задача 2: Тело у наследника `Feature` — нарушение
  - [ ] Задача 3: Не ровно один маркер у действия — нарушение
  - [ ] Задача 4: detekt находит набор и включает его сам
  - [ ] Приёмка
- PR 2: Код Strata и sample проверяется правилами
  - [ ] Задача 5: Правила подключены к модулям
  - [ ] Задача 6: README объясняет подключение у потребителя
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- Проверка на выпуске: `strata-detekt` появился в GitHub Packages

## PR 1: Модуль с правилами собирается и публикуется
**Объём:** `build-logic/`, `strata-detekt/`, `settings.gradle.kts`, `gradle/libs.versions.toml`, `detekt-project.yml` — модуль, его сборка и публикация; ≈ 20 файлов

### Задача 1: Публикация `strata-*` настроена в одном плагине
- Создать: `build-logic/convention/src/main/kotlin/strata.publishing.gradle.kts` — группа, POM и репозиторий
- Изменить: `build-logic/convention/src/main/kotlin/strata.library.gradle.kts` — без своей публикации

Тест: не применим — скрипты сборки без логики; проверка — публикация модуля.

- [x] 1. Создать `strata.publishing.gradle.kts`:
```kotlin
import io.github.nakulov.strata.buildlogic.config.StrataBuild

// Публикация модуля strata-*: группа, POM и репозиторий. Применяют strata.library и strata.jvm.library.
plugins {
    `maven-publish`
}

group = StrataBuild.GROUP

publishing {
    publications.withType<MavenPublication>()
        .configureEach {
            pom {
                name = project.name
                url = "https://github.com/Nakulov/android-arch"
            }
        }
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri(/* path = */ "https://maven.pkg.github.com/Nakulov/android-arch")
            // Логин и токен — свойства GitHubPackagesUsername / GitHubPackagesPassword, нужны только при publish.
            credentials(PasswordCredentials::class)
        }
    }
}
```
- [x] 2. Заменить `strata.library.gradle.kts` целиком:
```kotlin
import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation

// Библиотечный модуль strata-*: KMP-модуль Strata (strata.multiplatform), контроль публичного API и публикация
// (strata.publishing). KMP сам создаёт публикацию на каждую цель (strata-core-android, strata-core-desktop)
// и корневую с метаданными. Порог покрытия `standards { coverageMinBound }` задаёт модуль.
plugins {
    id(/* id = */ "strata.multiplatform")
    id(/* id = */ "strata.publishing")
}

kotlin {
    explicitApi()
    // Валидация ABI в KGP экспериментальная; отдельный binary-compatibility-validator отклонён — развитие ушло в KGP.
    @OptIn(ExperimentalAbiValidation::class)
    abiValidation()
}

tasks.check {
    dependsOn("checkLegacyAbi")
}
```
- [x] 3. Запустить `./gradlew :strata-core:check :strata-core:publishToMavenLocal --parallel` — `BUILD SUCCESSFUL`
- [x] 4. Коммит

### Задача 2: Тело у наследника `Feature` — нарушение
- Создать: `build-logic/convention/src/main/kotlin/strata.jvm.library.gradle.kts` — модуль на Kotlin JVM
- Изменить: `settings.gradle.kts:66`, `gradle/libs.versions.toml:25,67`, `detekt-project.yml:11` — новый модуль
- Создать: `strata-detekt/build.gradle.kts` — зависимости модуля
- Создать: `strata-detekt/src/main/kotlin/io/github/nakulov/strata/detekt/type/IsSubclassOf.kt` — проверка наследования
- Создать: `strata-detekt/src/main/kotlin/io/github/nakulov/strata/detekt/feature/FeatureOnlyPassesParts.kt` — правило
- Создать: `strata-detekt/src/test/kotlin/io/github/nakulov/strata/detekt/fixture/FindLintLines.kt` — находки строками
- Создать: `strata-detekt/src/test/kotlin/io/github/nakulov/strata/detekt/feature/FeatureOnlyPassesPartsSpec.kt`, `FeatureOnlyPassesPartsSpecData.kt` — случаи

- [ ] 1. Подготовить модуль.

`build-logic/convention/src/main/kotlin/strata.jvm.library.gradle.kts`:
```kotlin
import io.github.nakulov.strata.buildlogic.config.StrataBuild
import io.github.nakulov.strata.buildlogic.config.libs

// Библиотечный модуль strata-* на Kotlin JVM, а не KMP: для инструментов сборки. Тесты Kotest на JUnit Platform,
// detekt с правилами проекта и публикация (strata.publishing). Порог `standards { coverageMinBound }` задаёт модуль.
plugins {
    id(/* id = */ "org.jetbrains.kotlin.jvm")
    id(/* id = */ "standards.kotlin")
    id(/* id = */ "strata.publishing")
}

kotlin {
    explicitApi()
    jvmToolchain(StrataBuild.JVM_VERSION)
}

java {
    withSourcesJar()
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
    config.from(rootProject.file(/* path = */ "detekt-project.yml"))
}

// Kotlin JVM, в отличие от KMP, публикацию сам не создаёт.
publishing {
    publications {
        create<MavenPublication>(/* name = */ "maven") {
            from(components["java"])
        }
    }
}
```

`settings.gradle.kts` — после `include(":strata-core-test")`:
```kotlin
include(":strata-detekt")
```

`gradle/libs.versions.toml` — после строки `detekt-gradle-plugin = …`:
```toml

# Правила detekt (strata-detekt)
detekt-api = { module = "dev.detekt:detekt-api", version.ref = "detekt" }
detekt-test = { module = "dev.detekt:detekt-test", version.ref = "detekt" }
```
и после строки `strata-library = …`:
```toml
strata-jvm-library = { id = "strata.jvm.library" }
```

`detekt-project.yml` — в `includes: &documentedModules` после строки `'**/strata-core/src/*Main/**'`:
```yaml
      - '**/strata-detekt/src/main/**'
```

`strata-detekt/build.gradle.kts`:
```kotlin
plugins {
    alias(libs.plugins.strata.jvm.library)
}

dependencies {
    // detekt-api во время работы даёт сам detekt потребителя.
    compileOnly(libs.detekt.api)

    // Правила ищут типы по полным именам: тесты на настоящем ядре падают, если тип переименован.
    testImplementation(projects.strataCore)
    testImplementation(libs.detekt.api)
    testImplementation(libs.detekt.test)
}

tasks.test {
    // Без флага пример с ошибкой компиляции остаётся без типов, и случай «правило молчит» проходит впустую.
    systemProperty(/* name = */ "compile-test-snippets", /* value = */ "true")
}

// Порог — замер (KT-TEST-7): поднимается, не снижается.
standards {
    coverageMinBound = 100
}
```
- [ ] 2. Тест: нарушения — поле, метод, `init`, вложенный класс, `companion object`, `val` в конструкторе, анонимный `object`, промежуточный класс; молчит — передача частей, функция рядом, не `Feature`, `@Suppress`.

`fixture/FindLintLines.kt`:
```kotlin
package io.github.nakulov.strata.detekt.fixture

import dev.detekt.api.RequiresAnalysisApi
import dev.detekt.api.Rule
import dev.detekt.test.lintWithContext
import dev.detekt.test.utils.createEnvironment

// Исключение KT-TEST-6: находку detekt не сравнить с ожидаемым целиком — в ней PSI-элемент файла,
// поэтому тесты сравнивают строки «строка:столбец сообщение».
internal fun <T> T.findLintLines(code: String): List<String> where T : Rule, T : RequiresAnalysisApi {
    return lintWithContext(createEnvironment(), code)
        .map { finding ->
            val source = finding.entity
                .location
                .source
            "${source.line}:${source.column} ${finding.message}"
        }
}
```

`feature/FeatureOnlyPassesPartsSpec.kt`:
```kotlin
package io.github.nakulov.strata.detekt.feature

import dev.detekt.api.Config
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.detekt.fixture.findLintLines
import io.kotest.core.spec.style.BehaviorSpec

class FeatureOnlyPassesPartsSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "наследник: ${case.arg2}" },
        case(
            arg1 = makeClassFindings(),
            arg2 = "поле",
            arg3 = makeFeatureCode(body = "val limit: Int = 1"),
        ),
        case(
            arg1 = makeClassFindings(),
            arg2 = "метод",
            arg3 = makeFeatureCode(body = "fun load() = Unit"),
        ),
        case(
            arg1 = makeClassFindings(),
            arg2 = "init",
            arg3 = makeFeatureCode(body = "init { println() }"),
        ),
        case(
            arg1 = makeClassFindings(),
            arg2 = "вложенный класс",
            arg3 = makeFeatureCode(body = "class Query"),
        ),
        case(
            arg1 = makeClassFindings(),
            arg2 = "companion object",
            arg3 = makeFeatureCode(body = "companion object"),
        ),
        case(
            arg1 = makeClassFindings(),
            arg2 = "val в конструкторе",
            arg3 = makeConstructorCode(parameter = "val actor: SearchActor"),
        ),
        case(
            arg1 = makeAnonymousFindings(),
            arg2 = "анонимный object с телом",
            arg3 = makeAnonymousCode(),
        ),
        case(
            arg1 = makeIndirectFindings(),
            arg2 = "через промежуточный класс",
            arg3 = makeIndirectCode(),
        ),
        case(
            arg1 = emptyList(),
            arg2 = "только передача частей",
            arg3 = makeConstructorCode(parameter = "actor: SearchActor"),
        ),
        case(
            arg1 = emptyList(),
            arg2 = "функция рядом с классом",
            arg3 = makeNeighborFunctionCode(),
        ),
        case(
            arg1 = emptyList(),
            arg2 = "тело не у Feature",
            arg3 = NOT_FEATURE_CODE,
        ),
        case(
            arg1 = emptyList(),
            arg2 = "подавлено",
            arg3 = makeSuppressedCode(),
        ),
    ) { expected, _, code ->
        shouldReturnTest(expected) { FeatureOnlyPassesParts(Config.empty).findLintLines(code) }
    }
})
```

`feature/FeatureOnlyPassesPartsSpecData.kt`:
```kotlin
package io.github.nakulov.strata.detekt.feature

const val FEATURE_TEXT =
    "Наследник Feature только передаёт части в конструктор базы: убери тело и val/var конструктора, " +
        "логику перенеси в Actor, Reducer или процессор."

const val NOT_FEATURE_CODE = """
open class Screen

class SearchScreen(val title: String) : Screen() {

    fun load() = Unit
}
"""

// Части фичи — общие для всех примеров: проверяемый класс всегда начинается со строки 11.
private const val PARTS_CODE = """
import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.news.News

interface SearchAction : Action

class SearchActor : Actor<SearchAction, Int, String>()

"""

private const val PARENT_CODE =
    "Feature<SearchAction, Int, String, News>(initialState = 0, actor = SearchActor(), reducer = { state, _ -> state })"

fun makeFeatureCode(body: String): String {
    return "${PARTS_CODE}class SearchFeature : $PARENT_CODE {\n    $body\n}\n"
}

fun makeConstructorCode(parameter: String): String {
    return "${PARTS_CODE}class SearchFeature($parameter) : Feature<SearchAction, Int, String, News>(\n" +
        "    initialState = 0,\n    actor = actor,\n    reducer = { state, _ -> state },\n)\n"
}

fun makeAnonymousCode(): String {
    return "${PARTS_CODE}val feature = object : $PARENT_CODE {\n    val limit: Int = 1\n}\n"
}

fun makeIndirectCode(): String {
    return "${PARTS_CODE}abstract class BaseFeature : $PARENT_CODE\n\n" +
        "class SearchFeature : BaseFeature() {\n    fun load() = Unit\n}\n"
}

fun makeNeighborFunctionCode(): String {
    return "${PARTS_CODE}class SearchFeature : $PARENT_CODE\n\nprivate fun load() = Unit\n"
}

fun makeSuppressedCode(): String {
    return "$PARTS_CODE@Suppress(\"FeatureOnlyPassesParts\")\n" +
        "class SearchFeature : $PARENT_CODE {\n    fun load() = Unit\n}\n"
}

fun makeClassFindings(): List<String> {
    return listOf(element = "11:7 $FEATURE_TEXT")
}

fun makeAnonymousFindings(): List<String> {
    return listOf(element = "11:15 $FEATURE_TEXT")
}

fun makeIndirectFindings(): List<String> {
    return listOf(element = "13:7 $FEATURE_TEXT")
}
```
- [ ] 3. Минимальный код: проверка наследования и правило.

`type/IsSubclassOf.kt`:
```kotlin
package io.github.nakulov.strata.detekt.type

import org.jetbrains.kotlin.analysis.api.analyze
import org.jetbrains.kotlin.name.ClassId
import org.jetbrains.kotlin.psi.KtClassOrObject

/** Есть ли [classId] среди родителей класса, на любой глубине. Сам класс [classId] своим наследником не считается. */
internal fun KtClassOrObject.isSubclassOf(classId: ClassId): Boolean {
    val declaration = this
    return analyze(declaration) {
        declaration.classSymbol
            ?.superTypes
            .orEmpty()
            .any { superType -> superType.isSubtypeOf(classId) }
    }
}
```

`feature/FeatureOnlyPassesParts.kt`:
```kotlin
package io.github.nakulov.strata.detekt.feature

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.RequiresAnalysisApi
import dev.detekt.api.Rule
import io.github.nakulov.strata.detekt.type.isSubclassOf
import org.jetbrains.kotlin.name.ClassId
import org.jetbrains.kotlin.psi.KtClassOrObject

private const val MESSAGE =
    "Наследник Feature только передаёт части в конструктор базы: убери тело и val/var конструктора, " +
        "логику перенеси в Actor, Reducer или процессор."

private val FEATURE = ClassId.fromString(string = "io/github/nakulov/strata/core/Feature")

internal class FeatureOnlyPassesParts(
    config: Config,
) : Rule(config, description = "Наследник Feature только передаёт части в конструктор базы."),
    RequiresAnalysisApi {

    override fun visitClassOrObject(classOrObject: KtClassOrObject) {
        super.visitClassOrObject(classOrObject)
        if (!hasOwnMembers(classOrObject) || !classOrObject.isSubclassOf(FEATURE)) return
        val entity = Entity.atName(classOrObject)
        val finding = Finding(entity, MESSAGE)
        report(finding)
    }

    private fun hasOwnMembers(classOrObject: KtClassOrObject): Boolean {
        val hasConstructorProperty = classOrObject.primaryConstructorParameters
            .any { parameter -> parameter.hasValOrVar() }
        return hasConstructorProperty || classOrObject.declarations.isNotEmpty()
    }
}
```
- [ ] 4. Запустить `./gradlew :strata-detekt:test --tests '*FeatureOnlyPassesPartsSpec*'` — `BUILD SUCCESSFUL`
- [ ] 5. Запустить `./gradlew :strata-detekt:check --parallel` — `BUILD SUCCESSFUL`
- [ ] 6. Коммит — тест и код вместе

### Задача 3: Не ровно один маркер у действия — нарушение
- Создать: `strata-detekt/src/main/kotlin/io/github/nakulov/strata/detekt/action/SingleActionMarker.kt` — правило
- Создать: `strata-detekt/src/test/kotlin/io/github/nakulov/strata/detekt/action/SingleActionMarkerSpec.kt`, `SingleActionMarkerSpecData.kt` — случаи

- [ ] 1. Тест: нарушения — два маркера, ни одного, второй маркер через родителя; молчит — один маркер, маркер через родителя, `interface`, `sealed` и `abstract` без маркера, не `Action`, `@Suppress`.

`action/SingleActionMarkerSpec.kt`:
```kotlin
package io.github.nakulov.strata.detekt.action

import dev.detekt.api.Config
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.detekt.fixture.findLintLines
import io.kotest.core.spec.style.BehaviorSpec

class SingleActionMarkerSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "действие: ${case.arg2}" },
        case(
            arg1 = makeTwoMarkersFindings(),
            arg2 = "два маркера",
            arg3 = TWO_MARKERS_CODE,
        ),
        case(
            arg1 = makeNoMarkerFindings(),
            arg2 = "без маркера",
            arg3 = NO_MARKER_CODE,
        ),
        case(
            arg1 = makeInheritedSecondMarkerFindings(),
            arg2 = "второй маркер через родителя",
            arg3 = INHERITED_SECOND_MARKER_CODE,
        ),
        case(
            arg1 = emptyList(),
            arg2 = "один маркер",
            arg3 = ONE_MARKER_CODE,
        ),
        case(
            arg1 = emptyList(),
            arg2 = "маркер через родителя",
            arg3 = INHERITED_MARKER_CODE,
        ),
        case(
            arg1 = emptyList(),
            arg2 = "interface, sealed и abstract без маркера",
            arg3 = NOT_CONCRETE_CODE,
        ),
        case(
            arg1 = emptyList(),
            arg2 = "не Action",
            arg3 = NOT_ACTION_CODE,
        ),
        case(
            arg1 = emptyList(),
            arg2 = "подавлено",
            arg3 = SUPPRESSED_MARKERS_CODE,
        ),
    ) { expected, _, code ->
        shouldReturnTest(expected) { SingleActionMarker(Config.empty).findLintLines(code) }
    }
})
```

`action/SingleActionMarkerSpecData.kt`:
```kotlin
package io.github.nakulov.strata.detekt.action

const val TWO_MARKERS_TEXT =
    "Действие помечено и Wish, и Internal: оставь один маркер — Wish, если действие приходит снаружи, " +
        "Internal, если фича отправляет его себе сама."
const val NO_MARKER_TEXT =
    "Действие без маркера нельзя отправить: добавь Wish, если действие приходит снаружи, " +
        "или Internal, если фича отправляет его себе сама."

const val TWO_MARKERS_CODE = """
import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Internal
import io.github.nakulov.strata.core.action.Wish

sealed interface SearchAction : Action {

    data object Sync : SearchAction, Wish, Internal
}
"""

const val NO_MARKER_CODE = """
import io.github.nakulov.strata.core.action.Action

sealed interface SearchAction : Action {

    data class Query(val text: String) : SearchAction
}
"""

const val INHERITED_SECOND_MARKER_CODE = """
import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Internal
import io.github.nakulov.strata.core.action.Wish

sealed interface SearchAction : Action

sealed interface SearchWish : SearchAction, Wish

data object Sync : SearchWish, Internal
"""

const val ONE_MARKER_CODE = """
import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Internal
import io.github.nakulov.strata.core.action.Wish

sealed interface SearchAction : Action {

    data class Query(val text: String) : SearchAction, Wish

    data object Retry : SearchAction, Internal
}
"""

const val INHERITED_MARKER_CODE = """
import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

sealed interface SearchAction : Action

sealed interface SearchWish : SearchAction, Wish

data object Clear : SearchWish
"""

const val NOT_CONCRETE_CODE = """
import io.github.nakulov.strata.core.action.Action

interface SearchAction : Action

sealed class FilterAction : SearchAction

abstract class SortAction : SearchAction
"""

const val NOT_ACTION_CODE = """
data object Sync
"""

const val SUPPRESSED_MARKERS_CODE = """
import io.github.nakulov.strata.core.action.Internal
import io.github.nakulov.strata.core.action.Wish

@Suppress("SingleActionMarker")
data object Sync : Wish, Internal
"""

fun makeTwoMarkersFindings(): List<String> {
    return listOf(element = "8:17 $TWO_MARKERS_TEXT")
}

fun makeNoMarkerFindings(): List<String> {
    return listOf(element = "6:16 $NO_MARKER_TEXT")
}

fun makeInheritedSecondMarkerFindings(): List<String> {
    return listOf(element = "10:13 $TWO_MARKERS_TEXT")
}
```
- [ ] 2. Минимальный код: `action/SingleActionMarker.kt`:
```kotlin
package io.github.nakulov.strata.detekt.action

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.RequiresAnalysisApi
import dev.detekt.api.Rule
import io.github.nakulov.strata.detekt.type.isSubclassOf
import org.jetbrains.kotlin.lexer.KtTokens
import org.jetbrains.kotlin.name.ClassId
import org.jetbrains.kotlin.psi.KtClass
import org.jetbrains.kotlin.psi.KtClassOrObject

private const val TWO_MARKERS_MESSAGE =
    "Действие помечено и Wish, и Internal: оставь один маркер — Wish, если действие приходит снаружи, " +
        "Internal, если фича отправляет его себе сама."
private const val NO_MARKER_MESSAGE =
    "Действие без маркера нельзя отправить: добавь Wish, если действие приходит снаружи, " +
        "или Internal, если фича отправляет его себе сама."

private val ACTION = ClassId.fromString(string = "io/github/nakulov/strata/core/action/Action")
private val WISH = ClassId.fromString(string = "io/github/nakulov/strata/core/action/Wish")
private val INTERNAL = ClassId.fromString(string = "io/github/nakulov/strata/core/action/Internal")

internal class SingleActionMarker(
    config: Config,
) : Rule(config, description = "Действие помечено ровно одним маркером: Wish или Internal."),
    RequiresAnalysisApi {

    override fun visitClassOrObject(classOrObject: KtClassOrObject) {
        super.visitClassOrObject(classOrObject)
        if (!isConcrete(classOrObject) || !classOrObject.isSubclassOf(ACTION)) return
        val message = findProblem(classOrObject) ?: return
        val entity = Entity.atName(classOrObject)
        val finding = Finding(entity, message)
        report(finding)
    }

    // Маркер выбирает конкретное действие: у интерфейса, sealed и abstract его ещё может не быть.
    private fun isConcrete(classOrObject: KtClassOrObject): Boolean {
        val isInterface = classOrObject is KtClass && classOrObject.isInterface()
        return !isInterface &&
            !classOrObject.hasModifier(KtTokens.SEALED_KEYWORD) &&
            !classOrObject.hasModifier(KtTokens.ABSTRACT_KEYWORD)
    }

    private fun findProblem(action: KtClassOrObject): String? {
        val isWish = action.isSubclassOf(WISH)
        val isInternal = action.isSubclassOf(INTERNAL)
        return when {
            isWish && isInternal -> TWO_MARKERS_MESSAGE
            !isWish && !isInternal -> NO_MARKER_MESSAGE
            else -> null
        }
    }
}
```
- [ ] 3. Запустить `./gradlew :strata-detekt:test --tests '*SingleActionMarkerSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :strata-detekt:check --parallel` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит — тест и код вместе

### Задача 4: detekt находит набор и включает его сам
- Создать: `strata-detekt/src/main/kotlin/io/github/nakulov/strata/detekt/StrataRuleSetProvider.kt` — набор правил
- Создать: `strata-detekt/src/main/resources/META-INF/services/dev.detekt.api.RuleSetProvider` — регистрация
- Создать: `strata-detekt/src/main/resources/config/config.yml` — включение правил
- Создать: `strata-detekt/src/test/kotlin/io/github/nakulov/strata/detekt/StrataRuleSetProviderSpec.kt`, `StrataRuleSetProviderSpecData.kt` — регистрация, состав, конфиг

- [ ] 1. Тест: набор зарегистрирован, в нём оба правила, конфиг из jar включает каждое.

`StrataRuleSetProviderSpec.kt`:
```kotlin
package io.github.nakulov.strata.detekt

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.kotest.core.spec.style.BehaviorSpec

class StrataRuleSetProviderSpec : BehaviorSpec({
    shouldReturnTest(makeStrataRuleSetId(), options = TestOptions(name = "имя набора")) {
        StrataRuleSetProvider().ruleSetId
    }

    shouldReturnTest(STRATA_REGISTRATION, options = TestOptions(name = "набор зарегистрирован для detekt")) {
        StrataRuleSetProvider::class.java
            .getResource(/* name = */ "/META-INF/services/dev.detekt.api.RuleSetProvider")
            ?.readText()
    }

    shouldReturnTest(makeStrataRuleNames(), options = TestOptions(name = "правила набора")) {
        StrataRuleSetProvider().instance()
            .rules
            .keys
    }

    shouldReturnTest(STRATA_CONFIG, options = TestOptions(name = "конфиг в jar включает каждое правило")) {
        StrataRuleSetProvider::class.java
            .getResource(/* name = */ "/config/config.yml")
            ?.readText()
    }
})
```

`StrataRuleSetProviderSpecData.kt`:
```kotlin
package io.github.nakulov.strata.detekt

import dev.detekt.api.RuleName
import dev.detekt.api.RuleSetId

const val STRATA_REGISTRATION = "io.github.nakulov.strata.detekt.StrataRuleSetProvider\n"

const val STRATA_CONFIG = """strata:
  FeatureOnlyPassesParts:
    active: true
  SingleActionMarker:
    active: true
"""

fun makeStrataRuleSetId(): RuleSetId {
    return RuleSetId(value = "strata")
}

fun makeStrataRuleNames(): Set<RuleName> {
    return setOf(RuleName(value = "FeatureOnlyPassesParts"), RuleName(value = "SingleActionMarker"))
}
```
- [ ] 2. Минимальный код: набор, регистрация, конфиг.

`StrataRuleSetProvider.kt`:
````kotlin
package io.github.nakulov.strata.detekt

import dev.detekt.api.RuleSet
import dev.detekt.api.RuleSetId
import dev.detekt.api.RuleSetProvider
import io.github.nakulov.strata.detekt.action.SingleActionMarker
import io.github.nakulov.strata.detekt.feature.FeatureOnlyPassesParts

/**
 * Набор правил detekt `strata`. Проверяет соглашения ядра Strata, которые не проверяет компилятор.
 *
 * ### Как работает
 * detekt находит набор сам, когда артефакт подключён через `detektPlugins`. Оба правила включены. Им нужны типы,
 * поэтому работают они только в задачах detekt с анализом типов.
 *
 * ### Пример
 * ```
 * dependencies {
 *     detektPlugins("io.github.nakulov.strata:strata-detekt:<версия>")
 * }
 * ```
 */
public class StrataRuleSetProvider : RuleSetProvider {

    override val ruleSetId: RuleSetId = RuleSetId(value = "strata")

    override fun instance(): RuleSet {
        return RuleSet(
            ruleSetId,
            listOf({ config -> FeatureOnlyPassesParts(config) }, { config -> SingleActionMarker(config) }),
        )
    }
}
````

`META-INF/services/dev.detekt.api.RuleSetProvider`:
```text
io.github.nakulov.strata.detekt.StrataRuleSetProvider
```

`config/config.yml`:
```yaml
strata:
  FeatureOnlyPassesParts:
    active: true
  SingleActionMarker:
    active: true
```
- [ ] 3. Запустить `./gradlew :strata-detekt:test --tests '*StrataRuleSetProviderSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :strata-detekt:check --parallel` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит — тест и код вместе

### Приёмка
- [ ] Запустить `./gradlew build --parallel` — `BUILD SUCCESSFUL`
- [ ] Запустить `./gradlew publishToMavenLocal --parallel` — `BUILD SUCCESSFUL`
- [ ] В `~/.m2/repository/io/github/nakulov/strata/strata-detekt/0.0.0-SNAPSHOT/` есть jar, sources и POM
- [ ] Крайние случаи обработаны: анонимный `object`, промежуточный класс, маркер через родителя — спеками

## PR 2: Код Strata и sample проверяется правилами
**Объём:** `strata.multiplatform`, `strata.sample.desktop` — подключение; `TestAction.kt`, `FeatureStorageSpecData.kt` — согласованные подавления; `README.md` — подключение у потребителя; ≈ 5 файлов

### Задача 5: Правила подключены к модулям
- Изменить: `build-logic/convention/src/main/kotlin/strata.multiplatform.gradle.kts:48` — `detektPlugins`
- Изменить: `build-logic/convention/src/main/kotlin/strata.sample.desktop.gradle.kts:18` — `detektPlugins`
- Изменить: `strata-core/src/commonTest/kotlin/io/github/nakulov/strata/core/fixture/TestAction.kt:17` — подавление
- Изменить: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/saving/FeatureStorageSpecData.kt:18` — подавление

Отдельной спеки нет: проверка — сами задачи detekt, красный прогон показывает намеренные нарушения.

- [ ] 1. Подключить правила.

`strata.multiplatform.gradle.kts` — перед комментарием «Правила проекта поверх стандарта»:
```kotlin
// Соглашения ядра Strata проверяются на самих модулях и sample.
dependencies {
    detektPlugins(project(path = ":strata-detekt"))
}
```

`strata.sample.desktop.gradle.kts` — блок `dependencies`:
```kotlin
dependencies {
    testImplementation(libs.kotestkit)
    // Соглашения ядра Strata — как в strata.multiplatform.
    detektPlugins(project(path = ":strata-detekt"))
}
```
- [ ] 2. Запустить `./gradlew :strata-core:detektTestDesktop :strata-screen:detektTestDesktop --parallel --continue` — падает на двух намеренных нарушениях: `TestAction.kt:17:17 … [SingleActionMarker]` и `FeatureStorageSpecData.kt:20:12 … [FeatureOnlyPassesParts]`
- [ ] 3. Подавить оба с причиной.

`TestAction.kt`:
```kotlin
    // Два маркера намеренно: на этом действии проверяется ошибка при отправке.
    @Suppress("SingleActionMarker")
    data object Ambiguous : TestAction, Wish, Internal
```

`FeatureStorageSpecData.kt` — вторая строка комментария и аннотация перед `fun makeAnonymousFeature()`:
```kotlin
// toString задан вопреки FeatureOnlyPassesParts: сообщение об ошибке содержит фичу, а хеш объекта в нём не сравнить.
@Suppress("FeatureOnlyPassesParts")
```
- [ ] 4. Запустить `./gradlew :strata-core:detektTestDesktop :strata-screen:detektTestDesktop --parallel` — `BUILD SUCCESSFUL`
- [ ] 5. Запустить `./gradlew check --parallel` — `BUILD SUCCESSFUL`
- [ ] 6. Коммит

### Задача 6: README объясняет подключение у потребителя
- Изменить: `README.md:32` — раздел перед «Sample на опубликованных артефактах»

Тест: не применим — текст без логики.

- [ ] 1. Добавить раздел:
````markdown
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
````
- [ ] 2. Коммит

### Приёмка
- [ ] Запустить `./gradlew build --parallel` — `BUILD SUCCESSFUL`
- [ ] Запустить `./gradlew publishToMavenLocal --parallel` — `BUILD SUCCESSFUL`
- [ ] Нарушение ловится: временно добавить в `CounterFeature` тело `{ init { println(message = "проверка") } }` — `./gradlew :sample:counter:detektMainDesktop` падает с `CounterFeature.kt:12:16 Наследник Feature только передаёт части… [FeatureOnlyPassesParts]`
- [ ] Опубликованный jar ловит то же: с тем же телом `./gradlew :sample:counter:detektMainDesktop -Pstrata.useArtifacts` падает с тем же сообщением; затем вернуть `CounterFeature` как было
- [ ] Критерии цели из «Обзора» — по пунктам
- [ ] Документация: `README.md` — раздел «Проверка соглашений у потребителя»

## Открыто
- Нет

## После завершения
- После выпуска по тегу: в GitHub Packages репозитория есть пакет `io.github.nakulov.strata.strata-detekt` с версией тега.
