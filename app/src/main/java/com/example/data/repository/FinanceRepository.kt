package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.FinancialPlan
import com.example.data.model.MoneyTransaction
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FinanceRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    suspend fun syncUserProfile(
        userId: String,
        email: String,
        displayName: String?,
        photoUrl: String?,
    ): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user profile write." }
            val docRef = db.collection("users").document(uid)
            val existingSnap = docRef.get().await()
            val cleanDisplayName = displayName?.trim()?.take(100)?.takeIf { it.isNotEmpty() }
            val cleanPhotoUrl = photoUrl?.trim()?.take(500)?.takeIf { it.isNotEmpty() }
            val cleanEmail = email.trim().take(200)

            if (existingSnap.exists()) {
                val updatePayload = mutableMapOf<String, Any>(
                    "email" to cleanEmail,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (cleanDisplayName != null) updatePayload["displayName"] = cleanDisplayName
                if (cleanPhotoUrl != null) updatePayload["photoUrl"] = cleanPhotoUrl
                docRef.update(updatePayload).await()
            } else {
                val createPayload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "email" to cleanEmail,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (cleanDisplayName != null) createPayload["displayName"] = cleanDisplayName
                if (cleanPhotoUrl != null) createPayload["photoUrl"] = cleanPhotoUrl
                docRef.set(createPayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeTransactions(userId: String): Flow<List<MoneyTransaction>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed; refusing cross-user query." }
        val path = "users/$uid/transactions"
        emitAll(
            db.collection("users").document(uid).collection("transactions")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        MoneyTransaction::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareByDescending<MoneyTransaction> { it.createdAt ?: Timestamp(0, 0) }
                            .thenByDescending { it.id }
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observePlans(userId: String): Flow<List<FinancialPlan>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed; refusing cross-user query." }
        val path = "users/$uid/plans"
        emitAll(
            db.collection("users").document(uid).collection("plans")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FinancialPlan::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareBy<FinancialPlan> { it.createdAt ?: Timestamp(0, 0) }
                            .thenBy { it.id }
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addTransaction(
        userId: String,
        type: String,
        category: String,
        note: String,
        amount: Double,
        dateStr: String,
    ): Result<Unit> {
        var docPath = "users/$userId/transactions"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(type == MoneyTransaction.TYPE_INCOME || type == MoneyTransaction.TYPE_EXPENSE) {
                "Invalid transaction type"
            }
            require(amount > 0.0 && amount <= 1_000_000_000.0) {
                "Amount must be between 0 and 1,000,000,000"
            }
            require(category.isNotBlank() && category.length <= 50) { "Invalid category" }
            val safeNote = note.trim().ifEmpty { category }.take(120)
            require(dateStr.matches(Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$"))) { "Invalid dateStr" }

            val docRef = db.collection("users").document(uid).collection("transactions").document()
            docPath = docRef.path
            val payload = MoneyTransaction.createPayload(
                userId = uid,
                type = type,
                category = category,
                note = safeNote,
                amount = amount,
                dateStr = dateStr,
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteTransaction(userId: String, transactionId: String): Result<Unit> {
        var docPath = "users/$userId/transactions/$transactionId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user delete." }
            require(transactionId.isNotBlank()) { "Transaction ID must not be blank" }
            val docRef = db.collection("users").document(uid)
                .collection("transactions").document(transactionId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun clearAllTransactions(userId: String, transactionIds: List<String>): Result<Unit> {
        val colPath = "users/$userId/transactions"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user clear." }
            val colRef = db.collection("users").document(uid).collection("transactions")
            transactionIds.filter { it.isNotBlank() }.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { id ->
                    batch.delete(colRef.document(id))
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, colPath)
            Result.failure(e)
        }
    }

    suspend fun addPlan(
        userId: String,
        dateStr: String,
        title: String,
        amount: Double,
    ): Result<Unit> {
        var docPath = "users/$userId/plans"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val safeTitle = title.trim().take(120)
            require(safeTitle.isNotEmpty()) { "Plan title must not be blank" }
            require(amount > 0.0 && amount <= 1_000_000_000.0) {
                "Amount must be between 0 and 1,000,000,000"
            }
            require(dateStr.matches(Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$"))) { "Invalid dateStr" }

            val docRef = db.collection("users").document(uid).collection("plans").document()
            docPath = docRef.path
            val payload = FinancialPlan.createPayload(
                userId = uid,
                dateStr = dateStr,
                title = safeTitle,
                amount = amount,
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun togglePlanCompleted(
        userId: String,
        planId: String,
        completed: Boolean,
    ): Result<Unit> {
        var docPath = "users/$userId/plans/$planId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user update." }
            require(planId.isNotBlank()) { "Plan ID must not be blank" }
            val docRef = db.collection("users").document(uid).collection("plans").document(planId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "completed" to completed,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePlan(userId: String, planId: String): Result<Unit> {
        var docPath = "users/$userId/plans/$planId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user delete." }
            require(planId.isNotBlank()) { "Plan ID must not be blank" }
            val docRef = db.collection("users").document(uid).collection("plans").document(planId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
