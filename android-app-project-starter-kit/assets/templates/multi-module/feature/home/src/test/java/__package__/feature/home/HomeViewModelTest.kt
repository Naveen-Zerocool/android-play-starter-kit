package {{PACKAGE}}.feature.home

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import {{PACKAGE}}.core.testing.repository.FakeItemRepository
import {{PACKAGE}}.core.model.Item
import {{PACKAGE}}.core.testing.MainDispatcherRule

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeItemRepository()
    private lateinit var viewModel: HomeViewModel

    // Create the ViewModel after MainDispatcherRule has installed the test Main dispatcher.
    @Before
    fun setUp() {
        viewModel = HomeViewModel(repository)
    }

    @Test
    fun `initial state is loading`() {
        assertThat(viewModel.uiState.value.isLoading).isTrue()
    }

    @Test
    fun `emits items from repository`() = runTest {
        viewModel.uiState.test {
            assertThat(awaitItem().isLoading).isTrue()
            repository.emit(listOf(Item("1", "First", "")))
            val state = awaitItem()
            assertThat(state.isLoading).isFalse()
            assertThat(state.items.map { it.title }).containsExactly("First")
        }
    }

    @Test
    fun `failed refresh shows error until shown`() = runTest {
        // Alternative to Turbine: keep the StateFlow hot and assert on .value
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }
        repository.emit(emptyList())
        repository.refreshResult = Result.failure(IllegalStateException("offline"))

        viewModel.onRefresh()
        assertThat(viewModel.uiState.value.showError).isTrue()

        viewModel.onErrorDismiss()
        assertThat(viewModel.uiState.value.showError).isFalse()
    }
}
