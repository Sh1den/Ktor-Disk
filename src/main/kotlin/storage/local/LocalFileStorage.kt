package com.example.storage.local
import com.example.exception.FileNameException
import com.example.exception.UUIDException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer
import java.nio.channels.FileChannel
import java.nio.file.Files
import java.nio.file.NoSuchFileException
import java.nio.file.Paths
import java.nio.file.StandardOpenOption
import java.security.MessageDigest

class LocalFileStorage(
    private val basePath: String,
    private val tmpPath: String
) {
    fun parseUuid(uuid: String): String {
        val cleaned = uuid.replace("-", "").lowercase()
        if (cleaned.length != 32 || !cleaned.all { it in '0'..'9' || it in 'a'..'f' }) {
            throw UUIDException()
        }
        return cleaned
    }
    fun uuidByPath(uuid: String): String{
        return basePath + "/${uuid.substring(0,2)}/${uuid.substring(2,4)}"
    }

    fun getFileByUuid(uuid: String):File {
        val parseUuid = parseUuid(uuid)
        val path = "${uuidByPath(parseUuid)}/${parseUuid}.bin"
        checkNormalizePath(basePath,parseUuid)
        val file = File(path)
        if (!file.exists()) throw NoSuchFileException(file.name)
        return file
    }

    fun checkNormalizePath(normBasePath:String,path: String) {
        val result = runCatching {
            val base = Paths.get(normBasePath)
            val fullPath = base.resolve(path).normalize()
            val fullStringPath = Paths.get("$normBasePath/$path").normalize()
            (fullPath == fullStringPath && fullPath == base.resolve(path))
        }
        if (result.getOrNull() != true) throw FileNameException()
    }

    suspend fun createDir(directoryName: String) = withContext(Dispatchers.IO) {
        Files.createDirectories(Paths.get(directoryName))
        return@withContext
    }

    suspend fun createFile(fileName: String,fileDir: String) = withContext(Dispatchers.IO) {
        val path = Paths.get("$fileDir/$fileName")
        if (!Files.exists(path)) Files.createFile(path)
        return@withContext
    }

    suspend fun getOnCreateShareDir(uuidString: String): String{
        val parseUuid = parseUuid(uuidString)
        val path = uuidByPath(parseUuid)
        checkNormalizePath(basePath,parseUuid)
        createDir(path)
        return path
    }

    suspend fun getTmpFileSize(fileName: String): Long = withContext(Dispatchers.IO) {
        val parsedFileName = parseUuid(fileName)
        checkNormalizePath(tmpPath,parsedFileName)
        val path = "$tmpPath/${parsedFileName}_chunks/${parsedFileName}.tmp"
        return@withContext Files.size(Paths.get(path))
    }

    suspend fun fileChunkWrite(
        fileName: String,
        byteArray: ByteArray,
        index: Int,
        offset: Long,
    ) {
        val parsedFileName = parseUuid(fileName)
        checkNormalizePath(tmpPath,parsedFileName)
        val path = "$tmpPath/${parsedFileName}_chunks"
        createDir(path)
        withContext(Dispatchers.IO) {
            val channel = FileChannel.open(Paths.get("$path/$parsedFileName.tmp"), StandardOpenOption.WRITE,StandardOpenOption.CREATE)
            val buffer = ByteBuffer.wrap(byteArray)
            channel.use {
                var currentOffset = offset
                while (buffer.hasRemaining()) {
                   currentOffset += channel.write(buffer, currentOffset)
                }
                val fileChunkName = "${index}.tmp"
                createFile(fileChunkName, path)
            }
        }
    }

    suspend fun deleteTmpDir(tmpName: String): Boolean = withContext(Dispatchers.IO) {
        val parsedDirName = parseUuid(tmpName)
        checkNormalizePath(tmpPath,parsedDirName)
        val path = "$tmpPath/${parsedDirName}_chunks"
        val file = File(path)
        file.deleteRecursively()
    }

    suspend fun deleteShareFileByUuid(uuid: String): Boolean = withContext(Dispatchers.IO) {
        val parsedFileName = parseUuid(uuid)
        val path = "${uuidByPath(parsedFileName)}/${parsedFileName}.bin"
        checkNormalizePath(basePath,parsedFileName)
        Files.deleteIfExists(Paths.get(path))
    }

    suspend fun deleteAllDataByUuid(uuidFilesList: List<String>) = withContext(Dispatchers.IO) {
        uuidFilesList.forEach { uuidFile ->
            val parseUuid = parseUuid(uuidFile)
            val pathFile = "${uuidByPath(parseUuid)}/${parseUuid}.bin"
            checkNormalizePath(basePath,parseUuid)
            Files.deleteIfExists(Paths.get(pathFile))
        }
    }

    suspend fun generateSha256(fileName: String): ByteArray = withContext(Dispatchers.IO) {
        val parsedFileName = parseUuid(fileName)
        checkNormalizePath(tmpPath,parsedFileName)
        val path = "$tmpPath/${parsedFileName}_chunks/$parsedFileName.tmp"
        val messageDigest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteBuffer.allocate(1024*64)
        FileChannel.open(Paths.get(path), StandardOpenOption.READ).use { channel ->
            while (channel.read(buffer) != -1){
                buffer.flip()
                messageDigest.update(buffer)
                buffer.clear()
            }
        }
        return@withContext messageDigest.digest()
    }

    suspend fun createFileToDisk(fileName: String) {
        val parsedFileName = parseUuid(fileName)
        checkNormalizePath(tmpPath,parsedFileName)
        val baseDir = getOnCreateShareDir(parsedFileName)
        val sourcePath = Paths.get(tmpPath, "${parsedFileName}_chunks", "$parsedFileName.tmp")
        val targetPath = Paths.get(baseDir, "$parsedFileName.bin")
        withContext(Dispatchers.IO) {
            Files.move(sourcePath, targetPath)
        }
        deleteTmpDir(fileName)
    }

}