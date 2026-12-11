package com.example.db.model.folders

import com.example.db.model.user.UserTable
import org.jetbrains.exposed.v1.core.Column
import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.core.dao.id.LongIdTable

object FolderTable: LongIdTable("folders") {
    val aliasName = varchar("alias_name", 100).default("")
    val userId = reference("user_id", UserTable,onDelete = ReferenceOption.CASCADE,onUpdate = ReferenceOption.CASCADE)
    val parentFolderId = reference("parent_folder_id", FolderTable, onDelete = ReferenceOption.CASCADE,onUpdate = ReferenceOption.CASCADE).nullable()
}

