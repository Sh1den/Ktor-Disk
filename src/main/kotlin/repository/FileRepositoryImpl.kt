package com.example.repository

import com.example.db.dao.FileDao
import com.example.db.model.files.FilesEntity
import com.example.db.model.files.FilesTable
import com.example.db.model.folders.FolderTable
import com.example.db.model.session.SessionTable
import com.example.db.model.user.UserTable
import com.example.db.toFileDao
import com.example.db.withTransaction
import com.example.domain.FileRepository
import com.example.exception.ComponentNotFoundException
import com.example.exception.UnauthorizedException
import org.jetbrains.exposed.v1.core.JoinType
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.select
import java.nio.file.NoSuchFileException
import java.util.UUID

class FileRepositoryImpl: FileRepository {

    override suspend fun addFile(
        fileDao: FileDao,
        userId: UUID,
    ) = withTransaction {
        FilesEntity.new {
            this.fileName = fileDao.fileName
            this.extension = fileDao.extension
            this.aliasName = fileDao.aliasName
            this.userId = EntityID(userId, UserTable)
            fileDao.folderId?.let {
                this.folderId = EntityID(it, FolderTable)
            }
        }
        return@withTransaction
    }

    override suspend fun checkFileAccessByToken(token: String,fileName: String): FileDao = withTransaction {
        val row = SessionTable
            .join(
                otherTable = FilesTable,
                joinType = JoinType.LEFT,
                onColumn = SessionTable.userId,
                otherColumn = FilesTable.userId,
                additionalConstraint = { FilesTable.fileName eq fileName }
            )
            .select(SessionTable.userId, FilesTable.id)
            .where { SessionTable.accessToken eq token }
            .limit(1)
            .singleOrNull()
            ?: throw UnauthorizedException()
        row.getOrNull(FilesTable.id) ?: throw NoSuchFileException(fileName)
        return@withTransaction FileDao(
            fileName = row[FilesTable.fileName],
            extension = row[FilesTable.extension],
            aliasName = row[FilesTable.aliasName],
            folderId = row[FilesTable.folderId]?.value
        )
    }

    override suspend fun getFiles(id: UUID, limit: Int?, offset: Long?): List<FileDao> = withTransaction {
        val querySample =  FilesEntity.find {
            FilesTable.userId eq id
        }
        offset?.let { querySample.offset(offset) }
        limit?.let { querySample.limit(limit) }
        return@withTransaction querySample.map { it.toFileDao() }
    }

    override suspend fun deleteFile(uuid: UUID, fileName: String) = withTransaction {
        FilesEntity.find{
            (FilesTable.userId eq uuid) and (FilesTable.fileName eq fileName)
        }.limit(1).toList().firstOrNull()?.delete() ?: throw ComponentNotFoundException(fileName)
        return@withTransaction
    }

}