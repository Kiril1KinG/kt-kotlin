package services

import models.EventDTO
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import repositories.EventRepository
import repositories.UserRepository

class EventService(
    private val repo: EventRepository,
    private val userRepo: UserRepository
) {
    suspend fun createEvent(title: String, desc: String, ownerId: Int): EventDTO? = newSuspendedTransaction {
        val owner = userRepo.findById(ownerId) ?: return@newSuspendedTransaction null

        val event = repo.createEvent(title, desc, owner)

        EventDTO(
            id = event.id.value,
            title = event.title,
            description = event.description,
            ownerId = event.owner.id.value
        )
    }

    suspend fun getAllEvents(): List<EventDTO> = newSuspendedTransaction {
        repo.getAllEvents().map {
            EventDTO(
                id = it.id.value,
                title = it.title,
                description = it.description,
                ownerId = it.owner.id.value
            )
        }
    }

    suspend fun deleteEvent(id: Int, userId: Int): Boolean = newSuspendedTransaction {
        repo.deleteEvent(id, userId)
    }
}