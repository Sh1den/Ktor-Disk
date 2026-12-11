package com.example.exception

import io.ktor.server.application.ApplicationCall
import io.ktor.server.plugins.statuspages.StatusPagesConfig
import kotlin.reflect.KClass

fun StatusPagesConfig.exceptions(
    vararg classes: KClass<out Throwable>,
    handler: suspend (call: ApplicationCall, cause: Throwable) -> Unit
) {
    classes.forEach { klass ->
        exception(klass, handler)
    }
}