package com.example.db.model.session

import com.example.db.model.folders.FolderTable
import com.example.db.model.user.UserTable
import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.dao.id.java.UUIDTable
import org.jetbrains.exposed.v1.javatime.datetime
import java.time.LocalDateTime

object UploadSessionTable: UUIDTable("upload_session") {
    val totalSize = long("total_size")
    val totalChunks = integer("total_chunks")
    val fileName = varchar("file_name",100)
    val date = datetime("date").clientDefault {LocalDateTime.now()}
    val extension = varchar("extension",100)
    val sha256 = varchar("sha256", 64)
    val parentFolder = reference("parent_folder", FolderTable).nullable()
    val userId = reference("user", UserTable.id, ReferenceOption.CASCADE, ReferenceOption.CASCADE)
}