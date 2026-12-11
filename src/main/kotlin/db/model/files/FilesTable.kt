package com.example.db.model.files

import com.example.db.model.folders.FolderTable
import com.example.db.model.user.UserTable
import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.core.dao.id.LongIdTable

object FilesTable: LongIdTable("files") {
    val fileName = varchar("file_name", 255)
    val extension = varchar("extension", 100)
    val aliasName = varchar("alias_name", 100)
    val userId = reference("user_id", UserTable,onDelete = ReferenceOption.CASCADE,onUpdate = ReferenceOption.CASCADE)
    val folderId = reference("folder_id", FolderTable,onDelete = ReferenceOption.CASCADE,onUpdate = ReferenceOption.CASCADE).nullable()
}