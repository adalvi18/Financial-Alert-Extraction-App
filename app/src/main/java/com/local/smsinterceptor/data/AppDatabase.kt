package com.local.smsinterceptor.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

import com.local.smsinterceptor.parser.RegexGenerator
@Database(entities = [Transaction::class, RegexRule::class, Bill::class], version = 5, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun regexRuleDao(): RegexRuleDao
    abstract fun billDao(): BillDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                var tempInstance: AppDatabase? = null
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sms_interceptor_database"
                )
                .fallbackToDestructiveMigration()
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        scope.launch(Dispatchers.IO) {
                            tempInstance?.let { populateDefaultRules(it.regexRuleDao()) }
                        }
                    }

                    override fun onDestructiveMigration(db: SupportSQLiteDatabase) {
                        super.onDestructiveMigration(db)
                        scope.launch(Dispatchers.IO) {
                            tempInstance?.let { populateDefaultRules(it.regexRuleDao()) }
                        }
                    }
                })
                .build()
                tempInstance = instance
                INSTANCE = instance
                instance
            }
        }

        private suspend fun populateDefaultRules(dao: RegexRuleDao) {
            val defaultRules = listOf(
                RegexRule(
                    name = "Debit/Spent Alert",
                    pattern = RegexGenerator.generatePattern("spent, debited, charged, paid, transacted", false),
                    amountGroup = RegexGenerator.getAmountGroup(false),
                    merchantGroup = RegexGenerator.getMerchantGroup(false),
                    dateGroup = RegexGenerator.getDateGroup(false),
                    isActive = true,
                    triggerWords = "spent, debited, charged, paid, transacted"
                ),
                RegexRule(
                    name = "UPI Payment",
                    pattern = RegexGenerator.generatePattern("sent, paid, to", false),
                    amountGroup = RegexGenerator.getAmountGroup(false),
                    merchantGroup = RegexGenerator.getMerchantGroup(false),
                    dateGroup = RegexGenerator.getDateGroup(false),
                    isActive = true,
                    triggerWords = "sent, paid, to"
                ),
                RegexRule(
                    name = "Generic Bank Alert",
                    pattern = RegexGenerator.generatePattern("txn, transaction, at", false),
                    amountGroup = RegexGenerator.getAmountGroup(false),
                    merchantGroup = RegexGenerator.getMerchantGroup(false),
                    dateGroup = RegexGenerator.getDateGroup(false),
                    isActive = true,
                    triggerWords = "txn, transaction, at"
                ),
                RegexRule(
                    name = "Credit Card Bill",
                    pattern = RegexGenerator.generatePattern("statement, bill, generated, due", true),
                    amountGroup = RegexGenerator.getAmountGroup(true),
                    merchantGroup = RegexGenerator.getMerchantGroup(true),
                    dateGroup = RegexGenerator.getDateGroup(true),
                    isActive = true,
                    isBillRule = true,
                    triggerWords = "statement, bill, generated, due"
                )
            )
            dao.insertRules(defaultRules)
        }
    }
}
