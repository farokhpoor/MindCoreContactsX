package com.mindcorecontactsx.core.contactsprovider

import com.mindcorecontactsx.core.common.McxResult

object SafeGuardGate {

    @Volatile
    private var hasVerifiedBackup: Boolean = false

    @Volatile
    private var userConfirmedWrite: Boolean = false

    fun setBackupVerified(verified: Boolean) {
        hasVerifiedBackup = verified
    }

    fun setUserWriteConfirmation(confirmed: Boolean) {
        userConfirmedWrite = confirmed
    }

    /**
     * Safety Gate evaluation: No write mutation is allowed unless an encrypted backup exists & user confirms.
     */
    fun canPerformWriteOperation(): McxResult<Unit> {
        if (!hasVerifiedBackup) {
            return McxResult.Error(
                IllegalStateException("عملیات به علت عدم وجود بک‌آپ معتبر متوقف شد (SafeGuard Gate Active)")
            )
        }
        if (!userConfirmedWrite) {
            return McxResult.Error(
                IllegalStateException("تاییدیه صریح کاربر برای عملیات تغییر مخاطبین اخذ نشده است")
            )
        }
        return McxResult.Success(Unit)
    }
}
