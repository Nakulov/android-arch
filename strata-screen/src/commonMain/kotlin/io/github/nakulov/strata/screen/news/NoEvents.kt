package io.github.nakulov.strata.screen.news

/**
 * События View экрана, у которого их нет: `eventClass = NoEvents::class`, View получает пустой поток. Событие View
 * другого типа от фичи — та же ошибка, что у экрана с событиями. Значений нет — фича не может отправить `NoEvents`
 * как событие.
 */
public sealed interface NoEvents : ViewNews
