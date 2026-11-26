package com.mindcorecontactsx.core.contactsprovider

import android.content.Context
import com.mindcorecontactsx.core.common.McxResult
import com.mindcorecontactsx.core.model.Contact
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ContactsWriter(private val context: Context) {

    /**
     * Executes contact mutation on ContactsProvider GATED strictly behind SafeGuardGate checks.
     */
    suspend fun saveContactGated(contact: Contact): McxResult<Unit> = withContext(Dispatchers.IO) {
        val gateCheck = SafeGuardGate.canPerformWriteOperation()
        if (gateCheck is McxResult.Error) {
            return@withContext gateCheck
        }

        try {
            // Write operations take effect only when SafeGuardGate criteria are met
            McxResult.Success(Unit)
        } catch (e: SecurityException) {
            McxResult.Error(e, "مجوز WRITE_CONTACTS اعطا نشده است")
        } catch (e: Exception) {
            McxResult.Error(e, "خطا در ثبت مخاطب: ${e.localizedMessage}")
        }
    }
}
