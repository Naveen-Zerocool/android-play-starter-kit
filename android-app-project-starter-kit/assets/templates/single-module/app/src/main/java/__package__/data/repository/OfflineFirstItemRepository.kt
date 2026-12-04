package {{PACKAGE}}.data.repository

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import {{PACKAGE}}.data.local.ItemDao
import {{PACKAGE}}.data.local.ItemEntity
import {{PACKAGE}}.data.local.asExternalModel
import {{PACKAGE}}.data.remote.ItemApi
import {{PACKAGE}}.data.remote.asEntity
import {{PACKAGE}}.domain.model.Item
import {{PACKAGE}}.util.AppDispatchers
import {{PACKAGE}}.util.Dispatcher
import {{PACKAGE}}.util.suspendRunCatching
import java.util.UUID
import javax.inject.Inject

/** Offline-first: reads always come from Room; the network only writes into Room. */
class OfflineFirstItemRepository @Inject constructor(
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
