package rahulstech.android.expensetracker.domain.impl

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import dreammaker.android.expensetracker.database.IExpenseDatabase
import rahulstech.android.expensetracker.domain.AccountRepository
import rahulstech.android.expensetracker.domain.GroupRepository
import rahulstech.android.expensetracker.domain.HistoryRepository
import rahulstech.android.expensetracker.domain.IExpenseRepository
import rahulstech.android.expensetracker.domain.LocalCache
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExpenseRepository @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val db: IExpenseDatabase
): IExpenseRepository {

    private val cache: LocalCache by lazy { LocalCacheImpl(appContext) }

    override val accountRepository: AccountRepository by lazy { AccountRepositoryImpl(cache, db.accountDao) }

    override val groupRepository: GroupRepository by lazy { GroupRepositoryImpl(db.groupDao) }

    override val historyRepository: HistoryRepository by lazy { HistoryRepositoryImpl(db, db.historyDao, accountRepository, groupRepository) }
}