package io.github.nakulov.strata.navigation.host

import androidx.navigation3.runtime.NavMetadataKey

/**
 * Ключ метаданных записи: `entry.metadata[StackKey]` — стек, в котором лежит запись. Значение непрозрачное: его
 * только сравнивают. Своя `SceneStrategy` показывает записи рядом, только когда их значения равны: `OnSelf` и
 * «назад» работают внутри одного стека, запись другого стека рядом ими не управляется.
 */
public object StackKey : NavMetadataKey<Any>
