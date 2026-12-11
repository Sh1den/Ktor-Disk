package com.example.db.model.session

import com.example.db.model.user.UserEntity
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.dao.java.UUIDEntity
import org.jetbrains.exposed.v1.dao.java.UUIDEntityClass
import java.util.UUID

class UploadSessionEntity(id: EntityID<UUID>) : UUIDEntity(id) {
    companion object : UUIDEntityClass<UploadSessionEntity>(UploadSessionTable)
    var totalSize by UploadSessionTable.totalSize
    var totalChunks by UploadSessionTable.totalChunks
    var userId by UploadSessionTable.userId
    var fileName by UploadSessionTable.fileName
    var date by UploadSessionTable.date
    var sha256 by UploadSessionTable.sha256
    var parentFolder by UploadSessionTable.parentFolder
    var extension by UploadSessionTable.extension
}