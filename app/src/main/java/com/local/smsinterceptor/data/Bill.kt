package com.local.smsinterceptor.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bills")
data class Bill(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cardName: String,
    val amountDue: Double,
    val dueDate: String,
    val isPaid: Boolean = false,
    val body: String,
    val timestamp: Long
)
