package com.example.db.dao

import kotlinx.serialization.Serializable

@Serializable
data class FolderDao(
    val folderId: Long,
    val aliasName: String
)
