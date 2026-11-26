package com.example.projectuas.data.model

import java.io.Serializable

data class Barang(
    var id: String = "",
    var name: String = "",
    var category: String = "",
    var stock: Int = 0,
    var condition: String = "Baik", // Baik, Rusak Ringan, Rusak Berat
    var location: String = "",
    var dateAdded: String = "",
    var notes: String = "",
    var imageUrl: String = "",
    var userId: String = ""
) : Serializable
