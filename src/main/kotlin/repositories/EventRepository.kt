package repositories

import models.EventEntity
import models.UserEntity
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction

class EventRepository {
    suspend fun createEvent(title: String, desc: String, owner: UserEntity): EventEntity = newSuspendedTransaction {
        EventEntity.new {
            this.title = title
            this.description = desc
            this.owner = owner
        }
    }

    suspend fun getAllEvents(): List<EventEntity> = newSuspendedTransaction {
        EventEntity.all().toList()
    }

    suspend fun deleteEvent(id: Int, userId: Int): Boolean = newSuspendedTransaction {
        val event = EventEntity.findById(id) ?: return@newSuspendedTransaction false
        if (event.owner.id.value != userId) return@newSuspendedTransaction false
        event.delete()
        true
    }
}