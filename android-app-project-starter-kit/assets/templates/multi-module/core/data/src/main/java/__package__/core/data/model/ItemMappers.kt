package {{PACKAGE}}.core.data.model

import {{PACKAGE}}.core.database.model.ItemEntity
import {{PACKAGE}}.core.network.model.NetworkItem

fun NetworkItem.asEntity() = ItemEntity(id = id, title = title, description = description)
