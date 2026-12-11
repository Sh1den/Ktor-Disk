package com.example.domain

import com.example.db.dao.UserDao
import java.util.UUID

interface UserRepository {

    suspend fun addUser(user: UserDao,emailCode: Int)

    suspend fun getUser(token: String): UserDao?

    suspend fun repeatEmailCodeUser(emailUser: String,newCode: Int)

    suspend fun activateAccount(emailUser: String,deviceId: String,emailCode: Int): String

    suspend fun uuidByToken(token: String): UUID?

    suspend fun deleteUser(uuid: UUID)

}