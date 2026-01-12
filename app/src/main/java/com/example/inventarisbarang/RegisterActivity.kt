package com.example.inventarisbarang

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class RegisterActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        db = DatabaseHelper(this)

        val etUsernameDaftar = findViewById<EditText>(R.id.etUsernameDaftar)
        val etPasswordDaftar = findViewById<EditText>(R.id.etPasswordDaftar)
        val etPasswordKonfirmasi = findViewById<EditText>(R.id.etPasswordKonfirmasi)
        val btnSimpanUser = findViewById<Button>(R.id.btnSimpanUser)

        btnSimpanUser.setOnClickListener {
            val username = etUsernameDaftar.text.toString().trim()
            val password = etPasswordDaftar.text.toString().trim()
            val konfirmasi = etPasswordKonfirmasi.text.toString().trim()

            if (username.isEmpty() || password.isEmpty() || konfirmasi.isEmpty()) {
                Toast.makeText(this, "Semua field harus diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != konfirmasi) {
                Toast.makeText(this, "Konfirmasi password tidak sama", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (db.isUsernameExists(username)) {
                Toast.makeText(this, "Username sudah digunakan", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val result = db.insertUser(username, password)
            if (result > 0) {
                Toast.makeText(this, "User berhasil didaftarkan", Toast.LENGTH_SHORT).show()
                finish() // kembali ke LoginActivity
            } else {
                Toast.makeText(this, "Gagal menyimpan user", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
