package io.github.nakulov.strata.screen.news

import io.github.nakulov.strata.core.news.News

/**
 * News фичи экрана. Получателей три, у каждого свой тип: [NavigationNews] — Router, [ViewNews] — View,
 * [FeatureNews] — ViewModel. Сам [ScreenNews] не наследуют: фича с News разных получателей объявляет
 * `Feature<…, ScreenNews>`.
 */
public sealed interface ScreenNews : News
