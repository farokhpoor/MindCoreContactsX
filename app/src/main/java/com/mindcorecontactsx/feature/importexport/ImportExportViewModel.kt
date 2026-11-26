package com.mindcorecontactsx.feature.importexport

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mindcorecontactsx.core.importexport.ImportExportEngine
import com.mindcorecontactsx.fixtures.SyntheticContactFixtures
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ImportExportUiState(
    val isExporting: Boolean = false,
    val exportedData: String? = null,
    val exportType: String? = null,
    val message: String? = null
)

class ImportExportViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ImportExportUiState())
    val uiState: StateFlow<ImportExportUiState> = _uiState.asStateFlow()

    fun exportVcf() {
        viewModelScope.launch {
            val contacts = SyntheticContactFixtures.getSyntheticContacts()
            val vcf = ImportExportEngine.exportToVcf(contacts)
            _uiState.value = ImportExportUiState(
                exportedData = vcf,
                exportType = "VCF",
                message = "فایل VCF با موفقیت تولید شد (${contacts.size} مخاطب)"
            )
        }
    }

    fun exportCsv() {
        viewModelScope.launch {
            val contacts = SyntheticContactFixtures.getSyntheticContacts()
            val csv = ImportExportEngine.exportToCsv(contacts)
            _uiState.value = ImportExportUiState(
                exportedData = csv,
                exportType = "CSV (Excel)",
                message = "فایل اکسل/CSV ایمن با UTF-8 BOM تولید شد!"
            )
        }
    }

    fun exportJson() {
        viewModelScope.launch {
            val contacts = SyntheticContactFixtures.getSyntheticContacts()
            val json = ImportExportEngine.exportToJson(contacts)
            _uiState.value = ImportExportUiState(
                exportedData = json,
                exportType = "JSON",
                message = "فایل JSON استاندارد تولید شد!"
            )
        }
    }
}
