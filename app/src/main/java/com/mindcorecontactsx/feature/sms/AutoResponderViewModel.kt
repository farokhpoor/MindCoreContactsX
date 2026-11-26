package com.mindcorecontactsx.feature.sms

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AutoResponderUiState(
    val isEnabled: Boolean = false,
    val responseText: String = "سلام، در حال حاضر قادر به پاسخگویی نیستم. پیام شما دریافت شد.",
    val respondOnlyToContacts: Boolean = true,
    val logs: String = ""
)

class AutoResponderViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("mcx_auto_responder", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(AutoResponderUiState())
    val uiState: StateFlow<AutoResponderUiState> = _uiState.asStateFlow()

    init {
        loadSettings()
    }

    fun loadSettings() {
        val isEnabled = prefs.getBoolean("is_enabled", false)
        val text = prefs.getString("response_text", "سلام، در حال حاضر قادر به پاسخگویی نیستم. پیام شما دریافت شد.")
            ?: "سلام، در حال حاضر قادر به پاسخگویی نیستم. پیام شما دریافت شد."
        val onlyContacts = prefs.getBoolean("only_contacts", true)
        val logs = prefs.getString("history_log", "هیچ پاسخ خودکاری تا کنون ثبت نشده است.") ?: ""

        _uiState.value = AutoResponderUiState(
            isEnabled = isEnabled,
            responseText = text,
            respondOnlyToContacts = onlyContacts,
            logs = logs
        )
    }

    fun toggleEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("is_enabled", enabled).apply()
        _uiState.value = _uiState.value.copy(isEnabled = enabled)
    }

    fun updateResponseText(text: String) {
        prefs.edit().putString("response_text", text).apply()
        _uiState.value = _uiState.value.copy(responseText = text)
    }

    fun toggleOnlyContacts(onlyContacts: Boolean) {
        prefs.edit().putBoolean("only_contacts", onlyContacts).apply()
        _uiState.value = _uiState.value.copy(respondOnlyToContacts = onlyContacts)
    }
}
