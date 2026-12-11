package com.example.domain

import com.example.db.dao.FolderDao
import com.example.db.dto.AddFolderDto
import java.util.UUID
import kotlin.uuid.Uuid

interface FolderRepository {

    suspend fun addFolders(userFolderId: UUID,addFolderDao: AddFolderDto): Long

    suspend fun getFolders(userId: UUID, offset: Long? = null,limit: Int? = null): List<FolderDao>

    suspend fun deleteFolder(
        uuid: UUID,
        folderId: Long
    ): Pair<MutableList<Long>, MutableList<String>>

}