package com.example.sampahkrj

// Data class ini akan digunakan di semua bagian aplikasi yang berhubungan dengan data setoran.
data class Setoran(
    val nama: String = "",
    val kategori: String = "",
    val berat: String = "",
    val harga: String = "",
    val tanggal: String = "",
    val alamat: String = "",
    val catatan: String = ""
)
