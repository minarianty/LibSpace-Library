package com.example.libspacelibrary

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class PengaturanActivity : AppCompatActivity() {

    private data class Tarif(val nama: String, var nilai: String, var aktif: Boolean)

    private val tarifList = mutableListOf(
        Tarif("Keterlambatan Pengembalian Buku Fisik", "Rp 2.000 / hari", true),
        Tarif("Kerusakan Ringan", "Rp 10.000 / buku", true),
        Tarif("Kerusakan Berat", "Rp 25.000 / buku", true),
        Tarif("Kehilangan Buku", "Ganti Buku + Adm Rp 15.000", true)
    )

    private val nilaiIds = intArrayOf(
        R.id.tvTarif1, R.id.tvTarif2, R.id.tvTarif3, R.id.tvTarif4
    )
    private val toggleIds = intArrayOf(
        R.id.btnToggleTarif1, R.id.btnToggleTarif2, R.id.btnToggleTarif3, R.id.btnToggleTarif4
    )
    private val editIds = intArrayOf(
        R.id.btnEditTarif1, R.id.btnEditTarif2, R.id.btnEditTarif3, R.id.btnEditTarif4
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pengaturan)

        AdminUi.setup(this, "Pengaturan", "pengaturan")
        render()

        editIds.forEachIndexed { index, id ->
            findViewById<Button>(id).setOnClickListener { showEditDialog(index) }
        }
        toggleIds.forEachIndexed { index, id ->
            findViewById<View>(id).setOnClickListener {
                tarifList[index].aktif = !tarifList[index].aktif
                render()
                AdminUi.toast(this,
                    if (tarifList[index].aktif) "Tarif ${tarifList[index].nama} diaktifkan"
                    else "Tarif ${tarifList[index].nama} dinonaktifkan")
            }
        }

        findViewById<Button>(R.id.btnSimpanPerubahan).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Simpan Perubahan Tarif?")
                .setMessage(
                    "Konfigurasi tarif simulasi akan diperbarui dan dicatat ke dalam " +
                            "Log Audit Perubahan Tarif."
                )
                .setNegativeButton("Batal", null)
                .setPositiveButton("Ya, Simpan") { _, _ ->
                    val audit = findViewById<TextView>(R.id.tvAuditLog)
                    val baru = tarifList.first()
                    audit.text = "${baru.nama}\n${baru.nilai}  â€¢  Admin Pustaka  â€¢  Hari ini"
                    AdminUi.toast(this, "Perubahan tarif berhasil disimpan ke Log Audit")
                }
                .show()
        }
    }

    private fun render() {
        tarifList.forEachIndexed { index, tarif ->
            findViewById<TextView>(nilaiIds[index]).text = tarif.nilai
            findViewById<TextView>(toggleIds[index]).apply {
                text = if (tarif.aktif) "â—‰" else "â—‹"
                setBackgroundResource(
                    if (tarif.aktif) R.drawable.bg_pill_primary else R.drawable.bg_pill_neutral
                )
                setTextColor(
                    ContextCompat.getColor(
                        this@PengaturanActivity,
                        if (tarif.aktif) R.color.white else R.color.on_surface_variant
                    )
                )
            }
        }
    }

    private fun showEditDialog(index: Int) {
        val tarif = tarifList[index]
        val et = EditText(this).apply {
            setText(tarif.nilai)
            textSize = 14f
            setPadding(48, 24, 48, 24)
        }
        AlertDialog.Builder(this)
            .setTitle("Edit Tarif Denda")
            .setMessage(tarif.nama + "\nMasukkan nominal atau keterangan tarif baru (Data Simulasi).")
            .setView(et)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Terapkan") { _, _ ->
                val baru = et.text.toString().trim()
                if (baru.isEmpty()) {
                    AdminUi.toast(this, "Tarif tidak boleh kosong")
                    return@setPositiveButton
                }
                tarif.nilai = baru
                render()
                AdminUi.toast(this, "Tarif diperbarui (belum disimpan)")
            }
            .show()
    }
}
