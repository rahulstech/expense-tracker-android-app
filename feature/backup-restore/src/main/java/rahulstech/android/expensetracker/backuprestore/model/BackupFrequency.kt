package rahulstech.android.expensetracker.backuprestore.model

import androidx.annotation.StringRes
import rahulstech.android.expensetracker.backuprestore.R

enum class BackupFrequency {
    NEVER,
    DAILY,
    WEEKLY,
    ;

    @get:StringRes
    val label: Int
        get() = when(this) {
            NEVER -> R.string.label_backup_frequency_never
            DAILY -> R.string.label_backup_frequency_daily
            WEEKLY -> R.string.label_backup_frequency_weekly
        }
}