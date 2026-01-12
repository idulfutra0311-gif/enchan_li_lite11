package com.enchan.enchan_li_lite

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.Locale

class BelanjaAdapter(
    private val listBarang: List<ItemModel>,
    private val onDeleteClick: (ItemModel) -> Unit,
    private val onUpdateChecklist: (ItemModel, Boolean) -> Unit,
    private val onEditClick: (ItemModel) -> Unit,
    private val onItemClick: (ItemModel) -> Unit // TAMBAHKAN PARAMETER INI UNTUK DETAIL
) : RecyclerView.Adapter<BelanjaAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNama: TextView = view.findViewById(R.id.tvNamaBarang)
        val tvHarga: TextView = view.findViewById(R.id.tvHargaBarang)
        val btnHapus: ImageButton = view.findViewById(R.id.btnHapus)
        val btnEdit: ImageButton = view.findViewById(R.id.btnEdit)
        val cbSelesai: CheckBox = view.findViewById(R.id.cbSelesai)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_belanja, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = listBarang[position]

        // 1. Format Harga ke Rupiah
        val localeID = Locale("in", "ID")
        val formatRupiah = NumberFormat.getCurrencyInstance(localeID)
        val hargaFormatted = formatRupiah.format(item.harga ?: 0)

        // 2. Set Teks Nama dan Harga
        holder.tvNama.text = "${item.namaBarang} (${item.jumlah})"
        holder.tvHarga.text = hargaFormatted

        // 3. Reset dan Set status CheckBox
        holder.cbSelesai.setOnCheckedChangeListener(null)
        holder.cbSelesai.isChecked = item.isChecked ?: false

        // 4. Efek coret teks jika sudah diceklis
        if (item.isChecked == true) {
            holder.tvNama.paintFlags = holder.tvNama.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            holder.tvHarga.paintFlags = holder.tvHarga.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            holder.tvNama.paintFlags = holder.tvNama.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            holder.tvHarga.paintFlags = holder.tvHarga.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }

        // --- LOGIKA KLIK ITEM UNTUK DETAIL ---
        holder.itemView.setOnClickListener {
            onItemClick(item)
        }

        holder.cbSelesai.setOnCheckedChangeListener { _, isChecked ->
            onUpdateChecklist(item, isChecked)
        }

        holder.btnEdit.setOnClickListener { onEditClick(item) }
        holder.btnHapus.setOnClickListener { onDeleteClick(item) }
    }

    override fun getItemCount(): Int = listBarang.size
}