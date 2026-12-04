package {{PACKAGE}}.core.testing.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.update
import {{PACKAGE}}.core.data.repository.ItemRepository
import {{PACKAGE}}.core.model.Item

/** In-memory fake. Prefer fakes over mocks; tests drive it with [emit] and [refreshResult]. */
class FakeItemRepository : ItemRepository {
    private val items = MutableStateFlow<List<Item>?>(null)
    var refreshResult: Result<Unit> = Result.success(Unit)

    fun emit(value: List<Item>) {
        items.value = value
    }

    override fun observeItems(): Flow<List<Item>> = items.filterNotNull()

    override suspend fun addItem(title: String, description: String) {
        items.update { (it ?: emptyList()) + Item(id = title, title = title, description = description) }
    }

    override suspend fun refresh(): Result<Unit> = refreshResult
}
