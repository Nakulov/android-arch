package io.github.nakulov.strata.navigation.host

import androidx.navigation3.scene.DialogSceneStrategy

const val FIRST_NAME = "Первый"
const val SECOND_NAME = "Второй"
const val ITEM_NAME = "Элемент"
const val DIALOG_NAME = "Диалог"
const val FIRST_ITEM_ID = "item-1"
const val SECOND_ITEM_ID = "item-2"
const val FIRST_DIALOG_ID = "dialog-1"
const val SECOND_DIALOG_ID = "dialog-2"
const val ANIMATION_STARTED = "анимация выхода идёт"
const val TRANSITION_SETTLED = "переход завершён"
const val FIRST_INITIAL = "Первый:0"
const val FIRST_COUNTED = "Первый:1"
const val DIALOG_INITIAL = "Диалог:0"

fun makeFirstKey(): ContractKey {
    return ContractKey(id = "first", name = FIRST_NAME)
}

fun makeSecondKey(): ContractKey {
    return ContractKey(id = "second", name = SECOND_NAME)
}

fun makeItemKey(id: String): ContractKey {
    return ContractKey(id = id, name = ITEM_NAME)
}

fun makeDialogKey(id: String): ContractKey {
    return ContractKey(
        id = id,
        name = DIALOG_NAME,
        metadata = DialogSceneStrategy.dialog(),
    )
}
