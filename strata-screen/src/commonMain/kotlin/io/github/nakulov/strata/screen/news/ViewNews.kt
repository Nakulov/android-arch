package io.github.nakulov.strata.screen.news

/**
 * Маркер News для View: разовое событие, например снекбар. Её получает `StrataView.onEvent`, когда экран виден.
 *
 * ### Когда
 * Событие показывают один раз, и его не страшно потерять при убийстве процесса. Если страшно или оно может устареть,
 * его хранят в состоянии.
 */
public interface ViewNews : ScreenNews
