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
 * Запускает фичу в дочернем scope теста, записывает её News и выполняет сценарий: фича — получатель сценария
 * (`accept`, `state`), [TestScope] — снаружи (`advanceUntilIdle`), записанные News — параметр. Задачи фичи не
 * фоновые: `advanceUntilIdle` выполняет их вместе с задержками обработчиков. После сценария scope фичи отменяется.
 *
 * ```
 * runTest {
 *     feature.test(this) { news ->
 *         accept(SearchAction.Query(text = "kotlin"))
 *         advanceUntilIdle()
 *         news shouldBe listOf(SearchNews.Found)
 *     }
 * }
 * ```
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
