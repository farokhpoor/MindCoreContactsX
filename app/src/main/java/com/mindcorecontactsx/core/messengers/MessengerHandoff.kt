package com.mindcorecontactsx.core.messengers

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.mindcorecontactsx.core.common.PhoneUtils

enum class MessengerType(val title: String, val iconRes: String) {
    WHATSAPP("واتساپ", "ic_whatsapp"),
    TELEGRAM("تلگرام", "ic_telegram"),
    EITAA("ایتا", "ic_eitaa"),
    BALE("بله", "ic_bale"),
    SMS("پیامک", "ic_sms"),
    CALL("تماس تلفنی", "ic_call")
}

object MessengerHandoff {

    fun launchMessenger(context: Context, type: MessengerType, phoneNumber: String, messageText: String = ""): Boolean {
        val cleanPhone = PhoneUtils.normalizePhoneNumber(phoneNumber, "+98").replace("+", "")

        val intent = when (type) {
            MessengerType.WHATSAPP -> {
                val url = "https://api.whatsapp.com/send?phone=$cleanPhone&text=${Uri.encode(messageText)}"
                Intent(Intent.ACTION_VIEW, Uri.parse(url))
            }
            MessengerType.TELEGRAM -> {
                val url = "https://t.me/+$cleanPhone"
                Intent(Intent.ACTION_VIEW, Uri.parse(url))
            }
            MessengerType.EITAA -> {
                val url = "https://eitaa.com"
                Intent(Intent.ACTION_VIEW, Uri.parse(url))
            }
            MessengerType.BALE -> {
                val url = "https://bale.ai"
                Intent(Intent.ACTION_VIEW, Uri.parse(url))
            }
            MessengerType.SMS -> {
                Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:+$cleanPhone")).apply {
                    putExtra("sms_body", messageText)
                }
            }
            MessengerType.CALL -> {
                Intent(Intent.ACTION_DIAL, Uri.parse("tel:+$cleanPhone"))
            }
        }

        return try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            false
        }
    }
}
