package plugins

import io.ktor.server.application.createApplicationPlugin
import io.ktor.server.response.ApplicationSendPipeline

val TimerHeaderPlugin = createApplicationPlugin("TimerHeaderPlugin") {
    onCall { call ->
        val start = System.currentTimeMillis()
        call.response.headers.append("X-Start-Time", start.toString())
        call.response.pipeline.intercept(ApplicationSendPipeline.After) {
            val duration = System.currentTimeMillis() - start
            call.response.headers.append("X-Request-Duration", "$duration ms")
        }
    }
}