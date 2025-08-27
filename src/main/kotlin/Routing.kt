package com.example

import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import java.time.Instant

fun Application.configureRouting() {
    routing {
        post("/") {
            call.respondText("Hello World! [${Runtime.getRuntime().availableProcessors()}]")
        }
        post("/long-endpoint") {
            runBlocking(Dispatchers.IO) {
                while (true) {
                    println("Running long endpoint ${Instant.now()}")
                    delay(1000)
                }
            }
        }
    }
}
