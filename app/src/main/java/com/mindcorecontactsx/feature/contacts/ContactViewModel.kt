package com.mindcorecontactsx.feature.contacts

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mindcorecontactsx.core.common.PhoneUtils
import com.mindcorecontactsx.core.common.RtlUtils
import com.mindcorecontactsx.core.contactsprovider.ContactDraft
import com.mindcorecontactsx.core.contactsprovider.ContactDraftEditor
import com.mindcorecontactsx.core.contactsprovider.ContactSearchEngine
import com.mindcorecontactsx.core.database.ContactDao
import com.mindcorecontactsx.core.database.ContactDatabase
import com.mindcorecontactsx.core.model.Contact
import com.mindcorecontactsx.core.model.ContactField
import com.mindcorecontactsx.core.model.ContactMimeTypes
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

data class ContactUiState(
    val contacts: List<Contact> = emptyList(),
    val totalCount: Int = 0,
    val searchQuery: String = "",
    val selectedContact: Contact? = null,
    val isLoading: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null
)

/**
 * Exposes Room [ContactDao] operations to the Compose UI layer using Kotlin [Flow] and [StateFlow]
 * for reactive, lifecycle-aware contact list, search, and CRUD updates.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ContactViewModel(
    private val contactDao: ContactDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedContactId = MutableStateFlow<String?>(null)
    private val _isLoading = MutableStateFlow(false)
    private val _statusMessage = MutableStateFlow<String?>(null)
    private val _errorMessage = MutableStateFlow<String?>(null)

    /**
     * Direct Room Flow emitting all persisted contacts ordered by latest update.
     */
    val allContacts: Flow<List<Contact>> = contactDao.observeAll()

    /**
     * Reactive contact list filtered in real-time by name, phone number (including formatted
     * and Persian/Arabic digits), email, or notes whenever [searchQuery] or Room data changes.
     */
    val contacts: StateFlow<List<Contact>> = combine(
        allContacts,
        _searchQuery
    ) { all, query ->
        ContactSearchEngine.search(all, query)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = emptyList()
    )

    /**
     * Reactively exposes the currently selected contact synchronized with Room updates.
     */
    val selectedContact: StateFlow<Contact?> = combine(
        allContacts,
        _selectedContactId
    ) { list, selectedId ->
        if (selectedId == null) null else list.firstOrNull { it.id == selectedId }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = null
    )

    /**
     * Unified UI state combining reactive Room contacts, total count, search query, selection, and feedback.
     */
    val uiState: StateFlow<ContactUiState> = combine(
        contacts,
        allContacts,
        _searchQuery,
        selectedContact,
        combine(_isLoading, _statusMessage, _errorMessage) { loading, status, error ->
            Triple(loading, status, error)
        }
    ) { currentContacts, fullList, query, selected, statusTriple ->
        ContactUiState(
            contacts = currentContacts,
            totalCount = fullList.size,
            searchQuery = query,
            selectedContact = selected,
            isLoading = statusTriple.first,
            statusMessage = statusTriple.second,
            errorMessage = statusTriple.third
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = ContactUiState()
    )

    fun observeContactById(contactId: String): Flow<Contact?> {
        return allContacts.map { list -> list.firstOrNull { it.id == contactId } }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun selectContact(contact: Contact?) {
        _selectedContactId.value = contact?.id
    }

    fun insertContact(
        name: String,
        phone: String,
        email: String = "",
        notes: String = "",
        photoUri: String? = null
    ) {
        val trimmedName = name.trim()
        val trimmedPhone = phone.trim()
        val trimmedEmail = email.trim()
        val trimmedNotes = notes.trim()
        val cleanPhotoUri = photoUri?.trim()?.takeIf { it.isNotEmpty() }

        if (trimmedName.isBlank() && trimmedPhone.isBlank()) {
            _errorMessage.value = "نام یا شماره تلفن مخاطب نمی‌تواند خالی باشد."
            return
        }

        val id = UUID.randomUUID().toString()
        val contact = buildNormalizedContact(
            id = id,
            name = trimmedName.ifBlank { trimmedPhone },
            phone = trimmedPhone,
            email = trimmedEmail,
            notes = trimmedNotes,
            photoUri = cleanPhotoUri
        )
        insertContact(contact)
    }

    fun insertContact(contact: Contact) {
        viewModelScope.launch(ioDispatcher) {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                contactDao.insert(contact)
                _statusMessage.value = "مخاطب با موفقیت در پایگاه داده ذخیره شد."
            } catch (e: Exception) {
                _errorMessage.value = "خطا در ذخیره مخاطب: ${e.localizedMessage ?: "نامشخص"}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addContactFromDraft(draft: ContactDraft) {
        val contact = ContactDraftEditor.createContactFromDraft(draft)
        insertContact(contact)
    }

    fun updateContact(
        contactId: String,
        name: String,
        phone: String,
        email: String = "",
        notes: String = "",
        photoUri: String? = null
    ) {
        val trimmedName = name.trim()
        val trimmedPhone = phone.trim()
        val trimmedEmail = email.trim()
        val trimmedNotes = notes.trim()
        val cleanPhotoUri = photoUri?.trim()?.takeIf { it.isNotEmpty() }

        if (trimmedName.isBlank() && trimmedPhone.isBlank()) {
            _errorMessage.value = "نام یا شماره تلفن مخاطب نمی‌تواند خالی باشد."
            return
        }

        val updated = buildNormalizedContact(
            id = contactId,
            name = trimmedName.ifBlank { trimmedPhone },
            phone = trimmedPhone,
            email = trimmedEmail,
            notes = trimmedNotes,
            photoUri = cleanPhotoUri
        )
        updateContact(updated)
    }

    fun updateContactPreservingMetadata(
        original: Contact,
        name: String,
        phone: String,
        email: String = "",
        notes: String = "",
        photoUri: String? = null
    ) {
        val trimmedName = name.trim()
        val trimmedPhone = phone.trim()
        val trimmedEmail = email.trim()
        val trimmedNotes = notes.trim()
        val cleanPhotoUri = photoUri?.trim()?.takeIf { it.isNotEmpty() }

        if (trimmedName.isBlank() && trimmedPhone.isBlank()) {
            _errorMessage.value = "نام یا شماره تلفن مخاطب نمی‌تواند خالی باشد."
            return
        }

        val preservedExtraFields = original.fields.filter { field ->
            field.mimeType !in setOf(
                ContactMimeTypes.PHONE,
                ContactMimeTypes.EMAIL,
                ContactMimeTypes.NOTE,
                ContactMimeTypes.PHOTO
            )
        }
        val normalized = buildNormalizedContact(
            id = original.id,
            name = trimmedName.ifBlank { trimmedPhone },
            phone = trimmedPhone,
            email = trimmedEmail,
            notes = trimmedNotes,
            photoUri = cleanPhotoUri
        )
        updateContact(
            normalized.copy(
                fields = normalized.fields + preservedExtraFields,
                sourceLinks = original.sourceLinks
            )
        )
    }

    fun updateContact(contact: Contact) {
        viewModelScope.launch(ioDispatcher) {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val refreshed = contact.copy(updatedAt = System.currentTimeMillis())
                val existing = contactDao.getById(refreshed.id)
                if (existing != null) {
                    contactDao.update(refreshed)
                } else {
                    contactDao.insert(refreshed)
                }
                _statusMessage.value = "اطلاعات مخاطب به‌روزرسانی شد."
            } catch (e: Exception) {
                _errorMessage.value = "خطا در ویرایش مخاطب: ${e.localizedMessage ?: "نامشخص"}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateContactPhoto(contactId: String, photoUri: String?) {
        viewModelScope.launch(ioDispatcher) {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val cleanPhotoUri = photoUri?.trim()?.takeIf { it.isNotEmpty() }
                contactDao.updatePhotoUri(
                    contactId = contactId,
                    photoUri = cleanPhotoUri,
                    updatedAt = System.currentTimeMillis()
                )
                _statusMessage.value = if (cleanPhotoUri != null) {
                    "تصویر مخاطب ذخیره شد."
                } else {
                    "تصویر مخاطب حذف شد."
                }
            } catch (e: Exception) {
                _errorMessage.value = "خطا در ذخیره تصویر مخاطب: ${e.localizedMessage ?: "نامشخص"}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateContactPhoto(contact: Contact, photoUri: String?) {
        viewModelScope.launch(ioDispatcher) {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val cleanPhotoUri = photoUri?.trim()?.takeIf { it.isNotEmpty() }
                val existing = contactDao.getById(contact.id)
                if (existing != null) {
                    contactDao.updatePhotoUri(
                        contactId = contact.id,
                        photoUri = cleanPhotoUri,
                        updatedAt = System.currentTimeMillis()
                    )
                } else {
                    val updatedFields = contact.fields.filterNot { it.mimeType == ContactMimeTypes.PHOTO } +
                        if (cleanPhotoUri != null) {
                            listOf(
                                ContactField(
                                    contactId = contact.id,
                                    mimeType = ContactMimeTypes.PHOTO,
                                    rawValue = cleanPhotoUri,
                                    normalizedValue = cleanPhotoUri
                                )
                            )
                        } else {
                            emptyList()
                        }
                    contactDao.insert(
                        contact.copy(
                            name = contact.effectiveName,
                            phone = contact.primaryPhone.orEmpty(),
                            email = contact.primaryEmail.orEmpty(),
                            notes = contact.resolvedNotes,
                            fields = updatedFields,
                            photoUri = cleanPhotoUri,
                            updatedAt = System.currentTimeMillis()
                        )
                    )
                }
                _statusMessage.value = if (cleanPhotoUri != null) {
                    "تصویر مخاطب ذخیره شد."
                } else {
                    "تصویر مخاطب حذف شد."
                }
            } catch (e: Exception) {
                _errorMessage.value = "خطا در ذخیره تصویر مخاطب: ${e.localizedMessage ?: "نامشخص"}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteContact(contact: Contact) {
        viewModelScope.launch(ioDispatcher) {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                contactDao.delete(contact)
                if (_selectedContactId.value == contact.id) {
                    _selectedContactId.value = null
                }
                _statusMessage.value = "مخاطب از پایگاه داده حذف شد."
            } catch (e: Exception) {
                _errorMessage.value = "خطا در حذف مخاطب: ${e.localizedMessage ?: "نامشخص"}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteContactById(contactId: String) {
        viewModelScope.launch(ioDispatcher) {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                contactDao.deleteById(contactId)
                if (_selectedContactId.value == contactId) {
                    _selectedContactId.value = null
                }
                _statusMessage.value = "مخاطب حذف شد."
            } catch (e: Exception) {
                _errorMessage.value = "خطا در حذف مخاطب: ${e.localizedMessage ?: "نامشخص"}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearAllContacts() {
        viewModelScope.launch(ioDispatcher) {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                contactDao.clearAll()
                _selectedContactId.value = null
                _statusMessage.value = "همه مخاطبین محلی پاک شدند."
            } catch (e: Exception) {
                _errorMessage.value = "خطا در پاکسازی مخاطبین: ${e.localizedMessage ?: "نامشخص"}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearMessages() {
        _statusMessage.value = null
        _errorMessage.value = null
    }

    private fun buildNormalizedContact(
        id: String,
        name: String,
        phone: String,
        email: String,
        notes: String,
        photoUri: String? = null
    ): Contact {
        val fields = mutableListOf<ContactField>()
        if (phone.isNotBlank()) {
            fields.add(
                ContactField(
                    contactId = id,
                    mimeType = ContactMimeTypes.PHONE,
                    rawValue = phone,
                    normalizedValue = PhoneUtils.normalizePhoneNumber(phone),
                    isPrimary = true
                )
            )
        }
        if (email.isNotBlank()) {
            fields.add(
                ContactField(
                    contactId = id,
                    mimeType = ContactMimeTypes.EMAIL,
                    rawValue = email,
                    normalizedValue = email.lowercase(),
                    isPrimary = true
                )
            )
        }
        if (notes.isNotBlank()) {
            fields.add(
                ContactField(
                    contactId = id,
                    mimeType = ContactMimeTypes.NOTE,
                    rawValue = notes,
                    normalizedValue = RtlUtils.normalizePersianText(notes)
                )
            )
        }
        val cleanPhotoUri = photoUri?.trim()?.takeIf { it.isNotEmpty() }
        if (cleanPhotoUri != null) {
            fields.add(
                ContactField(
                    contactId = id,
                    mimeType = ContactMimeTypes.PHOTO,
                    rawValue = cleanPhotoUri,
                    normalizedValue = cleanPhotoUri
                )
            )
        }

        return Contact(
            name = name,
            phone = phone,
            email = email,
            notes = notes,
            id = id,
            displayName = name,
            normalizedName = RtlUtils.normalizePersianText(name),
            fields = fields,
            updatedAt = System.currentTimeMillis(),
            photoUri = cleanPhotoUri
        )
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory {
            val appContext = context.applicationContext
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(ContactViewModel::class.java)) {
                        val dao = ContactDatabase.getInstance(appContext).contactDao()
                        return ContactViewModel(dao) as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
                }
            }
        }
    }
}
