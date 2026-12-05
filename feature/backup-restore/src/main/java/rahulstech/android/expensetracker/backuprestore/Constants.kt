package rahulstech.android.expensetracker.backuprestore

import java.time.format.DateTimeFormatter

object Constants {
    const val DATA_PROGRESS_MAX = "progress_max"

    const val DATA_PROGRESS_CURRENT = "progress_current"

    const val DATA_PROGRESS_MESSAGE = "progress_message"

    const val DATA_BACKUP_FILE_URI = "backup_file"

    const val TAG_BACKUP_WORK = "backup_work"

    const val TAG_RESTORE_WORK = "restore_work"

    const val TAG_PERIODIC_BACKUP_WORK = "periodic_backup_work"

    const val TAG_LOCAL_BACKUP_WORK = "local_backup_work"

    const val TAG_LOCAL_RESTORE_WORK = "local_restore_work"

    const val REQUEST_CANCEL_BACKUP = 100

    val LAST_BACKUP_TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE, dd-MMM-yyyy hh:mm a")

    // IMPORTANT: Keep this name unchanged across releases.
    // Restore will fail if the name in a backup file does not match the name expected by the current app version.
    const val ENTRY_DB_FILE = "database.bkp"

    const val BACKUP_FILE_NAME = "backup.tar.gz"

    const val BACKUP_NOTIFICATION_ID = 55

    const val RESTORE_NOTIFICATION_ID = 56

    const val NOTIFICATION_CHANNEL_ID_BACKUP_RESTORE = "rahulstech.android.expensetracker.notificationchannel.BACKUP_RESTORE"

    const val NOTIFICATION_CHANNEL_NAME_BACKUP_RESTORE = "Backup and Restore"

    const val NOTIFICATION_CHANNEL_DESCRIPTION_BACKUP_RESTORE = "App backup and restore related notifications"
}