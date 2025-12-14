package com.example.expensetracker.data.repo

import com.example.expensetracker.data.Expense
import com.example.expensetracker.data.ExpenseDao
import com.example.expensetracker.data.backend.FirebaseService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class ExpenseRepository(
    private val dao: ExpenseDao,
    private val firebaseService: FirebaseService? = null
) {

    fun getAll(): Flow<List<Expense>> = dao.allExpenses()
    fun totalExpense() = dao.totalExpense()
    fun totalIncome() = dao.totalIncome()

    suspend fun add(e: Expense) {
        val newId = dao.insert(e)
        val withId = e.copy(id = newId)

        if (firebaseService?.isUserLoggedIn() == true) {
            firebaseService.addExpense(withId)
        }
    }

    suspend fun delete(e: Expense) {
        dao.delete(e)

        if (firebaseService?.isUserLoggedIn() == true) {
            firebaseService.deleteExpense(e)
        }
    }

    // SYNC LOCAL → FIREBASE
    suspend fun syncToFirebase() {
        if (firebaseService?.isUserLoggedIn() == true) {
            val local = getAll().first()
            firebaseService.syncExpensesFromLocal(local)
        }
    }

    // SYNC FIREBASE → LOCAL
    suspend fun syncFromFirebase() {
        if (firebaseService?.isUserLoggedIn() == true) {
            val remote = firebaseService.downloadExpensesFromFirebase()
            dao.deleteAll()   // ✅ FIXED
            remote.forEach { dao.insert(it) }
        }
    }

    // CLEAR LOCAL ROOM DB
    suspend fun clearAllLocal() {
        dao.deleteAll()   // ✅ FIXED
    }
}
