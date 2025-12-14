package com.example.expensetracker.data.backend

import com.example.expensetracker.data.Expense
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseService {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    fun getCurrentUserId(): String? = auth.currentUser?.uid
    fun isUserLoggedIn(): Boolean = auth.currentUser != null
    fun logout() = auth.signOut()

    private fun getExpensesCollection() = db.collection("users")
        .document(getCurrentUserId() ?: "")
        .collection("expenses")

    private fun expenseToMap(expense: Expense) = hashMapOf(
        "id" to expense.id,
        "amount" to expense.amount,
        "category" to expense.category,
        "note" to (expense.note ?: ""),
        "timestamp" to expense.timestamp,
        "isIncome" to expense.isIncome
    )

    // ---------- ADD ----------
    suspend fun addExpense(expense: Expense) {
        val userId = getCurrentUserId() ?: return
        getExpensesCollection().add(expenseToMap(expense)).await()
    }

    // ---------- DELETE (match by multiple fields) ----------
    suspend fun deleteExpense(expense: Expense) {
        val userId = getCurrentUserId() ?: return

        val snapshot = getExpensesCollection()
            .whereEqualTo("timestamp", expense.timestamp)
            .whereEqualTo("amount", expense.amount)
            .whereEqualTo("category", expense.category)
            .get()
            .await()

        for (doc in snapshot.documents) {
            doc.reference.delete().await()
        }
    }

    // ---------- STREAM ALL ----------
    fun getAllExpenses(): Flow<List<Expense>> = callbackFlow {
        val userId = getCurrentUserId()
        if (userId == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val listenerRegistration = getExpensesCollection()
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }

                val list = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        Expense(
                            id = doc.getLong("id") ?: 0L,
                            amount = doc.getDouble("amount") ?: 0.0,
                            category = doc.getString("category") ?: "",
                            note = doc.getString("note"),
                            timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis(),
                            isIncome = doc.getBoolean("isIncome") ?: false
                        )
                    } catch (e: Exception) {
                        null
                    }
                } ?: emptyList()

                trySend(list)
            }

        awaitClose { listenerRegistration.remove() }
    }

    // ---------- SYNC: LOCAL → FIREBASE (no duplicates) ----------
    suspend fun syncExpensesFromLocal(localExpenses: List<Expense>) {
        val userId = getCurrentUserId() ?: return
        val col = getExpensesCollection()

        // Clear all cloud data, then upload local once
        val existing = col.get().await()
        for (doc in existing.documents) {
            doc.reference.delete().await()
        }

        localExpenses.forEach { exp ->
            col.add(expenseToMap(exp)).await()
        }
    }

    // ---------- DOWNLOAD ALL ----------
    suspend fun downloadExpensesFromFirebase(): List<Expense> {
        val userId = getCurrentUserId() ?: return emptyList()

        return try {
            val snapshot = getExpensesCollection()
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                try {
                    Expense(
                        id = doc.getLong("id") ?: 0L,
                        amount = doc.getDouble("amount") ?: 0.0,
                        category = doc.getString("category") ?: "",
                        note = doc.getString("note"),
                        timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis(),
                        isIncome = doc.getBoolean("isIncome") ?: false
                    )
                } catch (e: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
