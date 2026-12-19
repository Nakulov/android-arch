package io.github.nakulov.strata.core.test

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.news.News
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher

/**
 * Запускает фичу в тесте, записывает её News и выполняет сценарий.
 *
 * ### Как работает
 * Фича работает в дочернем scope теста, после сценария он отменяется. `advanceUntilIdle` выполняет и задачи фичи,
 * и задержки её обработчиков. Исключение фичи роняет тест.
 *
 * ### Пример
 * ```
 * runTest {
 *     feature.test(this) { news ->
 *         accept(SearchAction.Query(text = "kotlin"))
 *         advanceUntilIdle()
 *         news shouldBe listOf(SearchNews.Found)
 *     }
 * }
 * ```
 *
 * @param ACTION тип действий фичи
 * @param STATE тип состояния фичи
 * @param EFFECT тип Effect фичи
 * @param NEWS тип News фичи
 * @param scope scope из `runTest`
 * @param scenarioConsumer шаги теста; получатель — сама фича, параметр — News, записанные к моменту чтения
 * @throws IllegalStateException если фича уже запущена; исключение приходит из [Feature.start]
 */
@OptIn(ExperimentalCoroutinesApi::class)
public fun <ACTION : Action, STATE, EFFECT : Any, NEWS : News> Feature<ACTION, STATE, EFFECT, NEWS>.test(
    scope: TestScope,
    scenarioConsumer: Feature<ACTION, STATE, EFFECT, NEWS>.(news: List<NEWS>) -> Unit,
) {
    val recordedNews = mutableListOf<NEWS>()
    val featureJob = Job(parent = scope.coroutineContext.job)
    val featureScope = CoroutineScope(scope.coroutineContext + featureJob)
    try {
        start(featureScope)
        featureScope
            .launch(UnconfinedTestDispatcher(scope.testScheduler)) { news.collect { item -> recordedNews += item } }
        scenarioConsumer(recordedNews)
    } finally {
        featureJob.cancel()
    }
}
