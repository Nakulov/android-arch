# Ошибка об экране из чужого стека ищет маршрут по полному имени и называет стеки (MissingRoute). Без правил R8
# переименует их, и в релизе ошибка назовёт не ту причину.
-keepnames class * implements io.github.nakulov.strata.navigation.Route
-keepnames class * implements io.github.nakulov.strata.dagger.stack.Stack
