package io.github.nakulov.strata.screen.news

/**
 * Маркер News фичи для View: одноразовое событие — снекбар, тост — показывается один раз, когда экран виден.
 * Событие, которое должно пережить убийство процесса или устареть, — поле состояния, а не News.
 */
public interface ViewNews : ScreenNews
