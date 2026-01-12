package com.example.inventarisbarang

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.card.MaterialCardView

class MainActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper

    // form
    private lateinit var etKode: EditText
    private lateinit var etNama: EditText
    private lateinit var etStok: EditText
    private lateinit var etHarga: EditText
    private lateinit var btnSimpan: Button

    // overlay
    private lateinit var overlayContainer: FrameLayout
    private lateinit var overlayBg: View
    private lateinit var formCard: MaterialCardView
    private lateinit var btnCloseForm: Button
    private lateinit var btnCloseIcon: ImageButton
    private var isFormVisible = false

    // FAB
    private lateinit var fabAdd: FloatingActionButton

    // search
    private lateinit var etSearch: EditText

    // list
    private lateinit var tvKosong: TextView
    private lateinit var rvBarang: RecyclerView
    private lateinit var barangAdapter: BarangAdapter

    private var allBarang: List<Barang> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = DatabaseHelper(this)

        // bind list + search
        etSearch = findViewById(R.id.etSearch)
        tvKosong = findViewById(R.id.tvKosong)
        rvBarang = findViewById(R.id.rvBarang)

        // bind FAB
        fabAdd = findViewById(R.id.fabAdd)

        // bind overlay + form
        overlayContainer = findViewById(R.id.overlayContainer)
        overlayBg = findViewById(R.id.overlayBg)
        formCard = findViewById(R.id.formCard)
        btnCloseForm = findViewById(R.id.btnCloseForm)
        btnCloseIcon = findViewById(R.id.btnCloseIcon)

        etKode = findViewById(R.id.etKode)
        etNama = findViewById(R.id.etNama)
        etStok = findViewById(R.id.etStok)
        etHarga = findViewById(R.id.etHarga)
        btnSimpan = findViewById(R.id.btnSimpan)

        // mode dari Home
        val mode = intent.getStringExtra("menu")
        title = when (mode) {
            "STOK" -> "Lihat Stok Barang"
            else -> "Inventaris Barang"
        }

        // recycler
        rvBarang.layoutManager = LinearLayoutManager(this)
        barangAdapter = BarangAdapter(emptyList(), object : BarangAdapter.OnItemClickListener {
            override fun onEdit(barang: Barang) = showEditDialog(barang)
            override fun onDelete(barang: Barang) = showDeleteConfirm(barang)
        })
        rvBarang.adapter = barangAdapter

        // mode STOK: sembunyikan FAB
        if (mode == "STOK") {
            fabAdd.visibility = View.GONE
        } else {
            fabAdd.visibility = View.VISIBLE
            fabAdd.setOnClickListener { showForm() }
        }

        // overlay events
        overlayBg.setOnClickListener { hideForm() }
        btnCloseForm.setOnClickListener { hideForm() }
        btnCloseIcon.setOnClickListener { hideForm() }

        btnSimpan.setOnClickListener { simpanBarang() }

        // search cepat
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val keyword = s?.toString()?.trim()?.lowercase() ?: ""
                val filtered = if (keyword.isEmpty()) allBarang
                else allBarang.filter {
                    it.nama.lowercase().contains(keyword) || it.kode.lowercase().contains(keyword)
                }
                renderList(filtered)
            }
        })

        hideForm(noAnim = true)
        reloadBarang()
    }

    private fun showForm() {
        if (isFormVisible) return
        isFormVisible = true
        overlayContainer.visibility = View.VISIBLE

        overlayBg.alpha = 0f
        formCard.alpha = 0f
        formCard.scaleX = 0.92f
        formCard.scaleY = 0.92f

        overlayBg.animate()
            .alpha(1f)
            .setDuration(160)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .start()

        formCard.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(180)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .withEndAction { etKode.requestFocus() }
            .start()
    }

    private fun hideForm(noAnim: Boolean = false) {
        isFormVisible = false

        if (noAnim) {
            overlayContainer.visibility = View.GONE
            clearForm()
            return
        }

        formCard.animate()
            .alpha(0f)
            .scaleX(0.92f)
            .scaleY(0.92f)
            .setDuration(140)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .start()

        overlayBg.animate()
            .alpha(0f)
            .setDuration(140)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .withEndAction {
                overlayContainer.visibility = View.GONE
                clearForm()
            }
            .start()
    }

    private fun clearForm() {
        etKode.text.clear()
        etNama.text.clear()
        etStok.text.clear()
        etHarga.text.clear()
    }

    private fun simpanBarang() {
        val kode = etKode.text.toString().trim()
        val nama = etNama.text.toString().trim()
        val stokStr = etStok.text.toString().trim()
        val hargaStr = etHarga.text.toString().trim()

        if (kode.isEmpty() || nama.isEmpty() || stokStr.isEmpty() || hargaStr.isEmpty()) {
            Toast.makeText(this, "Semua field harus diisi", Toast.LENGTH_SHORT).show()
            return
        }

        val stok = stokStr.toIntOrNull()
        val harga = hargaStr.toIntOrNull()
        if (stok == null || harga == null) {
            Toast.makeText(this, "Stok & Harga harus angka", Toast.LENGTH_SHORT).show()
            return
        }

        val result = db.insertBarang(Barang(kode = kode, nama = nama, stok = stok, harga = harga))
        if (result > 0) {
            Toast.makeText(this, "Data berhasil disimpan", Toast.LENGTH_SHORT).show()
            reloadBarang()
            hideForm()
        } else {
            Toast.makeText(this, "Gagal menyimpan data", Toast.LENGTH_SHORT).show()
        }
    }

    private fun reloadBarang() {
        allBarang = db.getAllBarang()
        val keyword = etSearch.text?.toString()?.trim()?.lowercase() ?: ""
        val filtered = if (keyword.isEmpty()) allBarang
        else allBarang.filter {
            it.nama.lowercase().contains(keyword) || it.kode.lowercase().contains(keyword)
        }
        renderList(filtered)
    }

    private fun renderList(list: List<Barang>) {
        if (list.isEmpty()) {
            tvKosong.visibility = View.VISIBLE
            rvBarang.visibility = View.GONE
        } else {
            tvKosong.visibility = View.GONE
            rvBarang.visibility = View.VISIBLE
            barangAdapter.setData(list)
        }
    }

    private fun showEditDialog(barang: Barang) {
        val dialogView = LayoutInflater.from(this)
            .inflate(R.layout.dialog_edit_barang, null)

        val etKodeEdit = dialogView.findViewById<EditText>(R.id.etKodeEdit)
        val etNamaEdit = dialogView.findViewById<EditText>(R.id.etNamaEdit)
        val etStokEdit = dialogView.findViewById<EditText>(R.id.etStokEdit)
        val etHargaEdit = dialogView.findViewById<EditText>(R.id.etHargaEdit)

        val btnCloseEdit = dialogView.findViewById<ImageButton>(R.id.btnCloseEdit)
        val btnBatalEdit = dialogView.findViewById<Button>(R.id.btnBatalEdit)
        val btnSimpanEdit = dialogView.findViewById<Button>(R.id.btnSimpanEdit)

        // isi data lama
        etKodeEdit.setText(barang.kode)
        etNamaEdit.setText(barang.nama)
        etStokEdit.setText(barang.stok.toString())
        etHargaEdit.setText(barang.harga.toString())

        // buat dialog
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        // biar sudut dialog ikut rounded & tidak ada background kotak
        dialog.setOnShowListener {
            dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        }

        // tombol tutup (X) & batal
        btnCloseEdit.setOnClickListener { dialog.dismiss() }
        btnBatalEdit.setOnClickListener { dialog.dismiss() }

        // simpan
        btnSimpanEdit.setOnClickListener {
            val kodeBaru = etKodeEdit.text.toString().trim()
            val namaBaru = etNamaEdit.text.toString().trim()
            val stokBaru = etStokEdit.text.toString().trim().toIntOrNull()
            val hargaBaru = etHargaEdit.text.toString().trim().toIntOrNull()

            if (kodeBaru.isEmpty() || namaBaru.isEmpty() || stokBaru == null || hargaBaru == null) {
                Toast.makeText(this, "Semua field harus diisi dengan benar", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val result = db.updateBarang(
                Barang(
                    id = barang.id,
                    kode = kodeBaru,
                    nama = namaBaru,
                    stok = stokBaru,
                    harga = hargaBaru
                )
            )

            if (result > 0) {
                Toast.makeText(this, "Data berhasil diupdate", Toast.LENGTH_SHORT).show()
                reloadBarang()
                dialog.dismiss()
            } else {
                Toast.makeText(this, "Gagal update data", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.show()
    }


    private fun showDeleteConfirm(barang: Barang) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Barang")
            .setMessage("Yakin ingin menghapus ${barang.nama}?")
            .setPositiveButton("Hapus") { _, _ ->
                val result = db.deleteBarang(barang.id)
                if (result > 0) {
                    Toast.makeText(this, "Data berhasil dihapus", Toast.LENGTH_SHORT).show()
                    reloadBarang()
                } else {
                    Toast.makeText(this, "Gagal menghapus data", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onBackPressed() {
        if (overlayContainer.visibility == View.VISIBLE) hideForm()
        else super.onBackPressed()
    }
}
