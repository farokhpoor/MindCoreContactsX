package com.mindcorecontactsx

import com.mindcorecontactsx.core.groups.GroupManager
import com.mindcorecontactsx.core.health.HealthEngine
import com.mindcorecontactsx.core.importexport.ImportExportEngine
import com.mindcorecontactsx.core.messaging.MessageTemplateEngine
import com.mindcorecontactsx.core.vault.VaultManager
import com.mindcorecontactsx.fixtures.SyntheticContactFixtures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class P03ToP10PhasesUnitTest {

    @Test
    fun testHealthEngineAnalysisAndSanitization() {
        val contacts = SyntheticContactFixtures.getSyntheticContacts()
        val report = HealthEngine.analyzeHealth(contacts)
        assertNotNull(report)
        assertTrue(report.score in 0..100)
        assertEquals(3, report.totalContacts)

        val firstContact = contacts.first()
        val sanitized = HealthEngine.sanitizeContact(firstContact)
        assertEquals(com.mindcorecontactsx.core.common.RtlUtils.normalizePersianText(firstContact.displayName), sanitized.displayName)
    }

    @Test
    fun testImportExportEngineVcfAndCsvAndJson() {
        val contacts = SyntheticContactFixtures.getSyntheticContacts()
        val vcf = ImportExportEngine.exportToVcf(contacts)
        assertTrue(vcf.contains("BEGIN:VCARD"))
        assertTrue(vcf.contains("FN:رضا فرخ‌پور"))

        val csv = ImportExportEngine.exportToCsv(contacts)
        assertTrue(csv.startsWith("\uFEFF")) // UTF-8 BOM
        assertTrue(csv.contains("DisplayName,PhoneNumber,Email"))

        val json = ImportExportEngine.exportToJson(contacts)
        assertTrue(json.contains("رضا فرخ‌پور"))

        val parsedVcf = ImportExportEngine.parseVcf(vcf)
        assertTrue(parsedVcf.isNotEmpty())
    }

    @Test
    fun testGroupManagerFiltering() {
        val contacts = SyntheticContactFixtures.getSyntheticContacts()
        val hamrahGroup = GroupManager.defaultGroups.first { it.id == "g4" }
        val filtered = GroupManager.filterByGroup(contacts, hamrahGroup)
        assertNotNull(filtered)
    }

    @Test
    fun testMessageTemplateEngineFormatting() {
        val contact = SyntheticContactFixtures.getSyntheticContacts().first()
        val formatted = MessageTemplateEngine.formatMessage("سلام {نام} عزیز با شماره {شماره}", contact)
        assertTrue(formatted.contains("رضا فرخ‌پور"))
        assertTrue(formatted.contains("09123456789"))
    }

    @Test
    fun testVaultManagerAddAndRemoveSecretContact() {
        val initialCount = VaultManager.getVaultContacts().size
        VaultManager.addSecretContact("مخاطب محرمانه 테스트", "09999999999")
        assertEquals(initialCount + 1, VaultManager.getVaultContacts().size)

        val added = VaultManager.getVaultContacts().last()
        assertEquals("مخاطب محرمانه 테스트", added.displayName)

        VaultManager.removeSecretContact(added.id)
        assertEquals(initialCount, VaultManager.getVaultContacts().size)
    }
}
