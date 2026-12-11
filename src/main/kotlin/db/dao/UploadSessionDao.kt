package com.example.db.dao

import kotlinx.serialization.Serializable

@Serializable
data class UploadSessionDao(
    val token: String,
    val userId: String,
    val totalChunks: Int,
    val totalSize: Long,
    val fileName: String,
    val extension: String,
    val parentFolder: Long?,
    val sha256Hash: String,
)
