package com.example.projectuas.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.projectuas.data.local.LocalDatabaseHelper
import com.example.projectuas.data.model.Barang
import com.example.projectuas.data.model.StockTransaction
import com.example.projectuas.data.model.User
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.util.UUID

class LabRepository(context: Context) {

    private val dbHelper = LocalDatabaseHelper(context.applicationContext)
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("labstock_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val DUMMY_API_KEY_PREFIX = "AIzaSyDummyKey"
        private const val FIREBASE_TIMEOUT_MS = 4000L
    }

    /**
     * Checks whether a real Firebase configuration (google-services.json) is present.
     * Prevents multi-second gRPC connection timeouts when running with the local placeholder config.
     */
    private fun isFirebaseConfigured(): Boolean {
        return try {
            val apiKey = FirebaseApp.getInstance().options.apiKey
            apiKey.isNotBlank() && !apiKey.startsWith(DUMMY_API_KEY_PREFIX)
        } catch (_: Exception) {
            false
        }
    }

    private fun getFirebaseAuth(): FirebaseAuth? {
        if (!isFirebaseConfigured()) return null
        return try {
            FirebaseAuth.getInstance()
        } catch (_: Exception) {
            null
        }
    }

    private fun getFirestore(): FirebaseFirestore? {
        if (!isFirebaseConfigured()) return null
        return try {
            FirebaseFirestore.getInstance()
        } catch (_: Exception) {
            null
        }
    }

    // Session Management
    fun saveSession(user: User) {
        prefs.edit()
            .putString("user_uid", user.uid)
            .putString("user_name", user.name)
            .putString("user_email", user.email)
            .putBoolean("is_logged_in", true)
            .apply()
    }

    fun getCurrentUserSession(): User? {
        val isLoggedIn = prefs.getBoolean("is_logged_in", false)
        if (!isLoggedIn) return null
        val uid = prefs.getString("user_uid", "") ?: ""
        val name = prefs.getString("user_name", "Pengelola Lab") ?: ""
        val email = prefs.getString("user_email", "") ?: ""
        return User(uid = uid, name = name, email = email)
    }

    fun logout() {
        prefs.edit().clear().apply()
        getFirebaseAuth()?.signOut()
    }

    // Auth Operations
    suspend fun registerUser(name: String, email: String, pass: String): Result<User> =
        withContext(Dispatchers.IO) {
            val auth = getFirebaseAuth()
            val firestore = getFirestore()

            if (auth != null && firestore != null) {
                try {
                    val authResult = withTimeout(FIREBASE_TIMEOUT_MS) {
                        auth.createUserWithEmailAndPassword(email, pass).await()
                    }
                    val uid = authResult.user?.uid ?: UUID.randomUUID().toString()
                    val newUser = User(uid = uid, name = name, email = email)

                    try {
                        withTimeout(FIREBASE_TIMEOUT_MS) {
                            firestore.collection("users").document(uid).set(newUser).await()
                        }
                    } catch (_: Exception) {
                    }
                    dbHelper.insertUser(newUser, pass)
                    saveSession(newUser)
                    Result.success(newUser)
                } catch (e: Exception) {
                    if (e is FirebaseNetworkException || e is TimeoutCancellationException) {
                        registerLocally(name, email, pass)
                    } else {
                        Result.failure(e)
                    }
                }
            } else {
                registerLocally(name, email, pass)
            }
        }

    private fun registerLocally(name: String, email: String, pass: String): Result<User> {
        val existing = dbHelper.getUserByEmail(email)
        if (existing != null) {
            return Result.failure(Exception("Email sudah terdaftar secara lokal"))
        }
        val localUser = User(uid = UUID.randomUUID().toString(), name = name, email = email)
        dbHelper.insertUser(localUser, pass)
        saveSession(localUser)
        return Result.success(localUser)
    }

