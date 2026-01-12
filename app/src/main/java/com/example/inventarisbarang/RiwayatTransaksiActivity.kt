package com.example.inventarisbarang

import android.app.AlertDialog
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.Environment
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.NumberPicker
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import android.content.Intent
import android.net.Uri
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts


class RiwayatTransaksiActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private lateinit var rv: RecyclerView
    private lateinit var tvKosong: TextView
    private lateinit var adapter: RiwayatAdapter

    private lateinit var chipGroup: ChipGroup
    private lateinit var chipAll: Chip
    private lateinit var chipMasuk: Chip
    private lateinit var chipKeluar: Chip
    private lateinit var etSearchRiwayat: EditText
    // summary
    private lateinit var tvTotalValue: TextView
    private lateinit var tvMasukValue: TextView
    private lateinit var tvKeluarValue: TextView
    // actions
    private lateinit var btnPickMonth: MaterialButton
    private lateinit var btnExportCsv: MaterialButton
    private lateinit var btnExportPdf: MaterialButton
    private lateinit var createCsvLauncher: ActivityResultLauncher<String>
    private lateinit var createPdfLauncher: ActivityResultLauncher<String>

    // state filter
    private var currentJenisFilter = "ALL"
    // filter bulan aktif
    private var selectedYear: Int = 0
    private var selectedMonth: Int = 0 // 1..12

    // base list by month + jenis (tanpa search)
    private var baseList: List<RiwayatTransaksi> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_riwayat_transaksi)

        createCsvLauncher = registerForActivityResult(
            ActivityResultContracts.CreateDocument("text/csv")
        ) { uri ->
            if (uri != null) {
                saveCsvToUri(uri)
            }
        }

        createPdfLauncher = registerForActivityResult(
            ActivityResultContracts.CreateDocument("application/pdf")
        ) { uri ->
            if (uri != null) {
                savePdfToUri(uri)
            }
        }

        db = DatabaseHelper(this)

        // bind
        rv = findViewById(R.id.rvRiwayat)
        tvKosong = findViewById(R.id.tvKosong)

        chipGroup = findViewById(R.id.chipGroupFilter)
        chipAll = findViewById(R.id.chipAll)
        chipMasuk = findViewById(R.id.chipMasuk)
        chipKeluar = findViewById(R.id.chipKeluar)

        etSearchRiwayat = findViewById(R.id.etSearchRiwayat)

        tvTotalValue = findViewById(R.id.tvTotalValue)
        tvMasukValue = findViewById(R.id.tvMasukValue)
        tvKeluarValue = findViewById(R.id.tvKeluarValue)

        btnPickMonth = findViewById(R.id.btnPickMonth)
        btnExportCsv = findViewById(R.id.btnExportCsv)
        btnExportPdf = findViewById(R.id.btnExportPdf)

        rv.layoutManager = LinearLayoutManager(this)
        adapter = RiwayatAdapter(emptyList())
        rv.adapter = adapter

        // default: bulan sekarang
        val cal = Calendar.getInstance()
        selectedYear = cal.get(Calendar.YEAR)
        selectedMonth = cal.get(Calendar.MONTH) + 1
        updatePickMonthButtonText()

        // load awal
        loadBaseList()
        applySearchAndRender()

        // chip jenis
        chipGroup.setOnCheckedChangeListener { _, checkedId ->
            currentJenisFilter = when (checkedId) {
                R.id.chipMasuk -> "MASUK"
                R.id.chipKeluar -> "KELUAR"
                else -> "ALL"
            }
            loadBaseList()
            applySearchAndRender()
        }

        // search realtime
        etSearchRiwayat.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                applySearchAndRender()
            }
        })

        // pilih bulan
        btnPickMonth.setOnClickListener {
            showMonthPickerDialog()
        }
        btnExportCsv.setOnClickListener {
            val fileName = "riwayat_${selectedYear}_${"%02d".format(selectedMonth)}.csv"
            createCsvLauncher.launch(fileName)
        }

        btnExportPdf.setOnClickListener {
            val fileName = "laporan_riwayat_${selectedYear}_${"%02d".format(selectedMonth)}.pdf"
            createPdfLauncher.launch(fileName)
        }
    }

    private fun updatePickMonthButtonText() {
        val monthName = SimpleDateFormat("MMMM", Locale("id", "ID")).format(
            Calendar.getInstance().apply {
                set(Calendar.YEAR, selectedYear)
                set(Calendar.MONTH, selectedMonth - 1)
                set(Calendar.DAY_OF_MONTH, 1)
            }.time
        )
        btnPickMonth.text = "$monthName $selectedYear"
    }

    /**
     * Ambil data by bulan + filter jenis (ALL/MASUK/KELUAR) dari DB
     * lalu update summary berdasarkan bulan yang dipilih (bukan semua data).
     */
    private fun loadBaseList() {
        // data bulan terpilih (semua jenis untuk summary)
        val allByMonth = db.getRiwayatByMonth(selectedYear, selectedMonth)

        // summary bulan
        val total = allByMonth.size
        val totalMasuk = allByMonth.count { it.jenis.equals("MASUK", true) }
        val totalKeluar = allByMonth.count { it.jenis.equals("KELUAR", true) }

        tvTotalValue.text = total.toString()
        tvMasukValue.text = "Masuk: $totalMasuk"
        tvKeluarValue.text = "Keluar: $totalKeluar"

        // baseList sesuai chip
        baseList = when (currentJenisFilter) {
            "MASUK" -> allByMonth.filter { it.jenis.equals("MASUK", true) }
            "KELUAR" -> allByMonth.filter { it.jenis.equals("KELUAR", true) }
            else -> allByMonth
        }
    }

    private fun applySearchAndRender() {
        val keyword = etSearchRiwayat.text?.toString()?.trim()?.lowercase() ?: ""

        val filtered = if (keyword.isEmpty()) {
            baseList
        } else {
            baseList.filter {
                it.namaBarang.lowercase().contains(keyword) ||
                        (it.catatan?.lowercase()?.contains(keyword) == true) ||
                        it.jenis.lowercase().contains(keyword)
            }
        }

        if (filtered.isEmpty()) {
            tvKosong.visibility = View.VISIBLE
            rv.visibility = View.GONE
            adapter.setData(emptyList())
        } else {
            tvKosong.visibility = View.GONE
            rv.visibility = View.VISIBLE
            adapter.setData(filtered)
        }
    }

    // =========================
    // Month Picker Dialog (CUSTOM)
    // =========================
    private fun showMonthPickerDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_month_picker, null)

        val npMonth = dialogView.findViewById<NumberPicker>(R.id.npMonth)
        val npYear = dialogView.findViewById<NumberPicker>(R.id.npYear)

        val months = arrayOf(
            "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
            "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
        )

        npMonth.minValue = 1
        npMonth.maxValue = 12
        npMonth.displayedValues = months
        npMonth.value = selectedMonth

        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        npYear.minValue = currentYear - 5
        npYear.maxValue = currentYear + 5
        npYear.value = selectedYear

        AlertDialog.Builder(this)
            .setTitle("Pilih Bulan")
            .setView(dialogView)
            .setPositiveButton("Terapkan") { _, _ ->
                selectedMonth = npMonth.value
                selectedYear = npYear.value
                updatePickMonthButtonText()
                loadBaseList()
                applySearchAndRender()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    // =========================
    // Export CSV (Detail)
    // =========================
    private fun saveCsvToUri(uri: Uri) {
        val listToExport = getCurrentDisplayedList()
        if (listToExport.isEmpty()) {
            Toast.makeText(this, "Data kosong, tidak bisa export CSV", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { writer ->
                writer.appendLine("tanggal,jenis,nama_barang,jumlah,catatan")
                for (item in listToExport) {
                    writer.appendLine(
                        "${safeCsv(item.tanggal)}," +
                                "${safeCsv(item.jenis)}," +
                                "${safeCsv(item.namaBarang)}," +
                                "${item.jumlah}," +
                                "${safeCsv(item.catatan ?: "")}"
                    )
                }
            }
            Toast.makeText(this, "CSV berhasil disimpan ✅", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Gagal export CSV: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }


    private fun safeCsv(text: String): String {
        // bungkus dengan quotes kalau mengandung koma/enter/quotes
        val t = text.replace("\"", "\"\"")
        return if (t.contains(",") || t.contains("\n") || t.contains("\"")) "\"$t\"" else t
    }

    // =========================
    // Export PDF (Detail)
    // =========================
    private fun savePdfToUri(uri: Uri) {
        val listToExport = getCurrentDisplayedList()
        if (listToExport.isEmpty()) {
            Toast.makeText(this, "Data kosong, tidak bisa export PDF", Toast.LENGTH_SHORT).show()
            return
        }

        val monthLabel = SimpleDateFormat("MMMM yyyy", Locale("id", "ID")).format(
            Calendar.getInstance().apply {
                set(Calendar.YEAR, selectedYear)
                set(Calendar.MONTH, selectedMonth - 1)
                set(Calendar.DAY_OF_MONTH, 1)
            }.time
        )

        val pdf = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val margin = 32

        val paintTitle = Paint().apply { textSize = 16f; isFakeBoldText = true }
        val paintSub = Paint().apply { textSize = 10f }
        val paintHeader = Paint().apply { textSize = 10f; isFakeBoldText = true }
        val paintText = Paint().apply { textSize = 10f }
        val paintLine = Paint().apply { strokeWidth = 1f }

        var pageNumber = 1
        var y = margin

        fun startNewPage(): Pair<PdfDocument.Page, Canvas> {
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            val page = pdf.startPage(pageInfo)
            val canvas = page.canvas

            y = margin
            canvas.drawText("Laporan Riwayat Transaksi (Detail)", margin.toFloat(), y.toFloat(), paintTitle)
            y += 18
            canvas.drawText("Periode: $monthLabel", margin.toFloat(), y.toFloat(), paintSub)
            y += 14
            canvas.drawLine(margin.toFloat(), y.toFloat(), (pageWidth - margin).toFloat(), y.toFloat(), paintLine)
            y += 14

            canvas.drawText("Tanggal", margin.toFloat(), y.toFloat(), paintHeader)
            canvas.drawText("Jenis", 170f, y.toFloat(), paintHeader)
            canvas.drawText("Barang", 240f, y.toFloat(), paintHeader)
            canvas.drawText("Jumlah", 420f, y.toFloat(), paintHeader)
            canvas.drawText("Catatan", 470f, y.toFloat(), paintHeader)
            y += 12

            canvas.drawLine(margin.toFloat(), y.toFloat(), (pageWidth - margin).toFloat(), y.toFloat(), paintLine)
            y += 14

            return page to canvas
        }

        var (page, canvas) = startNewPage()

        for (item in listToExport) {
            if (y > pageHeight - margin - 40) {
                pdf.finishPage(page)
                pageNumber++
                val pair = startNewPage()
                page = pair.first
                canvas = pair.second
            }

            canvas.drawText(item.tanggal, margin.toFloat(), y.toFloat(), paintText)
            canvas.drawText(item.jenis, 170f, y.toFloat(), paintText)
            canvas.drawText(item.namaBarang, 240f, y.toFloat(), paintText)
            canvas.drawText(item.jumlah.toString(), 430f, y.toFloat(), paintText)
            canvas.drawText(item.catatan ?: "-", 470f, y.toFloat(), paintText)

            y += 16
        }

        pdf.finishPage(page)

        try {
            contentResolver.openOutputStream(uri)?.use { out ->
                pdf.writeTo(out)
            }
            Toast.makeText(this, "PDF berhasil disimpan ✅", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Gagal export PDF: ${e.message}", Toast.LENGTH_LONG).show()
        } finally {
            pdf.close()
        }
    }


    /**
     * Export harus sesuai kondisi tampilan:
     * - filter bulan aktif
     * - chip jenis aktif
     * - search aktif
     */
    private fun getCurrentDisplayedList(): List<RiwayatTransaksi> {
        val keyword = etSearchRiwayat.text?.toString()?.trim()?.lowercase() ?: ""
        return if (keyword.isEmpty()) {
            baseList
        } else {
            baseList.filter {
                it.namaBarang.lowercase().contains(keyword) ||
                        (it.catatan?.lowercase()?.contains(keyword) == true) ||
                        it.jenis.lowercase().contains(keyword)
            }
        }
    }
}
