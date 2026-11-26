package com.mindcorecontactsx.core.database

import android.content.Context
import com.mindcorecontactsx.core.model.Contact
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

/**
 * Local JSON persistence repository for [Contact] records (name, phone, email, notes, metadata)
 * stored inside the app's private files directory using atomic file replacement.
 */
class ContactPersistenceRepository(context: Context) {

    private val storageFile = File(context.applicationContext.filesDir, "persisted_contacts.json")
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    suspend fun loadAll(): List<Contact> = withContext(Dispatchers.IO) {
        if (!storageFile.exists()) return@withContext emptyList()
        return@withContext try {
            val content = storageFile.readText(Charsets.UTF_8)
            if (content.isBlank()) emptyList() else json.decodeFromString<List<Contact>>(content)
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun upsert(contact: Contact): List<Contact> = withContext(Dispatchers.IO) {
        val current = loadAll().toMutableList()
        val existingIdx = current.indexOfFirst { it.id == contact.id }
        if (existingIdx >= 0) {
            current[existingIdx] = contact
        } else {
            current.add(0, contact)
        }
        writeAtomically(current)
        current
    }

    suspend fun delete(contactId: String): List<Contact> = withContext(Dispatchers.IO) {
        val updated = loadAll().filterNot { it.id == contactId }
        writeAtomically(updated)
        updated
    }

    private fun writeAtomically(contacts: List<Contact>) {
        val tmpFile = File(storageFile.parentFile, "${storageFile.name}.tmp")
        tmpFile.writeText(json.encodeToString(contacts), Charsets.UTF_8)
        if (!tmpFile.renameTo(storageFile)) {
            storageFile.writeText(tmpFile.readText(Charsets.UTF_8), Charsets.UTF_8)
            tmpFile.delete()
        }
    }
}
