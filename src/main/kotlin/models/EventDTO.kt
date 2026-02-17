package models

import kotlinx.serialization.Serializable

@Serializable
data class EventDTO(
    val id: Int? = null,
    val title: String,
    val description: String,
    val ownerId: Int? = null
)