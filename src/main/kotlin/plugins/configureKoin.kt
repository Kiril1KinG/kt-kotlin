package plugins

import io.ktor.server.application.Application
import io.ktor.server.application.install
import org.koin.dsl.module
import org.koin.ktor.plugin.Koin
import repositories.EventRepository
import repositories.UserRepository
import services.EventService
import services.UserService

fun Application.configureKoin() {
    install(Koin) {
        modules(
            module {
                single { UserRepository() }
                single { EventRepository() }
                single { UserService(get()) }
                single { EventService(get(), get()) }
            }
        )
    }
}