package io.github.nakulov.strata.sample.list.detail

import androidx.compose.ui.geometry.Size

const val SECOND_TAB_TEXT = "Вкладка: Второй список"
const val SECOND_LIST_TEXT = "Второй список"
const val EMPTY_TEXT = "Выберите элемент"
const val OPEN_FIRST_TEXT = "Открыть элемент 1"
const val OPEN_SECOND_TEXT = "Открыть элемент 2"
const val FIRST_ITEM_TEXT = "Элемент 1"
const val SECOND_ITEM_TEXT = "Элемент 2"
const val INCREMENT_TEXT = "Плюс один"
const val COUNT_ONE_TEXT = "Счёт: 1"
const val OPEN_SETTINGS_TEXT = "Настройки элемента"
const val SETTINGS_TEXT = "Настройки поверх элемента"
const val CLOSE_SETTINGS_TEXT = "Назад к элементу"
const val OPEN_FILTER_TEXT = "Выбрать фильтр"
const val EVEN_FILTER_TEXT = "Чётные"
const val ALL_FILTER_SELECTED_TEXT = "Фильтр: Все"
const val EVEN_FILTER_SELECTED_TEXT = "Фильтр: Чётные"

fun makeWideWindow(): Size {
    return Size(width = 1000f, height = 700f)
}

fun makeNarrowWindow(): Size {
    return Size(width = 400f, height = 700f)
}
