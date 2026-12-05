package dreammaker.android.expensetracker.database

import android.content.Context
import dreammaker.android.expensetracker.database.dao.AccountDao
import dreammaker.android.expensetracker.database.dao.GroupDao
import dreammaker.android.expensetracker.database.dao.HistoryDao
import java.io.File
import java.io.InputStream
import java.io.OutputStream

interface IExpenseDatabase {

    suspend fun <V> runInTransaction(task: suspend ()->V): V

    val historyDao: HistoryDao

    val accountDao: AccountDao

    val groupDao: GroupDao

    fun getDatabaseFile(context: Context): File

    fun backupDatabase(context: Context, outputStream: OutputStream)

    fun restoreDatabase(context: Context, inputStream: InputStream)
}
