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

## Sample на опубликованных артефактах

Sample по умолчанию зависит от исходников модулей. Проверка того, что видит потребитель:

```
./gradlew publishToMavenLocal
./gradlew :sample:app-desktop:run -Pstrata.useArtifacts
```

С флагом `strata.useArtifacts` модули `strata-*` берутся из `~/.m2`: видны ошибки публикации — `implementation`
вместо `api`, неполный POM, пропавший вариант десктопа.
