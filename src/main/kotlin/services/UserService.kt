package services

import models.UserDTO
import org.mindrot.jbcrypt.BCrypt
import repositories.UserRepository

class UserService(private val repo: UserRepository) {
    suspend fun register(username: String, password: String): UserDTO? {
        if (repo.findByUsername(username) != null) return null
        val hash = BCrypt.hashpw(password, BCrypt.gensalt())
        val user = repo.createUser(username, hash)
        return UserDTO(id = user.id.value, username = user.username)
    }

    suspend fun login(username: String, password: String): UserDTO? {
        val user = repo.findByUsername(username) ?: return null
        if (!BCrypt.checkpw(password, user.passwordHash)) return null
        return UserDTO(id = user.id.value, username = user.username)
    }
}