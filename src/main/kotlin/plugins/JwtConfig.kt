package plugins

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.UserIdPrincipal
import io.ktor.server.auth.jwt.jwt

data class JwtConfig(val secret: String, val issuer: String, val audience: String, val realm: String) {
    fun makeToken(userId: Int): String =
        JWT.create()
            .withAudience(audience)
            .withIssuer(issuer)
            .withClaim("userId", userId)
            .sign(Algorithm.HMAC256(secret))
}

fun Application.configureSecurity(jwtConfig: JwtConfig) {
    install(Authentication) {
        jwt {
            realm = jwtConfig.realm
            verifier(
                JWT.require(Algorithm.HMAC256(jwtConfig.secret))
                    .withAudience(jwtConfig.audience)
                    .withIssuer(jwtConfig.issuer)
                    .build()
            )
            validate { cred ->
                val userId = cred.payload.getClaim("userId").asInt()
                if (userId != null) UserIdPrincipal(userId.toString()) else null
            }
        }
    }
}