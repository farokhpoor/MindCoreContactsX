package com.mindcorecontactsx

import com.mindcorecontactsx.core.common.PhoneUtils
import com.mindcorecontactsx.core.common.RtlUtils
import com.mindcorecontactsx.fixtures.SyntheticContactFixtures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class P00InfrastructureUnitTest {

    @Test
    fun testPersianTextNormalization() {
        val rawPersian = "علی  محمّدی  -  ۰۹۱۲۳۴۵۶۷۸۹"
        val normalized = RtlUtils.normalizePersianText(rawPersian)
        assertTrue(normalized.contains("علی"))
        assertTrue(normalized.contains("محمدی"))
        assertTrue(normalized.contains("09123456789"))
    }

    @Test
    fun testPhoneNumberNormalization() {
        val rawIranianNumber = "۰۹۱۲-۳۴۵-۶۷۸۹"
        val normalized = PhoneUtils.normalizePhoneNumber(rawIranianNumber, "+98")
        assertEquals("+989123456789", normalized)
    }

    @Test
    fun testSyntheticContactFixtures() {
        val contacts = SyntheticContactFixtures.getSyntheticContacts()
        assertEquals(3, contacts.size)
        val contact1 = contacts.first()
        assertNotNull(contact1.primaryPhone)
        assertEquals("09123456789", contact1.primaryPhone)
    }
}
