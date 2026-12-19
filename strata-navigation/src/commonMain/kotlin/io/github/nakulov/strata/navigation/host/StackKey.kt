package io.github.nakulov.strata.navigation.host

import androidx.navigation3.runtime.NavMetadataKey

/**
 * Ключ метаданных, по которому своя `SceneStrategy` узнаёт, в каком стеке лежит запись.
 *
 * ### Когда
 * Стратегия ставит экраны рядом. Делать это можно, только если значения ключа у них равны: «назад» и команда `OnSelf`
 * работают внутри одного стека.
 *
 * ### Как работает
 * Значение только сравнивают, его содержимое может измениться.
 *
 * ### Пример
 * ```
 * val isSameStack = list.metadata[StackKey] == detail.metadata[StackKey]
 * ```
 */
public object StackKey : NavMetadataKey<Any>
