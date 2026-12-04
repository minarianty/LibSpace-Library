package com.example.libspacelibrary

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class KategoriActivity : AppCompatActivity() {

    private data class Kategori(
        var nama: String,
        var deskripsi: String,
        var jumlah: Int,
        var aktif: Boolean,
        val icon: String
    )

    private val kategoriList = mutableListOf(
        Kategori("Teknologi & Komputer",
            "Pemrograman, kecerdasan buatan, jaringan, & rekayasa perangkat lunak",
            342, true, "â—†"),
        Kategori("Sastra & Fiksi",
            "Novel klasik, antologi puisi, cerita pendek, & fiksi kontemporer",
            518, true, "â–¤"),
        Kategori("Ekonomi & Bisnis",
            "Manajemen strategis, keuangan, kewirausahaan, & analisis pasar",
            215, true, "â†—"),
        Kategori("Sains & Matematika",
            "Fisika dasar, biologi molekuler, kimia organik, & kalkulus terapan",
            189, false, "âœ¦"),
        Kategori("Sejarah",
            "Sejarah nusantara, peradaban dunia, arkeologi, & biografi tokoh",
            124, true, "â–£")
    )

    private lateinit var adapter: KategoriAdapter
    private var kategoriPending: Kategori? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_kategori)

        AdminUi.setup(this, "Koleksi", "koleksi")
        AdminUi.setupKoleksiSubnav(this, "kategori")

        adapter = KategoriAdapter(kategoriList)
        findViewById<RecyclerView>(R.id.rvKategori).apply {
            layoutManager = LinearLayoutManager(this@KategoriActivity)
            this.adapter = this@KategoriActivity.adapter
        }

        findViewById<Button>(R.id.btnTambahKategori).setOnClickListener { showTambahDialog() }
        findViewById<Button>(R.id.btnBatalKonfirmasiKategori).setOnClickListener {
            kategoriPending = null
            findViewById<TextView>(R.id.tvPesanKonfirmasiKategori).text =
                "Apakah Anda yakin ingin menonaktifkan kategori ini?"
            findViewById<Button>(R.id.btnYaKonfirmasiKategori).apply {
                text = "Ya, Nonaktifkan"
                setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                        ContextCompat.getColor(this@KategoriActivity, R.color.error)
                    )
                )
            }
            AdminUi.toast(this, "Perubahan dibatalkan")
        }
        findViewById<Button>(R.id.btnYaKonfirmasiKategori).setOnClickListener {
            val target = kategoriPending
            if (target == null) {
                AdminUi.toast(this, "Pilih kategori terlebih dahulu")
                return@setOnClickListener
            }
            target.aktif = !target.aktif
            kategoriPending = null
            adapter.notifyDataSetChanged()
            findViewById<TextView>(R.id.tvPesanKonfirmasiKategori).text =
                "Apakah Anda yakin ingin menonaktifkan kategori ini?"
            findViewById<Button>(R.id.btnYaKonfirmasiKategori).apply {
                text = "Ya, Nonaktifkan"
                setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                        ContextCompat.getColor(this@KategoriActivity, R.color.error)
                    )
                )
            }
            AdminUi.toast(this,
                if (target.aktif) "Kategori \"${target.nama}\" diaktifkan"
                else "Kategori \"${target.nama}\" dinonaktifkan")
        }
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun showTambahDialog() {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), dp(4))
        }
        fun field(label: String, hint: String): EditText {
            box.addView(TextView(this).apply {
                text = label
                textSize = 13f
                setTextColor(ContextCompat.getColor(this@KategoriActivity, R.color.on_surface))
                setPadding(0, dp(8), 0, 0)
            })
            val et = EditText(this).apply {
                this.hint = hint
                textSize = 14f
                setPadding(0, dp(4), 0, dp(4))
            }
            box.addView(et)
            return et
        }
        val nama = field("Nama Kategori", "Contoh: Sains & Teknologi")
        val deskripsi = field("Deskripsi", "Tuliskan cakupan kategori")

        AlertDialog.Builder(this)
            .setTitle("Tambah Kategori")
            .setView(box)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan") { _, _ ->
                if (nama.text.isBlank()) {
                    AdminUi.toast(this, "Nama kategori wajib diisi")
                    return@setPositiveButton
                }
                kategoriList.add(0, Kategori(
                    nama.text.toString().trim(),
                    deskripsi.text.toString().trim().ifEmpty { "Belum ada deskripsi" },
                    0, true, "â—†"
                ))
                adapter.notifyDataSetChanged()
                AdminUi.toast(this, "Kategori berhasil ditambahkan")
            }
            .show()
    }

    private fun pilihStatus(kategori: Kategori) {
        kategoriPending = kategori
        val message = findViewById<TextView>(R.id.tvPesanKonfirmasiKategori)
        val confirm = findViewById<Button>(R.id.btnYaKonfirmasiKategori)
        if (kategori.aktif) {
            message.text = "Apakah Anda yakin ingin menonaktifkan kategori \"${kategori.nama}\"?"
            confirm.text = "Ya, Nonaktifkan"
            confirm.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                    ContextCompat.getColor(this, R.color.error)
                )
            )
        } else {
            message.text = "Apakah Anda yakin ingin mengaktifkan kembali kategori \"${kategori.nama}\"?"
            confirm.text = "Ya, Aktifkan"
            confirm.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                    ContextCompat.getColor(this, R.color.primary_container)
                )
            )
        }
        findViewById<View>(R.id.tvPesanKonfirmasiKategori).parent?.let {
            AdminUi.toast(this, "Konfirmasi perubahan status kategori")
        }
    }

    private inner class KategoriAdapter(private val items: MutableList<Kategori>) :
        RecyclerView.Adapter<KategoriAdapter.KategoriViewHolder>() {

        inner class KategoriViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val icon: TextView = view.findViewById(R.id.tvIconKategori)
            val nama: TextView = view.findViewById(R.id.tvNamaKategori)
            val status: TextView = view.findViewById(R.id.tvStatusKategori)
            val deskripsi: TextView = view.findViewById(R.id.tvDeskripsiKategori)
            val jumlah: TextView = view.findViewById(R.id.tvJumlahBukuKategori)
            val jenis: TextView = view.findViewById(R.id.tvJenisKategori)
            val edit: Button = view.findViewById(R.id.btnEditKategori)
            val toggle: Button = view.findViewById(R.id.btnToggleKategori)
        }

        override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): KategoriViewHolder =
            KategoriViewHolder(layoutInflater.inflate(R.layout.item_kategori, parent, false))

        override fun onBindViewHolder(holder: KategoriViewHolder, position: Int) {
            val kategori = items[position]
            holder.icon.text = kategori.icon
            holder.nama.text = kategori.nama
            holder.status.text = if (kategori.aktif) "Aktif" else "Nonaktif"
            holder.deskripsi.text = kategori.deskripsi
            holder.jumlah.text = "â–¤  ${kategori.jumlah} Buku"
            holder.jenis.text = if (kategori.aktif) "Fisik & E-book" else "Arsip Sementara"
            holder.status.setBackgroundResource(
                if (kategori.aktif) R.drawable.bg_pill_secondary else R.drawable.bg_pill_neutral
            )
            holder.toggle.text = if (kategori.aktif) "âŠ˜ Nonaktifkan" else "âœ“ Aktifkan"
            holder.toggle.setBackgroundResource(
                if (kategori.aktif) R.drawable.bg_btn_error else R.drawable.bg_pill_secondary
            )

            holder.edit.setOnClickListener {
                val et = EditText(this@KategoriActivity).apply {
                    setText(kategori.nama)
                    textSize = 14f
                    setPadding(dp(20), dp(12), dp(20), dp(12))
                }
                AlertDialog.Builder(this@KategoriActivity)
                    .setTitle("Edit Kategori")
                    .setView(et)
                    .setNegativeButton("Batal", null)
                    .setPositiveButton("Simpan") { _, _ ->
                        if (et.text.isNotBlank()) {
                            kategori.nama = et.text.toString().trim()
                            notifyItemChanged(position)
                            AdminUi.toast(this@KategoriActivity, "Kategori diperbarui")
                        }
                    }
                    .show()
            }
            holder.toggle.setOnClickListener { pilihStatus(kategori) }
        }

        override fun getItemCount() = items.size
    }
}
