package com.example.managers

import com.example.repository.UploadRepositoryImpl
import com.example.storage.local.LocalFileStorage
import io.ktor.server.application.Application
import io.ktor.server.plugins.di.dependencies
import io.ktor.utils.io.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.hours

fun Application.deleteUploadManager() {
    val repository: UploadRepositoryImpl by dependencies
    val localFileStorage: LocalFileStorage by dependencies
    val cleaner = DeleteUploadSession(repository, localFileStorage)

    launch(Dispatchers.IO) {
        while (isActive) {
            try {
                cleaner.deleteUploadSession()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                environment.log.error("Delete upload session failed", e)
            }
            delay(1.hours)
        }
    }
}