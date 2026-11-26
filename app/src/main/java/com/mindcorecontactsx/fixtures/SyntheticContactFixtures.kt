package com.mindcorecontactsx.fixtures

import com.mindcorecontactsx.core.model.AccountSource
import com.mindcorecontactsx.core.model.Contact
import com.mindcorecontactsx.core.model.ContactField
import com.mindcorecontactsx.core.model.ContactMimeTypes
import com.mindcorecontactsx.core.model.SourceLink
import java.util.UUID

object SyntheticContactFixtures {

    val ACCOUNT_GOOGLE = AccountSource(
        id = "acc_google_1",
        accountName = "farshid.user@gmail.com",
        accountType = "com.google",
        isWritable = true
    )

    val ACCOUNT_SIM = AccountSource(
        id = "acc_sim_1",
        accountName = "SIM 1",
        accountType = "com.android.sim",
        isWritable = true
    )

    val ACCOUNT_LOCAL = AccountSource(
        id = "acc_local_1",
        accountName = "Local Device",
        accountType = "com.mindcorecontactsx.local",
        isWritable = true
    )

    fun getSyntheticContacts(): List<Contact> {
        val c1Id = UUID.randomUUID().toString()
        val c2Id = UUID.randomUUID().toString()
        val c3Id = UUID.randomUUID().toString()

        val contact1 = Contact(
            id = c1Id,
            displayName = "رضا فرخ‌پور",
            normalizedName = "رضا فرخ پور",
            fields = listOf(
                ContactField(
                    contactId = c1Id,
                    mimeType = ContactMimeTypes.PHONE,
                    rawValue = "09123456789",
                    normalizedValue = "+989123456789",
                    label = "همراه",
                    isPrimary = true
                ),
                ContactField(
                    contactId = c1Id,
                    mimeType = ContactMimeTypes.EMAIL,
                    rawValue = "reza.farokhpoor@example.ir",
                    normalizedValue = "reza.farokhpoor@example.ir",
                    label = "کاری"
                )
            ),
            sourceLinks = listOf(
                SourceLink(
                    contactId = c1Id,
                    sourceId = ACCOUNT_GOOGLE.id,
                    rawContactId = 101L,
                    lookupKey = "101i1"
                )
            )
        )

        val contact2 = Contact(
            id = c2Id,
            displayName = "علی محمدی",
            normalizedName = "علی محمدی",
            fields = listOf(
                ContactField(
                    contactId = c2Id,
                    mimeType = ContactMimeTypes.PHONE,
                    rawValue = "+98 912 987 6543",
                    normalizedValue = "+989129876543",
                    label = "موبایل",
                    isPrimary = true
                ),
                ContactField(
                    contactId = c2Id,
                    mimeType = ContactMimeTypes.PHONE,
                    rawValue = "02188884444",
                    normalizedValue = "+982188884444",
                    label = "منزل"
                )
            ),
            sourceLinks = listOf(
                SourceLink(
                    contactId = c2Id,
                    sourceId = ACCOUNT_SIM.id,
                    rawContactId = 102L,
                    lookupKey = "102i2"
                )
            )
        )

        val contact3 = Contact(
            id = c3Id,
            displayName = "Sarah Connor",
            normalizedName = "sarah connor",
            fields = listOf(
                ContactField(
                    contactId = c3Id,
                    mimeType = ContactMimeTypes.PHONE,
                    rawValue = "+1-555-0199",
                    normalizedValue = "+15550199",
                    label = "Work",
                    isPrimary = true
                ),
                ContactField(
                    contactId = c3Id,
                    mimeType = ContactMimeTypes.EMAIL,
                    rawValue = "sarah.c@cyberdyne.org",
                    normalizedValue = "sarah.c@cyberdyne.org",
                    label = "Personal"
                )
            ),
            sourceLinks = listOf(
                SourceLink(
                    contactId = c3Id,
                    sourceId = ACCOUNT_LOCAL.id,
                    rawContactId = 103L,
                    lookupKey = "103i3"
                )
            )
        )

        return listOf(contact1, contact2, contact3)
    }
}
