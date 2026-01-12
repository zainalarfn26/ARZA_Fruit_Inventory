package com.example.inventarisbarang

data class Barang(
    var id: Int = 0,
    var kode: String,
    var nama: String,
    var stok: Int,
    var harga: Int
)
