package com.example.expensetracker.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.expensetracker.data.Expense
import com.example.expensetracker.data.db.AppDatabase
import com.example.expensetracker.data.backend.FirebaseService
import com.example.expensetracker.data.repo.ExpenseRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ExpenseViewModel(application: Application) : AndroidViewModel(application) {

    private val db: AppDatabase = Room.databaseBuilder(
        application,
        AppDatabase::class.java,
        "expense-db"
    ).build()

    private val firebaseService = FirebaseService()
    private val repo = ExpenseRepository(db.expenseDao(), firebaseService)

    val expenses: StateFlow<List<Expense>> =
        repo.getAll().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val totalExpense: StateFlow<Double> =
        repo.totalExpense()
            .map { it ?: 0.0 }
            .stateIn(viewModelScope, SharingStarted.Lazily, 0.0)

    val totalIncome: StateFlow<Double> =
        repo.totalIncome()
            .map { it ?: 0.0 }
            .stateIn(viewModelScope, SharingStarted.Lazily, 0.0)

    fun addExpense(amount: Double, category: String, note: String?, isIncome: Boolean = false) {
        viewModelScope.launch {
            repo.add(
                Expense(
                    amount = amount,
                    category = category,
                    note = note,
                    timestamp = System.currentTimeMillis(),
                    isIncome = isIncome
                )
            )
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch { repo.delete(expense) }
    }

    fun syncToFirebase() {
        viewModelScope.launch { repo.syncToFirebase() }
    }

    fun syncFromFirebase() {
        viewModelScope.launch { repo.syncFromFirebase() }
    }

    fun isUserLoggedIn(): Boolean = firebaseService.isUserLoggedIn()

    fun logout() {
        firebaseService.logout()
        viewModelScope.launch {
            repo.clearAllLocal()
        }
    }
}
