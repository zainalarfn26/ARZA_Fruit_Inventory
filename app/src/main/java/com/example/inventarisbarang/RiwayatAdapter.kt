package com.example.inventarisbarang

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class RiwayatAdapter(
    private var list: List<RiwayatTransaksi>
) : RecyclerView.Adapter<RiwayatAdapter.ViewHolder>() {

    private fun formatTanggal(input: String): String {
        return try {
            val inFmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val outFmt = SimpleDateFormat("dd MMM yyyy • HH:mm", Locale("id", "ID"))
            val date = inFmt.parse(input)
            if (date != null) outFmt.format(date) else input
        } catch (e: Exception) {
            input
        }
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNama = view.findViewById<TextView>(R.id.tvNamaBarang)
        val tvJenis = view.findViewById<TextView>(R.id.tvJenis)
        val tvJumlah = view.findViewById<TextView>(R.id.tvJumlah)
        val tvTanggal = view.findViewById<TextView>(R.id.tvTanggal)
        val tvCatatan = view.findViewById<TextView>(R.id.tvCatatan)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_riwayat, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.tvNama.text = item.namaBarang
        holder.tvJenis.text = item.jenis
        holder.tvJumlah.text = "Jumlah: ${item.jumlah}"
        holder.tvTanggal.text = formatTanggal(item.tanggal)

        // Catatan: sembunyikan kalau kosong
        val catatan = item.catatan?.trim().orEmpty()
        if (catatan.isEmpty()) {
            holder.tvCatatan.visibility = View.GONE
        } else {
            holder.tvCatatan.visibility = View.VISIBLE
            holder.tvCatatan.text = "Catatan: $catatan"
        }

        // Badge warna & background
        if (item.jenis == "KELUAR") {
            holder.tvJenis.setTextColor(0xFFC62828.toInt())
            holder.tvJenis.setBackgroundResource(R.drawable.bg_badge_keluar)
        } else {
            holder.tvJenis.setTextColor(0xFF2E7D32.toInt())
            holder.tvJenis.setBackgroundResource(R.drawable.bg_badge_masuk)
        }
    }

    override fun getItemCount(): Int = list.size

    fun setData(newList: List<RiwayatTransaksi>) {
        list = newList
        notifyDataSetChanged()
    }
}

