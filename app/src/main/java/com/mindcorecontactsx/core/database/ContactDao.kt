package com.mindcorecontactsx.core.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mindcorecontactsx.core.model.Contact
import kotlinx.coroutines.flow.Flow

/**
 * Room Data Access Object providing parameterized CRUD, reactive Flow observation,
 * and search operations for local [Contact] records.
 */
@Dao
interface ContactDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(contact: Contact)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(contacts: List<Contact>)

    @Update
    suspend fun update(contact: Contact)

    @Query("UPDATE contacts SET photoUri = :photoUri, updatedAt = :updatedAt WHERE id = :contactId")
    suspend fun updatePhotoUri(
        contactId: String,
        photoUri: String?,
        updatedAt: Long = System.currentTimeMillis()
    )

    @Delete
    suspend fun delete(contact: Contact)

    @Query("DELETE FROM contacts WHERE id = :contactId")
    suspend fun deleteById(contactId: String)

    @Query("DELETE FROM contacts")
    suspend fun clearAll()

    @Query("SELECT * FROM contacts ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<Contact>>

    @Query("SELECT * FROM contacts ORDER BY updatedAt DESC")
    suspend fun getAll(): List<Contact>

    @Query("SELECT * FROM contacts WHERE id = :contactId LIMIT 1")
    suspend fun getById(contactId: String): Contact?

    @Query(
        """
        SELECT * FROM contacts
        WHERE name LIKE '%' || :query || '%'
           OR displayName LIKE '%' || :query || '%'
           OR phone LIKE '%' || :query || '%'
           OR email LIKE '%' || :query || '%'
           OR notes LIKE '%' || :query || '%'
        ORDER BY updatedAt DESC
        """
    )
    fun search(query: String): Flow<List<Contact>>

    @Query("SELECT COUNT(*) FROM contacts")
    suspend fun count(): Int
}
