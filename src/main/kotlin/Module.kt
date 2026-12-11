package com.example

import com.example.DI.configureDependencyInjection
import com.example.exception.registerStatusPages
import com.example.managers.deleteUploadManager
import io.ktor.server.application.Application

fun Application.module() {
    configureSerialization()
    configureDependencyInjection()
    configureExposed()
    registerStatusPages()
    configureRouting()
    deleteUploadManager()
}