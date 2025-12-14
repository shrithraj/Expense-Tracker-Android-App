package com.example.expensetracker.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.expensetracker.data.Expense
import com.example.expensetracker.data.ExpenseDao

@Database(entities = [Expense::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
}
