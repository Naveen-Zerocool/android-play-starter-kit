package {{PACKAGE}}.core.data.repository

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import {{PACKAGE}}.core.common.AppDispatchers
import {{PACKAGE}}.core.common.Dispatcher
import {{PACKAGE}}.core.common.suspendRunCatching
import {{PACKAGE}}.core.data.model.asEntity
import {{PACKAGE}}.core.database.dao.ItemDao
import {{PACKAGE}}.core.database.model.ItemEntity
import {{PACKAGE}}.core.database.model.asExternalModel
import {{PACKAGE}}.core.model.Item
import {{PACKAGE}}.core.network.ItemApi
import java.util.UUID
import javax.inject.Inject

/** Offline-first: reads always come from Room; the network only writes into Room. */
internal class OfflineFirstItemRepository @Inject constructor(
    private val itemDao: ItemDao,
    private val itemApi: ItemApi,
    @Dispatcher(AppDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) : ItemRepository {

    override fun observeItems(): Flow<List<Item>> =
        itemDao.observeAll().map { entities -> entities.map(ItemEntity::asExternalModel) }

    override suspend fun addItem(title: String, description: String) = withContext(ioDispatcher) {
        itemDao.upsertAll(listOf(ItemEntity(UUID.randomUUID().toString(), title, description)))
    }

    override suspend fun refresh(): Result<Unit> = withContext(ioDispatcher) {
        suspendRunCatching {
            itemDao.upsertAll(itemApi.getItems().map { it.asEntity() })
        }
    }
}
