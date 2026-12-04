package com.example.libspacelibrary

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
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

class BukuFisikActivity : AppCompatActivity() {

    private data class Buku(
        var judul: String,
        var penulis: String,
        var isbn: String,
        var tahun: String,
        var penerbit: String,
        var kategori: String,
        var kondisi: String,
        var total: Int,
        var tersedia: Int,
        var dipinjam: Int,
        var status: String = "Tersedia"
    )

    private val semuaBuku = mutableListOf(
        Buku("Laskar Pelangi", "Andrea Hirata", "978-979-3062-79-7", "2005",
            "Bentang Pustaka", "Fiksi & Sastra", "Kondisi: Baik", 8, 5, 3),
        Buku("Bumi Manusia", "Pramoedya Ananta Toer", "978-979-9731-23-4", "2005",
            "Lentera Dipantara", "Sejarah & Sastra", "Kondisi: Rusak Ringan", 5, 0, 5,
            "Dipinjam Penuh"),
        Buku("Filosofi Teras", "Henry Manampiring", "978-602-412-518-9", "2018",
            "Penerbit Buku Kompas", "Pengembangan Diri", "Kondisi: Baik", 6, 4, 2)
    )

    private val tampilBuku = mutableListOf<Buku>()
    private lateinit var adapter: BukuAdapter

    private var kataKunci = ""
    private var filterKey: String? = null
    private var filterValue = ""

