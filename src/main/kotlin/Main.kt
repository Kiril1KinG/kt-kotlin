import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.netty.EngineMain
import io.ktor.server.routing.routing
import org.koin.ktor.ext.inject
import plugins.JwtConfig
import plugins.TimerHeaderPlugin
import plugins.configureDatabase
import plugins.configureKoin
import plugins.configureLogging
import plugins.configureSecurity
import plugins.configureSerialization
import routing.authRoutes
import routing.eventRoutes

fun main(args: Array<String>) = EngineMain.main(args)

fun Application.module() {
    configureKoin()
    configureLogging()
    configureSerialization()
    configureDatabase()

    val jwtConfig = JwtConfig(
        secret = environment.config.property("ktor.jwt.secret").getString(),
        issuer = environment.config.property("ktor.jwt.issuer").getString(),
        audience = environment.config.property("ktor.jwt.audience").getString(),
        realm = environment.config.property("ktor.jwt.realm").getString()
    )

    configureSecurity(jwtConfig)
    install(TimerHeaderPlugin)

    val userService by inject<services.UserService>()
    val eventService by inject<services.EventService>()

    routing {
        authRoutes(userService, jwtConfig)
        eventRoutes(eventService)
    }
}