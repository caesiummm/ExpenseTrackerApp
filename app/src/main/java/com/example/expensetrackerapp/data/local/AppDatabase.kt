package com.example.expensetrackerapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.expensetrackerapp.data.local.converter.Converters
import com.example.expensetrackerapp.data.local.dao.CategoryBudgetDao
import com.example.expensetrackerapp.data.local.dao.CategoryDao
import com.example.expensetrackerapp.data.local.dao.EventDao
import com.example.expensetrackerapp.data.local.dao.ExpenseEntryDao
import com.example.expensetrackerapp.data.local.dao.FixedCostDao
import com.example.expensetrackerapp.data.local.entity.CategoryBudgetEntity
import com.example.expensetrackerapp.data.local.entity.CategoryEntity
import com.example.expensetrackerapp.data.local.entity.EventEntity
import com.example.expensetrackerapp.data.local.entity.ExpenseEntryEntity
import com.example.expensetrackerapp.data.local.entity.FixedCostEntity

@Database(
    entities = [
        CategoryEntity::class,
        FixedCostEntity::class,
        EventEntity::class,
        ExpenseEntryEntity::class,
        CategoryBudgetEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun categoryDao(): CategoryDao
    abstract fun fixedCostDao(): FixedCostDao
    abstract fun eventDao(): EventDao
    abstract fun expenseEntryDao(): ExpenseEntryDao
    abstract fun categoryBudgetDao(): CategoryBudgetDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "expense_tracker.db"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            db.execSQL(
                                """
                                INSERT INTO categories (name, iconKey, isDefault) VALUES
                                ('Food', 'food', 1),
                                ('Transport', 'transport', 1),
                                ('Shopping', 'shopping', 1),
                                ('Health', 'health', 1),
                                ('Entertainment', 'entertainment', 1),
                                ('Others', 'others', 1)
                                """.trimIndent()
                            )
                        }
                    })
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
