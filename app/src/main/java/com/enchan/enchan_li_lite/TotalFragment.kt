package com.enchan.enchan_li_lite

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.firebase.database.*
import java.text.NumberFormat
import java.util.Locale

class TotalFragment : Fragment() {
    private lateinit var databaseRef: DatabaseReference
    private lateinit var tvTotal: TextView

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_total, container, false)
        tvTotal = view.findViewById(R.id.tvTotalBayar)

        databaseRef = FirebaseDatabase.getInstance().getReference("daftar_belanja")
        hitungPengeluaran()

        return view
    }

    private fun hitungPengeluaran() {
        databaseRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                var total: Long = 0
                for (data in snapshot.children) {
                    val item = data.getValue(ItemModel::class.java)
                    // Menghitung hanya yang sudah dicentang (isChecked == true)
                    if (item?.isChecked == true) {
                        total += (item.harga ?: 0)
                    }
                }
                val formatRupiah = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
                tvTotal.text = formatRupiah.format(total)
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }
}