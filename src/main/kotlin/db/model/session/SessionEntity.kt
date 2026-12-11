package com.example.db.model.session

import com.example.db.model.folders.FolderTable
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass
import org.jetbrains.exposed.v1.dao.java.UUIDEntity
import java.util.UUID

class SessionEntity(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<SessionEntity>(SessionTable)
    var userId by SessionTable.userId
    var deviceId by SessionTable.deviceId
    var accessToken by SessionTable.accessToken
}