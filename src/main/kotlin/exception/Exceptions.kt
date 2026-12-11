package com.example.exception

import java.nio.file.NoSuchFileException

class BadUploadTokenException : Throwable("Недействительный Upload Token")

class DownloadFileException: Throwable("Файл загружен некорректно")

class SizeChunkException: Throwable("Размер чанка превышает максимально допустимый размер")

class FileSizeException: Throwable("Файл превышает выделенный размер")

class UnauthorizedException: Throwable("Ошибка аутентификации")

class EmailUserException: Throwable("Пользователя с таким email не существует")

class TotalSizeChunkException: Throwable("Размер чанка не совпадает с указанным размером")

class UUIDException: Throwable("Неккоректный Uuid")

class EmailCodeException: IllegalStateException("Повторная отправка пока недоступна")

class FileNameException: IllegalArgumentException("Некорректное название файла")

class ComponentNotFoundException(componentName: String): NoSuchFileException("File not found: $componentName")