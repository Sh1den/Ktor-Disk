package com.example.db.dto

import kotlinx.serialization.Serializable

@Serializable
data class AddFolderDto(
    val folderName: String,
    val parentFolderId: Long? = null
)
