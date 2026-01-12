package com.example.inventarisbarang

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.*

class BarangKeluarActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private lateinit var spBarang: Spinner
    private lateinit var etJumlah: EditText
    private lateinit var etCatatan: EditText
    private lateinit var btnPlus: TextView
    private lateinit var btnMinus: TextView
    private lateinit var btnSimpan: Button
    private lateinit var tvInfo: TextView
    private lateinit var tvHelper: TextView


    private var listBarang: List<Barang> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_barang_keluar)

        db = DatabaseHelper(this)

        spBarang = findViewById(R.id.spBarang)
        etJumlah = findViewById(R.id.etJumlah)
        etCatatan = findViewById(R.id.etCatatan)
        btnPlus = findViewById(R.id.btnPlus)
        btnMinus = findViewById(R.id.btnMinus)
        btnSimpan = findViewById(R.id.btnSimpanKeluar)
        tvInfo = findViewById(R.id.tvInfo)
        tvHelper = findViewById(R.id.tvHelper)

        loadBarangToSpinner()
        setJumlah(0)

        btnMinus.setOnClickListener { setJumlah(getJumlah() - 1) }
        btnPlus.setOnClickListener { setJumlah(getJumlah() + 1) }

        spBarang.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                if (listBarang.isNotEmpty()) {
                    val barang = listBarang[position]
                    tvInfo.text = "Stok saat ini: ${barang.stok}"
                    tvHelper.text = "Maksimal keluar: ${barang.stok}"
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        btnSimpan.setOnClickListener {
            val pos = spBarang.selectedItemPosition
            if (pos < 0 || listBarang.isEmpty()) {
                Toast.makeText(this, "Barang belum ada", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val barang = listBarang[pos]
            val jumlah = getJumlah()

            if (jumlah <= 0) {
                Toast.makeText(this, "Jumlah harus > 0", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (jumlah > barang.stok) {
                Toast.makeText(this, "Stok tidak cukup! Maks: ${barang.stok}", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val tanggal = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
            val catatan = etCatatan.text.toString().trim()

            val sukses = db.tambahBarangKeluar(barang.id, jumlah, tanggal, catatan)
            if (sukses) {
                Toast.makeText(this, "Barang keluar berhasil, stok berkurang", Toast.LENGTH_SHORT).show()
                setJumlah(0)
                etCatatan.text.clear()
                loadBarangToSpinner()
            } else {
                Toast.makeText(this, "Gagal! Stok tidak cukup / transaksi gagal", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadBarangToSpinner() {
        listBarang = db.getAllBarang().reversed()
        val labels = listBarang.map { "${it.nama} (Stok: ${it.stok})" }

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, labels)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spBarang.adapter = adapter

        if (listBarang.isNotEmpty()) {
            val barang = listBarang[0]
            tvInfo.text = "Stok saat ini: ${barang.stok}"
            tvHelper.text = "Maksimal keluar: ${barang.stok}"
        } else {
            tvInfo.text = "Stok saat ini: -"
            tvHelper.text = "Pastikan jumlah tidak melebihi stok."
        }
    }

    private fun getJumlah(): Int = etJumlah.text.toString().trim().toIntOrNull() ?: 0

    private fun setJumlah(value: Int) {
        val v = value.coerceAtLeast(0)
        etJumlah.setText(v.toString())
        etJumlah.setSelection(etJumlah.text.length)
    }
}
