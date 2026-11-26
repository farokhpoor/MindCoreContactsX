package com.mindcorecontactsx.core.messaging

import com.mindcorecontactsx.core.model.Contact

data class MessageTemplate(
    val id: String,
    val title: String,
    val templateBody: String
)

object MessageTemplateEngine {

    val defaultTemplates = listOf(
        MessageTemplate("1", "تبریک عید / مناسبت", "سلام {نام} عزیز، پیشاپیش سال نو و مناسبت‌های پیش‌رو مبارک باد!"),
        MessageTemplate("2", "یادآوری جلسه", "سلام {نام} گرامی، پیرو هماهنگی قبلی جهت جلسه با شماره {شماره} در خدمت شما هستیم."),
        MessageTemplate("3", "اطلاع‌رسانی آدرس", "سلام {نام} جان، آدرس و شماره دفتر جهت هماهنگی: {شماره}")
    )

    fun formatMessage(template: String, contact: Contact): String {
        var result = template
        result = result.replace("{نام}", contact.displayName)
        result = result.replace("{شماره}", contact.primaryPhone ?: "---")
        return result
    }
}
