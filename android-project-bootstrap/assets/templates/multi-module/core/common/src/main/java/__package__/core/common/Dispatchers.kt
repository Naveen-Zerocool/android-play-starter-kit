package {{PACKAGE}}.core.common

import javax.inject.Qualifier

/** Inject dispatchers instead of hardcoding them, so tests can replace them. */
@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class Dispatcher(val dispatcher: AppDispatchers)

enum class AppDispatchers {
    Default,
    IO,
}
