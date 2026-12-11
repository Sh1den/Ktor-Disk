package com.example.managers

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.apache.commons.mail.HtmlEmail
import org.slf4j.LoggerFactory
import java.security.SecureRandom

class SendEmailManager(
    private val adminEmail: String,
    private val appKey: String,
    private val scope: CoroutineScope,
) {
    private val logger = LoggerFactory.getLogger(SendEmailManager::class.java)
    private val secureRandom = SecureRandom()

    private val emailTemplate: String = javaClass
        .getResourceAsStream("/templates/email_template.html")
        ?.bufferedReader(Charsets.UTF_8)
        ?.use { it.readText() }
        ?: error("Email template not found: /templates/email_template.html")

    private fun sendEmail(code: String, recipientEmail: String): Boolean {
        return runCatching {
            val htmlBody = emailTemplate.replace("{{CODE}}", code)
            HtmlEmail().apply {
                setCharset("UTF-8")
                hostName = "smtp.gmail.com"
                setSmtpPort(587)
                isStartTLSEnabled = true
                setStartTLSRequired(true)
                setSSLCheckServerIdentity(true)
                setSocketConnectionTimeout(10_000)
                setSocketTimeout(10_000)
                setAuthentication(adminEmail, appKey)
                setFrom(adminEmail, "Disk")
                addTo(recipientEmail)
                subject = "Код подтверждения"
                setHtmlMsg(htmlBody)
                setTextMsg("Ваш код подтверждения: $code")
                send()
            }
        }.onFailure { e ->
            logger.error("Failed to send verification email to $recipientEmail", e)
        }.isSuccess
    }

    fun generateCode() = 1_000_000 + secureRandom.nextInt(9_000_000)

    fun sendEmailCode(emailCode: Int,recipientEmail: String) {
        scope.launch(Dispatchers.IO) {
            sendEmail(emailCode.toString(),recipientEmail)
        }
    }
}