package {{PACKAGE}}.core.common

import kotlin.coroutines.cancellation.CancellationException

/**
 * Like [runCatching] but rethrows [CancellationException] so coroutine cancellation is never swallowed.
 */
@Suppress("TooGenericExceptionCaught")
suspend inline fun <T> suspendRunCatching(crossinline block: suspend () -> T): Result<T> = try {
    Result.success(block())
} catch (cancellation: CancellationException) {
    throw cancellation
} catch (exception: Exception) {
    Result.failure(exception)
}
