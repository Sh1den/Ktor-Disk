package com.example.db

import com.example.db.dao.FileDao
import com.example.db.dao.FolderDao
import com.example.db.dao.UploadSessionDao
import com.example.db.dao.UserDao
import com.example.db.dto.AddFileDto
import com.example.db.model.files.FilesEntity
import com.example.db.model.folders.FolderEntity
import com.example.db.model.session.UploadSessionEntity
import com.example.db.model.user.UserEntity
import io.ktor.http.ContentType
import io.ktor.http.defaultForFileExtension
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.exposed.v1.exceptions.ExposedSQLException
import org.jetbrains.exposed.v1.jdbc.JdbcTransaction
import org.jetbrains.exposed.v1.jdbc.transactions.inTopLevelSuspendTransaction
import java.util.UUID



suspend fun <T> withTransaction(block: suspend JdbcTransaction.() -> T): T = withContext(Dispatchers.IO) {
    try {
        inTopLevelSuspendTransaction { block() }
    } catch (e: ExposedSQLException) {
        throw Exception("Ошибка запроса")
    }
}


fun String.toUUID(): UUID = UUID.fromString(this)


fun UserEntity.toUser() = UserDao(
    email = this.email,
    password = this.password,
)

fun FilesEntity.toFileDao() = FileDao(
    aliasName = this.aliasName,
    fileName = this.fileName,
    folderId = this.folderId?.value,
    extension = this.extension
)

fun FolderEntity.toFolderDao() = FolderDao(
    aliasName = this.aliasName,
    folderId = this.id.value
)

fun UploadSessionEntity.toUploadSessionDao() = UploadSessionDao(
    token = this.id.toString(),
    parentFolder = this.parentFolder?.value,
    fileName = this.fileName,
    extension = this.extension,
    sha256Hash = this.sha256,
    totalChunks = this.totalChunks,
    userId = this.userId.toString(),
    totalSize = this.totalSize
)

fun UploadSessionDao.toFileDao() = FileDao(
    folderId = this.parentFolder,
    fileName = this.token,
    extension = this.extension,
    aliasName = this.fileName
)

fun String.toMimeType(): String = ContentType.defaultForFileExtension(this).toString()



