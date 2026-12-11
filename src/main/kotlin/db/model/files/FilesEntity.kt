package com.example.db.model.files


import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass
import org.jetbrains.exposed.v1.dao.LongEntity
import org.jetbrains.exposed.v1.dao.LongEntityClass

class FilesEntity(id: EntityID<Long>) : LongEntity(id) {
    companion object : LongEntityClass<FilesEntity>(FilesTable)
    var fileName by FilesTable.fileName
    var extension by FilesTable.extension
    var aliasName by FilesTable.aliasName
    var folderId by FilesTable.folderId
    var userId by FilesTable.userId
}