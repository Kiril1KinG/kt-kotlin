package routing

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.call
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import models.UserDTO
import plugins.JwtConfig
import services.UserService

fun Route.authRoutes(userService: UserService, jwtConfig: JwtConfig) {
    route("/auth") {
        post("/register") {
            val req = call.receive<UserDTO>()
            val user = userService.register(req.username, req.password ?: "")
            if (user == null) {
                call.respond(HttpStatusCode.Conflict, "User exists")
            } else {
                call.respond(user)
            }
        }
        post("/login") {
            val req = call.receive<UserDTO>()
            val user = userService.login(req.username, req.password ?: "")
            if (user == null) {
                call.respond(HttpStatusCode.Unauthorized, "Invalid credentials")
            } else {
                val token = jwtConfig.makeToken(user.id!!)
                call.respond(mapOf("token" to token))
            }
        }
    }
}