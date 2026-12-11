package com.example.repository

import com.example.db.dao.UserDao
import com.example.db.model.session.SessionEntity
import com.example.db.model.session.SessionTable
import com.example.db.model.user.UserEntity
import com.example.db.model.user.UserTable
import com.example.db.toUser
import com.example.db.withTransaction
import com.example.domain.UserRepository
import com.example.exception.EmailCodeException
import com.example.exception.EmailUserException
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.less
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import java.time.LocalDateTime
import java.util.UUID
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import kotlin.uuid.toJavaUuid

class UserRepositoryImpl: UserRepository {
    @OptIn(ExperimentalUuidApi::class)
    override suspend fun addUser(user: UserDao,emailCode: Int) =
        withTransaction {
            val newUser = UserEntity.new(Uuid.generateV7().toJavaUuid()) {
                email = user.email
                password = user.password
                this.emailCode = emailCode
            }
        }

    @OptIn(ExperimentalUuidApi::class)
    private fun createSession(userUuid: EntityID<UUID>, userDeviceId: String): String {
        val newToken = Uuid.generateV4().toString()
        SessionEntity.new {
            userId = userUuid
            deviceId = userDeviceId
            accessToken = newToken
        }
        return newToken
    }

    override suspend fun activateAccount(emailUser: String, deviceId: String, emailCode: Int): String = withTransaction {
        val user = UserEntity.find { ((UserTable.email eq emailUser)) }.firstOrNull()
        if (user == null) throw EmailUserException()
        user.isActive = true
        return@withTransaction createSession(user.id, deviceId)
    }

    override suspend fun getUser(token: String): UserDao? = withTransaction {
        uuidByToken(token)?.let {
            return@withTransaction UserEntity.findById(it)?.toUser()
        }
        return@withTransaction null
    }

    override suspend fun repeatEmailCodeUser(emailUser: String, newCode: Int) = withTransaction {
        val now = LocalDateTime.now()
        val user = UserEntity.find{
            (UserTable.email eq emailUser) and (UserTable.isActive eq false) and (UserTable.sendEmailAt less now.minusMinutes(2))
        }.limit(1).firstOrNull() ?: throw EmailCodeException()
        user.emailCode = newCode
        user.sendEmailAt = now
    }

    override suspend fun uuidByToken(token: String): UUID? = withTransaction {
        return@withTransaction SessionEntity.find { (SessionTable.accessToken eq token) }.toList().ifEmpty { null }?.first()?.userId?.value
    }

    override suspend fun deleteUser(uuid: UUID) = withTransaction {
        UserTable.deleteWhere { UserTable.id eq uuid }
        return@withTransaction
    }

}