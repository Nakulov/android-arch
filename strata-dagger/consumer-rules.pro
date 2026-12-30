# Ошибка об экране из чужого стека ищет маршрут по полному имени и называет стеки (MissingRoute). Без правил R8
# переименует их, и в релизе ошибка назовёт не ту причину.
-keepnames class * implements io.github.nakulov.strata.navigation.Route
-keepnames class * implements io.github.nakulov.strata.dagger.stack.Stack

# Внешние классы вложенного маршрута, до двух уровней. Без них R8 стирает связь с внешним классом, и полное имя маршрута
# пишется через `$`, а не через точку: ошибка его не найдёт. -keepnames мало: внешний класс никто не использует, и R8
# его удаляет. Маршрута в релизе нет — правило не действует.
-if class **$* implements io.github.nakulov.strata.navigation.Route
-keep class <1>
-if class **$*$* implements io.github.nakulov.strata.navigation.Route
-keep class <1>$<2>
