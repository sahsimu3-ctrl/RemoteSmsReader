package com.example.remotesmsreader

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony

class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)

        for (msg in messages) {
            val address = msg.originatingAddress ?: "unknown"
            val body = msg.messageBody ?: ""
            val dateMillis = msg.timestampMillis

            SmsStorage.saveSms(
                context = context,
                address = address,
                body = body,
                dateMillis = dateMillis
            )
        }
    }
}
