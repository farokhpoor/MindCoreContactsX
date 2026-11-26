package com.mindcorecontactsx.core.database

import android.content.Context
import com.mindcorecontactsx.core.model.Contact
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

/**
 * Repository delegating local [Contact] storage to Room ([ContactDatabase] and [ContactDao]).
 */
class ContactPersistenceRepository(context: Context) {

    private val contactDao: ContactDao = ContactDatabase.getInstance(context).contactDao()

    fun observeAll(): Flow<List<Contact>> = contactDao.observeAll()

    fun search(query: String): Flow<List<Contact>> = contactDao.search(query)

    suspend fun loadAll(): List<Contact> = withContext(Dispatchers.IO) {
        contactDao.getAll()
    }

    suspend fun getById(contactId: String): Contact? = withContext(Dispatchers.IO) {
        contactDao.getById(contactId)
    }

    suspend fun upsert(contact: Contact): List<Contact> = withContext(Dispatchers.IO) {
        contactDao.insert(contact)
        contactDao.getAll()
    }

    suspend fun update(contact: Contact): List<Contact> = withContext(Dispatchers.IO) {
        contactDao.update(contact)
        contactDao.getAll()
    }

    suspend fun delete(contactId: String): List<Contact> = withContext(Dispatchers.IO) {
        contactDao.deleteById(contactId)
        contactDao.getAll()
    }
}
