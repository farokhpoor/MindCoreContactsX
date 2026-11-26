package com.mindcorecontactsx.feature.backup

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mindcorecontactsx.core.backup.BackupEngine
import com.mindcorecontactsx.core.backup.RestoreEngine
import com.mindcorecontactsx.core.common.McxResult
import com.mindcorecontactsx.core.contactsprovider.ContactsProviderReader
import com.mindcorecontactsx.core.contactsprovider.SafeGuardGate
import com.mindcorecontactsx.core.model.Contact
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BackupUiState(
    val isProcessing: Boolean = false,
    val lastBackupBytes: ByteArray? = null,
    val restoredContacts: List<Contact>? = null,
    val isSafeGuardActive: Boolean = true,
    val message: String? = null
)

class BackupViewModel(application: Application) : AndroidViewModel(application) {

    private val reader = ContactsProviderReader(application)

    private val _uiState = MutableStateFlow(BackupUiState())
    val uiState: StateFlow<BackupUiState> = _uiState.asStateFlow()

    fun createEncryptedBackup(password: String) {
        if (password.length < 6) {
            _uiState.value = _uiState.value.copy(message = "رمز عبور باید حداقل ۶ کاراکتر باشد")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isProcessing = true, message = null)

            val contactsResult = reader.readAllContacts()
            val contacts = (contactsResult as? McxResult.Success)?.data ?: emptyList()

            when (val backupResult = BackupEngine.createEncryptedBackup(contacts, password.toCharArray())) {
                is McxResult.Success -> {
                    val bytes = backupResult.data
                    SafeGuardGate.setBackupVerified(true)
                    _uiState.value = _uiState.value.copy(
                        isProcessing = false,
                        lastBackupBytes = bytes,
                        message = "بک‌آپ رمزنگاری‌شده .mcxbak با موفقیت ایجاد شد (${bytes.size} بایت)"
                    )
                }
                is McxResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isProcessing = false,
                        message = backupResult.message
                    )
                }
                is McxResult.Loading -> {}
            }
        }
    }

    fun restoreBackup(password: String) {
        val bytes = _uiState.value.lastBackupBytes
        if (bytes == null) {
            _uiState.value = _uiState.value.copy(message = "ابتدا یک بک‌آپ ایجاد یا بارگذاری کنید")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isProcessing = true, message = null)

            when (val restoreResult = RestoreEngine.decryptAndRestoreBackup(bytes, password.toCharArray())) {
                is McxResult.Success -> {
                    val contacts = restoreResult.data
                    _uiState.value = _uiState.value.copy(
                        isProcessing = false,
                        restoredContacts = contacts,
                        message = "بک‌آپ با موفقیت رمزگشایی و اعتبارسنجی شد (${contacts.size} مخاطب)"
                    )
                }
                is McxResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isProcessing = false,
                        message = restoreResult.message
                    )
                }
                is McxResult.Loading -> {}
            }
        }
    }
}