    private lateinit var etCari: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_buku_fisik)

        AdminUi.setup(this, "Koleksi", "koleksi")
        AdminUi.setupKoleksiSubnav(this, "buku")

        etCari = findViewById(R.id.etCariBuku)
        adapter = BukuAdapter(tampilBuku)
        findViewById<RecyclerView>(R.id.rvBukuFisik).apply {
            layoutManager = LinearLayoutManager(this@BukuFisikActivity)
            this.adapter = this@BukuFisikActivity.adapter
        }

        setupSearch()
        setupChips()
        setupForm()
        applyFilters()

        if (intent.getBooleanExtra("focus_form", false)) {
            findViewById<View>(R.id.scrollBukuFisik).post {
                findViewById<View>(R.id.formRegistrasiBuku).let {
                    findViewById<android.widget.ScrollView>(R.id.scrollBukuFisik)
                        .smoothScrollTo(0, it.top)
                }
                findViewById<EditText>(R.id.etJudulBukuBaru).requestFocus()
            }
        }
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun setupSearch() {
        etCari.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                kataKunci = s.toString().trim().lowercase()
                applyFilters()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupChips() {
        val semua = listOf(
            R.id.chipSemuaBuku, R.id.chipKategoriBuku,
            R.id.chipKetersediaanBuku, R.id.chipTahunBuku
        )

        fun setActive(id: Int) = AdminUi.setActiveChip(this, semua, id)

        findViewById<View>(R.id.chipSemuaBuku).setOnClickListener {
            filterKey = null
            filterValue = ""
            setActive(it.id)
            applyFilters()
            AdminUi.toast(this, "Filter diterapkan: Semua")
        }

        findViewById<View>(R.id.chipKategoriBuku).setOnClickListener {
            val kategori = semuaBuku.map { it.kategori }.distinct().toTypedArray()
            AlertDialog.Builder(this)
                .setTitle("Filter Kategori")
                .setSingleChoiceItems(kategori, -1) { dialog, which ->
                    filterKey = "kategori"
                    filterValue = kategori[which]
                    setActive(R.id.chipKategoriBuku)
                    applyFilters()
                    dialog.dismiss()
                    AdminUi.toast(this, "Filter diterapkan: ${kategori[which]}")
                }
                .setNegativeButton("Batal", null)
                .show()
        }

        findViewById<View>(R.id.chipKetersediaanBuku).setOnClickListener {
            val status = arrayOf("Tersedia", "Dipinjam Penuh", "Diarsipkan")
            AlertDialog.Builder(this)
                .setTitle("Filter Ketersediaan")
                .setSingleChoiceItems(status, -1) { dialog, which ->
                    filterKey = "status"
                    filterValue = status[which]
                    setActive(R.id.chipKetersediaanBuku)
                    applyFilters()
                    dialog.dismiss()
                    AdminUi.toast(this, "Filter diterapkan: ${status[which]}")
                }
                .setNegativeButton("Batal", null)
                .show()
        }

        findViewById<View>(R.id.chipTahunBuku).setOnClickListener {
            val tahun = semuaBuku.map { it.tahun }.distinct().sorted().toTypedArray()
            AlertDialog.Builder(this)
                .setTitle("Filter Tahun Terbit")
                .setSingleChoiceItems(tahun, -1) { dialog, which ->
                    filterKey = "tahun"
                    filterValue = tahun[which]
                    setActive(R.id.chipTahunBuku)
                    applyFilters()
                    dialog.dismiss()
                    AdminUi.toast(this, "Filter diterapkan: Tahun ${tahun[which]}")
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    private fun applyFilters() {
        tampilBuku.clear()
        tampilBuku.addAll(semuaBuku.filter { buku ->
            val cocokKata = kataKunci.isEmpty() ||
                    buku.judul.lowercase().contains(kataKunci) ||
                    buku.penulis.lowercase().contains(kataKunci) ||
                    buku.isbn.lowercase().contains(kataKunci)

            val cocokFilter = when (filterKey) {
                "kategori" -> buku.kategori == filterValue
                "status" -> buku.status == filterValue
                "tahun" -> buku.tahun == filterValue
                else -> true
            }
            cocokKata && cocokFilter
        })
        adapter.notifyDataSetChanged()
    }

    private fun setupForm() {
        findViewById<Button>(R.id.btnTambahBuku).setOnClickListener {
            findViewById<android.widget.ScrollView>(R.id.scrollBukuFisik).smoothScrollTo(
                0, findViewById<View>(R.id.formRegistrasiBuku).top
            )
            findViewById<EditText>(R.id.etJudulBukuBaru).requestFocus()
            AdminUi.toast(this, "Membuka form Tambah Buku...")
        }

        findViewById<Button>(R.id.btnSimpanBukuBaru).setOnClickListener {
            val judul = findViewById<EditText>(R.id.etJudulBukuBaru).text.toString().trim()
            val penulis = findViewById<EditText>(R.id.etPenulisBukuBaru).text.toString().trim()
            val isbn = findViewById<EditText>(R.id.etIsbnBukuBaru).text.toString().trim()
            val tahun = findViewById<EditText>(R.id.etTahunBukuBaru).text.toString().trim()
            val penerbit = findViewById<EditText>(R.id.etPenerbitBukuBaru).text.toString().trim()
            val kategori = findViewById<android.widget.Spinner>(R.id.spKategoriBukuBaru)
                .selectedItem.toString()
            val eksemplar = findViewById<EditText>(R.id.etEksemplarBukuBaru)
                .text.toString().trim().toIntOrNull() ?: 0

            when {
                judul.isEmpty() -> {
                    findViewById<EditText>(R.id.etJudulBukuBaru).error = "Judul wajib diisi"
                    return@setOnClickListener
                }
                penulis.isEmpty() -> {
                    findViewById<EditText>(R.id.etPenulisBukuBaru).error = "Penulis wajib diisi"
                    return@setOnClickListener
                }
                isbn.isEmpty() -> {
                    findViewById<EditText>(R.id.etIsbnBukuBaru).error = "ISBN wajib diisi"
                    return@setOnClickListener
                }
                tahun.isEmpty() || tahun.toIntOrNull() == null -> {
                    findViewById<EditText>(R.id.etTahunBukuBaru).error = "Tahun tidak valid"
                    return@setOnClickListener
                }
                eksemplar < 1 -> {
                    findViewById<EditText>(R.id.etEksemplarBukuBaru).error = "Minimal 1 eksemplar"
                    return@setOnClickListener
                }
            }

            semuaBuku.add(
                0, Buku(judul, penulis, isbn, tahun, penerbit, kategori,
                    "Kondisi: Baik", eksemplar, eksemplar, 0)
            )
            applyFilters()
            listOf(R.id.etJudulBukuBaru, R.id.etPenulisBukuBaru, R.id.etIsbnBukuBaru,
                R.id.etPenerbitBukuBaru).forEach { findViewById<EditText>(it).text.clear() }
            AdminUi.toast(this, "Buku \"$judul\" berhasil didaftarkan")
        }
    }

    private inner class BukuAdapter(private val items: MutableList<Buku>) :
        RecyclerView.Adapter<BukuAdapter.BukuViewHolder>() {

        inner class BukuViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val judul: TextView = view.findViewById(R.id.tvJudulBuku)
            val penulis: TextView = view.findViewById(R.id.tvPenulisBuku)
            val status: TextView = view.findViewById(R.id.tvStatusBuku)
            val kategori: TextView = view.findViewById(R.id.tvKategoriBuku)
            val kondisi: TextView = view.findViewById(R.id.tvKondisiBuku)
            val meta: TextView = view.findViewById(R.id.tvMetaBuku)
            val total: TextView = view.findViewById(R.id.tvTotalStok)
            val tersedia: TextView = view.findViewById(R.id.tvStokTersedia)
            val dipinjam: TextView = view.findViewById(R.id.tvStokDipinjam)
            val edit: Button = view.findViewById(R.id.btnEditBuku)
            val detail: Button = view.findViewById(R.id.btnDetailBuku)
            val stok: Button = view.findViewById(R.id.btnStokBuku)
            val arsip: Button = view.findViewById(R.id.btnArsipBuku)
        }

        override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): BukuViewHolder {
            val view = layoutInflater.inflate(R.layout.item_book_fisik, parent, false)
            return BukuViewHolder(view)
        }

        override fun onBindViewHolder(holder: BukuViewHolder, position: Int) {
            val buku = items[position]

            holder.judul.text = buku.judul
            holder.penulis.text = buku.penulis
            holder.status.text = buku.status
            holder.kategori.text = buku.kategori
            holder.kondisi.text = buku.kondisi
            holder.meta.text = "ISBN: ${buku.isbn}  â€¢  ${buku.penerbit} (${buku.tahun})"
            holder.total.text = buku.total.toString()
            holder.tersedia.text = buku.tersedia.toString()
            holder.dipinjam.text = buku.dipinjam.toString()

            holder.status.setBackgroundResource(
                when (buku.status) {
                    "Dipinjam Penuh" -> R.drawable.bg_pill_error
                    "Diarsipkan" -> R.drawable.bg_pill_neutral
                    else -> R.drawable.bg_pill_lime
                }
            )

            holder.edit.setOnClickListener { editBook(buku) }
            holder.detail.setOnClickListener {
                AlertDialog.Builder(this@BukuFisikActivity)
                    .setTitle(buku.judul)
                    .setMessage(
                        "Penulis: ${buku.penulis}\nISBN: ${buku.isbn}\n" +
                                "Penerbit: ${buku.penerbit} (${buku.tahun})\n" +
                                "Kategori: ${buku.kategori}\n${buku.kondisi}\n" +
                                "Stok: ${buku.total} (tersedia ${buku.tersedia}, dipinjam ${buku.dipinjam})\n" +
                                "Status: ${buku.status}"
                    )
                    .setPositiveButton("Tutup", null)
                    .show()
            }
            holder.stok.setOnClickListener { updateStock(buku) }
            holder.arsip.setOnClickListener {
                if (buku.status == "Diarsipkan") {
                    AlertDialog.Builder(this@BukuFisikActivity)
                        .setTitle("Pulihkan Buku")
                        .setMessage("Kembalikan \"${buku.judul}\" ke katalog aktif?")
                        .setNegativeButton("Batal", null)
                        .setPositiveButton("Pulihkan") { _, _ ->
                            buku.status = "Tersedia"
                            notifyItemChanged(position)
                            AdminUi.toast(this@BukuFisikActivity, "Buku dipulihkan ke katalog aktif")
                        }
                        .show()
                } else {
                    AlertDialog.Builder(this@BukuFisikActivity)
                        .setTitle("Arsipkan Buku")
                        .setMessage(
                            "Arsipkan \"${buku.judul}\"? Buku dengan transaksi aktif tidak dapat dihapus."
                        )
                        .setNegativeButton("Batal", null)
                        .setPositiveButton("Ya, Arsipkan") { _, _ ->
                            buku.status = "Diarsipkan"
                            notifyItemChanged(position)
                            AdminUi.toast(this@BukuFisikActivity, "Buku berhasil diarsipkan")
                        }
                        .show()
                }
            }
        }

        override fun getItemCount() = items.size
    }

    private fun editBook(buku: Buku) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), dp(4))
        }
        fun field(label: String, value: String): EditText {
            box.addView(TextView(this).apply {
                text = label
                textSize = 13f
                setTextColor(ContextCompat.getColor(this@BukuFisikActivity, R.color.on_surface))
                setPadding(0, dp(8), 0, 0)
            })
            val et = EditText(this).apply {
                setText(value)
                textSize = 14f
                setPadding(0, dp(4), 0, dp(4))
            }
            box.addView(et)
            return et
        }

        val judul = field("Judul Buku", buku.judul)
        val penulis = field("Penulis", buku.penulis)
        val isbn = field("ISBN", buku.isbn)
        val penerbit = field("Penerbit", buku.penerbit)

        AlertDialog.Builder(this)
            .setTitle("Edit Buku â€” ${buku.judul}")
            .setView(box)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan") { _, _ ->
                if (judul.text.isBlank() || penulis.text.isBlank()) {
                    AdminUi.toast(this, "Judul dan penulis wajib diisi")
                    return@setPositiveButton
                }
                buku.judul = judul.text.toString().trim()
                buku.penulis = penulis.text.toString().trim()
                buku.isbn = isbn.text.toString().trim()
                buku.penerbit = penerbit.text.toString().trim()
                adapter.notifyDataSetChanged()
                AdminUi.toast(this, "Perubahan buku disimpan")
            }
            .show()
    }

    private fun updateStock(buku: Buku) {
        val et = EditText(this).apply {
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            setText(buku.tersedia.toString())
            textSize = 16f
            setPadding(dp(20), dp(12), dp(20), dp(12))
        }
        AlertDialog.Builder(this)
            .setTitle("Update Stok â€” ${buku.judul}")
            .setMessage("Total eksemplar: ${buku.total}. Masukkan jumlah tersedia:")
            .setView(et)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan") { _, _ ->
                val value = et.text.toString().toIntOrNull()
                if (value == null || value < 0 || value > buku.total) {
                    AdminUi.toast(this, "Jumlah tersedia harus antara 0 dan ${buku.total}")
                    return@setPositiveButton
                }
                buku.tersedia = value
                buku.dipinjam = buku.total - value
                buku.status = if (value == 0) "Dipinjam Penuh" else "Tersedia"
                adapter.notifyDataSetChanged()
                AdminUi.toast(this, "Stok ${buku.judul} diperbarui")
            }
            .show()
    }
}
