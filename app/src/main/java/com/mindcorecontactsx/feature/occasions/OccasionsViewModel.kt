package com.mindcorecontactsx.feature.occasions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mindcorecontactsx.core.ai.LocalSmartAssistant
import com.mindcorecontactsx.core.ai.SmartInsight
import com.mindcorecontactsx.core.ocr.OccasionEvent
import com.mindcorecontactsx.core.ocr.OccasionScannerEngine
import com.mindcorecontactsx.fixtures.SyntheticContactFixtures
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class OccasionsUiState(
    val occasions: List<OccasionEvent> = emptyList(),
    val insights: List<SmartInsight> = emptyList(),
    val qrScanResult: String? = null
)

class OccasionsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(OccasionsUiState())
    val uiState: StateFlow<OccasionsUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            val contacts = SyntheticContactFixtures.getSyntheticContacts()
            val occasions = OccasionScannerEngine.scanOccasions(contacts)
            val insights = LocalSmartAssistant.generateLocalInsights(contacts)
            _uiState.value = OccasionsUiState(
                occasions = occasions,
                insights = insights
            )
        }
    }

    fun parseBusinessCardQr(qrContent: String) {
        val parsed = OccasionScannerEngine.parseQrBusinessCard(qrContent)
        parsed?.let { (name, phone) ->
            _uiState.value = _uiState.value.copy(
                qrScanResult = "مخاطب اسکن شده: $name ($phone)"
            )
        }
    }
}
