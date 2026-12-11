package com.example.repository

import com.example.db.dao.DataFolderRespond
import com.example.db.dao.FileDao
import com.example.db.dao.FolderDao
import com.example.db.dto.AddFolderDto
import com.example.db.model.files.FilesEntity
import com.example.db.model.files.FilesTable
import com.example.db.model.folders.FolderEntity
import com.example.db.model.folders.FolderTable
import com.example.db.model.user.UserTable
import com.example.db.toFileDao
import com.example.db.toFolderDao
import com.example.db.withTransaction
import com.example.domain.FolderRepository
import com.example.exception.ComponentNotFoundException
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.isNull
import java.util.UUID
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class FolderRepositoryImpl: FolderRepository {

    override suspend fun addFolders(userFolderId: UUID, addFolderDao: AddFolderDto): Long = withTransaction {
        val newFolder = FolderEntity.new {
            userId = EntityID(userFolderId, UserTable)
            addFolderDao.parentFolderId?.let {
                parentFolderId = EntityID(it, FolderTable)
            }
        }
        return@withTransaction newFolder.id.value
    }

    override suspend fun deleteFolder(
        uuid: UUID,
        folderId: Long
    ): Pair<MutableList<Long>, MutableList<String>> = withTransaction {
        val currentFolder = FolderEntity.find {
            (FolderTable.userId eq uuid) and (FolderTable.id eq folderId)
        }.limit(1).toList().firstOrNull() ?: throw ComponentNotFoundException("folder $folderId not found")
        val filesByFolder = FilesEntity.find { FilesTable.folderId eq currentFolder.id }.toList().map {
            it.delete()
            it.fileName
        }
        val foldersByFolder = FolderEntity.find { FolderTable.parentFolderId eq currentFolder.id }.toList().map {
            it.id
        }
        val pairData = Pair(mutableListOf(currentFolder.id.value), filesByFolder.toMutableList())
        foldersByFolder.forEach {
            val pairByFolder = deleteFolder(uuid, it.value)
            pairData.first.addAll(pairByFolder.first)
            pairData.second.addAll(pairByFolder.second)
        }
        currentFolder.delete()
        return@withTransaction pairData
    }

    override suspend fun getFolders(userId: UUID, offset: Long?, limit: Int?): List<FolderDao> = withTransaction {
        val querySample =  FolderEntity.find {
            FilesTable.userId eq userId
        }
        offset?.let { querySample.offset(offset) }
        limit?.let { querySample.limit(limit) }
        return@withTransaction querySample.map { it.toFolderDao() }
    }
}