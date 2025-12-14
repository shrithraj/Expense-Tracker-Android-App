package com.example.expensetracker.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {

    @Insert
    suspend fun insert(expense: Expense): Long

    @Update
    suspend fun update(expense: Expense)

    @Delete
    suspend fun delete(expense: Expense)

    @Query("SELECT * FROM expenses ORDER BY timestamp DESC")
    fun allExpenses(): Flow<List<Expense>>

    @Query("SELECT SUM(amount) FROM expenses WHERE isIncome = 0")
    fun totalExpense(): Flow<Double?>

    @Query("SELECT SUM(amount) FROM expenses WHERE isIncome = 1")
    fun totalIncome(): Flow<Double?>

    // 🔥 THIS WAS MISSING — REQUIRED BY ExpenseRepository
    @Query("DELETE FROM expenses")
    suspend fun deleteAll()
}
