package com.example

import com.example.db.dto.AddFileDto
import com.example.db.dto.AddFolderDto
import com.example.db.dao.UserDao
import com.example.db.dto.CreateSessionDto
import com.example.db.toFileDao
import com.example.db.toMimeType
import com.example.db.toUUID
import com.example.domain.FileRepository
import com.example.domain.FolderRepository
import com.example.domain.UploadRepository
import com.example.domain.UserRepository
import com.example.exception.BadUploadTokenException
import com.example.exception.DownloadFileException
import com.example.exception.FileSizeException
import com.example.exception.SizeChunkException
import com.example.exception.TotalSizeChunkException
import com.example.exception.UnauthorizedException
import com.example.managers.SendEmailManager
import com.example.repository.FileRepositoryImpl
import com.example.repository.FolderRepositoryImpl
import com.example.repository.UploadRepositoryImpl
import com.example.repository.UserRepositoryImpl
import com.example.storage.local.LocalFileStorage
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.http.content.LocalFileContent
import io.ktor.server.plugins.di.dependencies
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.utils.io.readAvailable
import java.security.MessageDigest
import java.util.UUID
import kotlin.math.min

fun Application.configureRouting() {

    val filesRepository: FileRepository by dependencies
    val folderRepository: FolderRepository by dependencies
    val userRepository: UserRepository by dependencies
    val uploadRepository: UploadRepository by dependencies
    val emailSendCoder: SendEmailManager by dependencies
    val localFileStorage: LocalFileStorage by dependencies

    suspend fun RoutingContext.checkUserAuthentication(): UUID {
        val accessToken = call.request.header(HttpHeaders.Authorization)
            ?.takeIf { it.isNotBlank() }
            ?: throw UnauthorizedException()
        return userRepository.uuidByToken(accessToken) ?: throw UnauthorizedException()
    }

    routing {
        route("api/v1/") {

            get("getFile/{fileName}") {
                val accessToken = call.request.header(HttpHeaders.Authorization)
                    ?.takeIf { it.isNotBlank() }
                    ?: throw UnauthorizedException()
                val fileName = requireNotNull(call.parameters["fileName"])
                val fileInfo = filesRepository.checkFileAccessByToken(accessToken, fileName)
                val file = localFileStorage.getFileByUuid(fileName)
                call.respond(LocalFileContent(file, fileInfo.extension.toMimeType()))
            }

            get("getFolders"){
                val uuid = checkUserAuthentication()
                val limit = call.request.queryParameters["limit"]?.toInt()
                val offset = call.request.queryParameters["offset"]?.toLong()
                limit?.let { require(it in 1..100) }
                offset?.let { require(it >= 0) }
                call.respond(folderRepository.getFolders(uuid, offset, limit))
            }

            get("getFiles") {
                val uuid = checkUserAuthentication()
                val limit = call.request.queryParameters["limit"]?.toInt()
                val offset = call.request.queryParameters["offset"]?.toLong()
                limit?.let { require(it in 1..100) }
                offset?.let { require(it >= 0) }
                call.respond(filesRepository.getFiles(uuid, limit, offset))
            }

            delete("deleteFile/{fileName}") {
                val uuid = checkUserAuthentication()
                val fileName = requireNotNull(call.parameters["fileName"])
                filesRepository.deleteFile(uuid, fileName)
                localFileStorage.deleteShareFileByUuid(fileName)
                call.respond(HttpStatusCode.OK)
            }

            delete("deleteFolder/{folderId}") {
                val uuid = checkUserAuthentication()
                val folderId = requireNotNull(call.parameters["folderId"]).toLong()
                folderRepository.deleteFolder(uuid, folderId)
                call.respond(HttpStatusCode.OK)
            }

            delete("deleteUser"){
                val uuid = checkUserAuthentication()
                val files = filesRepository.getFiles(uuid).map {
                    filesRepository.deleteFile(uuid,it.fileName)
                    it.fileName
                }
                localFileStorage.deleteAllDataByUuid(files)
                userRepository.deleteUser(uuid)
                call.respond(HttpStatusCode.OK)
            }
            post("addUser") {
                val user = call.receive<UserDao>()
                val emailCode = emailSendCoder.generateCode()
                userRepository.addUser(user, emailCode)
                emailSendCoder.sendEmailCode(emailCode,user.email)
                call.respond(HttpStatusCode.OK)
            }

            post("repeatCode/{email}") {
                val email = requireNotNull(call.pathParameters["email"])
                val emailCode = emailSendCoder.generateCode()
                userRepository.repeatEmailCodeUser(email, emailCode)
                emailSendCoder.sendEmailCode(emailCode,email)
                call.respond(HttpStatusCode.OK)
            }

            post("addUser/{emailCode}") {
                val emailCode = requireNotNull(call.parameters["emailCode"]).toInt()
                val createSession = call.receive<CreateSessionDto>()
                val token = userRepository.activateAccount(
                    createSession.email,
                    createSession.deviceId,
                    emailCode
                )
                call.respond(HttpStatusCode.Created, token)
            }

            post("addFile") {
                val uuid = checkUserAuthentication()
                val totalChunk = requireNotNull(call.request.header("Total-Chunk")).toInt()
                require(totalChunk in 1..100_000)
                val fileInfo = call.receive<AddFileDto>()
                val uploadSession = uploadRepository.createUploadSession(fileInfo, totalChunk, uuid)
                call.respond(HttpStatusCode.OK, uploadSession.toString())
            }

            post("addFolder") {
                val uuid = checkUserAuthentication()
                val folderInfo = call.receive<AddFolderDto>()
                val folderUuid = folderRepository.addFolders(uuid, folderInfo)
                call.respond(HttpStatusCode.OK, folderUuid)
            }

            post("complete/{uploadToken}/{sha256}") {
                val uploadToken = requireNotNull(call.parameters["uploadToken"]).toUUID()
                val sha256 = requireNotNull(call.parameters["sha256"]).hexToByteArray()
                val sessionInfo = uploadRepository.getUploadSessionByUuid(uploadToken) ?: throw BadUploadTokenException()
                val tmpFileSize = localFileStorage.getTmpFileSize(sessionInfo.token)
                if (tmpFileSize != sessionInfo.totalSize) throw DownloadFileException()
                if (!MessageDigest.isEqual(localFileStorage.generateSha256(sessionInfo.token), sha256)) {
                    uploadRepository.deleteUploadSession(uploadToken)
                    localFileStorage.deleteTmpDir(uploadToken.toString())
                    throw DownloadFileException()
                }
                localFileStorage.createFileToDisk(sessionInfo.token)
                filesRepository.addFile(sessionInfo.toFileDao(), sessionInfo.userId.toUUID())
                uploadRepository.deleteUploadSession(uploadToken)
                call.respond(HttpStatusCode.OK)
            }

            put("addChunk/{uploadToken}/chunk_{index}") {
                val uploadToken = requireNotNull(call.parameters["uploadToken"]).toUUID()
                val sessionInfo = uploadRepository.getUploadSessionByUuid(uploadToken) ?: throw BadUploadTokenException()
                val contentLength = requireNotNull(call.request.header(HttpHeaders.ContentLength)).toInt()
                val offset = requireNotNull(call.queryParameters["offset"]).toLong()
                val index = requireNotNull(call.parameters["index"]).toInt()
                if (contentLength <= 0 || offset < 0 || index < 0 || index >= sessionInfo.totalChunks) throw IllegalArgumentException()
                if (contentLength > 256  * 1024) throw SizeChunkException()
                if (offset > sessionInfo.totalSize - contentLength) {
                    uploadRepository.deleteUploadSession(uploadToken)
                    localFileStorage.deleteTmpDir(uploadToken.toString())
                    throw FileSizeException()
                }
                val byteChannel = call.receiveChannel()
                val chunkArray = ByteArray(contentLength)
                var totalRead = 0
                while (!byteChannel.isClosedForRead && totalRead < contentLength) {
                    val byteRead = byteChannel.readAvailable(chunkArray, totalRead, min(8 * 1024, contentLength - totalRead))
                    if (byteRead <= 0) break
                    totalRead += byteRead
                }
                if (contentLength != totalRead) throw TotalSizeChunkException()
                localFileStorage.fileChunkWrite(uploadToken.toString(), chunkArray, index, offset)
                call.respond(HttpStatusCode.OK)
            }
        }
    }
}