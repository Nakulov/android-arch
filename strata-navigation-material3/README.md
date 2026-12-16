# strata-navigation-material3

Экран Strata в bottom sheet Material3. Отдельный артефакт: `strata-navigation` дизайн-систему не тянет.

## Подключение

Экран говорит, что показывается в sheet:

```kotlin
screen<AppRoute.Filter, FilterResult>(presentation = BottomSheetPresentation()) { _ -> FilterScreen() }
```

Приложение передаёт стратегию хосту — внутри своей `MaterialTheme`:

```kotlin
StrataNavHost(holder, sceneStrategies = listOf(rememberBottomSheetStrategy()))
```

Без стратегии экран займёт всё окно. Так же показывается sheet — единственная запись стека: под ним нет экрана.
MVI экрана о sheet не знает: тот же экран без `BottomSheetPresentation` — обычный.

## Закрытие

| Кто закрывает                         | Что происходит                                                   |
|---------------------------------------|------------------------------------------------------------------|
| пользователь: «назад», касание, свайп | sheet уезжает, запись снята без результата                       |
| экран: `Pop(result = …)`              | результат у экрана под sheet сразу, sheet уезжает с анимацией    |

Экран под sheet виден и забирает результат по сигналу `hasPendingResult`, как под диалогом.

Способ закрытия запрещает экран: `isDismissibleOnBack`, `isDismissibleOnClickOutside`, `isDismissibleOnSwipe`. Без
свайпа нет и полоски: её касание тоже закрывает sheet. Запрещены все три — закрывает только сам экран: дай
пользователю кнопку, иначе он заперт.

Закрытие снимает только запись sheet: пока он уезжал, запись сняли — ничего не происходит; открыли другой экран
поверх — sheet остаётся под ним. Sheet открывает другой sheet — «назад» закрывает верхний, нижний на месте.

## Высота

По умолчанию sheet открывается целиком, и одно «назад» его закрывает. `hasPartialHeight = true` — высокий sheet
открывается до половины окна и разворачивается свайпом; «назад» на развёрнутом сначала сворачивает его до половины,
следующее — закрывает. Вместе с `isDismissibleOnSwipe = false` — ошибка: развернуть sheet нечем.

## Оформление

Одно на все sheet приложения — параметры стратегии, по умолчанию из `MaterialTheme`:

```kotlin
rememberBottomSheetStrategy(
    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    containerColor = MaterialTheme.colorScheme.surface,
    maxWidth = 480.dp,
    dragHandleAction = null,
)
```

Смена темы видна и в открытом sheet. Отступы и содержимое — дело экрана.
