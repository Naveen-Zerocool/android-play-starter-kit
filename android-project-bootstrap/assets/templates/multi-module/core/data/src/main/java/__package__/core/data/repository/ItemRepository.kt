package {{PACKAGE}}.core.data.repository

import kotlinx.coroutines.flow.Flow
import {{PACKAGE}}.core.model.Item

/** Single source of truth for items. Features depend on this interface only. */
interface ItemRepository {
    fun observeItems(): Flow<List<Item>>

    suspend fun addItem(title: String, description: String = "")

    /** Fetches items from the network and stores them locally. */
    suspend fun refresh(): Result<Unit>
}
