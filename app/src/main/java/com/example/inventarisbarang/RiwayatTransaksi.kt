package com.example.inventarisbarang

data class RiwayatTransaksi(
    val id:Int = 0,
    val namaBarang: String,
    val jenis: String, // MASUK / KELUAR
    val jumlah: Int,
    val tanggal: String,
    val catatan: String = ""
)
