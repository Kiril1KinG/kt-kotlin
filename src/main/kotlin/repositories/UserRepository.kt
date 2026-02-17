package repositories

import models.UserEntity
import models.Users
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction

class UserRepository {
    suspend fun createUser(username: String, passwordHash: String): UserEntity = newSuspendedTransaction {
        UserEntity.new {
            this.username = username
            this.passwordHash = passwordHash
        }
    }

    suspend fun findByUsername(username: String): UserEntity? = newSuspendedTransaction {
        UserEntity.find { Users.username eq username }.singleOrNull()
    }

    suspend fun findById(id: Int): UserEntity? = newSuspendedTransaction {
        UserEntity.findById(id)
    }
}