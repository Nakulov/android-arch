package io.github.nakulov.strata.dagger.app

/**
 * Помечает компонент Dagger всего приложения. Для него `strata-dagger-ksp` создаёт `StrataAppModule` со всеми
 * экранами приложения.
 *
 * ### Как работает
 * `StrataAppModule` появляется в пакете компонента. В него входят экраны с `@ScreenEntry` из самого приложения и
 * из всех модулей, которые оно видит. Новый экран попадает в приложение без правки компонента. В одном пакете
 * такой компонент один.
 *
 * Компонент отдаёт [io.github.nakulov.strata.dagger.stack.StackFactory] каждого стека, который приложение открывает
 * само. Стеки `StrataAppModule` узнаёт из `@ScreenEntry`.
 *
 * ### Пример
 * ```
 * @StrataApp
 * @Component(modules = [StrataAppModule::class])
 * interface AppComponent {
 *
 *     fun getMainStack(): StackFactory<MainStack>
 * }
 * ```
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.BINARY)
public annotation class StrataApp
