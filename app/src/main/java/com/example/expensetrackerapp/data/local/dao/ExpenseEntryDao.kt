package com.example.expensetrackerapp.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.expensetrackerapp.data.local.entity.ExpenseEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseEntryDao {
    @Query("SELECT * FROM expense_entries WHERE eventId IS NULL AND date BETWEEN :monthStart AND :monthEnd ORDER BY date DESC")
    fun observeRegularThisMonth(monthStart: Long, monthEnd: Long): Flow<List<ExpenseEntryEntity>>

    @Query("SELECT * FROM expense_entries WHERE eventId IS NULL ORDER BY date DESC")
    fun observeAllRegular(): Flow<List<ExpenseEntryEntity>>

    @Query("SELECT * FROM expense_entries WHERE eventId = :eventId ORDER BY date DESC")
    fun observeByEvent(eventId: Long): Flow<List<ExpenseEntryEntity>>

    @Query("SELECT SUM(amount) FROM expense_entries WHERE eventId IS NULL AND date BETWEEN :monthStart AND :monthEnd")
    fun observeRegularSumThisMonth(monthStart: Long, monthEnd: Long): Flow<Double?>

    @Query("SELECT SUM(amount) FROM expense_entries WHERE eventId IS NULL AND categoryId = :categoryId AND date BETWEEN :monthStart AND :monthEnd")
    fun observeRegularSumByCategory(categoryId: Long, monthStart: Long, monthEnd: Long): Flow<Double?>

    @Query("SELECT * FROM expense_entries WHERE eventId IS NULL ORDER BY date DESC LIMIT :limit")
    fun observeRecentRegular(limit: Int): Flow<List<ExpenseEntryEntity>>

    @Query("SELECT * FROM expense_entries WHERE eventId IS NULL AND categoryId = :categoryId ORDER BY date DESC")
    fun observeByCategory(categoryId: Long): Flow<List<ExpenseEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ExpenseEntryEntity): Long

    @Delete
    suspend fun delete(entity: ExpenseEntryEntity)

    @Update
    suspend fun update(entity: ExpenseEntryEntity)
}
