# strata-core

Ядро MVI Strata на чистом Kotlin: зависит только от kotlinx-coroutines и kotlinx-serialization-core, не знает
Android, Compose и DI.

## Части фичи

| Часть | Что делает |
|-------|------------|
| `Action` | Тип действий фичи — `sealed interface`; каждое действие — `Wish` (снаружи) или `Internal` (из Processor) |
| `Actor` | По действию запускает обработчик и отдаёт поток Effect |
| `Reducer` | `(State, Effect) -> State`, чистый |
| `PreProcessor` / `PostProcessor` | Реакции на Effect до и после Reducer: `out(news)` наружу, `next(internal)` обратно в Actor |
| `News` | Маркер сообщений фичи за её границу; тип News фичи — его наследник, другой тип не компилируется |
| `Saver` | Что сохранить на случай убийства процесса, необязательный |

```kotlin
sealed interface SearchAction : Action {

    data class Query(
        val text: String,
    ) : SearchAction, Wish

    data object Retry : SearchAction, Internal
}

sealed interface SearchNews : News {

    data object Found : SearchNews
}

class SearchActor(
    private val repository: SearchRepository,
) : Actor<SearchAction, SearchState, SearchEffect>() {

    init {
        on<SearchAction.Query>(Strategy.Latest, errorFunction = { error -> SearchEffect.Failed(error) }) { query, _ ->
            repository.search(query.text)
                .map { results -> SearchEffect.Found(results) }
        }
        handle(RetryHandler(repository))
    }
}

class SearchFeature(
    actor: SearchActor,
) : Feature<SearchAction, SearchState, SearchEffect, SearchNews>(
    initialState = SearchState(),
    actor = actor,
    reducer = SearchReducer,
    postProcessor = createReactions {
        on<SearchEffect.Found> { _, _ -> out(SearchNews.Found) }
    },
    saver = SearchSaver,
)
```

Действию не нужны запросы и таймеры, а Effect — само действие, — обработчик готовый:
`handle<FilterAction.Select>(PassThroughHandler())`.

## Реакции

Процессор называет только те Effect, на которые реагирует; остальные пропускаются. Короткий процессор пишется в
конструкторе фичи через `createReactions { }`. Процессор со своим файлом, зависимостями или приватными методами —
наследник `ReactionProcessor`:

```kotlin
object SearchPostProcessor : ReactionProcessor<SearchState, SearchEffect, SearchAction, SearchNews>() {

    init {
        on<SearchEffect.Found> { found, _ ->
            if (found.hasResults) {
                out(SearchNews.Found)
            }
        }
    }
}
```

`on` ловит класс Effect вместе с наследниками; подошли несколько — выполняются все, по порядку. Оба вида подходят и
для `preProcessor`, и для `postProcessor`. Какой брать:

- `preProcessor` — реакции нужно прежнее состояние или новое ей не важно;
- `postProcessor` — реакции нужно новое состояние или она следует за его изменением.

Нужный параметр проверьте сами, компилятор их не различает.

## Соглашение: наследник только передаёт части

Все члены `Feature` — `final`: наследник передаёт части в конструктор и больше ничего не пишет — ни полей, ни
методов, ни `init`. Свой тип нужен для DI, конструктора ViewModel и debug-сообщений; цикл доставки и его гарантии
наследник не меняет.

## Доставка

- `feature.accept(wish)` — с любого потока; принимает только `Wish`: `Internal` не компилируется.
- Действия идут по порядку и без потерь; до `start` ждут в очереди.
- Каждый Effect проходит PreProcessor → Reducer → PostProcessor в одной корутине; `next` встаёт в конец очереди.
- Стратегия на обработчик: `Latest` отменяет выполняемое, `Sequential` — по очереди, `Merge` — параллельно.
- `news` — для одного получателя; News до подписки ждут. Типы получателей ядро не знает: для экрана это `ScreenNews`
  из `strata-screen`.

## Жизнь фичи

Фича не создаёт свой scope: владелец вызывает `start(scope)` — экран `viewModelScope`, тест `backgroundScope`.
Отмена scope завершает фичу, `accept` после неё игнорируется с предупреждением в лог (ссылка на фичу живёт дольше
владельца). Повторный `start` — `IllegalStateException`.

## Поток для I/O

Цикл фичи и сбор обработчиков идут на диспетчере scope владельца, ядро поток не переключает. Поток для I/O выбирает
код пользователя — в обработчике:

```kotlin
on<SearchAction.Query>(Strategy.Latest, errorFunction = { error -> SearchEffect.Failed(error) }) { query, _ ->
    repository.search(query.text)
        .map { results -> SearchEffect.Found(results) }
        .flowOn(Dispatchers.IO)
}
```

или в слое данных — `withContext(Dispatchers.IO)` внутри `SearchRepository`.

## Ошибки

- Ошибку обработчика решает фича: `errorFunction` лямбды или `onError` класса `Handler` возвращают Effect — он идёт
  в очередь фичи после уже отправленных.
- `null` — ошибка неосознанная: исключение пробрасывается, приложение падает. Классификацию ошибок библиотека не
  делает.
- Отмена корутины в `onError` не попадает; таймаут `withTimeout` внутри обработчика — ошибка, попадает.
- Reducer и Processor не перехватываются: исключение там — баг чистого кода.
- Общий сценарий «что-то пошло не так» — обычная News: PostProcessor вызывает `out(ShowError(error))`.

## Сохранение

```kotlin
@Serializable
data class SearchSaved(
    @SerialName("query")
    val query: String,
)

object SearchSaver : Saver<SearchState, SearchSaved>(serializer<SearchSaved>()) {

    override fun save(state: SearchState): SearchSaved {
        return SearchSaved(query = state.query)
    }

    override fun restore(initial: SearchState, saved: SearchSaved): SearchState {
        return initial.copy(query = saved.query)
    }
}
```

Владелец сохраняет `feature.saveState(encoder)` и восстанавливает `feature.restoreState(decoder)` до `start`; ядро
знает сериализатор, хранилище — владелец.

## Лог

`start` приложение не вызывает: фичу запускают модули библиотеки. Предупреждения ядра идут так:

- фича на экране — в лог экрана: `StrataViewModel` из `strata-screen` запускает фичу с ним;
- без экрана (например, в тесте `strata-core-test`) — в лог платформы: `Log.w` с тегом `Strata` на Android,
  `System.err` на десктопе.

Перенаправить предупреждения ядра в свой лог — подменить лог экрана `LocalStrataScreenLogger`; как — в разделе «Лог»
`strata-screen/README.md`.

## Тесты

Reducer и Processor — чистые функции, обработчик — `(action, state) -> Flow<Effect>`. Утилиты — артефакт
`strata-core-test`:

- `feature.test(this)` внутри `runTest` запускает фичу и записывает News:

  ```kotlin
  runTest {
      feature.test(this) { news ->
          accept(SearchAction.Query(text = "kotlin"))
          advanceUntilIdle()
          news shouldBe listOf(SearchNews.Found)
      }
  }
  ```

- `FakeFeatureHandle<ACTION, STATE>(initial)` — шаг, которому владелец отдал общую фичу: `wishes` — принятые Wish,
  `setState` — состояние.
