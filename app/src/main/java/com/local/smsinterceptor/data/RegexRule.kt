package com.local.smsinterceptor.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "regex_rules")
data class RegexRule(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val pattern: String,
    val merchantGroup: Int,
    val amountGroup: Int,
    val dateGroup: Int,
    val isActive: Boolean = true,
    val isBillRule: Boolean = false,
    val triggerWords: String = ""
)
