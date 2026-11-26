package com.mindcorecontactsx

import com.mindcorecontactsx.core.backup.BackupEngine
import com.mindcorecontactsx.core.backup.RestoreEngine
import com.mindcorecontactsx.core.contactsprovider.ContactDraft
import com.mindcorecontactsx.core.contactsprovider.ContactDraftEditor
import com.mindcorecontactsx.core.database.toDomain
import com.mindcorecontactsx.core.database.toEntity
import com.mindcorecontactsx.core.model.Contact
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContactPersistenceUnitTest {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    @Test
    fun testContactDataClassSupportsNamePhoneEmailAndNotes() {
        val contact = Contact(
            name = "Nadia Karimi",
            phone = "+989121112233",
            email = "nadia@example.com",
            notes = "Design lead - prefers Telegram"
        )

        assertEquals("Nadia Karimi", contact.name)
        assertEquals("Nadia Karimi", contact.displayName)
        assertEquals("+989121112233", contact.phone)
        assertEquals("+989121112233", contact.primaryPhone)
        assertEquals("nadia@example.com", contact.email)
        assertEquals("nadia@example.com", contact.primaryEmail)
        assertEquals("Design lead - prefers Telegram", contact.notes)
        assertEquals("Design lead - prefers Telegram", contact.resolvedNotes)
    }

    @Test
    fun testContactJsonSerializationRoundtrip() {
        val original = Contact(
            name = "Omid Rezaei",
            phone = "09123456789",
            email = "omid@mindcore.dev",
            notes = "Emergency backup contact"
        )

        val encoded = json.encodeToString(original)
        val decoded = json.decodeFromString<Contact>(encoded)

        assertEquals(original.id, decoded.id)
        assertEquals(original.name, decoded.name)
        assertEquals(original.phone, decoded.phone)
        assertEquals(original.email, decoded.email)
        assertEquals(original.notes, decoded.notes)
    }

    @Test
    fun testContactEntityMappingRoundtrip() {
        val original = Contact(
            name = "Sara Alavi",
            phone = "09351234567",
            email = "sara@example.ir",
            notes = "Project partner"
        )

        val entity = original.toEntity()
        assertEquals("Sara Alavi", entity.name)
        assertEquals("09351234567", entity.phone)
        assertEquals("sara@example.ir", entity.email)
        assertEquals("Project partner", entity.notes)

        val restored = entity.toDomain()
        assertEquals(original.id, restored.id)
        assertEquals(original.name, restored.name)
        assertEquals(original.phone, restored.phone)
        assertEquals(original.email, restored.email)
        assertEquals(original.notes, restored.notes)
    }

    @Test
    fun testDraftEditorAndBackupPreserveNotes() {
        val draft = ContactDraft(
            displayName = "Ali Tehrani",
            primaryPhone = "09120001122",
            email = "ali@example.com",
            notes = "Met at Android conference"
        )
        val contact = ContactDraftEditor.createContactFromDraft(draft)
        assertEquals("Ali Tehrani", contact.name)
        assertEquals("Met at Android conference", contact.notes)

        val password = "BackupPass!2026".toCharArray()
        val backupRes = BackupEngine.createEncryptedBackup(listOf(contact), password)
        assertTrue(backupRes.isSuccess)

        val restoreRes = RestoreEngine.decryptAndRestoreBackup(backupRes.getOrNull()!!, password)
        assertTrue(restoreRes.isSuccess)
        val restored = restoreRes.getOrNull()!!.first()
        assertEquals("Ali Tehrani", restored.name)
        assertEquals("09120001122", restored.phone)
        assertEquals("ali@example.com", restored.email)
        assertEquals("Met at Android conference", restored.notes)
    }

    @Test
    fun testContactTypeConvertersRoundtripAndResilience() {
        val converters = com.mindcorecontactsx.core.database.ContactTypeConverters()
        val fields = listOf(
            com.mindcorecontactsx.core.model.ContactField(
                contactId = "c1",
                mimeType = com.mindcorecontactsx.core.model.ContactMimeTypes.PHONE,
                rawValue = "09123456789",
                isPrimary = true
            )
        )
        val links = listOf(
            com.mindcorecontactsx.core.model.SourceLink(
                contactId = "c1",
                sourceId = "acc_local",
                rawContactId = 42L,
                lookupKey = "42i1"
            )
        )

        val encodedFields = converters.fromContactFieldList(fields)
        val decodedFields = converters.toContactFieldList(encodedFields)
        assertEquals(1, decodedFields.size)
        assertEquals("09123456789", decodedFields.first().rawValue)

        val encodedLinks = converters.fromSourceLinkList(links)
        val decodedLinks = converters.toSourceLinkList(encodedLinks)
        assertEquals(1, decodedLinks.size)
        assertEquals(42L, decodedLinks.first().rawContactId)

        assertTrue(converters.toContactFieldList(null).isEmpty())
        assertTrue(converters.toContactFieldList("not-valid-json").isEmpty())
        assertTrue(converters.toSourceLinkList("").isEmpty())
    }
}
