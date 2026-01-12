package com.example.inventarisbarang

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.util.Locale

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "inventaris.db"
        // naikkan versi DB karena kita menambah tabel baru
        private const val DATABASE_VERSION = 4

        const val COLUMN_MASUK_CATATAN = "catatan"
        const val COLUMN_KELUAR_CATATAN = "catatan"

        // Tabel transaksi barang masuk
        const val TABLE_MASUK = "barang_masuk"
        const val COLUMN_MASUK_ID = "id"
        const val COLUMN_MASUK_BARANG_ID = "barang_id"
        const val COLUMN_MASUK_JUMLAH = "jumlah"
        const val COLUMN_MASUK_TANGGAL = "tanggal"

        // Tabel transaksi barang keluar
        const val TABLE_KELUAR = "barang_keluar"
        const val COLUMN_KELUAR_ID = "id"
        const val COLUMN_KELUAR_BARANG_ID = "barang_id"
        const val COLUMN_KELUAR_JUMLAH = "jumlah"
        const val COLUMN_KELUAR_TANGGAL = "tanggal"

        // Tabel barang
        const val TABLE_BARANG = "barang"
        const val COLUMN_ID = "id"
        const val COLUMN_KODE = "kode"
        const val COLUMN_NAMA = "nama"
        const val COLUMN_STOK = "stok"
        const val COLUMN_HARGA = "harga"

        // Tabel users
        const val TABLE_USERS = "users"
        const val COLUMN_USER_ID = "id"
        const val COLUMN_USER_USERNAME = "username"
        const val COLUMN_USER_PASSWORD = "password"
    }

    override fun onCreate(db: SQLiteDatabase) {
        createTableBarang(db)
        createTableUsers(db)
        createTableMasuk(db)
        createTableKeluar(db)
    }

    private fun createTableBarang(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE IF NOT EXISTS $TABLE_BARANG (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_KODE TEXT,
                $COLUMN_NAMA TEXT,
                $COLUMN_STOK INTEGER,
                $COLUMN_HARGA INTEGER
            );
        """.trimIndent()

        db.execSQL(createTable)
    }

    private fun createTableUsers(db: SQLiteDatabase) {
        val createUsers = """
            CREATE TABLE IF NOT EXISTS $TABLE_USERS (
                $COLUMN_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_USER_USERNAME TEXT UNIQUE,
                $COLUMN_USER_PASSWORD TEXT
            );
        """.trimIndent()

        db.execSQL(createUsers)

        // optional: buat user admin default kalau belum ada user
        val countCursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_USERS", null)
        var jumlah = 0
        if (countCursor.moveToFirst()) {
            jumlah = countCursor.getInt(0)
        }
        countCursor.close()

        if (jumlah == 0) {
            val values = ContentValues().apply {
                put(COLUMN_USER_USERNAME, "admin")
                put(COLUMN_USER_PASSWORD, "123456")
            }
            db.insert(TABLE_USERS, null, values)
        }
    }

    private fun createTableMasuk(db: SQLiteDatabase) {
        val sql = """
        CREATE TABLE IF NOT EXISTS $TABLE_MASUK (
            $COLUMN_MASUK_ID INTEGER PRIMARY KEY AUTOINCREMENT,
            $COLUMN_MASUK_BARANG_ID INTEGER,
            $COLUMN_MASUK_JUMLAH INTEGER,
            $COLUMN_MASUK_TANGGAL TEXT,
            $COLUMN_MASUK_CATATAN TEXT,
            FOREIGN KEY($COLUMN_MASUK_BARANG_ID) REFERENCES $TABLE_BARANG($COLUMN_ID)
        );
    """.trimIndent()
        db.execSQL(sql)
    }


    private fun createTableKeluar(db: SQLiteDatabase) {
        val sql = """
        CREATE TABLE IF NOT EXISTS $TABLE_KELUAR (
            $COLUMN_KELUAR_ID INTEGER PRIMARY KEY AUTOINCREMENT,
            $COLUMN_KELUAR_BARANG_ID INTEGER,
            $COLUMN_KELUAR_JUMLAH INTEGER,
            $COLUMN_KELUAR_TANGGAL TEXT,
            $COLUMN_KELUAR_CATATAN TEXT,
            FOREIGN KEY($COLUMN_KELUAR_BARANG_ID) REFERENCES $TABLE_BARANG($COLUMN_ID)
        );
    """.trimIndent()
        db.execSQL(sql)
    }


    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            createTableUsers(db)
        }
        if (oldVersion < 3) {
            createTableMasuk(db)
            createTableKeluar(db)
        }
        if (oldVersion < 4) {
            // Tambah kolom catatan untuk DB lama
            db.execSQL("ALTER TABLE $TABLE_MASUK ADD COLUMN $COLUMN_MASUK_CATATAN TEXT")
            db.execSQL("ALTER TABLE $TABLE_KELUAR ADD COLUMN $COLUMN_KELUAR_CATATAN TEXT")
        }
    }


    // ================= BARANG (CRUD) =================

    fun insertBarang(barang: Barang): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_KODE, barang.kode)
            put(COLUMN_NAMA, barang.nama)
            put(COLUMN_STOK, barang.stok)
            put(COLUMN_HARGA, barang.harga)
        }
        val result = db.insert(TABLE_BARANG, null, values)
        db.close()
        return result
    }

    fun getAllBarang(): List<Barang> {
        val list = mutableListOf<Barang>()
        val query = "SELECT * FROM $TABLE_BARANG ORDER BY $COLUMN_ID DESC"

        val db = this.readableDatabase
        val cursor: Cursor = db.rawQuery(query, null)

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID))
                val kode = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_KODE))
                val nama = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAMA))
                val stok = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_STOK))
                val harga = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_HARGA))

                val barang = Barang(id, kode, nama, stok, harga)
                list.add(barang)
            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()
        return list
    }

    fun updateBarang(barang: Barang): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_KODE, barang.kode)
            put(COLUMN_NAMA, barang.nama)
            put(COLUMN_STOK, barang.stok)
            put(COLUMN_HARGA, barang.harga)
        }
        val result = db.update(
            TABLE_BARANG,
            values,
            "$COLUMN_ID = ?",
            arrayOf(barang.id.toString())
        )
        db.close()
        return result
    }

    fun deleteBarang(id: Int): Int {
        val db = this.writableDatabase
        val result = db.delete(
            TABLE_BARANG,
            "$COLUMN_ID = ?",
            arrayOf(id.toString())
        )
        db.close()
        return result
    }


    fun updateStokBarang(barangId: Int, stokBaru: Int): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_STOK, stokBaru)
        }
        val result = db.update(
            TABLE_BARANG,
            values,
            "$COLUMN_ID = ?",
            arrayOf(barangId.toString())
        )
        db.close()
        return result
    }

    fun tambahBarangMasuk(barangId: Int, jumlah: Int, tanggal: String, catatan: String): Boolean {
        val db = this.writableDatabase
        db.beginTransaction()
        try {
            val cursor = db.rawQuery(
                "SELECT $COLUMN_STOK FROM $TABLE_BARANG WHERE $COLUMN_ID = ?",
                arrayOf(barangId.toString())
            )
            if (!cursor.moveToFirst()) {
                cursor.close()
                return false
            }
            val stokSekarang = cursor.getInt(0)
            cursor.close()

            val stokBaru = stokSekarang + jumlah

            val valuesStok = ContentValues().apply { put(COLUMN_STOK, stokBaru) }
            db.update(TABLE_BARANG, valuesStok, "$COLUMN_ID = ?", arrayOf(barangId.toString()))

            val valuesMasuk = ContentValues().apply {
                put(COLUMN_MASUK_BARANG_ID, barangId)
                put(COLUMN_MASUK_JUMLAH, jumlah)
                put(COLUMN_MASUK_TANGGAL, tanggal)
                put(COLUMN_MASUK_CATATAN, catatan)
            }
            db.insert(TABLE_MASUK, null, valuesMasuk)

            db.setTransactionSuccessful()
            return true
        } finally {
            db.endTransaction()
            db.close()
        }
    }


    fun tambahBarangKeluar(barangId: Int, jumlah: Int, tanggal: String, catatan: String): Boolean {
        val db = this.writableDatabase
        db.beginTransaction()
        try {
            val cursor = db.rawQuery(
                "SELECT $COLUMN_STOK FROM $TABLE_BARANG WHERE $COLUMN_ID = ?",
                arrayOf(barangId.toString())
            )
            if (!cursor.moveToFirst()) {
                cursor.close()
                return false
            }
            val stokSekarang = cursor.getInt(0)
            cursor.close()

            if (jumlah > stokSekarang) return false

            val stokBaru = stokSekarang - jumlah

            val valuesStok = ContentValues().apply { put(COLUMN_STOK, stokBaru) }
            db.update(TABLE_BARANG, valuesStok, "$COLUMN_ID = ?", arrayOf(barangId.toString()))

            val valuesKeluar = ContentValues().apply {
                put(COLUMN_KELUAR_BARANG_ID, barangId)
                put(COLUMN_KELUAR_JUMLAH, jumlah)
                put(COLUMN_KELUAR_TANGGAL, tanggal)
                put(COLUMN_KELUAR_CATATAN, catatan)
            }
            db.insert(TABLE_KELUAR, null, valuesKeluar)

            db.setTransactionSuccessful()
            return true
        } finally {
            db.endTransaction()
            db.close()
        }
    }

    fun getRiwayatByMonth(year: Int, month: Int): List<RiwayatTransaksi> {
        val list = mutableListOf<RiwayatTransaksi>()
        val db = this.readableDatabase
        val ym = String.format(Locale.getDefault(), "%04d-%02d", year, month)

        val queryMasuk = """
        SELECT 
            m.$COLUMN_MASUK_ID AS id,
            m.$COLUMN_MASUK_TANGGAL AS tanggal,
            'MASUK' AS jenis,
            b.$COLUMN_NAMA AS nama_barang,
            m.$COLUMN_MASUK_JUMLAH AS jumlah,
            m.$COLUMN_MASUK_CATATAN AS catatan
        FROM $TABLE_MASUK m
        JOIN $TABLE_BARANG b ON m.$COLUMN_MASUK_BARANG_ID = b.$COLUMN_ID
        WHERE m.$COLUMN_MASUK_TANGGAL LIKE ?
    """.trimIndent()

        val queryKeluar = """
        SELECT 
            k.$COLUMN_KELUAR_ID AS id,
            k.$COLUMN_KELUAR_TANGGAL AS tanggal,
            'KELUAR' AS jenis,
            b.$COLUMN_NAMA AS nama_barang,
            k.$COLUMN_KELUAR_JUMLAH AS jumlah,
            k.$COLUMN_KELUAR_CATATAN AS catatan
        FROM $TABLE_KELUAR k
        JOIN $TABLE_BARANG b ON k.$COLUMN_KELUAR_BARANG_ID = b.$COLUMN_ID
        WHERE k.$COLUMN_KELUAR_TANGGAL LIKE ?
    """.trimIndent()

        val unionQuery = """
        $queryMasuk
        UNION ALL
        $queryKeluar
        ORDER BY tanggal DESC
    """.trimIndent()

        val cursor = db.rawQuery(unionQuery, arrayOf("$ym%", "$ym%"))

        if (cursor.moveToFirst()) {
            do {
                list.add(
                    RiwayatTransaksi(
                        id = cursor.getInt(0),
                        tanggal = cursor.getString(1),
                        jenis = cursor.getString(2),
                        namaBarang = cursor.getString(3),
                        jumlah = cursor.getInt(4),
                        catatan = cursor.getString(5) ?: ""
                    )
                )
            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()
        return list
    }

    fun getRiwayatTransaksi(): List<RiwayatTransaksi> {
        val list = mutableListOf<RiwayatTransaksi>()
        val db = this.readableDatabase

        val queryMasuk = """
    SELECT b.nama, 'MASUK' AS jenis, m.jumlah, m.tanggal, m.$COLUMN_MASUK_CATATAN
    FROM $TABLE_MASUK m
    JOIN $TABLE_BARANG b ON m.$COLUMN_MASUK_BARANG_ID = b.$COLUMN_ID
"""

        val queryKeluar = """
    SELECT b.nama, 'KELUAR' AS jenis, k.jumlah, k.tanggal, k.$COLUMN_KELUAR_CATATAN
    FROM $TABLE_KELUAR k
    JOIN $TABLE_BARANG b ON k.$COLUMN_KELUAR_BARANG_ID = b.$COLUMN_ID
"""

        val unionQuery = """
        $queryMasuk
        UNION ALL
        $queryKeluar
        ORDER BY tanggal DESC
    """

        val cursor = db.rawQuery(unionQuery, null)

        if (cursor.moveToFirst()) {
            do {
                val nama = cursor.getString(0)
                val jenis = cursor.getString(1)
                val jumlah = cursor.getInt(2)
                val tanggal = cursor.getString(3)
                val catatan = cursor.getString(4) ?: ""

                list.add(
                    RiwayatTransaksi(
                        namaBarang = nama,
                        jenis = jenis,
                        jumlah = jumlah,
                        tanggal = tanggal,
                        catatan = catatan
                    )
                )
            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()
        return list
    }

    fun getRiwayatMasuk(): List<RiwayatTransaksi> {
        val list = mutableListOf<RiwayatTransaksi>()
        val db = this.readableDatabase

        val query = """
        SELECT b.nama, 'MASUK' AS jenis, m.jumlah, m.tanggal, m.$COLUMN_MASUK_CATATAN
        FROM $TABLE_MASUK m
        JOIN $TABLE_BARANG b ON m.$COLUMN_MASUK_BARANG_ID = b.$COLUMN_ID
        ORDER BY m.tanggal DESC
    """.trimIndent()

        val cursor = db.rawQuery(query, null)
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    RiwayatTransaksi(
                        namaBarang = cursor.getString(0),
                        jenis = cursor.getString(1),
                        jumlah = cursor.getInt(2),
                        tanggal = cursor.getString(3),
                        catatan = cursor.getString(4) ?: ""
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list
    }

    fun getRiwayatKeluar(): List<RiwayatTransaksi> {
        val list = mutableListOf<RiwayatTransaksi>()
        val db = this.readableDatabase

        val query = """
        SELECT b.nama, 'KELUAR' AS jenis, k.jumlah, k.tanggal, k.$COLUMN_KELUAR_CATATAN
        FROM $TABLE_KELUAR k
        JOIN $TABLE_BARANG b ON k.$COLUMN_KELUAR_BARANG_ID = b.$COLUMN_ID
        ORDER BY k.tanggal DESC
    """.trimIndent()

        val cursor = db.rawQuery(query, null)
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    RiwayatTransaksi(
                        namaBarang = cursor.getString(0),
                        jenis = cursor.getString(1),
                        jumlah = cursor.getInt(2),
                        tanggal = cursor.getString(3),
                        catatan = cursor.getString(4) ?: ""
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list
    }

    fun getRiwayatTransaksiByRange(start: String, end: String): List<RiwayatTransaksi> {
        val list = mutableListOf<RiwayatTransaksi>()
        val db = this.readableDatabase

        val queryMasuk = """
        SELECT b.nama, 'MASUK' AS jenis, m.jumlah, m.tanggal, m.$COLUMN_MASUK_CATATAN
        FROM $TABLE_MASUK m
        JOIN $TABLE_BARANG b ON m.$COLUMN_MASUK_BARANG_ID = b.$COLUMN_ID
        WHERE m.$COLUMN_MASUK_TANGGAL BETWEEN ? AND ?
    """.trimIndent()

        val queryKeluar = """
        SELECT b.nama, 'KELUAR' AS jenis, k.jumlah, k.tanggal, k.$COLUMN_KELUAR_CATATAN
        FROM $TABLE_KELUAR k
        JOIN $TABLE_BARANG b ON k.$COLUMN_KELUAR_BARANG_ID = b.$COLUMN_ID
        WHERE k.$COLUMN_KELUAR_TANGGAL BETWEEN ? AND ?
    """.trimIndent()

        val unionQuery = """
        $queryMasuk
        UNION ALL
        $queryKeluar
        ORDER BY tanggal DESC
    """.trimIndent()

        val cursor = db.rawQuery(unionQuery, arrayOf(start, end, start, end))

        if (cursor.moveToFirst()) {
            do {
                val nama = cursor.getString(0)
                val jenis = cursor.getString(1)
                val jumlah = cursor.getInt(2)
                val tanggal = cursor.getString(3)
                val catatan = cursor.getString(4) ?: ""

                list.add(
                    RiwayatTransaksi(
                        namaBarang = nama,
                        jenis = jenis,
                        jumlah = jumlah,
                        tanggal = tanggal,
                        catatan = catatan
                    )
                )
            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()
        return list
    }



    // ================= USERS (AUTH) =================

    fun insertUser(username: String, password: String): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_USER_USERNAME, username)
            put(COLUMN_USER_PASSWORD, password)
        }
        val result = db.insert(TABLE_USERS, null, values)
        db.close()
        return result
    }

    fun isUsernameExists(username: String): Boolean {
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            arrayOf(COLUMN_USER_ID),
            "$COLUMN_USER_USERNAME = ?",
            arrayOf(username),
            null, null, null
        )
        val exists = cursor.count > 0
        cursor.close()
        db.close()
        return exists
    }

    fun isUserValid(username: String, password: String): Boolean {
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            arrayOf(COLUMN_USER_ID),
            "$COLUMN_USER_USERNAME = ? AND $COLUMN_USER_PASSWORD = ?",
            arrayOf(username, password),
            null, null, null
        )
        val exists = cursor.count > 0
        cursor.close()
        db.close()
        return exists
    }
}
