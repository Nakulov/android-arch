package io.github.nakulov.strata.sample.dagger.payment.title

private const val SESSION_PREFIX = "Сеанс "

// Одна подпись на оба экрана кассы: по номеру видно, что сеанс у них общий.
internal fun createSessionTitle(sessionId: Long): String {
    return SESSION_PREFIX + sessionId
}
