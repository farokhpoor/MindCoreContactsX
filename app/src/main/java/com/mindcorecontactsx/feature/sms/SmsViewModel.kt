package com.mindcorecontactsx.feature.sms

import android.content.Context
import android.telephony.SmsManager
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mindcorecontactsx.core.messaging.MessageTemplate
import com.mindcorecontactsx.core.messaging.MessageTemplateEngine
import com.mindcorecontactsx.core.model.Contact
import com.mindcorecontactsx.fixtures.SyntheticContactFixtures
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SmsUiState(
    val recipientPhone: String = "",
    val recipientName: String = "",
    val messageText: String = "",
    val templates: List<MessageTemplate> = MessageTemplateEngine.defaultTemplates,
    val contacts: List<Contact> = emptyList(),
    val isSending: Boolean = false,
    val statusMessage: String? = null
)

class SmsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(SmsUiState())
    val uiState: StateFlow<SmsUiState> = _uiState.asStateFlow()

    init {
        loadContacts()
    }

    fun loadContacts() {
        viewModelScope.launch {
            val list = SyntheticContactFixtures.getSyntheticContacts()
            _uiState.value = _uiState.value.copy(contacts = list)
        }
    }

    fun setRecipient(phone: String, name: String) {
        _uiState.value = _uiState.value.copy(
            recipientPhone = phone,
            recipientName = name
        )
    }

    fun onMessageTextChanged(text: String) {
        _uiState.value = _uiState.value.copy(messageText = text)
    }

    fun applyTemplate(template: MessageTemplate) {
        val dummyContact = Contact(displayName = _uiState.value.recipientName.ifBlank { "مخاطب" })
        val formatted = MessageTemplateEngine.formatMessage(template.templateBody, dummyContact)
        _uiState.value = _uiState.value.copy(messageText = formatted)
    }

    fun sendSmsDirect(context: Context) {
        val phone = _uiState.value.recipientPhone
        val message = _uiState.value.messageText

        if (phone.isBlank() || message.isBlank()) {
            Toast.makeText(context, "لطفاً شماره گیرنده و متن پیام را وارد کنید", Toast.LENGTH_SHORT).show()
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSending = true)
            try {
                val smsManager: SmsManager = context.getSystemService(SmsManager::class.java)
                smsManager.sendTextMessage(phone, null, message, null, null)
                _uiState.value = _uiState.value.copy(
                    isSending = false,
                    statusMessage = "پیامک با موفقیت به $phone ارسال شد!"
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSending = false,
                    statusMessage = "خطا در ارسال پیامک: ${e.localizedMessage}"
                )
            }
        }
    }
}
