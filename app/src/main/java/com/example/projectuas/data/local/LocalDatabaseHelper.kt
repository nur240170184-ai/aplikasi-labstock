package com.example.projectuas.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.projectuas.data.model.Barang
import com.example.projectuas.data.model.StockTransaction
import com.example.projectuas.data.model.User

class LocalDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "labstock.db"
        private const val DATABASE_VERSION = 1

        private const val TABLE_USERS = "users"
        private const val TABLE_BARANG = "barang"
        private const val TABLE_TRANSACTIONS = "transactions"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createUsers = """
            CREATE TABLE $TABLE_USERS (
                uid TEXT PRIMARY KEY,
                name TEXT,
                email TEXT,
                password TEXT
            )
        """.trimIndent()

        val createBarang = """
            CREATE TABLE $TABLE_BARANG (
                id TEXT PRIMARY KEY,
                name TEXT,
                category TEXT,
                stock INTEGER,
                condition TEXT,
                location TEXT,
                dateAdded TEXT,
                notes TEXT,
                imageUrl TEXT,
                userId TEXT
            )
        """.trimIndent()

        val createTransactions = """
            CREATE TABLE $TABLE_TRANSACTIONS (
                id TEXT PRIMARY KEY,
                barangId TEXT,
                barangName TEXT,
                type TEXT,
                quantity INTEGER,
                date TEXT,
                notes TEXT,
                userId TEXT
            )
        """.trimIndent()

        db.execSQL(createUsers)
        db.execSQL(createBarang)
        db.execSQL(createTransactions)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_BARANG")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TRANSACTIONS")
        onCreate(db)
    }

    // User Operations
    fun insertUser(user: User, passwordHash: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("uid", user.uid)
            put("name", user.name)
            put("email", user.email.trim().lowercase())
            put("password", passwordHash)
        }
        val res = db.insertWithOnConflict(TABLE_USERS, null, values, SQLiteDatabase.CONFLICT_REPLACE)
        return res != -1L
    }

    fun getUserByEmail(email: String): Pair<User, String>? {
        val db = readableDatabase
        val normalizedEmail = email.trim().lowercase()
        val cursor = db.query(TABLE_USERS, null, "LOWER(email) = ?", arrayOf(normalizedEmail), null, null, null)
        return cursor.use {
            if (it.moveToFirst()) {
                val uid = it.getString(it.getColumnIndexOrThrow("uid"))
                val name = it.getString(it.getColumnIndexOrThrow("name"))
                val em = it.getString(it.getColumnIndexOrThrow("email"))
                val pass = it.getString(it.getColumnIndexOrThrow("password"))
                Pair(User(uid, name, em), pass)
            } else null
        }
    }

    fun hasAnyUser(): Boolean {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT 1 FROM $TABLE_USERS LIMIT 1", null)
        return cursor.use { it.moveToFirst() }
    }

    // Barang CRUD
    fun insertOrUpdateBarang(barang: Barang): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("id", barang.id)
            put("name", barang.name)
            put("category", barang.category)
            put("stock", barang.stock)
            put("condition", barang.condition)
            put("location", barang.location)
            put("dateAdded", barang.dateAdded)
            put("notes", barang.notes)
            put("imageUrl", barang.imageUrl)
            put("userId", barang.userId)
        }
        val res = db.insertWithOnConflict(TABLE_BARANG, null, values, SQLiteDatabase.CONFLICT_REPLACE)
        return res != -1L
    }

    fun getAllBarang(): List<Barang> {
        val list = mutableListOf<Barang>()
        val db = readableDatabase
        val cursor = db.query(TABLE_BARANG, null, null, null, null, null, "id DESC")
        cursor.use { c ->
            while (c.moveToNext()) {
                list.add(
                    Barang(
                        id = c.getString(c.getColumnIndexOrThrow("id")),
                        name = c.getString(c.getColumnIndexOrThrow("name")),
                        category = c.getString(c.getColumnIndexOrThrow("category")),
                        stock = c.getInt(c.getColumnIndexOrThrow("stock")),
                        condition = c.getString(c.getColumnIndexOrThrow("condition")),
                        location = c.getString(c.getColumnIndexOrThrow("location")),
                        dateAdded = c.getString(c.getColumnIndexOrThrow("dateAdded")),
                        notes = c.getString(c.getColumnIndexOrThrow("notes")),
                        imageUrl = c.getString(c.getColumnIndexOrThrow("imageUrl")),
                        userId = c.getString(c.getColumnIndexOrThrow("userId"))
                    )
                )
            }
        }
        return list
    }

    fun getBarangById(id: String): Barang? {
        val db = readableDatabase
        val cursor = db.query(TABLE_BARANG, null, "id = ?", arrayOf(id), null, null, null)
        return cursor.use { c ->
            if (c.moveToFirst()) {
                Barang(
                    id = c.getString(c.getColumnIndexOrThrow("id")),
                    name = c.getString(c.getColumnIndexOrThrow("name")),
                    category = c.getString(c.getColumnIndexOrThrow("category")),
                    stock = c.getInt(c.getColumnIndexOrThrow("stock")),
                    condition = c.getString(c.getColumnIndexOrThrow("condition")),
                    location = c.getString(c.getColumnIndexOrThrow("location")),
                    dateAdded = c.getString(c.getColumnIndexOrThrow("dateAdded")),
                    notes = c.getString(c.getColumnIndexOrThrow("notes")),
                    imageUrl = c.getString(c.getColumnIndexOrThrow("imageUrl")),
                    userId = c.getString(c.getColumnIndexOrThrow("userId"))
                )
            } else null
        }
    }

    fun deleteBarang(id: String): Boolean {
        val db = writableDatabase
        return db.delete(TABLE_BARANG, "id = ?", arrayOf(id)) > 0
    }

    // Transactions
    fun insertTransaction(trans: StockTransaction): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("id", trans.id)
            put("barangId", trans.barangId)
            put("barangName", trans.barangName)
            put("type", trans.type)
            put("quantity", trans.quantity)
            put("date", trans.date)
            put("notes", trans.notes)
            put("userId", trans.userId)
        }
        val res = db.insertWithOnConflict(TABLE_TRANSACTIONS, null, values, SQLiteDatabase.CONFLICT_REPLACE)
        return res != -1L
    }

    fun getAllTransactions(): List<StockTransaction> {
        val list = mutableListOf<StockTransaction>()
        val db = readableDatabase
        val cursor = db.query(TABLE_TRANSACTIONS, null, null, null, null, null, "id DESC")
        cursor.use { c ->
            while (c.moveToNext()) {
                list.add(
                    StockTransaction(
                        id = c.getString(c.getColumnIndexOrThrow("id")),
                        barangId = c.getString(c.getColumnIndexOrThrow("barangId")),
                        barangName = c.getString(c.getColumnIndexOrThrow("barangName")),
                        type = c.getString(c.getColumnIndexOrThrow("type")),
                        quantity = c.getInt(c.getColumnIndexOrThrow("quantity")),
                        date = c.getString(c.getColumnIndexOrThrow("date")),
                        notes = c.getString(c.getColumnIndexOrThrow("notes")),
                        userId = c.getString(c.getColumnIndexOrThrow("userId"))
                    )
                )
            }
        }
        return list
    }
}
