package plugins

import io.ktor.server.application.*
import models.Events
import models.Users
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction

fun Application.configureDatabase() {
    val dbUrl = environment.config.property("ktor.db.url").getString()
    val dbDriver = environment.config.property("ktor.db.driver").getString()

    Database.connect(dbUrl, driver = dbDriver)

    transaction {
        SchemaUtils.create(Users, Events)
    }
}