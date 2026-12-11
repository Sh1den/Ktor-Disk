package com.example.db.model.session

import com.example.db.model.user.UserTable
import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable

object SessionTable :IntIdTable("sessions") {
    val userId = reference("user", UserTable.id, ReferenceOption.CASCADE, ReferenceOption.CASCADE)
    val deviceId = varchar("device_id", 255).uniqueIndex()
    val accessToken = varchar("access_token", 36)
}
