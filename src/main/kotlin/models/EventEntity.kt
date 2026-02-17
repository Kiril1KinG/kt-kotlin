package models

import org.jetbrains.exposed.dao.IntEntity
import org.jetbrains.exposed.dao.IntEntityClass
import org.jetbrains.exposed.dao.id.EntityID
import org.jetbrains.exposed.dao.id.IntIdTable

object Events : IntIdTable() {
    val title = varchar("title", 255)
    val description = text("description")
    val owner = reference("owner", Users)
}

class EventEntity(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<EventEntity>(Events)
    var title by Events.title
    var description by Events.description
    var owner by UserEntity referencedOn Events.owner
}