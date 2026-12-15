package com.local.smsinterceptor.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RegexRuleDao {
    @Query("SELECT * FROM regex_rules ORDER BY id ASC")
    fun getAllRulesFlow(): Flow<List<RegexRule>>

    @Query("SELECT * FROM regex_rules ORDER BY id ASC")
    suspend fun getAllRules(): List<RegexRule>

    @Query("SELECT * FROM regex_rules WHERE isActive = 1 ORDER BY id ASC")
    suspend fun getActiveRules(): List<RegexRule>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRule(rule: RegexRule): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRules(rules: List<RegexRule>)

    @Update
    suspend fun updateRule(rule: RegexRule)

    @Delete
    suspend fun deleteRule(rule: RegexRule)
}
