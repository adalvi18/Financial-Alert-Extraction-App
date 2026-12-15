package com.local.smsinterceptor.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BillDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBill(bill: Bill)

    @Update
    suspend fun updateBill(bill: Bill)

    @Delete
    suspend fun deleteBill(bill: Bill)

    @Query("SELECT * FROM bills ORDER BY timestamp DESC")
    fun getAllBillsFlow(): Flow<List<Bill>>

    @Query("SELECT * FROM bills WHERE isPaid = 0")
    suspend fun getUnpaidBillsSync(): List<Bill>

    @Query("DELETE FROM bills")
    suspend fun deleteAllBills()
}
