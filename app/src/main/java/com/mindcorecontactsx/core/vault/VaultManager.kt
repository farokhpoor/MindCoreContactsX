package com.mindcorecontactsx.core.vault

import com.mindcorecontactsx.core.model.Contact
import com.mindcorecontactsx.core.model.ContactField
import com.mindcorecontactsx.core.model.ContactMimeTypes
import java.util.UUID

object VaultManager {

    private val vaultContacts = mutableListOf<Contact>(
        Contact(
            id = "v1",
            displayName = "حساب صندوق خصوصی A",
            fields = listOf(
                ContactField(contactId = "v1", mimeType = ContactMimeTypes.PHONE, rawValue = "09000000000")
            )
        )
    )

    fun getVaultContacts(): List<Contact> = vaultContacts.toList()

    fun addSecretContact(name: String, phone: String) {
        val id = UUID.randomUUID().toString()
        val contact = Contact(
            id = id,
            displayName = name,
            fields = listOf(
                ContactField(contactId = id, mimeType = ContactMimeTypes.PHONE, rawValue = phone)
            )
        )
        vaultContacts.add(contact)
    }

    fun removeSecretContact(contactId: String) {
        vaultContacts.removeAll { it.id == contactId }
    }
}
