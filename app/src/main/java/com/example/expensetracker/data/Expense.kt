package com.example.expensetracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Ignore

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val amount: Double,
    val category: String,
    val note: String? = null,
    val timestamp: Long,
    val isIncome: Boolean = false
) {
    @Ignore
    var firebaseId: String? = null
}