    suspend fun loginUser(email: String, pass: String): Result<User> =
        withContext(Dispatchers.IO) {
            val auth = getFirebaseAuth()
            val firestore = getFirestore()

            if (auth != null && firestore != null) {
                try {
                    val authResult = withTimeout(FIREBASE_TIMEOUT_MS) {
                        auth.signInWithEmailAndPassword(email, pass).await()
                    }
                    val uid = authResult.user?.uid ?: ""

                    var name = "Pengelola Lab"
                    try {
                        val doc = withTimeout(FIREBASE_TIMEOUT_MS) {
                            firestore.collection("users").document(uid).get().await()
                        }
                        if (doc.exists()) {
                            name = doc.getString("name") ?: "Pengelola Lab"
                        }
                    } catch (_: Exception) {
                    }

                    val user = User(uid = uid, name = name, email = email)
                    saveSession(user)
                    Result.success(user)
                } catch (e: Exception) {
                    val localPair = dbHelper.getUserByEmail(email)
                    if (localPair != null && localPair.second == pass) {
                        saveSession(localPair.first)
                        Result.success(localPair.first)
                    } else {
                        Result.failure(e)
                    }
                }
            } else {
                val localPair = dbHelper.getUserByEmail(email)
                if (localPair != null && localPair.second == pass) {
                    saveSession(localPair.first)
                    Result.success(localPair.first)
                } else if (!dbHelper.hasAnyUser()) {
                    Result.failure(Exception("Belum ada akun terdaftar di perangkat ini. Silakan daftar akun terlebih dahulu."))
                } else {
                    Result.failure(Exception("Email atau kata sandi tidak cocok"))
                }
            }
        }

    // Barang CRUD Operations
    suspend fun getAllBarang(): Result<List<Barang>> = withContext(Dispatchers.IO) {
        val firestore = getFirestore()
        if (firestore != null) {
            try {
                val snapshot = withTimeout(FIREBASE_TIMEOUT_MS) {
                    firestore.collection("barang").get().await()
                }
                val list = snapshot.toObjects(Barang::class.java)
                list.forEach { dbHelper.insertOrUpdateBarang(it) }
                Result.success(list)
            } catch (_: Exception) {
                Result.success(dbHelper.getAllBarang())
            }
        } else {
            Result.success(dbHelper.getAllBarang())
        }
    }

    suspend fun saveBarang(barang: Barang): Result<Boolean> = withContext(Dispatchers.IO) {
        val firestore = getFirestore()
        if (barang.id.isEmpty()) {
            barang.id = "BRG-${System.currentTimeMillis().toString().takeLast(6)}"
        }
        val userSession = getCurrentUserSession()
        if (userSession != null) {
            barang.userId = userSession.uid
        }

        dbHelper.insertOrUpdateBarang(barang)

        if (firestore != null) {
            try {
                withTimeout(FIREBASE_TIMEOUT_MS) {
                    firestore.collection("barang").document(barang.id).set(barang).await()
                }
            } catch (_: Exception) {
            }
        }
        Result.success(true)
    }

    suspend fun deleteBarang(id: String): Result<Boolean> = withContext(Dispatchers.IO) {
        val firestore = getFirestore()
        dbHelper.deleteBarang(id)

        if (firestore != null) {
            try {
                withTimeout(FIREBASE_TIMEOUT_MS) {
                    firestore.collection("barang").document(id).delete().await()
                }
            } catch (_: Exception) {
            }
        }
        Result.success(true)
    }

    // Stock Transactions
    suspend fun saveTransaction(transaction: StockTransaction): Result<Boolean> =
        withContext(Dispatchers.IO) {
            if (transaction.id.isEmpty()) {
                transaction.id = "TRX-${System.currentTimeMillis().toString().takeLast(6)}"
            }
            val userSession = getCurrentUserSession()
            if (userSession != null) {
                transaction.userId = userSession.uid
            }

            dbHelper.insertTransaction(transaction)

            val firestore = getFirestore()
            if (firestore != null) {
                try {
                    withTimeout(FIREBASE_TIMEOUT_MS) {
                        firestore.collection("transaksi_stok").document(transaction.id)
                            .set(transaction).await()
                    }
                } catch (_: Exception) {
                }
            }

            // Update barang stock
            val barang = dbHelper.getBarangById(transaction.barangId)
            if (barang != null) {
                if (transaction.type == "MASUK") {
                    barang.stock += transaction.quantity
                } else if (transaction.type == "KELUAR") {
                    barang.stock = (barang.stock - transaction.quantity).coerceAtLeast(0)
                }
                saveBarang(barang)
            }

            Result.success(true)
        }

    suspend fun getAllTransactions(): Result<List<StockTransaction>> =
        withContext(Dispatchers.IO) {
            val firestore = getFirestore()
            if (firestore != null) {
                try {
                    val snapshot = withTimeout(FIREBASE_TIMEOUT_MS) {
                        firestore.collection("transaksi_stok").get().await()
                    }
                    val list = snapshot.toObjects(StockTransaction::class.java)
                    list.forEach { dbHelper.insertTransaction(it) }
                    Result.success(list)
                } catch (_: Exception) {
                    Result.success(dbHelper.getAllTransactions())
                }
            } else {
                Result.success(dbHelper.getAllTransactions())
            }
        }
}
