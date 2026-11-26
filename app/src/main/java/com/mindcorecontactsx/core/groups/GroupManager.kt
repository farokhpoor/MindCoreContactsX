package com.mindcorecontactsx.core.groups

import com.mindcorecontactsx.core.model.Contact

data class ContactGroup(
    val id: String,
    val name: String,
    val colorHex: String = "#00E5FF",
    val isSmartGroup: Boolean = false
)

object GroupManager {

    val defaultGroups = listOf(
        ContactGroup("g1", "کاری & تجاری", "#00E5FF"),
        ContactGroup("g2", "خانواده & دوستان", "#10B981"),
        ContactGroup("g3", "همکاران پروژه", "#818CF8"),
        ContactGroup("g4", "مخاطبین همراه اول", "#38BDF8", isSmartGroup = true),
        ContactGroup("g5", "مخاطبین ایرانسل", "#FACC15", isSmartGroup = true)
    )

    fun filterByGroup(contacts: List<Contact>, group: ContactGroup): List<Contact> {
        return when (group.id) {
            "g4" -> contacts.filter { c ->
                val phone = c.primaryPhone ?: ""
                phone.contains("0912") || phone.contains("0919") || phone.contains("0910") || phone.contains("0990")
            }
            "g5" -> contacts.filter { c ->
                val phone = c.primaryPhone ?: ""
                phone.contains("0935") || phone.contains("0936") || phone.contains("0937") || phone.contains("0938") || phone.contains("0939") || phone.contains("0901") || phone.contains("0902")
            }
            else -> contacts
        }
    }
}
