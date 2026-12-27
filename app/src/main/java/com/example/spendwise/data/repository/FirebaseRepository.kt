package com.example.spendwise.data.repository

import com.example.spendwise.data.local.entity.TransactionEntity
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirestoreRepository {

    private val firestore = FirebaseFirestore.getInstance()

    suspend fun uploadTransaction(
        transaction: TransactionEntity
    ) {
        firestore
            .collection("users")
            .document(transaction.userId)
            .collection("transactions")
            .document(transaction.id.toString())
            .set(transaction)
            .await()
    }

    suspend fun deleteTransaction(
        transaction: TransactionEntity
    ) {
        firestore
            .collection("users")
            .document(transaction.userId)
            .collection("transactions")
            .document(transaction.id)
            .delete()
            .await()
    }

    suspend fun getUserTransactions(
        userId: String
    ): List<TransactionEntity> {

        val snapshot = firestore
            .collection("users")
            .document(userId)
            .collection("transactions")
            .get()
            .await()

        return snapshot.toObjects(TransactionEntity::class.java)
    }
}