package com.example.repository

import com.example.db.dao.UploadSessionDao
import com.example.db.dto.AddFileDto
import com.example.db.model.folders.FolderTable
import com.example.db.model.session.UploadSessionEntity
import com.example.db.model.user.UserTable
import com.example.db.toUploadSessionDao
import com.example.db.withTransaction
import com.example.domain.UploadRepository
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import java.time.Duration
import java.time.LocalDateTime
import java.util.UUID
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import kotlin.uuid.toJavaUuid
import kotlin.uuid.toKotlinUuid

class UploadRepositoryImpl: UploadRepository {

    @OptIn(ExperimentalUuidApi::class)
    override suspend fun createUploadSession(fileInfo: AddFileDto,totalChunks: Int, userId: UUID): Uuid = withTransaction {
        val newSession = UploadSessionEntity.new(Uuid.generateV4().toJavaUuid()) {
            this.totalSize = fileInfo.size
            this.totalChunks = totalChunks
            this.userId = EntityID(userId, UserTable)
            this.extension = fileInfo.extension
            this.fileName = fileInfo.aliasName
            fileInfo.folderId?.let {
                this.parentFolder = EntityID(it, FolderTable)
            }
            this.sha256 = fileInfo.sha256
        }
        return@withTransaction newSession.id.value.toKotlinUuid()
    }

    override suspend fun deleteUploadSession(uuid: UUID) = withTransaction {
        UploadSessionEntity.findById(uuid)?.delete()
        return@withTransaction
    }

    override suspend fun getUploadSessionByUuid(uploadToken: UUID): UploadSessionDao? = withTransaction {
        return@withTransaction UploadSessionEntity.findById(uploadToken)?.toUploadSessionDao()
    }

    override suspend fun deleteUploadSessionByDate(localDateTime: LocalDateTime): List<String> = withTransaction {
        val fullSession =  UploadSessionEntity.all().toList()
        val result = mutableListOf<String>()
        fullSession.forEach {
            val duration = Duration.between(it.date,localDateTime)
            if(duration.toDays() >= 1){
                result.add(it.id.value.toString())
                it.delete()
            }
        }
        return@withTransaction result
    }
}