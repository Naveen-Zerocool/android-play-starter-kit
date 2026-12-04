package {{PACKAGE}}.data.remote

import {{PACKAGE}}.data.local.ItemEntity
import kotlinx.serialization.Serializable

/** Network DTO. Never expose DTOs outside the data layer. */
@Serializable
data class NetworkItem(val id: String, val title: String, val description: String = "")

fun NetworkItem.asEntity() = ItemEntity(id = id, title = title, description = description)
