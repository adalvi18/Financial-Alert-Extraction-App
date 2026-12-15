package com.local.smsinterceptor.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sender: String,
    val body: String,
    val merchant: String?,
    val amount: Double?,
    val date: String?,
    val timestamp: Long,
    val isParsedSuccessfully: Boolean
)
