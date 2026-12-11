package com.example.db.dto

import kotlinx.serialization.Serializable

@Serializable
data class AddFileDto(
    val folderId: Long? = null,
    val aliasName: String,
    val extension: String,
    val size: Long,
    val sha256: String
)
