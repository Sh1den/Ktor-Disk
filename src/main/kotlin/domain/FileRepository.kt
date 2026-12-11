package com.example.domain

import com.example.db.dao.FileDao
import java.util.UUID

interface FileRepository {

    suspend fun addFile(fileDao: FileDao, userId: UUID)

    suspend fun getFiles(id: UUID,limit: Int? = null, offset: Long? = null): List<FileDao>

    suspend fun deleteFile(uuid: UUID, fileName: String)

    suspend fun checkFileAccessByToken(token: String,fileName:String): FileDao
}