package com.mindcorecontactsx

import com.mindcorecontactsx.core.contactsprovider.ContactDraft
import com.mindcorecontactsx.core.contactsprovider.ContactDraftEditor
import com.mindcorecontactsx.core.contactsprovider.ContactSearchEngine
import com.mindcorecontactsx.fixtures.SyntheticContactFixtures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class P01ContactsUnitTest {

    @Test
    fun testSearchByPersianName() {
        val contacts = SyntheticContactFixtures.getSyntheticContacts()
        val searchResults = ContactSearchEngine.search(contacts, "فرخ پور")
        assertEquals(1, searchResults.size)
        assertEquals("رضا فرخ‌پور", searchResults.first().displayName)
    }

    @Test
    fun testSearchByPhoneNumber() {
        val contacts = SyntheticContactFixtures.getSyntheticContacts()
        val searchResults = ContactSearchEngine.search(contacts, "0912987")
        assertEquals(1, searchResults.size)
        assertEquals("علی محمدی", searchResults.first().displayName)
    }

    @Test
    fun testSearchEmptyQueryReturnsAll() {
        val contacts = SyntheticContactFixtures.getSyntheticContacts()
        val searchResults = ContactSearchEngine.search(contacts, "")
        assertEquals(3, searchResults.size)
    }

    @Test
    fun testValidateDraftSuccess() {
        val draft = ContactDraft(
            displayName = "حسین رضایی",
            primaryPhone = "09351234567",
            email = "hosein@example.ir"
        )

        val validation = ContactDraftEditor.validateDraft(draft)
        assertTrue(validation.isSuccess)

        val contact = ContactDraftEditor.createContactFromDraft(draft)
        assertEquals("حسین رضایی", contact.displayName)
        assertEquals("09351234567", contact.primaryPhone)
        assertEquals("+989351234567", contact.phoneNumbers.first().normalizedValue)
    }

    @Test
    fun testValidateDraftEmptyNameFails() {
        val draft = ContactDraft(displayName = "")
        val validation = ContactDraftEditor.validateDraft(draft)
        assertFalse(validation.isSuccess)
    }
}
