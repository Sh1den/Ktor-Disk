package com.example

import com.example.db.model.files.FilesTable
import com.example.db.model.folders.FolderTable
import com.example.db.model.session.SessionTable
import com.example.db.model.session.UploadSessionTable
import com.example.db.model.user.UserTable
import io.ktor.http.ContentType
import io.ktor.server.application.*
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

fun Application.configureExposed() {
    val db = environment.config.config("database")
    Database.connect(
        url = db.property("url").getString(),
        user = db.property("user").getString(),
        password = db.property("password").getString()
    )
    transaction {
        SchemaUtils.create(UserTable, SessionTable, FolderTable, FilesTable, UploadSessionTable)
    }
}