package com.example.db.dto

import kotlinx.serialization.Serializable

@Serializable
data class CreateSessionDto(
    val email: String,
    val deviceId: String,
)
