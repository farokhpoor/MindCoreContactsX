package com.mindcorecontactsx.feature.vault

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mindcorecontactsx.core.model.Contact
import com.mindcorecontactsx.core.vault.VaultManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class VaultUiState(
    val secretContacts: List<Contact> = emptyList(),
    val message: String? = null
)

class VaultViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(VaultUiState())
    val uiState: StateFlow<VaultUiState> = _uiState.asStateFlow()

    init {
        loadSecretContacts()
    }

    fun loadSecretContacts() {
        viewModelScope.launch {
            _uiState.value = VaultUiState(secretContacts = VaultManager.getVaultContacts())
        }
    }

    fun addSecretContact(name: String, phone: String) {
        viewModelScope.launch {
            if (name.isNotBlank() && phone.isNotBlank()) {
                VaultManager.addSecretContact(name, phone)
                _uiState.value = VaultUiState(
                    secretContacts = VaultManager.getVaultContacts(),
                    message = "مخاطب با موفقیت به صندوق خصوصی افزوده شد!"
                )
            }
        }
    }

    fun removeSecretContact(id: String) {
        viewModelScope.launch {
            VaultManager.removeSecretContact(id)
            _uiState.value = VaultUiState(
                secretContacts = VaultManager.getVaultContacts(),
                message = "مخاطب از صندوق خصوصی حذف شد."
            )
        }
    }
}
