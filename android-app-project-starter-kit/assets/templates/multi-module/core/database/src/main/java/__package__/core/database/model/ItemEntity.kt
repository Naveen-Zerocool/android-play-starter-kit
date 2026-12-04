package {{PACKAGE}}.core.database.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import {{PACKAGE}}.core.model.Item

@Entity(tableName = "items")
data class ItemEntity(@PrimaryKey val id: String, val title: String, val description: String)

fun ItemEntity.asExternalModel() = Item(id = id, title = title, description = description)
