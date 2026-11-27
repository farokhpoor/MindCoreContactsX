package com.mindcorecontactsx.feature.contacts

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mindcorecontactsx.core.common.McxResult
import com.mindcorecontactsx.core.contactsprovider.ContactDraft
import com.mindcorecontactsx.core.contactsprovider.ContactDraftEditor
import com.mindcorecontactsx.core.contactsprovider.ContactSearchEngine
import com.mindcorecontactsx.core.contactsprovider.ContactsProviderReader
import com.mindcorecontactsx.core.database.ContactPersistenceRepository
import com.mindcorecontactsx.core.model.AccountSource
import com.mindcorecontactsx.core.model.Contact
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

data class ContactsUiState(
    val isLoading: Boolean = false,
    val contacts: List<Contact> = emptyList(),
    val searchQuery: String = "",
    val accounts: List<AccountSource> = emptyList(),
    val selectedAccountId: String? = null,
    val errorMessage: String? = null
)

class ContactsViewModel(application: Application) : AndroidViewModel(application) {

    private val reader = ContactsProviderReader(application)
    private val persistenceRepository = ContactPersistenceRepository(application)

    private val _uiState = MutableStateFlow(ContactsUiState())
    val uiState: StateFlow<ContactsUiState> = _uiState.asStateFlow()

    private val _allContacts = MutableStateFlow<List<Contact>>(emptyList())
    val allContacts: StateFlow<List<Contact>> = _allContacts.asStateFlow()

    private var providerContacts: List<Contact> = emptyList()
    private var persistedContacts: List<Contact> = emptyList()
    private val dismissedProviderIds = mutableSetOf<String>()

    init {
        observeRoomContacts()
        loadContacts()
    }

    private fun observeRoomContacts() {
        viewModelScope.launch {
            persistenceRepository.observeAll().collect { roomContacts ->
                persistedContacts = roomContacts
                refreshFilteredContacts()
            }
        }
    }

    private fun mergedContacts(): List<Contact> {
        val persistedIds = persistedContacts.map { it.id }.toSet()
        return persistedContacts + providerContacts.filterNot {
            it.id in persistedIds || it.id in dismissedProviderIds
        }
    }

    private fun refreshFilteredContacts() {
        val merged = mergedContacts()
        _allContacts.value = merged
        val filtered = ContactSearchEngine.search(
            merged,
            _uiState.value.searchQuery,
            _uiState.value.selectedAccountId
        )
        _uiState.value = _uiState.value.copy(contacts = filtered)
    }

    fun observeContactById(contactId: String): Flow<Contact?> {
        return allContacts.map { list -> list.firstOrNull { it.id == contactId } }
    }

    fun loadContacts() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            val accountsResult = reader.getAccountSources()
            val accounts = (accountsResult as? McxResult.Success)?.data ?: emptyList()

            when (val result = reader.readAllContacts()) {
                is McxResult.Success -> {
                    providerContacts = result.data
                    val merged = mergedContacts()
                    _allContacts.value = merged
                    val filtered = ContactSearchEngine.search(
                        merged,
                        _uiState.value.searchQuery,
                        _uiState.value.selectedAccountId
                    )
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        contacts = filtered,
                        accounts = accounts
                    )
                }
                is McxResult.Error -> {
                    val merged = mergedContacts()
                    _allContacts.value = merged
                    val filtered = ContactSearchEngine.search(
                        merged,
                        _uiState.value.searchQuery,
                        _uiState.value.selectedAccountId
                    )
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        contacts = filtered,
                        errorMessage = result.message
                    )
                }
                is McxResult.Loading -> {}
            }
        }
    }

    fun addContact(draft: ContactDraft) {
        viewModelScope.launch {
            val newContact = ContactDraftEditor.createContactFromDraft(draft)
            persistenceRepository.upsert(newContact)
        }
    }

    fun isPersistedContact(contactId: String): Boolean {
        return persistedContacts.any { it.id == contactId }
    }

    fun deleteContact(contact: Contact) {
        dismissedProviderIds.add(contact.id)
        val wasPersisted = persistedContacts.any { it.id == contact.id }
        persistedContacts = persistedContacts.filterNot { it.id == contact.id }
        refreshFilteredContacts()
        if (wasPersisted) {
            viewModelScope.launch {
                persistenceRepository.delete(contact.id)
            }
        }
    }

    fun restoreContact(contact: Contact, wasPersisted: Boolean) {
        dismissedProviderIds.remove(contact.id)
        if (wasPersisted) {
            viewModelScope.launch {
                persistenceRepository.upsert(contact)
            }
        } else {
            refreshFilteredContacts()
        }
    }

    fun onSearchQueryChanged(newQuery: String) {
        val filtered = ContactSearchEngine.search(mergedContacts(), newQuery, _uiState.value.selectedAccountId)
        _uiState.value = _uiState.value.copy(
            searchQuery = newQuery,
            contacts = filtered
        )
    }

    fun onAccountSelected(accountId: String?) {
        val filtered = ContactSearchEngine.search(mergedContacts(), _uiState.value.searchQuery, accountId)
        _uiState.value = _uiState.value.copy(
            selectedAccountId = accountId,
            contacts = filtered
        )
    }
}
