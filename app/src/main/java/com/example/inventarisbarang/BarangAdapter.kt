package com.example.inventarisbarang

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class BarangAdapter(
    private var listBarang: List<Barang>,
    private val listener: OnItemClickListener
) : RecyclerView.Adapter<BarangAdapter.BarangViewHolder>() {
    private fun formatRupiah(value: Int): String {
        val s = value.toString().reversed().chunked(3).joinToString(".").reversed()
        return "Rp $s"
    }

    interface OnItemClickListener {
        fun onEdit(barang: Barang)
        fun onDelete(barang: Barang)
    }

    inner class BarangViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNama: TextView = itemView.findViewById(R.id.tvNamaBarang)
        val tvKode: TextView = itemView.findViewById(R.id.tvKodeBarang)
        val tvStok: TextView = itemView.findViewById(R.id.tvStokBarang)
        val tvHarga: TextView = itemView.findViewById(R.id.tvHargaBarang)
        val btnEdit: View = itemView.findViewById(R.id.btnEdit)
        val btnHapus: View = itemView.findViewById(R.id.btnHapus)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BarangViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_barang, parent, false)
        return BarangViewHolder(view)
    }

    override fun onBindViewHolder(holder: BarangViewHolder, position: Int) {
        val barang = listBarang[position]
        holder.tvNama.text = barang.nama
        holder.tvKode.text = "Kode: ${barang.kode}"
        holder.tvStok.text = "Stok: ${barang.stok}"
        holder.tvHarga.text = "Harga: ${formatRupiah(barang.harga)}"

        holder.btnEdit.setOnClickListener {
            listener.onEdit(barang)
        }

        holder.btnHapus.setOnClickListener {
            listener.onDelete(barang)
        }
    }

    override fun getItemCount(): Int = listBarang.size

    fun setData(newList: List<Barang>) {
        listBarang = newList
        notifyDataSetChanged()
    }
}
