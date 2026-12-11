package com.example.db.dao

import kotlinx.serialization.Serializable

@Serializable
data class FileDao(
    val aliasName: String,
    val folderId: Long? = null,
    val fileName: String,
    val extension: String,
)
