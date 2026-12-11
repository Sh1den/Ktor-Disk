package com.example.db.dao

import kotlinx.serialization.Serializable

@Serializable
data class UserDao(
    val email: String,
    val password: String
)
