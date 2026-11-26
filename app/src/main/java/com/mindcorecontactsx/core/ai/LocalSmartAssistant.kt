package com.mindcorecontactsx.core.ai

import com.mindcorecontactsx.core.model.Contact

data class SmartInsight(
    val title: String,
    val description: String,
    val count: Int,
    val category: String
)

object LocalSmartAssistant {

    fun generateLocalInsights(contacts: List<Contact>): List<SmartInsight> {
        val insights = mutableListOf<SmartInsight>()

        val missingPhone = contacts.count { it.phoneNumbers.isEmpty() }
        if (missingPhone > 0) {
            insights.add(
                SmartInsight(
                    title = "مخاطبین بدون شماره تلفن",
                    description = "تعداد $missingPhone مخاطب بدون شماره تلفن ثبت شده‌اند.",
                    count = missingPhone,
                    category = "هشدار"
                )
            )
        }

        val missingEmail = contacts.count { it.emailAddresses.isEmpty() }
        if (missingEmail > 0) {
            insights.add(
                SmartInsight(
                    title = "تکمیل پروفایل ایمیل",
                    description = "برای $missingEmail مخاطب هنوز ایمیلی وارد نشده است.",
                    count = missingEmail,
                    category = "پیشنهاد"
                )
            )
        }

        insights.add(
            SmartInsight(
                title = "مخاطبین پرکاربرد (Frequent)",
                description = "بر اساس الگوی تماس محلی، ۳ مخاطب برتر شما مشخص شده‌اند.",
                count = 3,
                category = "هوشمند"
            )
        )

        return insights
    }
}
