package com.enchan.enchan_li_lite

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import java.text.NumberFormat
import java.util.Locale

class DetailFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_detail, container, false)

        val tvNama = view.findViewById<TextView>(R.id.tvDetailNama)
        val tvJumlah = view.findViewById<TextView>(R.id.tvDetailJumlah)
        val tvHarga = view.findViewById<TextView>(R.id.tvDetailHarga)

        // Mengambil data yang dikirim dari HomeFragment
        val nama = arguments?.getString("nama")
        val jumlah = arguments?.getString("jumlah")
        val harga = arguments?.getLong("harga") ?: 0L

        val formatRupiah = NumberFormat.getCurrencyInstance(Locale("in", "ID"))

        tvNama.text = "Nama Barang: $nama"
        tvJumlah.text = "Jumlah: $jumlah"
        tvHarga.text = "Total Harga: ${formatRupiah.format(harga)}"

        return view
    }
}