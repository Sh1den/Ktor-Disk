package com.example.db.dao

import kotlinx.serialization.Serializable

@Serializable
data class DataFolderRespond(
    val folderDao: List<FolderDao> = listOf(),
    val fileDao: List<FileDao> = listOf()
)
