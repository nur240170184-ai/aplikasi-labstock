package com.example.projectuas.data.model

import java.io.Serializable

data class StockTransaction(
    var id: String = "",
    var barangId: String = "",
    var barangName: String = "",
    var type: String = "MASUK", // MASUK or KELUAR
    var quantity: Int = 0,
    var date: String = "",
    var notes: String = "",
    var userId: String = ""
) : Serializable
