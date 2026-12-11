package com.example.db.model.user

import com.example.db.model.files.FilesTable.uniqueIndex
import com.example.db.model.files.FilesTable.varchar
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.core.dao.id.IdTable
import org.jetbrains.exposed.v1.core.dao.id.CompositeID
import org.jetbrains.exposed.v1.core.dao.id.java.UUIDTable
import org.jetbrains.exposed.v1.dao.java.UUIDEntity
import org.jetbrains.exposed.v1.javatime.datetime
import java.time.LocalDateTime

object UserTable : UUIDTable("users") {
    val email = varchar("email", 100).uniqueIndex()
    val password = varchar("password", 100)
    val isActive = bool("is_active").default(false)
    val emailCode = integer("email_code").nullable()
    val sendEmailAt = datetime("sent_minute").clientDefault {LocalDateTime.now()}
}