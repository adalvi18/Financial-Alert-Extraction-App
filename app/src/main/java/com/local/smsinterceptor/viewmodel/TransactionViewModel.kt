package com.local.smsinterceptor.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.local.smsinterceptor.data.AppDatabase
import com.local.smsinterceptor.data.Bill
import com.local.smsinterceptor.data.RegexRule
import com.local.smsinterceptor.data.Transaction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import android.net.Uri
import com.local.smsinterceptor.parser.SmsParser
import java.util.Calendar

class TransactionViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application, viewModelScope)
    private val transactionDao = db.transactionDao()
    private val regexRuleDao = db.regexRuleDao()
    private val billDao = db.billDao()

    val transactions: StateFlow<List<Transaction>> = transactionDao.getAllTransactionsFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing

    val bills: StateFlow<List<Bill>> = billDao.getAllBillsFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val regexRules: StateFlow<List<RegexRule>> = regexRuleDao.getAllRulesFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun insertTransaction(transaction: Transaction) = viewModelScope.launch {
        transactionDao.insertTransaction(transaction)
    }

    fun updateTransaction(transaction: Transaction) = viewModelScope.launch {
        transactionDao.updateTransaction(transaction)
    }

    fun deleteTransaction(transaction: Transaction) = viewModelScope.launch {
        transactionDao.deleteTransaction(transaction)
    }

    fun deleteAllTransactions() = viewModelScope.launch {
        transactionDao.deleteAllTransactions()
        billDao.deleteAllBills()
    }

    fun insertRule(rule: RegexRule) = viewModelScope.launch {
        regexRuleDao.insertRule(rule)
    }

    fun updateRule(rule: RegexRule) = viewModelScope.launch {
        regexRuleDao.updateRule(rule)
    }

    fun deleteRule(rule: RegexRule) = viewModelScope.launch {
        regexRuleDao.deleteRule(rule)
    }

    fun updateBill(bill: Bill) = viewModelScope.launch {
        billDao.updateBill(bill)
    }

    fun deleteBill(bill: Bill) = viewModelScope.launch {
        billDao.deleteBill(bill)
    }

    fun syncHistoricalSms() = viewModelScope.launch(Dispatchers.IO) {
        if (_isSyncing.value) return@launch
        _isSyncing.value = true

        try {
            val sixMonthsAgo = Calendar.getInstance().apply {
                add(Calendar.MONTH, -6)
            }.timeInMillis

            val uri = Uri.parse("content://sms/inbox")
            val projection = arrayOf("_id", "address", "date", "body")
            val selection = "date >= ?"
            val selectionArgs = arrayOf(sixMonthsAgo.toString())
            val sortOrder = "date DESC"

            val cursor = getApplication<Application>().contentResolver.query(
                uri, projection, selection, selectionArgs, sortOrder
            )

            cursor?.use {
                val addressIndex = it.getColumnIndexOrThrow("address")
                val dateIndex = it.getColumnIndexOrThrow("date")
                val bodyIndex = it.getColumnIndexOrThrow("body")

                val existingTxs = transactions.value
                val activeRules = regexRules.value

                while (it.moveToNext()) {
                    val address = it.getString(addressIndex) ?: continue
                    val dateStr = it.getString(dateIndex) ?: continue
                    val body = it.getString(bodyIndex) ?: continue

                    val timestamp = dateStr.toLongOrNull() ?: System.currentTimeMillis()

                    val parsed = SmsParser.parse(body, activeRules)

                    if (parsed != null && parsed.isBill) {
                        // Check for duplicate bill
                        val existingBills = bills.value
                        val isDuplicateBill = existingBills.any { b -> 
                            b.timestamp == timestamp && b.body == body 
                        }
                        if (!isDuplicateBill) {
                            val bill = Bill(
                                cardName = parsed.merchant ?: address,
                                amountDue = parsed.amount ?: 0.0,
                                dueDate = parsed.date ?: "",
                                body = body,
                                timestamp = timestamp
                            )
                            billDao.insertBill(bill)
                        }
                    } else {
                        // Check for duplicate transaction
                        val isDuplicateTx = existingTxs.any { tx -> 
                            tx.timestamp == timestamp && tx.body == body 
                        }
                        if (!isDuplicateTx) {
                            val tx = Transaction(
                                sender = address,
                                body = body,
                                timestamp = timestamp,
                                merchant = parsed?.merchant,
                                amount = parsed?.amount,
                                date = parsed?.date,
                                isParsedSuccessfully = parsed != null && parsed.merchant != null && parsed.amount != null
                            )
                            transactionDao.insertTransaction(tx)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            _isSyncing.value = false
        }
    }

    fun getTransactionsCSV(): String {
        val builder = java.lang.StringBuilder()
        builder.append("ID,Sender,Raw Message,Merchant,Amount,Date,Timestamp,Parsed Successfully\n")
        transactions.value.forEach { tx ->
            val cleanBody = tx.body.replace("\"", "\"\"").replace("\n", " ")
            builder.append("${tx.id},\"${tx.sender}\",\"$cleanBody\",\"${tx.merchant ?: ""}\",${tx.amount ?: ""},\"${tx.date ?: ""}\",${tx.timestamp},${tx.isParsedSuccessfully}\n")
        }
        return builder.toString()
    }
}
