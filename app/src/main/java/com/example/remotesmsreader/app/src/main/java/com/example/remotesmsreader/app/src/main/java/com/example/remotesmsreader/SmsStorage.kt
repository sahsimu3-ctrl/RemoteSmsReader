package com.example.remotesmsreader

import android.content.Context
import java.io.File

data class StoredSms(
    val address: String,
    val body: String,
    val dateMillis: Long
)

object SmsStorage {

    private const val FILE_NAME = "captured_sms.txt"

    fun saveSms(
        context: Context,
        address: String,
        body: String,
        dateMillis: Long
    ) {
        val file = File(context.filesDir, FILE_NAME)

        val safeBody = body.replace("\n", "\\n")

        file.appendText("$dateMillis\t$address\t$safeBody\n")
    }

    fun getAllSms(context: Context): List<StoredSms> {
        val file = File(context.filesDir, FILE_NAME)

        if (!file.exists()) return emptyList()

        return file.readLines()
            .filter { it.isNotBlank() }
            .mapNotNull { line ->
                val parts = line.split("\t", limit = 3)

                if (parts.size < 3) return@mapNotNull null

                val date = parts[0].toLongOrNull() ?: return@mapNotNull null
                val address = parts[1]
                val body = parts[2].replace("\\n", "\n")

                StoredSms(
                    address = address,
                    body = body,
                    dateMillis = date
                )
            }
    }
}
