package dreammaker.android.expensetracker.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.withTransaction
import androidx.sqlite.db.SupportSQLiteDatabase
import dreammaker.android.expensetracker.database.dao.AccountDao
import dreammaker.android.expensetracker.database.dao.GroupDao
import dreammaker.android.expensetracker.database.dao.HistoryDao
import dreammaker.android.expensetracker.database.data.addDefaultAccounts
import dreammaker.android.expensetracker.database.data.addDefaultGroups
import dreammaker.android.expensetracker.database.migration.Migration7To8
import dreammaker.android.expensetracker.database.migration.Migration8To9
import dreammaker.android.expensetracker.database.model.AccountEntity
import dreammaker.android.expensetracker.database.model.GroupEntity
import dreammaker.android.expensetracker.database.model.HistoryEntity
import java.io.File
import java.io.InputStream
import java.io.OutputStream

@Database(
    entities = [AccountEntity::class, GroupEntity::class, HistoryEntity::class],
    version = ExpensesDatabase.DB_VERSION,
    exportSchema = true
)
@TypeConverters(Converter::class)
abstract class ExpensesDatabase : RoomDatabase(), IExpenseDatabase {

    override suspend fun <V> runInTransaction(task: suspend () -> V): V {
        return withTransaction { task() }
    }

    abstract override val historyDao: HistoryDao

    abstract override val accountDao: AccountDao

    abstract override val groupDao: GroupDao

    override fun getDatabaseFile(context: Context): File =
        context.getDatabasePath(DB_NAME)


    override fun backupDatabase(context: Context, outputStream: OutputStream) {
        val dbFile = getDatabaseFile(context)
        if (!dbFile.exists()) {
            throw IllegalStateException("database file does not exists")
        }

        // flush the pending commits to the db then close the sqlite database
        // NOTE: than sqlite db and room db are different. i need to close the
        // sqlite db only not the room db itself.
        openHelper.writableDatabase.use { db ->
            db.query("PRAGMA wal_checkpoint(FULL)")
                .close()
        }

        dbFile.inputStream().use { inputStream ->
            inputStream.copyTo(outputStream)
        }
    }

    override fun restoreDatabase(context: Context, inputStream: InputStream) {

        // NOTE: here i need to close the room db itself;
        // because i am replacing the db file
        if (isOpen) {
            close()
        }

        val dbFile = getDatabaseFile(context)
        val walFile = File("${dbFile.path}-wal")
        val shmFile = File("${dbFile.path}-shm")

        if (dbFile.exists()) dbFile.delete()
        if (walFile.exists()) walFile.delete()
        if (shmFile.exists()) shmFile.delete()

        dbFile.outputStream().use { outputStream ->
            inputStream.copyTo(outputStream)
        }
    }

    companion object {

        const val DB_NAME = "expenses.db3"
        const val DB_VERSION = 9

        fun getInstance(context: Context): ExpensesDatabase {
            return Room.databaseBuilder(
                    context.applicationContext,
                    ExpensesDatabase::class.java,
                    DB_NAME
                ).addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        addDefaultAccounts(db)
                        addDefaultGroups(db)
                    }

                    override fun onOpen(db: SupportSQLiteDatabase) {
                        db.setForeignKeyConstraintsEnabled(true)
                    }
                }).addMigrations(
                    Migration7To8(),
                    Migration8To9()
                ).build()
        }
    }
}
