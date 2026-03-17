package com.example.expensetrackerapp.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.expensetrackerapp.data.local.entity.CategoryBudgetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryBudgetDao {
    @Query("SELECT * FROM category_budgets")
    fun observeAll(): Flow<List<CategoryBudgetEntity>>

    @Query("SELECT SUM(monthlyLimit) FROM category_budgets")
    fun observeTotalBudget(): Flow<Double?>

    @Query("SELECT * FROM category_budgets WHERE categoryId = :categoryId")
    suspend fun getForCategory(categoryId: Long): CategoryBudgetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: CategoryBudgetEntity): Long

    @Delete
    suspend fun delete(entity: CategoryBudgetEntity)

    @Query("DELETE FROM category_budgets WHERE categoryId = :categoryId")
    suspend fun deleteForCategory(categoryId: Long)
}
