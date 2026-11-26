package com.mindcorecontactsx.feature.health

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mindcorecontactsx.core.health.HealthEngine
import com.mindcorecontactsx.core.health.HealthReport
import com.mindcorecontactsx.fixtures.SyntheticContactFixtures
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HealthUiState(
    val isLoading: Boolean = false,
    val report: HealthReport = HealthReport(100, 0, 0, 0, emptyList(), 0),
    val message: String? = null
)

class HealthViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(HealthUiState())
    val uiState: StateFlow<HealthUiState> = _uiState.asStateFlow()

    init {
        loadReport()
    }

    fun loadReport() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val contacts = SyntheticContactFixtures.getSyntheticContacts()
            val report = HealthEngine.analyzeHealth(contacts)
            _uiState.value = HealthUiState(isLoading = false, report = report)
        }
    }

    fun fixAllSanitization() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val contacts = SyntheticContactFixtures.getSyntheticContacts()
            val sanitized = contacts.map { HealthEngine.sanitizeContact(it) }
            val newReport = HealthEngine.analyzeHealth(sanitized)
            _uiState.value = HealthUiState(
                isLoading = false,
                report = newReport,
                message = "تمام نام‌ها و شماره‌ها با موفقیت استانداردسازی شدند!"
            )
        }
    }
}
