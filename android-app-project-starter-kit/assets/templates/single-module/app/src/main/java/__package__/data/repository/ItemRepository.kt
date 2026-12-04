package {{PACKAGE}}.data.repository

import kotlinx.coroutines.flow.Flow
import {{PACKAGE}}.domain.model.Item

/** Single source of truth for items. The UI depends on this interface only. */
interface ItemRepository {
    fun observeItems(): Flow<List<Item>>

    suspend fun addItem(title: String, description: String = "")

    /** Fetches items from the network and stores them locally. */
    suspend fun refresh(): Result<Unit>
}
