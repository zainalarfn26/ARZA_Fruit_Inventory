package com.example.inventarisbarang

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class HomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 🔐 CEK SESSION LOGIN (WAJIB)
        val prefs = getSharedPreferences("session", MODE_PRIVATE)
        if (!prefs.getBoolean("isLogin", false)) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_home)

        val btnBarangMasuk = findViewById<Button>(R.id.btnBarangMasuk)
        val btnLihatStok = findViewById<Button>(R.id.btnLihatStok)
        val btnBarangKeluar = findViewById<Button>(R.id.btnBarangKeluar)
        val btnRiwayat = findViewById<Button>(R.id.btnRiwayat)
        val btnLogout = findViewById<ImageButton>(R.id.btnLogout)

        // ===== MENU =====
        btnBarangMasuk.setOnClickListener {
            startActivity(Intent(this, BarangMasukActivity::class.java))
        }

        btnBarangKeluar.setOnClickListener {
            startActivity(Intent(this, BarangKeluarActivity::class.java))
        }

        btnLihatStok.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }

        btnRiwayat.setOnClickListener {
            startActivity(Intent(this, RiwayatTransaksiActivity::class.java))
        }

        // ===== LOGOUT =====
        btnLogout.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Yakin ingin logout?")
                .setPositiveButton("Ya") { _, _ ->
                    getSharedPreferences("session", MODE_PRIVATE)
                        .edit().clear().apply()

                    startActivity(Intent(this, LoginActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    })
                }
                .setNegativeButton("Batal", null)
                .show()
        }

    }
}
