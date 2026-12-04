package {{PACKAGE}}.core.common

import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test
import kotlin.coroutines.cancellation.CancellationException

class SuspendRunCatchingTest {
    @Test
    fun `wraps success`() = runTest {
        assertThat(suspendRunCatching { 42 }.getOrNull()).isEqualTo(42)
    }

    @Test
    fun `wraps failure`() = runTest {
        val result = suspendRunCatching { error("boom") }
        assertThat(result.exceptionOrNull()).isInstanceOf(IllegalStateException::class.java)
    }

    @Test(expected = CancellationException::class)
    fun `rethrows cancellation`() = runTest {
        suspendRunCatching { throw CancellationException("cancelled") }
    }
}
