package {{PACKAGE}}.feature.home

import {{PACKAGE}}.core.model.Item

/** Everything the Home screen needs to render. Immutable; produced only by [HomeViewModel]. */
data class HomeUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val items: List<Item> = emptyList(),
    val showError: Boolean = false,
)
