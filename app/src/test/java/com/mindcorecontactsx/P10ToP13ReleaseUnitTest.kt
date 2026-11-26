package com.mindcorecontactsx

import com.mindcorecontactsx.core.ai.LocalSmartAssistant
import com.mindcorecontactsx.core.ocr.OccasionScannerEngine
import com.mindcorecontactsx.fixtures.SyntheticContactFixtures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class P10ToP13ReleaseUnitTest {

    @Test
    fun testOccasionScannerAndQrParsing() {
        val contacts = SyntheticContactFixtures.getSyntheticContacts()
        val occasions = OccasionScannerEngine.scanOccasions(contacts)
        assertNotNull(occasions)
        assertTrue(occasions.isNotEmpty())

        val qrContent = "FN:علی محمدی\nTEL:+989129876543"
        val parsed = OccasionScannerEngine.parseQrBusinessCard(qrContent)
        assertNotNull(parsed)
        assertEquals("علی محمدی", parsed?.first)
        assertEquals("+989129876543", parsed?.second)
    }

    @Test
    fun testLocalSmartAssistantInsights() {
        val contacts = SyntheticContactFixtures.getSyntheticContacts()
        val insights = LocalSmartAssistant.generateLocalInsights(contacts)
        assertNotNull(insights)
        assertTrue(insights.isNotEmpty())
    }
}
