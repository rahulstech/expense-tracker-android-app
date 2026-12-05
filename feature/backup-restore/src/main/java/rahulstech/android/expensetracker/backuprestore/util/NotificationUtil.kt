package rahulstech.android.expensetracker.backuprestore.util

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.graphics.drawable.IconCompat
import rahulstech.android.expensetracker.backuprestore.Constants
import rahulstech.android.expensetracker.backuprestore.R
import rahulstech.android.expensetracker.backuprestore.model.Progress
import rahulstech.android.expensetracker.backuprestore.receiver.WorkBroadcastReceiver

class NotificationBuilder(private val context: Context) {
    private var title: CharSequence? = null
    private var message: CharSequence? = null
    private var action1: NotificationCompat.Action? = null
    private var action2: NotificationCompat.Action? = null
    private var progress: Progress? = null
    private val showProgress: Boolean get() = null != progress
    private var _smallIconRes: Int? = null

    fun setTitle(title: CharSequence) {
        this.title = title
    }
    fun setTitleResource(@StringRes resId: Int) {
        title = context.getText(resId)
    }

    fun setMessage(message: CharSequence?) {
        this.message = message
    }

    fun setMessageResource(@StringRes resId: Int) {
        message = context.getText(resId)
    }

    fun setProgress(current: Int, max: Int, message: String? = null) {
        progress = Progress(current, max, message)
    }

    fun setSmallIconResource(@DrawableRes resId: Int) {
        _smallIconRes = resId
    }

    fun addActions(
        action1: NotificationCompat.Action? = null,
        action2: NotificationCompat.Action? = null
    ) {
        this.action1 = action1
        this.action2 = action2
    }

    fun create(channelId: String): Notification {
        val builder = NotificationCompat.Builder(context, channelId)
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(IconCompat.createWithResource(context.applicationContext, _smallIconRes ?: R.drawable.database) )
        if (showProgress && null != progress) {
            val progress = this.progress!!
            builder.setProgress(progress.max, progress.current, progress.isInFinite)
        }
        action1?.let { action -> builder.addAction(action) }
        action2?.let { action -> builder.addAction(action) }
        return builder.build()
    }
}

class NotificationActionBuilder(
    val action: PendingIntent,
    val actionLabel: String
) {
    fun create(): NotificationCompat.Action {
        val builder = NotificationCompat.Action.Builder(null, actionLabel, action)
        return builder.build()
    }
}

fun createNotificationChannel(context: Context, channelId: String) {
    val manager = NotificationManagerCompat.from(context.applicationContext)
    var channel = manager.getNotificationChannelCompat(channelId)
    if (null == channel) {
        channel = NotificationChannelCompat.Builder(channelId,NotificationManagerCompat.IMPORTANCE_DEFAULT)
            .setDescription(Constants.NOTIFICATION_CHANNEL_DESCRIPTION_BACKUP_RESTORE)
            .setName(Constants.NOTIFICATION_CHANNEL_NAME_BACKUP_RESTORE)
            .setShowBadge(false)
            .build()
        manager.createNotificationChannel(channel)
    }
}

fun createBackupNotification(context: Context, message: CharSequence = ""): Notification {
    val appContext = context.applicationContext
    val builder = NotificationBuilder(appContext)
    builder.apply {
        setTitleResource(R.string.notification_title_backup)
        setMessage(message)
        setSmallIconResource(R.drawable.sd_card)

        val flags = PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
        val intentCancelWork = WorkBroadcastReceiver.createCancelWorkIntent(context,Constants.TAG_BACKUP_WORK)
        val pendingIntentCancelBackup = PendingIntent.getBroadcast(
            context.applicationContext,
            Constants.REQUEST_CANCEL_BACKUP,
            intentCancelWork,
            flags)
        val action = NotificationActionBuilder(
            pendingIntentCancelBackup,
            appContext.getString(R.string.label_cancel)
        ).create()
        addActions(action)
    }
    createNotificationChannel(context, Constants.NOTIFICATION_CHANNEL_ID_BACKUP_RESTORE)
    return builder.create(Constants.NOTIFICATION_CHANNEL_ID_BACKUP_RESTORE)
}

fun createRestoreNotification(context: Context, builder: NotificationBuilder): Notification {
    val appContext = context.applicationContext
    builder.apply {
        setTitleResource(R.string.notification_title_restore)
        setSmallIconResource(R.drawable.arrow_circle_down)
    }
    createNotificationChannel(appContext,Constants.NOTIFICATION_CHANNEL_ID_BACKUP_RESTORE)
    return builder.create(Constants.NOTIFICATION_CHANNEL_ID_BACKUP_RESTORE)
}

fun createRestoreNotification(context: Context, message: CharSequence = ""): Notification {
    val appContext = context.applicationContext
    val builder = NotificationBuilder(appContext).apply {
        setTitleResource(R.string.notification_title_restore)
        setMessage(message)
        setSmallIconResource(R.drawable.arrow_circle_down)
    }
    createNotificationChannel(appContext,Constants.NOTIFICATION_CHANNEL_ID_BACKUP_RESTORE)
    return builder.create(Constants.NOTIFICATION_CHANNEL_ID_BACKUP_RESTORE)
}
