package com.enchan.enchan_li_lite

import com.google.firebase.database.IgnoreExtraProperties
import com.google.firebase.database.PropertyName

@IgnoreExtraProperties
data class ItemModel(
    val id: String? = null,
    val namaBarang: String? = null,
    val jumlah: String? = null,
    val harga: Long = 0,

    // Tambahkan anotasi ini agar Firebase mengenali field "isChecked"
    @get:PropertyName("isChecked")
    @set:PropertyName("isChecked")
    var isChecked: Boolean = false
) {
    // Konstruktor kosong wajib ada untuk Firebase Realtime Database
    constructor() : this(null, null, null, 0, false)
}