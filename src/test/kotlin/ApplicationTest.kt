import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ApplicationTest {

    private suspend fun getAuthToken(client: HttpClient): String {
        client.post("/auth/register") {
            header(HttpHeaders.ContentType, ContentType.Application.Json)
            setBody("""{"username":"testuser","password":"testpassword"}""")
        }

        val loginResp = client.post("/auth/login") {
            header(HttpHeaders.ContentType, ContentType.Application.Json)
            setBody("""{"username":"testuser","password":"testpassword"}""")
        }

        val body = loginResp.bodyAsText()
        return Json.parseToJsonElement(body).jsonObject["token"]!!.jsonPrimitive.content
    }

    @Test
    fun testRegisterAndLogin() = testApplication {
        application { module() }

        val response = client.post("/auth/register") {
            setBody("""{"username":"test","password":"test"}""")
            header(HttpHeaders.ContentType, ContentType.Application.Json)
        }
        assertTrue(response.status.value in listOf(200, 409))

        val loginResp = client.post("/auth/login") {
            setBody("""{"username":"test","password":"test"}""")
            header(HttpHeaders.ContentType, ContentType.Application.Json)
        }
        assertEquals(HttpStatusCode.OK, loginResp.status)
        assertTrue(loginResp.bodyAsText().contains("token"))
    }

    @Test
    fun testCreateEventUnauthorized() = testApplication {
        application { module() }
        val resp = client.post("/events") {
            setBody("""{"title":"t","description":"d"}""")
            header(HttpHeaders.ContentType, ContentType.Application.Json)
        }
        assertEquals(HttpStatusCode.Unauthorized, resp.status)
    }

    @Test
    fun testGetAllEvents() = testApplication {
        application { module() }

        val response = client.get("/events")
        assertEquals(HttpStatusCode.OK, response.status)
        assertTrue(response.bodyAsText().startsWith("["))
    }

    @Test
    fun testFullEventCycle() = testApplication {
        application { module() }

        // Передаем автоматически созданный клиент в функцию
        val token = getAuthToken(client)

        val createResponse = client.post("/events") {
            header(HttpHeaders.Authorization, "Bearer $token")
            header(HttpHeaders.ContentType, ContentType.Application.Json)
            setBody("""{"title":"Test Event","description":"Testing Description"}""")
        }
        assertEquals(HttpStatusCode.OK, createResponse.status)

        val responseBody = createResponse.bodyAsText()
        assertTrue(responseBody.contains("Test Event"))

        val eventId = Json.parseToJsonElement(responseBody).jsonObject["id"]?.toString()

        if (eventId != null) {
            val deleteResponse = client.delete("/events/$eventId") {
                header(HttpHeaders.Authorization, "Bearer $token")
            }
            assertEquals(HttpStatusCode.OK, deleteResponse.status)
        }
    }

    @Test
    fun testDeleteNonExistentEvent() = testApplication {
        application { module() }
        val token = getAuthToken(client)

        val response = client.delete("/events/999999") {
            header(HttpHeaders.Authorization, "Bearer $token")
        }

        assertEquals(HttpStatusCode.Forbidden, response.status)
    }
}