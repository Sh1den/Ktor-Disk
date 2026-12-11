package com.example.exception

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationEnvironment
import io.ktor.server.application.install
import io.ktor.server.application.log
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.request.uri
import io.ktor.server.response.respond
import kotlinx.io.files.FileNotFoundException
import java.sql.SQLException

fun Application.registerStatusPages() {
    val environment: ApplicationEnvironment = environment
    install(StatusPages) {
        exception<BadRequestException> { call, cause ->
            val message = "Некорректный формат тела запроса"
            environment.log.error("$message на ${call.request.uri}", cause)
            call.respond(HttpStatusCode.BadRequest,message)
        }
        exception<IllegalArgumentException> { call, cause ->
            val message = "Некорректные параметры запроса"
            environment.log.error("$message на ${call.request.uri}", cause)
            call.respond(HttpStatusCode.BadRequest,message)
        }
        exception<BadUploadTokenException> { call, cause ->
            environment.log.error("${cause.message} на ${call.request.uri}",cause)
            call.respond(HttpStatusCode.Forbidden,cause.message!!)
        }
        exception<DownloadFileException> { call, cause ->
            environment.log.error("${cause.message} на ${call.request.uri}",cause)
            call.respond(HttpStatusCode.Conflict,cause.message!!)
        }
        exceptions(NoSuchFileException::class,NoSuchFileException::class){ call, cause ->
            val message = "Файл не найден"
            environment.log.error("$message на ${call.request.uri}", cause)
            call.respond(HttpStatusCode.NotFound, message)
        }
        exceptions(FileSizeException::class, SizeChunkException::class, TotalSizeChunkException::class){ call, cause ->
            environment.log.error("${cause.message} на ${call.request.uri}",cause)
            call.respond(HttpStatusCode.BadRequest,cause.message!!)
        }
        exceptions(EmailUserException::class,EmailUserException::class, EmailCodeException::class){ call, cause ->
            environment.log.error("${cause.message} на ${call.request.uri}",cause)
            call.respond(HttpStatusCode.Unauthorized,cause.message!!)
        }
        exception<SQLException> { call, cause ->
            if (cause.sqlState == "23505") {
                val message = "Запись с такими данными уже существует"
                environment.log.error("$message на ${call.request.uri}", cause)
                call.respond(HttpStatusCode.Conflict, message)
            } else {
                val message = "Ошибка базы данных"
                call.application.log.error("$message на ${call.request.uri}", cause)
                call.respond(HttpStatusCode.InternalServerError, "Ошибка базы данных")
            }
        }
        exception<Throwable> { call, cause ->
            call.application.log.error("Ошибка на ${call.request.uri}", cause)
            call.respond(HttpStatusCode.InternalServerError, "Внутренняя ошибка сервера")
        }
    }
}