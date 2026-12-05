package dreammaker.android.expensetracker.database.data

import androidx.sqlite.db.SupportSQLiteDatabase

internal fun addDefaultAccounts(db: SupportSQLiteDatabase) {
    db.execSQL("""
                INSERT INTO `accounts` (`name`,`balance`) VALUES 
                                       ('Wallet','0.00'),
                                       ('Savings Bank Accounts', '0.00'),
                                       ('Term Deposits', '0.00'),
                                       ('Investments and Assets', '0.00'),
                                       ('Credit and Prepaid Cards', '0.00')
            """.trimIndent())
}

internal fun addDefaultGroups(db: SupportSQLiteDatabase) {
    db.execSQL("""
                INSERT INTO `groups` (`name`,`balance`) VALUES 
                                       ('Education','0.00'),
                                       ('Entertainment', '0.00'),
                                       ('Groceries','0.00'),
                                       ('Health', '0.00'),
                                        ('Household Supplies', '0.00'),
                                       ('Loan and Advances', '0.00'),
                                       ('Personal Care', '0.00'),
                                       ('Rent and Bills', '0.00'),
                                       ('Transport and Vehicle', '0.00')
            """.trimIndent())
}

