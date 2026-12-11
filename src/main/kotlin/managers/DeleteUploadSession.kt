package com.example.managers

import com.example.domain.UploadRepository
import com.example.storage.local.LocalFileStorage
import java.time.LocalDateTime

class DeleteUploadSession(
    private val uploadRepository: UploadRepository,
    private val localFileStorage: LocalFileStorage
) {
    suspend fun deleteUploadSession(): List<String>{
        val currentTime = LocalDateTime.now()
        val deletesSession = uploadRepository.deleteUploadSessionByDate(localDateTime = currentTime)
        deletesSession.forEach {
            localFileStorage.deleteTmpDir(it)
        }
        return deletesSession
    }
}