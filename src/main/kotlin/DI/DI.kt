package com.example.DI

import com.example.managers.SendEmailManager
import com.example.repository.FileRepositoryImpl
import com.example.repository.FolderRepositoryImpl
import com.example.repository.UploadRepositoryImpl
import com.example.repository.UserRepositoryImpl
import com.example.storage.local.LocalFileStorage
import io.ktor.server.application.*
import io.ktor.server.plugins.di.*


fun Application.configureDependencyInjection() {
    val emailConfig = environment.config.config("email")
    val myEmail = emailConfig.property("my_email").getString()
    val appPassword = emailConfig.property("app_password").getString()

    val storagePath = environment.config.property("storage.path").getString()
    val tmpDirPath = environment.config.property("tmp.path").getString()

    require(myEmail.isNotBlank() && appPassword.isNotBlank()) { "Не заданы email данные в конфиге" }
    require(storagePath.isNotBlank() && tmpDirPath.isNotBlank()) { "Не заданы пути хранилища в конфиге" }
    dependencies {
        provide { FileRepositoryImpl() }
        provide{ FolderRepositoryImpl() }
        provide{ UploadRepositoryImpl() }
        provide{ UserRepositoryImpl() }
        provide { SendEmailManager(myEmail, appPassword,this) }
        provide { LocalFileStorage(storagePath, tmpDirPath) }
    }
}
