package rahulstech.android.expensetracker.backuprestore.util

import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import androidx.core.content.contentValuesOf
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

object FileUtil {

    private val TAG = FileUtil::class.simpleName

    private const val APP_DIRECTORY = "ExpenseTracker"

    private const val BACKUP_DIRECTORY = "backup"

    private val PREFIX_DATETIME_FORMAT = DateTimeFormatter.ofPattern("MMM-dd-yyyy_HH_mm_ss_SSS", Locale.ENGLISH)

    fun openInputStream(context: Context, uri: Uri): InputStream {
        return context.applicationContext.contentResolver.openInputStream(uri)
            ?: throw IllegalStateException("can not openInputStream for uri $uri")
    }

    fun openPublicBackupFile(context: Context, filename: String): OutputStream {
        val filenameWithPrefix = applyBackupFileNamePrefix(filename)
        return if (Build.VERSION.SDK_INT >= 29) {
            openPublicBackupFile29(context.applicationContext, filenameWithPrefix)
        }
        else {
            openPublicBackupFile(filenameWithPrefix)
        }
    }

    // it requires WRITE_EXTERNAL_STORAGE permission
    private fun openPublicBackupFile(filename: String): OutputStream {
        val dir = File(Environment.getExternalStorageDirectory(), getPublicBackupDirectoryRelative())
        val file = File(dir, filename)
        try {
            if (!dir.exists()) {
                dir.mkdirs()
            }
            return file.outputStream()
        }
        catch (ex: IOException) {
            throw IllegalStateException("unable to open OutputStream for backup file ${file.canonicalPath}", ex)
        }
    }

    @RequiresApi(29)
    private fun openPublicBackupFile29(context: Context, filename: String): OutputStream {
        val contentResolver = context.contentResolver
        val collection = MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL)
        val mimeType = "application/octet-stream"
        val relativePath = getPublicBackupDirectoryRelative()
        val values = contentValuesOf(
            MediaStore.Files.FileColumns.DISPLAY_NAME to filename,
            MediaStore.Files.FileColumns.MIME_TYPE to mimeType,
            MediaStore.Files.FileColumns.RELATIVE_PATH to relativePath,
        )

        val contentUri = contentResolver.insert(collection, values) // create new file
            ?: throw IllegalStateException("unable to create public backup file $filename in directory $relativePath")

        return contentResolver.openOutputStream(contentUri, "wt") // write and truncate mode, ensures existing file replaced properly
            ?: throw IllegalStateException("unable to open OutputStream for backup file $relativePath/$filename")
    }

     fun getPublicBackupDirectoryRelative(): String {
        // The MediaStore relative path must not start with `/` and must end with `/`.
        // It must begin with a valid public storage directory, such as
        // Environment.DIRECTORY_DOWNLOADS or Environment.DIRECTORY_DOCUMENTS.
        //
        // NOTE: Use the Downloads directory because, on Android 13 (API 33) and
        // later, the system document picker may not display `.tar.gz` files stored
        // in the Documents directory.
        return "${Environment.DIRECTORY_DOWNLOADS}/$APP_DIRECTORY/$BACKUP_DIRECTORY/"
    }

    private fun applyBackupFileNamePrefix(filename: String): String {
        val prefix = LocalDateTime.now().format(PREFIX_DATETIME_FORMAT)
        return "${prefix}_$filename"
    }
}