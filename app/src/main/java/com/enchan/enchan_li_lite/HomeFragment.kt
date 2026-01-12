package com.enchan.enchan_li_lite

import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.database.*

class HomeFragment : Fragment() {

    private lateinit var adapter: BelanjaAdapter
    private var listBarang = ArrayList<ItemModel>()
    private lateinit var databaseRef: DatabaseReference

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        val fabAdd = view.findViewById<FloatingActionButton>(R.id.fabAdd)
        val rvDaftarBelanja = view.findViewById<RecyclerView>(R.id.rvDaftarBelanja)

        databaseRef = FirebaseDatabase.getInstance().getReference("daftar_belanja")
        rvDaftarBelanja.layoutManager = LinearLayoutManager(requireContext())

        // Setup Adapter dengan semua fungsi klik
        adapter = BelanjaAdapter(listBarang,
            onDeleteClick = { item ->
                item.id?.let {
                    databaseRef.child(it).removeValue().addOnSuccessListener {
                        Toast.makeText(requireContext(), "Data berhasil dihapus", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onUpdateChecklist = { item, isChecked ->
                item.id?.let { databaseRef.child(it).child("isChecked").setValue(isChecked) }
            },
            onEditClick = { item -> showEditDialog(item) },
            onItemClick = { item ->
                // Pindah ke Halaman Detail Data
                val fragment = DetailFragment()
                val bundle = Bundle()
                bundle.putString("nama", item.namaBarang)
                bundle.putString("jumlah", item.jumlah)
                bundle.putLong("harga", item.harga ?: 0L)
                fragment.arguments = bundle

                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit()
            }
        )

        rvDaftarBelanja.adapter = adapter
        ambilDataDariFirebase()

        fabAdd.setOnClickListener { showTambahBarangDialog() }

        return view
    }

    private fun ambilDataDariFirebase() {
        databaseRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                listBarang.clear()
                for (data in snapshot.children) {
                    val item = data.getValue(ItemModel::class.java)
                    if (item != null) listBarang.add(item)
                }
                adapter.notifyDataSetChanged()
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    // --- FITUR NOTIFIKASI MULTIPLE PESAN ---
    private fun tampilkanNotifikasiAtas(namaBarang: String) {
        val channelId = "notif_enchan"

        // MENGGUNAKAN ID UNIK (Waktu Sistem) AGAR PESAN BISA LEBIH DARI 1
        val notificationId = System.currentTimeMillis().toInt()

        val builder = NotificationCompat.Builder(requireContext(), channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Enchan Li Lite")
            .setContentText("Berhasil menambah barang: $namaBarang")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        val notificationManager = ContextCompat.getSystemService(requireContext(), NotificationManager::class.java) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Notifikasi Belanja", NotificationManager.IMPORTANCE_HIGH)
            notificationManager.createNotificationChannel(channel)
        }
        notificationManager.notify(notificationId, builder.build())
    }

    private fun showTambahBarangDialog() {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Tambah Barang")

        val inflater = layoutInflater
        val dialogLayout = inflater.inflate(R.layout.dialog_tambah_barang, null)
        val etNama = dialogLayout.findViewById<EditText>(R.id.etNamaBarang)
        val etJumlah = dialogLayout.findViewById<EditText>(R.id.etJumlahBarang)
        val etHarga = dialogLayout.findViewById<EditText>(R.id.etHargaBarang)

        builder.setView(dialogLayout)
        builder.setPositiveButton("Simpan") { _, _ ->
            val nama = etNama.text.toString()
            val jumlahStr = etJumlah.text.toString()
            val hargaSatuanStr = etHarga.text.toString()

            val jumlahAngka = jumlahStr.toLongOrNull() ?: 1L
            val hargaSatuan = hargaSatuanStr.toLongOrNull() ?: 0L
            val totalHarga = jumlahAngka * hargaSatuan

            if (nama.isNotEmpty()) {
                val idBarang = databaseRef.push().key
                if (idBarang != null) {
                    val itemBaru = ItemModel(idBarang, nama, jumlahStr, totalHarga, false)
                    databaseRef.child(idBarang).setValue(itemBaru).addOnSuccessListener {
                        Toast.makeText(requireContext(), "Data berhasil ditambahkan", Toast.LENGTH_SHORT).show()
                        tampilkanNotifikasiAtas(nama)
                    }
                }
            }
        }
        builder.setNegativeButton("Batal", null)
        builder.show()
    }

    private fun showEditDialog(item: ItemModel) {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Edit Barang")

        val inflater = layoutInflater
        val dialogLayout = inflater.inflate(R.layout.dialog_tambah_barang, null)
        val etNama = dialogLayout.findViewById<EditText>(R.id.etNamaBarang)
        val etJumlah = dialogLayout.findViewById<EditText>(R.id.etJumlahBarang)
        val etHarga = dialogLayout.findViewById<EditText>(R.id.etHargaBarang)

        etNama.setText(item.namaBarang)
        etJumlah.setText(item.jumlah)

        builder.setView(dialogLayout)
        builder.setPositiveButton("Simpan") { _, _ ->
            val namaBaru = etNama.text.toString()
            val jumlahBaruStr = etJumlah.text.toString()
            val hargaBaruSatuanStr = etHarga.text.toString()

            val jumlahBaruAngka = jumlahBaruStr.toLongOrNull() ?: 1L
            val hargaBaruSatuan = hargaBaruSatuanStr.toLongOrNull() ?: 0L
            val totalHargaBaru = jumlahBaruAngka * hargaBaruSatuan

            if (namaBaru.isNotEmpty()) {
                val updateData = mapOf("namaBarang" to namaBaru, "jumlah" to jumlahBaruStr, "harga" to totalHargaBaru)
                item.id?.let {
                    databaseRef.child(it).updateChildren(updateData).addOnSuccessListener {
                        Toast.makeText(requireContext(), "Data berhasil diperbarui", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
        builder.setNegativeButton("Batal", null)
        builder.show()
    }
}