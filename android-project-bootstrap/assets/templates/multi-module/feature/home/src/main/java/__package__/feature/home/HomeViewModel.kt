package {{PACKAGE}}.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import {{PACKAGE}}.core.data.repository.ItemRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(private val repository: ItemRepository) : ViewModel() {

    private val isRefreshing = MutableStateFlow(false)
    private val showError = MutableStateFlow(false)

    val uiState: StateFlow<HomeUiState> = combine(
        repository.observeItems(),
        isRefreshing,
        showError,
    ) { items, refreshing, error ->
        HomeUiState(isLoading = false, isRefreshing = refreshing, items = items, showError = error)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(),
    )

    fun onAddItem(title: String) {
        viewModelScope.launch { repository.addItem(title) }
    }

    fun onRefresh() {
        viewModelScope.launch {
            isRefreshing.value = true
            showError.value = repository.refresh().isFailure
            isRefreshing.value = false
        }
    }

    fun onErrorDismiss() {
        showError.value = false
    }
}
