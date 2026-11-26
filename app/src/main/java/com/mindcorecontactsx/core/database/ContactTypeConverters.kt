package com.mindcorecontactsx.core.database

import androidx.room.TypeConverter
import com.mindcorecontactsx.core.model.ContactField
import com.mindcorecontactsx.core.model.SourceLink
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Room TypeConverters serializing nested [ContactField] and [SourceLink] collections
 * for local SQLite storage in [ContactDatabase].
 */
class ContactTypeConverters {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @TypeConverter
    fun fromContactFieldList(fields: List<ContactField>?): String {
        return json.encodeToString(fields ?: emptyList())
    }

    @TypeConverter
    fun toContactFieldList(rawJson: String?): List<ContactField> {
        if (rawJson.isNullOrBlank()) return emptyList()
        return try {
            json.decodeFromString<List<ContactField>>(rawJson)
        } catch (_: Exception) {
            emptyList()
        }
    }

    @TypeConverter
    fun fromSourceLinkList(links: List<SourceLink>?): String {
        return json.encodeToString(links ?: emptyList())
    }

    @TypeConverter
    fun toSourceLinkList(rawJson: String?): List<SourceLink> {
        if (rawJson.isNullOrBlank()) return emptyList()
        return try {
            json.decodeFromString<List<SourceLink>>(rawJson)
        } catch (_: Exception) {
            emptyList()
        }
    }
}
