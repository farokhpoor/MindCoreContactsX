package com.mindcorecontactsx.core.messaging

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.telephony.SmsManager

class SmsAutoResponderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            val prefs = context.getSharedPreferences("mcx_auto_responder", Context.MODE_PRIVATE)
            val isEnabled = prefs.getBoolean("is_enabled", false)
            if (!isEnabled) return

            val responseText = prefs.getString("response_text", "سلام، در حال حاضر قادر به پاسخگویی نیستم. پیام شما دریافت شد.")
                ?: "سلام، در حال حاضر قادر به پاسخگویی نیستم. پیام شما دریافت شد."

            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
            for (sms in messages) {
                val senderPhone = sms.originatingAddress
                if (!senderPhone.isNullOrBlank()) {
                    try {
                        val smsManager: SmsManager = context.getSystemService(SmsManager::class.java)
                        smsManager.sendTextMessage(senderPhone, null, responseText, null, null)

                        // Log to prefs history
                        val history = prefs.getString("history_log", "") ?: ""
                        val newLog = "ارسال به $senderPhone: $responseText\n$history"
                        prefs.edit().putString("history_log", newLog.take(1000)).apply()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
    }
}
