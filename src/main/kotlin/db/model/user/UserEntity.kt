package com.example.db.model.user

import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.dao.IntEntityClass
import org.jetbrains.exposed.v1.dao.java.UUIDEntity
import org.jetbrains.exposed.v1.dao.java.UUIDEntityClass
import java.util.UUID

class UserEntity(id: EntityID<UUID>) : UUIDEntity(id) {
    companion object : UUIDEntityClass<UserEntity>(UserTable)
    var email by UserTable.email
    var password by UserTable.password
    var isActive by UserTable.isActive
    var emailCode by UserTable.emailCode
    var sendEmailAt by UserTable.sendEmailAt
}