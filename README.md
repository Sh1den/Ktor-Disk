# Ktor Cloud Disk

Backend-сервис облачного файлового хранилища на **Kotlin** и **Ktor** с регистрацией пользователей, подтверждением аккаунта по email, управлением папками и чанковой загрузкой файлов с проверкой целостности по SHA-256.

## Возможности

- **Авторизация и аккаунты:** регистрация с отправкой кода подтверждения на email (`Apache Commons Email`), повторная отправка кода, активация аккаунта и выдача токена сессии для устройства, удаление аккаунта вместе со всеми файлами.
- **Чанковая загрузка файлов:** создание сессии загрузки (`uploadToken`), потоковая запись чанков (до 256 КБ на чанк с проверкой `offset`), финализация загрузки со сверкой контрольной суммы `SHA-256`.
- **Файлы и папки:** создание, получение списков с пагинацией (`limit`, `offset`) и удаление папок и файлов, скачивание файлов с определением MIME-типа.
- **Фоновая очистка:** автоматическое удаление просроченных незавершённых сессий загрузки и временных директорий (`deleteUploadManager`).
- **Обработка ошибок:** централизованный маппинг доменных исключений в HTTP-ответы через Ktor `StatusPages`.

## Стек технологий

- **Язык и платформа:** Kotlin (JVM 21)
- **Веб-фреймворк:** Ktor Server (Netty, Routing, Content Negotiation, StatusPages, DI, YAML Config)
- **Сериализация:** `kotlinx.serialization` (JSON)
- **База данных:** PostgreSQL + JetBrains Exposed (`UserTable`, `SessionTable`, `FolderTable`, `FilesTable`, `UploadSessionTable`)
- **Email:** Apache Commons Email (SMTP)
- **Логирование:** Logback

## Основные эндпоинты (`/api/v1`)

| Метод | Маршрут | Описание |
|---|---|---|
| `POST` | `/addUser` | Регистрация пользователя и отправка кода на email |
| `POST` | `/repeatCode/{email}` | Повторная отправка кода подтверждения |
| `POST` | `/addUser/{emailCode}` | Активация аккаунта и получение токена сессии |
| `DELETE` | `/deleteUser` | Удаление аккаунта и всех его файлов |
| `GET` | `/getFolders` | Список папок пользователя (`limit`, `offset`) |
| `POST` | `/addFolder` | Создание папки |
| `DELETE` | `/deleteFolder/{folderId}` | Удаление папки |
| `GET` | `/getFiles` | Список файлов пользователя (`limit`, `offset`) |
| `GET` | `/getFile/{fileName}` | Скачивание файла |
| `DELETE` | `/deleteFile/{fileName}` | Удаление файла |
| `POST` | `/addFile` | Инициализация сессии загрузки (заголовок `Total-Chunk`) |
| `PUT` | `/addChunk/{uploadToken}/chunk_{index}` | Загрузка чанка файла (`offset` в query) |
| `POST` | `/complete/{uploadToken}/{sha256}` | Сборка файла и проверка SHA-256 |

> Защищённые маршруты требуют заголовок `Authorization: <accessToken>`.

## Конфигурация и запуск

1. Создайте базу данных PostgreSQL (например, `disk_db`).
2. Настройте `src/main/resources/application.yaml` (рекомендуется подставлять секреты через переменные окружения):

```yaml
ktor:
  deployment:
    port: 8081
  application:
    modules:
      - com.example.ModuleKt.module

email:
  my_email: "${SMTP_EMAIL}"
  app_password: "${SMTP_APP_PASSWORD}"

database:
  url: "jdbc:postgresql://localhost:5432/disk_db"
  driver: "org.postgresql.Driver"
  user: "${DB_USER}"
  password: "${DB_PASSWORD}"

storage:
  path: "./storage"
tmp:
  path: "./tmp"
```

3. Запустите проект:

```bash
./gradlew run
```

Для запуска тестов:

```bash
./gradlew test
```
