package {{PACKAGE}}.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * Bump [version] and add a Migration for every schema change. Schemas are exported to app/schemas/.
 */
@Database(entities = [ItemEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun itemDao(): ItemDao
}
