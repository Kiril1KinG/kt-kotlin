package routing

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.call
import io.ktor.server.auth.UserIdPrincipal
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.principal
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import models.EventDTO
import services.EventService

fun Route.eventRoutes(eventService: EventService) {
    route("/events") {
        get {
            call.respond(eventService.getAllEvents())
        }
        authenticate {
            post {
                val userId = call.principal<UserIdPrincipal>()!!.name.toInt()
                val req = call.receive<EventDTO>()
                val event = eventService.createEvent(req.title, req.description, userId)
                if (event == null) call.respond(HttpStatusCode.BadRequest, "User not found")
                else call.respond(event)
            }
            delete("{id}") {
                val userId = call.principal<UserIdPrincipal>()!!.name.toInt()
                val id = call.parameters["id"]?.toIntOrNull() ?: return@delete call.respond(HttpStatusCode.BadRequest)
                val success = eventService.deleteEvent(id, userId)
                if (success) call.respond(HttpStatusCode.OK)
                else call.respond(HttpStatusCode.Forbidden, "Not owner or not found")
            }
        }
    }
}