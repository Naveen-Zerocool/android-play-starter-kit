package {{PACKAGE}}.core.network.model

import kotlinx.serialization.Serializable

/** Network DTO. Never expose DTOs outside the data layer; core:data maps them. */
@Serializable
data class NetworkItem(val id: String, val title: String, val description: String = "")
