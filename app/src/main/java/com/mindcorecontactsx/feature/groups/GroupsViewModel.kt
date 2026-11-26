package com.mindcorecontactsx.feature.groups

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mindcorecontactsx.core.groups.ContactGroup
import com.mindcorecontactsx.core.groups.GroupManager
import com.mindcorecontactsx.core.model.Contact
import com.mindcorecontactsx.fixtures.SyntheticContactFixtures
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class GroupsUiState(
    val groups: List<ContactGroup> = GroupManager.defaultGroups,
    val selectedGroup: ContactGroup? = null,
    val contacts: List<Contact> = emptyList()
)

class GroupsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(GroupsUiState())
    val uiState: StateFlow<GroupsUiState> = _uiState.asStateFlow()

    init {
        selectGroup(GroupManager.defaultGroups.first())
    }

    fun selectGroup(group: ContactGroup) {
        viewModelScope.launch {
            val allContacts = SyntheticContactFixtures.getSyntheticContacts()
            val filtered = GroupManager.filterByGroup(allContacts, group)
            _uiState.value = _uiState.value.copy(
                selectedGroup = group,
                contacts = filtered
            )
        }
    }
}
