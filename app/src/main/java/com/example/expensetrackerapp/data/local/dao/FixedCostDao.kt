package com.example.expensetrackerapp.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.expensetrackerapp.data.local.entity.FixedCostEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FixedCostDao {
    @Query("SELECT * FROM fixed_costs ORDER BY name ASC")
    fun observeAll(): Flow<List<FixedCostEntity>>

    @Query("SELECT * FROM fixed_costs WHERE isActive = 1 ORDER BY name ASC")
    fun observeActive(): Flow<List<FixedCostEntity>>

    @Query("SELECT SUM(amount) FROM fixed_costs WHERE isActive = 1")
    fun observeActiveTotalAmount(): Flow<Double?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: FixedCostEntity): Long

    @Update
    suspend fun update(entity: FixedCostEntity)

    @Delete
    suspend fun delete(entity: FixedCostEntity)

    @Query("UPDATE fixed_costs SET isActive = :isActive WHERE id = :id")
    suspend fun setActive(id: Long, isActive: Boolean)
}
