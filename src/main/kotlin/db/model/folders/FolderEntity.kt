package com.example.db.model.folders

import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass
import org.jetbrains.exposed.v1.dao.LongEntity
import org.jetbrains.exposed.v1.dao.LongEntityClass

class FolderEntity(id: EntityID<Long>) : LongEntity(id) {
    companion object : LongEntityClass<FolderEntity>(FolderTable)
    var aliasName by FolderTable.aliasName
    var userId by FolderTable.userId
    var parentFolderId by FolderTable.parentFolderId
}