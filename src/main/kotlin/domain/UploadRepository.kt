package com.example.domain

import com.example.db.dao.UploadSessionDao
import com.example.db.dto.AddFileDto
import java.time.LocalDateTime
import java.util.UUID
import kotlin.uuid.Uuid

interface UploadRepository {

    suspend fun createUploadSession(fileInfo: AddFileDto, totalChunks: Int, userId: UUID): Uuid

    suspend fun deleteUploadSession(uuid: UUID)

    suspend fun getUploadSessionByUuid(uploadToken: UUID): UploadSessionDao?

    suspend fun deleteUploadSessionByDate(localDateTime: LocalDateTime): List<String>
}