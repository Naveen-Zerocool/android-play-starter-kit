package {{PACKAGE}}.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import {{PACKAGE}}.core.database.dao.ItemDao
import {{PACKAGE}}.core.database.model.ItemEntity

/**
 * Bump [version] and add a Migration for every schema change. Schemas are exported to core/database/schemas/.
 */
@Database(entities = [ItemEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun itemDao(): ItemDao
}
