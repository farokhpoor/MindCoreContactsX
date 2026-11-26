package com.mindcorecontactsx

import com.mindcorecontactsx.core.database.ContactDao
import com.mindcorecontactsx.core.model.Contact
import com.mindcorecontactsx.feature.contacts.ContactViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ContactViewModelUnitTest {

    private val mainDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(mainDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class FakeContactDao : ContactDao {
        private val store = MutableStateFlow<List<Contact>>(emptyList())

        override suspend fun insert(contact: Contact) {
            store.value = listOf(contact) + store.value.filterNot { it.id == contact.id }
        }

        override suspend fun insertAll(contacts: List<Contact>) {
            val incomingIds = contacts.map { it.id }.toSet()
            store.value = contacts + store.value.filterNot { it.id in incomingIds }
        }

        override suspend fun update(contact: Contact) {
            store.value = store.value.map { if (it.id == contact.id) contact else it }
        }

        override suspend fun delete(contact: Contact) {
            store.value = store.value.filterNot { it.id == contact.id }
        }

        override suspend fun deleteById(contactId: String) {
            store.value = store.value.filterNot { it.id == contactId }
        }

        override suspend fun clearAll() {
            store.value = emptyList()
        }

        override fun observeAll(): Flow<List<Contact>> = store

        override suspend fun getAll(): List<Contact> = store.value

        override suspend fun getById(contactId: String): Contact? =
            store.value.firstOrNull { it.id == contactId }

        override fun search(query: String): Flow<List<Contact>> = store.map { list ->
            val q = query.lowercase()
            list.filter { c ->
                c.name.lowercase().contains(q) ||
                    c.displayName.lowercase().contains(q) ||
                    c.phone.lowercase().contains(q) ||
                    c.email.lowercase().contains(q) ||
                    c.notes.lowercase().contains(q)
            }
        }

        override suspend fun count(): Int = store.value.size
    }

    @Test
    fun testReactiveCrudAndSearchViaFlow() = runTest(mainDispatcher) {
        val fakeDao = FakeContactDao()
        val viewModel = ContactViewModel(fakeDao, mainDispatcher)

        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        viewModel.insertContact(
            name = "Mina Rostami",
            phone = "09121112233",
            email = "mina@example.com",
            notes = "Android Architect"
        )
        viewModel.insertContact(
            name = "Kaveh Rahimi",
            phone = "09359998877",
            email = "kaveh@example.com",
            notes = "Backend Engineer"
        )
        advanceUntilIdle()

        assertEquals(2, viewModel.contacts.value.size)

        // Reactive search by notes field
        viewModel.onSearchQueryChanged("Architect")
        advanceUntilIdle()
        assertEquals(1, viewModel.contacts.value.size)
        assertEquals("Mina Rostami", viewModel.contacts.value.first().name)

        // Clear search and update contact
        viewModel.onSearchQueryChanged("")
        advanceUntilIdle()
        val mina = viewModel.contacts.value.first { it.name == "Mina Rostami" }
        viewModel.selectContact(mina)
        advanceUntilIdle()
        assertEquals(mina.id, viewModel.selectedContact.value?.id)

        viewModel.updateContact(
            contactId = mina.id,
            name = "Mina Rostami",
            phone = "09121112233",
            email = "mina.updated@example.com",
            notes = "Principal Architect"
        )
        advanceUntilIdle()

        val updated = viewModel.observeContactById(mina.id).first()
        assertNotNull(updated)
        assertEquals("mina.updated@example.com", updated?.email)
        assertEquals("Principal Architect", updated?.notes)

        // Delete selected contact and verify selection clears reactively
        viewModel.deleteContactById(mina.id)
        advanceUntilIdle()

        assertEquals(1, viewModel.contacts.value.size)
        assertNull(viewModel.selectedContact.value)

        collectJob.cancel()
    }

    @Test
    fun testValidationRejectsBlankNameAndPhone() = runTest(mainDispatcher) {
        val fakeDao = FakeContactDao()
        val viewModel = ContactViewModel(fakeDao, mainDispatcher)

        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        viewModel.insertContact(name = "   ", phone = "  ", email = "a@b.com", notes = "Note")
        advanceUntilIdle()

        assertTrue(viewModel.contacts.value.isEmpty())
        assertNotNull(viewModel.uiState.value.errorMessage)

        collectJob.cancel()
    }
}
